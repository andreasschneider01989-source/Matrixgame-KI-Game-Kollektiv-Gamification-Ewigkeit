# Matrixgame Grid Physics Core v0.2

A Java 17, dependency-free foundation for recursive grids, density, camera zoom, AABB and round-body collisions, impact-energy accounting, and unit combat. This module is deliberately separate from the current `PhysicsEngine` and does not change `GameWorld`, BoulderDash, or live Canvas state.

## Existing foundations

- **2D grid:** each square splits into four equal children (quadtree), conserving mass and areal density (`kg/m^2`).
- **3D grid:** each cube splits into eight equal children (octree), conserving mass and volumetric density (`kg/m^3`).
- **2D view of 3D:** a projected density requires explicit physical thickness; a 2D screen does not imply zero depth.
- **Infinity Zoom:** camera pan and zoom are presentation-only.
- **AABB collisions:** the original reference solver uses minimum penetration, normal impulse, restitution and optional positional correction.
- **Unit fights:** attack range, team, health, cooldown, attack rate and movement speed are explicit.

## Round-body extension v0.2

The additive `RoundBodyCollisionCore` supports:
- **2D circular disks:** radius, position `(x,y)`, velocity `(vx,vy)`, mass and areal density in `kg/m^2`.
- **3D spheres:** radius, position `(x,y,z)`, velocity `(vx,vy,vz)`, mass and volumetric density in `kg/m^3`.
- Mass/density/radius consistency checks and disk/sphere contact detection.
- Frictionless Newtonian normal impulse with pair restitution, overlap correction and immovable bodies.
- A separate energy ledger for incoming/outgoing normal kinetic energy, dissipation, a declared heat fraction, a declared deformation fraction and an unallocated remainder.
- A lumped equilibrium temperature-rise estimate from the combined heat capacity.
- A separate gameplay-only health-damage mapping from the declared deformation budget.

For homogeneous bodies:

```text
A_disk = pi*r^2                 m_disk = sigma_2D*A_disk
V_sphere = (4/3)*pi*r^3         m_sphere = rho_3D*V_sphere
```

For normal approach speed `u`, effective reduced mass `mu_eff`, and restitution `e`:

```text
J = (1 + e)*u / (1/m_A + 1/m_B)
E_normal_in = 0.5*mu_eff*u^2
E_dissipated = E_normal_in*(1 - e^2)
E_heat + E_deformation + E_unallocated = E_dissipated
```

An immovable body has inverse mass zero. If both bodies are immovable, effective impulse and impact energy are zero. The first pair rule chooses the lower material restitution value. Tangential velocity is unchanged.

**Important boundary:** the heat split, deformation split, lumped temperature estimate, thresholds and `damagePerJoule` are transparent model parameters. They do not predict real material failure or transient contact temperatures. The demo uses synthetic illustrative values only.

## Compile and test

From this directory with JDK 17+:

```bash
mkdir -p out build
javac --release 17 -Xlint:all -Werror -d out $(find src tests -name '*.java')
java -cp out matrixgame.gridphysics.GridPhysicsSelfTest
java -cp out matrixgame.gridphysics.RoundBodyCollisionSelfTest
java -cp out matrixgame.gridphysics.RoundBodyCollisionDemo build/round-collision-demo.json
cmp build/round-collision-demo.json examples/round-collision-demo.json
```

Expected existing foundation result: `34 assertions passed across 10 test groups.`  
Expected round-body result: `34 assertions passed across 11 round-body test groups.`  
The final `cmp` checks that the Java-generated fixture matches the reviewed, checked-in example.

## Read-only browser viewer

From the repository root:

```bash
python -m http.server 8000 --directory modules/grid-physics-core/examples
```

Then open `http://localhost:8000/round-collision-viewer/`. Choose 2D disks or 3D spheres and switch between before/after impact. The browser only reads the Java-generated JSON and renders it. The 3D view is an isometric projection on a 2D canvas, not a WebGL renderer and not yet embedded in the existing Infinity Canvas.

## Integration boundary and next increments

The existing `de.matrixgame.physics.PhysicsEngine` has N-body gravity and a legacy collision routine that merges units. This module does not replace that behaviour. A later adapter should expose an explicit policy switch such as `MERGE`, `AABB_BOUNCE`, or `ROUND_BODY_BOUNCE_WITH_DAMAGE`, map existing `Unit` values into immutable body records, and return a validated result before mutating authoritative simulation state.

Still future work:
- friction and tangential impulses;
- angular velocity, spin, torque, rolling and rotational energy;
- Hertz/compliant force-time contact, calibrated plasticity and fracture;
- transient heat conduction and temperature-dependent material response;
- continuous collision detection and broad-phase spatial hashing;
- WorldSnapshot adapter and read-only integration into Infinity Canvas;
- measured material-property data and validation against laboratory impact traces.

The extension is stacked on draft PR #207. It does not change the default collision behaviour or live game runtime.