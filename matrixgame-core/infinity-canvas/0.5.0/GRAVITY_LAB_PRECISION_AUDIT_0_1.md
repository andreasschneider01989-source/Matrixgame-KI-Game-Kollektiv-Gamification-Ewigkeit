# Precision Audit 0.1 — 51-Point Geometry and Newtonian Similarity

**Date:** 30 December 2026  
**Project:** Matrixgame Infinity Canvas 0.5.0 / Adaptive Gravity Lab  
**Status:** reproducible mathematical audit + numerical code test  
**Empirical status:** no physical 51-module object or proton substructure is established by this work

## Executive result

The 51-point arrangement has a centred centroid and an isotropic second-moment tensor. That is a real, exactly reproducible symmetry property of the constructed point set.

The property does **not** extend to full rotational symmetry. Its fourth moments give:

[
\sum_i x_i^4=\sum_i y_i^4=\sum_i z_i^4=154a^4,
\qquad
\sum_i x_i^2y_i^2=\sum_i x_i^2z_i^2
=\sum_i y_i^2z_i^2=44a^4.
]

For a rotationally invariant radial point distribution, the fourth moments satisfy (\langle x^4\rangle=3\langle x^2y^2\rangle). Here the ratio is (154/44=3.5), rather than 3. The cubic residual (154-3\cdot44=22) is nonzero. Therefore the correct description is:

**second-moment isotropic, fourth-order cubic anisotropy remains.**

This is a sharper and more useful result than calling the arrangement “perfectly spherical”.

## 1. Point-set definition

For unit cell-centre spacing, the set consists of:

- 27 points on ((x,y,z)\in\{-1,0,1\}^3);
- 24 distinct signed permutations of ((2,1,0)), from six coordinate permutations and four sign combinations for the two nonzero coordinates.

Thus (N=27+24=51). All points have equal *geometric audit weight*; this is not yet a statement about physical module masses.

The squared-radius shell occupancy is exactly:

| (r^2/a^2) | Number of points |
|---:|---:|
| 0 | 1 |
| 1 | 6 |
| 2 | 12 |
| 3 | 8 |
| 5 | 24 |
| **Total** | **51** |

The unnormalised centroid numerator is zero. The second moment is:

[
\sum_i \mathbf r_i=\mathbf0,
\qquad
\sum_i \mathbf r_i\mathbf r_i^T=58a^2I.
]

The covariance of the equally weighted points is (58a^2I/51). This establishes equality of the three principal second moments and zero off-diagonal second moments.

## 2. Fourth-order audit

The fourth-order values, in powers of the cell edge, are:

| Moment | Value |
|---|---:|
| (sum x_i^4), (sum y_i^4), (sum z_i^4) | (154a^4) each |
| (sum x_i^2y_i^2), (sum x_i^2z_i^2), (sum y_i^2z_i^2) | (44a^4) each |
| Pure/mixed ratio | 3.5 |
| Cubic residual: pure (-3\times) mixed | (22a^4) |

A fully rotationally invariant fourth-rank moment with this index structure would have pure/mixed ratio 3. The measured value 3.5 detects a remaining cubic signature. So the 51-point arrangement is isotropic at rank two, but not at rank four.

The total fourth radial moment is:

[
\sum_i r_i^4=726a^4.
]

These are exact integer sums for the specified integer-coordinate set. Floating-point display values are only formatting; the construction itself is discrete.

## 3. Equal-volume sphere is a different statement

For 51 cubes of edge (a), the equal-volume sphere radius is:

[
R_{eq}=a\sqrt[3]{\frac{153}{4\pi}}\approx2.301a.
]

The outermost module-centre radius is (\sqrt5a\approx2.236a). This comparison concerns volume and centre locations only. It does not show that the full cube volumes are contained in the reference sphere, nor that the point pattern is a continuous sphere.

## 4. Newtonian scale covariance

Newton's inverse-square N-body equations have a similarity transformation. If all masses are multiplied by (\mu), all positions by (\lambda), and (G) is unchanged, then the corresponding time and velocity scales are:

[
t'=\sqrt{\frac{\lambda^3}{\mu}}\,t,
\qquad
v'=\sqrt{\frac{\mu}{\lambda}}\,v.
]

