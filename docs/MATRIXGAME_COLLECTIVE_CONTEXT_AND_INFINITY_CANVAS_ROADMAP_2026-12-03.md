# Matrixgame – Collective Context, Simulation Architecture and Infinity Canvas Roadmap

**Version:** 0.2  
**Date:** 3 December 2026  
**Status:** additive project context and implementation roadmap  
**Scope:** Matrixgame, Collective AI Games, simulation, serious gamification, LUMINI, physics, social cooperation and Infinity Canvas.

> Discover → Model → Simulate → Inspect → Learn → Share → Improve.

This document is a portable project context. It records architecture decisions and next steps; it does not claim that every planned capability is implemented.

## 1. Purpose

The Matrixgame project should become a modular, reproducible environment in which humans and AI agents can:

- model worlds, objects, living systems, technologies and interactions;
- reconstruct selected historical or scientific processes from explicit data and assumptions;
- explore alternative futures through simulations and scenario ensembles;
- learn mathematics, physics, computer science, programming and scientific reasoning by building and playing;
- detect contradictions, missing causal links, model failures and opportunities for experiments;
- coordinate voluntary, transparent and beneficial projects;
- visualize the same simulation through text, structured data, graphs and an extensible Infinity Canvas.

The project has two compatible modes:

- **STABLE MODE:** carefully typed models, explicit assumptions, reproducible runs, measured data where available, tests and validation.
- **EXPLORATORY MODE:** fictional universes, speculative technologies, alternate histories, invented natural laws and imaginative quests.

Fiction does not need external empirical confirmation to be meaningful within its own world. It does need internally consistent rules, traceable changes to its canon and causal consequences. When a fictional result is transferred to a real-world claim, mark the transition and re-evaluate it under the relevant scientific standards.

## 2. Existing repository foundations to preserve

The repository is an evolving research and development collection, not one fully integrated simulator. Work must remain additive: do not delete, overwrite or silently replace existing experiments, source files, baselines or historical records.

### 2.1 Architecture already documented on main

- `docs/INFINITE_CANVAS_DUAL_INTERFACE_AND_QUALITY_MODEL_2026-11-11.md`: one authoritative simulation state with console, JSON/JSONL and Canvas views; typed variables; configurable axes; camera transforms; agents; telemetry; quality gates.
- `docs/FRAGMENT_6_SYNTHESIS_AND_FUTURE_ARCHITECTURE_2026-11-23.md`: Genesis registry, provenance, LUMINI, engine registry, reproducible experiments, collective review, Infinity Canvas, learning and Earth systems research.
- `docs/LUMINI_FORMULA_COMPILER_MVP_2026-11-23.md`: restricted formula compiler with lexer, parser, AST, SI dimensional analysis, Model IR and deterministic scalar runner.
- `docs/MATRIXGAME_CROSS_DISCIPLINARY_MODEL_ARCHITECTURE.md`: tested model components across mathematics, physics, chemistry, biology, cognition, decisions and Pareto comparison.
- `docs/COLLECTIVE_IMPROVEMENT_NETWORK.md`: voluntary, provenance-aware collaboration lifecycle and agent roles.
- `docs/social-intelligence/README.md`: social intelligence, consent, cooperation and privacy entry point.
- `matrixgame-core/matrixgame-core/`: compact Java 21 core described in the cross-disciplinary architecture, with World, Simulation, Agent, Action, Observation, Feedback, Experiment, Result, Claim and PAL concepts.
- `matrixgame-protocol/`: versioned JSON contracts for game state and model interchange.

These files are starting points and specifications. Inspect source and tests before assuming a feature is currently executable.

### 2.2 Relevant open draft pull requests

The following PRs were observed as open drafts during this review. They are not merged into `main` and should not be treated as stable baseline functionality until reviewed and merged:

- **#141** — read-only rendering of BoulderDash grid snapshots in Infinity Canvas.
- **#144** — read-only Dijkstra route previews; the route cost is explicitly a planning heuristic, not authoritative game physics.
- **#157** — configurable agent perception channels and observation boundaries.
- **#159** — rational strategic loop and goal graph.
- **#161** — structured algorithm proposals and critiques; proposed code remains inert data.
- **#163** — portable vision packages and voluntary collaboration architecture.
- **#165** — IDE-first development workflow and repository-wide AI coding instructions.

