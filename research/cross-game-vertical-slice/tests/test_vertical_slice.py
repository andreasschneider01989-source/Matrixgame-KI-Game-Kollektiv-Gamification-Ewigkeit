"""Run with: python research/cross-game-vertical-slice/tests/test_vertical_slice.py"""
from __future__ import annotations

import json
from pathlib import Path
import sys
import unittest

ROOT = Path(__file__).resolve().parents[1]
sys.path.insert(0, str(ROOT / "src"))

from route_core import canvas_to_graph, evaluate_route, grid_to_graph, shortest_path  # noqa: E402


class VerticalSliceTests(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        cls.fixture = json.loads((ROOT / "examples/route-transfer-fixture.v0.1.json").read_text(encoding="utf-8"))
        cls.quest = json.loads((ROOT / "examples/route-transfer-quest.v0.1.json").read_text(encoding="utf-8"))
        cls.run_record = json.loads((ROOT / "examples/route-run-record.v0.1.json").read_text(encoding="utf-8"))
        cls.event_ledger = json.loads((ROOT / "examples/route-event-ledger.v0.1.json").read_text(encoding="utf-8"))

    def test_quest_is_shared_and_non_punitive(self):
        self.assertEqual(self.quest["id"], "XG-009")
        self.assertEqual(set(self.quest["domains"]), {"grid_2d", "infinity_canvas_graph"})
        self.assertEqual(self.quest["scoring_policy"]["hint_penalty"], 0)
        self.assertEqual(self.quest["scoring_policy"]["incorrect_attempt_penalty"], 0)
        self.assertFalse(self.quest["scoring_policy"]["speed_bonus"])
        self.assertTrue(self.quest["task"]["prompt_de"])
        self.assertTrue(self.quest["task"]["prompt_en"])

    def test_run_record_has_replay_provenance(self):
        record = self.run_record
        self.assertEqual(record["quest_id"], self.quest["id"])
        self.assertEqual(record["seed"], 42)
        self.assertTrue(record["input_ref"])
        self.assertEqual(record["actions"][0]["sequence"], 0)
        self.assertIn("task_success", record["metrics"])
        self.assertTrue(record["provenance"]["source_refs"])

    def test_event_ledger_is_ordered_and_append_only_shaped(self):
        events = self.event_ledger["events"]
        self.assertEqual([event["sequence"] for event in events], list(range(len(events))))
        self.assertEqual(len({event["event_id"] for event in events}), len(events))
        self.assertTrue(all(event["run_id"] == self.run_record["run_id"] for event in events))
        self.assertTrue(all(event["provenance"]["source"] for event in events))

    def test_grid_shortest_cost(self):
        data = self.fixture["grid"]
        graph = grid_to_graph(data["rows"], data["entry_costs"])
        result = shortest_path(graph, "0,0", "2,2")
        self.assertIsNotNone(result)
        self.assertEqual(result.total_cost, 3.0)
        self.assertEqual(result.nodes[0], "0,0")
        self.assertEqual(result.nodes[-1], "2,2")

    def test_canvas_shortest_cost(self):
        data = self.fixture["canvas"]
        graph = canvas_to_graph(data["nodes"], data["edges"])
        result = shortest_path(graph, data["start"], data["goal"])
        self.assertIsNotNone(result)
        self.assertEqual(result.total_cost, 3.0)

    def test_unreachable_goal(self):
        graph = canvas_to_graph(["a", "b"], [])
        self.assertIsNone(shortest_path(graph, "a", "b"))

    def test_negative_cost_rejected(self):
        graph = canvas_to_graph(["a", "b"], [["a", "b", -1]])
        with self.assertRaises(ValueError):
            shortest_path(graph, "a", "b")

    def test_unknown_node_rejected(self):
        with self.assertRaises(ValueError):
            canvas_to_graph(["a"], [["missing", "a", 1]])

    def test_non_rectangular_grid_rejected(self):
        with self.assertRaises(ValueError):
            grid_to_graph(["S1", "1"], {"S": 0, "1": 1})

    def test_non_punitive_metric_vector(self):
        graph = canvas_to_graph(["a", "b"], [["a", "b", 2]])
        result = shortest_path(graph, "a", "b")
        metrics = evaluate_route(result, 2)
        self.assertTrue(metrics["task_success"])
        self.assertEqual(metrics["hint_penalty"], 0)
        self.assertEqual(metrics["incorrect_attempt_penalty"], 0)
        self.assertFalse(metrics["speed_bonus"])

    def test_deterministic_equal_cost_tie(self):
        graph = canvas_to_graph(["s", "a", "b", "g"], [
            ["s", "b", 1], ["b", "g", 1], ["s", "a", 1], ["a", "g", 1]
        ])
        first = shortest_path(graph, "s", "g")
        second = shortest_path(graph, "s", "g")
        self.assertEqual(first, second)
        self.assertEqual(first.nodes, ("s", "a", "g"))


if __name__ == "__main__":
    unittest.main(verbosity=2)
