# Matrixgame Cross-Game Vertical Slice v0.1

A small, dependency-free reference implementation showing how one route-reasoning QuestSpec can be applied to both a 2D grid and an Infinity Canvas-style graph.

- Design: `docs/VERTICAL_SLICE_GRID_CANVAS_V0_1.md`
- Contracts: `schemas/quest-spec.v0.1.schema.json`, `schemas/run-record.v0.1.schema.json`, `schemas/quest-event.v0.1.schema.json`
- Quest: `examples/route-transfer-quest.v0.1.json`
- Synthetic fixtures: `examples/route-transfer-fixture.v0.1.json`
- Shared solver and adapters: `src/route_core.py`
- Synthetic run record: `examples/route-run-record.v0.1.json` (not a measured human or production run)
- Synthetic ordered event ledger: `examples/route-event-ledger.v0.1.json`
- Tests: `tests/test_vertical_slice.py`
- CI: `.github/workflows/cross-game-vertical-slice.yml`

The reference suite currently contains 10 dependency-free checks covering both adapters, deterministic tie-breaking, invalid inputs, non-punitive scoring and run provenance. GitHub Actions repeats these checks and parses every JSON asset in this package. Its sparse checkout intentionally excludes unrelated legacy root filenames that exceed common filesystem limits.

Run:

```bash
python research/cross-game-vertical-slice/tests/test_vertical_slice.py
```

Status remains PROPOSED / REFERENCE until the adapters are connected to the actual Java grid and Canvas export contracts. No canonical game state, compiler, Model IR or event store is duplicated.
