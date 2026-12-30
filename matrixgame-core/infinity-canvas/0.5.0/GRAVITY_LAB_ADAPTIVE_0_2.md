# Adaptive Gravity Lab 0.2 — 51-Core / Six-Satellite MODEL

**Project:** Matrixgame Infinity Canvas 0.5.0  
**Date:** 30 December 2026  
**Implementation:** Java 11, Swing visualization, dependency-free N-body core  
**Epistemic status:** MODEL / exploratory HYPOTHESIS  
**Empirical validation:** not performed  
**Physical proton interpretation:** not established

## 1. Goal and architecture

This increment connects a deterministic Newtonian N-body kernel to the Java Infinity Canvas workflow. The simulation computes forces and trajectories in Java. The Swing canvas projects the resulting 3D state into XY, XZ or YZ views. Projection, zoom and pan are renderer state only and do not write into the physical state.

The implementation reuses the repository's existing pair-force and velocity-Verlet design and its optional adaptive step-doubling controller. It does not create a second gravity engine.

- `de.matrixgame.gravity.GravityEngine`: direct O(N²) pairwise Newtonian force and fixed-step velocity-Verlet.
- `AdaptiveGravityIntegrator`: optional full-step versus two-half-step error controller.
- `TimestepAdvisor`: dynamical-time and relative-velocity crossing-time guard.
- `GravityLabStepper`: combines the pair guard with the adaptive error controller.
- `GravityLab51Scenario`: deterministic initial state and 51-point geometry.
- `GravityLab3DApp`: Swing view and read-only 3D projection.

The fixed-step engine remains available as a reference. Adaptive integration is optional and is not asserted to be universally superior.

## 2. 51-point geometry and equal-volume sphere

The geometric pattern contains:

[
27=3^3
]

inner coordinates on the 3×3×3 grid ((x,y,z)in{-1,0,1}^3), plus 24 distinct signed permutations of ((2,1,0)):

[
6\;\text{permutations}\times 2^2\;\text{sign choices}=24.
]

Thus:

[
N_{\mathrm{modules}}=27+24=51.
]

For unit cell-centre spacing, direct summation gives:

[
\sum_i \mathbf r_i=\mathbf 0,
\qquad
\sum_i \mathbf r_i\mathbf r_i^T=58I.
]

This establishes a centred arrangement with an isotropic second spatial moment. It does **not** establish exact spherical symmetry: higher-order moments can still retain cubic anisotropy.

If 51 equal-volume cubes have edge (a), their total volume is (51a^3). A sphere with the same volume has:

[
\frac43\pi R_{\mathrm{eq}}^3=51a^3,
\qquad
R_{\mathrm{eq}}=a\sqrt[3]{\frac{153}{4\pi}}
\approx2.301a.
]

The outermost module-centre radius in this coordinate arrangement is (\sqrt5a\approx2.236a). This is a useful scale comparison. The equal-volume sphere is **not** a proof that all cube volumes fit inside a sphere or that the core is physically spherical.

## 3. Mass normalization and satellite presets

NIST's current constants database identifies the 2022 CODATA set as the latest recommended values available. The listed proton/electron mass ratio is:

[
r=\frac{m_p}{m_e}=1836.152673426(32).
]

The integer core used in this experiment is:

[
M_{\mathrm{core}}=1836m_e=51\times36m_e.
]

The residual is:

[
\Delta M=(r-1836)m_e=0.152673426m_e.
]

The default preset assigns one sixth of this residual to each of six satellite markers:

[
m_{\mathrm{sat}}=\frac{0.152673426}{6}m_e
=0.025445571m_e.
]

This closes the numerical mass ledger to the selected CODATA central value **by construction**. It is not an independent prediction and does not imply that these are six physical electrons or six observed proton constituents.

The second preset assigns (1m_e) to each satellite. It is an exploratory parameter choice and gives a total of (1842m_e), so it is not mass-balanced to the proton/electron ratio.

