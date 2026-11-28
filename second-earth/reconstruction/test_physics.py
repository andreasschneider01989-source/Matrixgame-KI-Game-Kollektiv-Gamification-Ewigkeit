import unittest

from reconstruction.living_world import run_reference_drop, reference_drop_world
from reconstruction.physics import PhysicsWorld, RigidBox


class Quest008PhysicsTests(unittest.TestCase):
    def test_gravity_accelerates_downward_deterministically(self):
        world = PhysicsWorld({
            "falling": RigidBox("falling", (0, 10, 0), (0.5, 0.5, 0.5), 1.0)
        })
        world.step(60)
        body = world.bodies["falling"]
        self.assertAlmostEqual(body.velocity_m_s[1], -9.81, places=10)
        self.assertLess(body.position_m[1], 10.0)

    def test_ground_collision_prevents_penetration(self):
        world = PhysicsWorld({
            "box": RigidBox("box", (0, 1, 0), (0.5, 0.5, 0.5), 1.0)
        })
        world.step(120)
        body = world.bodies["box"]
        self.assertGreaterEqual(body.position_m[1] - body.half_extents_m[1], -1e-12)
        self.assertAlmostEqual(body.position_m[1], 0.5, places=10)
        self.assertAlmostEqual(body.velocity_m_s[1], 0.0, places=10)
        self.assertTrue(any(event["type"] == "ground_contact" for event in world.events))

    def test_two_boxes_collide_and_separate(self):
        world = PhysicsWorld({
            "lower": RigidBox("lower", (0, 0.5, 0), (0.5, 0.5, 0.5), 2.0),
            "upper": RigidBox("upper", (0, 2, 0), (0.5, 0.5, 0.5), 1.0),
        })
        world.step(60)
        lower, upper = world.bodies["lower"], world.bodies["upper"]
        self.assertGreaterEqual(
            upper.position_m[1] - lower.position_m[1], 1.0 - 1e-10
        )
        self.assertTrue(any(event["type"] == "box_contact" for event in world.events))

    def test_ground_supported_stack_does_not_sink_or_drift(self):
        world = reference_drop_world()
        world.step(240)
        lower = world.bodies["lower-crate"]
        upper = world.bodies["upper-crate"]

        self.assertGreaterEqual(
            lower.position_m[1] - lower.half_extents_m[1],
            world.ground_y_m - 1e-12,
        )
        self.assertAlmostEqual(lower.position_m[1], 0.5, places=10)
        self.assertAlmostEqual(lower.velocity_m_s[1], 0.0, places=10)
        self.assertGreaterEqual(
            upper.position_m[1] - lower.position_m[1], 1.0 - 1e-10
        )
        self.assertAlmostEqual(upper.velocity_m_s[1], 0.0, places=10)

    def test_reference_experiment_is_reproducible(self):
        first = run_reference_drop()
        second = run_reference_drop()
        self.assertEqual(first, second)
        self.assertEqual(first["step_count"], 240)
        self.assertEqual(first["duration_s"], 4.0)

    def test_invalid_physics_parameters_are_rejected(self):
        with self.assertRaises(ValueError):
            RigidBox("bad", (0, 0, 0), (1, 1, 1), 0)
        with self.assertRaises(ValueError):
            PhysicsWorld({}, fixed_dt_s=0)


if __name__ == "__main__":
    unittest.main()
