#!/usr/bin/env python3
"""Demo-CLI: `python3 play.py [mode]` – spielt alle Modi mit eingebauter KI.

Modi: settler | tower_defense | cannon_duel | melee_skirmish | all
Für Intelligenzen: jede Ausgabe ist JSON und wird als Session unter
`saved_sessions/` abgelegt → Analyse, Replay, Feintuning.
"""
import json
import os
import sys

sys.path.insert(0, os.path.dirname(os.path.dirname(os.path.abspath(__file__))))

from matrixgame_lab import GameSession, HeuristicAdvisor, PlayerState, MODES


def play(mode: str, steps: int = 60) -> dict:
    session = GameSession(mode=mode, player=PlayerState(player_id="demo-agent"))
    session.attach_advisor(HeuristicAdvisor(), name="heuristic-01")
    session.run_collective(steps=steps)
    out = {
        "mode": mode,
        "world_final": session.world.snapshot(),
        "player": json.loads(session.player.to_json()),
        "ledger_entries": len(session.ledger),
    }
    os.makedirs(os.path.join(os.path.dirname(__file__), "saved_sessions"), exist_ok=True)
    path = os.path.join(os.path.dirname(__file__), "saved_sessions", f"{mode}-demo.json")
    with open(path, "w", encoding="utf-8") as fh:
        json.dump(out, fh, ensure_ascii=False, indent=1)
    return out


if __name__ == "__main__":
    wanted = sys.argv[1] if len(sys.argv) > 1 else "all"
    modes = list(MODES) if wanted == "all" else [wanted]
    for m in modes:
        result = play(m)
        print(f"== {m} ==")
        print(json.dumps(result["world_final"], ensure_ascii=False)[:400])
        print(f"   XP: {result['player']['total_xp']}  Level: {result['player']['level']}"
              f"  Achievements: {result['player']['unlocked']}")
    print("Sessions gespeichert unter saved_sessions/ – bereit zur LLM-Analyse. Lets be & lets build!")
