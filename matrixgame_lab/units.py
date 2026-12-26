"""Unit-Interaktion: Kampfsystem (Nahkampf, Fernkampf), Moral, Status, Rollen.

Design für LLM-Findbarkeit:
* Alles ist datclass-basiert → JSON-round-trip-fähig (`to_dict`/`from_dict`).
* Kampfregeleln sind reine Funktionen → leicht testbar und überschreibbar.
* ``STATUS_REGISTRY`` und ``WEAPON_TYPES`` sind offene Dictionaries: neue
  Spiele/Intelligenzen fügen einfach Einträge hinzu (Open-Source-Prinzip).
"""
from __future__ import annotations

import math
from dataclasses import dataclass, field
from typing import Dict, List, Optional, Sequence, Tuple

from .physics import Body, Vector, utility_pick, v_len, v_sub, _default_rng


# ------------------------------------------------------------ Waffen-Typen --

@dataclass(frozen=True)
class WeaponSpec:
    name: str
    damage: float
    range_min: float          # unterhalb: kein Treffer (z.B. Schwert braucht Nähe)
    range_max: float          # Nahkampf: small, Fernkampf: large
    cooldown: float           # Sekunden zwischen Angriffen
    accuracy: float           # 0..1 Grundtrefferwahrscheinlichkeit
    kind: str                 # "melee" | "ranged" | "siege"
    knockback: float = 0.0    # Impuls bei Treffer (Physik-Kopplung)


WEAPON_TYPES: Dict[str, WeaponSpec] = {
    "sword":      WeaponSpec("sword", 12, 0.0, 1.6, 0.8, 0.90, "melee", 2.0),
    "spear":      WeaponSpec("spear", 15, 0.0, 2.4, 1.1, 0.85, "melee", 3.0),
    "bow":        WeaponSpec("bow", 10, 2.0, 18.0, 1.2, 0.75, "ranged", 0.5),
    "crossbow":   WeaponSpec("crossbow", 18, 2.0, 22.0, 2.2, 0.80, "ranged", 0.8),
    "cannon":     WeaponSpec("cannon", 45, 4.0, 40.0, 5.0, 0.60, "siege", 12.0),
    "tower_arrow": WeaponSpec("tower_arrow", 8, 1.0, 14.0, 0.6, 0.95, "ranged", 0.2),
}


# --------------------------------------------------------------- Status ----

@dataclass
class StatusSpec:
    name: str
    modifier: float          # multiplicator on damage dealt (>=1 buff, <1 debuff)
    move_modifier: float = 1.0
    stackable: bool = False


STATUS_REGISTRY: Dict[str, StatusSpec] = {
    "burning":   StatusSpec("burning", 1.0),
    "shielded":  StatusSpec("shielded", 0.5),   # takes half damage
    "inspired":  StatusSpec("inspired", 1.25),
    "slowed":    StatusSpec("slowed", 1.0, move_modifier=0.5),
    "stunned":   StatusSpec("stunned", 0.0, move_modifier=0.0),
}


@dataclass
class Status:
    name: str
    remaining: float
    source_id: str = ""

    def to_dict(self) -> dict:
        return {"name": self.name, "remaining": round(self.remaining, 3), "source_id": self.source_id}


# ---------------------------------------------------------------- Unit -----

@dataclass
class Unit:
    unit_id: str
    archetype: str = "militia"          # militia | archer | cannon | tower | settler ...
    team: int = 0
    hp: float = 100.0
    max_hp: float = 100.0
    attack: float = 1.0                 # globaler Angriffsskalierer
    defense: float = 0.0                # flacher Schadensabzug
    speed: float = 2.0
    weapon: str = "sword"
    morale: float = 0.7                 # 0..1 – beeinflusst Treffer & Flucht
    xp: int = 0
    level: int = 1
    statuses: List[Status] = field(default_factory=list)
    position: Vector = (0.0, 0.0)
    cooldown_left: float = 0.0
    alive: bool = True
    body: Optional[Body] = None         # optional an Physikwelt gekoppelt

    # ---------------- Status helpers
    def has(self, status: str) -> bool:
        return any(s.name == status for s in self.statuses)

    def apply_status(self, status: str, duration: float, source_id: str = "") -> None:
        spec = STATUS_REGISTRY.get(status)
        if spec is None:
            raise KeyError(f"unknown status '{status}'")
        for s in self.statuses:
            if s.name == status:
                if spec.stackable:
                    s.remaining += duration
                else:
                    s.remaining = max(s.remaining, duration)
                return
        self.statuses.append(Status(status, duration, source_id))

    def damage_multiplier_from_statuses(self) -> float:
        mult = 1.0
        for s in self.statuses:
            spec = STATUS_REGISTRY.get(s.name)
            if spec:
                mult *= spec.modifier
        return mult

    # ---------------- XP / Level (Gamification)
    def gain_xp(self, amount: int) -> bool:
        """Returns True when leveling up happened."""
        self.xp += max(0, int(amount))
        leveled = False
        while self.xp >= self.xp_to_next():
            self.xp -= self.xp_to_next()
            self.level += 1
            self.max_hp *= 1.15
            self.hp = min(self.max_hp, self.hp + self.max_hp * 0.25)
            self.attack *= 1.1
            leveled = True
        return leveled

    @staticmethod
    def xp_to_next(level: int = 1) -> int:
        return 50 * level * level

    # ---------------- serialization (LLM-friendly)
    def to_dict(self) -> dict:
        return {
            "unit_id": self.unit_id, "archetype": self.archetype, "team": self.team,
            "hp": round(self.hp, 2), "max_hp": round(self.max_hp, 2),
            "attack": round(self.attack, 3), "defense": self.defense,
            "speed": self.speed, "weapon": self.weapon, "morale": round(self.morale, 3),
            "xp": self.xp, "level": self.level, "position": list(self.position),
            "statuses": [s.to_dict() for s in self.statuses], "alive": self.alive,
        }

    @classmethod
    def from_dict(cls, d: dict) -> "Unit":
        u = cls(unit_id=d["unit_id"], archetype=d.get("archetype", "militia"),
                team=d.get("team", 0), hp=d.get("hp", 100.0), max_hp=d.get("max_hp", 100.0),
                attack=d.get("attack", 1.0), defense=d.get("defense", 0.0),
                speed=d.get("speed", 2.0), weapon=d.get("weapon", "sword"),
                morale=d.get("morale", 0.7), xp=d.get("xp", 0), level=d.get("level", 1),
                position=tuple(d.get("position", (0.0, 0.0))), alive=d.get("alive", True))
        u.statuses = [Status(s["name"], s["remaining"], s.get("source_id", ""))
                      for s in d.get("statuses", [])]
        return u


