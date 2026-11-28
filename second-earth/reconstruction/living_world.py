"""Quest 008 reference experiment: gravity, ground and box contacts."""
from __future__ import annotations

from reconstruction.physics import PhysicsWorld, RigidBox


def reference_drop_world() -> PhysicsWorld:
    """Return a fixed two-box experiment; values are illustrative SI inputs."""
    bodies = {
        "lower-crate": RigidBox(
            "lower-crate", (0.0, 0.5, 0.0), (0.5, 0.5, 0.5), 2.0,
        ),
        "upper-crate": RigidBox(
            "upper-crate", (0.0, 4.0, 0.0), (0.5, 0.5, 0.5), 1.0,
        ),
    }
    return PhysicsWorld(bodies=bodies, fixed_dt_s=1.0 / 60.0)


def run_reference_drop(steps: int = 240) -> dict:
    """Run a deterministic 4-second drop and return a serializable snapshot."""
    world = reference_drop_world()
    world.step(steps)
    result = world.snapshot()
    result["experiment"] = "two-crate-drop-seedless-fixed-step"
    result["duration_s"] = steps * world.fixed_dt_s
    return result
