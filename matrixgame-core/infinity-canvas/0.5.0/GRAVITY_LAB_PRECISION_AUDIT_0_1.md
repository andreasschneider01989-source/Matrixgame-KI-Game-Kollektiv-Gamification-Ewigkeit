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

## 8. Sources and provenance

1. NIST, CODATA 2022 proton/electron mass ratio: https://physics.nist.gov/cgi-bin/cuu/Value?mpsme%7Csearch_for=ratio
2. NIST, CODATA 2022 fundamental constants table: https://physics.nist.gov/cuu/pdf/all.pdf
3. NIST, CODATA version history (2022 values are the latest available in this database): https://physics.nist.gov/cuu/Reference/versioncon.html
4. Numerical and geometry source: `src/de/matrixgame/gravity/GravityLab51Scenario.java`.
5. Executable audit: `src/de/matrixgame/gravity/GravityLab51GeometryAudit.java`.
6. Regression tests: `src/test/de/matrixgame/gravity/GravityLab51SelfTest.java`.

**Bottom line:** we found a precisely defined second-order symmetry and also measured its fourth-order limitation. That makes the model more informative, not less promising: we now know exactly which symmetry claim the current geometry supports, and which claim still needs a different construction or physical justification.
