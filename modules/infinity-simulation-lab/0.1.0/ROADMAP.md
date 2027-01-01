# Matrixgame Infinity Simulation Lab — staged delivery roadmap

**Roadmap version:** 0.1.0  
**Date:** 2027-01-01  
**Status:** implementation plan; the browser lab PR #361 is an open draft, not merged.  
**North star:** one inspectable world state, several simulation/visualization modes, incremental playable wins, evidence-aware science, and measured scaling.

## 1. Product promise

Build a modular world laboratory where a person can explore, edit, simulate, play, inspect, and compare small worlds first, then grow them without replacing the underlying rules or losing provenance.

The project succeeds by shipping useful vertical slices. Every stage must leave behind something runnable, testable, documented, and reusable. The project is not gated on completing a giant 3D engine.

### What counts as a win

Each milestone should produce at least one of:
- a runnable demo or editor a person can open and use;
- a reusable library / schema / adapter that a second project can consume;
- a reproducible experiment with tests, a seed, and a report;
- a measured performance or correctness improvement.

No milestone is complete merely because code exists. It needs a named artifact, an acceptance test, and a saved handoff note.

## 2. Architecture rules — keep these invariant

1. **One authoritative simulation state per run.** Do not create a second gravity, collision, economy, or unit engine when a suitable engine already exists.
2. **Views are projections.** 2D, isometric, 3D, charts, and inspectors read the same versioned snapshot. Camera zoom, pan, axis mappings, and visual LOD must never mutate physical state.
3. **Physics and game rules are separate.** A collision impulse is not the same as HP damage; healing, armor, dodge, attack cooldown, construction, and victory conditions are configurable game rules.
4. **Units are explicit.** Every quantity declares SI units or a named game-unit profile. Never silently interpret a game coordinate as metres or game mass as kilograms.
5. **Conservation is accounted for, not asserted.** Mass changes require a source/sink ledger entry. Energy reports identify external work, dissipation, transfers, and numerical drift.
6. **Finite precision is explicit.** Use finite numerical time steps. Test convergence as steps are refined; do not promise an infinitely small or infinitely precise computer simulation.
7. **Evidence labels stay distinct.** FACT, MODEL, HYPOTHESIS, OPEN, and FICTION are not interchangeable. Code tests verify software contracts, not the empirical truth of a physical theory.
8. **Reproducibility by default.** Each scenario records seed, parameters, engine/schema version, and event log. Randomness is injected through a seeded source.
9. **Human control and AI control share one action contract.** An AI must not receive hidden game-state privileges unavailable to the declared observation model.
10. **Accessibility and voluntary play.** Clear controls, pause/skip, readable inspector, no punitive streaks, no manipulative reward loops, and exportable local scenarios.

## 3. Delivery sequence

### M0 — Preserve and package the first runnable slice
**State:** started in PR #361 (draft).  
**Purpose:** keep a small working demo alive while the larger integration is built.

Deliverables:
- versioned browser lab package with a one-page start guide;
- deterministic starter scenarios and visible seed;
- local tests for the core loop;
- event log and run summary;
- clear limitations and dependency map.

Acceptance:
- fresh extraction opens the demo using the documented browser or local-server route;
- tests pass on a clean Node.js environment;
- the same seed and parameters reproduce the same initial world and deterministic run;
- no integration claim is made until the adapters actually exist.

**Win:** anyone can open the lab and immediately see a controllable world, without first installing a large toolchain.

### M1 — Canonical WorldSnapshot and RunManifest
**Related work:** #97, PR #205, plus the typed Canvas/snapshot work already in the repository.

Deliverables:
- versioned JSON schema for WorldSnapshot and RunManifest;
- stable entity IDs, entity kinds, relations, events, typed variables and provenance;
- 3D position and velocity fields, orientation/shape, health/resources where relevant;
- declared coordinate frame and explicit quantity units / UnitScaleProfile reference;
- read-only import/export adapter and synthetic fixture.

Acceptance:
- schema and example validate in CI;
- duplicate IDs, dangling relations, unknown unit profiles, NaN and infinity are rejected;
- same deterministic run produces equivalent canonical snapshot content;
- changing camera, projection, zoom, selected axis, or UI layout does not change the snapshot hash.

**Win:** one saved world can be inspected by more than one tool without copying or reinterpreting its simulation rules.

### M2 — Physics and legacy Unit bridge
**Related work:** PR #207 (Grid Physics Core), issue #208 (legacy Unit bridge), existing `gravity/GravityEngine.java`, `GravityInfinityWorkbench`, and Gravity Lab work such as #269.

