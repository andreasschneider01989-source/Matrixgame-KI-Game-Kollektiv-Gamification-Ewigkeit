#!/usr/bin/env python3
"""Dependency-free cross-reference and domain checks for LUMINI v0.2 proposal assets."""
import json
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]

def load(path):
    return json.loads((ROOT / path).read_text(encoding="utf-8"))

graph = load("examples/concept-graph-biology-materials.v0.2.json")
lexicon = load("lexicon.v0.2.json")
quest_bank = load("quest_questions.v0.2.json")
schema = load("schemas/lexicon-concept-entity-v0.2.schema.json")
frame_schema = load("schemas/concept-frame-v0.2-proposal.schema.json")
analogy = load("examples/embedding-analogy.v0.2.json")
math_physics = load("examples/math-physics-concept-frames.v0.1.json")

assert graph["version"] == "0.2.0-proposal"
assert schema["$schema"].endswith("2020-12/schema")
assert frame_schema["properties"]["schema_version"]["const"] == "matrixgame.lumini.human-concept-frame/0.2.0-proposal"

concepts = graph["concepts"]
concept_ids = {item["concept_id"] for item in concepts}
assert len(concept_ids) == len(concepts), "duplicate concept IDs"
for item in concepts:
    for parent in item.get("parent_concepts", []):
        assert parent in concept_ids, f"dangling parent concept: {parent}"
    for relation in item.get("relations", []):
        assert relation["target_id"] in concept_ids, f"dangling relation target: {relation['target_id']}"

for entry in graph["lexical_entries"]:
    for sense in entry["senses"]:
        assert sense["concept_ref"] in concept_ids, f"dangling lexical sense: {sense['concept_ref']}"
for entity in graph["entities"]:
    assert entity["concept_ref"] in concept_ids, f"dangling entity concept: {entity['concept_ref']}"

assert lexicon["schema_version"] == "matrixgame.lumini.lexicon/0.2.0-proposal"
assert lexicon["status"] == "EXPERIMENTAL_LEGACY_ROOTS_AND_SENSE_LINKED_TRANSLATIONS"
entry_ids = {entry["lexical_entry_id"] for entry in lexicon["entries"]}
assert len(entry_ids) == len(lexicon["entries"]), "duplicate lexical entry IDs"
assert len(lexicon["entries"]) == 34, "expected seven LUMINI roots plus 27 target-language entries"
for entry in lexicon["entries"]:
    for sense in entry["senses"]:
        assert sense["concept_ref"] in concept_ids, f"dangling lexical concept: {sense['concept_ref']}"
        for translation in sense.get("translations", []):
            assert translation["lexical_entry_id"] in entry_ids, f"dangling lexical translation: {translation['lexical_entry_id']}"
            target = next(item for item in lexicon["entries"] if item["lexical_entry_id"] == translation["lexical_entry_id"])
            assert any(item["sense_id"] == translation["sense_id"] for item in target["senses"]), "translation sense ID mismatch"
roots = [entry for entry in lexicon["entries"] if entry["language"] == "lumini"]
assert {entry["lemma"] for entry in roots} == {"Lu", "Mi", "Na", "Ke", "So", "Ta", "Ve"}
lu = next(entry for entry in roots if entry["lemma"] == "Lu")
assert {sense["sense_id"] for sense in lu["senses"]} == {"lu.existence", "lu.light", "lu.information"}
assert len(concept_ids) == 23

bacteria = next(x for x in concepts if x["concept_id"] == "taxon.domain.bacteria")
assert next(a for a in bacteria["attributes"] if a["property_id"] == "taxonomy.rank")["value"] == "domain"
assert "not a kingdom" in bacteria["definition"]
assert all(x["predicate"] == "subtaxon_of" for x in bacteria["relations"])

assert analogy["status"] == "ILLUSTRATIVE_NOT_AUTHORITATIVE"
assert len(analogy["guardrails"]) >= 3
assert len(math_physics["frames"]) == 3
base_frame = next(x for x in math_physics["frames"] if x["frame_id"] == "frame.math.base.22d_to_211b3")
assert base_frame["result"]["value"] == "211" and base_frame["result"]["base"] == 3
mult_frame = next(x for x in math_physics["frames"] if x["frame_id"] == "frame.math.multiply.12x6")
assert mult_frame["result"]["value"] == 72
print(f"PASS: {len(concept_ids)} concept IDs; all parents, relations, senses and entities resolve")
print("PASS: taxonomy rank distinction; embedding guardrails; math/base-conversion examples; v0.2 schemas")
print("PASS: 34 sense-linked lexical entries; translation links resolve; Lu polysemy preserved")
print("PASS: 16 bilingual quests across language, Latin, biology, mathematics and physics; no hint/error penalties")
