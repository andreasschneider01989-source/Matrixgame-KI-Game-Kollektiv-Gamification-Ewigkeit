# Research context — Matrixgame Infinity Canvas 0.5.0

Read this file with `README.md`, `PROTOKOLL.md`, and `COSMIC_REFERENCE_FRAME_LAB_V0_1.md`.

## Current baseline

Infinity Canvas 0.5.0 is an additive continuation of 0.4.9. It preserves the existing strategy simulation and the zoomable research graph. The research graph now contains a six-level source-linked reference-frame chain and a voluntary contributor-onboarding quest.

## Reference-frame model

`LOCAL_ENU → ITRS/ITRF → GCRS → BCRS/SSB → GALACTOCENTRIC → CMB`

Every node stores its own origin, axes, purpose, transformation status, source, and evidence label. The CMB frame is an operational frame defined by the CMB dipole; never call it an absolute rest frame.

## Key values and caveats

- WGS84 Earth angular rotation rate: 7.2921150e-5 rad/s.
- At the UNGEGN Darmstadt city reference latitude and assumed height 0 m, the calculated eastward surface rotational speed is about 0.300 km/s. It is a model output, not a local measurement.
- NASA Earth Fact Sheet mean heliocentric orbital speed: 29.78 km/s; min 29.29, max 30.29 km/s. Use JPL Horizons for epoch-specific SSB vectors.
- Gaia DR3 2026 paper: local average rotation V0=228±4 km/s; circular speed Vc=234±4 km/s; solar peculiar components U,V,W=(10.5,14.5,7.33) km/s. Keep these distinct.
- PDG 2024: solar-system velocity relative to CMB 369.82±0.11 km/s toward Galactic (l,b)=(264.021°,48.253°).

Do not add scalar speeds. A vector sum is valid only after origin, axes, epoch, units and conventions match.

## Implemented code

- `CosmicReferenceFrameModel.java`: reference frame catalog; WGS84 local rotation calculation; Galactic spherical-to-Cartesian vector conversion; vector compatibility guard; self-tests.
- `ResearchWorkspace.java`: graph cards, relation edges, inspector details, and COSMIC MOTION camera action.
- `MatrixgameInfinityCanvas.java`: existing simulation retained; its headless self-test now also runs reference-frame checks.
- Machine-readable data: `cosmic-reference-frame-data.json`.

## Planned work

1. Add IERS Earth Orientation Parameters and Q(t)R(t)W(t) transformation.
2. Retrieve JPL Horizons Earth, Earth-Moon barycentre, Sun, and SSB ephemerides for selected epochs.
3. Implement an explicit ICRS ↔ Galactic coordinate rotation and a declared Galactocentric origin convention.
4. Compose time-dependent vectors only in a common frame.
5. Add 3D trajectories, axes, arrows, uncertainty cones, and a timeline to the existing canvas.
6. Compare outputs with independent calculations and document model-vs-measurement status.

## Collective contribution loop

A small, voluntary onboarding quest asks a contributor to inspect one bounded question. Economics expertise can review trade-offs and resource models; mathematical expertise can check units, arithmetic, vector transformations, and uncertainties. A first contribution can be a question, sketch, source, test, or correction; coding or a GitHub account is not a prerequisite. No person's identity or private details are placed in the public repository without explicit permission.

## Verification

The CI workflow compiles and runs the existing 0.4.9 tests and the 0.5.0 tests independently. The 0.5.0 suite includes eight additional reference-frame checks plus tests that the new graph nodes and collaboration quest are present. A passing test demonstrates software behaviour under its test conditions, not that every physical model or transformation is empirically validated.


## Player steering extension (29 December 2026)

- WASD applies a normalized, held direction to the first selected friendly unit.
- Arrow keys pan the viewport; cursor-centred mouse-wheel zoom and existing mouse panning remain.
- Rectangle selection can be additive with Shift.
- Manual steering temporarily overrides only the desired velocity. Existing move/build/harvest/combat orders remain stored.
- Movement continues through the existing acceleration, damping, speed, boundary and energy-cost integrator. No teleportation or new physics law is introduced.
- Focus loss releases held controls.
- Self-tests 52 and 53 cover normalized finite input, release/rejection and movement through the simulation integrator.
- This is a Java Swing-specific control layer. The future engine-neutral Input Action Map in issue #178 remains a separate reusable module and keeps its planned dependency on the browser causal Canvas integration in PR #177.
- Local Windows/Eclipse visual acceptance remains pending; CI proves compilation and deterministic self-test behaviour only.


### Adaptive Gravity Lab 0.2 — 51-core / six-satellite scenario

A Java Swing 3D view is integrated as an additive research window in Infinity Canvas 0.5.0. The reusable Newtonian pair-force / velocity-Verlet engine and optional step-doubling controller are carried forward from the Gravity Lab workstream. A pair-timescale guard now considers both the dynamical time and relative-velocity crossing time before the error controller accepts a step.

The initial MODEL scenario has one central 1836 m_e monopole plus six dynamic satellites in three orthogonal orbital planes. The 51 coordinates (27 inner grid points plus 24 signed permutations of (2,1,0)) are currently rendered as a geometric overlay; their gravity is represented by the central monopole. This is intentionally not a 51-independent-body core model and does not invent an internal binding law. The residual-split satellite preset matches the chosen CODATA mass ratio by construction only; an alternative 1 m_e/satellite preset is explicitly exploratory.

GUI: GameFrame button “Adaptive Gravity Lab 3D” or RunGravityLab.bat. Direct views: XY, XZ, YZ. The projection is read-only. Status reports accepted/rejected steps, local error estimate, timestep range, energy drift, linear/angular momentum and minimum separation. A JSON WorldSnapshot export carries MODEL provenance.

The equal-volume sphere for 51 cubic module volumes of edge a has radius a·cuberoot(153/(4π)) ≈ 2.301a. The 51 point-centre arrangement has zero centroid and second moment 58I in unit-cell coordinates; this is isotropy of the second moment, not proof of exact spherical symmetry. Adaptive variable-step Verlet is not automatically symplectic; convergence and conservation must be measured.

Read GRAVITY_LAB_ADAPTIVE_0_2.md for equations, implementation boundary, tests, and next milestones.


The Swing lab now exposes editable satellite mass, orbit radius, circular-speed multiplier and module edge. A pair of preset buttons set the residual-split or 1 m_e/satellite mass, while the numeric spinner permits arbitrary exploratory masses. The initial velocity remains the point-monopole circular-speed estimate times the chosen multiplier; it is not an exact equilibrium of the fully interacting seven-body system.
