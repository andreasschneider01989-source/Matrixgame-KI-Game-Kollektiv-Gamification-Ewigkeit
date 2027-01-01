# GravitySim ↔ Infinity Canvas — Integration and Research Savepoint

**Snapshot date:** 30 December 2026  
**Scope:** Legacy Java GravitySim (2023 archive and 30.12.2026 user-edited source), Infinity Canvas 0.5.0 / Gravity Lab, GUI recovery, reproducible dynamics, orbital initial conditions and research hypotheses.  
**Status:** Analysis and roadmap. This document does not claim that the proposed integration has been implemented.

## Executive summary

The two simulator lines should be treated as complementary assets, not competitors.

- **Legacy GravitySim** contributes a compact, highly adjustable pair-interaction experiment, a distinctive black/green matrix control surface, mass-point generators, and a direct way to scale interaction count with an iteration value. The user reports that this path currently feels substantially faster and allows many more mass points to be observed.
- **Infinity Canvas / Gravity Lab** contributes a more complete separation between simulation state and view state, mouse-wheel zoom, camera navigation, box selection, multi-selection, inspection, editable scenario parameters, 3D projections, deterministic numerical tests, direct N-body reference dynamics, adaptive stepping and approximate tree methods.
- **The integration goal** is to preserve the legacy interaction mode and visual language while making it portable, inspectable, reproducible and comparable against the validated Newtonian reference. The old algorithm must not be silently relabelled as a physically validated Newtonian 3D solver.