Acceleration scales as (a'=\mu a/\lambda^2). The dimensionless trajectory has the same shape after this rescaling. This is derived from the Newtonian equations; it is not a new physical law.

The Java audit tests this covariance for both the pair-force acceleration and one fixed-step velocity-Verlet update. It is a useful metamorphic test: a calculation at one chosen mass/length scale must agree with the corresponding rescaled calculation. The test uses zero softening. With nonzero softening, the softening length must also scale as (\lambda\).

The adaptive controller has absolute tolerances with physical units. To preserve scale covariance in an adaptive run, the absolute position tolerance must scale by (\lambda), the absolute velocity tolerance by (\sqrt{\mu/\lambda}), and minimum/maximum time steps by (\sqrt{\lambda^3/\mu}). Relative tolerances remain dimensionless. This requirement should be added to the adaptive metamorphic test suite.

## 5. Authoritative constants and a physical guardrail

NIST's Constants Database identifies the **2022 CODATA recommended values as the latest available** at the retrieval date. The proton/electron mass ratio is:

[
\frac{m_p}{m_e}=1836.152673426(32).
]

NIST gives the Newtonian constant:

[
G=6.67430(15)\times10^{-11}\;\mathrm{m^3\,kg^{-1}\,s^{-2}},
]

with relative standard uncertainty (2.2\times10^{-5}). Sources: NIST CODATA value pages and the CODATA version-history page (URLs listed below).

A simple scale check is important if this geometry is interpreted at proton/electron scales. The ratio of Newtonian gravitational attraction to Coulomb attraction between a point proton and electron is:

[
\frac{F_G}{F_E}=\frac{Gm_pm_e}{e^2/(4\pi\epsilon_0)}
\approx4.41\times10^{-40}.
]

The ratio is independent of separation in the point-particle inverse-square comparison. This means the current (G=1) scenario is a dimensionless numerical dynamics experiment. It is **not** an SI-calibrated proton binding model and cannot describe proton structure through Newtonian gravity alone. Any proton-structure question needs the appropriate quantum chromodynamics / nuclear-physics description and independently measurable observables.

## 6. Validation added

New executable class: `GravityLab51GeometryAudit`.

New regression checks:
- exact shell counts (1,6,12,8,24);
- centroid and second moment;
- fourth pure and mixed moments;
- explicit nonzero fourth-order cubic residual;
- Newtonian mass/length/time similarity for force acceleration;
- Newtonian similarity for one velocity-Verlet update.

The geometry audit can be run with. Its shell keys are normalized by (a^2), so the output is scale-independent for any positive cell edge:

```bash
java -cp build de.matrixgame.gravity.GravityLab51GeometryAudit
```

All calculations are deterministic. No fitted value is treated as an empirical discovery.

## 7. Parameter and convergence matrix

An executable deterministic parameter sweep now runs across two satellite-mass settings, two orbital radii, four speed ratios, three fixed-step resolutions, and two adaptive tolerances. It writes CSV to `build/gravity-51-parameter-sweep.csv`; the dedicated GitHub Actions workflow uploads this as an artifact. Its reference is a finer fixed-step run of the same seven-body MODEL, not an exact solution or empirical data.

The matrix includes:

- satellite mass ratio: residual-split and (1m_e)-per-satellite, plus logarithmically spaced test values;
- orbital radius: multiple values, with the corresponding central-field circular-speed estimate;
- speed ratio (v/v_{circ}): below, at and above the central-field escape reference (\sqrt2);
- fixed-step versus adaptive integration;
- at least three step/tolerance levels.

For each run, store input parameters, software commit, solver, timestep policy, accepted/rejected steps, function-evaluation count, energy drift, linear/angular momentum drift, minimum pair separation, final radial range and endpoint differences against a tighter reference run.

A speed above (\sqrt2v_{circ}) is an escape reference only for the isolated central point-mass field. In the full seven-body model, satellite interactions and recoil modify that outcome. Therefore the study should report observables rather than label each result “bound” or “escaped” using an unverified shortcut.

## 8. Observed parameter-sweep results (MODEL only)

The CI parameter study completed 16 initial-condition combinations:

- satellite masses: residual-split (0.025445571m_e) and (1m_e);
- radii: 2.8 and 4.0 model-length units;
- speed ratios: 0.8, 1.0, \(\sqrt2\), and 1.6;
- three fixed-step resolutions: 200, 400, 800 steps per nominal central-field period;
- two adaptive tolerances: \(10^{-6}\) and \(10^{-8}\).

That is 80 candidate solver runs, each compared with a 4000-step fixed-step reference trajectory of the same seven-body model. The reference is much finer than the candidates but is still a numerical approximation, not an exact solution or experimental data. The CSV artifact was produced by dedicated CI run [#52715118554](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/actions/runs/52715118554).

### Fixed-step convergence

Across the 16 scenarios, mean normalized endpoint-position RMS error was:

| Solver | Mean endpoint RMS / R | Mean force evaluations |
|---|---:|---:|
| Fixed, 200 steps/orbit | 2.3166×10⁻³ | 400 |
| Fixed, 400 steps/orbit | 5.7543×10⁻⁴ | 800 |
| Fixed, 800 steps/orbit | 1.3954×10⁻⁴ | 1,600 |

Doubling the fixed step count reduces the mean error by factors of about 4.03 and 4.13. This is consistent with the expected second-order convergence of velocity-Verlet over this tested set.

### Adaptive versus fixed computation cost

| Solver | Mean endpoint RMS / R | Mean force evaluations | Interpretation |
|---|---:|---:|---|
| Adaptive, tolerance (10^{-6}) | 1.7881×10⁻⁴ | 1,387 | Similar cost to fixed-800, but slightly higher mean endpoint error |
| Adaptive, tolerance (10^{-8}) | 8.6825×10⁻⁶ | 5,060 | About 16× lower mean endpoint error than fixed-800, at about 3.16× its force-evaluation cost |

The adaptive method is therefore **not universally better at equal computational cost**. Its tighter tolerance yields markedly smaller endpoint discrepancy, but it does so by spending more force evaluations. The looser adaptive setting has a comparable cost to fixed-800 but a slightly worse mean endpoint error across these cases. This is a useful result, not a failure: the controller must be evaluated against accuracy *and* computation cost.

Force-evaluation counts are an explicit algorithmic cost proxy: a fixed Velocity-Verlet step uses two acceleration evaluations; one step-doubling attempt performs one coarse and two half steps, or six acceleration evaluations.

### Dimensionless scale repeatability

For each mass, speed ratio, solver and tolerance, the pair of radii 2.8 and 4.0 gives dimensionless endpoint errors matching to within (1.53\times10^{-13}) across the complete table. That is a strong numerical consistency check of the Newtonian similarity scaling built into the fixture. It is not independent empirical confirmation of Newtonian gravity at different physical scales.

### Sampled radial response over one nominal central-field period

The 4000-step reference trajectory gives the following sampled radial ranges across the four mass/radius combinations at each speed ratio:

| Initial speed ratio (v/v_{circ}) | Sampled min (r/R) | Sampled max (r/R) |
|---:|---:|---:|
| 0.8 | 0.4700–0.4706 | 1.0000 |
| 1.0 | 0.9983–1.0000 | 1.0000 |
| \(\sqrt2\) | 1.0000 | 4.8152–4.8196 |
| 1.6 | 1.0000 | 6.5323–6.5359 |

These are sampled extrema of the numerical trajectory, not certified continuous-time extrema. They show strong inward motion at 0.8, near-circular motion at 1.0, and large outward excursions around and above the isolated-central-field escape reference. In the complete seven-body system, the satellites interact and exchange energy, so these rows are not by themselves a formal bound/escape classification.

### Energy diagnostic correction

Near (v/v_{circ}=\sqrt2), the initial total energy (E_0=K_0+U_0) can be close to zero. Dividing energy drift by \(|E_0|\) is therefore ill-conditioned and can produce misleadingly large relative values. The CSV now uses:

[
\frac{E(t)-E_0}{|K_0|+|U_0|}.
]

The regression suite includes a near-zero-total-energy case to ensure the diagnostic remains finite and well scaled.

## 9. Sources and provenance

1. NIST, CODATA 2022 proton/electron mass ratio: https://physics.nist.gov/cgi-bin/cuu/Value?mpsme%7Csearch_for=ratio
2. NIST, CODATA 2022 fundamental constants table: https://physics.nist.gov/cuu/pdf/all.pdf
3. NIST, CODATA version history (2022 values are the latest available in this database): https://physics.nist.gov/cuu/Reference/versioncon.html
4. Numerical and geometry source: `src/de/matrixgame/gravity/GravityLab51Scenario.java`.
5. Executable audit: `src/de/matrixgame/gravity/GravityLab51GeometryAudit.java`.
6. Regression tests: `src/test/de/matrixgame/gravity/GravityLab51SelfTest.java`.

**Bottom line:** we found a precisely defined second-order symmetry and also measured its fourth-order limitation. That makes the model more informative, not less promising: we now know exactly which symmetry claim the current geometry supports, and which claim still needs a different construction or physical justification.

## 10. Recursive icosahedral module experiment (MODEL only)

### 10.1 A higher-order symmetric child shell

The next hierarchy uses the 12 normalized vertices of an icosahedron as child-module directions:

[
(0,pm1,pmarphi),quad(pm1,pmarphi,0),quad
(pmarphi,0,pm1),qquad
arphi=rac{1+sqrt5}{2},
]

with all coordinates divided by (sqrt{1+arphi^2}).

For the 12 equal-weight directions, the centroid is zero, the second moment is (4I), and the fourth moments are:

[
sum x^4=sum y^4=sum z^4=2.4,qquad
sum x^2y^2=sum x^2z^2=sum y^2z^2=0.8.
]

Thus the pure/mixed fourth-moment ratio is exactly 3. This improves the fourth-order angular balance over the 51-point cubic arrangement, whose ratio is 3.5. It still is a finite discrete shell, not a continuous sphere: the sixth-order pure/mixed ratio is (5+sqrt5), rather than the rotationally invariant value 5. Symmetry must therefore be reported by moment order, not compressed into an unqualified “perfect sphere” claim.

### 10.2 Recursive construction and finite size sequence

Each module is replaced by 12 child modules. At level (l), a contraction factor (q_l) controls the child radius; the child centres are placed at radius ((1-q_l)R_l) along the icosahedral directions, and child support radius is (q_lR_l). The construction enforces:

[
q_l < rac{d_{min}}{2+d_{min}},
]

where (d_{min}) is the smallest chord between normalized icosahedral directions. This makes the child support spheres non-overlapping in the current idealized geometry.

The number of leaves is (N=12^d):

| Depth | Leaf masses |
|---:|---:|
| 0 | 1 |
| 1 | 12 |
| 2 | 144 |
| 3 | 1,728 |
| 4 | 20,736 |
| 5 | 248,832 |

The CI demonstration uses depth 4. Depth 5 is permitted by the generator but is not part of the default run. No row in this sequence is infinite; the intended numerical question is whether observables approach a stable limit as depth increases.

### 10.3 Randomness without destroying the designed symmetry

The random seed determines one contraction factor per generation and log-uniform mass multipliers per radial shell. Every leaf assigned to the same radial shell receives the same multiplier, followed by normalization to the requested total module mass.

This creates a non-uniform radial mass ledger while preserving the icosahedral shell symmetry and the global centre of mass. It is a controlled random hierarchy, **not** a model of fully independent random masses at every node. The latter should be studied separately because unrestricted random noise breaks exact symmetry and makes the centre of mass wander.

The finite self-similar dimension reported by the generator is:

[
D_s=rac{dln 12}{sum_{l=1}^{d}ln(1/q_l)}.
]

For a constant contraction (q), this reduces to (D_s=ln 12/ln(1/q)). This is a geometric dimension of the selected separated self-similar construction. It does not by itself prove a density law. If a spherically averaged cumulative mass is independently found to scale as (M(<r)propto r^D), then the corresponding averaged density would scale as (ho(r)propto r^{D-3}); that relationship must be tested from the exported shell-mass data, not assumed from the name “fractal”.

### 10.4 Computation and field validation

The generator stores an explicit hierarchy of modules, their total masses, calculated centres of mass and bounding radii. For external probes, the field routine offers three reference levels:

1. Direct sum over all leaf masses.
2. One total-mass monopole at the computed global centre of mass.
3. Recursive tree traversal: accept a distant module monopole when (s/d<	heta), otherwise descend to its children.

At (	heta=0), every leaf is visited and the result equals direct summation (up to floating-point summation order). At positive (	heta), the evaluation count can fall, but the field error must be measured against the direct sum. This is a Barnes–Hut-like **static field prototype**, not yet a time-dependent tree N-body integrator. Its next acceptance gate is a matched-error / matched-force-evaluation comparison against direct integration before it replaces any existing solver.

### 10.5 First reproducible CI instance

The deterministic seed-42 depth-4 run used:
- total mass 1 in MODEL units;
- nominal root radius 1;
- four random contraction factors in [0.30, 0.34];
- radial-shell mass multipliers in [0.5, 2.0];
- 20,736 leaves and 208 distinct radial mass shells.

The generator reported a finite similarity dimension of approximately 2.151824 and a centre of mass within floating-point roundoff of the origin (components of order (10^{-17})). The four seeded contractions were 0.3296626, 0.3063964, 0.3111440 and 0.3137676. The outer support bound was 0.994652 and 208 distinct radial mass shells were populated. These figures describe this seeded model instance only. The CI job produced:
- `gravity-fractal-density.csv`: radial shell counts, masses, shell volumes, density and cumulative mass;
- `gravity-fractal-field.csv`: direct field versus monopole/tree approximations across multiple radii and directions.

The 16 radial density bins contained 11 occupied bins. The final cumulative mass was 0.9999999999999721 (floating-point roundoff from the requested unit total). The measured shell densities were visibly non-monotone, reflecting the finite hierarchical shells; no radial power law was fitted or claimed.

The external-field audit tested 49 probes: seven radii from 1.5 to 10 times the root support bound, in seven directions. Maximum relative vector-field errors were:
- one global monopole: 1.79774×10⁻²;
- tree traversal at θ=0.25: 5.75610×10⁻⁵;
- tree traversal at θ=0.50: 2.41275×10⁻³.

The average source evaluations per probe were 12.4 at θ=0.25 and 3.9 at θ=0.50, compared with 20,736 leaf evaluations for direct summation. This is roughly 99.94% and 99.98% fewer source evaluations respectively, for the selected **external static probes**. A higher opening angle saves more work but permits larger error, as expected. These measurements do not measure speedup for a time-dependent simulation, and they do not justify substituting the tree for the direct N-body integrator yet.

The automated 51/6 suite reports **134 passed checks**, including:
- exact icosahedral centroid and second/fourth moments;
- explicit sixth-order anisotropy;
- the 12-ary count sequence through depth 4;
- total-mass normalization and centre-of-mass preservation under radial-shell mass variation;
- finite, mass-conserving density bins;
- equality of the (	heta=0) tree traversal and direct leaf summation;
- a far-field approximation error budget and a comparison with the earlier cubic 51-point arrangement.

**Interpretation:** this is a validated computational construction and a starting point for a convergence study. It does not establish a naturally occurring fractal mass distribution, an infinitely resolved object, or a new law of gravity. Dynamic tree forces, multiple seeds, unrestricted independent submass draws, depth-convergence of density slopes, and 3D rendering remain separate follow-up experiments.

### 10.6 Dynamic Barnes–Hut octree prototype (MODEL only)

The earlier static module-tree field evaluator has now been complemented by an independent dynamic force engine, `BarnesHutGravityEngine`. It builds a spatial octree from the current body positions for each force evaluation and stores each node's total mass and centre of mass. The existing direct `GravityEngine` remains unchanged and is the correctness reference.

For a target particle:
- a node containing the target is always opened, preventing self-force through an aggregate monopole;
- a leaf bucket evaluates every other body directly;
- a distant node may be replaced by its monopole when its geometric diameter divided by target distance is below the selected opening angle (	heta).

At (	heta=0), all source-target interactions are evaluated and the resulting accelerations agree with the direct force kernel to floating-point tolerance. One velocity-Verlet step at (	heta=0) also agrees with the direct integrator.

#### Direct acceleration comparison at 1,728 bodies

A seed-42 depth-3 icosahedral mass hierarchy was used with the same positions, masses, gravitational constant and softening for both engines. Maximum relative acceleration errors were measured per target against direct summation:

| Opening angle | Maximum relative acceleration error | Source evaluations / direct budget |
|---:|---:|---:|
| (	heta=0.25) | (1.38648\times10^{-4}) (0.0138648%) | 95.802% |
| (	heta=0.50) | (5.32372\times10^{-3}) (0.532372%) | 57.1825% |

The stricter opening angle is markedly more accurate but saves only about 4.2% of source evaluations for this particular spatial distribution. The looser setting saves about 42.8%, with a larger but still sub-1% maximum relative acceleration error in this test. These are measurements from one deterministic model and one softening configuration, not universal error guarantees.

#### Short moving-body trajectory comparison

A rigid-rotation velocity field was assigned to the 1,728 generated masses, with zero net initial linear momentum by construction. Direct Velocity-Verlet and the dynamic tree integrator were run from identical states for eight steps using (Delta t=10^{-4}), (G=1), softening length 0.01 and (	heta=0.50).

| Diagnostic | Dynamic tree | Direct reference |
|---|---:|---:|
| Source evaluations | 27,381,312 | 47,748,096 |
| Cost ratio | 57.3453% | 100% |
| Normalized position RMS discrepancy vs direct | (2.18242\times10^{-10}R) | 0 |
| Normalized velocity RMS discrepancy vs direct | (2.36975\times10^{-5}V) | 0 |
| Normalized energy drift (|Delta E|/(|K_0|+|U_0|)) | (2.99813\times10^{-9}) | (2.65800\times10^{-13}) |
| Absolute linear-momentum drift | (3.01865\times10^{-9}) | (4.87149\times10^{-18}) |

The tree reduced the source-evaluation count by about 42.65% in this short run. Its energy and momentum drift were larger than the direct reference, although still small in absolute/model-normalized terms over this short interval. This is expected for a target-local monopole approximation: interactions are not evaluated as equal-and-opposite mutual pairs, so exact global momentum conservation is not guaranteed. Longer trajectories and close-encounter tests remain necessary.

The successful Java 11 CI run [#52721683927](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/actions/runs/52721683927) compiled the new engine, ran **5,331 Gravity Lab checks**, and also completed the geometry audit, static fractal audit, 80-row solver sweep, existing Infinity Canvas tests, and Cosmic Reference Frame checks.

**Interpretation:** the first dynamic tree prototype is validated against the direct engine for (	heta=0) and has a measurable accuracy/cost trade-off for (	heta>0). It is not yet a replacement for direct summation. The next gate is a multi-seed, longer-duration, close-encounter benchmark with matched error budgets and conservation diagnostics.


### 10.7 Multi-seed dynamic force and close-encounter validation

A further validation increment adds three deterministic depth-3 models, each containing 1,728 leaf masses, with seeds 7, 42 and 2026. For each seed, dynamic Barnes–Hut accelerations at opening angles 0.25 and 0.50 are compared target-by-target with direct summation for identical positions, masses, G and softening.

| Seed | Max. relative error, θ=0.25 | Cost ratio, θ=0.25 | Max. relative error, θ=0.50 | Cost ratio, θ=0.50 |
|---:|---:|---:|---:|---:|
| 7 | 9.45112×10⁻⁵ (0.009451%) | 95.3335% | 2.39516×10⁻³ (0.239516%) | 57.1740% |
| 42 | 1.36367×10⁻⁴ (0.013637%) | 95.8020% | 5.43864×10⁻³ (0.543864%) | 57.1825% |
| 2026 | 1.45334×10⁻⁴ (0.014533%) | 95.9753% | 3.86454×10⁻³ (0.386454%) | 64.9631% |

Across these three seeded depth-3 models, θ=0.25 remained below 0.015% maximum relative acceleration error while using approximately 95.3–96.0% of the direct source-evaluation budget. θ=0.50 remained below 0.55% maximum relative error and used approximately 57.2–65.0% of the direct budget. This confirms the same qualitative accuracy–cost trade-off across the three sampled seeds. It is not a universal bound: all cases share the same generator family, depth, unit scale and selected softening.

A separate softened close-encounter test contains a pair initially separated by 2×10⁻⁵ model-length units and twelve more distant bodies. It checks finite direct and tree accelerations, verifies that stronger Plummer-style softening reduces the close-pair acceleration, bounds the close-pair target's tree-vs-direct discrepancy, and advances a short Velocity-Verlet step without non-finite state values. The test passes, but does not yet establish accuracy for long-duration chaotic encounters or physical collision modelling.

The updated self-test suite reports **5,371 passed checks**. Both the dedicated Gravity Lab workflow and repository-wide Matrixgame CI completed successfully:
- [Adaptive Gravity Lab run #52724307489](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/actions/runs/52724307489)
- [Matrixgame CI run #52724307433](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/actions/runs/52724307433)

The test implementation is in `src/test/de/matrixgame/gravity/GravityLab51SelfTest.java`. It remains a deterministic MODEL experiment; the original direct engine remains the reference.


### 10.8 Opening-angle Pareto sweep and angular-momentum diagnostic

The 1,728-body seed-42 depth-3 configuration was evaluated over nine opening angles. Each approximate acceleration vector was compared against direct summation for the same positions, masses, G and softening. The cost ratio is the number of direct leaf interactions plus accepted aggregate modules, divided by the full ordered source-target pair budget.

| θ | Maximum relative acceleration error | Source-evaluation cost ratio |
|---:|---:|---:|
| 0.00 | 7.52347×10⁻¹⁵ | 100.000% |
| 0.10 | 7.52347×10⁻¹⁵ | 100.000% |
| 0.15 | 7.52347×10⁻¹⁵ | 100.000% |
| 0.20 | 2.81063×10⁻⁶ | 99.9783% |
| 0.25 | 1.36367×10⁻⁴ | 95.8020% |
| 0.35 | 8.97892×10⁻⁴ | 74.8995% |
| 0.50 | 5.43864×10⁻³ | 57.1825% |
| 0.65 | 9.75042×10⁻³ | 39.5427% |
| 0.80 | 2.04379×10⁻² | 28.1954% |

At θ=0.10 and 0.15, no aggregate was accepted for this particular arrangement, so the tree reproduces the direct calculation up to summation-order roundoff and saves no source evaluations. As θ increases, work is non-increasing, while the maximum force error generally grows in this specific sweep. This table is a configuration-specific Pareto trace, not a universal error law.

The eight-step moving-body test now also measures angular momentum. Relative angular-momentum drift is normalized by the initial angular-momentum norm:

| Diagnostic | Dynamic tree, θ=0.50 | Direct reference |
|---|---:|---:|
| Relative angular-momentum drift | 4.14145×10⁻⁶ | 2.63039×10⁻¹⁵ |
| Normalized energy drift | 2.99813×10⁻⁹ | 2.65800×10⁻¹³ |
| Absolute linear-momentum drift | 3.01865×10⁻⁹ | 4.87149×10⁻¹⁸ |

This makes the trade-off clearer: a low instantaneous force error and small position discrepancy do not guarantee equally good conservation behaviour. The target-local monopole approximation is not pairwise mutual, so it can introduce net force and torque. The direct pairwise engine preserves the tested invariants to roundoff on this short run. Longer integrations and conservation-aware mutual tree schemes remain open work.

The expanded suite reports **5,391 passed checks**. Both workflows passed on the code revision:
- [Adaptive Gravity Lab run #52724723197](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/actions/runs/52724723197)
- [Matrixgame CI run #52724723190](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/actions/runs/52724723190)

The added regression prints the full theta/error/cost table and checks that theta=0 is the direct reference and that source-evaluation counts do not increase with larger opening angles. This validation is still a deterministic MODEL comparison; the direct engine remains the reference and the tree is not yet a production replacement.


### 10.9 Mutual cell-cell Barnes–Hut prototype: conservation-aware aggregation

The target-local tree showed a measurable accuracy/cost trade-off but also significantly larger energy, linear-momentum and angular-momentum drift than direct summation. A second dynamic tree prototype, `MutualBarnesHutGravityEngine`, now tests a different approximation.

Instead of approximating each target independently, the mutual tree traverses disjoint pairs of spatial nodes. For a sufficiently distant pair A and B, it computes a monopole interaction between their total masses and centres of mass:

[
\mathbf F_{A\leftarrow B}
=G M_A M_B
\frac{\mathbf R_B-\mathbf R_A}
{(|\mathbf R_B-\mathbf R_A|^2+\epsilon^2)^{3/2}},
\qquad
\mathbf F_{B\leftarrow A}=-\mathbf F_{A\leftarrow B}.
]

The corresponding acceleration is distributed uniformly to the bodies within each accepted module. Exact interactions are retained between nearby leaf bodies. The pair force is equal and opposite, and its line of action passes through the two centres of mass. This construction therefore preserves total force and torque for each accepted module pair, up to floating-point accumulation error. It remains a monopole approximation and does not include tidal or higher multipole terms.

#### Seed-42 depth-3 test at 1,728 bodies

With G=1, softening 0.01 and θ=0.50:
- maximum relative acceleration error against direct summation: 5.27214%;
- accepted aggregate cell pairs: 82,983;
- interaction-count ratio (direct leaf-pair interactions plus accepted cell-pair interactions, divided by the direct unordered-pair budget): 59.5648%;
- normalized net-force residual: 9.68363×10⁻¹⁷;
- normalized net-torque residual: 1.18833×10⁻¹⁷.

The interaction-count ratio is a **kernel interaction proxy**, not a wall-clock speedup. Applying an accepted module-pair acceleration to all descendant bodies still requires visiting those bodies; no runtime performance claim is made from this counter.

#### One-step conservation test

A rotating 1,728-body seed-42 state was advanced by one velocity-Verlet step at θ=0.50:
- relative angular-momentum drift: 1.71359×10⁻¹⁵;
- absolute linear-momentum drift: 5.77668×10⁻¹⁸;
- normalized energy drift: 4.56040×10⁻¹³.

The angular- and linear-momentum result is consistent with the mutual equal-and-opposite force construction. Energy remains a numerical diagnostic; the result is one step, not a long-term stability guarantee.

#### What this means relative to target-local Barnes–Hut

The mutual method traded higher instantaneous force error in this one configuration (5.27% vs 0.54% for target-local θ=0.50) for near-roundoff force/torque balance in the instantaneous calculation and near-roundoff momentum/angular-momentum drift over one step. The two methods are not interchangeable. The correct choice depends on the accuracy requirement, conservation requirement, timestep and full-trajectory behaviour.

The updated suite reports **7,127 passed checks**. Both CI workflows passed:
- [Adaptive Gravity Lab run #52725282961](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/actions/runs/52725282961)
- [Repository-wide Matrixgame CI run #52725282934](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/actions/runs/52725282934)

**Open gates:** measure θ=0.25 and θ=0.50 Pareto points for the mutual engine, run longer trajectories and multiple seeds, track energy and angular momentum over many steps, compare actual wall-clock costs after optimizing acceleration distribution, and keep direct summation as the correctness reference. The mutual tree is an isolated prototype; it is not connected to the UI and does not replace the target-local engine.


### 10.10 Mutual-tree multi-seed sweep and longer conservation run

The mutual cell-cell tree was extended beyond the initial seed-42 comparison. Three depth-3 / 1,728-body models (seeds 7, 42 and 2026) were compared with direct summation at θ=0.25 and θ=0.50.

| Seed | θ | Maximum relative acceleration error | Pair-interaction count ratio | Normalized total-force residual | Normalized total-torque residual |
|---:|---:|---:|---:|---:|---:|
| 7 | 0.25 | 0.306635% | 96.7156% | 1.31240×10⁻¹⁶ | 4.96579×10⁻¹⁷ |
| 7 | 0.50 | 3.23774% | 58.5310% | 1.88071×10⁻¹⁶ | 1.79621×10⁻¹⁷ |
| 42 | 0.25 | 0.384679% | 97.2041% | 1.22426×10⁻¹⁶ | 3.08159×10⁻¹⁷ |
| 42 | 0.50 | 5.27214% | 59.5648% | 9.68363×10⁻¹⁷ | 1.18833×10⁻¹⁷ |
| 2026 | 0.25 | 0.338075% | 97.5817% | 1.07149×10⁻¹⁶ | 6.33976×10⁻¹⁷ |
| 2026 | 0.50 | 3.29206% | 66.8099% | 1.78338×10⁻¹⁶ | 3.82003×10⁻¹⁷ |

The mutual tree's aggregate pair forces kept total force and torque residuals near floating-point roundoff across these six cases. At θ=0.50, the force approximation error ranged from 3.24% to 5.27%; the pair-interaction count proxy ranged from 58.5% to 66.8% of the direct unordered-pair budget. At θ=0.25, the errors were below 0.39%, but the interaction-count proxy remained around 97%. These are deterministic model outcomes for three seeds and one depth, not universal bounds.

A separate longer conservation run used the seed-42 depth-2 model (144 bodies), θ=0.50, Δt=10⁻⁴ and 128 Velocity-Verlet steps:
- relative angular-momentum drift: 4.23959×10⁻¹⁶;
- absolute linear-momentum drift: 8.09643×10⁻¹⁹;
- normalized energy drift: 9.02652×10⁻¹³;
- counted direct-leaf plus aggregate-cell interactions over both force evaluations: 2,635,776.

The longer run supports the expected momentum/torque balance of the mutual force construction for this tested case. It does not establish energy conservation for arbitrary tree topology changes, close encounters or long physical times. The interaction counter is still only a pair-kernel work proxy: the current implementation distributes accepted module accelerations by visiting their descendants, so this ratio must not be presented as a wall-clock speedup.

The dedicated Java workflow and repository-wide CI passed with **7,149 Gravity Lab checks**:
- [Adaptive Gravity Lab run #52725705571](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/actions/runs/52725705571)
- [Matrixgame CI run #52725705465](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/actions/runs/52725705465)

**Interpretation:** mutual aggregation now has more than a one-seed, one-step result. It preserves global force/torque to roundoff across three seed instances, and the 144-body longer run preserves linear and angular momentum to near roundoff across 128 steps. The remaining major questions are energy behaviour under topology changes, broader close encounters, larger depths, and actual wall-clock/memory cost after acceleration distribution is optimized.


### 10.11 One-pass propagation of accepted module accelerations

The initial mutual tree prototype distributed each accepted aggregate cell-pair acceleration immediately by recursively visiting every body in both modules. This preserved the force/torque construction, but repeated accepted pairs could revisit the same descendants many times.

The implementation now accumulates the accepted acceleration contribution on each node during the mutual traversal, then performs one top-down propagation pass after all cell pairs are processed. Each node receives the sum of its inherited acceleration and local accumulated acceleration; leaves receive the resulting total once. Direct near-field leaf-pair forces remain applied directly and equally/oppositely.

This changes the distribution cost from repeated descendant walks per accepted cell pair to one traversal of the hierarchy after the pair calculation. The mathematical force contributions are unchanged; only the accumulation/propagation strategy changes. The implementation and all tests pass on code commit `5d8ec5c76e1221cb1930363363e678baa281bc78`.

The updated force/torque residuals in the multi-seed test are:
- Seed 7, θ=.25 / .50: force 1.31240e-16 / 1.88071e-16; torque 4.96579e-17 / 1.79621e-17.
- Seed 42, θ=.25 / .50: force 1.22426e-16 / 9.68363e-17; torque 3.08159e-17 / 1.18833e-17.
- Seed 2026, θ=.25 / .50: force 1.07149e-16 / 1.78338e-16; torque 6.33976e-17 / 3.82003e-17.

The 128-step, 144-body conservation result is unchanged to reported precision: angular momentum 4.23959e-16, linear momentum 8.09643e-19 and normalized energy 9.02652e-13.

CI after this refactor passed:
- [Adaptive Gravity Lab run #52726058876](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/actions/runs/52726058876)
- [Matrixgame CI run #52726058827](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/actions/runs/52726058827)

The suite still reports **7,149 passed checks**. This verifies numerical regression equivalence for the refactor; it does not yet quantify a wall-clock speed improvement. A runtime benchmark and allocation/profile analysis remain open.


### 10.12 First wall-clock probe after single-pass propagation

A diagnostic runtime probe was added to the CI self-test. It uses the seed-42 depth-3 hierarchy (1,728 bodies), G=1, softening 0.01 and θ=0.50. Each of the direct, target-local tree and mutual tree force evaluators is warmed up five times; then nine elapsed-time samples are measured and the median is reported.

Two independent GitHub Actions jobs on the same code revision produced:

| CI workflow | Direct median | Target-local tree median | Mutual tree median | Target-local / direct | Mutual / direct |
|---|---:|---:|---:|---:|---:|
| Dedicated Gravity Lab | 28.6809 ms | 31.8076 ms | 23.4372 ms | 1.1090 | 0.8172 |
| Repository-wide Matrixgame CI | 47.9380 ms | 57.0155 ms | 37.0950 ms | 1.1894 | 0.7738 |

In these two CI samples, the mutual tree's median was 18.3–22.6% lower than direct summation for this 1,728-body force evaluation, while target-local Barnes–Hut was 10.9–18.9% slower than direct. This is the first actual elapsed-time measurement in the experiment; it supports the single-pass propagation optimization as promising.

**Limitations:** GitHub-hosted runner load, CPU allocation, JVM compilation state and garbage collection affect short microbenchmarks. The two workflows do not establish a general speedup, especially for different seeds, sizes, masses, opening angles or full multi-step trajectories. The benchmark times only one force evaluation after warm-up; it is not an end-to-end integrator benchmark. The self-test reports medians and does not use a performance threshold as a pass criterion.

The benchmark-enabled suite reports **7,150 passed checks**. Both CI workflows passed:
- [Adaptive Gravity Lab run #52726440217](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/actions/runs/52726440217)
- [Matrixgame CI run #52726440186](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/actions/runs/52726440186)

Next performance gate: repeat across several seeds and body counts (including smaller systems where tree overhead may dominate), collect end-to-end trajectory timings and allocations, and compare at matched force error and conservation tolerances.


### 10.13 Hydrogenic orbital probability densities as provenance-labelled mass sources

A separate input class, `HydrogenicOrbitalMassSource`, now connects analytic one-electron quantum probability densities to the existing spatial-mass and gravity data path.

Supported reference states:
- hydrogenic 1s and 2s;
- all five real 3d angular shapes: d_z2, d_xz, d_yz, d_x2-y2 and d_xy.

The class uses hydrogenic Coulomb radial functions and normalized real spherical-harmonic angular factors. It computes the Born density `|psi|^2`, samples it on a cell-centred cubic grid, and assigns each occupied voxel a point mass `m_e * probability_voxel`. It reports captured probability, omitted tail, represented mass, centre of mass and second spatial moments. It deliberately does not renormalize away the probability outside the finite grid.

Constants use NIST CODATA 2022: `a0=5.29177210544e-11 m`, `m_e=9.1093837139e-31 kg`; the separate gravitational-field probe uses `G=6.67430e-11 m^3 kg^-1 s^-2`. Hydrogenic orbital functions follow the DePrince Lab one-electron Coulomb derivation: [The Hydrogen Atom](https://www.chem.fsu.edu/~deprince/tutorials/jupyter_notebooks/hydrogen/hydrogen.html). Constants source: [NIST CODATA 2022](https://tsapps.nist.gov/publication/get_pdf.cfm?pub_id=958143).

#### CI results and numerical diagnostics

The five-shape d-grid audit and supporting orbital tests passed on source head `8c45c993dc22cb27522ab3f9b688555dc35025ea`:
- [Adaptive Gravity Lab run #52728986921](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/actions/runs/52728986921)
- [Repository-wide Matrixgame CI run #52728986892](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/actions/runs/52728986892)
- **7,187 Gravity Lab checks passed.**

The radial Simpson integrals were 1.00000000000 for 1s, 2s and 3d. The main voxel grids produced:

| Orbital | Grid and half extent | Captured probability | Second moments (xx, yy, zz), a0² |
|---|---|---:|---:|
| 1s | 48³, 12 a0 | 0.997670575 | (1.002403, 1.002403, 1.002403) |
| 2s | 40³, 24 a0 | 0.991989301 | (14.114031, 14.114031, 14.114031) |
| 3d_z2 | 40³, 24 a0 | 0.998385009 | (29.803084, 29.803084, 65.364060) |

Additional 32³ d-state checks at half extent 24 a0:

| Orbital | Captured probability | Second moments (xx, yy, zz), a0² | Occupied / total voxels |
|---|---:|---:|---:|
| 3d_xz | 0.999533640 | (53.835354, 17.976768, 53.835354) | 32,768 / 32,768 |
| 3d_yz | 0.999533640 | (17.976768, 53.835354, 53.835354) | 32,768 / 32,768 |
| 3d_x2-y2 | 0.998380976 | (53.513536, 53.513536, 17.949993) | 31,232 / 32,768 |
| 3d_xy | 0.999533640 | (53.835354, 53.835354, 17.976768) | 32,768 / 32,768 |

The 40³ d_z2 grid had 63,949 occupied cells out of 64,000; exactly zero-valued nodal voxels are omitted. For 1s, the relative exterior monopole-field residual at 100 a0 was 8.28090e-12 along x and 8.28904e-12 along z. For 3d_z2, the exterior field magnitude ratio at 100 a0 was 1.0163051 (z-axis / x-axis), exposing the expected quadrupole anisotropy in this finite-grid source.

#### Evidence boundary

This is a **semi-classical expectation-source calculation**: a quantum-derived `|psi|^2` is used as input, and `m_e |psi|^2` is treated as an expected spatial mass density for a separate Newtonian multipole computation. It is not a classical orbit, not a literal claim that the electron is a diffuse material cloud, and not a theory of orbital formation.

The solver is a hydrogenic one-electron model in the infinite-nuclear-mass approximation. `Z=26` would be a one-electron hydrogen-like ion approximation, not neutral iron. It does not account for the 26-electron electronic structure, screening, exchange or correlation of neutral iron. Multi-electron iron density ingestion and a general quantum-chemistry volumetric-file adapter are still open tasks.

The grid moments are finite-volume quadrature results and depend on resolution and extent. The captured fraction and omitted tail are retained explicitly. The current tests establish formula normalization, node placement, moment symmetry, centre-of-mass behaviour and a separate gravitational-field calculation for these reference states; they do not establish an experimentally validated atom model or a new law of gravity.


### 10.14 Scalar Gaussian CUBE total-electron-density importer

A general-purpose, explicitly unit-labelled density input path is now available in `GaussianCubeElectronDensitySource.java`. It reads a deliberately limited scalar CUBE subset and maps each integrated voxel contribution to a mass-source point:
[
\Delta m_i = m_e\,\rho_e(\mathbf r_i)\,\Delta V_i\,w_i,
]
where `rho_e` is electron number density, `ΔV` is the parallelepiped cell volume from the scalar triple product of the three grid vectors, and `w_i` is the tensor-product trapezoid weight at grid boundaries.

**Unit policy:** the caller must explicitly supply the length unit (Bohr, Ångström or metre) and density unit (electrons/Bohr³, electrons/Å³ or electrons/m³). The parser never guesses them from comments or from axis-count signs. This is intentional because CUBE producers differ in how they use count signs for length conventions. The code uses the absolute value of each axis count solely as the grid dimension. Gaussian's CUBE documentation describes the grid header, atom records, scalar density fields and axis ordering; OVITO also documents supported CUBE reader variants:
- [Gaussian — CUBE format and cubegen documentation](https://gaussian.com/cubegen/)
- [OVITO — Gaussian Cube file format](https://www.ovito.org/docs/current/reference/file_formats/input/gaussian_cube.html)

**Supported scope:** positive atom count; one scalar total-electron-density channel; optional scalar `NVAL=1` in the accepted header form; regular 3D grid with non-orthogonal axis vectors; atom coordinates; finite non-negative density. Materially negative values, negative atom count / multi-orbital datasets, multi-channel `NVAL>1`, truncated/extra scalar values, invalid volume and grids beyond the configured 2,000,000-point safety limit are rejected. Tiny negative round-off values up to the documented relative threshold are clamped to zero and counted. This importer does not accept signed difference-density data as total electron density, nor orbital wavefunction amplitudes or electrostatic potentials.

The grid scalar order is interpreted with the z index varying fastest, then y, then x. Grid values are integrated with 3D tensor-product trapezoid weights. This numerical integration convention is explicit; CUBE producers and scientific workflows can differ, so imported data still needs an electron-count validation against the expected number of electrons. The parser supports an optional expected-electron-count and relative-tolerance check.

#### Synthetic validation

The CI adds synthetic files with analytically known integrals:
- A (2\times2\times2) Bohr grid with constant density 1 electron/Bohr³ integrates to exactly 1 electron, produces 8 mass-source points, and maps to the NIST electron mass (9.10938371390\times10^{-31}\,\mathrm{kg}).
- A sheared Ångström grid has one negative and two positive axis counts. With explicit Å units it integrates to exactly 1 electron; the determinant cell volume and centre of mass match the analytical sheared-cell values.
- A corner-only density fixture verifies the x/y/z flattening order by placing its only non-zero value at the final grid corner.
- Negative atom count, multi-channel data, negative difference density, extra scalar data and truncated scalar data are each rejected.

The full suite reports **7,202 passed Gravity Lab checks**. Both workflows passed on code head `f36ba84268b328f76f19096f3d11c525d0c18b69`:
- [Adaptive Gravity Lab run #52731127319](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/actions/runs/52731127319)
- [Repository-wide Matrixgame CI run #52731127311](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/actions/runs/52731127311)

**Physical / numerical boundary:** the imported source is a spatial electron *number-density* dataset, converted to expected electron-mass contributions for a separate Newtonian multipole or field calculation. This does not derive the electronic density, establish the correctness of the quantum-chemistry calculation that produced it, or turn Newtonian gravity into the mechanism of atomic binding. Provenance (program, method, basis, charge/spin state, geometry, density type, units and expected electron count) must be retained by the calling data pipeline. The CUBE file alone does not guarantee that a grid is a neutral-iron ground-state density.

**Next validation:** use a real independently validated CUBE dataset; check integrated electron count, grid convergence, origin/rotation invariance, density units and multipole convergence. Only then compare geometric mass modules against the same source distribution.


### 10.15 Orbital voxel-grid convergence: resolution versus spatial extent

The first convergence attempt compared 3d moments from progressively finer grids against full-space analytic moments while holding the finite box fixed. That monotonicity criterion failed, and the failure revealed a real numerical distinction: increasing voxel resolution removes quadrature error, but it does not restore probability mass omitted outside the fixed box. Second moments are especially sensitive to the omitted radial tail because distant probability is weighted by (r^2).

The test was therefore split into two independently interpretable sweeps.

#### A. Resolution convergence at fixed box

For 1s, the half extent stays fixed at 12 a0 and the cubic resolution increases. The exact full-space second moment is 1 a0²:

| Resolution | Captured probability | Mxx (a0²) | Relative error vs 1 |
|---:|---:|---:|---:|
| 24³ | 0.968825809 | 1.035119928 | 3.51199% |
| 32³ | 0.989067995 | 1.011706581 | 1.17066% |
| 48³ | 0.997670575 | 1.002402543 | 0.240254% |
| 64³ | 0.999242777 | 1.000770519 | 0.0770519% |

For 3d_z2, the half extent remains 24 a0. Lower resolutions are compared with the n=64 grid moment reference within that same finite box:

| Resolution | Captured probability | Mxx (a0²) | Mzz (a0²) | Moment distance to n=64 reference |
|---:|---:|---:|---:|---:|
| 16³ | 0.995397720 | 29.903204064 | 65.610125016 | 0.269241 |
| 20³ | 0.997805961 | 29.827164404 | 65.424042232 | 0.0682240 |
| 28³ | 0.998356995 | 29.806325033 | 65.372837122 | 0.0129498 |
| 40³ | 0.998385009 | 29.803084439 | 65.364060423 | 0.00359520 |

This is the appropriate comparison for discretization error at constant domain extent. The 64³ reference remains itself a finite-box approximation.

#### B. Joint box-extent and resolution convergence at nearly fixed voxel spacing

For 3d_z2 the half extent and resolution are increased together, maintaining a voxel spacing of 2/3 a0. The full-space analytic second moments are Mxx=Myy=30 a0² and Mzz=66 a0²:

| Resolution | Half extent | Captured probability | Mxx (a0²) | Mzz (a0²) | Relative errors (xx, zz) |
|---:|---:|---:|---:|---:|---:|
| 48³ | 16 a0 | 0.947455186 | 26.948840935 | 56.954743528 | (10.1705%, 13.7049%) |
| 72³ | 24 a0 | 0.998373926 | 29.801804653 | 65.360216559 | (0.660651%, 0.969369%) |
| 96³ | 32 a0 | 0.999969392 | 29.993585932 | 65.978286948 | (0.0213802%, 0.0328986%) |

The data show why finite extent must be tracked separately from resolution: the omitted tail biases the moments even if each grid is internally well sampled. Enlarging the spatial domain while keeping the voxel spacing nearly constant recovers the missing tail and moves both the captured probability and second moments toward their full-space values.

#### CI

Both workflows passed on source commit `4c306d4b6055ca5aff4f580a13cfe56275b4c440`, with **7,231 Gravity Lab checks**:
- [Adaptive Gravity Lab run #52732245626](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/actions/runs/52732245626)
- [Repository-wide Matrixgame CI run #52732245617](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/actions/runs/52732245617)

The test implementation is in `GravityLab51SelfTest.testHydrogenicGridResolutionConvergence`. These are analytic hydrogenic MODEL references and voxel integration experiments, not an external real-iron density validation.


### 10.16 Common-objective comparison of 6 / 8 / 12 / 27 / 51 point geometries

A new deterministic audit compares five candidate point sets under one shared exterior-field objective:
- 6 axial directions;
- 8 cube corners;
- 12 icosahedral directions;
- 27 points on a 3 × 3 × 3 grid;
- the existing 51-point set (27-point inner grid plus 24 signed permutations of (2,1,0)).

**Normalization and sampling:** every point set is scaled to the same unit outer support radius, assigned equal point weights summing to one MODEL mass unit, and centred at its centre of mass. For each candidate, exterior acceleration is computed by direct point-source summation and compared with the monopole field of the same total mass at the same centre. The probe radii are r/R = 1.5, 2, 3 and 5. At each radius, 256 deterministic Fibonacci-sphere directions are sampled in six deterministic rigid orientations (1,536 probes per radius and candidate). RMS and maximum vector-field errors are reported relative to the monopole field magnitude.

**CI evidence:** Java 11 compilation and the full Gravity Lab suite passed on head `c76a43bca33590c3c2f5bf19a880fc4ac2ec365c`:
- [Adaptive Gravity Lab run #52734721424](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/actions/runs/52734721424)
- [Repository-wide Matrixgame CI run #52734721375](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/actions/runs/52734721375)
- **7,293 Gravity Lab checks passed.**

| Candidate | N | Fourth-moment ratio | RMS error r/R=1.5 | RMS error r/R=2 | RMS error r/R=3 | RMS error r/R=5 |
|---|---:|---:|---:|---:|---:|---:|
| 6 axial | 6 | infinity (mixed moment 0) | 35.8589% | 10.8082% | 2.11276% | 0.273340% |
| 8 cube corners | 8 | 1.0 | 27.2212% | 7.58287% | 1.42413% | 0.182492% |
| 12 icosahedral | 12 | 3.0 | 15.6379% | 2.74513% | 0.240746% | **0.0112319%** |
| 27 grid core | 27 | 1.5 | 8.12237% | 2.42176% | 0.470401% | 0.0607577% |
| 51 grid + shell | 51 | 3.5 | **3.26494%** | **0.698045%** | **0.115086%** | 0.0142471% |

All five candidates have centre-of-mass residual below 3.3 × 10⁻¹⁷ in the generated point coordinates and normalized second-moment isotropy residual below 1.4 × 10⁻¹⁶. Thus all five pass the second-moment isotropy check, but their higher moments and exterior field errors differ markedly.

The result is scale-dependent:
- The 51-point set has the lowest tested RMS field error at r/R = 1.5, 2 and 3.
- The 12-point icosahedral shell has the lowest tested RMS field error at r/R = 5.
- The icosahedral shell's fourth-moment ratio is 3 (isotropic at fourth order); the 51-point set's is 3.5. The icosahedral sixth-moment ratio is 7.236068, so it is still anisotropic at sixth order.

**Interpretation:** second-moment isotropy is not sufficient to predict the best field approximation at every distance. The 51-point composite performs best over the nearer tested exterior region, while the 12-point icosahedral shell wins at the farthest tested radius. This is not a universal optimum: it is a finite point-set comparison for equal masses, one support-radius convention, six orientations and the stated probe grid. It does not show that an atom, proton, iron nucleus, or astronomical structure has any of these geometries. The next comparison should apply the same compression and error objective to a converged, independently sourced volumetric electron-density distribution and then test orientation-averaged multipole residuals.
