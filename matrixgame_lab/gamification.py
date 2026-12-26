"""Gamifizierungs-Kern: XP, Level, Achievements, Quests, Streaks, Belohnungskurven.

Bewusst verantwortungsvoll gestaltet (siehe docs/LEARNING_QUESTS_AND_GAMIFICATION.md):
* Freiwilligkeit, Transparenz der Regeln, kein dunkles Muster-Design.
* Belohnungen skalieren sublinear (sqrt/log) um Suchtspiralen zu vermeiden.
* Alles serialisierbar → LLMs können Stände lesen, analysieren, optimieren.
"""
from __future__ import annotations

import json
import math
import time
from dataclasses import dataclass, field, asdict
from typing import Callable, Dict, List, Optional, Sequence, Tuple


# ------------------------------------------------------------ XP & Level ----

def xp_for_level(level: int, base: int = 50) -> int:
    """Sublineares Leveln: wachsend, aber nicht explodierend."""
    return max(1, int(base * level * math.sqrt(level)))


def level_from_xp(total_xp: int, base: int = 50) -> int:
    level, spent = 1, 0
    while spent + xp_for_level(level, base) <= total_xp and level < 999:
        spent += xp_for_level(level, base)
        level += 1
    return level


# --------------------------------------------------------- Achievements -----

@dataclass(frozen=True)
class Achievement:
    achievement_id: str
    title: str
    description: str
    condition: Callable[[dict], bool]      # receives player/world snapshot dict
    reward_xp: int = 100
    hidden: bool = False

    def check(self, snapshot: dict) -> bool:
        try:
            return bool(self.condition(snapshot))
        except Exception:
            return False


ACHIEVEMENTS: Dict[str, Achievement] = {}


def register_achievement(a: Achievement) -> None:
    ACHIEVEMENTS[a.achievement_id] = a


register_achievement(Achievement(
    "first_blood", "Erste Berührung", "Führe einen erfolgreichen Angriff aus.",
    lambda s: s.get("stats", {}).get("attacks_hit", 0) >= 1, reward_xp=50))
register_achievement(Achievement(
    "strategist", "Stratege", "Triff mindestens 20 Entscheidungen in einer Session.",
    lambda s: s.get("stats", {}).get("decisions", 0) >= 20, reward_xp=150))
register_achievement(Achievement(
    "builder", "Baumeister", "Platziere 10 Gebäude/Türme/Siedlungen.",
    lambda s: s.get("stats", {}).get("buildings", 0) >= 10, reward_xp=200))
register_achievement(Achievement(
    "scholar", "Forschergeist", "Schließe 3 Lern-Quests ab.",
    lambda s: sum(1 for q in s.get("quests", []) if q.get("status") == "done"
                  and q.get("kind") == "learning") >= 3, reward_xp=300))
register_achievement(Achievement(
    "cooperator", "Kollektiv-Denker", "Erreiche Kooperations-Metriken-Score >= 70.",
    lambda s: s.get("metrics", {}).get("cooperation", 0) >= 70, reward_xp=250))


# --------------------------------------------------------------- Quests -----

@dataclass
class Quest:
    quest_id: str
    title: str
    kind: str = "generic"          # learning | build | combat | research | social
    status: str = "open"           # open | active | done | abandoned
    success_indicator: str = ""
    reward_xp: int = 100
    steps: List[str] = field(default_factory=list)
    progress: float = 0.0          # 0..1
    created_at: float = field(default_factory=time.time)
    completed_at: Optional[float] = None

    def complete(self) -> None:
        self.status = "done"
        self.progress = 1.0
        self.completed_at = time.time()

    def to_dict(self) -> dict:
        return asdict(self)


# ----------------------------------------------------------- Player state ---

@dataclass
class PlayerState:
    player_id: str
    display_name: str = ""
    total_xp: int = 0
    streak_days: int = 0
    last_active_day: str = ""
    unlocked: List[str] = field(default_factory=list)     # achievement ids
    stats: Dict[str, int] = field(default_factory=dict)   # counters
    quests: List[Quest] = field(default_factory=list)
    metrics: Dict[str, float] = field(default_factory=dict)

    @property
    def level(self) -> int:
        return level_from_xp(self.total_xp)

    def bump(self, stat: str, amount: int = 1) -> None:
        self.stats[stat] = self.stats.get(stat, 0) + amount

    def add_xp(self, amount: int) -> Tuple[int, int]:
        before = self.level
        self.total_xp += max(0, int(amount))
        return before, self.level

    def today_key(self) -> str:
        return time.strftime("%Y-%m-%d")

    def touch_streak(self, today: Optional[str] = None) -> int:
        day = today or self.today_key()
        if day == self.last_active_day:
            return self.streak_days
        if self.last_active_day:
            t0 = time.mktime(time.strptime(self.last_active_day, "%Y-%m-%d"))
            t1 = time.mktime(time.strptime(day, "%Y-%m-%d"))
            gap_days = round((t1 - t0) / 86400)
            self.streak_days = self.streak_days + 1 if gap_days == 1 else 1
        else:
            self.streak_days = 1
        self.last_active_day = day
        return self.streak_days

    # ---------------- achievement evaluation
    def snapshot(self) -> dict:
        return {"player_id": self.player_id, "level": self.level,
                "stats": self.stats, "metrics": self.metrics,
                "quests": [q.to_dict() for q in self.quests]}

    def evaluate_achievements(self) -> List[Achievement]:
        newly: List[Achievement] = []
        snap = self.snapshot()
        for aid, ach in ACHIEVEMENTS.items():
            if aid in self.unlocked:
                continue
            if ach.check(snap):
                self.unlocked.append(aid)
                self.add_xp(ach.reward_xp)
                newly.append(ach)
        return newly

    # ---------------- serialization
    def to_json(self, indent: int = 2) -> str:
        d = asdict(self)
        d["level"] = self.level
        return json.dumps(d, indent=indent, ensure_ascii=False)

    @classmethod
    def from_json(cls, raw: str) -> "PlayerState":
        d = json.loads(raw)
        quests = [Quest(**q) for q in d.pop("quests", [])]
        p = cls(player_id=d["player_id"], display_name=d.get("display_name", ""),
                total_xp=d.get("total_xp", 0), streak_days=d.get("streak_days", 0),
                last_active_day=d.get("last_active_day", ""),
                unlocked=d.get("unlocked", []), stats=d.get("stats", {}),
                quests=quests, metrics=d.get("metrics", {}))
        return p


# ------------------------------------------- responsible reward curve ------

def diminishing_reward(base: float, repetitions: int, floor_ratio: float = 0.2) -> float:
    """Belohnung mit sinkender Kurve: base / sqrt(n) – nie unter floor*base.

    Verhindert Farm-Spiralen; für LLM-Optimierer als `reward_fn` nutzbar.
    """
    n = max(1, repetitions)
    value = base / math.sqrt(n)
    return max(base * floor_ratio, value)
