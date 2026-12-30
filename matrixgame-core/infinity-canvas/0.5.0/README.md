# Matrixgame Infinity Canvas 0.5.0

## Cosmic Motion / Reference Frame Lab

This is an additive continuation of 0.4.9. The original strategy simulation, Matrix Core integration, and zoomable Research Canvas remain intact. The new Cosmic Motion entry point centres the existing research graph on six source-linked reference-frame cards.

### Start

- **Research Canvas:** run `RunResearchCanvas.bat`; choose **COSMIC MOTION · Bezugssysteme** to frame the new sequence.
- **Game:** run `Run.bat`, then open the research view from the existing game UI.
- **Eclipse:** put all three Java sources in the same `ordner1` package and run `ResearchWorkspace.java` as a Java application.
- Requires JDK 8 or newer; no third-party library is needed.

Manual compile:

```bash
mkdir -p build
javac -encoding UTF-8 -d build MatrixgameInfinityCanvas.java ResearchWorkspace.java CosmicReferenceFrameModel.java
java -cp build ordner1.ResearchWorkspace
```

Headless verification:

```bash
java -cp build ordner1.MatrixgameInfinityCanvas --selftest
java -cp build ordner1.CosmicReferenceFrameModel
```

### Included frame chain

1. Local topocentric ENU observer frame.
2. Earth-fixed ITRS / ITRF.
3. Geocentric celestial GCRS.
4. Barycentric celestial BCRS, origin at the Solar System barycentre (SSB).
5. Galactocentric frame, origin at the Milky Way centre.
6. Operational CMB dipole-isotropy frame.

The view uses ordinary Infinity Canvas nodes and edges. Selecting a card shows its origin, axes, current data, units, provenance, uncertainties, and transformation caveats in the existing inspector.

### Numerical starting points

- Earth rotation: 0.4651 km/s at the equator. At the UNGEGN Darmstadt public city-reference latitude, the WGS84 surface model gives about 0.300 km/s eastward at assumed ellipsoidal height 0 m.
- Earth orbital speed: NASA gives 29.78 km/s mean, 29.29 km/s minimum and 30.29 km/s maximum. This is a mean heliocentric orbital speed, not an epoch-specific Earth barycentric velocity.
- Milky Way: the 2026 Gaia DR3 study reports mean local rotation 228 ± 4 km/s and circular velocity 234 ± 4 km/s at the Solar radius; it separately reports solar peculiar components (U,V,W) = (10.5, 14.5, 7.33) km/s.
- CMB: the PDG 2024 compilation gives Solar-System velocity relative to the CMB as 369.82 ± 0.11 km/s toward Galactic (l,b) = (264.021°, 48.253°).

These figures are not simply added. Coordinate origin, axes, epoch, convention, and uncertainty must match before vectors can be combined. The Java helper rejects vector addition when coordinate-frame identifiers or epochs differ.

### Transformations and next technical step

IERS gives the time-dependent ITRS-to-GCRS transformation as:

`[GCRS] = Q(t) R(t) W(t) [ITRS]`

Next integration:
- IERS Earth Orientation Parameters and the full Q/R/W transform;
- JPL Horizons epoch-specific Earth, Earth-Moon barycentre, Sun, and SSB state vectors;
- explicit Galactic-to-ICRS rotation and a declared Galactocentric origin convention;
- time-dependent vector composition in a common frame;
- continuous multi-scale 3D rendering with orbit paths, axes, arrows, uncertainty cones, and timeline.

The current version provides a typed catalogue, first source-backed values, hierarchy edges, inspector cards, and frame-compatibility tests. It does **not** yet claim to calculate a complete real-time six-frame trajectory or produce an ephemeris-grade 3D animation.

### Scientific labels

- **FACT / E1_SOURCE_LINKED:** published definitions or tabulated observations with a source attached.
- **MODEL:** computed local rotational speed under the stated WGS84 assumptions.
- **PLANNED:** transformations that need authoritative time series or ephemerides.
- **CMB frame:** operationally defined by CMB dipole isotropy; not an absolute rest frame.

