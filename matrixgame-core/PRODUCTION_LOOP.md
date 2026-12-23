# Production loop: Matrix Core → Infinity Canvas → real feedback

## What already runs

The Matrix Core 2.0 commons model already implements a useful production and learning cycle:

```text
Observation → Agent.decide → Action → bounded harvest → logistic regrowth → Feedback → learn
```

For a remaining stock `x` after harvest, capacity `K`, growth rate `r`, and seeded relative noise `ε`, the current `Resource` model applies:

```text
growth(x) = r · x · (1 − x/K)
x_next = clamp(x + growth(x) · (1 + ε), 0, K)
```

The N-Max-Max agent scores short-term harvest, collective regeneration, a resilience buffer, and stock/self risk. Its weights are exposed assumptions. They are not established physical constants or validated preferences for people.

The Arena tests 200 fixed seeds. Its report supports some hypotheses and refutes others inside this specified model. In particular, its mixed-population result warns that a cooperative policy can be exploited in the model. The same report marks its conclusions as model-only; no result transfers automatically to society, personal finance, or habitat engineering.

## Shared software and research loop

1. **State a use case and measurable value.** Define the actor, outcome, units, timeframe, and why the outcome matters.
2. **List constraints and risks.** Record available time, budget, resource stocks, dependencies, and what would make a scenario infeasible.
3. **Create a small work package.** Add a dependency and milestone; identify the critical path and the acceptance test.
4. **Run a baseline and candidate scenarios.** Use fixed seeds and explicit parameter ranges. Keep each run's code version, parameters, source data, and seed.
5. **Show a vector of outcomes.** For example: resource stock, output, hours, costs, capacity, risk, and self-reported wellbeing. Expose any weights used to compare them.
6. **Compare predictions with observations.** Store the prediction before its due date, then record the measured result and scoring rule.
7. **Update one hypothesis or implementation step.** Keep prior results, including refuted hypotheses, so later runs remain auditable.

This joins the lecture material on project-plan constraints, resource and risk analysis, work breakdown, dependencies, critical-path scheduling, monitoring, acceptance tests, and CI. The course slides also use measurable business value as a test for a use case. Relevant pages in the supplied merged lecture PDF: 51–52, 73, 78, 114–115, 156, and 261.

## Testable user stories as quests

`matrixgame.planning.ProjectPlanner` makes the small work package executable as a planning object:

```text
user story → causal input/operation/output steps → acceptance tests → timebox + forecast
           → test evidence + actual time → Brier score → revised next forecast
```

Every causal step has an acceptance check and estimated minutes. A story carries a total timebox, value points,
a probability for the specific event “all acceptance tests pass within the timebox”, and dated reasons for
forecast updates. Completion is blocked until every acceptance test passes. Over-time completion is recorded
as work completed but the timebox forecast missed.

Ready quests are ranked by `value points × probability ÷ estimated effort hours`. This keeps the arithmetic
inspectable. It is not a universal objective: value points and the probability are explicit human estimates.
Forecast revisions are never hidden; Brier scores are produced after outcomes, and small samples are not
presented as calibration. The workflow profile can name Waterfall, V-model, or Iterative stages. The current
engine exposes these stages but does not automate a full development methodology.

`GentleRoutineApp` is the user-facing daily layer: an optional next-step suggestion, a visible finish
condition, an optional up-counting focus timer, and user-controlled pause, skip, return, or completion.
It has no streaks, sound, push alerts, automatic messages, or upload. Skipping remains unscored. Routine
text lives in a local properties file. The interface does not set medication, treatment, exercise, or
social-contact requirements; users add only the steps they currently choose. See
[`matrixgame-core/docs/GENTLE_ROUTINES.md`](matrixgame-core/docs/GENTLE_ROUTINES.md).

For physics work, `GravityLawBaseline` checks the conditional radial-flux ratio `I(λr)/I(r)=λ^(1-d)`.
It keeps the 3D inverse-square baseline separate from empirical validation and from cube cell counts
`2³=8`, `3³=27`. The exact one-sixth electron-mass proposal stays open until it has a defined equation,
units, and a prediction that can fail. The [physics quest note](matrixgame-core/docs/PHYSICS_QUESTS.md)
records sources, assumptions, and acceptance tests.

