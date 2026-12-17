# Newtonian Gravity Laboratory: integration, timestep and random-pair experiment

**Date:** 2026-12-17  
**Status:** IMPLEMENTED prototype; Java 11 compile and deterministic self-tests are part of the PR workflow. Not yet connected to the main MatrixGameUI or JPL Horizons.

## 1. Why there are two modes

The reference mode computes every Newtonian pair contribution at the same state:

\[
\mathbf a_i = G\sum_{j\ne i}m_j
\frac{\mathbf r_j-\mathbf r_i}{|\mathbf r_j-\mathbf r_i|^3}.
\]

For N bodies this requires N(N-1)/2 unique pairs per force evaluation. For the Solar System's small number of major bodies this is inexpensive and is the appropriate correctness baseline.

The experimental RANDOM_SAMPLE mode uniformly selects K distinct pairs out of P=N(N-1)/2. Each selected pair contribution is multiplied by P/K. At a fixed configuration, this is a Horvitz–Thompson-style estimator: its expected acceleration contribution equals the all-pairs sum. Each sampled pair still applies equal-and-opposite forces, so linear momentum symmetry is retained by the force update.

**Important boundary:** an unbiased force estimate at one instant is not an exact N-body trajectory. The sampled force changes from step to step, introducing stochastic acceleration noise and energy error. With K=1 and many bodies, variance can be very large. It is an experiment for large-N approximation, not the default Solar System solver.

## 2. The time step is separate from pair scheduling

The physical step h is measured in seconds. Choosing one random pair does not make h smaller; it only changes which force terms are evaluated. The simulator therefore exposes:

- step(dtSeconds) — one physical integration step;
- advanceFor(durationSeconds, fixedStepSeconds) — many physics substeps per display update;
- recommendFixedStepSeconds(safetyFactor) — a heuristic based on the shortest pair dynamical timescale.

No finite Java double implementation can make the time step infinitesimal. At sufficiently large simulation time, a tiny increment may even be smaller than the representable spacing of the floating-point value; the code rejects a step that cannot advance its clock.

The reference ALL_PAIRS integrator is fixed-step velocity-Verlet / kick-drift-kick. With the same fixed step, it is time-reversible and symplectic for the separable Newtonian point-mass problem. It generally has bounded, oscillatory energy error rather than exact energy at every instant. This guarantee does not carry over to RANDOM_SAMPLE: the changing sampled force is a stochastic approximation, not the gradient of one fixed all-pairs potential, so exact symplectic or long-term energy behaviour is not claimed. A good validation sequence runs the same initial conditions with h, h/2 and h/4, and records the error over the same physical time horizon. A final shortened remainder is convenient for output times but should not be confused with a strictly fixed-step long-term experiment.

