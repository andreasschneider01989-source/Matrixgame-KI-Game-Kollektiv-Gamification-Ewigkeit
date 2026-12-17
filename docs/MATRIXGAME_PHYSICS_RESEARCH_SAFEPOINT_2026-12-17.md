# Matrixgame Physics Research Safe Point — 17 December 2026

This document is the continuity anchor for the current Gravity Lab / Orbit Detective development line. It records what exists, what has been tested, what is a model, and the next dependency-safe steps.

## 1. Current GitHub state

The work is intentionally stacked on the existing Infinite Explorer rather than creating another canvas:

1. **PR #85 — Infinite Explorer base**: [browser-based Canvas and exploration MVP](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/pull/85), Draft.
2. **PR #260 — Gravity Lab 0.1**: [Java N-body engine and read-only Gravity Canvas layer](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/pull/260), Draft, stacked on #85.
3. **PR #261 — Orbit Detective 0.1**: [analytic elliptic Kepler reference and ellipse Canvas scenario](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/pull/261), Draft, stacked on #260.
4. **PR #266 — Adaptive Gravity step-doubling**: [optional variable-step error controller](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/pull/266), Draft, stacked on #261.

**Merge order:** #85 → #260 → #261 → #266, or reconcile the complete stack together. Do not merge a child branch directly into main while its base is absent.

