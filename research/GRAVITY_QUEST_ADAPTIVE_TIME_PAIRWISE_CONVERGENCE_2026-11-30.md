# Gravity Quest GQ-01 — Adaptive Time & Pairwise Convergence

**Created:** 2026-11-30  
**Status:** RESEARCH SPECIFICATION · EXPLORATORY MODE · NOT IMPLEMENTED  
**Related project:** Matrixgame / Spiel der Ewigkeit / Gravity Engine  
**Primary legacy source:** `GravitySim15082026.txt`  
**Related foundations:** `docs/PHYSICS_AZ_ATLAS.md`, existing Newton N-body / Velocity-Verlet experiments

## 1. Research goal

Investigate two related but scientifically distinct capabilities:

1. **Adaptive time resolution:** retain a convenient outer game-loop cadence while taking as many smaller internal integration steps as needed to resolve rapid gravitational changes.
2. **Pairwise monotone convergence:** explore an optional, explicitly non-Newtonian operator that guarantees two selected mass centres are closer after each outer update, while allowing three-or-more-body interactions to produce more complex outcomes.

Do not describe the second capability as a correction to Newton's law. Under Newtonian gravity, two bodies can approach periapsis and then recede on an elliptic or hyperbolic trajectory. Their separation is not required to decrease monotonically at every arbitrary sampling instant.

## 2. Existing implementation evidence

The legacy file `GravitySim15082026.txt` contains several relevant methods:

- `KombiSchritt()` calls `GravityGemini(6)` and advances the model's displayed time by `Frequenz`.
- `GravityGemini(int)` computes acceleration arrays before updating bodies, so its force evaluation is simultaneous with respect to the old positions. It then updates velocity and calls `updatePosition(1.0)`.
- With `verknüpfungen == 6`, its exponent gives an acceleration magnitude proportional to (1/r^2), consistent with the Newtonian inverse-square acceleration magnitude for a point source. However, the method also applies component-wise acceleration clipping against (r/2), uses a fixed position-update interval of 1.0, and does not implement a documented error-controlled integrator.
- `Gravity(int)` samples random body pairs and updates them immediately inside the loop. This makes the result order-dependent and stochastic. Its exponent expression differs materially from the `GravityGemini` expression and should be audited rather than assumed equivalent.
- `MasseKugel.updatePosition(time)` performs a linear position update from the current velocity.

These observations are a source audit, not a claim that the full legacy application currently compiles or that every code path is active.

## 3. Scientific model separation

### A. Newton reference model — FACT / MODEL

For two point masses in three-dimensional Newtonian gravity:

[
\mathbf a_1 = Gm_2\frac{\mathbf r_2-\mathbf r_1}{|\mathbf r_2-\mathbf r_1|^3},
\qquad
\mathbf a_2 = Gm_1\frac{\mathbf r_1-\mathbf r_2}{|\mathbf r_1-\mathbf r_2|^3}.
]

The relative coordinate obeys:

[
\ddot{\mathbf r}=-G(m_1+m_2)\frac{\mathbf r}{|\mathbf r|^3}.
]

The distance can decrease or increase depending on orbital phase and initial conditions. Angular momentum and orbital energy determine whether the ideal two-body trajectory is circular, elliptical, parabolic, or hyperbolic.

### B. Adaptive time integration — MODEL

Keep the outer simulation tick independent from the internal physics step. Within one outer tick, choose internal steps using a documented local error estimate and/or dynamical timescale criteria. Reduce the step near close encounters or rapid acceleration changes; increase it when the state is smooth.

Candidate comparisons:

- fixed-step semi-implicit Euler as a simple baseline;
- fixed-step velocity-Verlet / leapfrog as a symplectic baseline;
- adaptive substepping around a chosen integrator;
- an independently validated high-accuracy reference solution for short test cases.

Important: variable step sizes can weaken the long-term symplectic properties of a fixed-step symplectic integrator. Record this trade-off. “Arbitrarily fine” is a numerical limit concept, not literal infinite computational resolution: finite runtime, floating-point precision, collision scales, and error tolerances remain.

### C. Pairwise convergence operator — HYPOTHESIS / GAME RULE

Prototype this only as a separate optional operator, not inside the Newton force calculation.

