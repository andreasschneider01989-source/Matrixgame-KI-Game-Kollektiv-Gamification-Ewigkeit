import json

import pytest

from matrixgame_science.research_desk import (
    add_card,
    add_relation,
    create_card,
    create_graph,
    create_relation,
    graph_summary,
    load_graph,
    main,
    validate_graph,
    write_graph,
)


STAMP = "2026-12-14T00:00:00Z"


def test_new_graph_is_valid_and_empty():
    graph = create_graph("demo-001", "Research Desk Demo", now=STAMP)
    assert validate_graph(graph) == []
    assert graph["cards"] == []
    assert graph["relations"] == []


def test_card_defaults_are_private_and_draft():
    card = create_card("claim-one", "HYPOTHESIS", "A testable proposal.", now=STAMP)
    assert card["privacy"] == "private"
    assert card["status"] == "draft"
    assert card["assessment"] == "not_assessed"
    assert validate_graph(create_graph_with_card(card)) == []


def test_non_empirical_cards_use_reflection_not_evidence_scores():
    belief = create_card("belief-one", "BELIEF", "A metaphysical interpretation.", now=STAMP)
    fiction = create_card("fiction-one", "FICTION", "A fictional scenario.", now=STAMP)
    assert belief["assessment"] == "not_applicable"
    assert fiction["assessment"] == "not_applicable"
    assert fiction["testability"] == "fictional"


def test_forecast_uses_forecast_testability():
    forecast = create_card("forecast-one", "FORECAST", "A scenario projection.", now=STAMP)
    assert forecast["testability"] == "forecast"
    assert validate_graph(create_graph_with_card(forecast)) == []


def test_adding_a_card_does_not_mutate_original_graph():
    graph = create_graph("demo-002", "Immutability", now=STAMP)
    card = create_card("claim-two", "MODEL", "A simplified representation.", now=STAMP)
    updated = add_card(graph, card, now=STAMP)
    assert graph["cards"] == []
    assert len(updated["cards"]) == 1
    assert validate_graph(updated) == []


def test_duplicate_ids_are_rejected():
    graph = create_graph("demo-003", "Duplicate IDs", now=STAMP)
    card = create_card("same-id", "OPEN", "An open question.", now=STAMP)
    graph = add_card(graph, card, now=STAMP)
    with pytest.raises(ValueError, match="already exists"):
        add_card(graph, card, now=STAMP)


def test_relations_require_existing_cards_and_are_traceable():
    graph = create_graph("demo-004", "Relations", now=STAMP)
    first = create_card("claim-a", "HYPOTHESIS", "First claim.", now=STAMP)
    second = create_card("claim-b", "FACT", "Second claim.", now=STAMP)
    graph = add_card(graph, first, now=STAMP)
    graph = add_card(graph, second, now=STAMP)
    relation = create_relation("rel-a", "claim-a", "claim-b", "qualifies", rationale="Scope differs.")
    graph = add_relation(graph, relation, now=STAMP)
    assert validate_graph(graph) == []
    assert graph["relations"][0]["to"] == "claim-b"


def test_unknown_relation_endpoint_is_rejected():
    graph = create_graph("demo-005", "Broken relation", now=STAMP)
    card = create_card("claim-c", "OPEN", "Question.", now=STAMP)
    graph = add_card(graph, card, now=STAMP)
    relation = create_relation("rel-b", "claim-c", "missing", "supports")
    with pytest.raises(ValueError, match="unknown card ID"):
        add_relation(graph, relation, now=STAMP)


def test_source_reference_is_validated():
    graph = create_graph("demo-006", "Sources", now=STAMP)
    card = create_card(
        "source-backed",
        "FACT",
        "A sourced claim.",
        source_refs=({
            "title": "Official reference",
            "url": "https://example.org/reference",
            "source_type": "official",
            "accessed_date": "2026-12-14",
        },),
        now=STAMP,
    )
    assert validate_graph(add_card(graph, card, now=STAMP)) == []


