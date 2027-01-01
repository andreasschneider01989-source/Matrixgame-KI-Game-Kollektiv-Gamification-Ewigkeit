# Legacy GravitySim 2023 — Reverse Engineering, Recovery and Matrixgame Integration

**Review date:** 2026-12-30  
**Artifact:** GravitySim25-04-2023.zip  
**Original repository:** https://github.com/AndreasSchneider89/meine-java-projekte  
**Archive path:** https://github.com/AndreasSchneider89/meine-java-projekte/blob/main/GravitySim25-04-2023.zip  
**Instagram context:** https://www.instagram.com/p/CsJ9tCbMLEg/  
**Archive SHA-256:** 620ee87df700fab66cd4355e446d34d7b717cf76b415002a6fafb04dad72e87a  
**Review status:** SOURCE-INSPECTED; selected pure-Java methods executed; legacy ACM GUI not launched.

## Executive summary

The 2023 archive contains substantial exploratory work worth preserving. Its strongest reusable assets are not a production-ready N-body solver, but:

1. a visually distinctive, canvas-drawn control panel with many parameter-editing and particle-inspection affordances;
2. a family of scenario generators for particle counts, mass distributions, positions and initial velocities;
3. a 3D point-mass data structure with a mathematically promising normalized inverse-square acceleration method;
4. early hierarchical / eight-child substructure ideas;
5. separate stochastic and wave-like experiments that should remain separate model families.

The most important recovery finding is a plausible explanation for the missing or displaced control bar. In MassekugelnReloaded7 the canvas is fixed at 3000 × 3000 pixels, the toolbar is drawn at the hard-coded position (1500, 30), and every major world redraw calls removeAll(). The physics redraw therefore deletes the toolbar. On top of that, one render path initializes the button arrays as one column while the mouse handler later assumes three columns. This is a concrete structural defect, not merely a visual preference problem.

The main Newtonian loop does **not** consistently use the promising 3D method. The active grav() method calls kpbesch(), which computes distance using only X and Y, then moves one body before processing the other. The 3D normalized method kpbeschNorm() is present but is not called by that path. A small isolated Java harness confirmed:
- kpbeschNorm() for masses 2 and 3 at separation 4 gives accelerations 3/16 and -2/16 for G=1, with zero net momentum increment;
- kpbesch() gives zero acceleration when the two bodies differ only in Z;
- gravity() returns 2/3 for masses 2 and 3 separated by 5, while the expected mass-product / r² value is 6/25.

**Integration decision:** do not create a third gravity solver. Reuse the legacy project as a source of UI ideas, scenario presets, visual styles and research prototypes. Route physical state and force calculation through the existing Gravity Lab integration path after the overlapping PR stacks in issue #269 have been reconciled. Use issue #272 for claim/evidence typing, dimensional geometry and the proof-to-simulation bridge.

## 1. Source scope and reproducibility

### 1.1 Archive inventory

The uploaded ZIP was successfully extracted and inspected.

| Measure | Result |
|---|---:|
| ZIP size | 330,619 bytes |
| Archive entries | 67 |
| Java source files | 32 |
| Compiled class files | 32 |
| Eclipse project metadata / preferences | 3 |
| Uncompressed archive contents | 1,102,358 bytes |
| Main source package | farbpunkte |
| Project style | Eclipse Java project, JavaSE-1.8 |

The archive includes both source and compiled output under bin. It is an old Eclipse workspace export rather than a self-contained modern build.

### 1.2 Build limitations

- The project expects the ACM Java graphics library from the absolute path C:/Users/imper/acm.jar.
- The archive does not contain acm.jar.
- There is no Maven pom.xml, Gradle build file, standalone build script or test suite.
- The main classes extend the ACM GraphicsProgram class and use GOval, GRect and GLabel.
- The source contains Windows-1252 text in comments; the selected pure-Java class compiles when that encoding is specified.
- The GUI could not be launched in this review because the required ACM dependency is absent. This report does not claim that the original interface was visually reproduced.

The pure-Java KreisPunkt class was compiled independently with javac and a small test harness. That gives direct execution evidence for the selected methods, but it does not validate the full GUI or the complete simulation.

### 1.3 Historical context visible in the supplied sources

