#!/usr/bin/env python3
"""Dependency-free checks for the experimental LUMINI human-language records."""
import json
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]

def load(name):
    return json.loads((ROOT / name).read_text(encoding="utf-8"))

roots = load("roots.v0.1.json")
morph = load("morphology.v0.1.json")
phrases = load("phrase_translations.v0.1.json")
rules = load("quest_rules.v0.1.json")
questions = load("quest_questions.v0.1.json")
concept_schema = load("concept-frame.schema.json")

assert {r["form"] for r in roots["roots"]} == {"Lu", "Mi", "Na", "Ke", "So", "Ta", "Ve"}
assert len({r["id"] for r in roots["roots"]}) == 7
lu = next(r for r in roots["roots"] if r["form"] == "Lu")
assert {g["sense_id"] for g in lu["glosses"]} == {"lu.existence", "lu.light", "lu.information"}
endings = morph["derivational_endings"]
assert [e["form"] for e in endings] == ["-a", "-e", "-o", "-i", "-u"]
assert len({e["form"] for e in endings}) == 5
assert {e["form"] for e in morph["inflectional_endings"]} == {"-s", "-t", "-n"}
assert rules["xp"]["incorrect_answer_penalty"] == 0
assert rules["xp"]["hint_use_penalty"] == 0
assert [g["id"] for g in rules["maturity_gates"]] == ["G0", "G1", "G2", "G3", "G4"]
assert [c["id"] for c in rules["change_effort"]] == ["C0", "C1", "C2", "C3", "C4"]
assert [d["id"] for d in rules["dependency_criticality"]] == ["D0", "D1", "D2", "D3", "D4"]
assert len(phrases["phrases"]) == 5
for phrase in phrases["phrases"]:
    assert set(phrase["translations"]) == {"de", "en", "la"}
    assert all(phrase["frame"][key] for key in ("subject", "predicate", "object"))
assert len({q["id"] for q in questions["questions"]}) == len(questions["questions"])
for q in questions["questions"]:
    assert q["status"] in {"FOUNDATION", "PROPOSED_RULE", "PROPOSED_INTERFACE"}
    assert set(q["question"]) == {"de", "en"}
assert concept_schema["properties"]["language_layer_version"]["const"] == "0.1.0"
print(f"PASS: {len(roots['roots'])} roots, {len(endings)} word-class endings, {len(phrases['phrases'])} phrase maps, {len(questions['questions'])} quest questions")
print("PASS: Lu polysemy, XP privacy/governance, change and dependency classes, ConceptFrame contract")