# ------------------------------------------------------------ KampfregeIn --

def in_range(attacker: Unit, target: Unit) -> bool:
    w = WEAPON_TYPES[attacker.weapon]
    dist = v_len(v_sub(target.position, attacker.position))
    return w.range_min <= dist <= w.range_max


def expected_damage(attacker: Unit, target: Unit) -> float:
    """Deterministischer Erwartungswert – ideal für KI-Scoring ohne Zufall."""
    w = WEAPON_TYPES[attacker.weapon]
    raw = w.damage * attacker.attack * attacker.damage_multiplier_from_statuses()
    mitigated = max(1.0, raw - target.defense) * target.damage_multiplier_from_statuses()
    return mitigated * w.accuracy * (0.5 + 0.5 * attacker.morale)


def resolve_attack(attacker: Unit, target: Unit, rng=None) -> Tuple[float, bool]:
    """Ein Angriff; gibt (schaden, treffer) zurück. Fügt XP und Reaktionen hinzu."""
    rng = rng or _default_rng
    roll = rng()
    w = WEAPON_TYPES[attacker.weapon]
    hit_chance = min(0.98, w.accuracy * (0.5 + 0.5 * attacker.morale))
    hit = roll <= hit_chance
    if not hit:
        attacker.morale = max(0.0, attacker.morale - 0.02)
        return 0.0, False
    dmg = expected_damage(attacker, target) / max(hit_chance, 1e-9) * w.accuracy
    dmg = max(1.0, dmg)
    target.hp -= dmg
    attacker.gain_xp(int(dmg // 2) + 1)
    attacker.morale = min(1.0, attacker.morale + 0.03)
    target.morale = max(0.0, target.morale - 0.05)
    if target.hp <= 0:
        target.alive = False
        target.hp = 0.0
        attacker.gain_xp(25)          # kill bonus
        attacker.morale = min(1.0, attacker.morale + 0.05)
    return dmg, True


def best_target(attacker: Unit, enemies: Sequence[Unit]) -> Optional[Unit]:
    """Utility-basierte Zielauswahl: niedrige HP, geringe Defense, Reichweite."""
    scored = []
    options = []
    for e in enemies:
        if not e.alive or e.team == attacker.team:
            continue
        dist = v_len(v_sub(e.position, attacker.position))
        w = WEAPON_TYPES[attacker.weapon]
        reach_bonus = 1.0 if w.range_min <= dist <= w.range_max else 0.2
        value = reach_bonus * (expected_damage(attacker, e) / max(e.hp, 1.0)) * 10 + (100 - e.hp) * 0.1
        options.append(e.unit_id)
        scored.append(value)
    if not options:
        return None
    chosen = utility_pick(options, scored)
    return next(e for e in enemies if e.unit_id == chosen)


def tick(units: Sequence[Unit], dt: float) -> None:
    """Cooldown und Status-Dauer fortschreiben (frame-basierte Weltlogik)."""
    for u in units:
        u.cooldown_left = max(0.0, u.cooldown_left - dt)
        remaining = []
        for s in u.statuses:
            s.remaining -= dt
            if s.remaining > 0:
                remaining.append(s)
        u.statuses = remaining


def auto_combat_round(units: List[Unit], dt: float = 1.0, rng=None) -> List[dict]:
    """Eine automatische Runde: jede lebende Unit greift beste Ziel an.

    Returns event log (maschinenlesbar, für Analyse/Optimierung durch LLMs).
    """
    events: List[dict] = []
    tick(units, dt)
    for u in units:
        if not u.alive or u.cooldown_left > 0 or u.has("stunned"):
            continue
        enemies = [x for x in units if x.team != u.team and x.alive]
        tgt = best_target(u, enemies)
        if tgt is None or not in_range(u, tgt):
            continue
        dmg, hit = resolve_attack(u, tgt, rng=rng)
        u.cooldown_left = WEAPON_TYPES[u.weapon].cooldown
        events.append({"t": "attack", "from": u.unit_id, "to": tgt.unit_id,
                       "weapon": u.weapon, "damage": round(dmg, 2), "hit": hit,
                       "target_hp": round(tgt.hp, 2)})
    return events
