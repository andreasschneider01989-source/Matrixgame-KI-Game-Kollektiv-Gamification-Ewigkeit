# Infinity Canvas tactical expansion 0.9.0

## Goal

Add more meaningful choices to the Matrixgame RTS without replacing its seeded world or mixing physical analogies with measured reality. The package uses deterministic, bounded game-model values.

## Reusable Java core in this PR

matrixgame.tactics.StrategicOperationsCore provides:

- Five spawn layouts for 1–6 civilizations: radial, opposing fronts, triad, clustered alliances and corridor lanes.
- Six weather profiles with bounded movement, growth, visibility, gravity and wind parameters.
- Five terrain classes with movement and regeneration multipliers.
- Five formation geometries: wedge, line, column, ring and screen.
- An explainable strategy scorer ranking defend, resupply, research, expand, restore and diplomacy.
- Seeded continuous terrain sampling and deterministic periodic wind.

All signals passed to the strategy advisor are normalized in [0,1]. It returns the full ranked list, a bounded confidence indicator and a rationale. It does not issue world mutations.

## Local packaged runtime

The accompanying locally tested 0.9.0 Eclipse archive integrates these concepts with the existing Infinity Canvas runtime and also includes:

- Scenario / civilization count / victory goal controls.
- Weather and optional terrain-physics controls.
- Formation group movement and Attack-Move for combat roles.
- Keyboard controls: Space, N, R, V, 1–6, Ctrl+E.
- A strategy-lab inspector tab and retained combat quests / bounded tower fire-control.

The runtime adapter is distributed in the complete project archive. This PR focuses on publishing the reusable tactical core and its deterministic tests as a reviewable repository increment; it does not claim that the full Swing application source has already been moved into the repository's canonical source tree.

## Validation

StrategicOperationsSelfTest performs 445 checks across spawn layouts, terrain/weather sampling, formation geometry, and adaptive intent ranking. The locally packaged application separately passed 81 integrated runtime tests; tower fire-control passed 20 assertions and combat quests passed 25 assertions.

## Model boundaries

- Terrain, weather, wind, gravity and movement factors are game parameters, not measured Earth conditions.
- The advisor's confidence is a score-separation indicator, not a calibrated probability of strategic success.
- Current combat, energy and projectile abstractions remain game mechanics unless independently calibrated.
- A future save/replay implementation must serialize seed, spawn layout, environment settings, diplomacy, strategy settings and command events.

## Next implementation priorities

1. Waypoint queues with append, replace and cancel semantics.
2. Aggressive, defensive, hold and escort stances.
3. Scenario editor and versioned JSON map contracts.
4. Fog-of-war with observed / remembered / unknown states.
5. Deterministic save/load and replay checkpoints.
6. Matched-seed agent tournaments with objective, resource, ecological and compute-cost metrics.
