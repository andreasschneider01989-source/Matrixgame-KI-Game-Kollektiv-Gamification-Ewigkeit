# Change log — 0.4.7

## Production-loop research map

- Added the existing Matrix Core commons loop to the Infinity research graph: observation, agent decision, action, resource harvest, logistic regrowth, feedback, and learning.
- Added the N-Max-Max objective and model-only Arena results. The graph records that the mixed-population hypothesis is refuted in those runs and that reciprocity outperforms N-Max-Max on E4 welfare in the specified model.
- Added a clearly planned, not implemented, private work/money/habitat scenario node.
- Mapped the supplied Software Engineering lectures to measurable requirements, risk/resource planning, work breakdown, dependencies, monitoring, acceptance tests, and CI.
- Added a research link-graph note: PageRank-like centrality helps discovery, while source quality, provenance, relevance, freshness, and counterevidence remain separate.
- Added repository-level GitHub Actions CI for Matrix Core tests and Infinity Canvas self-tests.
- Made the Matrix Core test script invoke its build script through Bash so CI does not depend on executable-bit metadata.
- Added a Matrix Core `ProjectPlanner` for user stories, causal IO steps, acceptance tests, timeboxes, forecast revisions, expected-value-per-hour ranking, and post-outcome Brier scores.
- Added Waterfall, V-model, and Iterative phase profiles, a JSON Schema, and a synthetic quest fixture. Personal story content remains local-only.
- Added a planner node and links to the Infinity research graph without replacing the main game class.

## Verification

- Matrix Core compiled 23 source and test files with Java 21; all 10 commons checks and 24 ProjectPlanner checks passed.
- Infinity Canvas 0.4.7 passed 35/35 self-tests; `ResearchWorkspace.main()` launched successfully.
- The repository-level GitHub Actions workflow runs the Matrix Core, ProjectPlanner, and Infinity Canvas suites on relevant pushes and pull requests.

## Limits

- Seeded simulations establish behavior only inside their specified model and parameter ranges.
- A graph link or PageRank-like score is not a truth score or evidence of causality.
- The priority score depends on supplied value points, probability, and effort estimates; it is a transparent heuristic, not a guarantee or calibrated personal forecast.
- Personal planning with euros, work hours, or real habitat yields remains future work; real input data must have explicit units and provenance.
