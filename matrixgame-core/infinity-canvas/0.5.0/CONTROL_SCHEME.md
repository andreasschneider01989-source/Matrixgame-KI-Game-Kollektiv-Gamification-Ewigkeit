# Infinity Canvas 0.5.0 — Java player input contract

## Control mapping

| Physical input | Logical effect | Scope |
|---|---|---|
| WASD held | Direct movement vector | First selected friendly Unit |
| Arrow keys | Move camera | Viewport |
| Mouse wheel | Cursor-centred zoom | Viewport |
| Middle mouse drag | Pan camera | Viewport |
| Space + left drag | Pan camera | Viewport |
| Left click | Select one unit/building | Selection |
| Left drag | Rectangle selection | Selection |
| Shift + left drag | Add units to existing selection | Selection |
| Right click | Move/attack; place in build mode | Selected own units / world |
| F | Focus camera on first selected unit | Viewport |
| T | Toggle camera follow | Viewport |
| P | Pause | Simulation |
| + / - | Change simulation steps per frame | Simulation |
| 1–4 | Farm, Barracks, Labor, Tower build mode | Simulation |
| Esc | Cancel build mode | Simulation |

## Movement contract

- Direction components are held-state differences: right minus left and down minus up.
- The direction is normalized so diagonal steering does not increase maximum speed.
- The selected unit's target desired velocity is overridden while input is held.
- The existing acceleration, damping, speed limit, world constraints and energy cost remain in force.
- Existing orders are not deleted; they remain stored and resume when manual steering is released.
- Focus loss clears all held input to avoid stuck movement.
- Only a selected friendly unit is eligible. If no friendly unit is selected, WASD has no game effect.

## Camera contract

- Arrow keys pan camera independently from WASD.
- Mouse wheel zoom keeps the world coordinate beneath the cursor stable.
- Existing middle-mouse and Space+drag panning remain available.
- Follow and focus are explicit camera modes; keyboard unit input does not teleport the camera.

## Boundaries

- The controls are implemented in the Java Swing 0.5.0 RTS canvas.
- No global OS key capture, network input, telemetry or remote profile sync.
- The general runtime Input Action Map for browser Canvas and cross-game reuse remains issue #178, sequenced after PR #177.
- The direct steering self-tests verify the simulation code path, not physical keyboard events or visual accessibility on every OS.
