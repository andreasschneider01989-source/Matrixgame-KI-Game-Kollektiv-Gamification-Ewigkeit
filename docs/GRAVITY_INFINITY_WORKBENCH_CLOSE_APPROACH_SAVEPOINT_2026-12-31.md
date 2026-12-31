# Gravity Infinity Workbench — Close-Approach Savepoint

**Snapshot date:** 31 December 2026  
**Status:** USER-TESTED GUI / MODEL-LEVEL RESEARCH / NEXT VALIDATION BACKLOG  
**Repository upload commit:** [3c3e72ca7a5a28a564a0c7a5be256f8220661853](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/commit/3c3e72ca7a5a28a564a0c7a5be256f8220661853)

## 1. Why this savepoint exists

The Gravity Infinity Workbench has crossed an important usability threshold: the user reports that the v0.2 executable JAR launched successfully on their Windows machine, the close-approach scenario ran, and the time-scaling controls and live inspector were useful. The user also uploaded the Java source to this repository.

This document preserves the tested interaction, the exact model boundary, the new velocity-distance question, and the route into existing Gravity Lab work. It does not declare a new force law or start another solver.

## 2. Current milestone

### User-confirmed

- The executable JAR started and the close-approach simulation was run successfully.
- The user found the live readout of both mass points, their coordinates and velocity components, and the time-slowing controls especially useful.
- The user observed that the approach speed seemed to rise strongly as the separation became smaller. The proposed relation (v \propto r^{-1}) is recorded below as a **user observation / hypothesis**, not as a validated result.
- The package was uploaded to the central repository by the user.

### Existing prototype capabilities

- Two-body Newtonian direct-summation core with fixed-step velocity-Verlet.
- Separate simulation worker and Swing display thread.
- Play/pause, exact manual stepping, time scale and integrator-step controls.
- Cursor-centered zoom, pan and variable axes.
- Live readout for both bodies: mass, x/y/z, vx/vy/vz, with high-precision decimal formatting and changing-value highlights.
- Near-approach preset with explicit softening and a very small fixed integration step.

The user-visible refresh cadence is a target of about 16 ms. It is a display refresh, not a promise that every physical integration step is painted to the screen.

## 3. What the 31 December GitHub upload contains

The upload is the main-branch commit above (commit message: `Add files via upload`). The changed paths comprise source files only; this commit does not include a JAR or ZIP binary.

The upload contains three overlapping package layouts:

1. **`gravity/`** — core classes use package `gravity`; `gravity/GravityInfinityWorkbench.java` is another UI copy with package `gravity`.
2. **`gravity/ui/GravityInfinityWorkbench.java`** — UI package `gravity.ui`, using the core classes in `gravity/`.
3. **`gravity/ui/gravity/` plus `gravity/ui/gravity/ui/`** — core and UI use packages `de.matrixgame.gravity` and `de.matrixgame.gravity.ui`, but are stored under a nested upload directory.

These are alternate source/package copies, not three separate physical engines. No files have been deleted, moved or overwritten as part of this savepoint. Before cleanup, compare the variants and identify the exact source layout used to build the JAR the user tested. A future packaging change should retain one canonical source tree and a reproducible build/run script.

Useful uploaded source links:

- [gravity.ui Workbench](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/blob/main/gravity/ui/GravityInfinityWorkbench.java)
- [gravity package Workbench copy](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/blob/main/gravity/GravityInfinityWorkbench.java)
- [de.matrixgame package Workbench copy](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/blob/main/gravity/ui/gravity/ui/GravityInfinityWorkbench.java)
- [gravity core engine](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/blob/main/gravity/GravityEngine.java)
- [de.matrixgame core engine](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/blob/main/gravity/ui/gravity/GravityEngine.java)

## 4. Exact near-approach model to investigate

The uploaded `de.matrixgame` source declares the Near r=0.01 preset with:

| Parameter | Value | Meaning |
|---|---:|---|
| Mass A | 1.0 | MODEL mass unit |
| Mass B | 1.0 | MODEL mass unit |
| Initial position A | (-0.005, 0, 0) | MODEL length units |
| Initial position B | (+0.005, 0, 0) | MODEL length units |
| Initial velocity A/B | (0, 0, 0) | Both start at rest |
| Initial separation (r_0) | 0.01 | MODEL length units |
| (G) | 1.0 | MODEL units |
| Softening ε | (10^{-5}) | MODEL length units |
| Integrator step (dt) | (10^{-9}) | MODEL time units |
| Initial time scale | (10^{-4}) | Display/run-time control |