The Canvas stack described by the PRs is layered on the earlier WorldSnapshot/import work (including #70 and #139). Keep the existing renderer and data contract; do not create a competing renderer or a second simulation authority.

## 3. Shared system architecture

The authoritative model is the simulation engine. Every other component consumes an immutable, versioned snapshot or submits a typed proposal.

```text
Human goal / scenario / LUMINI model
                |
                v
       Model IR + validation
                |
                v
       Authoritative simulation
                |
                v
       WorldSnapshot(t) + events
          /       |       \
         v        v        v
      Console   JSONL   Infinity Canvas
         \        |       /
          v       v      v
       inspection / experiment / quest
                |
                v
       reviewed model or code change
```

Core layers:

1. **World and time:** state, entities, spatial dimensions, events and tick ordering.
2. **Physics and domain engines:** registered, separately testable engines for mechanics, ecology, biology, chemistry, social games and fictional laws.
3. **Perception:** what each agent can observe, through which channels, with what delay, noise and uncertainty.
4. **Causal model:** directed relations, mechanisms, time lags, interventions and counterfactual comparisons.
5. **Decision and action:** agents propose actions from permitted observations and available action contracts.
6. **Resolution:** simultaneous planning, conflict resolution and atomic state commit.
7. **Communication:** messages, reach, latency, cost, provenance, access and consent.
8. **Telemetry and evaluation:** metrics, decision traces, run manifests, tests and replay.
9. **Presentation:** console, JSON/JSONL, graphs, maps and Canvas.
10. **Learning and governance:** quests, human review, permissions, privacy and voluntary participation.

## 4. Infinity Canvas: reload and extend, do not replace

### 4.1 Canonical data contract

The Canvas consumes read-only snapshots and typed descriptors:

- `WorldSnapshot`: immutable, versioned state at a tick.
- `EntitySnapshot`: object or agent state.
- `VariableDescriptor`: variable name, type, unit, range, description and provenance.
- `RelationSnapshot`: directed or undirected relationship.
- `SimulationEvent`: event time, source, target and payload.
- `Observation`: what a particular agent is allowed to perceive.
- `DecisionTrace`: candidate actions, scores, chosen action and rationale.
- `RunManifest`: seed, model/schema/software versions, parameters, inputs and outputs.

Canvas interaction changes the view or creates an explicit proposal. It must not silently mutate the authoritative world state.

### 4.2 Coordinate model and free axis mapping

Keep world coordinates separate from screen coordinates. For a camera centered at `(cameraX, cameraY)`:

```text
screenX = viewportCenterX + (worldX - cameraX) * zoom
screenY = viewportCenterY - (worldY - cameraY) * zoom
```

Zoom should be anchored under the pointer; pan changes the camera, not object coordinates. Use numeric safety limits for floating-point stability, viewport culling and level-of-detail rendering. Those are rendering limits, not limits on the simulated universe.

A configurable `AxisMapping` maps any compatible variables to visual channels:

- X and Y: any two numeric variables, including spatial coordinates, energy/time, learning/progress or ecological variables.
- Size: a selected scalar such as mass, resource stock or uncertainty.
- Color and shape: role, category or status; never rely on color alone.
- Edges and arrows: social links, causal influence, communication or resource flow.
- Trails: history and trajectories.
- Heatmaps and distributions: spatial density, risk, Monte Carlo results or uncertainty bands.
- Inspector: selected object's variables, units, history, causal neighbors, permissions and provenance.

The 2D grid view and free-coordinate view are distinct projections of the same snapshot. A grid cell has integer coordinates; a free object can use continuous coordinates. Conversions must be explicit and loss-aware.

### 4.3 Immediate Canvas integration sequence

1. Reopen the existing Canvas implementation and its branch/PR chain (#70 → #139 → #141 → #144).
2. Verify the current default branch and draft branch contents before using them.
3. Import a known, versioned `WorldSnapshot` fixture.
4. Render grid tiles and entity overlays using the existing renderer.
5. Confirm inspector selection and immutable source data.
6. Add axis mappings for arbitrary numeric variables (tracked in [issue #167](../issues/167)).
7. Add causal and communication edge overlays as separate display layers.
8. Add time scrubber using stored snapshots/events.
9. Add explicit proposal controls; do not connect Canvas gestures directly to authoritative state mutation.
10. Perform browser/manual verification separately from automated tests.

## 5. Causal and contradiction engine

A causal graph is a model of proposed mechanisms, not proof that observed correlation is causal.

Each node represents a variable, event or state. Each directed edge records:

- source and target;
- relation type and sign, if defined;
- mechanism description;
- delay or time interval;
- conditions and model domain;
- confidence/status and provenance;
- whether the edge is fictional canon, a model assumption or evidence-backed.

The simulator should support interventions by changing a declared input and comparing the resulting run with a baseline under the same seed and other parameters.

A contradiction is a useful diagnostic object. Classify it rather than flattening every mismatch into one error:

- **CANON_CONFLICT:** two fictional world rules disagree.
- **OBSERVATION_CONFLICT:** agents or sensors report incompatible observations.
- **TEMPORAL_CONFLICT:** event order or time stamps are inconsistent.
- **MODEL_CONFLICT:** equations or assumptions do not explain the simulated observation.
- **DATA_CONFLICT:** input records disagree in value, unit, identity or provenance.
- **IMPLEMENTATION_BUG:** code behavior violates its own specification.
- **UNRESOLVED_MYSTERY:** an intentional open question in the game world.

Every contradiction can produce a quest containing: observed mismatch, competing explanations, required information, experiment options, acceptance criteria, risk/permission gates and a closure record. A mystery can remain open intentionally; it must not be mislabeled as a bug.

## 6. Time, reconstruction and forecasting

Represent distinct time fields explicitly:

- `eventTime`: when the modeled event happened;
- `observationTime`: when a sensor or agent observed it;
- `recordTime`: when it entered the dataset;
- `simulationTime`: model clock;
- `processingTime`: when analysis was performed.

Historical reconstruction should preserve gaps and uncertainty. A missing record is not proof that an event did not occur. A reconstructed trajectory should identify which parts are directly observed, interpolated, simulated or fictional.

Future forecasting should use scenarios or ensembles where appropriate, not a single deterministic statement. Report:

- initial conditions and data cutoff;
- model version and assumptions;
- scenario parameters and random seed;
- forecast horizon;
- output distribution or interval;
- sensitivity to parameters;
- out-of-sample evaluation where data exist.

For fictional worlds, the canonical rules and scenario assumptions are sufficient to define the game. For real-world claims, use domain-appropriate evidence and validation.

## 7. Physics and numerical simulation

Physics modules must declare units, coordinate conventions, integration method, step size, boundary conditions and model validity.

A Newtonian N-body module may use:

```text
r_ij = x_j - x_i
a_i = G * sum_j( m_j * r_ij / (|r_ij|^2 + epsilon^2)^(3/2) )
```

Here `epsilon` is a documented softening parameter. It changes the model near close encounters and must not be hidden. Compare integrators and time steps using energy and momentum drift, convergence checks and known limiting cases.

Keep physics modules separate from abstract game resources. A game variable called `energy` is not automatically measured in joules or governed by physical energy conservation.

## 8. Collective agents and social interaction

Agents receive an `ObservationEnvelope`, not unrestricted access to the full world. Each agent can:

- inspect permitted observations;
- create a hypothesis or strategy proposal;
- cite the model state and assumptions used;
- critique another proposal;
- request an experiment;
- submit an action proposal;
- learn from recorded feedback.

Use explicit role separation: PERCEPTION, ANALYST, SKEPTIC, INTEGRATOR, ENGINEER and HUMAN STEWARD. Human review remains necessary for consequential changes.

Social and relationship-related quests must be consent-based and non-manipulative. Suitable mechanics include communication practice, listening, boundary clarity, mutual-interest discovery, cooperative projects and reflection. Do not infer sexual interests, health traits, vulnerability or compatibility from private data without explicit, informed consent.

The system cannot inspect other users' private conversations, hidden profiles or internal model data, and cannot identify or match private individuals based on similarities across users. A future collaboration feature can instead publish a voluntary project profile or call for contributors, using only information the author explicitly approves for public release. Participation, contact and withdrawal must remain voluntary.

## 9. Gamification and personal progress

Reward the quality of the learning process, not merely a claimed correct answer.

Possible XP events:

- reproduce a result;
- identify a hidden assumption;
- find a contradiction;
- improve a test;
- reduce uncertainty through a discriminating experiment;
- explain a model to another learner;
- document a failed attempt accurately;
- improve accessibility or reuse;
- help another contributor with consent.

Use a multi-dimensional progress profile rather than one score that hides trade-offs: learning, reproducibility, cooperation, wellbeing, autonomy, ecological impact and technical quality. Personal wellbeing tracking should be optional, user-controlled and private by default. Symbolic game scales must not be presented as validated measurements of consciousness, personality or human worth.

## 10. Open-source technology candidates

These are candidates for evaluation, not adopted dependencies:

- **JGraphT:** graph structures and algorithms for causal, communication and dependency graphs. Check version, Java baseline and EPL/LGPL license choice before integration.
- **Courant:** Java system-dynamics project with causal-loop and stock/flow modeling concepts. Audit maturity, API, tests and license before considering reuse.
- **FXGraphics2D:** bridge for drawing Java2D code on a JavaFX Canvas; useful only if a JavaFX renderer is needed. It is not required for the existing browser Canvas.

Do not add a dependency merely because it exists. First define the interface and test whether the repository's existing implementation already meets the need.

## 11. Privacy, publishing and community participation

Public repository content should be project-oriented and reviewed before publication. Keep private health, financial, family, relationship and contact information out of public docs, code, test fixtures and issue comments.

A public collaboration profile may contain:
- project purpose and current technical tasks;
- skills/topics the author chooses to disclose;
- contribution formats and expected time commitment;
- license and attribution requirements;
- an explicit contact route chosen by the author.

Do not scrape or infer a contributor's identity, sexuality, emotional state or personal suitability. Do not publish personal information or contact people on the user's behalf without explicit, case-specific approval.

## 12. Implementation sequence

### Sprint A — Context and source-of-truth
- preserve this document as project context;
- keep the existing repository index updated;
- record draft/merged status accurately;
- identify the actual Canvas branch and implementation entry point.

### Sprint B — Snapshot and Canvas smoke test
- load one known snapshot fixture;
- render grid and entities;
- verify selection, inspector, pan and zoom;
- test immutable input and axis mapping.

### Sprint C — Causal model MVP
- add typed causal nodes and edges;
- add event time and delay;
- detect one deterministic contradiction type;
- create a quest record from the contradiction;
- test baseline versus intervention.

### Sprint D — Agent experiment
- use bounded observations;
- compare baseline, analyst and skeptic proposals;
- store decision traces and deterministic run manifests;
- require human approval before promotion.

### Sprint E — Physics and universe modules
- add one well-defined Newtonian scenario;
- add a fictional ASTERION scenario as a separate model;
- compare results without conflating fictional canon and real-world physics.

### Sprint F — Community and learning
- add opt-in contribution cards;
- create beginner-to-advanced learning quests;
- measure accessibility and usefulness;
- keep personal data private by default.

## 13. Definition of done for the next practical milestone

The next milestone is not “the whole universe is finished.” It is:

1. one existing snapshot fixture loads into the existing Infinity Canvas;
2. the same snapshot is inspectable in structured JSON;
3. a user can map two selected variables to X/Y axes;
4. the view supports pan, pointer-centered zoom and object selection;
5. the source snapshot remains unchanged;
6. a deterministic test suite verifies coordinate transforms, axis mapping and immutability;
7. a short run manifest records versions, seed and fixture hash;
8. the README/index points to the exact implementation and its verified status.

Only after this milestone should causal overlays and live simulation controls be connected.

---

**Project principle:** Do not replace working history with a grand rewrite. Connect what already works, make the next smallest improvement testable, preserve the result, and let every contributor build on it.

**LET'S PLAY · LET'S BUILD · LET'S BE.**
