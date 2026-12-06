#!/usr/bin/env python3
"""Read-only validator and viewer for Matrixgame's educational immune-memory catalog.

The tool uses only the Python standard library. It validates the catalog contract,
offers search and FACT-only views, and flags old reviews independently of evidence
status. It never executes catalog content, makes network requests, or writes files.
"""
from __future__ import annotations

import json
import sys
from datetime import date, datetime, timedelta
from pathlib import Path
from urllib.parse import urlparse

SCHEMA_VERSION = "matrixgame.immune-memory-catalog/0.1"
INTENDED_USE = "educational immune-system explanation and simulation design"
EVIDENCE_STATUSES = {"FACT", "MODEL", "HYPOTHESIS", "OPEN", "FICTION"}
IMPLEMENTATION_STATUSES = {"PLANNED", "PROTOTYPE", "IMPLEMENTED", "TESTED", "VERIFIED"}
RECOGNITION_LAYERS = {
    "INNATE_PATTERN_RECOGNITION", "B_CELL_RECOGNITION", "B_CELL_MEMORY",
    "ANTIBODY_MEMORY", "T_CELL_MHC_RECOGNITION", "ANTIGEN_PRESENTATION",
    "T_CELL_MEMORY", "IMMUNE_REGULATION", "TISSUE_REPAIR", "EVIDENCE_QUALITY",
}
REVIEW_AFTER_DAYS = 365

TOP_LEVEL_FIELDS = {
    "schemaVersion", "catalogId", "title", "intendedUse", "medicalUse",
    "operationalBiosecurityUse", "safetyBoundary", "records",
}
RECORD_FIELDS = {
    "entryId", "title", "recognitionLayer", "summary", "evidenceStatus",
    "implementationStatus", "context", "uncertainty", "limitations",
    "sourceRefs", "lastReviewed",
}
SOURCE_FIELDS = {"sourceId", "title", "publicationDate", "url", "relation"}


def require_string(value, field, maximum=None):
    if not isinstance(value, str) or not value.strip():
        raise ValueError("%s must be a non-empty string" % field)
    if maximum is not None and len(value) > maximum:
        raise ValueError("%s exceeds %d characters" % (field, maximum))


def parse_iso_date(value, field):
    require_string(value, field)
    try:
        parsed = date.fromisoformat(value)
    except ValueError as exc:
        raise ValueError("%s must use YYYY-MM-DD" % field) from exc
    if parsed.isoformat() != value:
        raise ValueError("%s must use canonical YYYY-MM-DD" % field)
    return parsed


def validate_source(source, index):
    if not isinstance(source, dict):
        raise ValueError("sourceRefs[%d] must be an object" % index)
    missing = SOURCE_FIELDS - set(source)
    extra = set(source) - SOURCE_FIELDS
    if missing:
        raise ValueError("sourceRefs[%d] missing fields: %s" % (index, sorted(missing)))
    if extra:
        raise ValueError("sourceRefs[%d] has unsupported fields: %s" % (index, sorted(extra)))
    for field in ("sourceId", "title", "relation"):
        require_string(source[field], "sourceRefs[%d].%s" % (index, field))
    parse_iso_date(source["publicationDate"], "sourceRefs[%d].publicationDate" % index)
    require_string(source["url"], "sourceRefs[%d].url" % index)
    parsed = urlparse(source["url"])
    if parsed.scheme not in ("http", "https") or not parsed.netloc:
        raise ValueError("sourceRefs[%d].url must be an absolute HTTP(S) URL" % index)


