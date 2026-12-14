"""Local, dependency-free research desk for Matrixgame knowledge graphs.

The desk creates and checks local knowledge records. It never calls an LLM,
fetches a URL, executes submitted code, or publishes data automatically.
"""
from __future__ import annotations

import argparse
import copy
import json
import os
import re
import sys
import tempfile
from collections import Counter
from datetime import date, datetime, timezone
from pathlib import Path
from typing import Any
from urllib.parse import urlparse


SCHEMA_VERSION = "1.0.0"
CARD_TYPES = (
    "BELIEF", "VALUE", "WELTSATZ", "FACT", "MODEL", "HYPOTHESIS",
    "FORECAST", "LEGEND", "PROPHECY", "FICTION", "OPEN",
)
TESTABILITY = ("empirical", "normative", "interpretive", "fictional", "forecast", "undetermined")
ASSESSMENTS = ("not_assessed", "not_applicable", "low", "medium", "high")
STATUSES = ("draft", "in_review", "accepted", "rejected", "superseded")
PRIVACY = ("public", "private", "restricted")
SOURCE_TYPES = ("primary", "peer_reviewed", "official", "reference_work", "community", "other")
RELATION_TYPES = (
    "supports", "contradicts", "qualifies", "derives_from", "inspires",
    "implements", "measured_by", "supersedes",
)
NON_EMPIRICAL_TYPES = {"BELIEF", "VALUE", "LEGEND", "PROPHECY", "FICTION"}
CARD_FIELDS = {
    "id", "type", "statement", "interpretation", "scope", "testability",
    "assessment", "uncertainty_notes", "assumptions", "counterevidence",
    "test_plan", "falsification_criteria", "time_horizon", "source_refs",
    "tags", "status", "privacy", "created_at", "updated_at", "supersedes",
}
SOURCE_FIELDS = {
    "title", "url", "publisher", "publication_date", "accessed_date",
    "source_type", "notes",
}
RELATION_FIELDS = {"id", "from", "to", "relation_type", "rationale", "source_refs"}
ID_PATTERN = re.compile(r"^[A-Za-z0-9._:-]{1,120}$")


def utc_timestamp() -> str:
    """Return a timezone-aware RFC 3339 timestamp."""
    return datetime.now(timezone.utc).isoformat(timespec="seconds").replace("+00:00", "Z")


def create_graph(graph_id: str, title: str, description: str = "", now: str | None = None) -> dict[str, Any]:
    timestamp = now or utc_timestamp()
    graph: dict[str, Any] = {
        "schema_version": SCHEMA_VERSION,
        "graph_id": graph_id,
        "title": title,
        "updated_at": timestamp,
        "cards": [],
        "relations": [],
    }
    if description:
        graph["description"] = description
    errors = validate_graph(graph)
    if errors:
        raise ValueError("; ".join(errors))
    return graph


def default_testability(card_type: str) -> str:
    if card_type == "FICTION":
        return "fictional"
    if card_type == "FORECAST":
        return "forecast"
    if card_type == "VALUE":
        return "normative"
    if card_type in {"BELIEF", "LEGEND", "PROPHECY"}:
        return "interpretive"
    if card_type in {"FACT", "WELTSATZ", "MODEL", "HYPOTHESIS"}:
        return "empirical"
    return "undetermined"