For a selected pair, let (d) be the current separation and choose a bounded convergence fraction (\alpha\in[0,1)). A simple position projection can request:

[
d_{new}=d(1-\alpha).
]

Distribute the correction between the two bodies in inverse proportion to their masses so that the pair's centre of mass remains unchanged. Define a minimum separation / collision policy explicitly.

A seeded random weight may select (\alpha), but it must be reproducible and applied to a snapshot of the pair state. Never update one body from a newly modified state while calculating the other body's correction.

This operator will generally alter radial velocity, energy, and possibly the physical interpretation of the trajectory. Measure these changes. Do not silently call it Newtonian gravity. Alternative experimental formulations may use radial-velocity damping or an added artificial potential; each must have its own equations and tests.

## 4. Two-body and three-body test matrix

| Test ID | Initial condition | Newton reference expectation | Convergence experiment |
|---|---|---|---|
| GQ01-T01 | Circular two-body orbit | Separation approximately constant | Report whether the operator contracts the orbit and quantify drift |
| GQ01-T02 | Elliptic orbit | Separation decreases before periapsis and increases after | Monotone contraction is an added rule, not Newton behaviour |
| GQ01-T03 | Radial infall | Separation decreases until close encounter/collision | Check boundedness and collision handling |
| GQ01-T04 | Hyperbolic flyby | Separation eventually increases | Confirm the Newton baseline does not falsely force capture |
| GQ01-T05 | Coarse outer step / close encounter | Fixed-step error can become large | Adaptive substeps should improve agreement with reference |
| GQ01-T06 | Three-body encounter | Energy exchange and ejection/slingshot can occur | Measure whether pairwise correction changes ejection statistics |

## 5. Required metrics

For each run, store:

- initial conditions, masses, units, (G), seed, outer step, internal steps, integrator and tolerances;
- pair separation before and after each outer tick;
- total energy and relative energy drift;
- total linear momentum and centre-of-mass drift;
- total angular momentum and drift;
- collision / minimum-distance events;
- runtime and number of force evaluations;
- comparison error against an analytic Kepler solution where available, or a separately validated high-accuracy reference.

A monotone-distance assertion belongs only to the explicitly selected convergence mode. It must not be used as an acceptance criterion for the Newton reference mode.

## 6. Implementation sequence

1. **Audit:** locate the current Java and 3D gravity classes, establish which branch is authoritative, and identify existing tests before editing.
2. **Reference kernel:** implement or isolate a deterministic two-body Newton kernel with explicit SI-compatible units and no random updates.
3. **Integrator comparison:** add fixed-step baselines and an adaptive-substep wrapper; test against Kepler reference cases.
4. **Convergence experiment:** implement the pairwise operator behind a separate mode flag, with seeded weights and centre-of-mass-preserving correction.
5. **Three-body experiment:** compare ejection / close-encounter outcomes with and without the operator.
6. **Didactics:** turn each test into a short playable quest showing predicted versus observed motion and conserved quantities.

Do not modify stable game behaviour or merge a pull request automatically. Use an isolated branch and a reviewable draft PR after implementation and tests are actually available.

## 7. Acceptance criteria

- The Newton reference mode passes unit, symmetry, dimensional, limiting-case, and conservation-drift checks appropriate to its integrator and timestep.
- The adaptive mode demonstrates lower reference error at comparable accuracy targets, with runtime and force-call costs reported.
- The convergence mode reproducibly reduces the selected two-body separation at every outer step for its documented preconditions, without being mislabelled as Newtonian physics.
- Three-body results are compared against the unmodified Newton baseline; no outcome is assumed in advance.
- Every run is reproducible from saved parameters and seed.
- The report clearly separates FACT, MODEL, HYPOTHESIS, OPEN QUESTION, and GAME RULE.

## 8. Priority and workload guard

This is a **high-value research track but not an urgent daily task**. Personal balance, recovery, and time-sensitive real-life tasks take precedence. Work on at most one small Gravity subtask in a given week, and rotate it with the other existing learning tracks rather than presenting all tracks at once.

**Smallest next step:** create a deterministic two-body test case and record the separation, energy, momentum, and angular momentum over one orbit before changing the algorithm.
