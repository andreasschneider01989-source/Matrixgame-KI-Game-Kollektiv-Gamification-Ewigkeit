# Matrixgame AI Work Routing & Resource Allocation

**Version:** 0.1.0  
**Date:** 26 December 2026  
**Status:** Proposed operating architecture and machine-readable work contract. The schema is a first specification; no cross-provider scheduler or autonomous multi-agent runtime is claimed to exist.

## Purpose

Coordinate people, language models, coding agents, browser sessions, repositories and simulation tools without pretending that they share one context window, one permission domain or one pool of compute.

> **Distribute work, not authority. Share durable results, not every private context.**

A work packet turns one bounded goal into a portable assignment with a role, context references, capabilities, a resource budget, permissions, dependencies, deliverables and verification criteria.

The packet complements existing Matrixgame structures:

- A **Quest** describes why an outcome matters and what progress looks like.
- A **ResearchSignal** captures a source or idea and its evidence status.
- A **WorkPacket** describes who or what should do one bounded unit of work, under which constraints.
- A **Model IR / WorldSnapshot** describes the model or simulation state being processed.
- An **Event** records an actual action or state transition.

The WorkPacket is an execution contract, not a second quest tracker, knowledge engine, compiler or project manager.

## 1. Platform reality: context, compute and permissions

These resources must not be conflated.

### Context is not pooled

Each browser tab or model session has its own conversation context and context-window limits. Opening more tabs does not enlarge one session's context window, automatically transfer another tab's messages, or guarantee more inference capacity.

A tab can contribute to another task only when relevant material is deliberately handed over through an authorized mechanism: a concise work packet, a reviewed document, a repository artifact, an issue, a pull request or a permitted connector.

Use **context pointers first** (file path, issue, PR, URL, commit, version). Copy only the smallest relevant excerpt. Do not repeatedly paste entire journals or transcripts into every session.

### Compute is platform-managed

A Matrixgame work router may estimate task cost, set advisory budgets, limit its own parallel jobs, and select a smaller or larger available model when the relevant platform exposes that choice.

It cannot independently change a provider's subscription, account quota, queue priority, hidden inference allocation, context-window size, model availability or billing policy. Those controls remain with the provider and account owner.

Therefore:
- Estimated token and cost bands are planning estimates, not cross-provider measurements.
- Tool-call, elapsed-time and parallel-worker limits are enforceable only where the local runner or platform actually supports enforcement.
- Cross-provider token counts are not directly comparable; use a qualitative band unless a provider supplies a documented cost measure.
- Never claim that multiple tabs have pooled or multiplied GPU capacity.

### Permissions remain separate

A browser session, GitHub connector, external coding environment and model provider may each have different permissions. A WorkPacket can request capabilities, but it does not grant them. The executing tool must independently verify access.

Prefer read access first, feature-branch writes second, draft PRs third. Merging, publishing, deployment, deletion, permission changes and external contact remain explicit human-approval gates.

## 2. Work lanes

Choose the lane based on dependencies and conflict risk, not on how many tabs are open.

| Lane | Use | Coordination rule |
|---|---|---|
| sequential_dependency | Tasks where one output is required by the next | Execute in dependency order; verify parent result before downstream work |
| independent_parallel | Independent research, isolated modules, separate tests or documentation | Parallelize only when inputs and write targets do not conflict |
| independent_critique | Second opinions, adversarial review, alternative designs | Review the same frozen artifact; record disagreements and evidence |
| human_decision | Architecture choices, value trade-offs, sensitive publication or irreversible actions | Prepare options and evidence; wait for an authorized human decision |
| sandbox_experiment | Exploratory simulation, prototypes and performance trials | Keep isolated from canonical state; publish reproducible results only after review |

**Parallel-read / serial-write rule:** many agents can inspect the same stable revision independently. Two agents should not write the same file or mutate the same branch concurrently. Use distinct feature branches and integrate through reviewed PRs.

