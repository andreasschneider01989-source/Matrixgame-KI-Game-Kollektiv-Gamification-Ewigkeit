# Mass, 3D symmetry and gravity — cross-domain research bridge

**Date:** 2026-12-30  
**Status:** RESEARCH DESIGN / mixed FACT and HYPOTHESIS

## 1. Research question

Can a recursively aggregated 3D mass representation provide a useful common geometric language for measured mass distributions, Newtonian N-body dynamics, atomic and molecular mass distributions derived from quantum probability densities, and material structures across gas, liquid and solid phases?

The testable claim is not that all these systems obey one identical microscopic mechanism. It is that a common **data and geometry layer** may represent spatial distributions while each domain retains its correct governing equations.

## 2. Established physical reference values

The CODATA 2022 recommended values include:
- Newtonian gravitational constant: G = 6.67430(15) × 10^-11 m^3 kg^-1 s^-2;
- electron mass: m_e = 9.1093837139(28) × 10^-31 kg;
- proton mass: m_p = 1.67262192595(52) × 10^-27 kg;
- proton/electron mass ratio: m_p/m_e = 1836.152673426(32).

Source: NIST, CODATA 2022, [recommended physical constants](https://tsapps.nist.gov/publication/get_pdf.cfm?pub_id=958143).

**Consequence:** the electron is not one sixth of a proton in mass. The measured proton/electron ratio is about 1,836.15. Any proposed 1/6, 1/8, 1/27, or other base-count relationship must be specified as a separate geometric or model hypothesis; it must not be presented as a measured electron–proton mass identity.

For iron, NIST lists atomic number 26 and the naturally occurring isotopes. The current NIST isotopic-composition table gives the mass of neutral 56Fe as 55.93493633 u and its natural abundance as 0.91754 (about 91.754%). NIST's atomic-data table lists the neutral iron ground-state configuration as ... 3d6 4s2.

Sources:
- [NIST Atomic Weights and Isotopic Compositions — Iron](https://physics.nist.gov/cgi-bin/Compositions/stand_alone.pl?ascii=ascii&ele=Fe)
- [NIST Atomic Data for Iron](https://physics.nist.gov/PhysRefData/Handbook/Tables/irontable1.htm)

The integer mass number 56 is divisible by 8 (56 = 7 × 8). That arithmetic fact does **not** make the measured atomic mass an exact multiple of eight proton masses: the nucleus contains both protons and neutrons, and measured atomic masses include electron masses and nuclear binding-energy mass defects. The number 27 can also be generated as a 3 × 3 × 3 lattice count, but that geometric construction is not evidence that an atom or nucleus has 27 equivalent mass sites.

## 3. Keep the physics layers distinct

### Layer A — geometric mass modules (MODEL)

A module stores total mass M, centre of mass R_cm, bounding radius, second- and higher-order spatial moments, optional radial density bins, and provenance for every input mass. A parent may replace children for sufficiently distant field queries only when the error is bounded. Parent mass and centre of mass are exact aggregates; higher multipoles quantify approximation error.

### Layer B — Newtonian gravity (CLASSICAL MODEL)

For point masses:

F_ij = G m_i m_j (r_j - r_i) / |r_j - r_i|^3.

G must remain an explicit, versioned parameter. G = 1 is a dimensionless simulation convention. A claim in SI units requires an explicit unit mapping and CODATA-compatible G; a numerically successful dimensionless run is not, by itself, a physical prediction.

The current direct GravityEngine remains the reference. The Barnes–Hut engine is an approximate acceleration evaluator whose target-local monopole interactions are not pairwise mutual, so exact momentum conservation is not guaranteed.

### Layer C — quantum orbitals (QUANTUM INPUT DATA, not Newtonian orbits)

In ordinary non-relativistic quantum mechanics, an orbital wavefunction ψ gives a position probability density |ψ(r)|². For a normalized one-electron state, integrating this density over space gives one. It is not a classical trajectory and does not mean an electron is a tiny planet travelling along the drawn orbital boundary.

For central-field atomic orbitals:
- s orbitals have angular momentum quantum number l = 0 and spherical angular dependence;
- d orbitals have l = 2 and non-spherical angular structure;
- radial nodes depend on the quantum numbers (n - l - 1 for the standard hydrogenic orbital classification).

A geometry bridge can sample or integrate |ψ|² into spatial probability weights. If the modelling question is the gravitational field of an atom's expected electron distribution, the corresponding electron mass-density expectation is m_e |ψ|². This is a gravitational source-data calculation, not an explanation of why the orbital exists.

The orbital itself must be obtained from the appropriate quantum model (for many-electron iron, not merely a hydrogen-like point-mass approximation). Electron–nucleus and electron–electron electromagnetic interactions dominate atomic structure; Newtonian gravity is far too weak to produce ordinary atomic orbitals. Do not use the gravity-only engine to derive or validate atomic orbital shapes.

Reference for orbital quantum numbers and nodes: [University of Calgary Chemistry Textbook — Understanding Quantum Theory of Electrons in Atoms](https://chem-textbook.ucalgary.ca/version2/chapter-6-main/development-of-quantum-theory/understanding-quantum-theory-of-electrons-in-atoms/).

### Layer D — materials and phases (MEASURED INPUTS + DOMAIN MODELS)

Gas, liquid and solid are thermodynamic phases, not three universal fractal templates. Their measured density fields, pair-correlation functions, crystal structures, molecular configurations and phase-dependent fluctuations can be represented as inputs to the geometry layer. Whether any selected observable follows a power law or fractal scaling is an empirical question for each material, scale range and state.

## 4. Geometry candidates to compare — not preselected winners

Candidate directional or core structures include:
- 6 axial directions: ±x, ±y, ±z;
- 8 cube corners;
- a 27-site 3 × 3 × 3 core;
- the 12 directions of an icosahedral shell;
- the current 51-point construction: 27 grid points plus 24 signed permutations of (2, 1, 0);
- the six dynamic satellites, arranged in opposite pairs in the three coordinate planes.

The existing 51-point set is isotropic at second moment but has a fourth-moment anisotropy. The normalized 12-direction icosahedral shell is isotropic through fourth moments but has a sixth-order anisotropy. Neither fact proves a universal optimum.

Define “optimal” by an explicit objective and constraints, for example:
1. centroid and centre-of-mass residual;
2. second- and fourth-moment isotropy residual;
3. external-field multipole error versus distance;
4. mass conservation and parent-child aggregation error;
5. dynamic energy, linear-momentum and angular-momentum drift;
6. computational cost at matched error;
7. robustness across seeds, orientations and mass distributions.

Compare all candidate geometries against the same objective. Preserve the six-satellite arrangement as one dynamical test configuration, not as a presumed atomic or universal structure.

## 5. Infinite refinement and numerical precision

A recursive mathematical construction can be defined for arbitrary depth. A running Java simulation using IEEE-754 double values is nevertheless finite in precision and dynamic range; it does not represent an actually infinite number of subdivisions or infinitely small physical structures. The correct claim is: **finite numerical approximations can explore deeper levels of a specified recursive model, within explicitly measured precision and resolution limits.**

Every run should record recursion depth and leaf count, smallest represented length and mass, floating-point underflow/overflow or loss-of-significance warnings, mass and centre-of-mass residuals, and uncertainty introduced by truncation and force approximation.

## 6. Falsifiable experiment sequence

### Gate 1 — dynamic Newtonian validation
- Multi-seed and multi-depth comparison against direct summation.
- Close-encounter tests with explicit softening sweeps.
- Long-duration energy, linear-momentum and angular-momentum diagnostics.
- Matched-error / matched-cost Pareto curves for opening angle theta.
- Direct summation remains the reference at every gate.

### Gate 2 — geometry optimisation
- Rotate each candidate structure through multiple orientations.
- Compare moment tensors and external gravitational multipoles.
- Test independent per-leaf mass draws as well as symmetry-preserving shell-level weights.
- Report when stochastic mass assignment breaks the intended centre of mass or symmetry; do not silently re-centre unless the operation is recorded.

### Gate 3 — measured atomic inputs
- Import verified isotope masses and nuclear composition as mass-ledger records.
- Import orbital probability-density grids or analytic wavefunctions with their quantum-model provenance.
- Integrate each density numerically and test normalization, nodes, radial moments and angular symmetry.
- Convert an explicitly chosen expectation density into a mass-density source only for a separately labelled gravity calculation.
- Compare its gravitational field with the field of a point mass at the same centre of mass; report the multipole residual as a function of distance.
- Keep the electromagnetic / quantum orbital calculation separate and do not claim that gravity predicts the orbital.

### Gate 4 — material and phase datasets

Only after a data source is selected, compare model density profiles to experimentally measured structures or correlation functions across a stated range of scales. Estimate any power-law exponent with fit interval, residuals, confidence interval, independent samples and sensitivity to binning.

## 7. Current implementation state and next code action

Current branch: feat/adaptive-gravity-51-core-six-satellite-2026-12-30  
Current pull request: [Draft PR #349](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/pull/349)  
Tracking issue: [Issue #350](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/issues/350)

Already implemented:
- 51-point geometry audit and six-satellite dynamical setup;
- recursive 12-ary icosahedral mass hierarchy and density profiles;
- static module-tree field evaluator;
- dynamic Barnes–Hut octree, with theta = 0 matching direct summation;
- initial one-seed dynamic force and short-trajectory benchmarks.

This revision adds:
- a three-seed, depth-3 Barnes–Hut comparison at theta = 0.25 and 0.50;
- a softened close-pair encounter test with distant masses and a finite-step check.

These are CI-gated experiments. Their numerical results must be recorded only after the actual workflow passes. No new physical law, universal fractal structure, optimal particle count, or atomic mechanism is claimed.
