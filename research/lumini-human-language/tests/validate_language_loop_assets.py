#!/usr/bin/env python3
"""Dependency-free checks for the Language Loop recovery proposal."""
from __future__ import annotations

import json
import re
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]


def load_json(path: Path):
    with path.open("r", encoding="utf-8") as handle:
        return json.load(handle)


def main() -> None:
    roots = load_json(ROOT / "roots.v0.1.json")
    expected_roots = {"Lu", "Mi", "Na", "Ke", "So", "Ta", "Ve"}
    actual_roots = {item["form"] for item in roots["roots"]}
    assert actual_roots == expected_roots, (actual_roots, expected_roots)

    lexicon = load_json(ROOT / "examples" / "lexicon-seed-de-en-la-ro.v0.1.json")
    required_languages = {"de", "en", "la", "ro"}
    assert set(lexicon["language_tags"]) == required_languages
    assert lexicon["status"].startswith("PROPOSED")
    entries = lexicon["entries"]
    concept_ids = [item["concept_id"] for item in entries]
    sense_ids = [item["sense_id"] for item in entries]
    assert len(concept_ids) == len(set(concept_ids))
    assert len(sense_ids) == len(set(sense_ids))
    assert len(entries) >= 18
    root_ids = {item["id"] for item in roots["roots"]}
    for item in entries:
        assert set(item["translations"]) == required_languages, item["concept_id"]
        if "lumini_root_id" in item:
            assert item["lumini_root_id"] in root_ids
        assert item["review_status"] == "PROPOSED"
    ro_text = " ".join(
        item["translations"]["ro"]["lemma"] for item in entries
    )
    assert all(char in ro_text for char in "ăâîșț"), ro_text
    for phrase in lexicon["phrase_maps"]:
        assert set(phrase["translations"]) == required_languages
        assert phrase["semantic_frame"]["subject"]
        assert phrase["semantic_frame"]["predicate"]
        assert phrase["semantic_frame"]["object"]

    quest_data = load_json(ROOT / "examples" / "language-signal-quests.v0.1.json")
    quests = quest_data["quests"]
    quest_ids = [item["id"] for item in quests]
    assert len(quest_ids) == len(set(quest_ids))
    assert len(quests) >= 8
    assert quest_data["rules"]["incorrect_answer_penalty"] == 0
    assert quest_data["rules"]["hint_penalty"] == 0
    assert quest_data["rules"]["stopping_penalty"] == 0
    for item in quests:
        assert item["prompt_de"] and item["prompt_en"]
        assert item["penalty_on_incorrect"] == 0
        assert item["xp"] >= 0
        assert item["success_criteria"]

    cross_game = load_json(ROOT / "examples" / "cross-game-transfer-quests.v0.1.json")
    cross_quests = cross_game["quests"]
    cross_ids = [item["id"] for item in cross_quests]
    assert len(cross_ids) == len(set(cross_ids))
    assert len(cross_quests) >= 8
    assert cross_game["status"] == "PROPOSED"
    scoring = cross_game["scoring_policy"]
    assert scoring["hint_penalty"] == 0
    assert scoring["incorrect_attempt_penalty"] == 0
    assert scoring["speed_bonus"] is False
    for item in cross_quests:
        assert item["prompt_de"] and item["prompt_en"]
        assert item["status"] == "PROPOSED"
        assert item["domains"]
        assert item["success"]
        assert item["transfer"]
    expected_concepts = {
        "graph_connectivity", "search_and_planning", "constraint_satisfaction",
        "conservation_laws", "feedback_control", "evidence_and_uncertainty",
        "resource_loops", "explanation_and_calibration",
    }
    assert {item["concept"] for item in cross_quests} == expected_concepts

    sql = (ROOT / "sql" / "matrixgame_knowledge_projection.v0.1.sql").read_text(encoding="utf-8")
    sql_upper = re.sub(r"\s+", " ", sql.upper())
    required_tables = [
        "SOURCE_RECORD", "CONCEPT", "LEXICAL_ENTRY", "LEXICAL_SENSE",
        "TRANSLATION_CANDIDATE", "GRAMMAR_RULE", "RELATION_EDGE",
        "SIGNAL_FRAME", "SIGNAL_SEGMENT", "FEATURE_MEASUREMENT",
        "INTERPRETATION", "QUEST", "QUEST_RUN", "QUEST_EVENT",
        "EVALUATION_RECEIPT",
    ]
    for table in required_tables:
        assert f"CREATE TABLE IF NOT EXISTS {table}" in sql_upper, table
    assert "PRAGMA FOREIGN_KEYS = ON" in sql_upper
    assert "QUEST_EVENT_NO_UPDATE" in sql_upper
    assert "QUEST_EVENT_NO_DELETE" in sql_upper
    assert "DROP TABLE" not in sql_upper
    assert "DROP DATABASE" not in sql_upper
    assert "DELETE FROM" not in sql_upper

    print(
        "PASS: legacy roots preserved; 4-language seed and Romanian diacritics checked; "
        f"{len(quests)} bilingual non-punitive quests checked; SQL projection invariants checked."
    )


if __name__ == "__main__":
    main()
