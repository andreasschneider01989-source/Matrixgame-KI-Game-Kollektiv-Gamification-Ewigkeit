"""Dependency-free reference primitives for regenerative Matrixgame loops.

Infrastructure prototype only; not a biological, clinical or social prediction model.
"""
from __future__ import annotations

from dataclasses import dataclass
from datetime import datetime
import json
from typing import Any, Callable, Mapping, Sequence


class JournalError(ValueError):
    """Base error for invalid event-journal operations."""


class SequenceConflict(JournalError):
    """Raised when an event does not extend its aggregate sequence."""


class DuplicateEvent(JournalError):
    """Raised when an event ID or idempotency key is reused."""


class InvalidEvent(JournalError):
    """Raised when an event cannot be represented as a valid JSON record."""


@dataclass(frozen=True)
class RuntimeEvent:
    event_id: str
    aggregate_id: str
    sequence_number: int
    event_type: str
    occurred_at: str
    payload_json: str
    schema_version: str = "0.1.0"
    source_ref: str | None = None
    idempotency_key: str | None = None
    visibility: str = "PRIVATE"

    @property
    def payload(self) -> dict[str, Any]:
        value = json.loads(self.payload_json)
        if not isinstance(value, dict):
            raise InvalidEvent("event payload must be a JSON object")
        return value

    def to_dict(self) -> dict[str, Any]:
        return {
            "event_id": self.event_id, "aggregate_id": self.aggregate_id,
            "sequence_number": self.sequence_number, "event_type": self.event_type,
            "occurred_at": self.occurred_at, "payload": self.payload,
            "schema_version": self.schema_version, "source_ref": self.source_ref,
            "idempotency_key": self.idempotency_key, "visibility": self.visibility,
        }


@dataclass(frozen=True)
class StateSnapshot:
    aggregate_id: str
    sequence_number: int
    state_json: str
    schema_version: str
    code_version: str
    created_at: str

    @property
    def state(self) -> dict[str, Any]:
        value = json.loads(self.state_json)
        if not isinstance(value, dict):
            raise InvalidEvent("snapshot state must be a JSON object")
        return value


