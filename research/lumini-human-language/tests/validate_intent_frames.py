#!/usr/bin/env python3
"""Dependency-free invariant checks for the experimental IntentFrame examples.

This checks project-specific safety and consistency invariants. It is not a
complete JSON Schema implementation; CI should also validate the schema with
a standards-compliant Draft 2020-12 validator when one is available.
"""
from __future__ import annotations

import json
import re
import sys
from datetime import datetime
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
EXAMPLES = ROOT / "examples" / "intent-frames.v0.1.json"
EXPECTED_SCHEMA = "matrixgame.lumini.intent-frame/0.1.0-proposal"
EXPECTED_BATCH = "matrixgame.lumini.intent-frame-examples/0.1.0"
SPEECH_ACTS = {
    "ASK", "ASSERT", "PROPOSE", "REQUEST", "CONSENT",
    "REFUSE", "CANCEL", "REPORT", "EXPLAIN",
}
APPROVALS = {"NOT_REQUIRED", "PENDING", "APPROVED", "REJECTED", "REVOKED"}
RESOLUTIONS = {
    "UNRESOLVED", "NEEDS_CLARIFICATION", "VALIDATED", "REJECTED",
    "DISPATCHED", "COMPLETED", "CANCELLED",
}
CLASSIFICATIONS = {"PUBLIC", "INTERNAL", "PRIVATE", "SENSITIVE"}
EPISTEMIC = {
    "FACT", "MODEL", "HYPOTHESIS", "OPEN", "FICTION_GAME", "PROJECT_DEFINITION",
}
FORBIDDEN_KEYS = {
    "code", "script", "shell", "command", "executable", "eval", "exec",
    "filesystem_path", "network_url",
}


def fail(message: str) -> None:
    print(f"FAIL: {message}", file=sys.stderr)
    raise SystemExit(1)


def walk_keys(value: object, path: str = "root") -> None:
    if isinstance(value, dict):
        for key, child in value.items():
            if key.lower() in FORBIDDEN_KEYS:
                fail(f"forbidden executable-like field at {path}.{key}")
            walk_keys(child, f"{path}.{key}")
    elif isinstance(value, list):
        for index, child in enumerate(value):
            walk_keys(child, f"{path}[{index}]")


def main() -> int:
    try:
        payload = json.loads(EXAMPLES.read_text(encoding="utf-8"))
    except (OSError, json.JSONDecodeError) as exc:
        fail(f"cannot read example file: {exc}")

    if payload.get("schema_version") != EXPECTED_BATCH:
        fail("unexpected examples schema_version")

    intents = payload.get("intents")
    if not isinstance(intents, list) or not intents:
        fail("intents must be a non-empty array")

    seen_ids: set[str] = set()
    for index, item in enumerate(intents):
        label = f"intents[{index}]"
        if not isinstance(item, dict):
            fail(f"{label} must be an object")
        walk_keys(item, label)

        if item.get("schema_version") != EXPECTED_SCHEMA:
            fail(f"{label}: wrong schema_version")

        intent_id = item.get("id")
        if not isinstance(intent_id, str) or not intent_id:
            fail(f"{label}: id is required")
        if intent_id in seen_ids:
            fail(f"{label}: duplicate id {intent_id}")
        seen_ids.add(intent_id)

        if not isinstance(item.get("surface"), str) or not item["surface"].strip():
            fail(f"{label}: surface is required")
        if not re.fullmatch(r"[A-Za-z]{2,8}(-[A-Za-z0-9]{1,8})*", str(item.get("language_tag", ""))):
            fail(f"{label}: language_tag must be a BCP 47-like tag")
        if item.get("speech_act") not in SPEECH_ACTS:
            fail(f"{label}: invalid speech_act")
        operation_id = item.get("operation_id")
        if not isinstance(operation_id, str) or not re.fullmatch(r"[a-z][a-z0-9_-]*(\.[a-z][a-z0-9_-]*)+", operation_id):
            fail(f"{label}: operation_id must be namespaced")
        if not isinstance(item.get("targets"), list) or not all(isinstance(x, str) and x for x in item["targets"]):
            fail(f"{label}: targets must be strings")
        if not isinstance(item.get("parameters"), dict):
            fail(f"{label}: parameters must be an object")
        if item.get("approval_status") not in APPROVALS:
            fail(f"{label}: invalid approval_status")
        if item.get("resolution_status") not in RESOLUTIONS:
            fail(f"{label}: invalid resolution_status")
        if item.get("data_classification") not in CLASSIFICATIONS:
            fail(f"{label}: invalid data_classification")
        if item.get("epistemic_status") not in EPISTEMIC:
            fail(f"{label}: invalid epistemic_status")

        provenance = item.get("provenance")
        if not isinstance(provenance, dict):
            fail(f"{label}: provenance is required")
        for field in ("source_kind", "parser_version", "created_at"):
            if not provenance.get(field):
                fail(f"{label}: provenance.{field} is required")
        try:
            datetime.fromisoformat(provenance["created_at"].replace("Z", "+00:00"))
        except (TypeError, ValueError):
            fail(f"{label}: provenance.created_at must be ISO 8601")

        if operation_id.startswith("simulation.") and item["resolution_status"] in {"DISPATCHED", "COMPLETED"}:
            if item["approval_status"] != "APPROVED":
                fail(f"{label}: simulation dispatch requires explicit approval")
        if item["data_classification"] == "PUBLIC" and any(
            term in item["surface"].lower() for term in ("password", "private medical record")
        ):
            fail(f"{label}: public sample appears to contain private information")

    print(f"PASS: {len(intents)} IntentFrame examples; IDs, fields, provenance and safety invariants valid.")
    print("NOTE: this is a project-specific invariant check, not full JSON Schema validation.")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