## 3. Suggested contributor roles

Roles describe work functions, not autonomous entities that necessarily exist.

- **Coordinator / Router:** breaks the goal into packets, checks dependencies, context size, capabilities and budget, then routes only unblocked tasks.
- **Researcher:** finds primary sources, prior art, related issues and evidence.
- **Architect:** compares alternatives and defines stable contracts before implementation.
- **Implementer:** changes code on an isolated branch and supplies tests and a runnable example.
- **Critic:** searches for counterexamples, hidden assumptions, regressions and simpler existing solutions.
- **Verifier:** reproduces tests, checks schemas, validates numerical invariants and distinguishes test success from scientific validation.
- **Steward:** maintains provenance, privacy, issue links, documentation and hand-off status.
- **Human owner / maintainer:** sets goals, makes value choices and approves consequential actions.

One model may perform several roles in a small task. For consequential or scientific work, independent review is preferable to self-review.

## 4. Resource-aware routing

The router should evaluate a task as a **vector of benefits, costs and risks**, not hide all trade-offs in one opaque score.

Suggested assessment fields:

| Dimension | Question |
|---|---|
| User value | Does this advance a stated goal or remove a real obstacle? |
| Reuse potential | Can multiple games, simulations or contributors use the result? |
| Unblocking value | Does it unlock dependent work? |
| Evidence confidence | Are inputs and acceptance criteria sufficiently grounded? |
| Compute / tool cost | How much model work, code execution and external lookup is expected? |
| Human attention | How much review, setup or decision effort does it require? |
| Risk | Could it overwrite work, expose data, produce unsafe behavior or create maintenance burden? |
| Reversibility | Can it be tested on a branch and rolled back without damage? |

Routing rules:

1. Preserve the repository's existing P0/P1 dependency sequence.
2. Prefer small tasks with high reuse, clear tests and low conflict risk.
3. Use a capable model only where the task needs its reasoning, coding or context capacity; use simpler tools for deterministic checks, formatting and repeatable transformations.
4. Send independent research or critique in parallel; keep dependent code changes sequential.
5. Reserve human attention for ambiguous requirements, value choices, privacy, external actions and merge decisions.
6. Stop or split work when the budget is exhausted; report partial results instead of silently exceeding scope.
7. Do not use engagement, number of generated tokens, number of agents or raw activity as a proxy for progress.

Where several tasks compete, compare their benefit/cost/risk vectors and retain Pareto-efficient candidates. If a single tie-breaker is necessary, state the chosen priority explicitly. Do not pretend that personal values can be inferred from an arbitrary universal weight.

## 5. Context packet design

The schema lives at:

- matrixgame-protocol/work-packet.schema.json

A packet should contain:
- A stable ID, objective, work type, priority and execution lane.
- An assignee role, without requiring a private account identifier.
- A short context summary and references to exact repository files, issues, PRs, commits, research signals or quests.
- Required capabilities, which the runtime must verify.
- A budget with qualitative cost estimates and explicit enforcement status.
- Allowed actions and human-approval gates.
- Dependencies, deliverables and observable acceptance criteria.
- Verification status, test evidence and known gaps.
- Data classification and publication rules.

Keep raw prompts, private chat histories, credentials and personal information out of public packets. A reference to a private source does not make that source publishable. If context is missing or inaccessible, record that fact and request an authorized hand-off; do not infer unseen content.

## 6. Shared development contracts

The WorkPacket routes work toward existing Matrixgame interfaces rather than defining replacements.

Preferred reuse targets:
- Model IR and the existing LUMINI formula compiler for typed model inputs and deterministic registered operations.
- WorldSnapshot and causal-event schemas for shared simulation observations.
- Existing unit, physics and strategy modules for game behavior.
- ResearchSignal and the Knowledge Node / Evidence Schema for sources and claims.
- The existing Quest and CIN process for goals, ownership, status and community improvement.
- JSONL event records and RunManifests for reproducibility.