See `COSMIC_REFERENCE_FRAME_LAB_V0_1.md` and `cosmic-reference-frame-data.json` for the source register and machine-readable data.


## Player Controls / RTS navigation

The 0.5.0 simulation controls extend the existing strategy canvas while preserving the Cosmic Motion research view.

- **WASD:** hold to steer the first selected unit owned by the active player through the existing movement integrator.
- **Arrow keys:** pan the camera.
- **Mouse wheel:** zoom around the cursor.
- **Middle mouse drag** or **Space + left drag:** pan the camera.
- **Left click:** select a unit/building; **left drag:** rectangle-select units; **Shift + drag:** add to the current selection.
- **Right click:** issue the existing move/attack order; in build mode place the selected building.
- **F:** focus on the first selected unit; **T:** toggle follow.
- **P:** pause; **+/-:** simulation speed; **1–4:** build Farm/Barracks/Labor/Tower; **Esc:** cancel build mode.

The direct WASD override applies only to the first selected friendly unit. It is temporary: previous RTS/build/harvest/combat orders remain stored and can resume after the keys are released. Diagonal input is normalized; acceleration, damping, movement-speed limits, boundaries and energy costs remain active.

See [CONTROL_SCHEME.md](CONTROL_SCHEME.md) for the full input contract. These Java Swing controls are local to this game version; they do not replace the reusable browser Input Action Map planned in issue #178.

Implementation details, equations, limits and open validation work: [GRAVITY_LAB_ADAPTIVE_0_2.md](GRAVITY_LAB_ADAPTIVE_0_2.md).

## Adaptive Gravity Lab 3D — Java / Infinity Canvas

The **Adaptive Gravity Lab 3D** is an additional Java Swing research view. It is launched from the game window with the button **Adaptive Gravity Lab 3D**, or directly with RunGravityLab.bat.

- Java performs all force and trajectory calculations. The canvas only projects the 3D state into XY, XZ or YZ views; zoom, pan and projection never mutate physical state.
- The Newtonian N-body engine uses pairwise equal-and-opposite forces and velocity-Verlet. An optional adaptive step-doubling controller compares one full step with two half steps, rejects inaccurate attempts, and reports accepted/rejected steps and an error estimate.
- A pair-timescale guard additionally limits the proposed step using both the dynamical timescale and relative-velocity crossing time.
- The initial scenario contains a central 1836 m_e monopole plus six dynamic satellites in three orthogonal orbital planes. The 51 module points are a geometric overlay; their gravity is not yet resolved as 51 independent masses. This avoids inventing an unverified binding force to hold a distributed core together.
- The default residual-split satellite preset distributes the difference 1836.152673426 − 1836 equally across six markers. This matches the chosen numerical total by construction; it is **not** evidence that the proton contains six such physical satellites. The alternative 1 m_e per satellite preset is explicitly exploratory and is not mass-balanced to the proton ratio.
- The engine exposes satellite mass, orbit radius, circular-speed multiplier and module-edge size as editable controls. The engine uses G=1, model-length and model-time units. It is not SI-calibrated and does not claim a physical proton model.

### Launch and verification

Run RunGravityLab.bat to compile the Java engine and Swing view, run dependency-free self-tests, then open the lab. To launch the ordinary game, use Run.bat; its side panel now has a direct Gravity Lab button.

### Numerical interpretation

Variable-step Verlet does not inherit the same long-term symplectic guarantee as fixed-step Verlet. The adaptive controller is an accuracy experiment, not a promise of zero energy drift. The lab records total energy, linear momentum, angular momentum, minimum pair distance, timestep range, accepted/rejected attempts, and local error estimate. No random variables are used in the Newtonian force loop.

