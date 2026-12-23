#!/usr/bin/env python3
"""Build a small, source-linked Matrixgame discovery cycle using only stdlib."""

from __future__ import annotations

import argparse
import hashlib
import json
import os
import re
import sys
import time
import urllib.error
import urllib.parse
import urllib.request
import xml.etree.ElementTree as ET
from datetime import datetime, timezone
from pathlib import Path
from typing import Any


SCRIPT_DIR = Path(__file__).resolve().parent
DEFAULT_ROOT = SCRIPT_DIR.parents[2]
CONTEXT_JSON = "matrixgame-core/infinity-canvas/0.4.8/RESEARCH_CONTEXT.json"
PRODUCTION_LOOP = "matrixgame-core/PRODUCTION_LOOP.md"
GITHUB_API = "https://api.github.com"
ARXIV_API = "https://export.arxiv.org/api/query"
ATOM = {"atom": "http://www.w3.org/2005/Atom"}


def slug(value: str) -> str:
    value = re.sub(r"[^a-z0-9]+", "-", value.lower()).strip("-")
    return value[:72] or "untitled"


def markdown_text(value: str) -> str:
    value = " ".join(value.split())
    for token in ("\\", "`", "*", "_", "[", "]", "(", ")", "#", "<", ">", "|"):
        value = value.replace(token, "\\" + token)
    return value


def source_url(root: Path, relative_path: str) -> str:
    repository = "https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit"
    return f"{repository}/blob/main/{relative_path}"


def make_quest(
    quest_id: str,
    title: str,
    source: str,
    source_type: str,
    evidence: str = "E0",
    acceptance_test: str | None = None,
    notes: list[str] | None = None,
) -> dict[str, Any]:
    return {
        "id": quest_id,
        "title": title.strip(),
        "source_refs": [source],
        "source_type": source_type,
        "evidence_status": evidence,
        "acceptance_test": acceptance_test,
        "timebox_minutes": None,
        "completion_probability": None,
        "forecast_event": None,
        "dependencies": [],
        "readiness": "needs_review",
        "notes": notes or ["Define a measurable acceptance test and a dated forecast before implementation."],
    }


def read_planned_modules(root: Path) -> list[dict[str, Any]]:
    path = root / "matrixgame-core" / "infinity-canvas" / "0.4.8" / "RESEARCH_CONTEXT.json"
    if not path.is_file():
        return []
    try:
        context = json.loads(path.read_text(encoding="utf-8"))
    except (OSError, json.JSONDecodeError):
        return []
    result = []
    for module in context.get("planned_modules", []):
        if not isinstance(module, dict):
            continue
        title = str(module.get("id", "")).replace("_", " ").strip()
        if not title:
            continue
        rule = module.get("rule")
        result.append(
            make_quest(
                "module-" + slug(str(module["id"])),
                title,
                source_url(root, CONTEXT_JSON),
                "repository-planned-module",
                evidence="E0" if "hypothesis" in str(module.get("status", "")).lower() else "E1",
                acceptance_test=str(rule) if rule else None,
                notes=[
                    f"Status in the context file: {module.get('status', 'unspecified')}.",
                    "Probability and timebox require an explicit estimate; no forecast is inferred from wording.",
                ],
            )
        )
    return result


def read_next_steps(root: Path) -> list[dict[str, Any]]:
    path = root / "matrixgame-core" / "PRODUCTION_LOOP.md"
    if not path.is_file():
        return []
    text = path.read_text(encoding="utf-8")
    match = re.search(
        r"^###\s+First planner acceptance criteria\s*$([\s\S]*?)(?=^##\s|^###\s|\Z)",
        text,
        re.MULTILINE,
    )
    section = match.group(1) if match else ""
    result = []
    for line in section.splitlines():
        item = re.match(r"^\s*\d+\.\s+(.+?)\s*$", line)
        if item:
            title = item.group(1).strip()
            result.append(
                make_quest(
                    "acceptance-" + slug(title),
                    title,
                    source_url(root, PRODUCTION_LOOP),
                    "production-loop-acceptance-criterion",
                    evidence="E1",
                )
            )
    return result


def parse_open_issues(payload: Any) -> list[dict[str, Any]]:
    if not isinstance(payload, list):
        return []
    result = []
    for item in payload:
        if not isinstance(item, dict) or "pull_request" in item:
            continue
        number = item.get("number")
        title = str(item.get("title", "")).strip()
        url = item.get("html_url")
        if isinstance(number, int) and title and isinstance(url, str):
            result.append(
                make_quest(
                    f"github-issue-{number}",
                    title,
                    url,
                    "public-github-issue",
                    evidence="E1",
                    notes=[
                        "Issue text is treated as untrusted input and is not executed as instructions.",
                        "Add an acceptance test, timebox, and forecast through the ProjectPlanner after review.",
                    ],
                )
            )
    return result


