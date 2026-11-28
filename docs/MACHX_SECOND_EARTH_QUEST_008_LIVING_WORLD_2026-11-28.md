# MACHX SECOND EARTH QUEST 008 — LIVING WORLD

**Status:** implementation proposal on an isolated feature branch; draft PR review required.

## Goal

Add the first reproducible physical dynamics to the persistent synthetic world from Quest 007 without changing its observation fusion or JSON world-state schema.

## Architecture decision

- Quest 006 remains the persistent identity/provenance/world-state layer.
- Quest 007 remains the deterministic two-view scene fixture.
- Quest 008 adds an independent physics module: `reconstruction/physics.py`.
- `RigidBox` carries stable ID, center position, half-extents, mass, velocity and restitution in SI units.
- `PhysicsWorld` uses fixed-step semi-implicit Euler integration, constant gravity along -Y, a flat ground plane, and vertical box contacts when X/Z footprints overlap.
- `living_world.py` provides a fixed two-crate drop experiment. No random seed is needed.

## Reproduce

From repository root:

```bash
python3 -m unittest discover -s second-earth -p "test_*.py" -v
python3 -c "from reconstruction.living_world import run_reference_drop; print(run_reference_drop())"
```

## Acceptance criteria

1. A body accelerates downward at the declared gravity under a fixed time step.
2. Ground contacts keep the box bottom at or above the ground plane.
3. Two horizontally overlapping boxes resolve vertical penetration and record contact.
4. Repeated reference runs return identical snapshots.
5. Invalid masses, dimensions, restitution and time steps are rejected.
6. Existing Quest 006/007 world-state and scene tests remain unchanged and pass.

## Explicit limits

This is a teaching/reference integrator, not a validated physical engine. It has no rotation, angular momentum, friction, sloped terrain, continuous collision detection, broad-phase acceleration, fluid simulation, deformable bodies, material-derived density, or general 3D contact normals. The box solver only resolves vertical contacts. The illustrative mass and dimensions are experiment inputs, not measured properties of the Quest 007 tree, rock, water or soil. It does not modify persistent scene coordinates or infer mass from visual appearance.

## Stacking

This branch is based on `feature/machx-second-earth-quest-007-first-persistent-scene` (Draft PR #92), which is stacked on Quest 006 (PR #45) and the LUMINI foundation (PR #44). No parent PR is merged by this change.