def create_card(
    card_id: str,
    card_type: str,
    statement: str,
    *,
    interpretation: str = "",
    scope: str = "",
    testability: str | None = None,
    assessment: str | None = None,
    uncertainty_notes: str = "",
    assumptions: tuple[str, ...] = (),
    counterevidence: tuple[str, ...] = (),
    test_plan: str = "",
    falsification_criteria: str = "",
    time_horizon: str = "",
    source_refs: tuple[dict[str, str], ...] = (),
    tags: tuple[str, ...] = (),
    status: str = "draft",
    privacy: str = "private",
    now: str | None = None,
) -> dict[str, Any]:
    """Build one schema-v1 card; private and draft are the safe defaults."""
    timestamp = now or utc_timestamp()
    resolved_type = card_type.upper()
    resolved_assessment = assessment or (
        "not_applicable" if resolved_type in NON_EMPIRICAL_TYPES else "not_assessed"
    )
    card: dict[str, Any] = {
        "id": card_id,
        "type": resolved_type,
        "statement": statement,
        "testability": testability or default_testability(resolved_type),
        "assessment": resolved_assessment,
        "status": status,
        "privacy": privacy,
        "created_at": timestamp,
        "updated_at": timestamp,
    }
    optional = {
        "interpretation": interpretation,
        "scope": scope,
        "uncertainty_notes": uncertainty_notes,
        "test_plan": test_plan,
        "falsification_criteria": falsification_criteria,
        "time_horizon": time_horizon,
    }
    for key, value in optional.items():
        if value:
            card[key] = value
    if assumptions:
        card["assumptions"] = list(assumptions)
    if counterevidence:
        card["counterevidence"] = list(counterevidence)
    if source_refs:
        card["source_refs"] = [dict(source) for source in source_refs]
    if tags:
        card["tags"] = list(tags)
    return card


def create_relation(
    relation_id: str,
    source_id: str,
    target_id: str,
    relation_type: str,
    *,
    rationale: str = "",
    source_refs: tuple[str, ...] = (),
) -> dict[str, Any]:
    relation: dict[str, Any] = {
        "id": relation_id,
        "from": source_id,
        "to": target_id,
        "relation_type": relation_type,
    }
    if rationale:
        relation["rationale"] = rationale
    if source_refs:
        relation["source_refs"] = list(source_refs)
    return relation


def add_card(graph: dict[str, Any], card: dict[str, Any], now: str | None = None) -> dict[str, Any]:
    """Return a validated copy with one new card; never mutate the caller's graph."""
    errors = validate_graph(graph)
    if errors:
        raise ValueError("Existing graph is invalid: " + "; ".join(errors))
    updated = copy.deepcopy(graph)
    if any(existing["id"] == card.get("id") for existing in updated["cards"]):
        raise ValueError(f"Card ID already exists: {card.get('id')}")
    updated["cards"].append(copy.deepcopy(card))
    updated["updated_at"] = now or utc_timestamp()
    errors = validate_graph(updated)
    if errors:
        raise ValueError("; ".join(errors))
    return updated


def add_relation(
    graph: dict[str, Any], relation: dict[str, Any], now: str | None = None
) -> dict[str, Any]:
    """Return a validated copy with one new relation; never mutate the caller's graph."""
    errors = validate_graph(graph)
    if errors:
        raise ValueError("Existing graph is invalid: " + "; ".join(errors))
    updated = copy.deepcopy(graph)
    if any(existing["id"] == relation.get("id") for existing in updated["relations"]):
        raise ValueError(f"Relation ID already exists: {relation.get('id')}")
    updated["relations"].append(copy.deepcopy(relation))
    updated["updated_at"] = now or utc_timestamp()
    errors = validate_graph(updated)
    if errors:
        raise ValueError("; ".join(errors))
    return updated


def _check_string(
    value: Any, path: str, errors: list[str], *, max_length: int, allow_empty: bool = False
) -> None:
    if not isinstance(value, str):
        errors.append(f"{path}: expected string")
    elif (not allow_empty and not value.strip()) or len(value) > max_length:
        errors.append(f"{path}: expected non-empty string of at most {max_length} characters")


def _check_datetime(value: Any, path: str, errors: list[str]) -> None:
    if not isinstance(value, str):
        errors.append(f"{path}: expected timezone-aware date-time")
        return
    try:
        parsed = datetime.fromisoformat(value.replace("Z", "+00:00"))
        if parsed.tzinfo is None:
            raise ValueError("timezone missing")
    except ValueError:
        errors.append(f"{path}: expected timezone-aware ISO date-time")


def _check_date(value: Any, path: str, errors: list[str]) -> None:
    if not isinstance(value, str):
        errors.append(f"{path}: expected ISO date")
        return
    try:
        date.fromisoformat(value)
    except ValueError:
        errors.append(f"{path}: expected ISO date")


