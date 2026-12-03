# Matrixgame Development Handoff — Pause & Recovery
**Date:** 2026-12-03  
**Repository:** `andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit`  
**Branch:** `feature/infinity-canvas-causal-graph-2026-12-03`  
**Purpose:** Preserve context and define a low-friction restart. This is a planning/handoff record, not a claim that the application was executed or that all tests passed.

## 1. User-facing decision
Pause active implementation and setup attempts for now. The user currently cannot upgrade to a paid ChatGPT plan and does not want further workarounds that create more friction than progress. Do not make Plus, local installation, terminal commands, ZIP extraction, Codespaces, or account setup prerequisites for continuing useful design/review work.

The next interaction should respect the pause. Do not automatically start another installation quest. Resume only when the user chooses to do so and an actionable input or capability is available.

## 2. Working principles
1. **Friction budget:** Never recommend a multi-step technical path before checking prerequisites, likely failure points, and a simpler alternative.
2. **Evidence before enthusiasm:** Distinguish implemented, inspected, executed, tested, and merely planned work.
3. **Preserve working software:** Start from the user's known-working Grid Evolution simulation when its source becomes available. Do not replace it with a new architecture by default.
4. **Small vertical slices:** One user-visible improvement at a time, with an observable result and a reproducible test.
5. **Reusable by design:** New modules should have explicit inputs, outputs, state ownership, dependencies, capabilities, versioning, and tests so they can be reused across grid games, physics simulations, board games, and other Matrixgame environments.
6. **Human-first didactics:** Controls and goals must be discoverable in the running experience. Do not make the user memorize hidden commands or repeatedly transfer code between tools.
7. **No false completion:** A test is "passed" only after it has actually been run and its result recorded. A GitHub commit is "saved" only after the write operation returns a commit SHA.
8. **Accessible, affordable entry:** Core learning and play should not depend on paid AI subscriptions. Keep a path for manual/browser use and document optional higher-capability workflows separately.

## 3. Verified repository state from the branch README
The file `apps/infinity-canvas-mvp/README.md` was fetched successfully from the branch. It documents:
- A dependency-free, local-first browser prototype.
- A static-server launch path; README currently suggests `python -m http.server 8000`.
- WorldSnapshot import using `data/asterion-axis-demo.v1.json`.
- Causal Trace import using `data/causal-newtonian-demo.v1.json`.
- Pan, object dragging, cursor-centred zoom, selection, inspector, and search.
- Read-only WorldSnapshot grid display and selectable numeric X/Y axis projection.
- Causal trace adapter, tick filtering, graph overlay, node inspection, provenance.
- Reusable module manifest/compatibility helpers and capability allowlist.
- Newtonian dynamics core at `src/newtonian-dynamics.js`, manifest `modules/newtonian-dynamics.module.json`, tests `tests/newtonian-dynamics.test.js`.
- The Newtonian core uses SI units and semi-implicit Euler integration; README explicitly says it does **not yet** include gravity, collision detection, or relativistic physics.
- Tests are documented as requiring Node.js 20+ and invoked with `node --test apps/infinity-canvas-mvp/tests/*.test.js`.

**Important limitation:** Fetching the README verifies the documentation exists on this branch. It does not prove that the browser app was launched on the user's machine, that the Newton demo ran, or that the tests were executed in this session. The Canvas is described as a document editor/read-only snapshot visualizer, not the canonical simulation engine. Canvas object movement changes local layout coordinates only.

## 4. Current project status — evidence labels
### FACT — inspected in this session
- The branch README exists and was readable through the connected GitHub integration.
- The documented Canvas has import, axis mapping, causal graph, and Newtonian-core components as listed above.
- The README itself states the Newton core has no gravity or collision detection yet.

### USER-REPORTED — preserve as important context
- The user's Grid Evolution simulation previously worked well and is a preferred known-good starting point.
- Repeated PowerShell, Git, ZIP, local-server, and Codespaces instructions created substantial frustration and reduced motivation.
- The user currently cannot pay for ChatGPT Plus and does not want paid-plan access treated as a prerequisite.
- The desired outcome is an enjoyable, motivating, reusable collaborative simulation environment, not endless setup work.