The old repository README describes an earlier 2021 predecessor, GravityMaterieSimulator16122021.zip, and the class MassekugelnReloaded4. It describes the goal as visualising bodies with different masses in 3D and says the user can experiment with multiple simulations. That README is useful as project lineage, but it is not a technical specification of this 2023 ZIP.

The open Instagram Reel is titled **Quantum Mechanics by Gravity**, dated 12 May 2023. Its caption describes the goal as showing movements of different numbers of particles with different masses in 3D space and invites collaboration on the Java simulator. The caption establishes the design intent at that date. The moving video frames were not reliably available for frame-by-frame inspection, so no additional features are inferred from unseen footage.

## 2. Functional inventory

### 2.1 Main application family

The archive contains many versioned classes: Massekugeln, Massekugeln2SuperSave variants, Massekugeln3 variants, Massekugeln4 variants, MassekugelnNext variants and MassekugelnReloaded through Reloaded7. It also contains supporting classes such as KreisPunkt, MaterieStruktur, WellenSim, BasicEntro, TestSimulation, SimulationNr2 and Fluchtgeschwindigkeiten.

These versions are snapshots of an evolving experiment, not necessarily a clean chronological feature ladder. Reloaded7 is a useful inspection target because it contains the evolved panel and multiple generator modes, but its suffix alone does not establish that it is the most correct version.

### 2.2 Main particle model: KreisPunkt

KreisPunkt stores:
- mass;
- 3D position x/y/z;
- movement components dx/dy/dz;
- display size, color and fill state;
- ten auxiliary dimensions and ten auxiliary speed components;
- an eight-element child array called unterpunkte;
- some display and diagnostic values such as near/far flags, dist0 and speed0.

This is a rich exploratory object, but it mixes physical state, display state, random initialisation and hierarchical experimental fields. A migration should split these responsibilities rather than copy the class unchanged.

### 2.3 Initial-condition and scenario generators

Reloaded7 offers several initialisation routes, including:
- equal-mass bodies at a selected position with zero initial velocity;
- random spatial distributions and randomly varied masses;
- random initial velocity distributions;
- all bodies at a common origin with different velocity patterns;
- several mass-distribution variants;
- an atom-labelled generator with nested mass/size tiers.

These generators are valuable as reusable **scenario presets**. They need seeded randomness, valid parameter constraints and explicit labels such as SYNTHETIC_INITIAL_CONDITION. They must not be presented as measured distributions of stars, atoms or elementary particles.

The atom-labelled scenario is a visual/mathematical analogy, not a quantum atom model. It has classical point objects and random scales; it does not calculate quantum states, orbitals, exchange symmetry or Coulomb-bound energy levels.

## 3. Button bar: what exists and why it breaks

### 3.1 What the old controls actually are

The control bar is not a set of Swing buttons. It is drawn directly into the same ACM graphics canvas using green outlined GRect tiles, black fill, green GLabel text and a small test marker. This has a distinctive retro terminal / oscilloscope aesthetic worth retaining as a visual theme.

Each tile has multiple interaction zones:
- lower half: decrement or increment the value;
- upper third: multiply by one half, reset to zero, or multiply by two.

The panel exposes useful simulation controls:
- selected particle count / moveKreis;
- zoom;
- iteration count;
- maximum x/y/z ranges;
- maximum mass;
- generator mode;
- selected particle index;
- read selected particle position and movement components;
- write changed position and movement components back;
- trigger a hierarchical material-structure generator / experiment;
- invoke the getExpansion diagnostic.

This is a meaningful feature set. The design intent should be preserved, but the control model should be rebuilt.

### 3.2 Confirmed failure mechanisms

**Bug A — hard-coded placement and oversized canvas**

MassekugelnReloaded7 sets the graphics canvas to 3000 × 3000 and draws the toolbar at x=1500, y=30. On an ordinary desktop viewport this places the panel far from the visible left region and can cause clipping, unexpected scrolling or a perceived disappearance.

**Bug B — world redraw deletes the toolbar**

drawKreisePunkte(), drawKreisePunkte(zoom), drawKreisePunkteZ() and drawKreisePunkteZArray() call removeAll() before drawing particles. Because the toolbar is inside the same canvas, removeAll() also deletes all toolbar rectangles and labels. The subsequent particle render does not consistently redraw the toolbar.

**Bug C — inconsistent panel dimensions**