def _check_string_list(
    value: Any, path: str, errors: list[str], *, max_items: int, max_length: int, unique: bool = False
) -> None:
    if not isinstance(value, list):
        errors.append(f"{path}: expected array")
        return
    if len(value) > max_items:
        errors.append(f"{path}: too many items (maximum {max_items})")
    for index, item in enumerate(value):
        _check_string(item, f"{path}[{index}]", errors, max_length=max_length)
    if unique and all(isinstance(item, str) for item in value) and len(value) != len(set(value)):
        errors.append(f"{path}: duplicate values are not allowed")


def validate_graph(graph: Any) -> list[str]:
    """Check core v1.0.0 structure and domain invariants.

    This is a focused integrity checker, not a complete JSON Schema engine.
    """
    errors: list[str] = []
    if not isinstance(graph, dict):
        return ["$: expected JSON object"]

    required_top = {"schema_version", "graph_id", "title", "updated_at", "cards", "relations"}
    unknown_top = set(graph) - (required_top | {"description"})
    missing_top = required_top - set(graph)
    if missing_top:
        errors.append("$: missing fields " + ", ".join(sorted(missing_top)))
    if unknown_top:
        errors.append("$: unknown fields " + ", ".join(sorted(unknown_top)))
    if graph.get("schema_version") != SCHEMA_VERSION:
        errors.append("$.schema_version: unsupported schema version")
    _check_string(graph.get("graph_id"), "$.graph_id", errors, max_length=100)
    _check_string(graph.get("title"), "$.title", errors, max_length=200)
    if "description" in graph:
        _check_string(graph["description"], "$.description", errors, max_length=2000, allow_empty=True)
    if "updated_at" in graph:
        _check_datetime(graph["updated_at"], "$.updated_at", errors)

    cards = graph.get("cards")
    if not isinstance(cards, list):
        errors.append("$.cards: expected array")
        cards = []
    card_ids: set[str] = set()
    for index, card in enumerate(cards):
        path = f"$.cards[{index}]"
        if not isinstance(card, dict):
            errors.append(f"{path}: expected object")
            continue
        required = {
            "id", "type", "statement", "testability", "assessment",
            "status", "privacy", "created_at", "updated_at",
        }
        missing = required - set(card)
        unknown = set(card) - CARD_FIELDS
        if missing:
            errors.append(f"{path}: missing fields " + ", ".join(sorted(missing)))
        if unknown:
            errors.append(f"{path}: unknown fields " + ", ".join(sorted(unknown)))
        card_id = card.get("id")
        _check_string(card_id, f"{path}.id", errors, max_length=120)
        if isinstance(card_id, str):
            if not ID_PATTERN.fullmatch(card_id):
                errors.append(f"{path}.id: invalid identifier")
            if card_id in card_ids:
                errors.append(f"{path}.id: duplicate identifier")
            card_ids.add(card_id)
        _check_string(card.get("statement"), f"{path}.statement", errors, max_length=2000)
        _check_choice(card.get("type"), CARD_TYPES, f"{path}.type", errors)
        _check_choice(card.get("testability"), TESTABILITY, f"{path}.testability", errors)
        _check_choice(card.get("assessment"), ASSESSMENTS, f"{path}.assessment", errors)
        _check_choice(card.get("status"), STATUSES, f"{path}.status", errors)
        _check_choice(card.get("privacy"), PRIVACY, f"{path}.privacy", errors)
        if card.get("type") in NON_EMPIRICAL_TYPES and card.get("assessment") != "not_applicable":
            errors.append(f"{path}.assessment: must be not_applicable for this card type")
        if card.get("type") == "FICTION" and card.get("testability") != "fictional":
            errors.append(f"{path}.testability: FICTION cards must be fictional")
        if card.get("type") == "FORECAST" and card.get("testability") != "forecast":
            errors.append(f"{path}.testability: FORECAST cards must be forecast")
        for field, max_length in (
            ("interpretation", 2000), ("scope", 1000), ("uncertainty_notes", 2000),
            ("test_plan", 2000), ("falsification_criteria", 2000), ("time_horizon", 200),
        ):
            if field in card:
                _check_string(card[field], f"{path}.{field}", errors, max_length=max_length, allow_empty=True)
        for field in ("created_at", "updated_at"):
            if field in card:
                _check_datetime(card[field], f"{path}.{field}", errors)
        for field in ("assumptions", "counterevidence"):
            if field in card:
                _check_string_list(card[field], f"{path}.{field}", errors, max_items=30, max_length=1000)
        if "tags" in card:
            _check_string_list(card["tags"], f"{path}.tags", errors, max_items=30, max_length=80, unique=True)
        if "supersedes" in card:
            _check_string_list(card["supersedes"], f"{path}.supersedes", errors, max_items=20, max_length=120)
        if "source_refs" in card:
            refs = card["source_refs"]
            if not isinstance(refs, list):
                errors.append(f"{path}.source_refs: expected array")
            else:
                if len(refs) > 30:
                    errors.append(f"{path}.source_refs: too many items (maximum 30)")
                for source_index, source in enumerate(refs):
                    source_path = f"{path}.source_refs[{source_index}]"
                    if not isinstance(source, dict):
                        errors.append(f"{source_path}: expected object")
                        continue
                    missing_source = {"title", "url", "source_type"} - set(source)
                    unknown_source = set(source) - SOURCE_FIELDS
                    if missing_source:
                        errors.append(f"{source_path}: missing fields " + ", ".join(sorted(missing_source)))
                    if unknown_source:
                        errors.append(f"{source_path}: unknown fields " + ", ".join(sorted(unknown_source)))
                    _check_string(source.get("title"), f"{source_path}.title", errors, max_length=300)
                    url = source.get("url")
                    _check_string(url, f"{source_path}.url", errors, max_length=2000)
                    if isinstance(url, str):
                        parsed_url = urlparse(url)
                        if not parsed_url.scheme or not (parsed_url.netloc or parsed_url.path):
                            errors.append(f"{source_path}.url: expected absolute URI")
                    _check_choice(source.get("source_type"), SOURCE_TYPES, f"{source_path}.source_type", errors)
                    for field, max_length in (("publisher", 200), ("notes", 1000)):
                        if field in source:
                            _check_string(source[field], f"{source_path}.{field}", errors, max_length=max_length, allow_empty=True)
                    for field in ("publication_date", "accessed_date"):
                        if field in source:
                            _check_date(source[field], f"{source_path}.{field}", errors)

    relations = graph.get("relations")
    if not isinstance(relations, list):
        errors.append("$.relations: expected array")
        relations = []
    relation_ids: set[str] = set()
    for index, relation in enumerate(relations):
        path = f"$.relations[{index}]"
        if not isinstance(relation, dict):
            errors.append(f"{path}: expected object")
            continue
        missing = {"id", "from", "to", "relation_type"} - set(relation)
        unknown = set(relation) - RELATION_FIELDS
        if missing:
            errors.append(f"{path}: missing fields " + ", ".join(sorted(missing)))
        if unknown:
            errors.append(f"{path}: unknown fields " + ", ".join(sorted(unknown)))
        relation_id = relation.get("id")
        _check_string(relation_id, f"{path}.id", errors, max_length=120)
        if isinstance(relation_id, str):
            if not ID_PATTERN.fullmatch(relation_id):
                errors.append(f"{path}.id: invalid identifier")
            if relation_id in relation_ids:
                errors.append(f"{path}.id: duplicate identifier")
            relation_ids.add(relation_id)
        for field in ("from", "to"):
            endpoint = relation.get(field)
            _check_string(endpoint, f"{path}.{field}", errors, max_length=120)
            if isinstance(endpoint, str) and endpoint not in card_ids:
                errors.append(f"{path}.{field}: unknown card ID {endpoint}")
        _check_choice(relation.get("relation_type"), RELATION_TYPES, f"{path}.relation_type", errors)
        if "rationale" in relation:
            _check_string(relation["rationale"], f"{path}.rationale", errors, max_length=1000, allow_empty=True)
        if "source_refs" in relation:
            _check_string_list(relation["source_refs"], f"{path}.source_refs", errors, max_items=30, max_length=120)
    return errors


