"""Validation for the curated 2027-01-01 browser ResearchSignal batch.

Uses only the Python standard library so the check can run in the existing pytest CI.
"""
from __future__ import annotations

import json
from datetime import date, datetime
from pathlib import Path
import re
import unittest

ROOT = Path(__file__).resolve().parents[1]
SIGNALS = ROOT / "research" / "inbox" / "2027-01-01-browser-project-signals.jsonl"

SOURCE_KINDS = {
    "youtube_video", "youtube_short", "article", "paper", "repository",
    "document", "conversation", "dataset", "other",
}
ACCESS = {"public", "private_authorized", "restricted_region", "unavailable", "unknown"}
CONTENT = {
    "full_transcript", "partial_transcript", "description_only", "metadata_only",
    "parsed_text", "not_accessible", "not_checked",
}
DOMAINS = {
    "physics", "biology", "ai", "computing", "engineering", "society",
    "politics", "media_literacy", "arts", "learning", "other",
}
CLAIM_STATUSES = {
    "SOURCE_REPORT", "INDEPENDENTLY_CORROBORATED", "INTERPRETATION", "MODEL",
    "HYPOTHESIS", "SPECULATION", "FICTION_SCENARIO", "CREATIVE_SIGNAL", "OPEN",
}
RELATIONS = {"SUPPORTS", "CHALLENGES", "EXTENDS", "ANALOGY_ONLY", "INSPIRES", "DUPLICATES", "CONTEXT_FOR"}
ROUTES = {"ACTIVE_QUEST", "BACKLOG", "WATCHLIST", "ARCHIVE"}
NEXT_ACTIONS = {
    "NONE", "VERIFY_SOURCE", "ADD_TEST", "UPDATE_EXISTING_QUEST",
    "REQUEST_HUMAN_REVIEW", "DESIGN_MICRO_LESSON",
}


def load_signals():
    return [json.loads(line) for line in SIGNALS.read_text(encoding="utf-8").splitlines() if line.strip()]


class BrowserResearchSignalBatchTests(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        cls.rows = load_signals()

    def test_batch_has_ten_unique_signals(self):
        self.assertEqual(len(self.rows), 10)
        ids = [row["signal_id"] for row in self.rows]
        self.assertEqual(len(set(ids)), len(ids))
        self.assertTrue(all(re.fullmatch(r"RS-20270101-\d{3}", value) for value in ids))

    def test_required_contract_fields_and_enums(self):
        required = {"schema_version", "signal_id", "captured_at", "source", "topic", "digest", "claims", "links", "routing"}
        for row in self.rows:
            self.assertTrue(required.issubset(row))
            self.assertEqual(row["schema_version"], "1.0.0")
            source = row["source"]
            self.assertTrue({"kind", "url", "title", "access_status", "content_status"}.issubset(source))
            self.assertIn(source["kind"], SOURCE_KINDS)
            self.assertIn(source["access_status"], ACCESS)
            self.assertIn(source["content_status"], CONTENT)
            topic = row["topic"]
            self.assertTrue({"primary", "tags"}.issubset(topic))
            if "domain" in topic:
                self.assertIn(topic["domain"], DOMAINS)
            digest = row["digest"]
            self.assertTrue({"short_summary", "why_it_matters", "limitations"}.issubset(digest))
            routing = row["routing"]
            self.assertTrue({"route", "reason", "creates_new_project"}.issubset(routing))
            self.assertIn(routing["route"], ROUTES)
            self.assertIn(routing.get("next_action", "NONE"), NEXT_ACTIONS)
            self.assertIs(routing["creates_new_project"], False)

    def test_timestamps_and_source_urls_are_well_formed(self):
        for row in self.rows:
            datetime.fromisoformat(row["captured_at"])
            self.assertTrue(row["source"]["url"].startswith("https://"))
            if "published_at" in row["source"]:
                date.fromisoformat(row["source"]["published_at"])

    def test_claims_and_links_use_known_enums(self):
        for row in self.rows:
            for claim in row["claims"]:
                self.assertTrue({"claim", "status"}.issubset(claim))
                self.assertIn(claim["status"], CLAIM_STATUSES)
            for link in row["links"]:
                self.assertTrue({"relation", "target_ref", "reason"}.issubset(link))
                self.assertIn(link["relation"], RELATIONS)

    def test_metadata_only_sources_are_not_misrepresented_as_transcripts(self):
        for row in self.rows:
            source = row["source"]
            if source["content_status"] == "metadata_only":
                self.assertTrue(any("transcript" in note.lower() or "metadata" in note.lower()
                                    for note in row["digest"]["limitations"] + [source.get("notes", "")]))

    def test_batch_routes_into_existing_work_not_new_projects(self):
        self.assertTrue(all(row["routing"]["creates_new_project"] is False for row in self.rows))
        self.assertTrue(all(row["routing"]["route"] in ROUTES for row in self.rows))

    def test_public_batch_excludes_private_account_and_journal_urls(self):
        raw = SIGNALS.read_text(encoding="utf-8").lower()
        forbidden = (
            "docs.google.com/document/d/",
            "chat.qwen.ai/c/",
            "mail.google.com/",
            "web.whatsapp.com/",
            "facebook.com/",
            "instagram.com/",
            "x.com/",
        )
        for marker in forbidden:
            self.assertNotIn(marker, raw)


if __name__ == "__main__":
    unittest.main()