For a Solar-System-specific long integration with a dominant central body, a Wisdom–Holman method such as REBOUND's WHFast is a more specialized next step. WHFast requires a carefully chosen fixed step; it is not an adaptive integrator and is not intended for close encounters. See the [WHFast documentation](https://rebound.hanno-rein.de/integrators/whfast/) and [tutorial](https://rebound.hanno-rein.de/ipython_examples/WHFast/). For close encounters, hybrid or high-order adaptive methods are more appropriate; see [REBOUND's integrator overview](https://rebound.hanno-rein.de/).

## 3. Fusion means contact or dissipation, not attraction alone

Newtonian gravity is a conservative central force. A gravitationally bound pair can continue on an orbit indefinitely in the ideal two-body model; attraction alone does not force the pair to coalesce. A merger requires a physical collision or a mechanism that removes orbital energy (for example tides, drag, radiation or a third-body interaction).

This prototype's optional merger rule is deliberately narrow:

- Merge only when centre distance is less than or equal to the sum of radii.
- New mass is m1+m2.
- New position and translational velocity are the centre-of-mass values, preserving total mass and linear momentum.
- The unresolved orbital angular momentum is stored as aggregate spin angular momentum.
- New radius uses the sum-of-volumes formula R=(R1^3+R2^3)^(1/3).
- Lost relative translational kinetic energy is reported as dissipated kinetic energy.

The volume rule treats volumes as additive; it is not a material equation-of-state or compression model. The merger is inelastic, so point-mass mechanical energy is not expected to remain conserved across the event. In RANDOM_SAMPLE mode only sampled pairs are checked for contact, meaning an unsampled collision can be missed. Continuous swept-volume collision detection is not yet implemented.

## 4. Fractal and 8/27 composition ideas

A hierarchy of mass centres can be studied as a separate model. The gravitational far field of a distant group can often be approximated using the group's total mass and centre of mass. This is the basis of tree approximations such as Barnes–Hut, which reduce large-N force work without physically merging all the bodies. A general overview is available in the [N-body alpha documentation](https://n-body.readthedocs.io/en/latest/NBodySimulation/Integration.html).

A proposed 8/27 constituent pattern, scale-dependent density law, or infinite fractal hierarchy is **HYPOTHESIS**, not a consequence of Newton's inverse-square law. It needs a separately specified generative model and measurable predictions (mass ratios, radius scaling, density profile, escape velocity, angular momentum, and stability), plus null models and statistical tests. This GravityLaboratory does not encode or validate such a pattern.

## 5. Existing Matrixgame connection

The main de.matrixgame.physics.PhysicsEngine already calculates direct Newtonian pair forces for Unit objects. Its current position/velocity update is a first-order kick/drift-style update and applies game-oriented speed caps. Those caps can be useful for an arcade simulation but are not part of unconstrained Newtonian orbital dynamics.

GravityLaboratory is an additive, isolated physics prototype in the same Java physics package. It reuses the repository's Vector3D, but does not yet replace PhysicsEngine, adapt Unit directly, or update the Canvas. That separation keeps the new orbital solver reproducible and testable before UI integration.

## 6. Run and validate

Compile and run with Java 11 or newer:

```bash
mkdir -p out
javac --release 11 -encoding UTF-8 -d out \
  src/main/java/de/matrixgame/physics/Vector3D.java \
  src/main/java/de/matrixgame/physics/GravityLaboratory.java
java -cp out de.matrixgame.physics.GravityLaboratory --self-test
java -cp out de.matrixgame.physics.GravityLaboratory
```

The built-in self-tests cover:
1. Two-body equivalence between ALL_PAIRS and RANDOM_SAMPLE when there is only one possible pair.
2. Linear-momentum conservation for sampled central pair forces.
3. Mass and linear-momentum conservation in a contact merger.
4. Lower maximum relative energy drift when the fixed time step is halved in a controlled binary-orbit fixture.

The demo is an idealized Sun–Earth two-body circular orbit using approximate SI masses and a circular barycentric initial condition. It is a MODEL smoke test, not a fit to observed ephemerides. There is no Moon, other planet, oblateness, relativity, external data fetch or JPL Horizons residual comparison yet.

## 7. Next development steps

1. Add a source-linked small JPL Horizons state-vector fixture with explicit epoch, origin, frame, time scale and units.
2. Integrate Sun + planets with ALL_PAIRS and compare trajectories against subsequent Horizons states.
3. Add a convergence report for h, h/2 and h/4, including orbital elements, energy, angular momentum and position residuals.
4. Add a dedicated Wisdom–Holman / hybrid integrator only after the simple reference mode is validated.
5. Benchmark RANDOM_SAMPLE across N and K, report force-estimator variance and trajectory drift, and compare with Barnes–Hut.
6. Add robust continuous collision detection and material/binding-energy bookkeeping before using merger mode for dense systems.
7. Export immutable snapshots to Infinity Canvas; keep rendering separate from physics.

No result in this prototype establishes an infinite fractal mass structure or an 8/27 law.