def _check_choice(value: Any, choices: tuple[str, ...], path: str, errors: list[str]) -> None:
    if value not in choices:
        errors.append(f"{path}: expected one of {', '.join(choices)}")


def read_graph(path: str | Path) -> dict[str, Any]:
    file_path = Path(path)
    try:
        data = json.loads(file_path.read_text(encoding="utf-8"))
    except FileNotFoundError as exc:
        raise ValueError(f"Graph file not found: {file_path}") from exc
    except json.JSONDecodeError as exc:
        raise ValueError(f"Invalid JSON in {file_path}: {exc}") from exc
    if not isinstance(data, dict):
        raise ValueError("Graph file must contain a JSON object")
    return data


def load_graph(path: str | Path) -> dict[str, Any]:
    graph = read_graph(path)
    errors = validate_graph(graph)
    if errors:
        raise ValueError("Graph integrity check failed: " + "; ".join(errors[:8]))
    return graph


def write_graph(path: str | Path, graph: dict[str, Any]) -> None:
    errors = validate_graph(graph)
    if errors:
        raise ValueError("Refusing to write invalid graph: " + "; ".join(errors[:8]))
    target = Path(path)
    target.parent.mkdir(parents=True, exist_ok=True)
    payload = json.dumps(graph, ensure_ascii=False, indent=2) + "\n"
    file_descriptor, temporary_name = tempfile.mkstemp(
        prefix=f".{target.name}.", suffix=".tmp", dir=str(target.parent)
    )
    try:
        with os.fdopen(file_descriptor, "w", encoding="utf-8", newline="\n") as handle:
            handle.write(payload)
            handle.flush()
            os.fsync(handle.fileno())
        os.replace(temporary_name, target)
    except Exception:
        try:
            os.unlink(temporary_name)
        except FileNotFoundError:
            pass
        raise


