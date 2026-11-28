import unittest

from reconstruction.persistent_scene import (
    critic_agent,
    perception_agent,
    reconstruct_reference_scene,
    reference_camera_views,
    scene_summary,
)
from reconstruction.world_state import Observation, WorldState


class PersistentSceneQuest007Tests(unittest.TestCase):
    def test_two_camera_views_have_overlap_and_distinct_coverage(self):
        front, side = reference_camera_views()
        self.assertNotEqual(front.visible_object_ids, side.visible_object_ids)
        self.assertTrue(set(front.visible_object_ids) & set(side.visible_object_ids))
        self.assertTrue(set(front.visible_object_ids) - set(side.visible_object_ids))
        self.assertTrue(set(side.visible_object_ids) - set(front.visible_object_ids))

    def test_perception_emits_stable_ids_and_view_provenance(self):
        front, _ = reference_camera_views()
        proposals = perception_agent(front, step=1)
        self.assertEqual(len(proposals), len(front.visible_object_ids))
        self.assertTrue(all(item.source_id == front.view_id for item in proposals))
        self.assertEqual(
            {item.object_id for item in proposals},
            set(front.visible_object_ids),
        )

    def test_critic_rejects_low_confidence_proposals(self):
        good = Observation("good", "tree-001", (0, 0, 0), 0.8, 1, "camera")
        weak = Observation("weak", "tree-002", (1, 0, 0), 0.2, 1, "camera")
        accepted, rejected = critic_agent([good, weak])
        self.assertEqual([item.observation_id for item in accepted], ["good"])
        self.assertEqual(rejected, ["weak"])

    def test_both_views_integrate_to_eight_persistent_objects(self):
        world, reports = reconstruct_reference_scene()
        summary = scene_summary(world)
        self.assertEqual(len(reports), 2)
        self.assertEqual(summary["object_count"], 8)
        self.assertEqual(summary["world_step"], 1)
        self.assertEqual(summary["source_ids"], ["camera-front", "camera-side"])
        self.assertIn("tree-002", world.objects)
        self.assertEqual(
            set(world.objects["tree-002"].source_ids),
            {"camera-front", "camera-side"},
        )

    def test_json_restore_preserves_scene_and_reproducibility(self):
        world, _ = reconstruct_reference_scene()
        encoded = world.to_json()
        restored = WorldState.from_json(encoded)
        self.assertEqual(restored.to_dict(), world.to_dict())
        self.assertEqual(restored.to_json(), encoded)
        replayed, _ = reconstruct_reference_scene()
        self.assertEqual(replayed.to_json(), encoded)

    def test_second_view_does_not_duplicate_shared_objects(self):
        world, _ = reconstruct_reference_scene()
        self.assertEqual(len(world.objects), 8)
        self.assertEqual(len(world.objects["rock-001"].observation_ids), 2)
        self.assertEqual(len(world.objects["water-001"].observation_ids), 2)


if __name__ == "__main__":
    unittest.main()
