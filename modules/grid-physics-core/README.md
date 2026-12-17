# Matrixgame Grid Physics Core v0.1

A Java 17, dependency-free foundation for recursive grids, density, camera zoom, AABB collisions, impact damage, and unit combat. This module is deliberately separate from the current `PhysicsEngine` and does not change `GameWorld`, BoulderDash, or Canvas state.

## Design decisions

- **2D:** each square splits into four equal children (quadtree). Mass is distributed evenly, so `kg/m²` areal density remains constant.
- **3D:** each cube splits into eight equal children (octree). Mass is distributed evenly, so `kg/m³` volumetric density remains constant.
- **2D view of 3D:** use `projected3dDensityKgPerCubicMeter(thicknessMeters)`; a 2D screen does not silently imply zero physical depth.
- **Infinity Zoom:** `Zoom2D` is presentation-only. Cursor-anchored zoom and pan do not change simulation coordinates or cell size.
- **Collisions:** first milestone uses axis-aligned bounding boxes (AABB), the minimum-penetration axis, Newtonian impulse, restitution, and optional positional correction.
- **Impact damage:** relative normal kinetic energy is calculated in joules. Conversion to health damage is an explicit game parameter (`damagePerJoule * impactDamageFraction`), not a universal physical law.
- **Unit fights:** attack range, damage per hit, attack rate, movement speed, team, health, and cooldown are explicit. Same-team attacks are blocked.

## Compile and test

From this directory with JDK 17+:

```bash
mkdir -p out
javac --release 17 -Xlint:all -Werror -d out $(find src tests -name '*.java')
java -cp out matrixgame.gridphysics.GridPhysicsSelfTest
```

Expected output: `34 assertions passed across 10 test groups.`

## Integration boundary

The existing `de.matrixgame.physics.PhysicsEngine` already has N-body gravity and a legacy collision routine that merges units. This module does not replace that behavior. A later adapter should expose an explicit policy switch such as `MERGE`, `BOUNCE`, or `BOUNCE_WITH_DAMAGE`, map existing `Unit` mass/position/velocity/radius/health into `Body`, and return an immutable result before mutating the authoritative simulation state.

The first AABB implementation is axis-aligned and is not a full rigid-body engine. Rotated polygons, circles/spheres, continuous collision detection, friction, angular momentum, and broad-phase spatial hashing remain future extensions.
