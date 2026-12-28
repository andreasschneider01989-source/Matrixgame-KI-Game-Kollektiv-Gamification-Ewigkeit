# Matrixgame Cross-Game Vertical Slice v0.1

A small, dependency-free reference implementation showing how one route-reasoning QuestSpec can be applied to both a 2D grid and an Infinity Canvas-style graph.

- Design: `docs/VERTICAL_SLICE_GRID_CANVAS_V0_1.md`
- Contract: `schemas/quest-spec.v0.1.schema.json`
- Quest: `examples/route-transfer-quest.v0.1.json`
- Synthetic fixtures: `examples/route-transfer-fixture.v0.1.json`
- Shared solver and adapters: `src/route_core.py`
- Tests: `tests/test_vertical_slice.py`

Run:

```bash
python research/cross-game-vertical-slice/tests/test_vertical_slice.py
```

Status remains PROPOSED / REFERENCE until the adapters are connected to the actual Java grid and Canvas export contracts. No canonical game state, compiler, Model IR or event store is duplicated.
