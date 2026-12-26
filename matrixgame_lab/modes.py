"""Spielmodi als teilbare, konfigurierbare Mini-Simulationen.

Alle Modi teilen dieselben Kerne (physics/units/gamification/crafting), damit
Inhalte zwischen Spielen wandern können – ein Kernziel des Kollektiv-KI-Games:
* Settler   – Ressourcen & Siedlungsausbau (Grid)
* TowerDefense – Wellen, Türme, Pfade
* CannonDuel – Ballistik-Duell mit Wind (Physik)
* MeleeSkirmish – Nahkampf-Autobattler mit Moral

Jeder Modus hat `snapshot()` → JSON-fähiges Dict: jede LLM kann Zustand lesen,
bewerten und die nächste Aktion per `apply(action)` vorschlagen.
"""
from __future__ import annotations

import json
import math
import random
from dataclasses import dataclass, field
from typing import Dict, List, Optional, Sequence, Tuple

from .crafting import CraftingState, REZEPTE
from .gamification import PlayerState, Quest
from .physics import (Body, ballistic_step, collide_all, step_kinematics,
                      utility_pick, v_len, v_sub)
from .units import Unit, WEAPON_TYPES, auto_combat_round, expected_damage


# ============================================================ Settler-Modus ==

@dataclass
class Tile:
    x: int
    y: int
    terrain: str = "grass"          # grass | forest | quarry | hill | water
    owner: int = -1
    building: str = ""              # hut | lumberyard | mine | tower | ""

    YIELDS = {"forest": ("wood", 2), "quarry": ("stone", 2), "hill": ("iron_ore", 1),
              "grass": ("food", 1), "water": ("fish", 1)}

    def yield_per_tick(self) -> Tuple[str, int]:
        return self.YIELDS.get(self.terrain, ("food", 1))


class SettlerWorld:
    """Kompakte Siedler-Zelle: Kartenraster + Wirtschaft + Ausbau-Quests."""

    def __init__(self, width: int = 8, height: int = 8, seed: int = 7):
        rng = random.Random(seed)
        self.width, self.height = width, height
        self.tiles: List[List[Tile]] = []
        kinds = ["grass"] * 5 + ["forest"] * 2 + ["quarry", "hill", "water"]
        for y in range(height):
            row = [Tile(x, y, rng.choice(kinds)) for x in range(width)]
            self.tiles.append(row)
        self.craft = CraftingState()
        self.pop = 3
        self.tick_no = 0

    def claim(self, x: int, y: int, team: int = 0) -> bool:
        if not (0 <= x < self.width and 0 <= y < self.height):
            return False
        t = self.tiles[y][x]
        if t.owner != -1 and t.owner != team:
            return False
        t.owner = team
        return True

    def build(self, x: int, y: int, building: str) -> Tuple[bool, str]:
        recipe = REZEPTE.get(building)
        if recipe is None:
            return False, f"kein Gebäude-Rezept '{building}'"
        ok, msg = self.craft.craft(building)
        if not ok:
            return False, msg
        t = self.tiles[y][x]
        if t.building:
            return False, "Feld belegt"
        t.building = building
        return True, f"{building} auf ({x},{y}) gebaut"

    def step(self) -> dict:
        """Ein Wirtschafts-Tick: beanspruchte Felder tragen Ressourcen bei."""
        gained: Dict[str, int] = {}
        for row in self.tiles:
            for t in row:
                if t.owner == 0:
                    res, amt = t.yield_per_tick()
                    mult = 2 if t.building in ("lumberyard", "mine") else 1
                    self.craft.gather(res, amt * mult)
                    gained[res] = gained.get(res, 0) + amt * mult
        if gained.get("food", 0) >= 4:
            self.pop += 1
        self.tick_no += 1
        return {"tick": self.tick_no, "gained": gained, "population": self.pop}

    def snapshot(self) -> dict:
        return {"mode": "settler", "tick": self.tick_no, "population": self.pop,
                "inventory": self.craft.inventory, "stations": self.craft.stations,
                "claimed": sum(1 for r in self.tiles for t in r if t.owner == 0),
                "buildings": [f"{t.building}@{t.x},{t.y}" for r in self.tiles for t in r if t.building]}


