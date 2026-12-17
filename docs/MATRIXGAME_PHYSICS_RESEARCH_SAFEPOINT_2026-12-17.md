# Matrixgame Physics Research Safe Point — 17 December 2026

This document is the continuity anchor for the current Gravity Lab / Orbit Detective development line. It records what exists, what has been tested, what is a model, and the next dependency-safe steps.

## 1. Current GitHub state

The work is intentionally stacked on the existing Infinite Explorer rather than creating another canvas:

1. **PR #85 — Infinite Explorer base**: [browser-based Canvas and exploration MVP](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/pull/85), Draft.
2. **PR #260 — Gravity Lab 0.1**: [Java N-body engine and read-only Gravity Canvas layer](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/pull/260), Draft, stacked on #85.
3. **PR #261 — Orbit Detective 0.1**: [analytic elliptic Kepler reference and ellipse Canvas scenario](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/pull/261), Draft, stacked on #260.

**Merge order:** #85 → #260 → #261, or reconcile all three together. Do not merge a child branch directly into main while its base is absent.

Related open work:
- [Issue #97 — Java snapshots → LUMINI → Infinity Canvas](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/issues/97)
- [Issue #262 — Solar-System validation against JPL Horizons](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/issues/262)
- [Issue #263 — three-body scattering and binary hardening](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/issues/263)
- [Issue #264 — neutrino / gravitational-wave / light arrival timing](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/issues/264)
- [Issue #265 — step-doubling error controller for close encounters](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/issues/265)

## 2. Implemented Java modules

Package: de.matrixgame.gravity.

- Vec3, MassPoint, GravityState: immutable simulation values.
- GravityConfig: Newton's gravitational constant and explicit optional softening.
- GravityEngine: direct O(N²) Newtonian pair forces and fixed-step velocity-Verlet.
- GravityDiagnostics: total mass, centre of mass, linear momentum, angular momentum, kinetic/potential/total energy.
- TimestepAdvisor: pair dynamical-timescale heuristic. **It is not yet an adaptive error controller.**
- GravitySnapshotJson: versioned read-only JSON WorldSnapshot export.
- KeplerOrbit: analytic Newtonian elliptic two-body reference using a safeguarded Kepler-equation solver.
- GravityDemo, KeplerOrbitDemo: circular and eccentric synthetic benchmarks.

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
2. **NEXT / Issue #265:** implement a step-doubling or otherwise defensible local-error estimator; compare accuracy and runtime against fixed-step Verlet, especially near periapsis and close encounters.
3. **THEN / Issue #262:** load a documented Solar-System barycentric state from JPL Horizons and compare propagation residuals with reference uncertainty.
4. **THEN / Issue #263:** deterministic three-body scattering, escape detection and binary-hardening diagnostics.
5. Add physical collision/merger models as separate modules with energy and angular-momentum accounting.
6. Add relativistic corrections for compact-object or high-precision cases.
7. Build Signal Lab / Issue #264 for neutrino, gravitational-wave and electromagnetic arrival times; only then test additional propagation hypotheses.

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