def validate_catalog(data):
    if not isinstance(data, dict):
        raise ValueError("catalog root must be an object")
    missing = TOP_LEVEL_FIELDS - set(data)
    extra = set(data) - TOP_LEVEL_FIELDS
    if missing:
        raise ValueError("catalog missing fields: %s" % sorted(missing))
    if extra:
        raise ValueError("catalog has unsupported fields: %s" % sorted(extra))
    if data["schemaVersion"] != SCHEMA_VERSION:
        raise ValueError("unsupported schemaVersion: %r" % data["schemaVersion"])
    require_string(data["catalogId"], "catalogId")
    require_string(data["title"], "title")
    if data["intendedUse"] != INTENDED_USE:
        raise ValueError("intendedUse does not match the educational catalog contract")
    if data["medicalUse"] is not False:
        raise ValueError("medicalUse must be false")
    if data["operationalBiosecurityUse"] is not False:
        raise ValueError("operationalBiosecurityUse must be false")
    require_string(data["safetyBoundary"], "safetyBoundary")

    records = data["records"]
    if not isinstance(records, list) or not records:
        raise ValueError("records must be a non-empty array")

    seen_ids = set()
    for i, record in enumerate(records):
        if not isinstance(record, dict):
            raise ValueError("records[%d] must be an object" % i)
        missing = RECORD_FIELDS - set(record)
        extra = set(record) - RECORD_FIELDS
        if missing:
            raise ValueError("records[%d] missing fields: %s" % (i, sorted(missing)))
        if extra:
            raise ValueError("records[%d] has unsupported fields: %s" % (i, sorted(extra)))

        require_string(record["entryId"], "records[%d].entryId" % i)
        if record["entryId"] in seen_ids:
            raise ValueError("duplicate entryId: %s" % record["entryId"])
        seen_ids.add(record["entryId"])
        require_string(record["title"], "records[%d].title" % i)

        require_string(record["recognitionLayer"], "records[%d].recognitionLayer" % i)
        if record["recognitionLayer"] not in RECOGNITION_LAYERS:
            raise ValueError("records[%d].recognitionLayer is not allowed" % i)
        require_string(record["summary"], "records[%d].summary" % i, 1600)

        require_string(record["evidenceStatus"], "records[%d].evidenceStatus" % i)
        if record["evidenceStatus"] not in EVIDENCE_STATUSES:
            raise ValueError("records[%d].evidenceStatus is not allowed" % i)
        require_string(record["implementationStatus"], "records[%d].implementationStatus" % i)
        if record["implementationStatus"] not in IMPLEMENTATION_STATUSES:
            raise ValueError("records[%d].implementationStatus is not allowed" % i)
        require_string(record["context"], "records[%d].context" % i, 1200)
        require_string(record["uncertainty"], "records[%d].uncertainty" % i, 1200)

        limitations = record["limitations"]
        if not isinstance(limitations, list) or not limitations:
            raise ValueError("records[%d].limitations must be a non-empty array" % i)
        for j, limitation in enumerate(limitations):
            require_string(limitation, "records[%d].limitations[%d]" % (i, j))

        sources = record["sourceRefs"]
        if not isinstance(sources, list) or not sources:
            raise ValueError("records[%d].sourceRefs must be a non-empty array" % i)
        for j, source in enumerate(sources):
            validate_source(source, j)

        parse_iso_date(record["lastReviewed"], "records[%d].lastReviewed" % i)
    return True


def is_stale(record, today=None, max_age_days=REVIEW_AFTER_DAYS):
    """Flag old source reviews without changing the record's evidenceStatus."""
    today = today if today is not None else date.today()
    if not isinstance(today, date):
        raise TypeError("today must be a datetime.date")
    if isinstance(max_age_days, bool) or not isinstance(max_age_days, int) or max_age_days < 1:
        raise ValueError("max_age_days must be a positive integer")
    reviewed = parse_iso_date(record["lastReviewed"], "lastReviewed")
    return (today - reviewed).days > max_age_days


def fact_records(records):
    """Return only entries explicitly marked FACT; never upgrade evidence."""
    return [record for record in records if record["evidenceStatus"] == "FACT"]


def search(records, term):
    needle = term.casefold().strip()
    if not needle:
        raise ValueError("search term must not be empty")
    hits = []
    for record in records:
        source_text = " ".join(
            "%s %s %s" % (src["title"], src["relation"], src["sourceId"])
            for src in record["sourceRefs"]
        )
        haystack = " ".join(
            [record["entryId"], record["title"], record["summary"], record["context"], source_text]
            + list(record["limitations"])
        ).casefold()
        if needle in haystack:
            hits.append(record)
    return hits


