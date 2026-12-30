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


## 8. First implemented quantum-to-mass data bridge (30 Dec 2026)

New source file:
`matrixgame-core/infinity-canvas/0.5.0/src/de/matrixgame/gravity/HydrogenicOrbitalMassSource.java`

This is the first executable bridge from a quantum-derived probability density to a finite spatial mass source. It implements normalized hydrogenic one-electron Coulomb orbitals, using the infinite-nuclear-mass approximation (μ ≈ m_e):
- 1s and 2s radial states;
- all five real 3d angular shapes: d_z2, d_xz, d_yz, d_x2-y2 and d_xy;
- analytic radial functions and normalized real spherical-harmonic angular factors;
- Born density `|psi(r)|^2`;
- finite cell-centred cubic voxelization;
- voxel mass `m_e * probability_in_voxel`, so the mass source represents the *expectation density* of a one-electron state;
- explicit captured probability and omitted tail, without silent renormalization;
- centre of mass and second spatial moments in Bohr-radius units;
- immutable `MassPoint` sources that can be passed to the existing direct and tree gravity evaluators.

The model uses CODATA 2022 values:
- Bohr radius `a0 = 5.29177210544e-11 m`;
- electron mass `m_e = 9.1093837139e-31 kg`;
- Newtonian constant `G = 6.67430e-11 m^3 kg^-1 s^-2` for the separate SI gravitational-field tests.

