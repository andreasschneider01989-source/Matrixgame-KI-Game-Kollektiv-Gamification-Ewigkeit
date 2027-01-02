# Infinity Canvas 0.5.0 — 3D World / 2D View

The standard viewport is a freely navigable 2D orthographic Infinity Canvas. The domain model remains true 3D (XYZ position, velocity, distances and mechanics). No perspective or orbit camera is used in the default view.

## Contents
The complete source distribution, Java source, tests, schemas and examples are included in `source-bundle.tar.xz`. Extract with `tar -xJf source-bundle.tar.xz`.

## Architecture
- Canonical schema: `matrixgame.world-snapshot/0.5.0`.
- `src/infinity-zoom-camera-2d.js`: unclamped logarithmic zoomPower, cursor-anchored zoom, inverse-depth pan, selectable variable-to-screen axes, depth painter-order and editable XYZ.
- `src/life-flow-engine.js`: deterministic seeded turnover model with real 3D entity values.
- `src/world-snapshot-adapter.js`: shared 3D state with optional separate 2D viewState.
- `src/app.js`: flat XY viewport, inspector, axis mapping, selection, editing and time controls.
- Java desktop prototype: modular Swing renderer, Vec3 world, BigDecimal camera centre and JSON export.

## Compatibility
Additive adapter layer for Infinity Canvas 0.4.9. It preserves the existing 0.4.9 main application and Matrix Core loop:
`Observation → Agent.decide → Action → World.step → Feedback → Agent.learn`.
This release does not claim that the 0.4.9 main class has already been replaced or merged.

## Build and test
Browser: open the self-contained HTML from the delivered v0.5.0 bundle.
Java: run `java/build.bat`, then `java/run.bat` or `java/test.bat`.
JS: `npm test`.
