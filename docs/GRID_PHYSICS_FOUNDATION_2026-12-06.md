# Grid, Mass, Density, Collision and Combat Foundation

**Version:** 0.1.0  
**Status:** isolated executable reference module  
**Evidence label:** MODEL / SOFTWARE CONTRACT; no claim of empirical validation against physical materials yet.

## 1. One spatial hierarchy, multiple projections

The simulation owns canonical world coordinates. The 2D and 3D views are projections of those coordinates; camera zoom, pan, isometric rendering and selected variables are view state only.

| Mode | Recursive split | Children | Cell measure | Density |
|---|---:|---:|---|---|
| PLANAR_2D | Quadtree | 4 squares | side² | kg/m² |
| VOLUME_3D | Octree | 8 cubes | side³ | kg/m³ |

Every subdivision halves the child side length. For uniform density, the child receives one quarter of the parent's mass in 2D or one eighth in 3D. Summed child mass must equal parent mass. This makes refinement a representation change, not the creation of extra matter.

A top-down 2D renderer of a 3D world still represents bodies with physical depth. The projected-density helper therefore requires an explicit thickness in metres before calculating kg/m³.

## 2. Infinity Zoom contract

`Zoom2D` stores pixels-per-metre and screen offsets. `zoomAt(factor, cursorX, cursorY)` preserves the world coordinate beneath the cursor. `pan(dx,dy)` changes only screen offsets. Neither operation alters canonical grid indices, cell dimensions, mass, or density.

A renderer can select a level of detail based on screen-space cell size. It should not create all descendants when a user zooms out; lazy subdivision or a quadtree/octree index is needed to keep the canvas responsive at large scales.

## 3. Collision contract

The initial collider uses axis-aligned bounding boxes. It checks overlap on two or three active axes, selects the smallest penetration axis, and returns a deterministic contact normal.

`j = -(1 + e) * v_rel_normal / (1/m_A + 1/m_B)`

where `e` is the lower restitution of the pair and immovable bodies have inverse mass zero. The first implementation corrects penetration along the contact normal and preserves each body's mass.

Impact energy is estimated using reduced mass and relative normal speed:

`E_impact = 1/2 * μ * v_close²`, with `μ = m_A*m_B/(m_A+m_B)`.

Game damage is explicitly calibrated from that energy:

`damage_pool = E_impact * impactDamageFraction * damagePerJoule`.

That last mapping is a gameplay model. Actual material damage depends on geometry, material, strain rate, deformation, fracture, and many other factors. Health is therefore not presented as a physical SI quantity.

## 4. Unit combat

Combat is separate from physical contact. A combatant has a team, position, health, range, damage per hit, attacks per second, movement speed and next-attack time. The resolver enforces life state, team difference, range and cooldown. A future perception/planning module can choose targets; this module only validates and resolves an attack request.

## 5. Integration sequence

1. Review the isolated tests and agree on the PLANAR_2D versus projected-3D interpretation for each game mode.
2. Add a read-only adapter from existing `Unit` objects to `Body` values.
3. Add an explicit collision policy to the legacy simulator; do not silently replace its current merge behavior.
4. Extend `WorldSnapshot` with mass, dimensions, density and collision events using explicit units.
5. Connect the existing Infinity Canvas grid renderer; add a separate 3D/isometric projection and LOD only after canonical snapshot tests pass.
6. Add spatial hashing or a tree broad phase before scaling to thousands of dynamic bodies.
7. Introduce continuous collision detection for fast-moving objects to reduce tunnelling.

## 6. Boundaries

This version does not write into Minecraft, does not mutate the existing simulator, does not create a browser Canvas, and does not claim to implement a complete rigid-body engine. Minecraft integration should later consume a validated voxel plan after an explicit permission gate. The existing simulation remains the authority.