def test_write_and_load_round_trip_is_atomic_and_valid(tmp_path):
    path = tmp_path / "nested" / "research.json"
    graph = create_graph("demo-007", "Round trip", now=STAMP)
    card = create_card("private-note", "OPEN", "Keep this local.", now=STAMP)
    graph = add_card(graph, card, now=STAMP)
    write_graph(path, graph)
    assert load_graph(path) == graph
    assert json.loads(path.read_text(encoding="utf-8"))["cards"][0]["privacy"] == "private"
    assert list(path.parent.glob("*.tmp")) == []


def test_validate_reports_duplicate_card_ids():
    graph = create_graph("demo-008", "Invalid graph", now=STAMP)
    card = create_card("repeated", "OPEN", "One.", now=STAMP)
    graph["cards"] = [card, dict(card)]
    errors = validate_graph(graph)
    assert any("duplicate identifier" in error for error in errors)


def test_summary_counts_cards_privacy_and_relations():
    graph = create_graph("demo-009", "Summary", now=STAMP)
    graph = add_card(graph, create_card("one", "MODEL", "Model.", now=STAMP), now=STAMP)
    graph = add_card(graph, create_card("two", "OPEN", "Question.", privacy="public", now=STAMP), now=STAMP)
    result = graph_summary(graph)
    assert result["cards"] == 2
    assert result["by_privacy"] == {"private": 1, "public": 1}
    assert result["by_type"] == {"MODEL": 1, "OPEN": 1}


def create_graph_with_card(card):
    graph = create_graph("test-helper", "Helper graph", now=STAMP)
    return add_card(graph, card, now=STAMP)


def test_cli_init_add_validate_summary(tmp_path, capsys):
    path = tmp_path / "research.json"
    assert main(["init", "--path", str(path), "--title", "CLI Test"]) == 0
    assert main([
        "add", "--path", str(path), "--id", "water-cycle", "--type", "HYPOTHESIS",
        "--statement", "A simplified water-cycle model.",
        "--scope", "Synthetic teaching example",
        "--test-plan", "Compare mass balance across ticks.",
        "--tag", "gaia",
    ]) == 0
    assert main(["validate", "--path", str(path)]) == 0
    assert main(["summary", "--path", str(path)]) == 0
    assert "core graph integrity checks passed" in capsys.readouterr().out
    assert load_graph(path)["cards"][0]["privacy"] == "private"


def test_cli_refuses_overwrite_without_explicit_flag(tmp_path):
    path = tmp_path / "existing.json"
    path.write_text("{}", encoding="utf-8")
    assert main(["init", "--path", str(path), "--title", "No overwrite"]) == 1


def test_research_desk_contract_constants_match_protocol_schema():
    from pathlib import Path
    from matrixgame_science import research_desk

    root = Path(__file__).resolve().parents[1]
    schema = json.loads((root / "matrixgame-protocol" / "knowledge-graph.schema.json").read_text(encoding="utf-8"))
    card = schema["$defs"]["card"]
    relation = schema["$defs"]["relation"]
    source = card["properties"]["source_refs"]["items"]["properties"]

    assert set(research_desk.CARD_TYPES) == set(card["properties"]["type"]["enum"])
    assert set(research_desk.TESTABILITY) == set(card["properties"]["testability"]["enum"])
    assert set(research_desk.ASSESSMENTS) == set(card["properties"]["assessment"]["enum"])
    assert set(research_desk.STATUSES) == set(card["properties"]["status"]["enum"])
    assert set(research_desk.PRIVACY) == set(card["properties"]["privacy"]["enum"])
    assert set(research_desk.CARD_FIELDS) == set(card["properties"])
    assert set(research_desk.SOURCE_TYPES) == set(source["source_type"]["enum"])
    assert set(research_desk.SOURCE_FIELDS) == set(source)
    assert set(research_desk.RELATION_TYPES) == set(relation["properties"]["relation_type"]["enum"])
    assert set(research_desk.RELATION_FIELDS) == set(relation["properties"])