### NOT VERIFIED
- Whether the current branch app can be launched successfully in the user's browser.
- Whether all tests pass on the current branch.
- Whether the Newton demo is currently a complete gravity simulation.
- Whether the user's original Grid Evolution source is present in the repository or available as an attachment in this session.
- Whether Codespaces is enabled for the user's account/repository.

## 5. Restart sequence — recommended order
### R0 — Recovery and baseline
When the user is ready, locate and inspect the original working Grid Evolution source first. If unavailable, ask for the smallest source file or archive needed; do not ask the user to restructure it. Record the original launch method, controls, game rules, agent types, and known-good scenarios.

**Exit criteria:** A concise baseline description and one reproducible known-good scenario. No refactor yet.

### R1 — Reproducible tests
Add or identify tests around existing behaviour before changing it: grid boundaries, legal moves, update/tick order, scoring, agent decisions, save/load if present, and deterministic seeds where supported.

**Exit criteria:** Tests run in an available environment; exact command, runtime version, pass/fail count, and failures recorded. If not run, mark NOT RUN.

### R2 — Reusable simulation kernel
Only after baseline preservation, extract game-agnostic concepts behind stable interfaces:
- `WorldState` / entity state
- `Entity` and typed variables
- `Action` / interaction request
- `Rule` / transition function
- `Agent` / policy interface
- `TickEngine` / deterministic step orchestration
- `Event` / causal trace
- `Metric` / observable outcome
- `Scenario` / fixture and seed
- `ModuleManifest` / version, dependencies, capabilities, inputs/outputs

Keep rendering and UI separate from canonical simulation state.

### R3 — Input & contextual help
Design a data-driven input action map (keyboard and mouse) with remappable bindings, conflict detection, defaults, and a runtime help panel. Help should show controls, objective, current mode, selected entity, and available actions. Keep accessibility in mind: keyboard navigation, focus visibility, labels not relying on colour alone.

### R4 — Physics module
Treat Newton's laws as a classical-mechanics model, not universal axioms valid in every regime. Build in stages:
1. Units and state variables.
2. Inertial motion / force-to-acceleration.
3. Semi-implicit Euler integration with timestep controls.
4. Gravity as a separate force model using inverse-square attraction.
5. Conservation/benchmark checks and numerical error reporting.
6. Collision handling only after the force/integration baseline is tested.
Use SI units internally and explicitly label simplified game parameters. Do not claim Earth/Moon/planet validation until comparing against trusted reference data with tolerances.

### R5 — Infinity Canvas integration
Connect the simulation through a renderer adapter. Preserve the existing Canvas document model and read-only snapshot boundary until a deliberate, tested state-editing contract exists. Distinguish screen/layout coordinates from world/physical coordinates. Axis mappings should declare source variable, unit, scale, missing-value handling, and transform.

### R6 — Gamification and learning
Reward verified learning, useful contributions, reproducible tests, and improvements to other people's ability to build. Avoid activity-only XP and avoid pay-to-progress mechanics. Provide small missions with visible outcomes and optional deeper explanations.

## 6. Definition of done for every future module
A module is not complete until it has:
- A short purpose statement and non-goals.
- Versioned input/output contract and units where applicable.
- Explicit dependencies and capability/security boundaries.
- At least one deterministic example fixture.
- Automated tests that were actually executed, with results recorded.
- A concise user-facing usage/help description.
- A migration/compatibility note if an existing contract changes.
- A clear next step and a rollback path.

## 7. Immediate next action when work resumes
**Do not begin with Newton or Codespaces.** Begin by recovering the known-working Grid Evolution source and establishing its baseline. Then decide whether its current architecture can host the reusable kernel with minimal changes.

## 8. Project north star
"Make the game better than the players found it."  
"Nicht verbieten, sondern überbieten."  
"Wenn einer gewinnt, gewinnen alle."

The engineering translation: reduce friction, preserve working capability, make cause and effect inspectable, and make each improvement easier to reuse than the last.