Deliverables:
- read-only adapter from legacy Java Unit to the new typed body/snapshot contract;
- required UnitScaleProfile for mass, length and time conversion;
- explicit collision policy selector: MERGE, BOUNCE, BOUNCE_WITH_DAMAGE;
- explicit separation between gravitational force, contact impulse, impact energy and game damage;
- tests for momentum, mass transfer, elastic/inelastic restitution, health caps, and deterministic outcomes;
- a finite-step / step-refinement benchmark for selected gravity scenarios.

Acceptance:
- legacy default behavior remains unchanged unless an explicit new collision policy is selected;
- missing unit scales fail visibly rather than guessing;
- isolated two-body momentum tests pass within documented tolerance;
- mass ledger balances across create, build, merge, destruction, and environment transfer;
- energy diagnostics report external work, contact loss and numerical drift separately.

**Win:** the old Java simulator and the new game prototype can exchange state safely without silently changing old gameplay.

### M3 — First shared playable world: Arena → Defense
**Related work:** #279 (first shared play/build slice), #307 (direct-control Arena Fight / Survival), #308 (RTS economy and tactical combat master quest).

Scope the first playable release narrowly:
- one compact arena; two teams; one human-controlled unit and one baseline AI;
- 3 roles initially (fighter, ranged, support); movement, health, attack range and cooldown;
- visible objective, clear win/loss condition, reset and replay;
- the same logical action API for player and AI;
- a simple defend/hold-point mode as the first Tower-Defense precursor.

Acceptance:
- player can win and lose a full match;
- AI only uses the declared observation and action interfaces;
- deterministic match replay from seed and input/event sequence;
- UI shows why an action was accepted or rejected;
- each game rule has a small test independent of rendering.

**Win:** a fun, understandable game that can be replayed and used to test changes to unit stats and AI policies.

### M4 — Controls, Canvas inspector and visual quality
**Related work:** #178 (runtime keyboard/mouse Action Map), #167 (variable-driven axes), #357 (renderer benchmark), #182 and the existing Canvas branches.

Deliverables:
- logical action registry shared across game modes;
- configurable keyboard/mouse bindings with conflict detection and focus handling;
- same WorldSnapshot in top-down 2D, isometric, and later full 3D views;
- selection, multi-selection, inspect/edit panels, timeline and event log;
- variable axis mapping for speed, health, energy, mass, entropy metrics, etc.;
- measured comparison of the current Java2D/Swing/browser render paths before choosing a renderer.

Acceptance:
- no hard-coded independent keyboard listener per game mode;
- camera and UI operations are presentation-only;
- inspector labels include units and provenance;
- benchmark reports entity count, frame time, simulation time, memory, and machine/runtime details;
- accessibility check covers keyboard-only use, contrast, readable text and pause.

**Win:** the same world is easy to understand and control from a clean visual interface.

### M5 — Scenario editor and reproducible random generation
**Related work:** #283 (declarative mini-game block editor), #279, #308.

Deliverables:
- declarative JSON scenario package before introducing a new general-purpose DSL;
- editor for world bounds, spawn points, unit roles/stats, obstacles, resources, victory rules and seed;
- generated scenarios are saved with parameters and version;
- scenario validator and "preview before run" mode;
- import/export of portable game packages.

Acceptance:
- invalid references, negative/non-finite values, unbounded costs and impossible win conditions are rejected or explicitly warned about;
- editing a view does not mutate scenario data unless the user applies an edit;
- each generated world can be reproduced by its seed;
- one user-authored scenario can be exported and opened on a second machine.

**Win:** new labyrinth, Arena, Tower Defense and space-combat scenarios can be created without editing engine source code.

### M6 — Scale-out: spatial partitioning and fidelity management
**Related work:** #229 (Adaptive Simulation Regions), #269 (multi-rate clocks), PR #207 and renderer benchmark #357.

Deliverables, in order:
1. broad-phase spatial index (grid / quadtree / octree) for local interactions;
2. benchmarked N-body alternatives (direct summation baseline, Barnes–Hut approximation where valid);
3. worker-thread simulation and batched rendering / instancing;
4. visual Level of Detail, separate from simulation fidelity;
5. optional adaptive simulation regions with explicit error estimates, refinement criteria and hysteresis;
6. multiple integration time scales only for domains whose coupling and synchronization rules are specified.

Acceptance:
- benchmark population tiers (e.g. 100, 1,000, 10,000 entities) on stated reference hardware;
- record simulation steps/sec, render FPS/frame-time percentiles, memory, and invariant drift;
- exact-mode reference runs remain available for comparison;
- approximation is never silently enabled for a focused or high-risk region;
- aggregate/coarsen/refine operations document what is conserved and what information is lost.

