"""Tests für matrixgame_lab – laufen mit `pytest tests/test_matrixgame_lab.py`."""
import json
import math
import os
import sys

sys.path.insert(0, os.path.join(os.path.dirname(__file__), ".."))

from matrixgame_lab import (Body, CraftingState, GameSession, HeuristicAdvisor,
                            PlayerState, SettlerWorld, TowerDefenseWorld,
                            CannonDuelWorld, MeleeSkirmishWorld, Unit,
                            auto_combat_round, collide_all, diminishing_reward,
                            quickstart, utility_pick, level_from_xp, xp_for_level)
from matrixgame_lab.physics import (ballistic_step, resolve_circle_collision,
                                    register_force, apply_forces, v_len, v_sub)
from matrixgame_lab.units import expected_damage, in_range


# ------------------------------------------------------------------ Physik --

def test_head_on_elastic_collision_exchanges_velocity():
    a = Body("a", position=(0.0, 0.0), velocity=(2.0, 0.0), mass=1.0, radius=0.5, restitution=1.0)
    b = Body("b", position=(0.8, 0.0), velocity=(-2.0, 0.0), mass=1.0, radius=0.5, restitution=1.0)
    events = collide_all([a, b])
    assert events and events[0][0] == "a"
    # equal masses, e=1 → velocities swap
    assert abs(a.velocity[0] - (-2.0)) < 1e-9
    assert abs(b.velocity[0] - 2.0) < 1e-9


def test_momentum_is_conserved_in_collision():
    a = Body("a", position=(0.0, 0.0), velocity=(3.0, 0.0), mass=2.0, radius=0.6, restitution=0.5)
    b = Body("b", position=(1.0, 0.0), velocity=(0.0, 0.0), mass=3.0, radius=0.6, restitution=0.5)
    p_before = (a.momentum()[0] + b.momentum()[0], a.momentum()[1] + b.momentum()[1])
    collide_all([a, b])
    p_after = (a.momentum()[0] + b.momentum()[0], a.momentum()[1] + b.momentum()[1])
    assert abs(p_before[0] - p_after[0]) < 1e-9
    assert abs(p_before[1] - p_after[1]) < 1e-9


def test_no_collision_when_apart():
    a = Body("a", position=(0.0, 0.0), radius=0.5)
    b = Body("b", position=(10.0, 0.0), radius=0.5)
    assert resolve_circle_collision(a, b) is None
    assert collide_all([a, b]) == []


def test_registered_gravity_force_changes_velocity():
    register_force("_test_grav", lambda body, dt: (0.0, -10.0))
    b = Body("g", position=(0.0, 5.0), velocity=(1.0, 0.0))
    apply_forces([b], dt=0.5, enabled=["_test_grav"])
    assert b.velocity[1] == -5.0
    assert b.velocity[0] == 1.0


def test_ballistic_arc_returns_to_ground():
    pos, vel = (0.0, 0.0), (10.0, 10.0)
    peak = 0.0
    for _ in range(400):
        pos, vel = ballistic_step(pos, vel, (0.0, -10.0), 0.0, 0.02)
        peak = max(peak, pos[1])
        if pos[1] <= 0:
            break
    assert peak > 3.0 and pos[0] > 5.0


def test_utility_pick_deterministic_and_softmax():
    assert utility_pick(["a", "b"], [1.0, 2.0]) == "b"
    picks = {utility_pick(["a", "b", "c"], [1, 2, 3], temperature=2.0) for _ in range(50)}
    assert "c" in picks  # softmax explores; best option appears


# ------------------------------------------------------------ Einheiten ----

def test_melee_cannot_hit_from_far_and_ranged_can():
    attacker = Unit(unit_id="m", weapon="sword", position=(0.0, 0.0))
    far = Unit(unit_id="f", team=1, position=(50.0, 0.0))
    near = Unit(unit_id="n", team=1, position=(1.0, 0.0))
    assert not in_range(attacker, far) and in_range(attacker, near)
    archer = Unit(unit_id="r", weapon="bow", position=(0.0, 0.0))
    assert in_range(archer, Unit(unit_id="x", team=1, position=(10.0, 0.0)))


def test_expected_damage_positive_and_status_modifies():
    a = Unit(unit_id="a", attack=1.0, weapon="sword")
    t = Unit(unit_id="t", team=1, position=(1.0, 0.0))
    base = expected_damage(a, t)
    assert base > 0
    t.apply_status("shielded", 5.0)
    assert expected_damage(a, t) < base


def test_auto_combat_produces_events_and_damage():
    units = [Unit(unit_id="A", team=0, weapon="sword", position=(0.0, 0.0)),
             Unit(unit_id="B", team=1, weapon="sword", position=(1.0, 0.0))]
    events = auto_combat_round(units)
    assert any(e["t"] == "attack" for e in events)
    assert any(not u.alive or u.hp < u.max_hp for u in units)


