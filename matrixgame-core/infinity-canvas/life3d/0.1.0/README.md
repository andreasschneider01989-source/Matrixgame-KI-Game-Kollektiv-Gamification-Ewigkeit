# Matrixgame Life3D × Infinity Zoom Canvas v0.1.0

A standalone, offline-capable 3D teaching model for early embryonic development, structured as an additive adapter to the existing Infinity Canvas architecture.

## Start
Open `web/life3d-infinity-canvas-v0.1.html` in a modern browser. No external JS dependencies.

## Module boundaries
- `life3d-engine-v0.1.js`: deterministic world state, cell entities, stage transitions, contact graph, dimensionless packing solver and event log.
- `infinity-zoom-3d-adapter-v0.1.js`: perspective projection, camera orbit, pan, zoom and entity picking.
- `life3d-world-snapshot.schema.json`: versioned portable cell/world representation.

The renderer only reads engine snapshots. The engine is independent of the renderer. `toInfinityCanvasSnapshot(world)` provides xyz entities and typed relations for future Java/Web adapters.

## Scientific status
MODEL / educational geometry. Display coordinates are arbitrary; no micrometre calibration. Morula/blastocyst counts are representative view objects. The soft-sphere/adhesion solver is dimensionless and is not measured cellular biophysics. Human in-vitro evidence is not silently generalized to developmental totipotency to a person.

Primary sources: [Van de Velde 2008](https://pubmed.ncbi.nlm.nih.gov/18503052/), [Tetrahedral 4-cell study 2014](https://pubmed.ncbi.nlm.nih.gov/24522985/), [Human preimplantation single-cell atlas 2016](https://pubmed.ncbi.nlm.nih.gov/27062923/), [Nature conserved TE program 2020](https://www.nature.com/articles/s41586-020-2759-x).

## Tests
Node.js 18+:
```bash
node tests/test_life3d_engine_v0.1.cjs
node tests/test_infinity_zoom_projection_v0.1.cjs
```
