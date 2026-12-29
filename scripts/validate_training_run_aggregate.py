#!/usr/bin/env python3
"""Validate a cross-game Matrixgame training-run aggregate using only Python's standard library."""

from __future__ import annotations

import argparse
import json
import sys
from datetime import datetime
from pathlib import Path
from typing import Any


def parse_utc(value: str) -> datetime:
    parsed = datetime.fromisoformat(value.replace("Z", "+00:00"))
    if parsed.tzinfo is None:
        raise ValueError("timestamp must include a timezone")
    return parsed


def validate(data: dict[str, Any]) -> list[str]:
    errors: list[str] = []
    required = {
        "schema_version", "record_id", "recorded_on", "player_label", "game",
        "source", "privacy", "sessions", "aggregate", "interpretation", "next_quest_id",
    }
    missing = sorted(required - data.keys())
    if missing:
        return [f"Missing top-level fields: {', '.join(missing)}"]

    if data["schema_version"] != "matrixgame.training-run-aggregate/1.0.0":
        errors.append("Unsupported schema_version.")
    if not isinstance(data["sessions"], list) or not data["sessions"]:
        return errors + ["sessions must be a non-empty array."]

    aggregate = data["aggregate"]
    if not isinstance(aggregate, dict):
        return errors + ["aggregate must be an object."]

    event_count = 0
    correct_count = 0
    incorrect_count = 0
    session_ids: set[str] = set()
    best_score = -1
    best_session_id = None
    chronological: list[tuple[datetime, datetime, str]] = []

    for session in data["sessions"]:
        sid = session.get("session_id", "<missing>")
        if sid in session_ids:
            errors.append(f"{sid}: duplicate session_id.")
        session_ids.add(sid)

        try:
            first = parse_utc(session["first_timestamp_utc"])
            last = parse_utc(session["last_timestamp_utc"])
            measured_duration = int((last - first).total_seconds() * 1000)
            if measured_duration != session.get("duration_ms"):
                errors.append(f"{sid}: duration_ms does not match timestamps.")
            if last < first:
                errors.append(f"{sid}: last timestamp precedes first timestamp.")
            chronological.append((first, last, sid))
        except (KeyError, TypeError, ValueError) as exc:
            errors.append(f"{sid}: invalid timestamp data ({exc}).")

        questions = session.get("question_count")
        right = session.get("correct_count")
        wrong = session.get("incorrect_count")
        if not all(type(v) is int and v >= 0 for v in (questions, right, wrong)):
            errors.append(f"{sid}: question and correctness counts must be non-negative integers.")
            continue
        if questions != right + wrong:
            errors.append(f"{sid}: question_count must equal correct_count + incorrect_count.")
        accuracy = right / questions if questions else 0.0
        if abs(accuracy - float(session.get("accuracy", -1))) > 1e-12:
            errors.append(f"{sid}: accuracy does not match counts.")

        event_count += questions
        correct_count += right
        incorrect_count += wrong

        score = session.get("highest_displayed_points")
        if not isinstance(score, (int, float)) or isinstance(score, bool) or score < 0:
            errors.append(f"{sid}: highest_displayed_points must be non-negative.")
        elif score > best_score:
            best_score = float(score)
            best_session_id = sid

        mode_breakdown = session.get("mode_breakdown", [])
        if mode_breakdown:
            mode_attempts = sum(item.get("attempts", 0) for item in mode_breakdown)
            mode_correct = sum(item.get("correct", 0) for item in mode_breakdown)
            mode_incorrect = sum(item.get("incorrect", 0) for item in mode_breakdown)
            if mode_attempts != questions:
                errors.append(f"{sid}: mode attempts do not sum to question_count.")
            if mode_correct != right or mode_incorrect != wrong:
                errors.append(f"{sid}: mode correctness counts do not match session counts.")
            for item in mode_breakdown:
                attempts = item.get("attempts", 0)
                correct = item.get("correct", 0)
                if attempts < 0 or correct < 0 or correct > attempts:
                    errors.append(f"{sid}: invalid mode count for {item.get('mode')}.")
                mode_accuracy = correct / attempts if attempts else 0.0
                if abs(mode_accuracy - float(item.get("accuracy", -1))) > 1e-12:
                    errors.append(f"{sid}: mode accuracy mismatch for {item.get('mode')}.")

        for error in session.get("error_observations", []):
            if error.get("classification_status") not in ("observed", "hypothesis_not_verified"):
                errors.append(f"{sid}: error classification must state its evidence status.")

    chronological.sort(key=lambda item: item[0])
    for previous, current in zip(chronological, chronological[1:]):
        if current[0] <= previous[1]:
            errors.append(f"Session windows overlap or are out of order: {previous[2]} / {current[2]}.")

    if event_count != aggregate.get("event_count"):
        errors.append("aggregate.event_count does not match sessions.")
    if correct_count != aggregate.get("correct_count"):
        errors.append("aggregate.correct_count does not match sessions.")
    if incorrect_count != aggregate.get("incorrect_count"):
        errors.append("aggregate.incorrect_count does not match sessions.")
    if len(data["sessions"]) != aggregate.get("session_count"):
        errors.append("aggregate.session_count does not match sessions.")

    total_accuracy = correct_count / event_count if event_count else 0.0
    if abs(total_accuracy - float(aggregate.get("accuracy", -1))) > 1e-12:
        errors.append("aggregate.accuracy does not match counts.")
    if best_score != aggregate.get("highest_displayed_points"):
        errors.append("aggregate.highest_displayed_points does not match session maxima.")
    if best_session_id != aggregate.get("highest_score_session_id"):
        errors.append("aggregate.highest_score_session_id does not match session maxima.")

    prior = aggregate.get("prior_record_points")
    peak = aggregate.get("highest_displayed_points")
    if prior is not None and peak is not None:
        if peak - prior != aggregate.get("record_delta_points"):
            errors.append("record_delta_points does not match prior record.")
        expected_percent = ((peak - prior) / prior * 100.0) if prior else 0.0
        if abs(expected_percent - float(aggregate.get("record_delta_percent", -1))) > 1e-9:
            errors.append("record_delta_percent does not match prior record.")

    privacy = data.get("privacy", {})
    if privacy.get("scope") != "aggregate_only" or privacy.get("raw_item_events_published") is not False:
        errors.append("Public aggregate must explicitly exclude raw per-item event data.")
    if privacy.get("personal_contact_data_included") is not False:
        errors.append("Personal contact data must not be included.")

    source = data.get("source", {})
    if source.get("reported_rating") and source.get("rating_basis") == "user_report":
        # Explicit provenance is required; a user-reported award is not silently upgraded to console-verified.
        pass
    elif source.get("rating_basis") not in ("console_output", "not_observed", "user_report"):
        errors.append("source.rating_basis is missing or invalid.")

    return errors


def main() -> int:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument(
        "file",
        nargs="?",
        default="data/highscores/morse/2026-12-29-morse-training.aggregate.json",
        help="Path to a cross-game training aggregate.",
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

    activity = data["aggregate"]
    print(
        "OK: "
        f"{activity['correct_count']}/{activity['event_count']} correct across "
        f"{activity['session_count']} sessions; "
        f"highscore {activity['highest_displayed_points']} points."
    )
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
