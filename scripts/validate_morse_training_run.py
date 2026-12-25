#!/usr/bin/env python3
"""Validate a Matrixgame Morse-training JSON record using only Python's standard library."""

from __future__ import annotations

import argparse
import json
import sys
from pathlib import Path
from typing import Any


def validate(data: dict[str, Any]) -> list[str]:
    errors: list[str] = []
    events = data.get("events")
    sessions = data.get("sessions")
    activity = data.get("activity")
    if not isinstance(events, list) or not isinstance(sessions, list) or not isinstance(activity, dict):
        return ["Expected events array, sessions array and activity object."]

    if len(events) != activity.get("event_count"):
        errors.append("event_count does not match the events array.")
    if len(sessions) != activity.get("session_count"):
        errors.append("session_count does not match the sessions array.")

    expected_sequences = list(range(1, len(events) + 1))
    actual_sequences = [e.get("sequence") for e in events if isinstance(e, dict)]
    if actual_sequences != expected_sequences:
        errors.append("Event sequence numbers must be contiguous and start at 1.")

    correct = sum(1 for e in events if isinstance(e, dict) and e.get("correctness") == "correct")
    incorrect = sum(1 for e in events if isinstance(e, dict) and e.get("correctness") == "incorrect")
    if correct != activity.get("correct_count"):
        errors.append("correct_count does not match event correctness labels.")
    if incorrect != activity.get("incorrect_count"):
        errors.append("incorrect_count does not match event correctness labels.")

    last_time = -1
    for event in events:
        if not isinstance(event, dict):
            errors.append("Every event must be an object.")
            continue
        timestamp = event.get("timestamp_epoch_ms")
        if type(timestamp) is not int or timestamp <= last_time:
            errors.append(f"Event {event.get('sequence')}: timestamps must be strictly increasing.")
        else:
            last_time = timestamp
        if not isinstance(event.get("rest_time_ms"), int) or event["rest_time_ms"] < 0:
            errors.append(f"Event {event.get('sequence')}: RestTime must be a non-negative integer.")
        if event.get("direction") not in ("Morse -> Alphabet", "Alphabet -> Morse"):
            errors.append(f"Event {event.get('sequence')}: unknown direction.")
        if event.get("correctness") == "correct" and event.get("points_after") is None:
            errors.append(f"Event {event.get('sequence')}: correct event is missing its score.")
        if event.get("correctness") == "incorrect" and event.get("points_after") is not None:
            errors.append(f"Event {event.get('sequence')}: incorrect event should not invent a score.")

    for session in sessions:
        sid = session.get("session_id")
        subset = [e for e in events if e.get("session_id") == sid]
        if len(subset) != session.get("question_count"):
            errors.append(f"{sid}: question_count does not match events.")
            continue
        c = sum(e.get("correctness") == "correct" for e in subset)
        w = sum(e.get("correctness") == "incorrect" for e in subset)
        if c != session.get("correct_count") or w != session.get("incorrect_count"):
            errors.append(f"{sid}: correct/incorrect counts do not match.")
        scored = [e["points_after"] for e in subset if e.get("points_after") is not None]
        if not scored or max(scored) != session.get("maximum_displayed_points"):
            errors.append(f"{sid}: maximum_displayed_points does not match.")
        if subset and subset[0]["timestamp_utc"] != session.get("first_timestamp_utc"):
            errors.append(f"{sid}: first timestamp mismatch.")
        if subset and subset[-1]["timestamp_utc"] != session.get("last_timestamp_utc"):
            errors.append(f"{sid}: last timestamp mismatch.")

    peak = max((e.get("points_after") or 0) for e in events)
    if peak != activity.get("highest_displayed_points"):
        errors.append("highest_displayed_points does not match event data.")

    accuracy = correct / len(events) if events else 0
    if abs(accuracy - float(activity.get("accuracy", -1))) > 1e-12:
        errors.append("accuracy does not match event data.")

    return errors


def main() -> int:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument(
        "file",
        nargs="?",
        default="data/highscores/morse/2026-12-25-morse-training.json",
        help="Path to a Morse training record.",
    )
    args = parser.parse_args()
    path = Path(args.file)
    try:
        data = json.loads(path.read_text(encoding="utf-8"))
    except (OSError, json.JSONDecodeError) as exc:
        print(f"ERROR: cannot read valid JSON from {path}: {exc}", file=sys.stderr)
        return 2

    errors = validate(data)
    if errors:
        for error in errors:
            print(f"ERROR: {error}", file=sys.stderr)
        return 1

    activity = data["activity"]
    print(
        "OK: "
        f"{activity['correct_count']}/{activity['event_count']} correct; "
        f"{activity['session_count']} sessions; "
        f"peak {activity['highest_displayed_points']} points."
    )
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
