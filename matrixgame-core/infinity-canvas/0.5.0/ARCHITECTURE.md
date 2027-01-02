# Architecture — Matrixgame Infinity Canvas v0.5.0

## 1. Separation of concerns
`WorldSnapshot` is canonical domain state. Entity position and velocity vectors are 3D. Domain mechanics operate in 3D and must not depend on pixels, canvas dimensions or camera zoom.

`InfinityZoomCamera2D` is a view transform. It selects any two numeric fields as screen axes and a third as depth ordering/visual encoding. The camera never changes domain coordinates.

`InfinityCanvas2DRenderer` is strictly orthographic. It has no perspective divide, orbit camera, yaw/pitch camera or 3D projection matrix. Depth appears through painter order, marker size, alpha, labels and inspector fields.

## 2. World-to-screen
For selected variables `u = field(axisX)`, `v = field(axisY)`, camera centre `(cx, cy)`, zoom exponent `p` and axis scales `sx, sy`:

`screenX = width/2 + (u - cx) * 2^p * sx`
`screenY = height/2 - (v - cy) * 2^p * sy`

World units per pixel are `2^-p`. The camera exponent is not clamped to a configured minimum/maximum. Cursor-anchored zoom first computes the world coordinate beneath the cursor, updates p, then adjusts the camera centre so the world point remains under the same screen pixel.

Pan increments decrease with zoom depth. Camera centre uses a compensated double-double representation in JS and BigDecimal in the Java prototype. Finite platform precision and loaded source detail remain real limits; the canvas must not fabricate extra data at extreme scales.

## 3. Variable mapping and editing
Supported fields include x/y/z, vx/vy/vz, radius, mass, energy, ageDays and generation. Screen X/Y are distinct fields; depth may reuse a variable for sorting/encoding without modifying world data. Inspector edits write directly to the chosen property. Alt-drag edits the two selected screen-axis variables.

## 4. Simulation and game loop
Rendering and simulation are separate. A fixed-size UI timer may run one or several deterministic ticks, or the user may step manually. LifeFlow replaces synthetic representative entities and records events while group population counts remain invariant. Matrix Core integration remains explicit as `Observation → Agent.decide → Action → World.step → Feedback → Agent.learn`.

## 5. Data and interoperability
Canonical schema is `matrixgame.world-snapshot/0.5.0`. XYZ position and velocity are persisted. Optional `viewState` stores only viewport metadata (projection, axes, zoomPower, depthGain). Browser and Java export the same contract. The 0.5.0 release is an additive adapter and desktop/browser vertical slice, not a silent rewrite of the 0.4.9 main class.