One rendering path calls drawButtons(1500, 30, 1, 8). The mouse handler later calls drawButtons(1500, 30, 3, 8), while test2() accesses ButtonCount[2][1]. The arrays are allocated only once using the dimensions of the first call. If the first call creates one column, later access to column 2 is structurally invalid. The panel should have a single schema and stable dimensions, independent of render calls.

**Bug D — every click advances physics before hit-testing**

mousePressed() invokes getKreisGrav4(t) before it determines whether the click belongs to the toolbar or the world. A click intended to change zoom, mass or selected particle therefore also advances the random-pair physics loop. UI interaction and simulation stepping are coupled.

**Bug E — first frame is not initialised**

run() sets the background, sets the 3000-pixel size, adds mouse listeners and creates one particle. It does not render the first scene or controls. The first click is effectively required to trigger a simulation update and scene draw.

**Bug F — unsafe defaults and brittle text formatting**

ButtonCount starts as zero values. Consequently, zoom can be set to zero on the first update, and other controls can receive invalid or surprising values. The value display truncates the final character through substring handling rather than using a stable numeric formatter.

### 3.3 UI repair specification

Do not patch the old canvas by merely moving the toolbar to another fixed x coordinate. The robust repair is architectural:

1. Separate the world viewport from the controls.
2. Keep the world renderer responsible only for world layers.
3. Put controls in a docked panel / toolbar with responsive layout.
4. Give each control a stable ID, type, default value, min/max, step and help text.
5. Route mouse/keyboard input into typed commands.
6. Hit-test UI before dispatching world actions.
7. Make stepping explicit: Play, Pause, Step, Reset, plus timestep and speed controls.
8. Keep selection and inspector actions separate from simulation stepping.
9. Store camera, zoom and projection settings as view state, not physical state.
10. Redraw the world without clearing the controls.

For the existing web Infinity Canvas, this suggests an overlay or side panel outside the physical render layer. For a Java desktop view, it suggests a Swing layout with a dedicated JPanel/JToolBar alongside the drawing component. The original black/green tile language, value stepping and multi-zone interaction can be retained as an optional compact control theme.

## 4. Physics audit: promising code and correctness problems

### 4.1 The promising 3D method

KreisPunkt.kpbeschNorm() calculates the full three-dimensional separation, forms a unit direction vector and accumulates acceleration proportional to:

\[
a=\frac{m_{\mathrm{source}}}{r^2}
\]

This is the correct vector structure for Newtonian gravitational acceleration when G=1 in the program's unspecified code units. It is a useful historical precursor to the present matrixgame formula function that computes two 3D acceleration vectors from the source masses.

But this method is not used by the active grav() method.

### 4.2 The active path uses a planar-distance method

KreisPunkt.grav() calls:
1. this.kpbesch(kp);
2. this.move();
3. kp.kpbesch(this);
4. kp.move().

kpbesch() computes distance from x and y only. It then uses that planar distance to scale x, y and z direction components. If two bodies have equal x/y coordinates but different z coordinates, the computed distance is zero and the force is effectively discarded. Therefore the active path is not a correct 3D inverse-square implementation.

It also moves the first body before computing the second body's response. This means the second response is calculated from a changed geometry, rather than both forces being computed from the same time-slice positions.

### 4.3 The separate gravity() helper has a denominator error

gravity() uses a denominator containing:

\[
\Delta x^2+\Delta y^2\Delta z^2
\]

instead of the expected squared distance:

\[
r^2=\Delta x^2+\Delta y^2+\Delta z^2.
\]

It therefore cannot be treated as a valid universal Newtonian force helper.

### 4.4 Movement is not an explicit integrator

move() multiplies dx/dy/dz by a fresh random scalar on each call and immediately changes position. There is no explicit physical timestep dt and no deterministic fixed-step integration. This makes trajectories difficult to reproduce or compare, and the result depends on the number and order of calls.

### 4.5 Reproducible method probe

A minimal test harness compiled KreisPunkt.java independently and executed three probes:

| Probe | Setup | Observed result | Interpretation |
|---|---|---|---|
| kpbeschNorm pair | m1=2, m2=3, r=4 along x, G=1 implicit | a1=+0.1875, a2=-0.125; 2a1+3a2=0 | Correct inverse-square acceleration structure for this test |
| kpbesch z-only | m1=2, m2=3, separation only along z | acceleration=(0,0,0) | Confirms the planar distance defect in kpbesch() |
| gravity() scalar | m1=2, m2=3, separation (3,4,0) | returned 0.6666667; expected 0.24 | Confirms denominator bug |