For real-time interactions, separate:
1. **State:** the authoritative UnitState / ObjectState snapshot.
2. **Action:** a validated intent such as move, interact, build, trade or observe.
3. **Transition:** a deterministic or explicitly stochastic state update.
4. **Event:** an immutable record of what occurred.
5. **View:** a read-only rendering of the snapshot and event history.

Agent proposals are not state changes. The engine validates legal actions, resource limits, timing and permissions before applying a transition. This supports human, scripted, search-based and LLM-controlled agents through the same action interface.

## 7. HTML game, browser tabs and other interfaces

An HTML/JavaScript game can consume the same versioned Quest and WorkPacket JSON as a dashboard or a CLI, provided each interface follows the schema and does not become a second source of truth.

A practical UI could show:
- A map of worlds, projects and quest links.
- A queue of proposed, ready, blocked and review tasks.
- The role and capabilities requested for each task.
- Budget estimates and parallelism lane.
- Dependencies and branch / PR links.
- Verification status and known limitations.
- A human approval panel for gated actions.

The UI should distinguish **suggested**, **authorized**, **executing**, **tested** and **accepted**. A visual animation or green badge must never imply that code has passed tests when it has not.

Browser tabs remain separate work surfaces. Their durable hand-off should be a WorkPacket plus links to reviewed artifacts—not an assumption that one tab can inspect every other tab's private conversation.

## 8. Proposed implementation quests

These are proposed backlog slices. They do not supersede the current P0/P1 PR stack.

### Quest A — WorkPacket contract
- Add and validate the JSON Schema.
- Add a small valid example and invalid fixtures.
- Document status transitions, permissions and privacy semantics.

### Quest B — Local packet validator
- Validate packets with the existing schema-validation toolchain.
- Reject unknown fields, missing provenance, invalid permissions and impossible budgets.
- Produce a compact human-readable validation report.
- No network calls or arbitrary code execution.

### Quest C — Work router MVP
- Read a folder of approved WorkPackets.
- Check dependency state and capability availability.
- Recommend one of: READY, BLOCKED, HUMAN_REVIEW, or OUT_OF_SCOPE.
- Do not launch agents or allocate provider compute in the first version.

### Quest D — Shared HTML / CLI dashboard
- Display the same packets, quests and PR references.
- Provide filters and read-only inspection first.
- Add branch-creation or write controls only after separate authorization and audit tests.

### Quest E — Multi-agent evaluation
- Compare single-agent work with independent research, implementation and critique.
- Measure verified completion, regression rate, reuse, total cost, human review effort and time-to-understanding.
- Run on reproducible, low-risk tasks before enabling broader automation.

## 9. Success measures

Evaluate coordination by:
- Percentage of packets with complete context and acceptance criteria.
- Verified completion rate and regression rate.
- Reuse of modules across projects and games.
- Time from task intake to a reproducible result.
- Compute/tool cost and human review effort per accepted improvement.
- Number of conflicting writes, duplicate implementations and stale hand-offs.
- Privacy, security, accessibility and contributor-experience outcomes.

The aim is not maximum concurrency. It is the greatest **verified useful progress per unit of compute, money, maintenance and human attention**, while preserving autonomy and review.

## 10. Current boundary and next checkpoint

This specification and schema do not implement a scheduler, persistent multi-agent service, cross-provider context sharing, compute pooling or automatic GitHub orchestration. Those require separate runtime code, connector permissions, platform support, tests and explicit operational approval.

The next safe checkpoint is to validate the schema and example, then test one read-only router against existing Matrixgame issues and PR dependencies. Do not bypass the recorded P0/P1 work sequence or merge any existing pull request automatically.

> **Many minds may explore in parallel. Shared state changes only through explicit contracts, verification and accountable review.**

**Let's play. Let's be. Let's build. Together.**



## 11. Repository-specific integration map — 26 December 2026

The repository audit found that several requested building blocks already exist. These are distinct prototypes and draft branches, not one integrated runtime.

