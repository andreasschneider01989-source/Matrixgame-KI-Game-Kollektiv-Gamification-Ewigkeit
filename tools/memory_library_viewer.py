#!/usr/bin/env python3
"""Read-only Memory Library Viewer (Q89, Matrixgame).

Lädt einen Katalog nach matrixgame.immune-memory-catalog/0.1, prüft die
Struktur, bietet Suche, markiert veraltete Einträge und trennt FACT- von
FICTION-Abfragen (Review-Forderung T-C4 an PR #195).

Read-only: Dieses Werkzeug schreibt und verändert nichts.

Verwendung:
    python3 memory_library_viewer.py <catalog.json>              Übersicht
    python3 memory_library_viewer.py <catalog.json> search TEXT  Suche
    python3 memory_library_viewer.py <catalog.json> facts        nur FACT-Einträge
    python3 memory_library_viewer.py <catalog.json> TEST         Selbsttests
"""

import json
import sys
from datetime import date, datetime

SCHEMA_VERSION = "matrixgame.immune-memory-catalog/0.1"
REQUIRED_RECORD_FIELDS = (
    "entryId", "title", "recognitionLayer", "summary", "evidenceStatus",
    "implementationStatus", "context", "uncertainty", "limitations",
    "sourceRefs", "lastReviewed",
)
EVIDENCE_STATUSES = ("FACT", "MODEL", "HYPOTHESIS", "OPEN", "FICTION")
STALE_MONTHS = 12


def parse_date(value):
    return datetime.strptime(value, "%Y-%m-%d").date()


def is_stale(record, today=None):
    """Stale-Regel aus dem Mistral-Review: lastReviewed > 12 Monate
    UND evidenceStatus != FACT. Kein neues Schema-Feld nötig."""
    today = today if today is not None else date.today()
    if record["evidenceStatus"] == "FACT":
        return False
    reviewed = parse_date(record["lastReviewed"])
    months = (today.year - reviewed.year) * 12 + (today.month - reviewed.month)
    return months > STALE_MONTHS


def validate_catalog(data):
    if data.get("schemaVersion") != SCHEMA_VERSION:
        raise ValueError("falsche schemaVersion: %r" % (data.get("schemaVersion"),))
    if data.get("medicalUse") is not False:
        raise ValueError("medicalUse muss false sein (Sicherheitsanker)")
    if data.get("operationalBiosecurityUse") is not False:
        raise ValueError("operationalBiosecurityUse muss false sein (Sicherheitsanker)")
    if not isinstance(data.get("safetyBoundary"), str) or not data["safetyBoundary"]:
        raise ValueError("safetyBoundary fehlt")
    records = data.get("records")
    if not isinstance(records, list) or not records:
        raise ValueError("records muss eine nicht-leere Liste sein")
    seen = set()
    for record in records:
        missing = [f for f in REQUIRED_RECORD_FIELDS if f not in record]
        if missing:
            raise ValueError("Record ohne Pflichtfelder: " + ", ".join(missing))
        if record["evidenceStatus"] not in EVIDENCE_STATUSES:
            raise ValueError("unbekannter evidenceStatus: %r" % (record["evidenceStatus"],))
        if record["recognitionLayer"] == "":
            raise ValueError("recognitionLayer darf nicht leer sein")
        if not record["limitations"]:
            raise ValueError("limitations muss mindestens einen Eintrag haben")
        if not record["sourceRefs"]:
            raise ValueError("sourceRefs muss mindestens eine Quelle haben")
        parse_date(record["lastReviewed"])
        if record["entryId"] in seen:
            raise ValueError("doppelte entryId: " + record["entryId"])
        seen.add(record["entryId"])
    return True


def fact_records(records):
    """T-C4: FICTION/MODEL/HYPOTHESIS/OPEN erscheinen nie in FACT-Abfragen."""
    return [r for r in records if r["evidenceStatus"] == "FACT"]


def search(records, term):
    needle = term.lower()
    hits = []
    for r in records:
        haystack = " ".join(
            [r["entryId"], r["title"], r["summary"], r["context"]]
            + list(r["limitations"])
        ).lower()
        if needle in haystack:
            hits.append(r)
    return hits


def render(records):
    lines = []
    for r in records:
        flag = " [STALE]" if is_stale(r) else ""
        lines.append(
            "%s | %s | %s | zuletzt geprüft %s%s" % (
                r["entryId"], r["evidenceStatus"], r["title"],
                r["lastReviewed"], flag,
            )
        )
    return lines


def run_tests(catalog_path):
    with open(catalog_path, "r", encoding="utf-8") as handle:
        data = json.load(handle)

    check("T-V1 Beispielkatalog validiert", validate_catalog(data) is True)
    records = data["records"]

    token = records[0]["entryId"].split(".")[0]
    check("T-V2 Suche findet Eintrag über entryId-Token",
          len(search(records, token)) >= 1)

    synthetic = {
        "entryId": "TEST.STALE.001", "title": "Alt", "recognitionLayer": "IMMUNE_REGULATION",
        "summary": "x", "evidenceStatus": "MODEL", "implementationStatus": "PLANNED",
        "context": "x", "uncertainty": "x", "limitations": ["x"],
        "sourceRefs": [{"sourceId": "s1"}], "lastReviewed": "2020-01-01",
    }
    check("T-V3 stale: MODEL älter als 12 Monate wird markiert",
          is_stale(synthetic, today=date(2026, 12, 6)) is True)
    fact_old = dict(synthetic, evidenceStatus="FACT")
    check("T-V3b stale: FACT wird nie als stale markiert",
          is_stale(fact_old, today=date(2026, 12, 6)) is False)

    mixed = [
        dict(synthetic, entryId="A", evidenceStatus="FICTION"),
        dict(synthetic, entryId="B", evidenceStatus="FACT"),
        dict(synthetic, entryId="C", evidenceStatus="HYPOTHESIS"),
    ]
    ids = [r["entryId"] for r in fact_records(mixed)]
    check("T-V4 FACT-Abfrage enthält nur FACT (FICTION/HYPOTHESIS ausgeschlossen)",
          ids == ["B"])

    broken = dict(data)
    broken["records"] = [dict(records[0])]
    del broken["records"][0]["evidenceStatus"]
    try:
        validate_catalog(broken)
        ok = False
    except ValueError:
        ok = True
    check("T-V5 ungültiger Katalog wird abgelehnt (fehlendes Pflichtfeld)", ok)

    print("5/5 Selbsttests bestanden (T-V1 bis T-V5).")


def main(argv):
    if len(argv) < 2:
        print(__doc__)
        return 1
    catalog_path = argv[1]
    if len(argv) >= 3 and argv[2] == "TEST":
        run_tests(catalog_path)
        return 0
    with open(catalog_path, "r", encoding="utf-8") as handle:
        data = json.load(handle)
    validate_catalog(data)
    records = data["records"]
    if len(argv) >= 3 and argv[2] == "facts":
        records = fact_records(records)
        print("FACT-Einträge: %d von %d" % (len(records), len(data["records"])))
    elif len(argv) >= 4 and argv[2] == "search":
        records = search(records, argv[3])
        print("Treffer für %r: %d" % (argv[3], len(records)))
    else:
        print("Katalog: %s (%d Einträge)" % (data.get("catalogId", "?"), len(records)))
    for line in render(records):
        print(line)
    return 0


if __name__ == "__main__":
    sys.exit(main(sys.argv))
