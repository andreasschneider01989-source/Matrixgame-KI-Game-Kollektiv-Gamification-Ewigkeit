# BoulderDash → WorldSnapshot → Infinity Canvas

**Date:** 2026-12-01  
**Status:** additive integration specification and synthetic contract fixture  
**Mode:** EXPLORATORY adapter; existing game and Canvas branches remain untouched

## Decision

BoulderDash is the first Java source selected for the read-only WorldSnapshot bridge requested by the project owner. The existing `GameModel` remains the only authority for simulation state. This document does not replace the game, its editor, the variable projection, or either existing Canvas prototype.

## Verified source facts

The Phase 3 BoulderDash source exposes:
- `GameConfig`: width, height, seed, dirt density, rock/gem counts, collection target, tick interval and real-time mode.
- `GameModel`: map, entities, player, score, ticks, collected gems, required gems, game-over state and active configuration.
- Entity types: `PLAYER`, `ROCK`, `GEM`, `EXIT`; entities have grid coordinates and symbolic variables.
- Analysis axes: grid X/Y, energy, motivation, cooperation, stress, health, score and age.
- Existing UI tabs: Spielwelt, Variablen-Canvas and Level-Editor.

The variables `energy`, `motivation`, `cooperation`, `stress` and `health` are currently game-model values. They are not clinical measurements, validated wellbeing instruments or statements about a real person.

The existing Canvas MVP (PR #70) supports typed objects `Mission`, `Quest`, `KnowledgeNode`, `Evidence`, `SimulationRun` and `Agent`, plus pan/zoom, selection, inspector, search and JSON import/export. Its current object `x/y` values are editable layout coordinates. They must not be confused with BoulderDash grid coordinates.

The separate Infinite Explorer (PR #85) is another browser prototype. It is not yet a live adapter to the Java GameModel. Reconcile both prototypes before choosing a final shared renderer; do not silently merge or replace either.

## Snapshot boundary

The adapter reads a consistent GameModel state and emits a versioned JSON document. It must not:
- call gameplay actions or advance ticks;
- mutate the GameModel;
- infer clinical or personal attributes;
- treat Canvas dragging or zooming as a game-world command;
- duplicate game physics in JavaScript.

Recommended envelope:
- `schemaVersion`, `snapshotId`, `runId`, `tick`, `modelVersion`;
- `configuration` with seed and game parameters;
- `status` with score, gems collected/required and game-over state;
- `entities[]` with stable ID, entity type and canonical grid position;
- `variables[]` with name, value, unit (or explicit `GAME_UNIT` / `DIMENSIONLESS`) and semantic note;
- `provenance` with source class, engine version, seed and epistemic status.

For the first Canvas-compatible slice, wrap the snapshot in one `SimulationRun` object. Keep canonical grid positions under `snapshot.entities[].gridPosition`; keep Canvas `x/y` solely as presentation coordinates. Do not mislabel rocks or gems as AI agents merely to fit the current six-type Canvas vocabulary. A dedicated `WorldEntity` type is a later schema change requiring its own validation and migration tests.

## Synthetic fixture

`research/examples/boulderdash-worldsnapshot.v1.synthetic.json` uses the small deterministic empty-model configuration already present in the BoulderDash self-test: 12×10, seed 7, no generated rocks or gems, player at (1,1), exit at (10,8), tick 0 and score 0. The fixture is synthetic and illustrative; it is not a captured live run.

## Implementation sequence

1. Add a package-local Java exporter that reads (but never mutates) the existing `GameModel`.
2. Add deterministic export tests: same state → identical canonical snapshot; moving one entity changes only the corresponding state; export does not change tick, score, map or entity values.
3. Validate required fields, stable IDs, supported entity types, finite numeric values and explicit units/semantic labels.
4. Add a Canvas import adapter that displays the snapshot and its provenance in the existing inspector.
5. Keep layout coordinates in a separate view-state layer; save/load must preserve the canonical snapshot unchanged.
6. Only after the MVP is verified, consider a typed `WorldEntity` extension and richer grid rendering.

## Reuse and dependencies

- BoulderDash Phase 1–3 and Phase 2A–2G: preserve the stacked review order and tested behavior.
- Q84.1 benchmark: retain the fixed-seed baseline; do not claim a speedup without a comparable run.
- Issue #97: Java snapshot → LUMINI → Infinity Canvas; this document records the selected Java source.
- PR #70: local-first typed Canvas MVP; inspect its current schema before extending it.
- PR #85: separate Infinite Explorer prototype; compare rather than duplicate.
- Quest 009 / PR #96: existing deterministic soil/surface-water and plant-growth model. Reuse it; do not implement a second hydrology engine.
- Quest 014 / PR #87: separate 120-day water-balance experiment. Keep its experiment semantics distinct.

## Acceptance criteria

- Existing BoulderDash self-tests and phase-scoped CI remain green.
- Export is read-only and deterministic.
- Snapshot schema version, IDs, units, provenance and epistemic status survive JSON round-trip.
- Canvas inspection displays the snapshot without changing canonical simulation state.
- Grid coordinates and view coordinates are separate.
- Symbolic game variables are not described as medical or real-world measurements.
- Manual Windows GUI and browser verification are reported separately from automated tests.

## Evidence status

- **FACT:** source structures and behavior listed above are present in the inspected BoulderDash Phase 3 branch and Canvas prototype branches.
- **MODEL:** the proposed snapshot envelope and synthetic example.
- **HYPOTHESIS:** a single `SimulationRun` wrapper is the lowest-risk first Canvas integration.
- **OPEN:** final shared Canvas choice, WorldSnapshot schema version ownership, and manual desktop/browser verification.
- **FICTION:** none in this technical contract.

## Definition of done

A deterministic read-only Java snapshot can be exported, validated, loaded in the existing Canvas MVP and inspected without changing the source simulation. No existing game feature, data file, branch or history is removed.