The harness does not prove all behaviours of the original application. It isolates the methods and tests only the shown inputs.

### 4.6 Physics features to preserve only after correction

- Pairwise mutual attraction and opposite-direction response.
- 3D positions and velocity components.
- Variable masses and object sizes.
- Mass-dependent color / scale mapping as a display layer.
- Simulation of multiple particles and selectable random or fixed initial states.

The canonical force calculation should be delegated to the current Gravity Lab engine once the current parallel engine tracks are reconciled. Use a single force evaluation per time slice, equal-and-opposite pair forces, explicit units and an explicit integrator. Do not retain stochastic movement as a hidden part of the Newtonian integrator.

## 5. Display and analysis functions

### 5.1 3D data, mostly 2D display

The old application stores x/y/z and sorts some objects by z, but the principal drawKreisePunkteZ rendering places points using x and y offsets. This is a top-down / XY projection, not a full perspective 3D camera. It is still useful as a clean 2D slice or projection. A modern view could add selectable XY, XZ and YZ projections and an actual perspective view, with the old view retained as one mode.

### 5.2 The getExpansion graph

getExpansion() derives each body's displacement from particle 0 and a relative speed magnitude, normalizes both against the maximum observed values, and plots them as a small scatter plot.

This can be upgraded into a useful **radial kinematics diagnostic**, but the current quantity is not a radial expansion velocity. For position vector r from a chosen origin and relative velocity v, compute:

\[
v_r=\mathbf v\cdot\hat{\mathbf r}
\]

and separately:

\[
v_\perp=\sqrt{|\mathbf v|^2-v_r^2}.
\]

Also report physical distance, signed radial velocity, transverse speed, time, units and origin choice. A fit of radial velocity against distance should report slope, uncertainty and residuals. The old max-normalized speed plot should remain available as a historical visualization, not be labelled a cosmological expansion measurement.

### 5.3 Colour and particle size

The code maps mass and speed into particle size / RGB colour using nonlinear functions. This is good visual language for an interactive scientific viewer. It should be moved into a dedicated renderer mapping with a legend and a user-selectable scale. Colour must not be used as an undocumented substitute for mass or energy values; the inspector should expose the numeric value and units.

## 6. Hierarchy and substructure ideas

### 6.1 Eight-child array in KreisPunkt

KreisPunkt includes an eight-element child array and a method that constructs eight child points. This is the most promising seed for a spatial octree / hierarchical mass model.

However, current child masses are randomly generated and do not generally sum to the parent mass. The parent centre is updated using an unweighted arithmetic average multiplied by another random value, not a mass-weighted centre of mass. These features cannot be carried into a physical hierarchy as-is.

### 6.2 MaterieStruktur is binary, and its bounds are currently incorrect

MaterieStruktur stores only two child nodes, not eight. Its midpoint calculations use expressions such as xMin + xMax/2 where (xMin+xMax)/2 is required. Its leaf average uses the same precedence error. Child mass is assigned as parent mass multiplied by a random number, so mass is not conserved.

The current generateMatStrukt(17) route creates a deep recursive structure. It should not be used as a high-count physical hierarchy before memory, recursion depth, geometry and conservation have been corrected.

### 6.3 Safe next design

A future hierarchy should be a separately tested data structure:
- each node has a 3D bounding box and a stable ID;
- an octree splits a cubic cell into eight correctly bounded child cells;
- every child mass is non-negative;
- child masses sum to parent mass within a declared tolerance;
- parent centre of mass is mass-weighted;
- empty cells are represented explicitly;
- tree queries are deterministic for a fixed state;
- exact all-pairs force remains the reference for tests.

Only after correctness is established should a Barnes–Hut approximation be considered for large N. It must be benchmarked against all-pairs force error, runtime and conservation diagnostics. The old eight-child concept is inspiration, not a validated octree implementation.

## 7. Other experiments: keep distinct from Newtonian gravity

