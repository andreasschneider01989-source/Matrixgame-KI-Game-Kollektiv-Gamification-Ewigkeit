# Matrixgame Integration Map — 1 January 2027

**Status:** ARCHITECTURE SYNTHESIS / PROPOSED INTEGRATION RULES  
**Purpose:** keep current games, simulation engines, knowledge systems and agents interoperable without duplicating authority.

## 1. Architecture thesis

Matrixgame is best understood as a **federation of domain engines connected by shared contracts**, not as one universal engine.

A chess engine, RTS engine, N-body solver, Earth system model and language-learning game have different authoritative rules. They should not be flattened into one rule system. They can still share identity, provenance, observations, action proposals, event records, quest definitions, replay metadata and learning evidence.

## 2. Shared pipeline

```text
Public / authorized source or observation
                 |
                 v
          ResearchSignal
                 |
                 v
       Evidence + ConceptFrame
                 |
                 v
       LUMINI / typed Model IR
                 |
                 v
          Domain Engine
                 |
                 v
 WorldSnapshot + RunManifest + EventJournal
                 |
                 v
     Domain-specific View Adapter
                 |
                 v
       QuestEvaluator / LearningEvidence
                 |
                 +------> next ResearchSignal / WorkPacket
```

For interaction, both humans and AI agents use the same proposal path:

```text
ObservationSnapshot
        |
        v
  ActionProposal
        |
        v
  PolicyResolver
        |
        v
  ActionValidator
        |
        v
 Authoritative World Transition
        |
        v
 ActionReceipt + Event
```

The renderer, camera, inspector, neural renderer and UI may display or propose. They do not mutate authoritative simulation state directly.

## 3. Contracts and their authority

| Contract | Responsibility | Authority |
|---|---|---|
| ResearchSignal v1.0.0 | Source, access status, claims, evidence links and routing | Canonical source-intake record |
| ConceptFrame / LUMINI | Stable concept IDs, lexical senses, relations, language and semantic roles | Canonical semantic layer |
| Model IR | Typed parameters, equations, dimensions, units, assumptions and validation | Canonical declarative model representation |
| WorldSnapshot | Stable entity IDs, state, relations, coordinate frame and units | Authoritative captured world state for a run |
| RunManifest | Engine/schema versions, seed, configuration, source and run identity | Reproduction envelope |
| ObservationSnapshot | The state actually visible to an actor/agent | Input boundary; no hidden-state privilege |
| ActionProposal | Typed human/rule/AI intent | Untrusted proposal until validated |
| ActionReceipt | Accepted/rejected action and authoritative reason/result | Execution evidence |
| EventJournal | Ordered events and corrections | Append-only run history |
| QuestSpec | Objective, task instances, success rules and hints | Reusable learning task contract |
| LearningEvidence | Correctness, explanation, transfer, calibration and review evidence | Evaluation record, not a personal worth score |

Do not create a second canonical state model when an existing contract already fits. If a schema is incomplete, extend it through a versioned migration and compatibility tests rather than silently changing old files.

## 4. Domain engines and adapters

### Collective RTS Lab v0.8

- Keep the playable single-file HTML and plain-text source companion as a stable delivery artifact.
- Preserve group selection, coordinated group fire, group WASD, right-click move/attack/harvest, pilot lock, melee and WorldSnapshot export.
- Keep the existing 17/17 adapter test evidence and the owner's manual playtest as separate evidence types.
- Next: camera transform, cursor-anchored zoom and a non-conflicting pan gesture under Issue #314.
- Do not let camera changes alter tick count, unit positions, selection, orders or resources.

### Gravity Java engine + Gravity & Decision Workbench

- Java GravityEngine remains the reference engine.
- The browser workbench is an additive companion with explicit MODEL-unit metadata.
- Java/Browser parity currently covers the binary baseline for 12,566 steps at a combined tolerance of 2e-12; do not generalize this result to all scenarios.
- Exported snapshots should be imported into Infinity Canvas as read-only run cards before any bidirectional integration is considered.
- Expand scenario parity, timestep convergence and unit metadata before scientific calibration claims.

