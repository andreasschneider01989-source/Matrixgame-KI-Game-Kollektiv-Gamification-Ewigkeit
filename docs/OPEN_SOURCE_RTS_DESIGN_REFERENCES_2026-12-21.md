# Open-source RTS design references — inspiration only

Reviewed 21 December 2026. These are patterns to evaluate, not code or asset dependencies. Do not copy third-party art, sound or source without checking its licence and attribution requirements.

## OpenRA

OpenRA documents a data-driven engine, an entity-component-system architecture, map scripting and mod support. Its player-facing improvements include selectable control schemes, hotkeys, production queues, attack-move, unit stances, fog-of-war, capturable tech structures, veterancy, replays and observer support. Its mapping guide describes an in-game map editor with direct manipulation, zoom and pan.

Useful Matrixgame adaptations:

1. Keep scenario configuration data-driven and versioned rather than hard-coding every map.
2. Add attack-move, stances and waypoint queues as explicit command states.
3. Make knowledge explicit: observed, remembered and unknown.
4. Treat replays and observer views as first-class reproducibility tools.

Sources:
- OpenRA project: https://github.com/OpenRA/OpenRA
- OpenRA Book: https://www.openra.net/book/index.html
- Player-facing features: https://www.openra.net/about/
- Mapping guide: https://github-wiki-see.page/m/OpenRA/OpenRA/wiki/Mapping

## Mindustry

Mindustry combines automation, tower defence and RTS mechanics. Its project emphasizes programmable/automated production, units, waves and sandbox play. A public overview of its 2026 v8 release describes improvements including unit pathfinding, command queuing and a map editor.

Useful Matrixgame adaptations:

1. Add production-chain inspection and bottleneck overlays.
2. Add explicit unit command queues instead of replacing all pending movement orders.
3. Use opt-in waves and environmental events as scenario challenges.
4. Build a map editor with deterministic spawn/resource placement.

Sources:
- Mindustry source repository: https://github.com/Anuken/Mindustry
- Public v8 feature overview: https://www.gamingonlinux.com/2026/04/after-years-in-development-v8-of-the-factory-management-rts-mindustry-is-out/

## Matrixgame synthesis

The most useful combination is OpenRA-style transparent orders, map editing, replay and information visibility; Mindustry-style production chains, automation, command queues and wave scenarios; and Matrixgame's existing seeded multi-civilization world, environmental model, resource/energy ledgers, strategy advisor, combat quests and explainable AI.

External links are project references only. No external code or assets are included in this tactical module.
