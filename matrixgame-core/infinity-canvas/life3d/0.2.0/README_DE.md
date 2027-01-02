# Matrixgame LifeFlow / Infinity Zoom Canvas v0.2.0

This release combines the earlier Life3D embryo-stage visualizer with a didactic whole-body cell-turnover model based on the OMNI transcript **“Which Part of You Is Really You?”**.

## Start
Open Matrixgame_LifeFlow_InfinityCanvas_v0.2.0_STANDALONE.html. It is a self-contained offline HTML file.

## Included source
- src/life3d-engine.js — deterministic Life3D domain model.
- src/life-flow-engine.js — seeded multi-timescale turnover model and JSONL event journal.
- src/infinity-zoom-3d-adapter.js — logarithmic zoom depth, inverse depth-sensitive world pan, double-double camera centre and macro/micro LOD transitions.
- src/app.js — interactive canvas, controls, inspector and non-punitive research quest.
- tests/ — Node.js deterministic checks.
- research/ — transcript synthesis and source register.
- Matrixgame_LifeFlow_InfinityCanvas_v0.2.0_STANDALONE.html — all browser source embedded in one file.

## Infinity Zoom correction
The former 3D adapter explicitly clamped zoom to 0.18×–7.5×. v0.2.0 removes that zoom-state clamp. The logarithmic camera exponent continues in either direction; outside the ordinary projection band the canvas changes to macro- or micro-level-of-detail views so navigation does not hit a blank screen. Pan is applied in world coordinates with a step inversely proportional to zoom depth. This is scale navigation, not a claim of infinite hardware resolution.

## Time loop
The body-flow view supports one-day / one-week / 30-day / one-year steps, Play/Pause, selectable ticks per loop interval, and event logging. Representative population counts remain invariant while individual synthetic objects are replaced.

## Evidence boundaries
The model distinguishes source-reported evidence, simplified parameters and open questions. Myelin component renewal is qualitative because the source does not supply a numeric rate. Adult hippocampal neurogenesis is OPEN / DEBATED and excluded from the baseline. Representative dots are not anatomical cell counts. This is not a medical model.

## Validation
Browser Playwright test: both views render, stage transition succeeds, body-flow advances, Play/Pause loop advances ticks, no page/console errors, camera reaches macro LOD at zoomPower −13.7 and micro LOD at +26.3. Node and Java self-tests are included in the delivered v0.2.0 bundle.
