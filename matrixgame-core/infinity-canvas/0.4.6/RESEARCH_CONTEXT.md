# Research context — Matrixgame Infinity Canvas 0.4.6

This handoff is for future contributors and AI agents. Read it with the repository-level `PRODUCTION_LOOP.md`, `RESEARCH_LINKING.md`, and this version's `README.md`. It preserves context when committed and consulted; it cannot guarantee automatic memory in a future model session.

## Shared working cycle

`question and measurable value → requirements and constraints → model and scenario → seeded simulation → measured result with evidence status → comparison with real outcomes → revised hypothesis`.

At each delivery step, define a testable use case and its acceptance test before or alongside implementation. Track objective, budget/time/resource constraints, risks, work packages, dependencies, milestone, and monitoring. Keep a feedback loop from tests and real outcomes into the next small change.

## Existing production loops

### Matrix Core 2.0 commons model

The core already implements `Observation → Agent.decide → Action → World.step → Feedback → Agent.learn`. Per tick, agents request harvest, actual take is limited by the shared stock, logistic regrowth is applied with seeded noise, and the next observation receives feedback. `NMaxMaxAgent` scores immediate harvest, collective regeneration, a resilience buffer, and stock/self risk. Its weights are model parameters, not physical constants.

The Arena report uses 200 fixed seeds. Within the specified model, pure N-Max-Max outlives and out-harvests Greedy; the 5/5 mixed-population lifetime hypothesis is refuted; and the simple reciprocity population has higher welfare than N-Max-Max in E4. These are reproducible model results only. They do not establish how people, economies, or habitats behave.

### Infinity Canvas 0.4.6

The research graph shows the Matrix Core loop, N-Max-Max, the Arena findings, the supplied Software Engineering guidance, a source-link graph, and a planned work/money/habitat scenario. The last item is explicitly marked `OPEN`, `E0`, and `PLANNED`: it is not an implemented personal budget or habitat simulator.

The Newton node remains a separate classical baseline. Its Monte Carlo interval describes variation in chosen inputs, not empirical uncertainty or probability that a physical hypothesis is true.

## Engineering and research rules

- Treat user goals as measurable use cases. A score only means what the named metric, units, timeframe, and constraints define.
- Keep objectives as a vector where practical (time, cash, resource stock, capacity, risk, and self-reported wellbeing). If a weighted single score is used, expose its weights and allow scenario comparison.
- Distinguish model verification (the code follows its specification) from validation (the model is suitable for the real use case). Simulation tests alone cannot establish real-world validity.
- Keep realization probability separate from model scores and project readiness. Use forecasts with stated targets, dates, methods, assumptions, and later outcomes; calibrate against historical results.
- Use PageRank-like graph centrality to help discover connected sources, never as a truth score. Store source authority/provenance, relevance, date, reproducibility, and counterevidence separately.
- Keep personal work, money, and habitat inputs local by default. Publish reusable code, schemas, and synthetic examples; do not put private scenario values into the public repo.

## Source notes

The supplied Software Engineering course, *Einführung in Software Engineering*, Richard Bubel and Dominic Scheurer, TU Darmstadt (2016), is relevant for project-plan contents and critical-path scheduling (merged PDF pp. 51–52), acceptance tests and continuous integration (pp. 73, 78), the requirements flow (pp. 114–115), measurable business value (p. 156), and test automation (p. 261). The slides are not copied into GitHub.

Current Internet sources and their intended use are listed in `matrixgame-core/RESEARCH_LINKING.md`. Search rank, citation count, and link centrality are discovery signals; each research claim still needs claim-level evidence and potential counterevidence.

## Next testable modules

1. A local scenario editor with typed resources and units, starting state, time horizon, activities, conversion rates, capacity limits, uncertainty ranges, and source/provenance fields.
2. Scenario comparison with a baseline, proposed plan, and stress case; show resource/time/cash tradeoffs without presenting one weight choice as objectively best.
3. Connect Matrix Core seed runs to the graph as experiments with parameters, seed range, metrics, effect sizes, uncertainty, and model-only status.
4. Validate personal or habitat models against observed data before using them to guide real decisions.
5. Improve source discovery with a graph index and query notes; audit relevance and counterevidence before promoting a claim.

## Verification state

Version 0.4.6 compiled with Java 21. All 35 Infinity Canvas self-tests and all 10 Matrix Core checks passed locally. The standalone research window launched and displayed the added graph nodes and controls. After restricting checkout to `matrixgame-core`, [GitHub Actions run 51275961906](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/actions/runs/51275961906) passed both jobs. Its initial attempt failed at checkout because legacy repository-root filenames exceed the runner's filename limits.
