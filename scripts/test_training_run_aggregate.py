#!/usr/bin/env python3
"""Unit tests for the shared Matrixgame training-run aggregate validator."""

from __future__ import annotations

import json
import sys
import unittest
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))
from validate_training_run_aggregate import validate  # noqa: E402


RECORD_PATH = Path(__file__).resolve().parents[1] / "data/highscores/morse/2026-12-29-morse-training.aggregate.json"


class TrainingRunAggregateTests(unittest.TestCase):
    @classmethod
    def setUpClass(cls) -> None:
        cls.record = json.loads(RECORD_PATH.read_text(encoding="utf-8"))

    def test_record_is_valid(self) -> None:
        self.assertEqual(validate(self.record), [])

    def test_total_event_counts_are_reconciled(self) -> None:
        record = json.loads(json.dumps(self.record))
        record["aggregate"]["correct_count"] += 1
        self.assertIn("aggregate.correct_count does not match sessions.", validate(record))

    def test_mode_breakdown_must_cover_the_highscore_run(self) -> None:
        record = json.loads(json.dumps(self.record))
        record["sessions"][1]["mode_breakdown"][0]["attempts"] -= 1
        self.assertTrue(any("mode attempts do not sum" in error for error in validate(record)))

    def test_score_delta_must_match_prior_record(self) -> None:
        record = json.loads(json.dumps(self.record))
        record["aggregate"]["record_delta_points"] = 12
        self.assertIn("record_delta_points does not match prior record.", validate(record))

    def test_raw_item_events_must_not_be_published(self) -> None:
        record = json.loads(json.dumps(self.record))
        record["privacy"]["raw_item_events_published"] = True
        self.assertIn(
            "Public aggregate must explicitly exclude raw per-item event data.",
            validate(record),
        )

    def test_session_duration_must_match_timestamps(self) -> None:
        record = json.loads(json.dumps(self.record))
        record["sessions"][1]["duration_ms"] += 1000
        self.assertIn("MORSE-2: duration_ms does not match timestamps.", validate(record))


if __name__ == "__main__":
    unittest.main()