# ====================================================== Tower-Defense-Modus ==

class TowerDefenseWorld:
    """Gerader Pfad, Wellen, Turmbau – klassisch, aber erweiterbar via REZEPTE."""

    def __init__(self, path_len: int = 20, seed: int = 11):
        self.rng = random.Random(seed)
        self.path_len = path_len
        self.enemies: List[Unit] = []
        self.towers: List[Unit] = []
        self.wallet = 120
        self.base_hp = 100.0
        self.wave = 0
        self.tick_no = 0
        self.events: List[dict] = []

    def spawn_wave(self) -> None:
        self.wave += 1
        n = 3 + self.wave
        for i in range(n):
            e = Unit(unit_id=f"w{self.wave}e{i}", archetype="raider", team=1,
                     hp=40 + 10 * self.wave, max_hp=40 + 10 * self.wave,
                     speed=1.0 + 0.05 * self.wave, weapon="sword",
                     position=(float(-i * 2), 0.0))
            self.enemies.append(e)
        self.events.append({"t": "wave", "wave": self.wave, "count": n})

    def place_tower(self, x: float, kind: str = "tower") -> Tuple[bool, str]:
        cost = {"tower": 60, "cannon_tower": 110}.get(kind, 80)
        if self.wallet < cost:
            return False, f"wallet {self.wallet} < {cost}"
        weapon = "cannon" if kind == "cannon_tower" else "tower_arrow"
        self.towers.append(Unit(unit_id=f"{kind}{len(self.towers)}", archetype=kind,
                                team=0, hp=999, max_hp=999, weapon=weapon,
                                position=(x, 0.0), morale=1.0))
        self.wallet -= cost
        self.events.append({"t": "place", "kind": kind, "x": x})
        return True, f"{kind} bei x={x}"

    def step(self, dt: float = 0.5) -> None:
        self.tick_no += 1
        for e in self.enemies:
            if e.alive:
                e.position = (e.position[0] + e.speed * dt, 0.0)
                if e.position[0] >= self.path_len:
                    e.alive = False
                    self.base_hp -= 10
                    self.events.append({"t": "leak", "unit": e.unit_id})
        self.events.extend(auto_combat_round([*self.towers, *self.enemies], dt=dt))
        survivors = [e for e in self.enemies if e.alive]
        killed = len(self.enemies) - len(survivors)
        if killed:
            self.wallet += 12 * killed
        self.enemies = survivors
        if not self.enemies and any(ev.get("t") == "wave" for ev in self.events):
            if self.tick_no % 20 == 0:
                self.spawn_wave()

    def snapshot(self) -> dict:
        return {"mode": "tower_defense", "wave": self.wave, "wallet": self.wallet,
                "base_hp": round(self.base_hp, 1), "enemies": len(self.enemies),
                "towers": len(self.towers), "events_recent": self.events[-8:]}


# ========================================================= Kanonen-Duell ======

