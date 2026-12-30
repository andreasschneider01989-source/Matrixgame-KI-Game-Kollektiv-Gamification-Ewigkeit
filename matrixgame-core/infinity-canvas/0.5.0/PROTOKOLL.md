# Change log — Infinity Canvas 0.5.0

## Cosmic Motion / Reference Frame Lab

- Added a source-backed, six-level reference-frame chain to the existing zoomable Research Canvas: local topocentric ENU → ITRS/ITRF → GCRS → BCRS/SSB → Galactocentric → CMB dipole-isotropy frame.
- Added a dedicated COSMIC MOTION navigation action to centre the canvas on the reference-frame nodes.
- Added a dependency-free Java data/model helper with WGS84 latitude-dependent Earth-rotation calculations, Galactic lon/lat to Cartesian vector conversion, typed vector frame/epoch labels, and guardrails against adding incompatible vectors.
- Added research nodes for local surface rotation, Earth frames, Solar System barycentre, Gaia DR3 galactic kinematics, CMB dipole velocity, transformation requirements, and a voluntary contributor-onboarding quest.
- Added a machine-readable source/provenance dataset and research guide.
- Kept 0.4.9 unchanged; all new files live in 0.5.0.

## Scope limits

- Darmstadt is represented by a public city reference coordinate, not a private address or GPS reading.
- Local surface speed is a WGS84 model estimate at assumed height 0 m.
- NASA's 29.78 km/s is mean heliocentric orbital speed, not an epoch-specific barycentric velocity.
- Gaia circular speed, average rotation speed, and solar peculiar velocity are distinct quantities.
- The CMB dipole frame is an observational convention, not an absolute spacetime rest frame.
- No scalar-speed stacking is performed. Vector combination requires a shared origin, axes, and epoch.
- Full IERS orientation transforms and JPL Horizons ephemerides remain planned.

## Contributor quest

A public, role-neutral onboarding quest is included. Participation is voluntary; the first milestone is a small reviewed contribution, not permanent enrollment. Public fixtures must be synthetic. No private contact details or personal scenario values belong in this repository.


## 30.12.2026 — Adaptive Gravity Lab 0.2

- Added a Swing 3D view to Infinity Canvas 0.5.0 (XY / XZ / YZ projections).
- Reused the pairwise Newtonian force kernel and optional step-doubling Velocity-Verlet controller.
- Added a pair encounter guard using dynamical timescale and relative-velocity crossing time.
- Added the 51-module geometry overlay, three orthogonal satellite planes, mass presets, diagnostics and JSON snapshot export.
- Added deterministic checks and Java 11 CI.
- Status: MODEL / exploratory HYPOTHESIS; no empirical proton validation; no claim of an infinitesimal time step or zero energy drift.
- Full note: GRAVITY_LAB_ADAPTIVE_0_2.md.

