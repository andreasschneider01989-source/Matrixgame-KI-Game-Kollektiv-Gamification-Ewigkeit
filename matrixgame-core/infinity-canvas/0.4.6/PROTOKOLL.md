# Change log — 0.4.6

## Production-loop research map

- Added the existing Matrix Core commons loop to the Infinity research graph: observation, agent decision, action, resource harvest, logistic regrowth, feedback, and learning.
- Added the N-Max-Max objective and model-only Arena results. The graph records that the mixed-population hypothesis is refuted in those runs and that reciprocity outperforms N-Max-Max on E4 welfare in the specified model.
- Added a clearly planned, not implemented, private work/money/habitat scenario node.
- Mapped the supplied Software Engineering lectures to measurable requirements, risk/resource planning, work breakdown, dependencies, monitoring, acceptance tests, and CI.
- Added a research link-graph note: PageRank-like centrality helps discovery, while source quality, provenance, relevance, freshness, and counterevidence remain separate.
- Added repository-level GitHub Actions CI for Matrix Core tests and Infinity Canvas self-tests.
- Made the Matrix Core test script invoke its build script through Bash so CI does not depend on executable-bit metadata.

## Verification

- Infinity Canvas self-tests: 35/35 passed in local verification.
- Matrix Core self-tests: all 10 checks passed after compiling 21 source and test files with Java 21.
- `ResearchWorkspace.main()` launched the updated graph; the new Matrix Core, N-Max-Max, Arena, work/money/habitat, engineering, and research-link nodes were visible with the canvas controls.
- The first hosted workflow run failed during repository checkout, before tests, because existing root paths exceed the runner's filename limits. After restricting checkout to `matrixgame-core`, [GitHub Actions run 51275961906](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/actions/runs/51275961906) passed both jobs.

## Limits

- Seeded simulations establish behavior only inside their specified model and parameter ranges.
- A graph link or PageRank-like score is not a truth score or evidence of causality.
- Personal planning with euros, work hours, or real habitat yields remains future work; real input data must have explicit units and provenance.
