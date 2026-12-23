# ProjectPlanner: testable quest planning

`matrixgame.planning.ProjectPlanner` converts one user story into a bounded, reviewable work item.
It uses no third-party library and runs on Java 21.

## Story contract

Each story records:

- actor, need, and measurable benefit;
- a value estimate in points and an explicit timebox in minutes;
- causal steps with **input → operation → output**, effort estimate, and prerequisites;
- at least one observable acceptance test for every causal step;
- a completion probability with dated snapshots and a reason for each revision;
- the selected process profile: Waterfall, V-model, or Iterative;
- actual effort and whether the tested result met its timebox.

The engine rejects invalid probabilities, untested causal steps, unknown dependencies, dependency cycles,
and completion while an acceptance test is missing or failed.

## Decision rule

Ready stories are ranked by this transparent heuristic:

```text
expected value points per hour = value points × P(completion within timebox) ÷ estimated effort hours
```

The recommendation includes the score, forecast probability, estimate, and whether the causal-step estimates
fit inside the story timebox. This is a decision aid: points and probabilities are supplied assumptions, not
objective measures of a person's worth or guaranteed outcomes. Dependencies within a story are validated;
cross-story dependency scheduling is a later extension.

## Forecast updates

The forecast event is precisely defined: **all acceptance tests pass within the timebox**. A new estimate
appends a dated probability and evidence note; earlier estimates remain visible. Completion requires passed
tests and records actual minutes. A late completion is still `DONE`, but resolves the timebox forecast as false.

After resolution, the planner calculates the Brier score `(p − outcome)²` for each saved forecast and reports
the story's mean. A summary is available across resolved stories. Fewer than ten resolved stories are explicitly
marked as too few for a calibration trend; even more cases need comparable task groups and inspection before
the forecast process should be called calibrated. No probability is auto-adjusted behind the user's back.

## Process profiles

- **Waterfall** names requirements, design, implementation, verification, validation, and release.
- **V-model** puts acceptance-test design before implementation and keeps verification distinct from validation.
- **Iterative** repeats plan, build, test, review, and adapt.

The enum returns visible phase names. It does not claim to implement or enforce a full organizational method.

## Run and verify

Windows PowerShell:

```powershell
./test.ps1
java -cp out matrixgame.planning.ProjectPlannerDemo
```

Linux, macOS, or Git Bash:

```bash
bash test.sh
java -cp out matrixgame.planning.ProjectPlannerDemo
```

That builds Matrix Core and runs both the commons checks and `ProjectPlannerSelfCheck`. The synthetic fixture
is [`../examples/project-quest.synthetic.json`](../examples/project-quest.synthetic.json); its schema is
[`../schemas/project-quest.schema.json`](../schemas/project-quest.schema.json).

Personal tasks and evidence stay local under the ignored `private-plans/` directory. Only synthetic examples,
reusable code, and general schemas belong in the public repository.
