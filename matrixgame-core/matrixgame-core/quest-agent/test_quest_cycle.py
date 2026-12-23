import json
import tempfile
import unittest
from datetime import datetime, timezone
from pathlib import Path

import quest_cycle


class QuestCycleSelfCheck(unittest.TestCase):
    def test_planned_modules_remain_unestimated(self):
        with tempfile.TemporaryDirectory() as directory:
            root = Path(directory)
            path = root / "matrixgame-core/infinity-canvas/0.4.8"
            path.mkdir(parents=True)
            (path / "RESEARCH_CONTEXT.json").write_text(
                json.dumps({"planned_modules": [{"id": "test_module", "status": "planned", "rule": "test it"}]}),
                encoding="utf-8",
            )
            quests = quest_cycle.read_planned_modules(root)
        self.assertEqual(1, len(quests))
        self.assertEqual("module-test-module", quests[0]["id"])
        self.assertIsNone(quests[0]["timebox_minutes"])
        self.assertIsNone(quests[0]["completion_probability"])
        self.assertEqual("test it", quests[0]["acceptance_test"])

    def test_public_issue_becomes_linked_candidate_but_pull_request_is_ignored(self):
        items = [
            {"number": 3, "title": "Plan a quest", "html_url": "https://github.com/example/repo/issues/3"},
            {"number": 4, "title": "Merged code", "html_url": "https://github.com/example/repo/pull/4", "pull_request": {}},
        ]
        quests = quest_cycle.parse_open_issues(items)
        self.assertEqual(["github-issue-3"], [quest["id"] for quest in quests])
        self.assertIn("untrusted input", quests[0]["notes"][0])

    def test_arxiv_atom_metadata_is_linked_without_copying_abstract(self):
        xml = """<?xml version='1.0'?>
        <feed xmlns='http://www.w3.org/2005/Atom'>
          <entry><id>https://arxiv.org/abs/2601.01234</id><title>  Test   Paper </title>
            <published>2026-01-02T00:00:00Z</published><summary>not copied</summary>
            <author><name>Example Author</name></author></entry>
        </feed>"""
        papers = quest_cycle.parse_arxiv_xml(xml, "test-query")
        self.assertEqual(1, len(papers))
        self.assertEqual("Test Paper", papers[0]["title"])
        self.assertNotIn("abstract", papers[0])
        self.assertEqual("E1", papers[0]["evidence_status"])

    def test_context_index_records_hash_and_public_links_only(self):
        with tempfile.TemporaryDirectory() as directory:
            root = Path(directory)
            path = root / "context.md"
            path.write_text("Public notes: https://example.org/source", encoding="utf-8")
            indexed = quest_cycle.index_project_context(root, {"project_context": ["context.md"]})
        self.assertEqual(1, len(indexed))
        self.assertEqual("https://example.org/source", indexed[0]["linked_sources"][0])
        self.assertEqual(64, len(indexed[0]["sha256"]))

    def test_markdown_text_escapes_issue_markup(self):
        safe = quest_cycle.markdown_text("[run](shell) *agent*\nnext")
        self.assertEqual("\\[run\\]\\(shell\\) \\*agent\\* next", safe)

    def test_offline_cycle_writes_reviewable_report(self):
        fixed_now = datetime(2026, 12, 23, 8, 15, tzinfo=timezone.utc)
        report = quest_cycle.run_cycle(Path(__file__).resolve().parents[3], offline=True, now=fixed_now)
        self.assertEqual("offline-fixture", report["cycle_mode"])
        self.assertGreater(len(report["candidate_quests"]), 0)
        with tempfile.TemporaryDirectory() as directory:
            json_path, markdown_path = quest_cycle.write_report(Path(directory), Path(directory) / "report", report)
            self.assertTrue(json_path.is_file())
            self.assertIn("not estimated", markdown_path.read_text(encoding="utf-8"))


if __name__ == "__main__":
    unittest.main()
