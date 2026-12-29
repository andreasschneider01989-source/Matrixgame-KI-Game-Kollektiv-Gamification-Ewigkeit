# Collective Learning Bridge — shared run data, task routing and simulator adapters

**Version:** 0.1 proposal  
**Purpose:** make independent Matrixgame learning and simulation modules interoperable without turning their point systems into a false universal ranking.

## 1. Shared contract

The new matrixgame.training-run-aggregate/1.0.0 schema is a neutral envelope for:

- game identity, activity type, version and ruleset;
- sessions and evidence provenance;
- task count, correct/incorrect count and accuracy;
- optional mode-specific breakdowns;
- declared metrics and next learning quest;
- explicit privacy and sharing status.

It is deliberately aggregate-first. Raw answer streams, names, private notes and life-context data are not required fields.

### Adapter map

| Existing or planned module | Source data | Adapter output |
|---|---|---|
| Java Morse trainer | Encode/decode events, alphabet profile, score | mode-specific run aggregate |
| Java mathematics workshop | Skill, prompt result, answer tolerance, difficulty | per-skill aggregate |
| Wortfracht memory game | Seed, level, correct recall and XP | working-memory task aggregate |
| Multiplayer Go / strategy lab | GameDefinition, legal actions, Search trace | DecisionTrace-linked session aggregate |
| Infinity Canvas / RTS | WorldSnapshot, task objectives, action events | simulation / mission aggregate |
| Physics or resource simulator | State snapshot, units, numerical residuals | metric-bearing simulation aggregate |

Every adapter must declare its version and ruleset. An unknown version remains unknown; it must not be guessed from a file name or a high score.

## 2. Fair comparison and leaderboard rules

1. A ranked comparison requires the same game_id, version, ruleset_id, activity_type and mode profile.
2. A record without a known version or ruleset may be displayed as a **provisional highscore**, but it is excluded from a verified comparative leaderboard.
3. Morse points, mathematics points, memory-game XP, Go utility and physics residuals remain different measurement types.
4. Across modules, compare descriptive fields only where their definitions match: attempts, accuracy, elapsed duration, task family, verified completion and data quality.
5. Accuracy alone is not a full measure of mastery. Retention and transfer require separate tasks and later observations.
6. No leaderboard position is a measure of a person's worth, general intelligence or clinical condition.

The JavaScript reference helper implements compatibility checking and groups only records with known, matching game/build/ruleset/mode profiles. The Python validator reconciles the aggregate against session counts and timestamp durations.

## 3. Typed task allocation

A future shared task packet should be a typed object with at least:

- task_id, objective, context_ref, required_capabilities;
- constraints, risk_level, allowed_tools, data_access_scope;
- owner_role, reviewer_role, acceptance_tests, status;
- provenance, deadline_or_effort_range, and human_approval_required.

Suggested bounded roles:

- **Planner:** splits the objective into small independent tasks.
- **Domain agent:** supplies the specialist solution.
- **Implementer:** creates the code or content change.
- **Independent verifier:** tests the result without relying on the implementer's explanation.
- **Synthesizer:** joins the verified outputs and records unresolved conflicts.
- **Human owner:** accepts consequential decisions and any external action.

Task allocation is based on declared capabilities, tool permissions and acceptance tests, not on message volume or a single score. A worker cannot approve its own high-impact result.

## 4. Simulator adapter

A simulation run can reuse the same envelope and add typed metrics, for example:

- metric_id: physics.momentum_residual
- value: 0.00000001
- unit: kg*m/s
- expected_range: [0.0, 0.000001]
- status: within_tolerance
- model_version: declared-model-version

Metrics must include units, model version, tolerance and the system boundary. For example, an elastic collision may conserve kinetic energy; an inelastic model should account for energy transferred into heat or deformation. A passing code test verifies the implementation contract, not the physical truth of the model.

Strategy simulations may attach a DecisionTrace; game adapters may attach WorldSnapshot IDs; learning tasks may attach a QuestSpec ID. These references should be stable and versioned.

## 5. Safe connection to everyday decisions

The same structured method can support planning tasks outside games: define the goal, constraints, options, risks, source quality, small next action and review point. The assistant may help organize and explain. It must not silently send messages, spend money, change appointments, submit applications or make other consequential decisions. The person retains choice and approval.

## 6. Current implementation state

**Implemented in this branch:**
- shared aggregate JSON Schema;
- one aggregate Morse highscore record;
- Python validator and tests;
- JavaScript comparability and leaderboard-grouping helpers;
- CI workflow for both validators.

**Referenced, not merged by this branch:**
- existing detailed Morse event schema / 58-point transcript in PR #303;
- Cognitive Lab / condition scoring in PR #293;
- cognitive training and Strategy/Go decision traces in PR #324;
- shared Grid/Canvas QuestSpec adapter in PR #326;
- Matrixgame Quest Hub in Issue #300.

The bridge is a protocol slice, not yet a live online leaderboard or multi-agent service. A networked service still needs authentication, authorization, consent, rate limiting, persistence, audit logs, deletion and moderation.