def test_unit_json_roundtrip():
    u = Unit(unit_id="u1", archetype="archer", weapon="bow")
    u.gain_xp(600)
    u.apply_status("inspired", 3.0)
    back = Unit.from_dict(json.loads(json.dumps(u.to_dict())))
    assert back.unit_id == "u1" and back.level == u.level and back.has("inspired")


# ------------------------------------------------------- Gamifizierung -----

def test_xp_level_monotonic_and_serialization():
    p = PlayerState(player_id="hero")
    before, after = p.add_xp(xp_for_level(1) * 3)
    assert after > before == 1
    restored = PlayerState.from_json(p.to_json())
    assert restored.total_xp == p.total_xp and restored.level == p.level


def test_streak_logic():
    p = PlayerState(player_id="s")
    assert p.touch_streak("2026-12-25") == 1
    assert p.touch_streak("2026-12-26") == 2
    assert p.touch_streak("2026-12-28") == 1  # gap resets


def test_achievements_unlock_once_with_xp():
    p = PlayerState(player_id="ach")
    p.stats["attacks_hit"] = 5
    newly = p.evaluate_achievements()
    ids = [a.achievement_id for a in newly]
    assert "first_blood" in ids
    xp_after_first = p.total_xp
    again = p.evaluate_achievements()
    assert all(a.achievement_id not in ids for a in again)
    assert p.total_xp >= xp_after_first


def test_diminishing_reward_floor():
    vals = [diminishing_reward(100, n) for n in range(1, 50)]
    assert vals[0] == 100 and vals == sorted(vals, reverse=True)
    assert min(vals) >= 20


# ------------------------------------------------------------ Crafting -------

def test_craft_chain_workbench_to_sword():
    c = CraftingState()
    c.gather("wood", 6)
    ok, _ = c.craft("planks")          # needs wood -> 2 planks
    assert ok
    ok, _ = c.craft("planks")          # -> 4 planks total (workbench costs 4)
    assert ok
    c.gather("stone", 4)
    ok, msg = c.craft("workbench")
    assert ok, msg
    assert "workbench" in c.stations


def test_craft_failure_reports_missing():
    c = CraftingState()
    ok, msg = c.craft("sword")
    assert not ok and "fehlende Ressourcen" in msg


# --------------------------------------------------------------- Modi ------

def test_settler_economy_tick_gains_resources():
    w = SettlerWorld(seed=1)
    w.claim(0, 0)
    gained = w.step()["gained"]
    assert sum(gained.values()) >= 1


def test_tower_defense_kills_enemy_or_progresses():
    w = TowerDefenseWorld()
    w.spawn_wave()
    w.place_tower(1.0)
    start_enemies = len(w.enemies)
    for _ in range(80):
        w.step(dt=0.5)
    assert len(w.enemies) < start_enemies or w.wallet != 60


def test_cannon_duel_eventually_resolves_shell():
    w = CannonDuelWorld(seed=5)
    w.fire(0, angle_deg=45, power=27)
    for _ in range(400):
        w.step(dt=0.05)
        if w.winner() is not None or not w.shells:
            break
    assert any(e["t"] in ("hit", "miss") for e in w.log)


def test_melee_skirmish_finds_winner_or_progress():
    w = MeleeSkirmishWorld(per_team=4, seed=2)
    for _ in range(60):
        w.advance()
        if w.team_of_winner() is not None:
            break
    snap = w.snapshot()
    assert snap["round"] >= 1
    assert snap["winner"] is None or snap["winner"] in (0, 1)


# -------------------------------------------------------- Realtime/LLM -----

def test_session_ledger_and_save_load(tmp_path):
    s = quickstart(mode="settler", player_id="tester")
    s.run_collective(steps=12)
    assert len(s.ledger) >= 10
    assert all(row["t"] == "action" for row in s.ledger[:5])
    path = str(tmp_path / "session.json")
    s.save(path)
    loaded = GameSession.load(path)
    assert loaded.player.player_id == "tester"
    assert loaded.player.stats.get("ticks", 0) >= 1


def test_advisor_protocol_custom_ai():
    class Scripted:
        name = "scripted"
        def __init__(self): self.calls = 0
        def decide(self, snap):
            self.calls += 1
            return {"op": "claim", "x": self.calls % 5, "y": self.calls % 5}
    s = GameSession(mode="settler", player=PlayerState(player_id="p"))
    adv = Scripted()
    s.attach_advisor(adv)
    s.run_collective(steps=6)
    assert adv.calls == 6


def test_heuristic_advisor_plays_td():
    s = GameSession(mode="tower_defense", player=PlayerState(player_id="ai"))
    s.attach_advisor(HeuristicAdvisor())
    s.run_collective(steps=40)
    snap = s.world.snapshot()
    assert snap["towers"] >= 1
