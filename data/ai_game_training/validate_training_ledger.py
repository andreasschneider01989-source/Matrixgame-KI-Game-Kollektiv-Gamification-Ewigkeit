#!/usr/bin/env python3
"""Validate AI-game training JSONL/CSV against the checked-in record contract."""
import csv
import json
from datetime import date
from pathlib import Path

ROOT = Path(__file__).resolve().parent
schema = json.loads((ROOT / "training_session.schema.json").read_text(encoding="utf-8"))
records = [
    json.loads(line)
    for line in (ROOT / "training_sessions.jsonl").read_text(encoding="utf-8").splitlines()
    if line.strip()
]
required = set(schema["required"])
allowed_keys = set(schema["properties"])
assert records, "training ledger is empty"
assert len({r.get("record_id") for r in records}) == len(records), "duplicate record_id"

for record in records:
    assert required <= set(record), f"missing required fields: {record.get('record_id')}"
    assert set(record) <= allowed_keys, f"unknown fields: {record.get('record_id')}"
    date.fromisoformat(record["recorded_on"])
    assert isinstance(record["record_id"], str) and record["record_id"]
    assert isinstance(record["game_id"], str) and record["game_id"]
    assert record["completion_status"] in {"completed", "partial_transcript", "in_progress", "unknown"}
    assert record["evidence_status"] in {
        "chat_transcript", "archived_report", "project_source",
        "chat_transcript_plus_uploaded_project_source"
    }
    if "terminal_rating_basis" in record:
        assert record["terminal_rating_basis"] in {"console_output", "user_report", "not_observed"}
    if "rating" in record:
        assert record["rating"] is None or isinstance(record["rating"], str)
    for field in ("score_points", "highest_visible_score_points"):
        if field in record:
            value = record[field]
            assert isinstance(value, (int, float)) and not isinstance(value, bool) and value >= 0
    for field in (
        "correct_answers_observed", "incorrect_answers_observed",
        "correct_multiplication_answers_observed", "incorrect_multiplication_answers_observed",
        "elapsed_wall_time_ms",
    ):
        if field in record:
            assert isinstance(record[field], int) and not isinstance(record[field], bool) and record[field] >= 0
    if "question_families" in record:
        assert isinstance(record["question_families"], list)
        assert all(isinstance(item, str) for item in record["question_families"])
    if "last_item_error" in record:
        error = record["last_item_error"]
        assert set(error) == {"prompt", "submitted_answer", "expected_answer", "error_class"}
        assert all(isinstance(value, str) for value in error.values())

csv_path = ROOT / "training_sessions.csv"
with csv_path.open(encoding="utf-8", newline="") as stream:
    reader = csv.DictReader(stream)
    expected_header = [
        "record_id", "recorded_on", "game_id", "game_title", "score_points",
        "highest_visible_score_points", "rating", "completion_status",
        "correct_answers_observed", "incorrect_answers_observed",
        "correct_multiplication_answers_observed", "incorrect_multiplication_answers_observed",
        "elapsed_wall_time_ms", "terminal_rating_basis", "question_families",
        "evidence_status", "source_match_confidence", "notes",
    ]
    assert reader.fieldnames == expected_header, "CSV header mismatch"
    csv_rows = list(reader)

assert len(csv_rows) == len(records), "CSV row count differs from JSONL"
csv_by_id = {row["record_id"]: row for row in csv_rows}
assert len(csv_by_id) == len(csv_rows), "duplicate CSV record_id"
assert set(csv_by_id) == {r["record_id"] for r in records}, "CSV/JSONL IDs differ"

def expected_csv_value(record, key):
    value = record.get(key)
    if value is None:
        return ""
    if key == "question_families":
        return "; ".join(value)
    return str(value)

for record in records:
    row = csv_by_id[record["record_id"]]
    for key in expected_header:
        assert row[key] == expected_csv_value(record, key), (
            f"CSV/JSONL mismatch for {record['record_id']} field {key}: "
            f"{row[key]!r} != {expected_csv_value(record, key)!r}"
        )

print(f"PASS: {len(records)} unique JSONL records satisfy required fields and status/type checks")
print(f"PASS: {len(csv_rows)} CSV records; all 18 columns align exactly with canonical JSONL")
print("PASS: score records remain game-specific; terminal evidence statuses are explicit")
