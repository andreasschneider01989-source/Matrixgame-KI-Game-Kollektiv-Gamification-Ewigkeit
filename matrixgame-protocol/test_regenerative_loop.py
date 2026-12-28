import json
import unittest

from regenerative_loop import (
    Checkpoint, DuplicateEvent, EventJournal, GateDecision,
    InvalidEvent, RuntimeEvent, SequenceConflict, evaluate_checkpoints,
)


class EventJournalTests(unittest.TestCase):
    def setUp(self):
        self.journal = EventJournal()

    def make_event(self, seq, event_type, payload, event_id=None, key=None):
        return RuntimeEvent(
            event_id=event_id or f"evt-{seq}", aggregate_id="sim-demo-1",
            sequence_number=seq, event_type=event_type,
            occurred_at=f"2026-12-27T10:0{seq}:00+00:00",
            payload_json=json.dumps(payload), idempotency_key=key, visibility="PUBLIC",
        )

    @staticmethod
    def reducer(state, event):
        if event.event_type == "RESOURCE_DELTA":
            state["energy"] += event.payload["delta"]
        elif event.event_type == "UNIT_MOVED":
            state["x"], state["y"] = event.payload["x"], event.payload["y"]
        return state

    def test_append_and_replay_are_deterministic(self):
        self.journal.append(self.make_event(1, "RESOURCE_DELTA", {"delta": -5}))
        self.journal.append(self.make_event(2, "UNIT_MOVED", {"x": 4, "y": 7}))
        result = self.journal.replay("sim-demo-1", {"energy": 100, "x": 0, "y": 0}, self.reducer)
        self.assertEqual(result, {"energy": 95, "x": 4, "y": 7})

    def test_snapshot_replay_only_applies_later_events(self):
        self.journal.append(self.make_event(1, "RESOURCE_DELTA", {"delta": -5}))
        state = self.journal.replay("sim-demo-1", {"energy": 100}, self.reducer)
        snapshot = self.journal.make_snapshot("sim-demo-1", state, schema_version="0.1.0",
                                               code_version="git:abc123", created_at="2026-12-27T10:10:00+00:00")
        self.journal.append(self.make_event(2, "RESOURCE_DELTA", {"delta": 12}))
        self.assertEqual(self.journal.replay("sim-demo-1", {"energy": 100}, self.reducer, snapshot), {"energy": 107})

    def test_sequence_gap_is_rejected(self):
        with self.assertRaises(SequenceConflict):
            self.journal.append(self.make_event(2, "RESOURCE_DELTA", {"delta": 1}))

    def test_duplicate_event_id_is_rejected(self):
        self.journal.append(self.make_event(1, "RESOURCE_DELTA", {"delta": 1}, event_id="same"))
        with self.assertRaises(DuplicateEvent):
            self.journal.append(self.make_event(2, "RESOURCE_DELTA", {"delta": 1}, event_id="same"))

    def test_duplicate_idempotency_key_is_rejected(self):
        self.journal.append(self.make_event(1, "RESOURCE_DELTA", {"delta": 1}, key="request-1"))
        with self.assertRaises(DuplicateEvent):
            self.journal.append(self.make_event(2, "RESOURCE_DELTA", {"delta": 1}, key="request-1"))

    def test_invalid_visibility_is_rejected(self):
        event = self.make_event(1, "RESOURCE_DELTA", {"delta": 1})
        event = RuntimeEvent(**{**event.__dict__, "visibility": "SECRET"})
        with self.assertRaises(InvalidEvent):
            self.journal.append(event)

    def test_non_object_payload_is_rejected(self):
        event = self.make_event(1, "RESOURCE_DELTA", {"delta": 1})
        event = RuntimeEvent(**{**event.__dict__, "payload_json": "[1,2,3]"})
        with self.assertRaises(InvalidEvent):
            self.journal.append(event)

    def test_timezone_is_required(self):
        event = self.make_event(1, "RESOURCE_DELTA", {"delta": 1})
        event = RuntimeEvent(**{**event.__dict__, "occurred_at": "2026-12-27T10:01:00"})
        with self.assertRaises(InvalidEvent):
            self.journal.append(event)


class CheckpointPolicyTests(unittest.TestCase):
    def test_empty_checklist_needs_evidence(self):
        self.assertEqual(evaluate_checkpoints([]), GateDecision.NEEDS_EVIDENCE)

    def test_all_pass_continues(self):
        self.assertEqual(evaluate_checkpoints([Checkpoint("schema", True), Checkpoint("units", True)]), GateDecision.CONTINUE)

    def test_recoverable_failure_pauses(self):
        self.assertEqual(evaluate_checkpoints([Checkpoint("balance", False, recoverable=True)]), GateDecision.PAUSE_FOR_REPAIR)

    def test_safety_failure_stops(self):
        self.assertEqual(evaluate_checkpoints([Checkpoint("permission", False, safety_critical=True)]), GateDecision.SAFE_STOP)

    def test_conflict_requires_independent_review(self):
        self.assertEqual(evaluate_checkpoints([Checkpoint("review", False, conflict_of_interest=True)]), GateDecision.INDEPENDENT_REVIEW)

    def test_nonrecoverable_failure_stops(self):
        self.assertEqual(evaluate_checkpoints([Checkpoint("integrity", False, recoverable=False)]), GateDecision.SAFE_STOP)


if __name__ == "__main__":
    unittest.main(verbosity=2)