### Infinity Simulation Lab 0.1.0

- Treat as a runnable reference prototype with 3D-coordinate state, seeded scenarios, finite-step velocity-Verlet, explicit softening, contact impulses and strategy roles.
- Keep physics, game damage and resource transfers separate.
- Current local test report: 11 tests. No live adapter to Infinity Canvas 0.4.9 or legacy Java Unit simulator is claimed.
- Follow Issue #362 M0–M8; do not start a parallel Minecraft-scale engine.

### Infinity Canvas

- Remains a visualization and inspection surface over versioned state and data projections.
- Graph, axes, 2D, isometric and future 3D views should consume the same underlying snapshot.
- Read-only overlays may show units, orders, health, event history and metrics.
- View transforms must be testably invariant with respect to the world snapshot.

### Matrix Control Deck v0.3.0

- Use as a local navigation and handoff surface across projects, horizons, sources and PRs.
- Its seven-node graph is an illustrative UI toy model, not a physical or social law.
- `matrix_control_state` is a UI-side sidecar, not the canonical Matrixgame world model.
- External writes remain approval-gated.

### Grid Tactics / cross-game quests

- Reuse the existing Minimax/AI Lab and campaign implementations.
- Reuse the proposed QuestSpec from the LUMINI/Grid–Canvas vertical slice when its parent branch is reviewed.
- A route-planning quest can transfer between a grid and a graph without making the domain engines identical.

## 5. Units, numerical integrity and evidence

1. Every physical quantity carries a unit or explicit model-unit profile.
2. Missing conversions fail visibly; never guess that a game unit is a metre, kilogram or second.
3. Mass ledgers record creation, transfer, construction, merge and destruction sinks.
4. Energy diagnostics separate mechanical energy, external work, contact dissipation and numerical drift.
5. Fixed timesteps are finite. Use step refinement, analytic references and convergence reports.
6. Spatial Shannon entropy is not thermodynamic entropy.
7. Software tests validate implementation contracts, not empirical physical theories.
8. FACT, SOURCE_REPORT, MODEL, HYPOTHESIS, OPEN and FICTION remain distinct.

## 6. Neural rendering as a separate optional layer

Skywork's Matrix-Game 4.0 demonstrates an architecture in which an executable engine owns gameplay, physics and input while a causal video model renders a low-poly stream into richer visuals.

That is a potential presentation adapter for Matrixgame, not a replacement engine.

Before a prototype:
- inspect upstream license and model-weight terms;
- record required GPU, OS, Python/CUDA and memory;
- benchmark end-to-end action-to-photon latency, not model FPS alone;
- define fallback rendering if inference stalls or fails;
- preserve a deterministic low-poly renderer for testing;
- never let generated pixels become authoritative world state.

## 7. Research and learning map

- **Mathematics:** concept graph and prerequisite structure; graph theory, discrete mathematics, probability, statistics, calculus and linear algebra.
- **Information theory:** entropy, mutual information, channel capacity, compression and noisy-channel coding. Keep Shannon and thermodynamic entropy distinct.
- **Biology:** genetic code, codons, translation, evolution and origin-of-code hypotheses.
- **Chemistry:** atomic structure, bonding, reactions, stoichiometry, energy and materials.
- **Physics:** mechanics, gravitation, numerical integration, fields, waves and measurement uncertainty.
- **Control systems:** observations, sensors, controller intent, actuators, feedback, fault logs and safety boundaries.
- **Learning:** explanations, proof, transfer, calibration and voluntary repetition.

A video title is only a ResearchSignal. Transcript retrieval and source review are required before attributing detailed claims to a creator.

## 8. Decision rule for future integrations

A proposed integration is accepted only if it:
- reuses an existing authoritative engine or clearly defines why a new one is necessary;
- maps to versioned shared contracts;
- includes an adapter boundary and synthetic fixture;
- records units, versions, seed and provenance;
- has deterministic or explicitly stochastic tests;
- preserves existing savepoints;
- avoids exporting private data;
- has a bounded rollback path.

This map is a proposed integration contract. It does not claim that every listed adapter is implemented.