The 51 geometric positions are generated as 27 points on a 3×3×3 inner grid plus 24 signed permutations of (2,1,0). Their centroid is zero and their second-moment tensor is 58 I in unit cell coordinates. The fourth pure/mixed moment ratio is 154/44 = 3.5 rather than the rotationally invariant reference 3, so cubic anisotropy remains at fourth order. See [the precision audit](GRAVITY_LAB_PRECISION_AUDIT_0_1.md) and run GravityLab51GeometryAudit for the exact shell counts and moment sums. The equal-volume sphere radius is a·cuberoot(153/(4π)) ≈ 2.301a; it is a volume reference, not a proof that a discrete physical core has spherical shape.

The JSON export writes a read-only matrixgame.world-snapshot.v1 MODEL snapshot for later Canvas/data-bridge work. It contains dynamic bodies and explicit provenance, not hidden force calculations in the renderer. The Newtonian kernel also has a tested similarity transform across mass and length scales; this is a solver-consistency check, not an empirical confirmation of gravity at arbitrary scales.

ResearchSignal: [RS-20261230-012](../../../research/inbox/2026-12-30-gravity-51-geometry-scale-covariance.signal.json). The headless fixed-versus-adaptive parameter sweep covers 16 initial-condition combinations and 80 solver runs, exports a CSV artifact in CI, and records the accuracy/cost trade-off in the [precision audit](GRAVITY_LAB_PRECISION_AUDIT_0_1.md); see Issue #350. Follow-up open-source experiment: [Issue #350 — precision and convergence sweep](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/issues/350).

## Recursive Fractal Module Lab — 12-ary icosahedral hierarchy

The separate headless **Gravity Fractal Module Lab** creates a finite hierarchy of recursively nested icosahedral modules. It is the next numerical step toward testing larger and larger interacting mass distributions without pretending that an infinite number of particles can be computed.

- Each module has 12 child directions at the vertices of a normalized icosahedron.
- The hierarchy has 12^depth leaves: 1, 12, 144, 1,728, 20,736 at depths 0–4; depth 5 is 248,832 leaves.
- A seeded contraction factor is sampled per generation and shared among sibling modules. The current disjoint-support guard restricts the factor to below the nearest-neighbour non-overlap bound.
- Random log-uniform mass multipliers are assigned per radial shell and normalized to the requested total mass. Sharing one multiplier across every leaf in a shell preserves the model's icosahedral symmetry and centre of mass. This is deliberately **not** independent random mass noise at every leaf.
- The program writes a radial mass-density profile and a field-error table. It compares direct summation, a single total-mass monopole, and a Barnes–Hut-like module traversal for several opening angles.
- `theta=0` descends to every leaf and is the direct-summation reference. Positive theta values may replace distant modules by their total mass at the module centre of mass.

Run from this directory:

```bash
mkdir -p build
javac --release 11 -d build src/de/matrixgame/gravity/*.java
java -cp build de.matrixgame.gravity.GravityFractalModuleLab build/gravity-fractal
```

Outputs:
- `build/gravity-fractal-density.csv` — radial bins with leaf counts, shell mass, shell volume, density and cumulative mass.
- `build/gravity-fractal-field.csv` — exact-field comparison, relative errors and number of module/leaf interactions.

