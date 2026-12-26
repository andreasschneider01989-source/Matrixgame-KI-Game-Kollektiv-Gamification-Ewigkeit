"""Echtzeit-Loop + kollektive KI-Anbindung (Agent-Schnittstelle).

Konzept (passend zu matrixgame-protocol/ und docs/DEVELOPMENT_ORCHESTRATION...):
* `GameSession` hält Welt + Spielerstand und schreibt einen Event-Log.
* `AdvisorProtocol`: jede Intelligenz (LLM, Suchbaum, Mensch) meldet sich als
  Advisor an und bekommt Snapshots; sie antwortet mit Aktionen (JSON-Dicts).
* Der Loop führt Advisors round-robin aus, wertet Belohnungen aus und speichert
  alles als JSON – damit zukünftige Modelle die Historie analysieren und
  Strategien optimieren können (Learning-Ledger).
"""
from __future__ import annotations

import json
import time
import uuid
from dataclasses import dataclass, field
from typing import Callable, Dict, List, Optional, Protocol, Tuple

from .gamification import PlayerState, Quest
from .modes import MODES


class AdvisorProtocol(Protocol):
    """Jede KI/intelligente Komponente implementiert das hier.

    decide(snapshot: dict) -> action: dict  mit mindestens {"kind": str, ...}
    name: str                                – sichtbar im Ledger
    """

    def decide(self, snapshot: dict) -> dict: ...


@dataclass
class ActionSpec:
    kind: str
    handler: Callable[[object, dict], dict]   # (world, action) -> result dict
    gamify: Callable[[PlayerState, dict], None] = lambda p, r: None


ACTION_LIBRARY: Dict[str, ActionSpec] = {}


def register_action(kind: str, handler: Callable[[object, dict], dict],
                    gamify: Optional[Callable[[PlayerState, dict], None]] = None) -> None:
    ACTION_LIBRARY[kind] = ActionSpec(kind, handler, gamify or (lambda p, r: None))


# ---- Standard-Aktionen über alle Modi hinweg --------------------------------

def _h_settler(world, a):
    if a.get("op") == "claim":
        return {"ok": world.claim(int(a["x"]), int(a["y"]))}
    if a.get("op") == "build":
        ok, msg = world.build(int(a["x"]), int(a["y"]), str(a["building"]))
        return {"ok": ok, "msg": msg, "building": a["building"] if ok else ""}
    return world.step()


def _h_td(world, a):
    if a.get("op") == "place_tower":
        ok, msg = world.place_tower(float(a.get("x", 5.0)), str(a.get("kind", "tower")))
        return {"ok": ok, "msg": msg, "placed": ok}
    if a.get("op") == "wave":
        world.spawn_wave()
        return {"ok": True, "wave": world.wave}
    world.step(float(a.get("dt", 0.5)))
    return {"ok": True}


def _h_cannon(world, a):
    if a.get("op") == "fire":
        return world.fire(int(a.get("team", 0)), float(a.get("angle", 45)),
                          float(a.get("power", 25)))
    world.step(float(a.get("dt", 0.05)))
    return {"ok": True, "hp": dict(world.hp)}


def _h_melee(world, a):
    world.advance()
    return {"ok": True, "round": world.rounds, "winner": world.team_of_winner()}


register_action("settler", _h_settler,
                gamify=lambda p, r: (p.bump("buildings") if r.get("building") else None) or p.bump("ticks"))
register_action("tower_defense", _h_td,
                gamify=lambda p, r: p.bump("buildings") if r.get("placed") else p.bump("ticks"))
register_action("cannon_duel", _h_cannon,
                gamify=lambda p, r: p.bump("shots") if r.get("t") == "fire" else p.bump("ticks"))
register_action("melee_skirmish", _h_melee,
                gamify=lambda p, r: p.bump("decisions"))


# ---------------------------------------------------------------- Session ----