class CannonDuelWorld:
    """Artillerie-Duell mit Schwerkraft & Wind; Physik-Collision inklusive."""

    def __init__(self, seed: int = 5):
        self.rng = random.Random(seed)
        self.wind = (self.rng.uniform(-2, 2), 0.0)
        self.gravity = (0.0, -9.81)
        self.shells: List[Body] = []
        self.players = {
            0: Body("p0", position=(2.0, 0.0), mass=80, radius=1.0, restitution=0.2),
            1: Body("p1", position=(60.0, 0.0), mass=80, radius=1.0, restitution=0.2),
        }
        self.hp = {0: 100.0, 1: 100.0}
        self.log: List[dict] = []

    def fire(self, team: int, angle_deg: float, power: float) -> dict:
        shooter = self.players[team]
        a = math.radians(angle_deg)
        vel = (math.cos(a) * power, math.sin(a) * power)
        shell = Body(f"shell{len(self.shells)}", position=shooter.position,
                     velocity=vel, mass=5, radius=0.3, team=team)
        self.shells.append(shell)
        entry = {"t": "fire", "team": team, "angle": angle_deg, "power": round(power, 2)}
        self.log.append(entry)
        return entry

    def step(self, dt: float = 0.05) -> None:
        for s in list(self.shells):
            pos, vel = ballistic_step(s.position, s.velocity, self.gravity, 0.02, dt)
            pos = (pos[0] + self.wind[0] * dt, pos[1])
            s.position, s.velocity = pos, vel
            target_team = 1 - s.team
            tgt = self.players[target_team]
            if v_len(v_sub(pos, tgt.position)) <= s.radius + tgt.radius or pos[1] < -0.5:
                if pos[1] < -0.5 and v_len(v_sub(pos, tgt.position)) > s.radius + tgt.radius:
                    s.alive = False       # ground impact far away
                    self.log.append({"t": "miss", "shell": s.body_id})
                    continue
                dmg = max(4.0, 0.5 * 0.5 * s.mass * v_len(s.velocity) ** 2 / 10)
                self.hp[target_team] = max(0.0, self.hp[target_team] - min(dmg, 40))
                s.alive = False
                self.log.append({"t": "hit", "shell": s.body_id, "team_hit": target_team,
                                 "damage": round(min(dmg, 40), 1)})
        self.shells = [s for s in self.shells if s.alive]

    def winner(self) -> Optional[int]:
        if self.hp[0] <= 0 and self.hp[1] <= 0:
            return -1
        if self.hp[0] <= 0:
            return 1
        if self.hp[1] <= 0:
            return 0
        return None

    def snapshot(self) -> dict:
        return {"mode": "cannon_duel", "hp": self.hp, "wind": [round(w, 2) for w in self.wind],
                "shells_in_flight": len(self.shells), "log_recent": self.log[-6:],
                "winner": self.winner()}


# ==================================================== Nahkampf-Scharmützel ===

class MeleeSkirmishWorld:
    """Auto-Battler: zwei Teams, Moral bricht ein, XP fließt ins Gamification-System."""

    def __init__(self, per_team: int = 6, seed: int = 3):
        rng = random.Random(seed)
        self.units: List[Unit] = []
        for team in (0, 1):
            for i in range(per_team):
                melee = i % 2 == 0
                u = Unit(unit_id=f"t{team}_{i}", archetype="infantry" if melee else "archer",
                         team=team, weapon="sword" if melee else "bow",
                         speed=1.6 if melee else 1.2,
                         position=(float(i) * (1.5 if melee else 2.2),
                                   rng.uniform(-1, 1)))
                self.units.append(u)
        self.rounds = 0
        self.events: List[dict] = []

    def advance(self) -> None:
        """Bewegung auf nächsten Gegner + Kampfrunde."""
        self.rounds += 1
        for u in self.units:
            if not u.alive:
                continue
            foes = [x for x in self.units if x.team != u.team and x.alive]
            if not foes:
                break
            nearest = min(foes, key=lambda f: v_len(v_sub(f.position, u.position)))
            d = v_sub(nearest.position, u.position)
            dist = v_len(d)
            w = WEAPON_TYPES[u.weapon]
            if dist > w.range_max:
                step = min(u.speed, dist - w.range_max * 0.9)
                u.position = (u.position[0] + d[0] / dist * step,
                              u.position[1] + d[1] / dist * step)
        self.events.extend(auto_combat_round(self.units, dt=1.0))

    def team_of_winner(self) -> Optional[int]:
        alive0 = any(u.alive and u.team == 0 for u in self.units)
        alive1 = any(u.alive and u.team == 1 for u in self.units)
        if alive0 and not alive1:
            return 0
        if alive1 and not alive0:
            return 1
        return None

    def snapshot(self) -> dict:
        return {"mode": "melee_skirmish", "round": self.rounds,
                "alive": {t: sum(1 for u in self.units if u.alive and u.team == t) for t in (0, 1)},
                "units": [u.to_dict() for u in self.units if u.alive][:12],
                "winner": self.team_of_winner()}


MODES = {
    "settler": SettlerWorld,
    "tower_defense": TowerDefenseWorld,
    "cannon_duel": CannonDuelWorld,
    "melee_skirmish": MeleeSkirmishWorld,
}