| Module | What is present | Recommended treatment |
|---|---|---|
| getKreisGrav4 | Randomly selects pairs and calls grav() | Label STOCHASTIC_PAIR_EXPLORATION; do not treat as deterministic all-pairs N-body |
| getKreisGrav5/6/7 | Fixed or semi-fixed pair / tree connections | Preserve as interaction-topology visual experiments; define edges and update rules explicitly |
| getKreisGrav2/3 and related methods | Random velocity / position transfer variants | Separate STOCHASTIC_EXPERIMENT family, not gravity |
| WellenSim | Repeated grav / pendeln calls with a point array | Wave / oscillator inspiration; needs a mechanical wave equation before it becomes an acoustic model |
| BasicEntro | Random transfers over a one-dimensional / grid-like array | Separate stochastic lattice / transport model, with conservation tests |
| raumzeit / objekte arrays | Several random state redistribution and swap variants | Historical state-transition experiments; inspect independently before reuse |
| Fluchtgeschwindigkeiten | Escape-speed formula examples | Potential small learning quest after unit and physical-scope review |

Do not couple entropy/random movement to Newtonian gravity through a hidden multiplier. Instead, use a clear plugin/interface boundary: a deterministic gravity force model, plus optional separately named stochastic or dissipative processes that declare their equations and parameters.

## 8. Comparison with the current Matrixgame Gravity Lab

The active Matrixgame repository already contains more reliable modern components. The central engineering constraint is issue #269: do not add another Gravity solver while two overlapping Java implementation paths are being reconciled.

| Capability | Legacy 2023 ZIP | Existing Matrixgame work | Integration recommendation |
|---|---|---|---|
| 3D point state | KreisPunkt with x/y/z and dx/dy/dz | Vec3 and MassPoint | Map legacy fields to current immutable state model |
| Newtonian inverse-square | kpbeschNorm is promising but not active; active grav path is flawed | Direct pairwise Newtonian force with equal/opposite pair handling | Use current Gravity Lab as authority |
| Time integration | Random movement scalar; no explicit dt | Fixed-step velocity-Verlet, plus optional adaptive step-doubling | Keep fixed-step reference for baseline; use adaptive controller only when validated |
| Softening / collisions | Inconsistent clamps / random movement; experimental merges | Explicit optional Plummer-style softening and separate contact-merger logic in existing branches | Preserve distinct model choices and test each |
| Diagnostics | getExpansion scatter and speed coloring | Mass, centre of mass, momentum, angular momentum, energy, WorldSnapshot | Add corrected radial/transverse velocity diagnostics |
| Controls | Attractive custom canvas tile panel, but broken coupling | Current Infinity Canvas read-only viewer; manual UI acceptance still open | Port control concepts as independent UI layer |
| 3D visualisation | 3D state, primarily XY projection | X/Y/Z projection selector and independent display scales in PR #260 | Keep legacy XY mode and extend camera only after current renderer stabilises |
| Hierarchy | 8 child points; non-conserving | No authoritative octree claimed in the reviewed Gravity Lab slice | New independent data-structure benchmark, not a new force engine |
| Reproducibility | Math.random throughout; no seed contract | Seeded fixtures / deterministic Java tests | Use RunManifest and seed-controlled scenario factories |
| Build / tests | Eclipse Java 8; missing ACM dependency; no tests | Java 11 Maven-/workflow-independent tested slices and CI | Migrate only selected concepts, not the whole old project |

### Current Gravity Lab tracks that must be reconciled first

- PR #255 / #256: de.matrixgame.physics.GravityLaboratory with SI units, fixed-step velocity-Verlet, optional pair sampling, collision diagnostics and precision extensions.
- PR #260 / #261 / #266: de.matrixgame.gravity.GravityEngine, Vec3, MassPoint, snapshots, Canvas projection, Kepler reference and optional adaptive step control.
- Issue #269 explicitly records the overlap and requires consolidation before adding more gravity implementation.
- Issue #272 provides the evidence-aware model bridge, claim typing and d-dimensional geometry / Gauss-law work.

The legacy ZIP should feed these existing tracks via scenario presets, UI design, view diagnostics and separately validated hierarchy prototypes.

## 9. Proposed integration architecture

### 9.1 Preserve canonical model state