@dataclass
class GameSession:
    mode: str
    player: PlayerState
    world: object = None
    advisors: List[Tuple[str, AdvisorProtocol]] = field(default_factory=list)
    ledger: List[dict] = field(default_factory=list)
    session_id: str = field(default_factory=lambda: uuid.uuid4().hex[:12])
    max_steps: int = 400

    def __post_init__(self) -> None:
        factory = MODES.get(self.mode)
        if factory is None:
            raise KeyError(f"unknown mode '{self.mode}'; available: {sorted(MODES)}")
        self.world = self.world if self.world is not None else factory()

    def attach_advisor(self, advisor: AdvisorProtocol, name: Optional[str] = None) -> str:
        label = name or getattr(advisor, "name", f"advisor{len(self.advisors)}")
        self.advisors.append((label, advisor))
        return label

    def act(self, action: dict, source: str = "player") -> dict:
        spec = ACTION_LIBRARY.get(self.mode)
        if spec is None:
            raise KeyError(f"no action library for mode '{self.mode}'")
        result = spec.handler(self.world, action)
        result = {"t": "action", "source": source, "action": action, "result": result,
                  "ts": time.time(), "step": len(self.ledger)}
        spec.gamify(self.player, result["result"])
        self.player.bump("actions")
        newly = self.player.evaluate_achievements()
        result["achievements"] = [a.achievement_id for a in newly]
        self.ledger.append(result)
        return result

    def run_collective(self, steps: int = 60, policy: Optional[Callable[[str, dict], dict]] = None) -> List[dict]:
        """Echtzeit-ähnlicher Loop: Advisors schlagen reihum Aktionen vor.

        `policy(mode, snapshot) -> action` ist der Fallback für LLM-freie Runs.
        """
        outcomes: List[dict] = []
        for i in range(min(steps, self.max_steps)):
            snap = self.world.snapshot()
            actor = "policy"
            action: Optional[dict] = None
            if self.advisors:
                label, adv = self.advisors[i % len(self.advisors)]
                try:
                    action = adv.decide(dict(snap))
                    actor = label
                except Exception as exc:  # A advisor failure must not kill the loop
                    self.ledger.append({"t": "advisor_error", "advisor": label, "error": str(exc)})
            if action is None and policy is not None:
                action = policy(self.mode, snap)
            if action is None:
                break
            outcomes.append(self.act(action, source=actor))
        return outcomes

    # ---------------- persistence: future intelligences can learn from this
    def save(self, path: str) -> None:
        payload = {"session_id": self.session_id, "mode": self.mode,
                   "player": json.loads(self.player.to_json()),
                   "final_world": self.world.snapshot(),
                   "ledger": self.ledger}
        with open(path, "w", encoding="utf-8") as fh:
            json.dump(payload, fh, ensure_ascii=False, indent=1)

    @classmethod
    def load(cls, path: str) -> "GameSession":
        with open(path, "r", encoding="utf-8") as fh:
            d = json.load(fh)
        s = cls(mode=d["mode"], player=PlayerState.from_json(json.dumps(d["player"])))
        s.ledger = d.get("ledger", [])
        return s


# ------------------------------------------------- eingebaute Beispiel-KI ----

@dataclass
class HeuristicAdvisor:
    """Einfache nutzwertbasierte Strategie – Referenz dafür, wie jede LLM
    Advisor-Interface nutzen kann (und wo sie themselves einsetzen könnte)."""
    name: str = "heuristic-01"

    def decide(self, snap: dict) -> dict:
        mode = snap.get("mode")
        if mode == "settler":
            inv = snap.get("inventory", {})
            if inv.get("planks", 0) >= 4 and "workbench" not in snap.get("stations", []):
                return {"op": "build", "x": 0, "y": 0, "building": "workbench"}
            return {"op": "tick"}
        if mode == "tower_defense":
            if snap.get("wallet", 0) >= 60:
                x = 4 + (snap.get("towers", 0) % 10)
                return {"op": "place_tower", "x": x, "kind": "tower"}
            if snap.get("enemies", 0) == 0:
                return {"op": "wave"}
            return {"op": "step"}
        if mode == "cannon_duel":
            wind = (snap.get("wind") or [0.0])[0]
            angle = 45 - wind
            return {"op": "fire", "team": 0, "angle": angle, "power": 27}
        return {"op": "advance"}