This is a symmetric, zero-initial-angular-momentum, radial two-body infall. The softening parameter is part of the force law; it is not just a rendering option. The model has no physical body radius, material surface, hydrodynamics or collision/contact law. The point masses can pass through each other in this softened model.

**Units:** These preset values are not SI. A displayed speed from this scenario is MODEL length per MODEL time, not metres per second. An SI mode must convert mass, length, time and (G) together.

## 5. The velocity-distance observation: what the equations predict

For two masses (m_A,m_B), define total mass (M=m_A+m_B), separation (r=|\mathbf{x}_B-\mathbf{x}_A|), and relative speed (v_{rel}=|\mathbf{v}_B-\mathbf{v}_A|).

For an unsoftened Newtonian radial fall from rest at (r_0), conservation of energy gives

\[
v_{rel}(r)=\sqrt{2GM\left(\frac{1}{r}-\frac{1}{r_0}\right)}.
\]

In the close regime (r \ll r_0), this approaches (v_{rel}\propto r^{-1/2}). Halving the separation therefore increases the speed by about \(\sqrt{2}\), not by a factor of two. Newton's point-mass force itself scales as (F\propto r^{-2}); force, acceleration and speed are different observables.

For the actual Plummer-softened preset, the corresponding radial energy relation is

\[
v_{rel}(r)=\sqrt{2GM\left(
\frac{1}{\sqrt{r^2+\epsilon^2}}-
\frac{1}{\sqrt{r_0^2+\epsilon^2}}
\right)}.
\]

When (r\gg\epsilon), the softened expression approaches the Newtonian radial-fall behaviour. When (r\ll\epsilon), the speed approaches a finite ceiling instead of diverging. This is intentional regularization. The form of Plummer softening and its free-fall velocity expression are discussed in the cited numerical-astrophysics source below.

A (1/r) speed component can occur in a different setup: if a trajectory carries non-zero conserved specific angular momentum (h), then its transverse component is (v_t=h/r). That is not the current radial-from-rest preset, whose initial angular momentum is zero. It must not be used to reinterpret the current run.

### Direct numerical checks to add

1. Record a trajectory series ((t,r,v_{rel},v_{rad},v_t,|a_A|,|a_B|,E,L,dt,\epsilon)).
2. Calculate signed radial speed (v_{rad}=\hat{\mathbf r}\cdot(\mathbf v_B-\mathbf v_A)) and transverse speed separately.
3. Fit the log slope (alpha=-d\ln(v)/d\ln(r)) over stated radial bands. Exclude the initial transient and, for the unsoftened comparison, distinguish the softened core (r\lesssim\epsilon).
4. Compare ε=0, ε=10^{-5}, and several other explicitly recorded softening lengths. Never label one run as exact point-mass behaviour if ε is non-zero.
5. Repeat with (dt, dt/2, dt/4) and compare the same physical time/event, energy drift, minimum separation and trajectory residuals.
6. Sample more densely around closest approach; retain the raw step index and physical simulation time. A 60 Hz display cannot by itself preserve every tiny timestep.
7. Export CSV/JSON with model version, seed, units, (G), ε, (dt), initial state, integrator and run identifier.

Acceptance: the measured exponent must be stable over a documented interval, consistent across smaller timesteps, and accompanied by conservation/error diagnostics. A visual impression alone is not a scaling-law test.

## 6. Route to comparing the fundamental interactions

Keep each interaction as a separately typed model with a declared domain of validity. Do not infer the strong or weak interaction by changing the exponent in the Newton gravity code.

| Interaction | Established framework / useful comparison | Boundary for Matrixgame |
|---|---|---|
| Gravity | Newtonian inverse-square force is a low-speed, weak-field point-mass baseline; general relativity is needed outside that regime. | Keep direct Newtonian integration as a validated reference and label the model regime. |
| Electromagnetism | Classical point-charge Coulomb interaction also has inverse-square force and a (1/r) potential. The charge sign changes attraction/repulsion. | Add a separate charge attribute and Coulomb interaction module; do not identify electric charge with mass. |
| Strong interaction | Quantum chromodynamics (QCD) describes quarks and gluons. The coupling becomes weaker at high momentum transfer (asymptotic freedom); confinement/non-perturbative physics dominates at low energies/large distance. It is not a simple Newtonian inverse-square force between free quarks. | A QCD/nuclear module requires quantum degrees of freedom and its own validated approximations. A Newtonian point-mass solver is not a substitute. |
| Weak interaction | W and Z bosons mediate weak processes; their large masses make the weak interaction extremely short-ranged. It changes quark/lepton flavour and underlies processes such as beta decay; it is not simply a static attraction law. | Model reactions/decays and transition probabilities separately from conservative pair forces. |