The public JSON example is synthetic. Personal or sensitive tasks belong only in the ignored local
`matrixgame-core/private-plans/` directory; do not put personal contacts, administrative correspondence, or
intimate details in the public repo.

## Probability and optimization discipline

- Keep **task completion probability**, **forecast probability**, and **simulation result frequency** distinct.
- A task completion probability needs a defined event and date. With little past data, label the estimate uncalibrated. As history accumulates, evaluate it against completed/not-completed outcomes and score it.
- A seeded run frequency estimates outcomes under the chosen simulator and seed distribution only. It is not a probability about the real world unless the simulator is validated against suitable observations.
- Define decision variables, objective, and constraints before optimization. A solver can optimize a badly specified objective just as efficiently as a useful one.
- Compare the baseline against candidate plans and a stress case. Keep money, time, habitat capacity, and wellbeing visible as separate metrics until stakeholders deliberately choose weights.

Google OR-Tools is one later option for assignment, scheduling, network-flow, linear, or constraint problems. The first planner can stay dependency-free: a typed resource ledger, scenario comparison, and sensitivity report are enough until a concrete problem justifies a solver.

## Work and habitat planner: planned, not implemented

The next cross-domain module should be an explicitly local scenario planner. A scenario can contain:

- a starting state for time, cash (with currency), skills, materials, energy, water, food, and capacity;
- activities with duration, required inputs, output rate, capacity, cost, uncertainty, source, and dependency;
- a horizon and a baseline, proposed plan, and stress scenario;
- predicted outputs plus later observed results.

The shared math can use typed stock-flow updates, but units and real-world evidence must remain domain-specific. EUR, in-game mass, water volume, energy, and self-reported wellbeing cannot be added into one quantity without an explicit and defensible conversion model. User-specific values stay local; only reusable code and synthetic examples belong in the public repository.

### First planner acceptance criteria

1. Save and reload a local scenario file with explicit units and data provenance.
2. Reject negative capacity, missing units, impossible resource withdrawals, and invalid dates.
3. Reproduce the same result from the same model version, inputs, and seed.
4. Compare a baseline, a candidate, and a stress case with separate outcome metrics.
5. Label outputs as simulated; do not present model scores as guaranteed income, physical truth, or evidence that a plan will succeed.
6. Record the outcome after the due date and compare it with the stored prediction.

## Gamification and motivation

Use the canvas to make a meaningful goal, next step, dependencies, feedback, and choices visible. Keep tasks small enough to finish and show progress immediately. A systematic review finds that gamification is not effective by default; it identifies goal relevance, guided paths, feedback, reinforcement, manageable steps, adaptivity, and user choice as mechanisms worth designing and evaluating. Measure actual completion, learning, usefulness, and user-reported experience instead of assuming points or streaks improve them.

## Automation

The repository-level GitHub Actions workflow compiles and tests Matrix Core 2.0, ProjectPlanner, and Infinity Canvas for pushes and pull requests that touch these modules. Its manual trigger supports rerunning verification. The local self-tests remain the fast feedback path before commit.

## Recurring Quest Discovery Agent

The weekly GitHub Actions cycle in `.github/workflows/quest-agent.yml` indexes an explicit set of public project documents, reads public open issues in this repository, and searches arXiv metadata for the configured research topics. It writes source-linked quest candidates and research leads to `matrixgame-core/agent-cycles/latest.json` and `latest.md`; each changed report is committed so the cycle history remains in Git. Its permission scope is limited to reading issues and writing the generated report.

Candidates retain their source and evidence level. Acceptance tests, timeboxes, and completion probabilities stay unset until a reviewer supplies them through ProjectPlanner. The cycle never writes application code, sends messages, reads local/private chats or day-goal files, or treats a search rank as truth. A human or a reviewed model can choose one candidate, split it into tested causal steps, estimate a timebox and probability, implement it, run CI, and record the outcome for later scoring.