The hydrogenic radial functions and the separation `psi(r,theta,phi) = R(r) Y_lm(theta,phi)` follow the DePrince Lab hydrogen-atom tutorial. The source tutorial explicitly solves a one-electron nucleus-plus-electron Coulomb problem and derives the radial / angular separation; it is not a many-electron iron model:
- [DePrince Lab — The Hydrogen Atom](https://www.chem.fsu.edu/~deprince/tutorials/jupyter_notebooks/hydrogen/hydrogen.html)
- [NIST — CODATA recommended values (2022)](https://tsapps.nist.gov/publication/get_pdf.cfm?pub_id=958143)

### Reproducible CI results

The orbital tests run in the full Java 11 Gravity Lab self-test suite. On code head `8c45c993dc22cb27522ab3f9b688555dc35025ea`, the dedicated Gravity Lab and full Matrixgame CI both passed, reporting **7,187 checks**:
- [Dedicated Gravity Lab run #52728711198](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/actions/runs/52728711198)
- [Repository-wide Matrixgame CI run #52728710818](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/actions/runs/52728710818)

The deterministic test outputs include:

| Quantity | CI result |
|---|---:|
| 1s radial probability integral | 1.00000000000 |
| 2s radial probability integral | 1.00000000000 |
| 3d radial probability integral | 1.00000000000 |
| 1s voxel capture, 48^3 grid, half extent 12 a0 | 0.997670575 |
| 2s voxel capture, 40^3 grid, half extent 24 a0 | 0.991989301 |
| 3d_z2 voxel capture, 40^3 grid, half extent 24 a0 | 0.998385009 |
| 1s second moments (xx,yy,zz), a0^2 | (1.002403, 1.002403, 1.002403) |
| 2s second moments, a0^2 | (14.114031, 14.114031, 14.114031) |
| 3d_z2 second moments, a0^2 | (29.803084, 29.803084, 65.364060) |
| 1s exterior field monopole residual at 100 a0 | 8.28e-12 (x); 8.29e-12 (z) |
| 3d_z2 exterior field magnitude ratio, z-axis / x-axis at 100 a0 | 1.0163051 |

The later five-shape d-orbital audit uses 32^3 grids at half extent 24 a0:

| Orbital | Captured probability | Second moments (xx,yy,zz), a0^2 | Occupied voxels |
|---|---:|---:|---:|
| 3d_xz | 0.999533640 | (53.835354, 17.976768, 53.835354) | 32,768 / 32,768 |
| 3d_yz | 0.999533640 | (17.976768, 53.835354, 53.835354) | 32,768 / 32,768 |
| 3d_x2-y2 | 0.998380976 | (53.513536, 53.513536, 17.949993) | 31,232 / 32,768 |
| 3d_xy | 0.999533640 | (53.835354, 53.835354, 17.976768) | 32,768 / 32,768 |

The 3d_z2 grid is 40^3 and occupies 63,949 / 64,000 voxel cells; exactly zero-density node voxels are omitted, not converted into artificial positive masses.

The latest code run for the five-shape diagnostics is recorded under [Gravity Lab run #52728986921](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/actions/runs/52728986921) and [Matrixgame CI run #52728986892](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/actions/runs/52728986892). It reports 7,187 passed checks.

### Physical interpretation and hard limits

This bridge is a **semi-classical expectation-source model**: it takes a quantum-mechanically calculated `|psi|^2` as input and uses `m_e |psi|^2` as a spatial expectation mass density for a separate Newtonian field calculation. That is not a claim that the electron is literally a classical cloud of little masses, nor that Newtonian gravity causes, stabilizes or predicts the orbital.

The model explicitly approximates an infinitely heavy nucleus and uses hydrogenic one-electron functions. Setting `Z=26` would describe a hydrogen-like one-electron ion at that nuclear charge in this simplified model, **not neutral iron**. Neutral iron has multiple interacting electrons, shielding, exchange and correlation. A reliable iron source needs a suitable multi-electron quantum-chemistry or atomic-structure calculation with its basis, method, charge state, spin and provenance recorded. The next domain input must therefore be an externally validated electronic density grid, not a relabelled hydrogenic 3d orbital.

The source is a finite voxel quadrature. Its captured probability depends on grid extent and resolution; the omitted tail is reported. Grid refinement, angular orientation tests and convergence of multipole moments remain part of the validation. The gravitational output is extremely weak at atomic scales and is being used here to test mathematical mass-distribution and multipole handling, not to explain atomic binding.

**Implementation status:** the hydrogenic source bridge is implemented and CI-tested. Multi-electron neutral-iron density import, general Gaussian-cube ingestion, nuclear mass integration and any empirical claim of improved physical prediction remain unimplemented.


## 9. Generic volumetric electron-density input: scalar Gaussian CUBE subset

New implementation:
`matrixgame-core/infinity-canvas/0.5.0/src/de/matrixgame/gravity/GaussianCubeElectronDensitySource.java`

The importer accepts a restricted scalar CUBE representation of total electron number density. It converts each integrated grid contribution to an expected electron-mass source:
[
\Delta m_i = m_e\,\rho_e(\mathbf r_i)\,\Delta V_i\,w_i.
]

The cell volume uses the absolute scalar triple product of the three grid vectors, so sheared / non-orthogonal grid axes are supported. The caller must explicitly supply both the length unit (Bohr, Ångström or metre) and volumetric density unit (electrons/Bohr³, electrons/Å³ or electrons/m³). The axis-count signs are ignored for unit inference; absolute counts provide dimensions. CUBE producers differ in sign conventions, so no implicit unit guessing is performed.

The current subset supports positive atom count, one scalar total-electron-density channel, regular 3D grid, atom metadata and finite non-negative density. Multi-orbital datasets, multi-channel fields, negative difference densities, potentials and wavefunction amplitudes are intentionally rejected. Grid point values are integrated with 3D tensor-product trapezoid weights; expected integrated electron count can be supplied as an acceptance check. The flat scalar order uses z-fastest, then y, then x indexing.

Format references:
- [Gaussian CUBE / cubegen documentation](https://gaussian.com/cubegen/)
- [OVITO Gaussian Cube file format](https://www.ovito.org/docs/current/reference/file_formats/input/gaussian_cube.html)

Synthetic Java 11 CI cases verify:
- a constant 2×2×2 Bohr grid at 1 electron/Bohr³ integrates to exactly one electron and creates eight mass-source points with one electron mass in total;
- a sheared Ångström grid with mixed negative and positive axis-count signs integrates to one electron, and the cell determinant / COM are correct;
- a corner-only scalar fixture verifies z-fastest grid ordering;
- invalid negative atom count, NVAL>1, negative difference density, extra data and truncated data are rejected.

The full Gravity Lab suite reports 7,202 passed checks. Both workflows passed:
- [Adaptive Gravity Lab run #52731127319](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/actions/runs/52731127319)
- [Repository-wide Matrixgame CI run #52731127311](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/actions/runs/52731127311)

A crucial provenance boundary remains: importing a density grid does not validate the quantum-chemistry calculation that created it. The upstream source must retain software, method, basis, charge/spin, geometry, density type, units, and expected electron count. A CUBE file by itself does not prove that the field is a neutral-iron ground-state density. Newtonian gravity acts only on the imported expectation-mass field in this experiment; it does not derive or explain the orbital.

Next gates:
1. Import an independently validated real molecular or atomic CUBE density.
2. Check integrated electron count against the expected electron population and record any finite-grid tail.
3. Sweep grid spacing and extent; test translations and rotations.
4. Compare moments and external multipoles against direct voxel-source evaluation.
5. Apply the 6/8/12/27/51 geometric candidates to exactly the same measured source and objective.
6. Only after neutral-iron data provenance is verified, use an iron calculation; do not substitute a hydrogenic Z=26 state for neutral Fe.


## 10. Grid convergence and finite-domain error accounting

The analytic hydrogenic voxel source now has separate tests for discretization convergence and finite-domain truncation.

For 1s at fixed half extent 12 a0, the 24³ → 64³ resolution sweep reduced the relative error of the second moment Mxx from 3.51199% to 0.0770519%, while captured probability increased from 0.968825809 to 0.999242777.

For 3d_z2 at fixed half extent 24 a0, coarse-grid moments were compared with an n=64 grid reference over the same finite box. The combined Mxx/Mzz moment distance decreased from 0.269241 at 16³ to 0.00359520 at 40³.

A separate 3d_z2 extent sweep held voxel spacing at approximately 2/3 a0 while increasing both the box and resolution:
- 48³, half extent 16 a0: captured probability 0.947455186; moments Mxx=26.948840935, Mzz=56.954743528.
- 72³, half extent 24 a0: captured probability 0.998373926; moments Mxx=29.801804653, Mzz=65.360216559.
- 96³, half extent 32 a0: captured probability 0.999969392; moments Mxx=29.993585932, Mzz=65.978286948.

For the hydrogenic 3d_z2 full-space analytic reference, Mxx=Myy=30 a0² and Mzz=66 a0². The final expanded grid's relative errors were 0.0213802% and 0.0328986%, respectively.

These tests reveal an important numerical distinction: increasing resolution inside a fixed finite box reduces voxel quadrature error, but cannot recover the probability tail outside that box. Since second moments weight density by squared distance, finite-domain truncation can remain a material bias even after voxel-level quadrature is fine. Therefore every imported density should report both its resolution and physical extent, plus an integrated electron-count residual; a converged grid at fixed extent does not by itself establish convergence to the full-space density.


## 11. Common-objective geometry comparison — 6 / 8 / 12 / 27 / 51 points

The geometry candidates are now compared under one shared Newtonian exterior-field objective rather than selected only by visual symmetry or point count. Each point set is normalized to the same outer support radius, total mass = 1 MODEL unit, equal point masses, and its own centre of mass. Direct point-source fields are compared with the same-centre monopole at four exterior radii (1.5, 2, 3 and 5 support radii), using 256 Fibonacci-sphere probe directions in six deterministic object orientations.

The Java 11 CI comparison reports:
- At r/R = 1.5, 2 and 3, the 51-point set has the lowest RMS field error among the five candidates (3.26494%, 0.698045%, 0.115086%).
- At r/R = 5, the 12-point icosahedral shell has the lowest RMS error (0.0112319%), narrowly ahead of the 51-point set (0.0142471%).
- Fourth-moment ratios are 1 (8 corners), 1.5 (27 grid), 3 (12 icosahedron) and 3.5 (51 points); the six-axis set has zero xy mixed fourth moment, so the ratio is undefined/infinite.
- All five have centre-of-mass and second-moment isotropy residuals at numerical roundoff in this equal-weight construction.

This shows that a candidate's relative merit depends on the distance band and observable. The 51-point construction is a promising near-field exterior representation in this particular comparison; the icosahedral shell is better at the most distant tested radius. It would be premature to call either universally optimal. The test compares idealized equal point masses, not real atomic structure or an experimentally measured material.

CI evidence: [Gravity Lab run #52734721424](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/actions/runs/52734721424) and [repository-wide Matrixgame CI run #52734721375](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/actions/runs/52734721375); **7,293 Gravity Lab checks passed** on head `c76a43bca33590c3c2f5bf19a880fc4ac2ec365c`.

Next step: use a converged, provenance-labelled real multi-electron density grid as the common source distribution, compare 6/8/12/27/51 compression errors against its direct voxel field, and only then judge whether the geometric modules improve a domain-relevant prediction.


## 12. Neutral-iron density source route (scouted, not yet imported)

A first public source path has been identified. AtomDB is an open-source atomic/charged-species library with density properties. Its UHF/aug-cc-pVDZ dataset implementation constructs isolated atoms with PySCF UHF and evaluates total and spin/orbital density contributions on an atom-centred grid, but stores spherical averages. The AtomDB multiplicity table has a neutral Fe row with multiplicity 5. This is a useful radial baseline, not a fully anisotropic 3D d-orbital density.

For a three-dimensional grid, the official PySCF CUBE example writes density from the SCF density matrix using `cubegen.density`. An isolated neutral Fe run should explicitly test spin states, SCF convergence and basis/method sensitivity. A separate bulk-material path is available through the spin-polarized Fe calculation in the Questaal tutorial; the FHI-aims manual documents export of total density to CUBE, but neither page provides a ready-made measured Fe grid.

Sources:
- [AtomDB project](https://github.com/theochem/AtomDB) and [AtomDB project description](https://pypi.org/project/qc-AtomDB/).
- [AtomDB UHF/aug-cc-pVDZ dataset implementation](https://github.com/theochem/AtomDB/blob/master/atomdb/datasets/uhf_augccpvdz/run.py) and [Fe multiplicity table](https://github.com/theochem/AtomDB/blob/master/atomdb/data/multiplicities_table.csv).
- [PySCF CUBE density-export example](https://github.com/pyscf/pyscf/blob/master/examples/tools/05-cubegen.py).
- [Questaal spin-polarized Fe tutorial](https://www.questaal.org/tutorial/lmf/pdos/) and [FHI-aims CUBE total-density output manual](https://fhi-aims.org/uploads/manual/Ch3/S56.html).

Status: **source route scouted; no real Fe density has yet been imported or validated**. The full route, provenance checklist and physics limits are in `research/physics/2026-12-30-iron-density-source-scout.md`.

The next stage must preserve the difference between isolated neutral Fe and periodic bulk Fe, validate the total electron count (26 for neutral Fe), grid/box convergence, and density provenance before comparing geometric compression. Atomic electron density is generated by quantum mechanics and electromagnetic interactions; Newtonian gravity is used only for the separate field calculation on the resulting mass-density input.