The key design rule is: **one canonical physical state and reference solver; multiple clearly labelled interaction and approximation modes; one shared Canvas and UI; explicit provenance for every run.** Reuse the existing Gravity Lab consolidation work (#269), evidence bridge (#272), legacy recovery task (#353), and numerical precision work (#350). Do not add a third gravity solver, renderer or quest engine.

## 1. Evidence and source inventory

### 1.1 Sources actually inspected

1. User-supplied edited Java source: **Eingefügter Text(20261230-183838).txt**, 2,224 rendered lines. This is the current 30 December source used for the button and interaction review. It is not yet a versioned repository source file.
2. User-supplied **GravitySim25-04-2023.zip**, 67 entries:
   - 32 Java source files;
   - 32 compiled .class files;
   - Eclipse project metadata and settings;
   - no acm.jar.
3. Archive sources inspected directly:
   - src/farbpunkte/MassekugelnReloaded7.java;
   - src/farbpunkte/KreisPunkt.java;
   - .classpath, .project, .settings/org.eclipse.jdt.core.prefs.
4. Existing Matrixgame repository work inspected:
   - Gravity Lab consolidation issue #269;
   - evidence-aware model bridge issue #272;
   - legacy recovery issue #353;
   - numerical precision / parameter sweep issue #350;
   - Infinity Canvas / Adaptive Gravity Lab 0.5.0 draft PR #349;
   - documentation review PR #354.
5. Existing Infinity Canvas 0.4.9 research workspace and the 0.5.0 draft sources for MatrixgameInfinityCanvas, GravityLab3DApp, GravityEngine, BarnesHutGravityEngine, MutualBarnesHutGravityEngine, GravityFractalModuleLab, and GravityLab51Scenario.

### 1.2 What has and has not been run

The legacy GUI was **not** launched. The archive lacks the ACM library referenced by the project. The active application class extends acm.program.GraphicsProgram and imports acm.graphics classes, so the complete GUI cannot be claimed to compile or run from the ZIP alone.

A headless probe of the archived KreisPunkt.java helper did compile and run after explicitly selecting the legacy source encoding:

**javac -encoding Cp1252 ...**

The probe results are recorded in Section 3. This validates only the inspected helper methods, not the legacy GUI or the full simulator.

The current user's report that the repaired interface and old algorithm run faster is stored as **USER_OBSERVATION**. No matched wall-clock benchmark or controlled particle-count comparison has yet been run.

## 2. Legacy simulator: active path and design value

### 2.1 Active interaction chain

The current edited MassekugelnReloaded7 source calls getKreisGrav4(t) from the mouse handler. That method performs t random selections of two entries from strukt and calls:

**a.grav(b)**

The archived KreisPunkt.grav() implementation then calls, in sequence:

1. this.kpbesch(kp);
2. this.move();
3. kp.kpbesch(this);
4. kp.move().

This is a sampled pair-interaction loop. Work per invocation is principally governed by the selected iteration count, rather than by a guaranteed complete evaluation of every pair. It is therefore plausible that it feels responsive at high particle counts. It also samples with replacement; repeated pairs and self-pair selections can consume iterations without adding a new distinct interaction.

This gives the legacy path a useful identity worth preserving:

**LEGACY_STOCHASTIC_PAIR_MODE** — fast, sampled, stochastic interaction experiment; not the canonical Newtonian reference.

### 2.2 The active force path is planar

In the archived KreisPunkt.kpbesch() implementation, the squared distance is calculated from X and Y only:

**distq = (dx * dx) + (dy * dy)**

The same planar distance is then used to normalise all three acceleration components, including Z. The separate kpbeschNorm() method calculates the full three-dimensional separation and forms the corresponding normalised inverse-square acceleration. However, the active grav() method calls kpbesch(), not kpbeschNorm().

This explains why the active path is not a correct general 3D point-mass force law.

### 2.3 Movement is stochastic, not a fixed-time integrator

The archived move() method draws a fresh random value r and advances each position by a velocity component multiplied by r. The update does not expose a fixed physical time step dt, nor does it provide the usual deterministic integration contract. In addition, grav() moves the first point before calculating the second point's response, so the two sides are not evaluated from one shared pre-step state.

These are not reasons to discard the experiment. They are reasons to label it precisely and compare it honestly.

### 2.4 Reproducible helper-method probe

A small Java test harness was compiled against the archived KreisPunkt.java. It used equal unit masses and isolated cases:

| Test | Result |
|---|---:|
| Active kpbesch() with separation only in Z | Δvz = 0.0 |
| kpbeschNorm() with the same Z-only separation of 10 | Δvz = 0.01 |
| kpbeschNorm() at distance 2 | acceleration component 0.25 |
| kpbeschNorm() at distance 4 | acceleration component 0.0625 |
| Ratio, distance 2 / distance 4 | 4.0 |

The Z-only test establishes a concrete regression case: a 3D interaction must not disappear merely because the XY projection of the separation is zero. The distance 2/4 test confirms the expected inverse-square scaling for this isolated helper-method setup. It does not validate the rest of grav(), the stochastic movement, or a full orbital simulation.

### 2.5 Legacy capabilities to retain as source-derived features

The old source contains more than a simple particle animation:

- a matrix of numeric controls, with iteration and zoom among the values used by the current application;
- mass-point count and multiple scenario generators;
- position and velocity values (x, y, z, dx, dy, dz);
- selected-particle inspection and value editing;
- varied-mass and random initial-condition experiments;
- hierarchical eight-child mass-point experiments;
- XY rendering and a distance/speed scatter-style display;
- stochastic pair, chain and multi-point interaction experiments.

The source is historically valuable. Preserve it unchanged as an attributable reference fixture while migrating selected behaviour into tested, current project structures.

## 3. The green matrix control surface

The green matrix is not merely a generic toolbar. It is an editable parameter surface: black cells, bright green outlines/lines, green text and numeric values. Its compact, repetitive structure is part of the simulator's visual identity and should be retained.

The edited source uses an 80-pixel cell size and draws a 3-column × 8-row matrix. The intended per-cell controls are:

| Click region inside a cell | Operation |
|---|---|
| Bottom left | decrement by 1 |
| Bottom right | increment by 1 |
| Top left | divide by 2 |
| Top middle | set to 0 |
| Top right | multiply by 2 |

The current source already expresses these five arithmetic operations. The repaired hit-testing must first determine the cell index, then calculate the click coordinates relative to that cell. Each cell's value must remain independently editable. Green numeric labels must not be truncated.

The source also reveals why the matrix could disappear or misbehave:

- the initial rendering call passes a 1×8 grid, but test2() accesses the third column (ButtonCount[2][1]);
- the later mouse handler redraws a 3×8 grid, so initialisation dimensions are inconsistent;
- removeAll() is used by world renderers, deleting controls drawn on the same canvas;
- the screen origin and cell pitch are hard-coded;
- a test GOval is inserted repeatedly inside the cell loop;
- UI click handling and simulation advancement are coupled in the same mouse handler.

**Integration rule:** preserve the green matrix styling and its arithmetic semantics, but place it in a dedicated UI layer. Redrawing the world must never delete, duplicate or move the control panel. A click on a parameter cell must not advance physical simulation time unless the user explicitly invokes Step or Play.

## 4. ACM dependency and reproducible use by other people

The Eclipse .classpath references an absolute local path:

**C:/Users/imper/acm.jar**

The archive does not contain this JAR. The GUI imports acm.graphics.* and extends GraphicsProgram. Consequently, another contributor cannot obtain a clean build merely by cloning the source and importing the project. An Eclipse Build Path note is not a portable dependency declaration.

The helper class KreisPunkt.java itself uses standard Java/AWT types and was independently compiled with the legacy character encoding. The UI is the principal ACM obstacle.

**Recommended direction:** port the recovered UI to the existing Infinity Canvas Swing/AWT layer rather than creating a parallel ACM distribution path. Keep the physics/model code independent of UI libraries. The clean-checkout acceptance test must:

1. require only the documented JDK and repository dependencies;
2. build without an untracked local JAR or a developer-specific absolute path;
3. run deterministic headless model tests without opening a GUI;
4. run the GUI from the documented launch script;
5. state the minimum Java version and source encoding explicitly.

The archive uses Java 8 project settings. The current Gravity Lab draft has a Java 11 validation path. The eventual port should follow the current repository's supported Java baseline, rather than preserving the old Eclipse setup by default.

## 5. What Infinity Canvas already provides

The repository already contains useful components; the integration should extend them, not duplicate them.

### 5.1 Main Infinity Canvas 0.5.0 draft

The draft branch in PR #349 includes:

- mouse-wheel zoom anchored to the cursor;
- camera movement with arrow keys and pan by Space+drag or middle mouse;
- left-click selection and drag-box multi-selection;
- additive selection with Shift;
- right-click movement, attack and build commands;
- an inspector that exposes unit attributes;
- an existing camera / simulation separation;
- Java 11 CI and a headless self-test entry point.

The main Canvas currently assigns right-click to world commands. Therefore right-drag camera movement needs a deliberate gesture contract; it must not simultaneously issue a movement/attack/build order.

### 5.2 Gravity Lab 3D view

The companion GravityLab3DApp already offers:

- XY, XZ and YZ projections;
- mouse-wheel zoom;
- pan by dragging;
- configurable satellite mass, orbit radius, speed factor and module edge;
- numerical status and diagnostics;
- JSON snapshot export.

The gravity view currently pans on drag, while the main strategy Canvas has its own command gestures. A unified input policy should be agreed rather than allowing each window to interpret the same mouse button differently.

### 5.3 Proposed gesture contract

Recommended behaviour for the integrated world view:

- **Mouse wheel:** zoom around the cursor's world point.
- **Right mouse held + drag:** pan the camera in X/Y.
- **Right mouse tap without movement:** issue the currently selected context command (move/attack/build).
- **Left click:** select one object.
- **Left drag:** rectangular selection.
- **Shift + click/drag:** add to or extend selection.
- **Middle drag or Space + left drag:** optional alternative pan gesture for accessibility.
- **Arrow keys / WASD:** optional discrete camera movement when focus is on the Canvas.

Implementation detail: right-click commands must be deferred until mouse release. If the pointer moved beyond a small drag threshold, treat the gesture as pan instead. Otherwise treat it as a click command. This avoids dispatching an order at mouse-down and then also panning on mouse-drag.

## 6. Arbitrary variable-to-axis mapping

The requested ability to place arbitrary variables on arbitrary screen axes fits naturally as a second view mode: a **variable scatter plot**, separate from the spatial world projection.

Example bindings:

- X-axis: mass;
- Y-axis: speed;
- point colour: energy;
- point size: radius;
- optional Z-axis / depth: acceleration;
- filters: selected IDs, mass interval, speed interval or object group.

Each axis binding needs a variable ID, display label, unit, numeric accessor and optional transform. The display must retain the original value and unit in the inspector. Normalisation may be offered for visibility, but must never silently replace the stored physical value.

A graph of mass [kg] versus speed [m/s] is a data visualisation, not a spatial coordinate system and not a new physical equation. The UI must keep these modes distinct.

Suggested view presets:

1. Spatial XY / XZ / YZ projection.
2. Position-space scatter (x vs y, colour by z).
3. Phase-space (position vs velocity).
4. Mass–speed distribution.
5. Energy–radius distribution.
6. Custom X/Y/Z/colour/size bindings.

## 7. Mass-point palette, copy/paste and live editing

The requested mass-point library can be implemented as a **blueprint palette**. A blueprint is a template, not yet a simulated body.

A versioned clipboard format should include:

- stable blueprint ID and schema version;
- label and optional colour/render style;
- mass and mass unit;
- position vector and coordinate-frame ID;
- velocity vector and velocity unit;
- optional radius/size and its meaning;
- source / provenance and model status;
- optional initial-condition preset (free state, circular orbit, elliptical orbit).

Recommended interaction:

1. Copy one or several selected mass points as a JSON/CSV snapshot.
2. Paste them into the green/compact palette as reusable templates.
3. Choose a template and position preview.
4. Click the world to instantiate it at the cursor's world coordinate, or enter exact values.
5. Inspect and edit the created body through the existing selection inspector.

For multi-selection, reuse the Canvas drag box and Shift-add semantics. The inspector should show common values and per-object differences for a selection, with batch editing only where the operation is well-defined.

**Runtime safety and reproducibility:** editing a running simulation should create a queued model command. Apply it at a documented tick boundary, record before/after values and units, and include the edit in the run event log. Camera changes remain view-only and do not mutate physics state.

## 8. Orbital initial conditions and numerical correctness

### 8.1 Initial-condition generator

For an isolated two-body Newtonian circular orbit, relative circular speed is

**v_rel = sqrt(G * (M + m) / r)**

and for a test mass with m << M this approaches sqrt(G * M / r). The relative velocity must be tangential to the separation vector. For a barycentric initial state, split the relative positions and velocities according to the two masses so the centre-of-mass state is what the scenario requests.

For an elliptic Kepler orbit, the vis-viva relation is

**v² = μ * (2/r - 1/a)**, where **μ = G * (M + m)**.

The initializer should accept orbital elements (a, e, inclination, ascending node, argument of periapsis and true anomaly), convert them to position/velocity in a declared frame, and validate the resulting energy and angular momentum. Existing analytic Kepler reference work in the repository should be reused.

A multi-body orbit is not generally an exact isolated Kepler ellipse: satellite–satellite interactions, extra bodies and finite integration steps perturb the orbit. Initialisation and subsequent orbital behaviour must be tested separately.

### 8.2 Existing 51-core / six-satellite scenario

The 0.5.0 draft already defines a MODEL with one central mass of 1836 electron-mass units and six dynamically integrated satellite point masses in three orthogonal orbital planes. The circular speed is initialised using the central mass and G_MODEL = 1. The 51 coordinates are currently a geometry overlay, not 51 dynamically bound particles. The default residual satellite-mass split is arithmetic by construction, not evidence that a proton consists of six physical satellites.

This is valuable as a selectable research scene, but the model must retain its MODEL label and arbitrary units until an explicit SI calibration and physical theory exist.

### 8.3 Existing solver work to reuse

The 0.5.0 draft already includes distinct numerical strategies with different contracts:

| Component | Current role | Guardrail |
|---|---|---|
| GravityEngine | Direct pairwise Newtonian reference; velocity-Verlet; O(N²) | Keep as correctness baseline |
| AdaptiveGravityIntegrator | Step-doubling error estimate, reject/accept and adjust next step | Record accepted/rejected steps and tolerances |
| BarnesHutGravityEngine | Target-local octree approximation | theta=0 is the direct-force path; positive theta trades accuracy for fewer source evaluations |
| MutualBarnesHutGravityEngine | Experimental reciprocal cell-pair approximation | Compare with direct reference; interaction count is not wall-clock speedup |
| GravityFractalModuleLab | Static hierarchical mass modules and external-field probes | Not yet a dynamic tree integrator |

No new standalone solver should be created for the legacy port. The old interaction path should first be preserved as a labelled comparison fixture or adapter inside the existing model/test boundaries.

### 8.4 Precision and simulation time

Java double provides finite binary64 precision; it does not permit infinitely small useful increments at any absolute simulation time. A step that is too small to change the accumulated clock is not a valid simulation advance. The existing engine explicitly checks for this condition.

The route to more precision is not simply to lower dt indefinitely. Use:

- scale-aware absolute and relative tolerances;
- convergence sweeps over dt and integration policies;
- event / close-encounter detection;
- multi-rate substeps where different domains need different scales;
- explicit time units and a stable absolute-time contract;
- existing SimulationTime / SplitVector3D precision work where compatible;
- recorded minimum and maximum accepted time step;
- comparisons against analytic solutions and a tighter independent reference.

A smaller step can improve truncation error while increasing computation and round-off accumulation. Report accuracy and cost together.

## 9. Geometry, fractals and the sixth-electron-mass hypothesis

The proposed modular mass-point picture is a useful hypothesis generator and simulation family. Its claims need distinct statuses:

- **FACT / arithmetic:** an exact factorisation or ratio identity can be checked as arithmetic.
- **MODEL:** a chosen set of point masses, contractions, mass weights, symmetries and a force law can be simulated.
- **HYPOTHESIS:** the proposal that these structures correspond to physical sub-masses or explain gravity, electron/proton properties or 3D space.
- **OPEN:** whether the model predicts an independent observable better than established alternatives.

The current 51-point geometry audit reports centroid zero and second-moment tensor 58 I, but fourth-order moments retain cubic anisotropy (pure/mixed ratio 3.5 rather than the rotationally invariant ratio 3). The result is second-moment isotropy, not complete rotational symmetry.

The recursive icosahedral module experiment has a 12-child hierarchy and a static field traversal. For the inspected depth-4 seed it produces 20,736 leaves; the generator permits 248,832 at depth 5. In selected external probes, the reported maximum relative field error was approximately 5.75610e-5 at theta=0.25, with mean 12.4 source evaluations versus 20,736 direct leaves. At theta=0.50, the reported error was approximately 2.41275e-3, with mean 3.9 evaluations. These are **static exterior-field** results for the selected probes, not a dynamic N-body speedup claim.

The next test is a dynamic comparison against direct N-body trajectories using identical initial conditions, seed, units, observation time and force-evaluation budget. Measure orbit residuals, energy, linear momentum, angular momentum, close-encounter behaviour and runtime.

Newton's motion axioms alone do not derive the universal-gravity force law. Inverse-square scaling follows under a three-dimensional isotropic radial-flux model with conserved flux through spheres, but that conditional geometric derivation does not establish that the universe must have three dimensions. Similarly, a sixfold mass partition or a visually compelling fractal pattern is not evidence of physical substructure without an independently testable prediction.

At proton/electron scales, the existing research note records that point-particle Newtonian gravitational attraction is about 4.41 × 10^-40 of Coulomb attraction. A G=1 geometric experiment is therefore not a proton-binding model. Keep the mass-ratio / fractional-mass hypothesis separate from established gravity and electromagnetic models.

## 10. Integrated architecture proposal

Use the existing project architecture as a single vertical slice:

1. **Physics/model layer:** canonical mass-point state, units, force law, collision/softening policy and integrator. Direct Newtonian GravityEngine remains the reference.
2. **Legacy experiment adapter:** preserves the sampled random-pair interaction and its original stochastic semantics; clearly marked LEGACY_STOCHASTIC_PAIR_MODE. It is not silently mixed with deterministic Newtonian state updates.
3. **Run manifest / event log:** seed, version, solver ID, algorithm parameters, G, softening, units, initial conditions, time-step policy, camera-independent world state and all user edits.
4. **WorldSnapshot:** immutable/read-only view for renderers and inspectors. The camera, axes and panel layout do not change physical state.
5. **Infinity Canvas view:** reuse the 0.5.0 Canvas, projection and selection work. Add the custom scatter-plot view and preserve XY/XZ/YZ world projections.
6. **Green matrix and palette:** independent UI components; green matrix controls numeric parameters, mass-point palette stores reusable blueprints.
7. **Inspector:** single/multi-select, values with units, editable fields, queued changes and a clear read-only/live-edit status.
8. **Portable build:** standard project launch script and CI; no absolute ACM JAR path or missing external GUI library.

This is an integration of existing components and source-derived behaviours. It is not a proposal for a third gravity engine or a third Canvas.

## 11. Quest campaign and acceptance criteria

All quests are replayable. Failed checks are diagnostic signals, not penalties. Completion is based on reproducible evidence, not on visual polish or a high particle count.

### GQ-00 — Preserve and identify the legacy reference
**Status:** source inventory and helper-method probe complete.  
**Acceptance:** archive remains attributable; active method chain is recorded; stochastic mode is explicitly labelled; no source is overwritten.

### GQ-01 — Portable launch without ACM
**Status:** BACKLOG.  
**Acceptance:** clean clone builds and launches using documented JDK/project dependencies; no absolute local JAR; model tests run headless; GUI runs from a standard script.

### GQ-02 — Legacy speed/accuracy comparison
**Status:** BACKLOG.  
**Acceptance:** fixed seeds and initial states; compare sampled-pair mode with direct Newtonian reference; record pairs/second, force evaluations, wall time, particle count, acceleration residuals and trajectory divergence. Label stochastic and deterministic modes separately.

### GQ-03 — True 3D force regression
**Status:** helper regression identified; integration pending.  
**Acceptance:** Z-only separation produces nonzero 3D acceleration; XY, XZ and YZ rotations agree; force symmetry and mass scaling pass; inverse-square test gives fourfold acceleration when distance halves.

### GQ-04 — Green matrix and camera controls
**Status:** design recovery started; integration pending.  
**Acceptance:** 3×8 values remain independent; redraw never deletes the panel; cell click performs only the five specified arithmetic operations; wheel zoom is cursor-anchored; right-drag pans; right-click tap remains a world command.

### GQ-05 — Variable axes and inspector
**Status:** BACKLOG.  
**Acceptance:** any supported scalar variable can be assigned to X/Y/Z/colour/size with label and unit; spatial projection remains separate; click and box selection work; edits are validated and event-logged.

### GQ-06 — Mass-point palette and clipboard
**Status:** BACKLOG.  
**Acceptance:** versioned JSON/CSV copy/paste; unique IDs; validation of finite values, mass positivity, units and frame; preview before insertion; multi-object placement and inspector editing.

### GQ-07 — Kepler orbital initializer
**Status:** BACKLOG; reuse existing Kepler reference.  
**Acceptance:** circular and elliptical initial conditions reproduce analytic two-body reference within documented tolerances; barycentric setup is correct; multi-body perturbations are reported rather than hidden.

### GQ-08 — Adaptive precision and hierarchical force comparison
**Status:** existing solver and static tree experiments available; dynamic comparisons remain open.  
**Acceptance:** matched-force-budget benchmark; fixed/adaptive convergence; direct vs Barnes–Hut trajectory checks; dynamic module-tree test; conservation and close-encounter diagnostics; runtime recorded separately from interaction-count proxies.

## 12. Current repository routing

| Existing work | Role in this savepoint |
|---|---|
| Issue #269 | Authoritative Gravity Lab consolidation and multi-rate time architecture |
| Issue #272 | Evidence-aware model, geometry, proof-to-simulation and hypothesis boundaries |
| Issue #350 | 51-point geometry, precision sweep, fractal module audit and future dynamic comparison |
| Issue #353 | Recover the legacy panel, scenarios, inspector and portable Canvas integration |
| Draft PR #349 | Infinity Canvas 0.5.0 and Adaptive Gravity Lab; currently unmerged and stacked |
| Draft PR #354 | Legacy GravitySim 2023 source audit and this additional savepoint documentation |

The 0.5.0 draft PR is not merged into main. The legacy documentation PR is also a draft. Their existence is not equivalent to a released, generally available application. Merge order and existing parent dependencies should be respected.

## 13. Immediate implementation order

1. **Keep the archive and current edited source intact.** They are reference material, not disposable prototypes.
2. **Finish the green matrix recovery** in the standalone legacy source, including stable 3×8 initialization, correct cell-relative hit-testing, full numeric labels, and independent overlay rendering.
3. **Build a headless regression harness** for kpbesch, kpbeschNorm, grav and move. Add the Z-only test as a permanent regression.
4. **Add a matched benchmark** that distinguishes sampled interactions from complete force evaluations. Do not compare unlike algorithms using only frames per second.
5. **Integrate the old matrix controls and mass-point palette into the existing Infinity Canvas UI** after the #269 solver/API decision is settled.
6. **Add the variable-axis plot, mass-point inspector, JSON/CSV clipboard and Kepler initializer** as view/editor capabilities, not as new solvers.
7. **Run convergence and dynamic tree comparisons** using #350, retaining direct N-body as the reference.

## 14. Savepoint status

**Completed in this analysis**
- Current edited source and original archive identified.
- Active legacy interaction path reconstructed.
- Planar-vs-3D acceleration distinction confirmed from source.
- Headless helper-method probe compiled and executed.
- ACM portability failure documented.
- Existing Infinity Canvas / Gravity Lab capabilities and relevant repository work mapped.
- Integrated architecture and eight replayable quests specified.

**Not completed / not claimed**
- No new application code has been merged.
- Legacy ACM GUI has not been launched.
- No wall-clock performance benchmark has been run.
- No production-quality 3D legacy port has been built.
- No live-edit inspector, clipboard palette or arbitrary-axis UI has been implemented by this savepoint.
- No new physical law, proton substructure or unified explanation of gravity and 3D symmetry has been established.

**Next review gate:** use the headless test harness and the existing #269 / #350 acceptance criteria before changing the physical update path. Preserve the fast legacy mode as a distinct experiment while improving 3D correctness and numerical control.

---

**Project principle:** Let's play, let's be, let's build, let's improve — with source preservation, reproducible tests, explicit assumptions and open-source reuse.
