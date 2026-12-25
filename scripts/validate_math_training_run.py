#!/usr/bin/env python3
"""Validate a Matrixgame mathematics training-run JSON file using Python's standard library."""

from __future__ import annotations

import argparse
import json
import sys
from pathlib import Path
from typing import Any


def validate_run(data: dict[str, Any]) -> list[str]:
    errors: list[str] = []
    tasks = data.get("tasks")
    activity = data.get("activity")
    if not isinstance(tasks, list) or not isinstance(activity, dict):
        return ["Expected top-level 'tasks' array and 'activity' object."]

    if len(tasks) != activity.get("multiplication_task_count"):
        errors.append("multiplication_task_count does not match the tasks array.")

    expected_sequences = list(range(1, len(tasks) + 1))
    actual_sequences = [t.get("sequence") for t in tasks if isinstance(t, dict)]
    if actual_sequences != expected_sequences:
        errors.append("Task sequence numbers must be contiguous and start at 1.")

    correct_count = 0
    conversion_count = 0
    scores: list[float] = []

    for task in tasks:
        if not isinstance(task, dict):
            errors.append("Every task entry must be an object.")
            continue

        operands = task.get("operands")
        if not isinstance(operands, list) or len(operands) != 2 or not all(type(v) is int for v in operands):
            errors.append(f"Task {task.get('sequence')}: operands must be two integers.")
            continue

        expected_answer = operands[0] * operands[1]
        if task.get("mathematically_correct_answer") != expected_answer:
            errors.append(f"Task {task.get('sequence')}: stored mathematical answer is wrong.")
        if task.get("answer_given") != expected_answer:
            errors.append(f"Task {task.get('sequence')}: supplied answer does not match the product.")
        if task.get("is_correct") is not True or task.get("correctness_label") != "Korrekt!":
            errors.append(f"Task {task.get('sequence')}: correctness status is inconsistent.")
        else:
            correct_count += 1

        prompts = task.get("base_prompts_before", [])
        if not isinstance(prompts, list):
            errors.append(f"Task {task.get('sequence')}: base_prompts_before must be an array.")
            continue
        conversion_count += len(prompts)
        for prompt in prompts:
            if not isinstance(prompt, dict):
                errors.append(f"Task {task.get('sequence')}: base prompt must be an object.")
                continue
            if prompt.get("from_base") != 10 or type(prompt.get("to_base")) is not int or not 2 <= prompt["to_base"] <= 36:
                errors.append(f"Task {task.get('sequence')}: invalid base-conversion metadata.")

        score = task.get("displayed_points_after")
        if type(score) not in (int, float):
            errors.append(f"Task {task.get('sequence')}: displayed_points_after must be numeric.")
        else:
            scores.append(float(score))

    if correct_count != activity.get("correct_task_count"):
        errors.append("correct_task_count does not match the checked tasks.")
    if conversion_count != activity.get("conversion_prompt_count"):
        errors.append("conversion_prompt_count does not match the task data.")

    if scores:
        if scores != [float(v) for v in activity.get("displayed_points_sequence", [])]:
            errors.append("displayed_points_sequence does not match per-task scores.")
        if max(scores) != activity.get("highest_displayed_points"):
            errors.append("highest_displayed_points is incorrect.")
        if min(scores) != activity.get("lowest_displayed_points"):
            errors.append("lowest_displayed_points is incorrect.")
        resets = sum(1 for before, after in zip(scores, scores[1:]) if after < before)
        if resets != activity.get("score_reset_count"):
            errors.append("score_reset_count is incorrect.")

    accuracy = correct_count / len(tasks) if tasks else 0.0
    if abs(accuracy - float(activity.get("accuracy", -1))) > 1e-12:
        errors.append("accuracy does not match correct_task_count / multiplication_task_count.")

    return errors


def main() -> int:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument(
        "file",
        nargs="?",
        default="data/highscores/mathematics/2026-12-25-mixed-multiplication-bases.json",
        help="Path to a Matrixgame mathematics training-run JSON file.",
    )
    args = parser.parse_args()
    path = Path(args.file)

    try:
        data = json.loads(path.read_text(encoding="utf-8"))
    except (OSError, json.JSONDecodeError) as exc:
        print(f"ERROR: cannot read valid JSON from {path}: {exc}", file=sys.stderr)
        return 2

    errors = validate_run(data)
    if errors:
        for error in errors:
            print(f"ERROR: {error}", file=sys.stderr)
        return 1

    activity = data["activity"]
    print(
        "OK: "
        f"{activity['correct_task_count']}/{activity['multiplication_task_count']} correct; "
        f"{activity['conversion_prompt_count']} base prompts; "
        f"peak {activity['highest_displayed_points']} points; "
        f"{activity['score_reset_count']} score resets."
    )
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