**Scientific boundary:** this increment validates a static hierarchical mass distribution and its field at external probes. It does not yet integrate the tree approximation into the time-dependent N-body solver. The finite hierarchy is a sequence of models, not an actual infinite system. Its similarity dimension is a construction parameter derived from the chosen contraction factors, not evidence that a physical cloud or the universe has that fractal dimension. See [the extended precision audit](GRAVITY_LAB_PRECISION_AUDIT_0_1.md#10-recursive-icosahedral-module-experiment).

## Dynamic Barnes–Hut Gravity Engine — first trajectory benchmark

A separate **`BarnesHutGravityEngine`** now rebuilds a spatial octree from the current body positions at each force evaluation. It is a dynamic N-body prototype, separate from the existing direct-summation `GravityEngine`.

- The octree stores each cell's total mass and centre of mass. Distant cells may be evaluated as monopoles when their opening criterion (s/d<\theta) is met; cells containing the target are always opened, and leaf buckets always exclude the target particle itself.
- `theta=0` is the direct-force path: all ordered source-target interactions are evaluated. The velocity-Verlet step then agrees with the direct `GravityEngine.step` to floating-point tolerance.
- Positive `theta` trades source evaluations for acceleration error. At 1,728 bodies, `theta=0.25` gave maximum relative acceleration error 0.0139% and 95.8% of direct source evaluations. `theta=0.50` gave 0.5324% error and 57.2% of direct source evaluations.
- A short 8-step moving-body test at `theta=0.50` used 27,381,312 source evaluations versus a direct budget of 47,748,096 (57.3%). Normalized trajectory discrepancies were (2.18\times10^{-10}R) in position and (2.37\times10^{-5}V) in velocity.
- In that test, normalized energy drift was (3.00\times10^{-9}) for the tree and (2.66\times10^{-13}) for direct Verlet. Absolute momentum drift was (3.02\times10^{-9}) versus (4.87\times10^{-18}). The tree force is target-local rather than pairwise mutual, so exact momentum conservation is not guaranteed; this is a measured limitation, not a hidden assumption.
- The full Gravity Lab suite reports 5,331 passed checks on the tested revision. The dedicated workflow is [here](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/actions/runs/52721683927).

This is a numerical prototype, not yet a production integrator. It does not replace the direct reference engine. The next acceptance gate is a longer multi-seed trajectory benchmark with close encounters and matched-accuracy / matched-cost comparisons, including energy and momentum drift.

Run the existing self-test first via `RunGravityLab.bat`; the new engine is headless and is not yet a control in the Swing viewer.


## Hydrogenic orbital mass-source bridge (experimental input)

`de.matrixgame.gravity.HydrogenicOrbitalMassSource` is an isolated quantum-data adapter for a small set of analytically solvable hydrogenic one-electron states:
- 1s and 2s;
- five real 3d angular shapes: d_z2, d_xz, d_yz, d_x2-y2 and d_xy.

It evaluates normalized hydrogenic radial functions and real spherical harmonics, forms the Born density `|psi|^2`, and discretizes the probability on a cell-centred cubic grid. Each occupied voxel is exposed as a `MassPoint` with mass `m_e * probability_voxel`. The result includes captured/omitted probability, represented electron mass, centre of mass and second moments; no silent renormalization is applied.

**Physics boundary:** this is a semi-classical expected mass-density source for separate Newtonian field / multipole tests. It does not derive orbitals from gravity, and it does not claim that an electron is a classical cloud. The model uses the infinite-nuclear-mass hydrogenic approximation. Using Z=26 would represent a one-electron hydrogen-like ion approximation, not neutral iron. A realistic neutral-iron source needs a validated multi-electron electronic-density calculation and provenance.

The hydrogenic radial functions are based on the [DePrince Lab hydrogen-atom tutorial](https://www.chem.fsu.edu/~deprince/tutorials/jupyter_notebooks/hydrogen/hydrogen.html); constants use [NIST CODATA 2022](https://tsapps.nist.gov/publication/get_pdf.cfm?pub_id=958143).

The complete deterministic orbital checks are part of `GravityLab51SelfTest`. Latest five-shape d-grid audit: 7,187 checks passed in [Gravity Lab CI](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/actions/runs/52728986921) and [repository-wide Matrixgame CI](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/actions/runs/52728986892). Detailed capture fractions, second moments, and error boundaries are recorded in `GRAVITY_LAB_PRECISION_AUDIT_0_1.md`, section 10.13.


## Scalar Gaussian CUBE electron-density input (experimental)

`de.matrixgame.gravity.GaussianCubeElectronDensitySource` imports a deliberately limited scalar CUBE subset for total electron number density. It converts each integrated grid contribution to an expected electron-mass source point, then exposes integrated electron count, mass, centre of mass, second spatial moments and atom metadata.

The caller must explicitly supply the length unit (Bohr / Ångström / metre) and volumetric density unit (electrons per Bohr³ / Å³ / m³). CUBE axis-count signs are not used to guess units; mixed signs are accepted. Non-orthogonal grid vectors are supported through their determinant. Scalar grid values use z-fastest ordering and 3D tensor-product trapezoid integration. An expected electron count and tolerance can be supplied.

The current scope rejects multi-orbital / multi-channel datasets, negative difference densities, potentials and wavefunction amplitudes. It applies a 2,000,000-point safety limit and checks grid-count overflow. Importing a density does not validate its quantum-chemistry provenance; preserve source program, method, basis, charge/spin, geometry, density type, units and expected electron population.

References: [Gaussian CUBE / cubegen](https://gaussian.com/cubegen/) and [OVITO Gaussian Cube reader](https://www.ovito.org/docs/current/reference/file_formats/input/gaussian_cube.html).

Synthetic parser tests cover Bohr and sheared Ångström grids, mixed axis-count signs, integrated electron count, electron-mass conversion, centre of mass, cell volume, grid ordering and rejection of unsupported/corrupted input. The first implementation passed **7,202 Gravity Lab checks** in [dedicated CI](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/actions/runs/52731127319) and [repository-wide Matrixgame CI](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/actions/runs/52731127311). Detailed scope and validation are in `GRAVITY_LAB_PRECISION_AUDIT_0_1.md`, section 10.14.


### Orbital grid-convergence note

The analytic hydrogenic voxel source now has separate tests for:
- resolution convergence at fixed spatial extent, compared either with analytic full-space moments for s states or a common fine-grid reference within the same box;
- joint box-extent and resolution convergence at approximately fixed voxel spacing for 3d_z2.

This distinction is important: increasing resolution reduces voxel quadrature error, but a fixed finite box still omits the probability tail. The 3d_z2 96³ grid at half extent 32 a0 captured 0.999969392 probability and reproduced Mxx=29.993585932 a0² and Mzz=65.978286948 a0², against analytic values 30 and 66. The full suite reports 7,231 passed checks in [Gravity Lab CI](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/actions/runs/52732245626) and [repository-wide Matrixgame CI](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/actions/runs/52732245617). See audit section 10.15.


## Equal-mass 3D geometry candidate audit — 6 / 8 / 12 / 27 / 51

Run `java -cp build de.matrixgame.gravity.GravityGeometryCandidateAudit` after compiling the gravity package. The audit compares five candidate point sets at equal total MODEL mass and equal outer support radius. It samples 256 deterministic directions in six rigid orientations at r/R = 1.5, 2, 3 and 5, comparing direct point-source fields with the same-centre monopole.

The validated CI result shows a scale-dependent trade-off: the 51-point set has the lowest RMS exterior-field error at r/R = 1.5, 2 and 3; the 12-point icosahedral shell has the lowest RMS error at r/R = 5. All candidates pass second-moment isotropy in this equal-weight construction, but their fourth moments and field errors differ. This is a geometric MODEL comparison, not evidence for atomic or nuclear point arrangements.

Java 11 checks: **7,293 passed** in [Gravity Lab CI #52734721424](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/actions/runs/52734721424) and [repository-wide CI #52734721375](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/actions/runs/52734721375). Detailed tables and error definitions are in [precision audit section 10.16](GRAVITY_LAB_PRECISION_AUDIT_0_1.md#1016-common-objective-comparison-of-6--8--12--27--51-point-geometries).


### Real Fe density source route (scouted)

A source route is documented in `research/physics/2026-12-30-iron-density-source-scout.md`. AtomDB provides atomic radial density baselines and its UHF/aug-cc-pVDZ workflow uses PySCF; because it spherical-averages the density, it does not preserve oriented 3D d-orbital lobes. PySCF's CUBE writer can export a full volumetric density from the SCF density matrix. A separate spin-polarized bulk-Fe path is documented by Questaal, while FHI-aims documents `total_density` CUBE export. **No real Fe grid has yet been imported**: charge/spin, method, basis, convergence, units, electron count and finite-grid tails must be validated first.
