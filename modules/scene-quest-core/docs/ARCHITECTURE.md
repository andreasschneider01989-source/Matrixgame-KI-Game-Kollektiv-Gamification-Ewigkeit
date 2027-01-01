# Scene Snapshot, Projections and Quest Core 0.1

**Status:** Implemented reference module; exploratory adapter, not integrated into a live renderer or simulation.

## One canonical scene
The versioned WorldSnapshot is immutable. It has a run ID, tick/time, nodes, edges, stable IDs, canonical XYZ positions, typed node kinds, numeric variables and labels. The constructor rejects duplicate IDs, dangling edges and non-finite numeric values.

## Read-only projections
- Cartesian 2D: first view for the existing grid / Infinity Canvas.
- Isometric 3D: a visual projection of the same XYZ coordinates; it does not simulate 3D physics.
- Variable axes: map declared numeric variables such as energy or speed to X/Y plot positions; missing variables are rejected rather than fabricated.

Camera, zoom, focus and axis mapping are presentation state. They must never write back into the authoritative game model.

## Minecraft boundary
The voxel exporter converts selected scene nodes through an explicit namespaced block palette into an inert placement plan. It rejects invalid block IDs and voxel collisions. It does not connect to a server, install a mod, or place blocks. A future Paper/Fabric adapter must be separately reviewed, permissioned and tested.

## Quest boundary
A Quest is a static, user-facing declaration: goal, domain, cause hypothesis, evidence status, duration, voluntary/pause constraints and finish condition. It contains no personal check-in data. The existing Healthspan plugin remains responsible for opt-in local selection semantics.

## Next adapters
1. Java Universal Grid Lab / BoulderDash exporter creates this snapshot.
2. Browser Infinity Canvas imports and renders read-only grid, edges, inspector and timeline.
3. Variable-axis views consume the same typed descriptors.
4. An optional Paper/Fabric bridge may consume the inert voxel plan after its own review.
