import json
from pathlib import Path
from jsonschema import Draft202012Validator

root = Path(__file__).resolve().parents[1]
schema = json.loads((root / "schemas/material-catalog-v0.1.schema.json").read_text(encoding="utf-8"))
fixture = json.loads((root / "examples/material-catalog-synthetic-v0.1.json").read_text(encoding="utf-8"))
Draft202012Validator.check_schema(schema)
errors = sorted(Draft202012Validator(schema).iter_errors(fixture), key=lambda e: list(e.path))
if errors:
    raise SystemExit("Schema errors:\n" + "\n".join(f"{list(e.path)}: {e.message}" for e in errors))
materials = {m["id"]: m for m in fixture["materials"]}
if len(materials) != len(fixture["materials"]):
    raise SystemExit("Duplicate material IDs")
for material in fixture["materials"]:
    composition = material.get("composition")
    if composition:
        total = sum(c["fraction"] for c in composition["constituents"])
        if abs(total - 1.0) > 1e-6:
            raise SystemExit(f"Fraction total invalid for {material['id']}: {total}")
        for constituent in composition["constituents"]:
            if constituent["materialId"] not in materials:
                raise SystemExit(f"Unknown constituent {constituent['materialId']}")
    for prop in material["properties"]:
        if prop["dataOrigin"] in {"SYNTHETIC_TEST", "MODEL_ASSUMPTION", "FALLBACK"} and prop["evidenceClass"] == "FACT":
            raise SystemExit(f"Synthetic/fallback marked FACT: {material['id']}/{prop['key']}")
for recipe in fixture.get("buildRecipes", []):
    for component in recipe["components"]:
        if component["materialId"] not in materials:
            raise SystemExit(f"Unknown build material {component['materialId']}")
print(f"JSON Schema and semantic checks passed: {len(materials)} materials, {len(fixture.get('buildRecipes', []))} build recipes.")