def graph_summary(graph: dict[str, Any]) -> dict[str, Any]:
    return {
        "graph_id": graph["graph_id"],
        "title": graph["title"],
        "cards": len(graph["cards"]),
        "relations": len(graph["relations"]),
        "by_type": dict(sorted(Counter(card["type"] for card in graph["cards"]).items())),
        "by_status": dict(sorted(Counter(card["status"] for card in graph["cards"]).items())),
        "by_privacy": dict(sorted(Counter(card["privacy"] for card in graph["cards"]).items())),
    }


def _parser() -> argparse.ArgumentParser:
    parser = argparse.ArgumentParser(
        prog="matrixgame-research",
        description="Local evidence-aware Matrixgame Research Desk (no network or LLM calls).",
    )
    commands = parser.add_subparsers(dest="command", required=True)

    init_parser = commands.add_parser("init", help="create a local empty knowledge graph")
    init_parser.add_argument("--path", required=True)
    init_parser.add_argument("--graph-id", default="matrixgame-research-local")
    init_parser.add_argument("--title", required=True)
    init_parser.add_argument("--description", default="")
    init_parser.add_argument("--overwrite", action="store_true")

    add_parser = commands.add_parser("add", help="add one draft knowledge card")
    add_parser.add_argument("--path", required=True)
    add_parser.add_argument("--id", required=True)
    add_parser.add_argument("--type", dest="card_type", choices=CARD_TYPES, required=True)
    add_parser.add_argument("--statement", required=True)
    add_parser.add_argument("--interpretation", default="")
    add_parser.add_argument("--scope", default="")
    add_parser.add_argument("--testability", choices=TESTABILITY)
    add_parser.add_argument("--assessment", choices=ASSESSMENTS)
    add_parser.add_argument("--status", choices=STATUSES, default="draft")
    add_parser.add_argument("--privacy", choices=PRIVACY, default="private")
    add_parser.add_argument("--uncertainty-notes", default="")
    add_parser.add_argument("--test-plan", default="")
    add_parser.add_argument("--falsification-criteria", default="")
    add_parser.add_argument("--time-horizon", default="")
    add_parser.add_argument("--assumption", action="append", default=[])
    add_parser.add_argument("--counterevidence", action="append", default=[])
    add_parser.add_argument("--tag", action="append", default=[])
    add_parser.add_argument("--source-title")
    add_parser.add_argument("--source-url")
    add_parser.add_argument("--source-type", choices=SOURCE_TYPES)
    add_parser.add_argument("--source-publisher", default="")
    add_parser.add_argument("--source-publication-date")
    add_parser.add_argument("--source-accessed-date")
    add_parser.add_argument("--source-notes", default="")

    relation_parser = commands.add_parser("relate", help="connect two existing cards")
    relation_parser.add_argument("--path", required=True)
    relation_parser.add_argument("--id", required=True)
    relation_parser.add_argument("--from", dest="source_id", required=True)
    relation_parser.add_argument("--to", dest="target_id", required=True)
    relation_parser.add_argument("--relation-type", choices=RELATION_TYPES, required=True)
    relation_parser.add_argument("--rationale", default="")

    validate_parser = commands.add_parser("validate", help="check graph integrity")
    validate_parser.add_argument("--path", required=True)

    summary_parser = commands.add_parser("summary", help="summarize the local graph")
    summary_parser.add_argument("--path", required=True)
    return parser


