# Change log — 0.4.9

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
- Added `GentleRoutineApp`: local user-controlled routines, optional focus timer, neutral skip/pause, and manual forecast history with no streaks or notifications.
- Added the conditional radial-flux dimensional baseline and separate `2^3=8`, `3^3=27` cube-count checks.
- Added research-graph cards for the routine, conditional inverse-square derivation, cube counts, and NIST electron-mass reference; the one-sixth proposal stays an open hypothesis.
- Added the recurring Quest Discovery Agent as a graph node connected to source linking and ProjectPlanner. Its scheduled cycle gathers public issue and arXiv metadata, then leaves estimates and code changes for review.

## Verification

- Matrix Core compiled 30 source and test files with Java 21; all 10 commons, 24 ProjectPlanner, 18 GentleRoutine, and 8 gravity-baseline checks passed.
- Infinity Canvas passed 40/40 tests, including explicit checks for routine, physics, and public-source agent status.
- Quest Discovery Agent passed 6 Python standard-library self-checks locally; it uses no third-party package.
- `GentleRoutineApp` started in a temporary local profile. The Windows visual-inspection helper timed out, so no visual-layout result is claimed.
- The repository-level GitHub Actions workflow runs the Matrix Core, planning, and Canvas suites on relevant pushes and pull requests.

## Limits

- Seeded simulations establish behavior only inside their specified model and parameter ranges.
- A graph link or PageRank-like score is not a truth score or evidence of causality.
- The priority score depends on supplied value points, probability, and effort estimates; it is a transparent heuristic, not a guarantee or calibrated personal forecast.
- Personal planning with euros, work hours, or real habitat yields remains future work; real input data must have explicit units and provenance.
