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
