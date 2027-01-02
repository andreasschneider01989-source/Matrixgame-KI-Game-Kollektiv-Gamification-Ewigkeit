# Matrixgame Infinity Canvas v0.5.0 — 3D World / 2D Infinity View

**Canonical view:** true 3D world state and physics (XYZ); standard interaction is a freely navigable 2D orthographic Infinity Canvas. There is no default perspective/orbit camera.

## What is actually in this repository path

- `java/src/matrixgame/infinitycanvas/Vec3.java` — genuine XYZ vector math.
- `WorldEntity3D.java` — 3D entity values: position, velocity, radius, mass, energy, age and generation.
- `WorldSnapshot.java` — seeded embryo / LifeFlow worlds, 3D contact mechanics, time steps, turnover and event journal.
- `CanvasField.java` — variable mapping for screen X/Y/depth.
- `InfinityZoomCamera2D.java` — logarithmic zoomPower without a configured min/max clamp, cursor-anchored zoom, inverse-depth pan and BigDecimal camera centre.
- `ScreenProjection.java` and `InfinityCanvas2DRenderer.java` — flat orthographic 2D rendering, depth painter order and direct entity selection/edit.
- `schemas/world-snapshot-0.5.0.schema.json` — canonical interchange contract.
- `examples/world-snapshot-four-cell.json` — synthetic 3D sample with independent 2D viewState.
- `tests/CoreSelfTest.java`, `tests/compile-core.bat` — repeatable core compile/self-test.

## Build the repository Java core

From this directory on Windows, run:

```bat
tests\compile-core.bat
```

This compiles the reusable world/camera/renderer core and runs the deterministic self-test. The full standalone Browser UI and full Java desktop application, including bootstrap and JSON-file exporter, are also supplied in the downloadable v0.5.0 bundle accompanying this work.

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