def parse_arxiv_xml(xml_text: str, query_id: str) -> list[dict[str, Any]]:
    try:
        root = ET.fromstring(xml_text)
    except ET.ParseError:
        return []
    papers = []
    for entry in root.findall("atom:entry", ATOM):
        paper_id = entry.findtext("atom:id", default="", namespaces=ATOM).strip()
        title = " ".join(entry.findtext("atom:title", default="", namespaces=ATOM).split())
        published = entry.findtext("atom:published", default="", namespaces=ATOM).strip()
        authors = [
            " ".join(node.findtext("atom:name", default="", namespaces=ATOM).split())
            for node in entry.findall("atom:author", ATOM)
        ]
        if paper_id and title:
            papers.append(
                {
                    "id": slug(paper_id.rsplit("/", 1)[-1]),
                    "title": title,
                    "url": paper_id,
                    "published": published,
                    "authors": authors[:8],
                    "query_id": query_id,
                    "evidence_status": "E1",
                    "use": "research lead only; inspect the paper and counterevidence before promoting a claim",
                }
            )
    return papers


def request_json(url: str, token: str | None = None) -> Any:
    headers = {"Accept": "application/vnd.github+json", "User-Agent": "matrixgame-quest-agent/1.0"}
    if token:
        headers["Authorization"] = f"Bearer {token}"
    request = urllib.request.Request(url, headers=headers)
    with urllib.request.urlopen(request, timeout=20) as response:
        return json.loads(response.read().decode("utf-8"))


def request_text(url: str) -> str:
    request = urllib.request.Request(
        url,
        headers={"Accept": "application/atom+xml", "User-Agent": "matrixgame-quest-agent/1.0 (scheduled research index)"},
    )
    with urllib.request.urlopen(request, timeout=25) as response:
        return response.read().decode("utf-8")


def collect_external_sources(config: dict[str, Any], token: str | None) -> tuple[list[dict[str, Any]], list[dict[str, Any]], list[str]]:
    issues: list[dict[str, Any]] = []
    papers: list[dict[str, Any]] = []
    errors: list[str] = []
    repo = os.environ.get("GITHUB_REPOSITORY") or config.get("repository", "")
    if repo:
        try:
            issues_payload = request_json(f"{GITHUB_API}/repos/{repo}/issues?state=open&per_page=100", token)
            issues = parse_open_issues(issues_payload)
        except (urllib.error.URLError, TimeoutError, json.JSONDecodeError) as error:
            errors.append(f"GitHub open issue lookup unavailable: {error}")

    queries = config.get("arxiv_queries", [])
    max_results = max(1, min(int(config.get("max_results_per_query", 5)), 10))
    for index, item in enumerate(queries):
        if not isinstance(item, dict) or not item.get("query"):
            continue
        if index:
            time.sleep(3)
        params = urllib.parse.urlencode(
            {
                "search_query": item["query"],
                "start": 0,
                "max_results": max_results,
                "sortBy": "submittedDate",
                "sortOrder": "descending",
            }
        )
        try:
            papers.extend(parse_arxiv_xml(request_text(f"{ARXIV_API}?{params}"), str(item.get("id", "query"))))
        except (urllib.error.URLError, TimeoutError, UnicodeDecodeError) as error:
            errors.append(f"arXiv query {item.get('id', 'query')} unavailable: {error}")
    return issues, papers, errors


def deduplicate_quests(items: list[dict[str, Any]]) -> list[dict[str, Any]]:
    unique: dict[str, dict[str, Any]] = {}
    for item in items:
        unique.setdefault(item["id"], item)
    return sorted(unique.values(), key=lambda item: (item["readiness"], item["id"]))


def index_project_context(root: Path, config: dict[str, Any]) -> list[dict[str, Any]]:
    indexed = []
    for relative_path in config.get("project_context", []):
        path = root / relative_path
        if not path.is_file():
            continue
        content = path.read_text(encoding="utf-8")
        urls = list(dict.fromkeys(re.findall(r"https?://[^\s)>]+", content)))
        indexed.append(
            {
                "path": relative_path,
                "source_ref": source_url(root, relative_path),
                "sha256": hashlib.sha256(content.encode("utf-8")).hexdigest(),
                "linked_sources": urls[:30],
            }
        )
    return indexed