### Existing main-branch contracts

| Artifact | Current role | Boundary |
|---|---|---|
| `matrixgame-protocol/game-state.schema.json` + `engine.js` | Portable high-level game state, quest/metric changes and a deterministic JS state helper | Not a typed physical Unit/Object state or a production multiplayer server |
| `matrixgame-core/.../Action.java` | Minimal agent action record (`harvest`, optional signal) | Too narrow for general movement/build/trade/interact actions |
| `Observation.java`, `Agent.java`, `World.java`, `Simulation.java` | Existing loop: observation → agent decision → action → world step → metrics/feedback | A useful legacy contract to adapt, not a reason to duplicate the simulator |
| `src/main/java/de/matrixgame/core/Unit.java` + `PhysicsEngine.java` | Existing richer physical/game unit and N-body/collision behavior | Legacy fields are not consistently unit-typed; preserve existing collision semantics |
| `matrixgame_science/` + LUMINI | Reusable scientific primitives, SI dimensions and restricted model compilation | Model execution must stay registry-bound and evidence-labelled |
| `matrixgame-core/quest-agent/` + `agent-cycles/latest.json` | Source-linked quest discovery; latest committed cycle reports 111 candidates and 25 research leads (generated 2026-12-23) | Suggestions need human review; the agent does not read private tabs or implement app code |

### Existing draft-branch contracts and linked work