Electromagnetism and the weak interaction are already unified in electroweak theory. The Standard Model incorporates electromagnetic, weak and strong interactions; gravity is not part of that framework. A research plan should start from those established theories and ask which quantities can be compared or bridged, rather than assuming a new unification from a two-body plot.

### Suggested modular particle/interface fields

A future multi-interaction model may need more than a scalar mass: inertial/rest mass, electric charge, spin, flavour, baryon/lepton numbers, colour representation, lifetime/decay channels, optional finite-size/material model, coordinate frame, units, provenance and validity scale. Each interaction module should state which fields it reads, its equations, validity domain, calibration/reference cases and uncertainty. This is an interface proposal, not a claim that these fields are a complete particle theory.

## 7. Existing Matrixgame work to reuse

No third gravity solver, renderer or project should be started.

- [Issue #350 — 51-point precision audit and parameter/convergence sweep](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/issues/350): existing precision, convergence, parameter sweep, direct/tree comparisons and evidence boundaries. Route the velocity-distance experiment here.
- [Issue #353 — recover legacy GravitySim controls and scenarios](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/issues/353): live inspector, variable axes, scenario presets, responsive panel, editable body blueprints and UI restoration.
- [Issue #269 — Gravity Lab engine consolidation and multi-rate clocks](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/issues/269): authoritative engine / snapshot / time-scale integration gate.
- [Issue #265 — adaptive step-doubling for close encounters](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/issues/265): independent timestep-error control and convergence comparisons.
- [PR #260 — GravityEngine and Canvas projection](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/pull/260) and [PR #261 — analytic Kepler reference](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/pull/261): existing model and reference path.
- [Issue #357 — renderer benchmark](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/issues/357): compare renderers with the same immutable scene; do not conflate display FPS with physics throughput.

## 8. Pause-safe next-step order

The project is at a useful savepoint. There is no need to continue immediately.

When resumed:

1. Verify and select one canonical Java package/source layout from the 31 December upload; produce a clean-checkout build and retain the working JAR as a release artifact.
2. Add the close-approach trajectory logger and CSV export to the existing GravityEngine path.
3. Establish measured (v(r)) and (a(r)) exponents with timestep and softening sweeps.
4. Add a non-zero-angular-momentum comparison to distinguish radial speed from transverse (h/r).
5. Only after these tests, add separate, reference-checked electromagnetic / effective nuclear / weak-interaction modules.
6. Keep the known electroweak unification and the open gravity/quantum-gravity gap explicit in the research map.

**User preference:** after this successful milestone, take a short pause and resume without guilt or pressure. The saved work should reduce rework and make the next session easier to start.

## 9. References

- OpenStax, [Newton's Law of Universal Gravitation](https://openstax.org/books/university-physics-volume-1/pages/13-1-newtons-law-of-universal-gravitation) — inverse-square point-mass force and its geometrical basis.
- Oxford Academic, [Plummer softening appendix and free-fall velocity](https://academic.oup.com/mnras/article/512/4/5813/6533286) — softened potential / acceleration / free-fall formula.
- CERN, [The Standard Model](https://home.cern/science/physics/standard-model/) — carrier particles and the Standard Model's scope; gravity remains outside.
- CERN, [The Z boson](https://home.cern.ch/science/physics/z-boson/) — W/Z mediation and approximate weak-interaction range.
- U.S. Department of Energy, [The Weak Force](https://www.energy.gov/science/doe-explainsthe-weak-force) — flavour change and beta-decay examples.
- Particle Data Group, [Quantum Chromodynamics review](https://pdg.lbl.gov/2020/reviews/rpp2020-rev-qcd.pdf) — running strong coupling and asymptotic freedom. Use a newer PDG edition when updating numerical QCD parameters.

---

*This is a reproducibility and research-routing savepoint. The user's observation is preserved respectfully; the equations, model assumptions and acceptance tests determine whether it is confirmed, revised or rejected.*
