#!/usr/bin/env python3
"""Dependency-free checks for the experimental interoperability registry.

This validates project-specific invariants and JSON syntax. It is not a full
Draft 2020-12 JSON Schema validator and does not grant adapter permissions.
"""
from __future__ import annotations

import json
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
REGISTRY = ROOT / "examples" / "adapter-capability-registry.v0.1.json"
SIGNAL = ROOT / "examples" / "signal-frame-meeting.v0.1.json"

ALLOWED_AVAILABILITY = {
    "CONNECTED", "BROWSER_ONLY", "NATIVE_FEATURE", "PLANNED",
    "NOT_CONNECTED", "UNKNOWN",
}
ALLOWED_PERMISSIONS = {
    "READ_ONLY", "DRAFT_ONLY", "APPROVAL_REQUIRED", "DISABLED",
}


def fail(message: str) -> None:
    print(f"FAIL: {message}", file=sys.stderr)
    raise SystemExit(1)


def load(path: Path) -> dict:
    try:
        payload = json.loads(path.read_text(encoding="utf-8"))
    except (OSError, json.JSONDecodeError) as exc:
        fail(f"{path.name}: cannot read valid JSON: {exc}")
    if not isinstance(payload, dict):
        fail(f"{path.name}: root must be an object")
    return payload


def main() -> int:
    registry = load(REGISTRY)
    if registry.get("schema_version") != "matrixgame.adapter-registry/0.1.0-proposal":
        fail("unexpected adapter registry version")
    adapters = registry.get("adapters")
    if not isinstance(adapters, list) or not adapters:
        fail("registry adapters must be a non-empty array")
    ids = set()
    for i, adapter in enumerate(adapters):
        if not isinstance(adapter, dict):
            fail(f"adapters[{i}] must be an object")
        adapter_id = adapter.get("adapter_id")
        if not isinstance(adapter_id, str) or not adapter_id or adapter_id in ids:
            fail(f"adapters[{i}] missing or duplicate adapter_id")
        ids.add(adapter_id)
        if adapter.get("availability") not in ALLOWED_AVAILABILITY:
            fail(f"{adapter_id}: invalid availability")
        if adapter.get("default_permission") not in ALLOWED_PERMISSIONS:
            fail(f"{adapter_id}: invalid default_permission")
        if not isinstance(adapter.get("data_types"), list) or not adapter["data_types"]:
            fail(f"{adapter_id}: data_types required")
        if not isinstance(adapter.get("operations"), list) or not adapter["operations"]:
            fail(f"{adapter_id}: operations required")
        auth = adapter.get("authentication", {})
        if auth.get("least_privilege") is not True:
            fail(f"{adapter_id}: least_privilege must be true")
        if adapter.get("data_classification") in {"PRIVATE", "SENSITIVE"}:
            if "PUBLISH" in adapter.get("operations", []):
                fail(f"{adapter_id}: private/sensitive adapter must not enable PUBLISH")
        if adapter_id in {"google_calendar", "google_meet_transcript"}:
            if "WRITE" in adapter.get("operations", []) or "DELETE" in adapter.get("operations", []):
                fail(f"{adapter_id}: sample must remain read-only")

    signal = load(SIGNAL)
    if signal.get("schema_version") != "matrixgame.lumini.signal-frame/0.1.0-proposal":
        fail("unexpected SignalFrame version")
    if signal.get("data_classification") != "PUBLIC":
        fail("synthetic example must be PUBLIC")
    if signal.get("epistemic_status") != "OBSERVATION":
        fail("source transcript envelope must remain an OBSERVATION")
    segments = signal.get("segments")
    if not isinstance(segments, list) or not segments:
        fail("SignalFrame requires segments")
    segment_ids = {s.get("segment_id") for s in segments if isinstance(s, dict)}
    for segment in segments:
        if not isinstance(segment, dict):
            fail("every segment must be an object")
        if segment.get("end_ms", -1) < segment.get("start_ms", 0):
            fail(f"{segment.get('segment_id')}: end_ms precedes start_ms")
        if segment.get("speaker_attribution") == "HUMAN_CONFIRMED" and not segment.get("speaker_ref"):
            fail("human-confirmed speaker attribution requires a speaker_ref")
    for interpretation in signal.get("interpretations", []):
        if interpretation.get("status") not in {"INTERPRETATION", "HYPOTHESIS", "OPEN"}:
            fail("interpretations must never be recorded as FACT")
        if not set(interpretation.get("based_on", [])).issubset(segment_ids):
            fail("interpretation references unknown segment")

    print(f"PASS: {len(adapters)} adapter definitions; {len(segments)} SignalFrame segments.")
    print("PASS: least privilege, private-data, read-only calendar/Meet and interpretation guards.")
    print("NOTE: JSON syntax and project invariants checked; full JSON Schema validation is separate.")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