| Work | Current recorded role | Integration link |
|---|---|---|
| [PR #205 — Scene Snapshot Core](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/pull/205) | Immutable Java 17 snapshot, nodes/edges, projections, synthetic fixture and schema `matrixgame.world-snapshot/0.1` | Starting snapshot proposal; generic numericValues/labels are not yet a complete typed physics contract |
| [PR #207 — Grid Physics Core](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/pull/207) | Separate AABB, impulse, restitution, grid/density and combat foundation | [Issue #208](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/issues/208) defines the legacy Unit adapter and explicit scale/collision policies |
| [PR #210 — Material Catalog Core](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/pull/210) | Engine-neutral material profiles and declarative build recipes | [Issue #209](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/issues/209) connects materials, snapshot, Canvas and adapters |
| [Issue #135 — EcoGrid snapshot](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/issues/135) | Water/soil/plant fixture exported with units, provenance, epistemic labels and events | Reconcile its richer proposed payload with PR #205; do not create another snapshot format |
| [Issue #279 — First playable shared world](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/issues/279) | First small 2D vertical slice: human + baseline AI use the same logical actions and validator; authoritative simulation emits events/snapshot/RunManifest; Canvas is read-only | Best product-level integration target once P0/P1 dependencies are clear |

### Quest clusters discovered

- **Perception and agent policies:** Issues #147, #150, #154, #155, #158 and #160. Their key invariant is that policies consume only an immutable, explicitly declared Observation/PerceptionFrame; hidden world state must not leak into a restricted agent.
- **Portable collaboration and IDE workflow:** Issues #145, #162 and #164. These connect model-to-model hand-offs, capability offers, resource coordination and one reliable local IDE workflow.
- **Real-world data and validation:** Issues #200, #211, #254, #262 and #267. They cover DatasetManifest/Observation provenance, sourced material properties, exoplanet transit records, JPL Horizons ephemerides and an SI Earth free-fall benchmark.
- **World and game reuse:** Issues #135, #208, #209, #229, #269, #270, #279 and #281. They connect ecological budgets, physics, materials, multiresolution worlds, multi-rate simulations, strategy search and human/AI playtests.

## 12. Recommended canonical bridge

Do not rename or silently widen existing contracts. Keep their jobs distinct and introduce versioned adapters/extensions only after the parent draft branches have been reviewed.

1. **Authoritative simulation state:** owned by the domain engine (Java, Python or a future runtime). It is mutable only through validated transitions.
2. **UnitState / ObjectState:** typed domain records with stable IDs, explicit coordinate frame, SI or declared game units, physical/game properties kept separate, and capability/component references. Do not equate every generic Scene Node with a complete physics body.
3. **Observation / PerceptionFrame:** immutable, tick-stamped view with allowed channels, source, known/unknown flags and visibility policy. It must not expose hidden state to restricted agents.
4. **Action:** immutable proposal with action ID, actor ID, logical action type, target, typed parameters, expected world revision/tick, expiry and idempotency key. Both human input and AI proposals pass the same validator.
5. **Transition:** deterministic or explicitly seeded state transformation, including legal-action, resource, timing, unit and permission checks. A rejected proposal changes no authoritative state.
6. **Event:** append-only result with stable event ID, simulation/run ID, tick and sequence, actor, action reference, event type, affected entity IDs, before/after state hashes, outcome, units/provenance where relevant and evidence status.
7. **WorldSnapshot:** immutable read-only export at a defined run/tick. Reuse PR #205's Scene Snapshot lineage, but decide via compatibility tests how typed entities, units, provenance and event references are exposed. A renderer never mutates the canonical state.
8. **RunManifest:** binds engine/module versions, commit, scenario, initial state hash, seed, integration method, timestep/clock settings, coordinate frames, parameters, dataset hashes, environment and outputs.

For event replay, record accepted inputs and deterministic ordering; do not confuse an AI proposal with an executed action. For multi-rate physical domains, preserve one absolute simulation time while each subsystem may use its own validated integration substeps, as specified by Gravity Lab #269.

## 13. Real measurements, video and forecast comparison

A useful real-world bridge is feasible, but only with a calibrated measurement pipeline:

`licensed source → raw observation + provenance → calibration → measured/estimated tracks + uncertainty → typed initial conditions → simulation → forecast → comparison with held-out observations`

- **Video is a sensor record, not automatically ground truth.** Record original source, licence/permission, camera intrinsics/extrinsics if available, lens correction, frame timestamps and frame rate, scale reference, coordinate frame, occlusion and tracking method.
- Separate a directly recorded timestamp or sensor value from a computer-vision-derived position estimate. A detected bounding box or estimated trajectory is an algorithmic measurement with uncertainty, not a raw physical truth.
- Convert pixel coordinates to physical coordinates only with a known scale/geometry or calibrated camera model. Otherwise preserve pixel-space observations and do not claim metres or velocities.
- Store observation uncertainty, missing frames, occlusion, calibration residuals and provenance. Keep the source clip and derived annotation separate; verify that redistribution is permitted.
- Initialize the model from an earlier time window and compare its predictions with a later, held-out interval. Report position/velocity residuals, confidence or uncertainty intervals, baseline comparisons and model limitations.
- Keep numerical verification (code follows equations) separate from empirical validation (the model predicts this real system within stated tolerances).

Useful existing pilots:
- [#267 Earth free-fall](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/issues/267): analytic Newtonian benchmark and contact event; a model benchmark, not by itself a measured video comparison.
- [#262 JPL Horizons](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/issues/262): compare trajectories with high-precision ephemerides. These are reference solutions, not a single raw observation stream.
- [#200 real-world data adapters](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/issues/200): provenance-preserving datasets, explicit units, revisions, missingness and holdout evaluation.
- [#211 material data](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/issues/211): property-specific material records and physical benchmark validation.

A video-based motion pilot should be a later adapter under #200 after the state/action/snapshot path is stable. Free access does not imply free redistribution or adequate calibration.

## 14. Immediate hand-off packet

The proposed read-only audit in [`canonical-state-action-evidence-bridge-audit`](../examples/work-packets/cross-engine-state-action-audit.v1.json) now references the exact source files, open draft PRs and existing issue clusters. It must not be interpreted as permission to bypass the current P0/P1 PR chain, change public interfaces or modify source code.

> **One authoritative simulation. Many interchangeable agents and renderers. Typed actions. Immutable observations. Auditable events. Reproducible snapshots.**