Reference: [NIST CODATA — proton/electron mass ratio](https://physics.nist.gov/cgi-bin/cuu/Value?mpsme%7Csearch_for=mass+of+electron).

## 4. Initial orbital configuration

One central point mass of (1836m_e) is the dynamical monopole. Six dynamic satellites are arranged in opposite pairs:

- XY plane: positions (\pm R\hat x), tangential velocities (\pm v\hat y).
- YZ plane: positions (\pm R\hat y), tangential velocities (\pm v\hat z).
- ZX plane: positions (\pm R\hat z), tangential velocities (\pm v\hat x).

For a point-mass central field, the initial circular-speed estimate is:

[
v\approx\sqrt{\frac{GM_{\mathrm{core}}}{R}},
\qquad
\omega\approx\sqrt{\frac{GM_{\mathrm{core}}}{R^3}}.
]

The current fixture uses (G=1), (R=2.8), and model mass units based on (m_e). Length and time are arbitrary model units; this is not an SI-calibrated proton trajectory.

The six satellites interact gravitationally with one another and with the central body. The initial velocities use the central-monopole approximation, so the initial state is not asserted to be an exact circular equilibrium of the full seven-body problem.

### Default parameter estimate

For the GUI defaults (M_{\mathrm{core}}=1836m_e), (R=2.8), and (G=1):

\[
v_{\mathrm{circ}}=\sqrt{1836/2.8}\approx25.6069,
\qquad
T_{\mathrm{circ}}=2\pi R/v_{\mathrm{circ}}\approx0.68704.
\]

The isolated-central-monopole escape speed is:

\[
v_{\mathrm{esc}}=\sqrt2\,v_{\mathrm{circ}}\approx36.2137.
\]

Thus (v/v_{\mathrm{circ}}=\sqrt2) is a useful reference threshold for a test body in the central point-mass field. It is not an exact escape criterion for the fully interacting seven-body system; satellite-satellite interactions and recoil alter trajectories.

For (a=0.20), the equal-volume sphere radius is approximately (0.4601) model-length units, while the outermost module-centre radius is (\sqrt5a\approx0.4472). The module **centres** lie just inside the reference sphere, but the full cube volumes are not guaranteed to fit inside it.

The residual-split satellite mass is approximately (0.025445571m_e) per satellite. The alternative (1m_e)-per-satellite preset adds a total satellite mass equal to about (0.3268\%\) of the 1836 (m_e) core mass; this is deliberately not proton-mass-balanced.


## 5. Why the 51 modules are currently a geometry overlay

The renderer draws the 51 points and an equal-volume reference sphere. The force engine currently represents their total mass with one central monopole. It does **not** calculate 51 independent module forces.

This is deliberate. Fifty-one free point masses with gravity alone would not remain a stable compact core. Adding an artificial spring, rigid constraint or repulsive law would introduce new physics assumptions and change the energy ledger. Such terms must be explicit, independently switchable, and included in the potential-energy diagnostics before a distributed-core experiment is meaningful.

Next distributed-core options should be compared openly:

1. Free 51-body gravitational collapse as a baseline.
2. A documented rigid-body or constraint model with reaction force/torque accounting.
3. An explicit conservative internal potential, with its parameters and energy included.
4. A multipole approximation compared with the central monopole at satellite distances.

No result from the current monopole version can establish a physical 51-module proton core.

## 6. Adaptive time integration

For each pair, the Newtonian force is:

[
\mathbf F_{ij}
=Gm_im_j\frac{\mathbf r_j-\mathbf r_i}{|\mathbf r_j-\mathbf r_i|^3},
\qquad
\mathbf F_{ji}=-\mathbf F_{ij}.
]

The force loop evaluates each pair once and applies equal-and-opposite forces. Optional Plummer softening is explicit; the current proton-inspired fixture uses zero softening. Coincident point masses are rejected as singular rather than silently clipped.

The base integrator is velocity-Verlet. The adaptive controller compares one full step (h) with two consecutive half steps (h/2). For a second-order method, the difference between the coarse and refined states is divided by three to estimate the leading local error of the refined result. Position and velocity use separate absolute-plus-relative tolerances. The refined result is accepted only when the normalized estimate is at most one; otherwise the attempt is rejected and retried with a smaller interval.

The encounter guard independently limits each proposed step using both:

[
t_{\mathrm{dyn}}\sim
\sqrt{\frac{r_{\mathrm{eff}}^3}{G(m_i+m_j)}},
\qquad
t_{\mathrm{cross}}\sim\frac{r_{\mathrm{eff}}}{|\mathbf v_i-\mathbf v_j|}.
]

This is a timescale heuristic, not a proof of local accuracy. The error controller remains responsible for accepting or rejecting the step.

A time step is never claimed to be infinitesimal. IEEE-754 binary64 has finite precision; the engine checks that adding a step advances its represented clock. A rejected or underflowing step is reported rather than silently treated as progress.

**Numerical boundary:** variable-step velocity-Verlet does not automatically retain the same symplectic guarantee as fixed-step velocity-Verlet. The lab records energy, linear momentum, angular momentum, minimum pair separation, accepted/rejected attempts, error estimate and the observed step-size range. It does not promise zero energy drift.

## 7. Verification and acceptance checks

Run `RunGravityLab.bat` from this folder. The script compiles with `javac -Xlint:all`, runs deterministic checks, then opens the Swing lab.

Self-tests cover:
- 51 unique module coordinates;
- centred geometry and (58I) second moment;
- volume-equivalent sphere calculation;
- residual mass accounting as an explicit fitted preset;
- zero initial linear momentum for opposing satellite pairs;
- smaller timestep bound for closer or faster encounters;
- rejection and retry of an inaccurate large integration step;
- finite adaptive trajectory and invariant diagnostics;
- versioned snapshot provenance.

Passing these tests verifies the implementation for these defined scenarios. It does not validate the geometry as the real proton structure or establish a new law of gravity.

## 8. Next open-source milestones

1. **Convergence matrix:** run several tolerances and maximum-step caps; compare energy, momentum, angular momentum, endpoint differences and CPU time.
2. **Fixed-versus-adaptive comparison:** identical seeds and initial states; report which method is more accurate for the same cost.
3. **Three-body scattering:** reproduce energy exchange and possible ejection while keeping the full-system energy ledger.
4. **Distributed 51-module field:** add only after a conservative and testable core model is declared.
5. **Canvas data bridge:** use the JSON snapshot as read-only data and add a dataset selector without moving force calculations into the renderer.
6. **Independent validation:** use analytic Kepler problems first, then carefully parameterised ephemeris comparisons for astronomical applications. These do not validate a proton model.

The repository should keep the classical Newtonian baseline, adaptive numerical experiment and proton-inspired hypothesis as separate, switchable layers. The goal is to make the experiment more testable, not to relabel an unvalidated model as established physics.