class EventJournal:
    """In-memory append-only, aggregate-ordered event store for tests/demos."""

    def __init__(self) -> None:
        self._events: list[RuntimeEvent] = []
        self._event_ids: set[str] = set()
        self._idempotency_keys: set[str] = set()
        self._last_sequence: dict[str, int] = {}

    def append(self, event: RuntimeEvent) -> RuntimeEvent:
        if not event.event_id or not event.aggregate_id or not event.event_type:
            raise InvalidEvent("event_id, aggregate_id and event_type are required")
        if event.visibility not in {"PUBLIC", "PRIVATE", "RESTRICTED"}:
            raise InvalidEvent("visibility must be PUBLIC, PRIVATE or RESTRICTED")
        if event.sequence_number < 1:
            raise InvalidEvent("sequence_number must be >= 1")
        try:
            parsed_time = datetime.fromisoformat(event.occurred_at.replace("Z", "+00:00"))
            if parsed_time.tzinfo is None or parsed_time.utcoffset() is None:
                raise ValueError("timezone required")
        except (TypeError, ValueError) as exc:
            raise InvalidEvent("occurred_at must be timezone-aware ISO-8601") from exc
        if event.event_id in self._event_ids:
            raise DuplicateEvent(f"event_id already exists: {event.event_id}")
        if event.idempotency_key and event.idempotency_key in self._idempotency_keys:
            raise DuplicateEvent("idempotency_key already exists")

        expected = self._last_sequence.get(event.aggregate_id, 0) + 1
        if event.sequence_number != expected:
            raise SequenceConflict(f"expected sequence {expected}, received {event.sequence_number}")
        try:
            payload = json.loads(event.payload_json)
            if not isinstance(payload, dict):
                raise InvalidEvent("payload_json must contain a JSON object")
            canonical = json.dumps(payload, sort_keys=True, separators=(",", ":"), ensure_ascii=False)
        except (TypeError, json.JSONDecodeError) as exc:
            raise InvalidEvent("payload_json must contain a JSON object") from exc

        stored = RuntimeEvent(
            event_id=event.event_id, aggregate_id=event.aggregate_id,
            sequence_number=event.sequence_number, event_type=event.event_type,
            occurred_at=event.occurred_at, payload_json=canonical,
            schema_version=event.schema_version, source_ref=event.source_ref,
            idempotency_key=event.idempotency_key, visibility=event.visibility,
        )
        self._events.append(stored)
        self._event_ids.add(stored.event_id)
        if stored.idempotency_key:
            self._idempotency_keys.add(stored.idempotency_key)
        self._last_sequence[stored.aggregate_id] = stored.sequence_number
        return stored

    def events_for(self, aggregate_id: str, after_sequence: int = 0) -> tuple[RuntimeEvent, ...]:
        return tuple(e for e in self._events
                     if e.aggregate_id == aggregate_id and e.sequence_number > after_sequence)

    def replay(
        self, aggregate_id: str, initial_state: Mapping[str, Any],
        reducer: Callable[[dict[str, Any], RuntimeEvent], dict[str, Any]],
        snapshot: StateSnapshot | None = None,
    ) -> dict[str, Any]:
        """Rebuild state deterministically from the initial state or a snapshot."""
        if snapshot is not None:
            if snapshot.aggregate_id != aggregate_id:
                raise JournalError("snapshot belongs to another aggregate")
            if snapshot.sequence_number > self._last_sequence.get(aggregate_id, 0):
                raise JournalError("snapshot is ahead of the event journal")
            state = snapshot.state
            after_sequence = snapshot.sequence_number
        else:
            state = json.loads(json.dumps(dict(initial_state), ensure_ascii=False))
            after_sequence = 0
        for event in self.events_for(aggregate_id, after_sequence):
            next_state = reducer(state, event)
            if not isinstance(next_state, dict):
                raise JournalError("reducer must return a dictionary state")
            state = next_state
        return state

    def make_snapshot(
        self, aggregate_id: str, state: Mapping[str, Any], *,
        schema_version: str, code_version: str, created_at: str,
    ) -> StateSnapshot:
        try:
            parsed_time = datetime.fromisoformat(created_at.replace("Z", "+00:00"))
            if parsed_time.tzinfo is None or parsed_time.utcoffset() is None:
                raise ValueError("timezone required")
            state_json = json.dumps(dict(state), sort_keys=True, separators=(",", ":"), ensure_ascii=False)
        except (TypeError, ValueError) as exc:
            raise InvalidEvent("snapshot state and created_at must be JSON/time valid") from exc
        return StateSnapshot(
            aggregate_id=aggregate_id, sequence_number=self._last_sequence.get(aggregate_id, 0),
            state_json=state_json, schema_version=schema_version,
            code_version=code_version, created_at=created_at,
        )


@dataclass(frozen=True)
class Checkpoint:
    name: str
    passed: bool
    recoverable: bool = True
    safety_critical: bool = False
    conflict_of_interest: bool = False
    note: str = ""


class GateDecision:
    CONTINUE = "CONTINUE"
    NEEDS_EVIDENCE = "NEEDS_EVIDENCE"
    PAUSE_FOR_REPAIR = "PAUSE_FOR_REPAIR"
    INDEPENDENT_REVIEW = "INDEPENDENT_REVIEW"
    SAFE_STOP = "SAFE_STOP"


def evaluate_checkpoints(checkpoints: Sequence[Checkpoint]) -> str:
    """Return a route recommendation; never repairs or resumes a system."""
    if not checkpoints:
        return GateDecision.NEEDS_EVIDENCE
    failed = [check for check in checkpoints if not check.passed]
    if not failed:
        return GateDecision.CONTINUE
    if any(check.safety_critical for check in failed):
        return GateDecision.SAFE_STOP
    if any(check.conflict_of_interest for check in failed):
        return GateDecision.INDEPENDENT_REVIEW
    if any(not check.recoverable for check in failed):
        return GateDecision.SAFE_STOP
    return GateDecision.PAUSE_FOR_REPAIR
