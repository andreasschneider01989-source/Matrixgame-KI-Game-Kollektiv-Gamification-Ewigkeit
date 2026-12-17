import json
from pathlib import Path


ROOT = Path(__file__).resolve().parents[1]
PROTOCOL = ROOT / "matrixgame-protocol"


def load_knowledge_graph():
    schema = json.loads((PROTOCOL / "knowledge-graph.schema.json").read_text(encoding="utf-8"))
    graph = json.loads((PROTOCOL / "knowledge-graph.example.json").read_text(encoding="utf-8"))
    return schema, graph


def test_knowledge_graph_schema_and_example_are_valid_json():
    schema, graph = load_knowledge_graph()
    assert schema["$schema"] == "https://json-schema.org/draft/2020-12/schema"
    assert graph["schema_version"] == "1.0.0"
    assert isinstance(graph["cards"], list)
    assert isinstance(graph["relations"], list)


def test_card_types_are_declared_by_schema():
    schema, graph = load_knowledge_graph()
    allowed = set(schema["$defs"]["card"]["properties"]["type"]["enum"])
    assert graph["cards"]
    assert all(card["type"] in allowed for card in graph["cards"])


def test_non_empirical_claims_are_not_given_evidence_scores():
    _, graph = load_knowledge_graph()
    non_empirical = {"BELIEF", "VALUE", "LEGEND", "PROPHECY", "FICTION"}
    for card in graph["cards"]:
        if card["type"] in non_empirical:
            assert card["assessment"] == "not_applicable"


def test_fiction_and_forecast_use_distinct_testability_labels():
    _, graph = load_knowledge_graph()
    for card in graph["cards"]:
        if card["type"] == "FICTION":
            assert card["testability"] == "fictional"
        if card["type"] == "FORECAST":
            assert card["testability"] == "forecast"


def test_relations_reference_existing_unique_card_ids():
    schema, graph = load_knowledge_graph()
    card_ids = [card["id"] for card in graph["cards"]]
    assert len(card_ids) == len(set(card_ids))
    allowed_relations = set(schema["$defs"]["relation"]["properties"]["relation_type"]["enum"])
    for relation in graph["relations"]:
        assert relation["from"] in card_ids
        assert relation["to"] in card_ids
        assert relation["relation_type"] in allowed_relations


def test_hawkins_review_does_not_claim_to_validate_the_entire_scale():
    _, graph = load_knowledge_graph()
    review = next(card for card in graph["cards"] if card["id"] == "fact-muscle-testing-review")
    assert "prüft nicht direkt die gesamte Hawkins-Skala" in review["statement"]
