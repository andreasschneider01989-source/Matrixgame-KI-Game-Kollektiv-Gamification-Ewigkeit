# Matrixgame Infinity Canvas v0.5.0 — 3D World / 2D Infinity View

**Canonical view:** true 3D world state and physics (XYZ); standard interaction is a freely navigable 2D orthographic Infinity Canvas. There is no default perspective/orbit camera.

## What is actually in this repository path

- Java core source: `Vec3.java`, `WorldEntity3D.java`, `WorldSnapshot.java`, `CanvasField.java`, `InfinityZoomCamera2D.java`, `ScreenProjection.java`, and `InfinityCanvas2DRenderer.java`.
- Browser source modules: `src/infinity-zoom-camera-2d.js`, `src/life-flow-engine.js`, and `src/world-snapshot-adapter.js`.
- `schemas/world-snapshot-0.5.0.schema.json` — canonical interchange contract.
- `examples/world-snapshot-four-cell.json` — synthetic 3D sample with independent 2D viewState.
- Java checks: `tests/compile-core.bat` and `tests/CoreSelfTest.java`.
- JavaScript regression tests and runner in `tests/`.
- Architecture notes: `ARCHITECTURE.md` and `INTEGRATION_WITH_0.4.9.md`.

## Build and test the repository core

Windows Java core compile/self-test:

```bat
tests\compile-core.bat
```

JavaScript regressions (Node.js):

```bat
tests\run-js-tests.bat
```

The full standalone Browser UI and full Java desktop application, including bootstrap and JSON-file exporter, are also supplied in the downloadable v0.5.0 bundle accompanying this work.

## World / view separation

- World data always keeps `position{x,y,z}` and `velocity{x,y,z}`.
- Physics and distance calculations are truly 3D.
- View axisX and axisY can map any supported world fields to screen pixels; another field is used for depth ordering/encoding.
- The renderer is orthographic. Depth is conveyed by painter order, size/alpha and inspection — not perspective shrink or orbit camera.
- Camera movement edits only view state; it never flattens or changes domain coordinates.

## Matrix Core compatibility

This is an additive adapter for Infinity Canvas 0.4.9. The original 0.4.9 main class is not replaced here. The canonical production loop remains:

`Observation → Agent.decide → Action → World.step → Feedback → Agent.learn`

LifeFlow's browser/Java vertical slice provides explicit step controls, play/pause, turnover events and a first-year voluntary XP quest. Policy/Agent integration into the canonical 0.4.9 main loop remains an explicit follow-on adapter task.

## Precision and evidence boundaries

Zoom power has no configured minimum/maximum state clamp, but JavaScript/Java numbers, decimal contexts, screen pixels and loaded data are finite. Extreme-scale indicators do not fabricate additional data. Biological populations are synthetic representative objects, not anatomical counts or medical predictions. Adult hippocampal neurogenesis remains OPEN / DEBATED and is excluded from baseline simulation.