Reuse existing types:
- MassPoint / Vec3 (or the chosen consolidated equivalent after #269);
- the authoritative GravityEngine / GravityLaboratory;
- versioned WorldSnapshot and RunManifest;
- current Infinity Canvas renderer.

Suggested adapters / new small modules only after API reconciliation:
- LegacyScenarioImporter: converts selected old initialisation ideas into typed ScenarioConfig.
- ScenarioFactory: seeded generators for equal masses, broad mass distributions, clustered starts and atom-analogy visual presets.
- LegacyControlSpec: IDs, labels, values, min/max, increment, format, help and action type.
- SimulationCommandController: validates and dispatches reset, step, play, pause, selection and parameter update commands.
- RadialKinematicsAnalyzer: computes signed radial and transverse velocity from snapshots.
- Optional OctreePrototype: separate experimental spatial hierarchy, with no change to the authoritative solver until benchmarked.

### 9.2 Data contracts

A body should distinguish:
- identity: id, name, optional parentId;
- physical quantities: massKg, optional radiusM, positionM, velocityMPerS;
- source / uncertainty / units;
- scenario metadata: synthetic preset, random seed, initialisation recipe;
- visual attributes: color, display radius, label, trail style.

Camera, zoom, selected particle, projection and toolbar state are view configuration, not physical fields.

All physical inputs must use explicit units. The old code's implicit G=1 or arbitrary display coordinates must not be silently interpreted as SI.

### 9.3 UI command flow

User input → control hit-test → typed command → validation → simulation controller → canonical engine → WorldSnapshot → read-only renderer.

This prevents a toolbar click from accidentally advancing the simulation, and it keeps the renderer from silently modifying physical state.

## 10. Prioritised recovery and development roadmap

### P0 — Preserve and make the old simulator understandable
- Keep the uploaded ZIP unchanged as a historical source snapshot.
- Preserve the original Java files and class names as provenance.
- Add a source manifest with SHA-256 and reviewed file list.
- Identify Reloaded7 as the primary feature reference and Reloaded6 as a comparison snapshot, not as the assumed gold standard.

### P1 — Recover the control experience
- Rebuild the old three-column / eight-row control grid as a separate responsive panel.
- Port the green-on-black visual theme as an optional theme.
- Restore mass generator selection, iteration count, zoom, particle count and particle inspector.
- Make the first render deterministic and show the scene and controls immediately.
- Ensure UI clicks do not advance physics.
- Add keyboard equivalents and safe value ranges.

### P2 — Recover useful scenarios and analysis
- Add deterministic, seeded scenario factories inspired by the old generators.
- Add particle selection / inspector and mass/speed visual mappings with legends.
- Rebuild the old distance/speed scatter as a radial-kinematics diagnostic with units and signed radial velocity.
- Add XY/XZ/YZ projection support by reusing the current Canvas projection path.

### P3 — Validate the physical core
- Add pairwise analytic tests for equal-and-opposite force.
- Test source-mass scaling, test-mass acceleration cancellation and inverse-square distance scaling.
- Test Z-only separation to prevent a recurrence of the planar-distance bug.
- Test total momentum, angular momentum and energy drift in isolated no-collision runs.
- Compare timestep h, h/2 and h/4 against analytic two-body / Kepler fixtures.
- Keep collisions, merging, drag and stochastic processes separate, each with its own acceptance criteria.

### P4 — Explore hierarchy as a separate research branch
- Correct octree geometry and mass/centre-of-mass conservation.
- Compare exact all-pairs against tree approximation on controlled particle clouds.
- Report force error, energy / momentum diagnostics and runtime as particle count increases.
- Do not interpret visual clustering or a fast approximation as a new physical law.

### P5 — Integrate learning quests
- UI Recovery Quest: locate, classify and repair the old control-flow bug.
- Physics Audit Quest: identify the active flawed 3D force path versus the unused 3D normalized method.
- Scenario Design Quest: generate reproducible initial conditions and write expected invariants.
- Geometry Quest: compare XY projection with full 3D state.
- Hierarchy Quest: fix an eight-child spatial partition and prove mass conservation.
- Evidence Quest: separate FACT, MODEL, HYPOTHESIS, ANALOGY_ONLY and OPEN.

## 11. Proposed acceptance tests

1. **Toolbar persistence:** after 100 world redraws, the panel remains visible and interactive.
2. **Responsive positioning:** toolbar remains within viewport at 1280×720, 1920×1080 and narrow-window layouts.
3. **Input isolation:** changing a panel value does not advance simulation time or position.
4. **3D force:** two bodies separated only along Z exert non-zero attraction along Z.
5. **Newton III:** pair forces are equal and opposite in the same force evaluation.
6. **Mass scaling:** doubling source mass doubles target acceleration; doubling test mass doubles pair force but not target acceleration.
7. **Distance scaling:** doubling separation reduces force magnitude to one quarter.
8. **Determinism:** same seed + ScenarioConfig + engine version yields the same initial state.
9. **State/view separation:** changing zoom or projection does not mutate position, velocity or mass.
10. **Diagnostics:** all quantities include units and explicit reference origin.
11. **Hierarchy mass balance:** sum(child masses) equals parent mass within tolerance.
12. **Octree bounds:** each child cell is contained in the parent and the eight children tile it without overlap or gaps.
13. **Snapshot provenance:** every run records engine version, scenario recipe, units, parameters, integrator and epistemic status.

## 12. Research and evidence classification

| Claim / idea | Classification after review |
|---|---|
| The legacy UI had useful controls for zoom, iteration, generation and particle inspection | SOURCE-OBSERVED |
| Fixed x=1500 placement and shared removeAll() render path can hide/delete controls | CODE-OBSERVED BUG |
| kpbeschNorm() computes a 3D inverse-square acceleration form with implicit G=1 | CODE-OBSERVED; selected method probe passed |
| The active grav() path uses planar kpbesch() and random movement | CODE-OBSERVED |
| The old simulator is already a correct Newtonian 3D N-body solver | NOT SUPPORTED |
| Eight-child structures could inspire an octree | HYPOTHESIS / DESIGN INSPIRATION |
| Current octree or mass hierarchy conserves mass and centre of mass | NOT SUPPORTED; current code has counterexamples |
| getExpansion() is a cosmological expansion measurement | NOT SUPPORTED; it currently uses normalised relative speed magnitude |
| The atom generator models actual quantum mechanics | NOT SUPPORTED; it is a classical visual analogy |
| The old UI style and scenarios can enrich the current Matrixgame Gravity Lab | DESIGN RECOMMENDATION |

## 13. Source map for reviewers

Legacy archive:
- EntrophieUrknallSimulator4/src/farbpunkte/MassekugelnReloaded7.java — main UI, controls, render, generators.
- EntrophieUrknallSimulator4/src/farbpunkte/KreisPunkt.java — body state, force candidates, movement, hierarchy.
- EntrophieUrknallSimulator4/src/farbpunkte/MaterieStruktur.java — early recursive hierarchy.
- EntrophieUrknallSimulator4/src/farbpunkte/MassekugelnReloaded6.java — comparison UI / generator snapshot.
- EntrophieUrknallSimulator4/src/farbpunkte/WellenSim.java — wave / pendulum experiment.
- EntrophieUrknallSimulator4/src/farbpunkte/BasicEntro.java — stochastic lattice experiment.
- EntrophieUrknallSimulator4/src/farbpunkte/Fluchtgeschwindigkeiten.java — escape-speed calculations.
- EntrophieUrknallSimulator4/.classpath — external ACM library dependency.
- EntrophieUrknallSimulator4/bin — compiled historical class files, not a replacement for source or a reproducible build.

Current Matrixgame sources and work:
- Issue #269 — Gravity Lab consolidation and multi-rate clocks.
- Issue #272 — evidence-aware world-model / dimensional geometry bridge.
- PR #255 / #256 — Java GravityLaboratory and precision extensions.
- PR #260 / #261 / #266 — N-body core, Canvas, Kepler reference and adaptive controller.
- matrixgame-kollektiv-formeln/matrixgame_formeln/kerne/physik.py — current 3D acceleration formula function.
- tests/test_units_physics.py — current Python physics / SI dimensional tests.

## 14. Decision and next step

**Decision:** treat the 2023 code as a valuable legacy design archive, not as the solver to merge wholesale. Recover the controls and scenario generators first; adopt only corrected, tested concepts into the existing current Gravity Lab after issue #269's engine consolidation.

**First vertical slice:** reproduce a responsive version of the old control panel over the current read-only Gravity Lab Canvas, connected to a seeded scenario selector and inspector. No physics engine fork is required.

**Non-goals:** no claim of quantum gravity, no new gravitational law, no claim that the old stochastic pair process is Newtonian all-pairs dynamics, no uncontrolled merge, and no new solver before #269 is resolved.


**Implementation backlog:** [Issue #353 — Recover the legacy control panel and scenario presets](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/issues/353). This stays BACKLOG until the existing Gravity Lab consolidation gate #269 is resolved.