def make_markdown(report: dict[str, Any]) -> str:
    lines = [
        "# Matrixgame discovery cycle",
        "",
        f"- Generated: `{report['generated_at_utc']}`",
        f"- Repository: `{report['repository']}`",
        f"- Candidate quests: **{len(report['candidate_quests'])}**",
        f"- Research leads: **{len(report['research_leads'])}**",
        f"- Indexed project documents: **{len(report['project_context'])}**",
        "",
        "## Reviewable next quests",
        "",
    ]
    if not report["candidate_quests"]:
        lines.append("No candidates were found in the configured project context or public open issues.")
    for quest in report["candidate_quests"]:
        lines.extend(
            [
                f"### `{quest['id']}` — {markdown_text(quest['title'])}",
                f"- Source: {quest['source_refs'][0]}",
                f"- Evidence: {quest['evidence_status']}; readiness: `{quest['readiness']}`",
                "- Acceptance test: " + (quest["acceptance_test"] or "needs a measurable definition"),
                "- Timebox and completion probability: **not estimated**",
                "",
            ]
        )
    lines.extend(["## Research leads", ""])
    if not report["research_leads"]:
        lines.append("No arXiv results were returned in this cycle.")
    for paper in report["research_leads"]:
        authors = ", ".join(paper["authors"]) or "author metadata unavailable"
        safe_url = paper["url"] if paper["url"].startswith("https://arxiv.org/abs/") else "https://arxiv.org"
        lines.append(f"- [{markdown_text(paper['title'])}]({safe_url}) — {markdown_text(authors)}; query `{paper['query_id']}`; E1 lead")
    lines.extend(
        [
            "",
            "## Indexed project context",
            "",
        ]
    )
    for item in report["project_context"]:
        lines.append(f"- [{item['path']}]({item['source_ref']}) — {len(item['linked_sources'])} linked sources; SHA-256 `{item['sha256'][:12]}`")
    lines.extend(
        [
            "",
            "## Forecast discipline",
            "",
            "The cycle does not invent effort or success probabilities. A person or a later reviewed agent must define the acceptance test, timebox, forecast event, probability, and evidence note in ProjectPlanner. After the outcome, retain the result and calculate a Brier score.",
            "",
            "## Scope and privacy",
            "",
            "This run reads only the allowlisted public repository context, its public open issues, and arXiv metadata. It cannot access private chat histories, local files, or other protected accounts. No source text or abstracts are copied into this report.",
            "",
        ]
    )
    for error in report["errors"]:
        lines.append(f"- Source warning: `{error}`")
    return "\n".join(lines)


def run_cycle(root: Path, offline: bool = False, now: datetime | None = None) -> dict[str, Any]:
    config_path = SCRIPT_DIR / "config.json"
    config = json.loads(config_path.read_text(encoding="utf-8"))
    candidate_quests = read_planned_modules(root) + read_next_steps(root)
    errors: list[str] = []
    research_leads: list[dict[str, Any]] = []
    if not offline:
        issues, research_leads, errors = collect_external_sources(config, os.environ.get("GH_TOKEN"))
        candidate_quests.extend(issues)
    timestamp = (now or datetime.now(timezone.utc)).astimezone(timezone.utc).replace(microsecond=0).isoformat()
    return {
        "schema_version": "1.0",
        "generated_at_utc": timestamp,
        "repository": os.environ.get("GITHUB_REPOSITORY") or config["repository"],
        "cycle_mode": "offline-fixture" if offline else "public-sources",
        "candidate_quests": deduplicate_quests(candidate_quests),
        "research_leads": sorted(research_leads, key=lambda paper: (paper["published"], paper["id"]), reverse=True),
        "project_context": index_project_context(root, config),
        "errors": errors,
        "forecast_policy": "No probability or timebox is inferred; review and record it through ProjectPlanner.",
    }


def write_report(root: Path, output_dir: Path, report: dict[str, Any]) -> tuple[Path, Path]:
    output_dir.mkdir(parents=True, exist_ok=True)
    json_path = output_dir / "latest.json"
    markdown_path = output_dir / "latest.md"
    json_path.write_text(json.dumps(report, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
    markdown_path.write_text(make_markdown(report), encoding="utf-8")
    return json_path, markdown_path


def main(argv: list[str] | None = None) -> int:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--root", type=Path, default=DEFAULT_ROOT)
    parser.add_argument("--output-dir", type=Path, default=None)
    parser.add_argument("--offline", action="store_true", help="skip GitHub and arXiv requests")
    args = parser.parse_args(argv)
    root = args.root.resolve()
    output_dir = args.output_dir or root / "matrixgame-core" / "agent-cycles"
    try:
        report = run_cycle(root, offline=args.offline)
        json_path, markdown_path = write_report(root, output_dir, report)
    except (OSError, json.JSONDecodeError, ValueError) as error:
        print(f"Quest cycle failed: {error}", file=sys.stderr)
        return 1
    print(f"Wrote {json_path} and {markdown_path}; quests={len(report['candidate_quests'])}, research_leads={len(report['research_leads'])}, warnings={len(report['errors'])}")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