Related open work:
- [Issue #97 — Java snapshots → LUMINI → Infinity Canvas](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/issues/97)
- [Issue #262 — Solar-System validation against JPL Horizons](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/issues/262)
- [Issue #263 — three-body scattering and binary hardening](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/issues/263)
- [Issue #264 — neutrino / gravitational-wave / light arrival timing](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/issues/264)
- [Issue #265 — step-doubling error controller for close encounters](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/issues/265)
- [Issue #267 — SI-unit Earth free-fall benchmark and impact event](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/issues/267)

## 2. Implemented Java modules

Package: de.matrixgame.gravity.

- Vec3, MassPoint, GravityState: immutable simulation values.
- GravityConfig: Newton's gravitational constant and explicit optional softening.
- GravityEngine: direct O(N²) Newtonian pair forces and fixed-step velocity-Verlet.
- GravityDiagnostics: total mass, centre of mass, linear momentum, angular momentum, kinetic/potential/total energy.
- TimestepAdvisor: pair dynamical-timescale heuristic.
- AdaptiveGravityIntegrator: optional step-doubling controller for Velocity-Verlet, with scaled position/velocity tolerances, bounded step changes and rejection accounting.
- GravitySnapshotJson: versioned read-only JSON WorldSnapshot export.
- KeplerOrbit: analytic Newtonian elliptic two-body reference using a safeguarded Kepler-equation solver.
- GravityDemo, KeplerOrbitDemo: circular and eccentric synthetic benchmarks.
- AdaptiveGravityDemo: adaptive-versus-fixed reference measurements on the synthetic eccentric Kepler orbit.

Softening epsilon > 0 changes the point-mass law and is explicitly a model choice. The default epsilon = 0 is Newtonian point-mass gravity; exact zero separation is singular and is rejected.

## 3. Current validation evidence

Latest current-head GitHub Actions checks:
- [PR run #50150645742](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/actions/runs/50150645742): successful.
- [Push run #50150633228](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/actions/runs/50150633228): successful.
- Java 11 compile with javac --release 11 -Xlint:all.
- **9 Gravity Lab self-tests passed.**
- **7 Kepler Orbit self-tests passed.**
- Inline Canvas JavaScript syntax and both WorldSnapshot fixtures validated.
- Fixture sizes: 301 frames for the circular benchmark, 101 frames for the elliptic benchmark.
- Adaptive branch [push run #50186187553](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/actions/runs/50186187553) and [PR run #50186197298](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/actions/runs/50186197298): successful.
- **5 Adaptive Gravity self-tests passed**; existing 9 Gravity Lab and 7 Kepler tests also passed.

### Elliptic benchmark

Synthetic model: G = 1, m1 = m2 = 1, semimajor axis a = 1, eccentricity e = 0.6, all in model units.

- Periapsis: a(1-e) = 0.4.
- Apoapsis: a(1+e) = 1.6.
- Analytic orbital period: T = 4.442882938.
- Standard Canvas dataset uses 1,600 velocity-Verlet steps per orbit and stores every 16th step (101 frames).
- Endpoint position error after one orbit: 0.00148969903.
- Endpoint velocity error: 0.00665849667.
- Maximum relative total-energy error in that run: 0.000114275408.

Convergence series:

| Steps per orbit | Position error | Velocity error |
|---:|---:|---:|
| 80 | 0.552299106 | 1.79495544 |
| 160 | 0.150399180 | 0.647174596 |
| 320 | 0.0374282441 | 0.166596365 |
| 640 | 0.00932210846 | 0.0416410685 |
| 1280 | 0.00232797124 | 0.0104047039 |

The error falls by approximately a factor of four when the step is halved in this regime, consistent with a second-order integrator. This is a numerical verification against an analytic synthetic reference, not validation against measured Solar-System data.

## 4. Infinity Canvas contract

The Gravity Lab layer loads a versioned matrixgame.world-snapshot.v1 document. It can select:
- circular two-body benchmark;
- elliptic Kepler benchmark, e = 0.6.

Horizontal and vertical display axes can independently select X, Y and Z. Their scale multipliers, zoom, camera and screen-space glyph size are renderer state only. Java remains the sole owner of gravity calculations. Canvas interpolation is display-only and does not apply forces.

**Manual browser acceptance is still OPEN.** Automated checks validate syntax and fixtures; they do not prove the user interaction is visually correct on every screen or browser.

## 5. Scientific structure of the user's new research ideas

### A. Newtonian gravity and solar-system dynamics — established domain

Newtonian gravity is an excellent approximation for many weak-field, low-speed systems. It unifies terrestrial free-fall and planetary motion in one model. For precise long-term planetary ephemerides, the model must match the reference force model and may need relativistic corrections.

**Important implementation boundary:** GravityEngine computes every pair force from the bodies' simultaneous positions at the current integration state. That is the instantaneous-action-at-a-distance structure of Newtonian gravity. It is an approximation in the Newtonian model, not evidence that real gravitational changes propagate instantaneously or faster than light. A relativistic gravity layer must model spacetime dynamics and gravitational-wave propagation separately.

For the Solar System, do not manually tune plausible-looking masses, distances and velocities. Use JPL Horizons Cartesian state vectors with documented target, centre, frame, time scale, epoch, units, query parameters, uncertainties and provenance. Horizons is an ephemeris reference system, not a raw single-observation feed.

Next: Issue #262.

### B. Three-body scattering — established Newtonian phenomenon, chaotic outcome

A possible classic outcome is chaotic three-body interplay followed by ejection of the lightest body. The two remaining bodies can form a tighter, often eccentric binary. This outcome is not guaranteed for every initial condition.

For an isolated Newtonian system, conservation of total energy and angular momentum constrains the exchange: the escaper can carry positive energy while the remaining binary becomes more tightly bound. The binary need not merge.

Next: Issue #263, after a better close-encounter timestep/error controller exists.

### C. Merging and fragmentation — requires extended-body physics

Newtonian point masses do not automatically merge. They have no physical radius; exact zero separation is singular. Collision, tidal interaction, fragmentation, hydrodynamics, dissipation and merger require additional models.

For neutron-star or black-hole mergers, use general relativity and appropriate relativistic matter/plasma modelling. Gravitational-wave emission can remove energy and angular momentum. A gamma-ray burst is not the direct conversion of two Newtonian points into a photon beam; relativistic jets and magnetized plasma are part of the relevant astrophysics.

### D. Gamma-ray bursts — observed high-energy astrophysics

Short gamma-ray bursts are associated with compact-object mergers; long bursts are often associated with the collapse of massive stars. In relevant scenarios, jets of relativistic particles and their interaction with surrounding matter produce high-energy emission.

This should be a future multi-physics layer, not a collision rule in the Newtonian GravityEngine.

### E. Four fundamental interactions — keep separate model domains

Modern physics distinguishes gravity, electromagnetism, the strong interaction and the weak interaction. The Standard Model describes the electromagnetic, strong and weak interactions; gravity is not included in the Standard Model in the same quantum framework.

Particle-accelerator measurements are valuable for particle properties and non-gravitational interactions. They do not establish that electromagnetism, the strong force or the weak force are merely Newtonian gravity in disguise.

### F. Signal propagation, neutrinos and the proposed “faster eta”

- Sound is a mechanical pressure disturbance carried by a medium; ordinary sound does not propagate through an ideal vacuum.
- Light is an electromagnetic field excitation and needs no acoustic medium. The vacuum value c = 299,792,458 m/s is exact by SI definition.
- In general relativity, gravitational-wave propagation is at c.
- SN 1987A neutrinos arrived hours before visible light because neutrinos escaped the dense stellar core early, whereas photons were delayed by matter and the development of the visible explosion. This does not require superluminal neutrinos.
- Cosmic-ray muons reach lower atmosphere in numbers explained by special-relativistic time dilation; this is not an exception to c.
- Hafele–Keating flew atomic clocks on commercial aircraft, not supersonic aircraft. Their clock shifts agreed with the combined predictions of special and general relativity within the experimental uncertainties.
- Tachyons and additional ether/eta-like levels remain **HYPOTHESIS**; no validated faster-than-light information channel has been established.

Any extra propagation channel must predict a measurable carrier, coupling, speed/dispersion, energy-momentum accounting, source-emission correction, detector response and a falsifiable timing residual. Arrival order alone is not evidence for faster-than-light propagation.

Next: Issue #264.

## 6. Ordered roadmap

1. **COMPLETED / PR #261:** analytic elliptic Kepler reference and numerical convergence tests.
2. **IMPLEMENTED, REVIEW OPEN / PR #266 (Issue #265):** optional step-doubling controller. Synthetic e=0.6 CI benchmark is promising, but high-eccentricity and long-duration conservation need continued scrutiny.
3. **NEXT / Issue #267:** Earth-surface free fall with real SI units, a physical impact event and comparison to inverse-square and constant-g analytical limits.
4. **THEN / Issue #262:** load a documented Solar-System barycentric state from JPL Horizons and compare propagation residuals with reference uncertainty.
5. **THEN / Issue #263:** deterministic three-body scattering, escape detection and binary-hardening diagnostics.
6. Add physical collision/merger models as separate modules with energy and angular-momentum accounting.
7. Add relativistic corrections for compact-object or high-precision cases.
8. Build Signal Lab / Issue #264 for neutrino, gravitational-wave and electromagnetic arrival times; only then test additional propagation hypotheses.

## 7. Epistemic and implementation labels

- **FACT:** established equations, experiments and independently measured reference information.
- **MODEL:** output from a stated simulation and parameter set.
- **HYPOTHESIS:** proposed mechanism that needs distinct testable predictions.
- **OPEN:** not yet implemented or empirically checked.
- **FICTION:** narrative/game content, never scientific evidence.

Passing tests means the tested software behaviour is verified for those test cases. It does not imply empirical validity for every physical system.

## 8. Primary references

- [JPL Horizons API](https://ssd-api.jpl.nasa.gov/doc/horizons.html) — Cartesian vectors, orbital elements and uncertainties.
- [JPL Horizons Manual](https://ssd.jpl.nasa.gov/horizons/manual.html) — target, centre, frame and time settings.
- [NASA Planet Compare](https://solarsystem.nasa.gov/planet-compare/) — planetary properties.
- [Three-body scattering example: Brown Dwarf Binaries from Disintegrating Triple Systems](https://iopscience.iop.org/article/10.1088/0004-6256/149/4/145).
- [CERN Standard Model](https://home.cern.ch/science/physics/standard-model/).
- [LIGO: GW170817 and GRB 170817A](https://ligo.org/science-summaries/gw170817grb/).
- [NASA: Neutrinos and SN 1987A](https://science.nasa.gov/universe/stories/quick-reads/youre-always-surrounded-by-neutrinos/).
- [CERN: Relativistic muon time dilation](https://cas.web.cern.ch/sites/default/files/lectures/-16%20May%202022/LecturesRelativity.pdf).
- [NIST: Hafele–Keating clock flights](https://www.nist.gov/blogs/taking-measure/putting-einstein-test-worlds-most-accurate-clocks).
- [BIPM: SI defining constants](https://www.bipm.org/en/measurement-units/si-defining-constants/).


## 9. Multi-scale Gravity Quest — goal and acceptance ladder (18 December 2026)

### Mission

Use one physically consistent Newtonian gravity core to calculate and compare phenomena from terrestrial free fall to planetary motion and N-body dynamics, while reusing the existing Infinity Canvas for navigation and display. The camera may zoom by many orders of magnitude; it must never alter mass, distance, time, gravitational constants or force calculations.

### Architecture contract

- **Physics layer:** world coordinates and parameters carry explicit units; the renderer never feeds pixel size or zoom into the integrator.
- **Reference layer:** each scenario states whether it is an analytic reference, measured data, an ephemeris product or a synthetic MODEL benchmark.
- **Numerics layer:** record integrator, tolerances, step sizes, event handling, conservation residuals and computational cost.
- **Visualization layer:** project world snapshots to screen coordinates; use camera transforms, body glyphs and local coordinate frames without silently changing the world model.
- **Provenance layer:** every reproducible run records parameter values, units, epoch/time scale where relevant, source URLs, data versions, uncertainty and code revision.

### Validation ladder

1. **Analytic mechanics — VERIFIED for current tests:** inverse-square acceleration; circular and eccentric two-body orbits against analytic Kepler references.
2. **Adaptive numerical control — CI VERIFIED for selected synthetic tests:** step-doubling is optional and currently measured on e=0.6; one failed earlier high-e test showed accumulated phase error, so stricter high-e tests remain part of the gate.
3. **Earth free fall — OPEN / Issue #267:** SI units, Earth mass/radius, variable inverse-square acceleration, finite-mass recoil, impact-event detection and comparison with analytic radial-fall and constant-g approximations. The baseline excludes the atmosphere and explicitly says so.
4. **Solar System — OPEN / Issue #262:** import an authoritative, fully parameterized JPL Horizons state; compare propagation over selected time windows and report residuals against ephemeris uncertainty. Never tune initial states to make a picture look right.
5. **Chaotic three-body encounter — OPEN / Issue #263:** classify escape and binary formation and report conservation diagnostics. Outcomes are initial-condition dependent.
6. **Additional measured phenomena — FUTURE / HYPOTHESIS TESTING:** only introduce a new physical mechanism after defining a public dataset, a baseline model, uncertainty treatment, residual pattern, alternative explanations and a falsifiable prediction. A residual is not by itself proof of a new force or new gravitational law.

### Coordinate precision and Infinity Zoom

At large world-coordinate offsets, tiny local details can lose floating-point precision. Explore hierarchical local frames or a floating origin for rendering and high-resolution scenarios, while preserving a rigorously defined transformation to global physical coordinates. Any re-origining must leave relative dynamics invariant within a documented numerical error budget.

### Model boundaries and possible extensions

- Point-mass Newtonian gravity is the baseline; optional softening changes the force law and must be declared.
- Atmosphere/drag, rotation, oblateness, tides, relativistic corrections, radiation pressure and material interactions are separate force/physics modules.
- Physical contact requires radii and event handling; it does not automatically imply a merger.
- Candidate unexplained observations are research targets, not assumed discoveries. First quantify what the baseline already explains and where it fails.

### Current adaptive e=0.6 result (MODEL units)

From the successful CI run #50186187553:
- Period: 4.442882938.
- Adaptive: 405 accepted macro-steps, 3 rejected trials, 1,224 trial Velocity-Verlet substeps.
- Endpoint position error: 4.30751198e-4; velocity error: 1.87414459e-3.
- Maximum relative energy error: 4.75565771e-5.
- Maximum relative angular-momentum error: 2.94392336e-15.
- Accepted macro-step range: 0.00252663344 to 0.0313229075.
- Fixed-step e=0.6 reference: 1,600 Verlet steps, position error 1.48969903e-3, velocity error 6.65849667e-3 and maximum relative energy error 1.14275408e-4.

This is a promising result for one synthetic orbit, not an empirical claim about the Solar System or a universal ranking of integrators. The adaptive method remains optional until reviewers assess the full range of tests.


### Earth free-fall reference seed for Issue #267

Candidate source values (baseline only):
- JPL DE440 Earth gravitational parameter: GM = 398600.435507 km³/s² = 3.98600435507e14 m³/s² ([JPL](https://ssd.jpl.nasa.gov/astro_par.html)).
- NASA volumetric mean Earth radius: R = 6371.000 km; the fact sheet reports mean surface gravity 9.820 m/s² ([NASA](https://nssdc.gsfc.nasa.gov/planetary/factsheet/earthfact.html)).
- NIST CODATA 2022: G = 6.67430(15)e-11 m³ kg⁻¹ s⁻², relative standard uncertainty 2.2e-5 ([NIST](https://physics.nist.gov/cuu/pdf/JPCRD2022CODATA.pdf)).

For a spherical, non-rotating Earth with h = 10 m and release from rest:
- Surface field from GM/R²: g₀ = 9.820250332 m/s².
- Constant-g approximation: t = 1.427097740 s; v = 14.014457058 m/s.
- Fixed-central-body inverse-square radial solution: t = 1.427099607 s; v = 14.014446060 m/s.

At this small altitude, the constant-g approximation is extremely close; the difference is a useful scale check, not a contradiction. These are calculated reference values, not measurements of a specific drop. A local benchmark must later state latitude, rotation, oblateness, actual surface radius, atmosphere and release conditions. For the finite-mass two-body engine, derive Earth mass consistently from the selected G and GM, and keep the small Earth recoil observable.
