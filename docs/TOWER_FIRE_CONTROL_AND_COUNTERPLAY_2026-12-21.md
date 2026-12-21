# Matrixgame Tower Fire-Control and Counterplay Reference

Date: 2026-12-21
Status: isolated reference module, stacked on the late-game combat PR; not yet connected to the 0.4.5 Swing runtime.

## Why this increment exists

In MatrixgameInfinityCanvas2 0.4.5, towerPass() applies 0.035 * structureMass damage on every tick to every hostile unit inside tower range. A 36 ME tower therefore deals 1.26 HP/tick to all hostiles in its 148-unit radius. There is no target cap or firing interval. Several towers can therefore impose effectively unlimited simultaneous area damage.

The fire-control reference changes the shape of the rule without silently reducing a tower's average damage against one target: with an 8-tick fire interval, a 36 ME tower deals one 10.08-HP volley every 8 ticks. Its average remains 1.26 HP/tick against one selected target, while other units are not automatically damaged by that same volley.

## Included behavior

- One target per volley by default; profiles can declare a bounded target cap of up to eight.
- A finite, deterministic fire interval.
- Team and ally protection supplied by the runtime adapter; the tower's own team is always excluded.
- Priority classes: siege, builder, soldier, scout, economy.
- Range filtering, wounded-target preference, distance tie-break and stable ID tie-break.
- Re-evaluation after cooldown, so destroyed or departed targets do not remain locked forever.
- Empty scans do not waste a firing interval.
- Strictly increasing simulation ticks prevent accidental double fire during duplicate tick processing.
- Duplicate target IDs are ignored.

## Balance interpretation

This model preserves the old tower's single-target mean damage rate. It does not preserve the old total damage against a group: that is intentional. The number of simultaneously threatened targets is now controlled by the target cap and the number of towers. A later adapter can try different caps and firing intervals in controlled seed batches.

Damage per volley remains a game-health mapping. It is not a projectile's physical energy calculation. The runtime adapter should debit the energy budget once per volley (for the existing 0.3 energy-per-damage convention, shot.damage() * 0.3) and log tower, target, tick and damage for replay.

## Runtime adapter plan

1. Add one TowerFireControlCore.Controller per active tower, keyed by stable building ID.
2. Each simulation tick build an immutable target snapshot for each tower, including units in range and excluding the tower's own team and allies.
3. Call Controller.tick(...); apply each returned Shot exactly once to the target's HP and energy ledger.
4. Remove controller state when a tower is destroyed; initialize it when a tower becomes operational.
5. Keep the legacy all-target AOE rule behind a comparison setting until batch tests pass.
6. Run fixed seeds with one, two and six civilizations; measure match length, tower damage received, unit survival, destroyed towers, mass drift, energy-budget drift and tick performance.

## Suggested player-facing teaching loop

- Observe: inspect tower range, target cap and next fire tick.
- Protect: keep builders and siege units behind a soldier screen.
- Exploit: use a coordinated squad to divide a tower's attention and attack during its cooldown.
- Adapt: research siege range or build forward defenses if the front is blocked.
- Counter: unlock interception only after finite-flight projectiles are integrated.

The Inspector should display the active target, cooldown and fire-control rationale. This makes the AI's tactical choice observable instead of mysterious.

## Interactive learning artifact

Open examples/tower-fire-control-lab.html in a modern browser. It runs the legacy all-target rule and the limited-fire-control rule side by side, with controls for soldier count, tower count, fire interval and soldier HP. The experiment is intentionally deterministic and simplified so a learner can change one parameter, step the model and compare the outcome. It is an illustration of the rule difference, not a full runtime replay or empirical physics model.

## Limitations

- This is not a projectile simulation and does not model line of sight, cover, interception or ballistic trajectories.
- Priority weights are transparent game heuristics, not empirical military doctrine.
- The ally set is provided by the caller; diplomacy remains authoritative in the main world model.
- The module is not yet wired into MatrixgameInfinityCanvas2 0.4.5. No claim is made that the observed runtime behavior has changed.
- All distances, mass, health and ticks are Matrixgame units; no SI calibration is implied.