**Win:** larger worlds become measurably smoother while local close-up physics remains inspectable.

### M7 — Research compiler and evidence-aware experiments
**Related work:** LUMINI Formula Compiler MVP, Matrix Core experiments / PAL, Infinity Canvas ResearchWorkspace 0.4.9.

Deliverables:
- connect supported scalar LUMINI formulas first; do not pretend the scalar compiler already solves arbitrary vector ODEs;
- attach formula ID, model status, units, assumptions, source, and implementation status to experiment runs;
- create parameter sweeps and Monte Carlo runs with fixed seeds;
- compare analytical references, exact baseline and approximations;
- distinguish spatial Shannon entropy, velocity alignment, thermodynamic entropy, game balance and strategy diversity as separate measures;
- forecasts include a binary target, deadline, model version and method; record calibration only after enough outcomes.

Acceptance:
- unit/dimension checks reject incompatible formulas;
- every research signal links to model version, assumptions, source and run;
- a successful compile/test is labelled software verification, not empirical validation;
- speculative concepts such as Ether levels, FTL or collective consciousness stay OPEN/HYPOTHESIS/FICTION until testable definitions and independent evidence exist.

**Win:** a player can turn a curiosity into a reproducible, inspectable experiment and a small learning quest.

### M8 — Collective campaigns and sustainable open contribution
**Related work:** #162, #158/#160, #283, the repository contribution/governance docs.

Deliverables:
- optional co-op and AI-vs-AI scenarios;
- contributor ledger with distinct code, tests, documentation, art, translation, moderation and compute contributions;
- open formats, attribution and clear licenses;
- compute budgets and fairness diagnostics;
- campaign/quest progression that rewards learning, collaboration and validated improvements, not compulsive play.

Acceptance:
- co-op actions are permissioned, attributable and replayable;
- contribution credit is auditable and not converted into guaranteed monetary value;
- local/private scenario data is not uploaded without explicit user action;
- all public example data is synthetic or properly sourced/licensed.

**Win:** the project becomes useful to other contributors, not just a local prototype.

## 4. Recommended first three work packages

Do not start all phases at once. The short path is:

1. Finish and review M0 in PR #361.
2. Make M1 snapshot contract the next integration target, reusing #97 and PR #205.
3. In parallel only when interfaces are stable, finish M2 with PR #207 and issue #208.
4. Build M3 as one small playable Arena slice, using #279/#307 rather than expanding into a complete RTS immediately.

M4/M5 follow the first playable test. M6 is justified only after performance measurements show a bottleneck. M7 research extensions are layered on stable snapshots and reproducible runs. M8 is a later product/community phase.

## 5. Risk register and countermeasures

| Risk | Countermeasure |
|---|---|
| Duplicated engines and schemas | mandatory reuse review; one canonical snapshot |
| Game values misread as SI | UnitScaleProfile required at adapter boundary |
| "Conservation" claims hide sources/sinks | explicit mass/resource/energy ledgers |
| Infinite precision or dt promises | finite step, convergence and error budgets |
| Visual detail overwhelms usability | playable 2D-first slice; staged isometric/3D views |
| Large worlds run slowly | profile first; add spatial index, workers and LOD in order |
| Random results cannot be reproduced | explicit seed and event log |
| AI has hidden advantage | shared observation/action contract |
| Speculation presented as science | epistemic status, source, assumptions and falsifiable prediction |
| Reward systems become coercive | optional XP, neutral pause/skip, no penalty loops |

## 6. Definition of done for every milestone

- [ ] Source and documentation committed to a branch / pull request.
- [ ] Reproducible build or launch instructions.
- [ ] Automated tests for acceptance criteria.
- [ ] At least one saved example scenario or fixture.
- [ ] Run output / benchmark / screenshot as relevant.
- [ ] Known limitations and non-claims documented.
- [ ] Handoff note says what is complete, what is not, and the next smallest task.

## 7. Existing work map

This roadmap coordinates existing work; it does not create duplicates:

- First browser lab package: PR #361 (this branch).
- Snapshot bridge: issue #97; immutable Scene Snapshot: PR #205.
- Grid density / collision / combat reference core: PR #207; legacy Unit adapter: issue #208.
- First shared playable slice: issue #279; direct-control Arena: issue #307.
- RTS economy + tactical combat: issue #308.
- Input Action Map: issue #178; variable axis mapping: issue #167.
- Renderer measurement: issue #357.
- Adaptive simulation regions: issue #229; multi-rate Gravity Lab: issue #269.
- Declarative mini-game editor: issue #283.

**Status rule:** an open issue or draft PR is planned/in review, not a merged capability. Update this roadmap only after verifying the relevant merged code and tests.