def render(records, today=None):
    lines = []
    for record in records:
        flag = " [REVIEW NEEDED]" if is_stale(record, today=today) else ""
        lines.append(
            "%s | %s | %s | reviewed %s%s" % (
                record["entryId"], record["evidenceStatus"], record["title"],
                record["lastReviewed"], flag,
            )
        )
    return lines


def check(name, condition):
    if not condition:
        raise AssertionError("FAILED: " + name)
    print("OK " + name)


def run_tests(catalog_path):
    with open(catalog_path, "r", encoding="utf-8") as handle:
        data = json.load(handle)
    check("T1 repository example validates", validate_catalog(data) is True)

    records = data["records"]
    check("T2 search finds entry ID and source title",
          len(search(records, records[0]["entryId"].split(".")[0])) >= 1
          and len(search(records, records[0]["sourceRefs"][0]["title"].split()[0])) >= 1)

    fixed_today = date(2026, 12, 6)
    old_model = dict(records[0], evidenceStatus="MODEL", lastReviewed="2020-01-01")
    old_fact = dict(records[0], evidenceStatus="FACT", lastReviewed="2020-01-01")
    fresh_fact = dict(records[0], evidenceStatus="FACT", lastReviewed="2026-12-06")
    check("T3 old MODEL is flagged", is_stale(old_model, today=fixed_today) is True)
    check("T4 old FACT is also flagged (freshness is not evidence status)",
          is_stale(old_fact, today=fixed_today) is True)
    check("T5 current review is not stale",
          is_stale(fresh_fact, today=fixed_today) is False)

    mixed = [
        dict(records[0], entryId="A", evidenceStatus="FICTION"),
        dict(records[0], entryId="B", evidenceStatus="FACT"),
        dict(records[0], entryId="C", evidenceStatus="HYPOTHESIS"),
    ]
    check("T6 FACT filter excludes all non-FACT records",
          [r["entryId"] for r in fact_records(mixed)] == ["B"])

    missing = json.loads(json.dumps(data))
    del missing["records"][0]["evidenceStatus"]
    try:
        validate_catalog(missing)
        ok = False
    except ValueError:
        ok = True
    check("T7 missing required field is rejected", ok)

    duplicate = json.loads(json.dumps(data))
    duplicate["records"].append(dict(duplicate["records"][0]))
    try:
        validate_catalog(duplicate)
        ok = False
    except ValueError as exc:
        ok = "duplicate entryId" in str(exc)
    check("T8 duplicate entryId is rejected", ok)

    bad_url = json.loads(json.dumps(data))
    bad_url["records"][0]["sourceRefs"][0]["url"] = "not-a-url"
    try:
        validate_catalog(bad_url)
        ok = False
    except ValueError as exc:
        ok = ".url must be an absolute HTTP(S) URL" in str(exc)
    check("T9 invalid source URL is rejected", ok)

    bad_status = json.loads(json.dumps(data))
    bad_status["records"][0]["evidenceStatus"] = "CERTAIN"
    try:
        validate_catalog(bad_status)
        ok = False
    except ValueError:
        ok = True
    check("T10 unknown evidence state is rejected", ok)
    print("10/10 tests passed.")


def main(argv):
    if len(argv) < 2:
        print(__doc__)
        return 1
    catalog_path = argv[1]
    if len(argv) >= 3 and argv[2].upper() == "TEST":
        run_tests(catalog_path)
        return 0
    with open(catalog_path, "r", encoding="utf-8") as handle:
        data = json.load(handle)
    validate_catalog(data)
    records = data["records"]
    if len(argv) >= 3 and argv[2] == "facts":
        records = fact_records(records)
        print("FACT entries: %d of %d" % (len(records), len(data["records"])))
    elif len(argv) >= 4 and argv[2] == "search":
        records = search(records, " ".join(argv[3:]))
        print("Search results for %r: %d" % (argv[3:], len(records)))
    else:
        print("Catalog: %s (%d entries)" % (data["catalogId"], len(records)))
    for line in render(records):
        print(line)
    return 0


if __name__ == "__main__":
    try:
        sys.exit(main(sys.argv))
    except (OSError, json.JSONDecodeError, ValueError, TypeError) as exc:
        print("ERROR: %s" % exc, file=sys.stderr)
        sys.exit(2)
