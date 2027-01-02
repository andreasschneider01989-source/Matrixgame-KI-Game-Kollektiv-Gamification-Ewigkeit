# Matrixgame Life3D module v0.1.0 / standalone UI v0.1.1

A versioned, additive 3D teaching-model module for Infinity Canvas 0.4.9.

## Immediate start
Open the standalone HTML from the delivered v0.1.1 bundle. Its engine and 3D camera adapter are embedded. It requires no adjacent script files, network access or installation. It displays the four-cell tetrahedron immediately at a useful default zoom (3.8x).

## Reusable module
- `life3d-engine.js`: deterministic world state, cell entities, stage transitions, contact graph, dimensionless packing solver and event log.
- `infinity-zoom-3d-adapter.js`: perspective projection, camera orbit, pan, zoom and entity picking.
- `life3d-world-snapshot.schema.json`: versioned portable cell/world representation.
- `module-manifest.json`, `sources.json` and `examples/four-cell.synthetic.json`.
- `tests/`: Node.js checks.

## Scientific status
MODEL / educational geometry. Display coordinates are arbitrary; no micrometre calibration. Morula/blastocyst counts are representative view objects. The soft-sphere/adhesion solver is dimensionless and is not measured cellular biophysics. Human in-vitro evidence is not silently generalized to developmental totipotency to a person.

Primary sources: [Van de Velde 2008](https://pubmed.ncbi.nlm.nih.gov/18503052/), [Tetrahedral 4-cell study 2014](https://pubmed.ncbi.nlm.nih.gov/24522985/), [Human preimplantation single-cell atlas 2016](https://pubmed.ncbi.nlm.nih.gov/27062923/), [Nature conserved TE program 2020](https://www.nature.com/articles/s41586-020-2759-x).