def main(argv: list[str] | None = None) -> int:
    args = _parser().parse_args(argv)
    try:
        if args.command == "init":
            target = Path(args.path)
            if target.exists() and not args.overwrite:
                raise ValueError(f"File already exists; use --overwrite to replace it: {target}")
            graph = create_graph(args.graph_id, args.title, args.description)
            write_graph(target, graph)
            print(f"Created local graph: {target}")
            return 0

        if args.command == "add":
            graph = load_graph(args.path)
            source_fields = (args.source_title, args.source_url, args.source_type)
            source_refs: tuple[dict[str, str], ...] = ()
            if any(source_fields):
                if not all(source_fields):
                    raise ValueError("A source requires --source-title, --source-url and --source-type together")
                source: dict[str, str] = {
                    "title": args.source_title,
                    "url": args.source_url,
                    "source_type": args.source_type,
                }
                if args.source_publisher:
                    source["publisher"] = args.source_publisher
                if args.source_publication_date:
                    source["publication_date"] = args.source_publication_date
                source["accessed_date"] = args.source_accessed_date or date.today().isoformat()
                if args.source_notes:
                    source["notes"] = args.source_notes
                source_refs = (source,)
            card = create_card(
                args.id, args.card_type, args.statement,
                interpretation=args.interpretation,
                scope=args.scope,
                testability=args.testability,
                assessment=args.assessment,
                uncertainty_notes=args.uncertainty_notes,
                assumptions=tuple(args.assumption),
                counterevidence=tuple(args.counterevidence),
                test_plan=args.test_plan,
                falsification_criteria=args.falsification_criteria,
                time_horizon=args.time_horizon,
                source_refs=source_refs,
                tags=tuple(args.tag),
                status=args.status,
                privacy=args.privacy,
            )
            write_graph(args.path, add_card(graph, card))
            print(f"Added {card['id']} ({card['type']}, {card['status']}, {card['privacy']})")
            return 0

        if args.command == "relate":
            graph = load_graph(args.path)
            relation = create_relation(
                args.id, args.source_id, args.target_id, args.relation_type,
                rationale=args.rationale,
            )
            write_graph(args.path, add_relation(graph, relation))
            print(f"Added relation {relation['id']}: {relation['from']} {relation['relation_type']} {relation['to']}")
            return 0

        if args.command == "validate":
            graph = read_graph(args.path)
            errors = validate_graph(graph)
            if errors:
                print("\n".join(errors), file=sys.stderr)
                return 1
            print("OK: core graph integrity checks passed (not a full JSON Schema validation).")
            return 0

        if args.command == "summary":
            graph = load_graph(args.path)
            print(json.dumps(graph_summary(graph), ensure_ascii=False, indent=2))
            return 0
    except (OSError, ValueError) as exc:
        print(f"ERROR: {exc}", file=sys.stderr)
        return 1
    return 2


if __name__ == "__main__":
    raise SystemExit(main())
