import hashlib
import json
from datetime import datetime, timedelta
from pathlib import Path

from jsonschema import Draft202012Validator, FormatChecker

ROOT = Path(__file__).resolve().parents[1]
schema = json.loads((ROOT / "schemas/forecast-ledger-v0.1.schema.json").read_text(encoding="utf-8"))
fixture = json.loads((ROOT / "examples/forecast-ledger-synthetic-v0.1.json").read_text(encoding="utf-8"))
Draft202012Validator.check_schema(schema)
errors = sorted(Draft202012Validator(schema, format_checker=FormatChecker()).iter_errors(fixture),
                key=lambda error: list(error.path))
if errors:
    raise SystemExit("Schema errors:\n" + "\n".join(f"{list(error.path)}: {error.message}" for error in errors))


def instant(value):
    return datetime.fromisoformat(value.replace("Z", "+00:00"))


def append(parts, value):
    value = str(value)
    parts.append(f"{len(value)}:{value};")


def digest(value):
    return hashlib.sha256(value.encode("utf-8")).hexdigest()


def canonical_number(value):
    if value == 0:
        return "0"
    return str(value) if float(value).is_integer() else format(value, ".15g")


cutoff = instant(fixture["dataset"]["cutoff"])
ids = [record["id"] for record in fixture["observations"]]
if len(ids) != len(set(ids)):
    raise SystemExit("Duplicate observation IDs")
usable = [record for record in fixture["observations"]
          if max(instant(record["providerAvailableAt"]), instant(record["ingestedAt"])) <= cutoff]
usable.sort(key=lambda record: (record["eventTime"], record["id"]))
if len(usable) != 29:
    raise SystemExit(f"Expected 29 as-of records, got {len(usable)}")
if any(record["id"] in {"late-provider", "late-ingest"} for record in usable):
    raise SystemExit("Post-cutoff records leaked into the snapshot")

parts = []
append(parts, fixture["dataset"]["cutoff"])
for record in usable:
    for key in ["id", "datasetId", "sourceId", "eventTime", "sourcePublishedAt",
                "providerAvailableAt", "ingestedAt", "value", "unit", "missingness", "revision"]:
        value = record.get(key)
        if key == "value" and value is not None:
            value = canonical_number(value)
        if value is None:
            value = ""
        append(parts, value)
actual_snapshot_hash = digest("".join(parts))
if actual_snapshot_hash != fixture["dataset"]["snapshotSha256"]:
    raise SystemExit("Dataset snapshot hash does not match canonical as-of observations")

manifest = fixture["runManifest"]
manifest_parts = []
for value in [manifest["modelId"], manifest["modelVersion"], manifest["codeVersion"],
              manifest["datasetSnapshotSha256"], manifest["seed"]]:
    append(manifest_parts, value)
for key, value in sorted(manifest["parameters"].items()):
    append(manifest_parts, key)
    append(manifest_parts, value)
if digest("".join(manifest_parts)) != manifest["runId"]:
    raise SystemExit("RunManifest ID does not match its canonical inputs")

forecast = fixture["forecast"]
if instant(forecast["dataCutoff"]) > instant(forecast["issuedAt"]):
    raise SystemExit("Forecast cutoff is after issue time")
if instant(forecast["targetStart"]) <= instant(forecast["issuedAt"]):
    raise SystemExit("Forecast target begins before issue time")
if instant(forecast["targetEnd"]) <= instant(forecast["targetStart"]):
    raise SystemExit("Forecast target end must follow target start")
if forecast["runManifestId"] != manifest["runId"]:
    raise SystemExit("Forecast references a different RunManifest")
if forecast["datasetSnapshotSha256"] != actual_snapshot_hash:
    raise SystemExit("Forecast dataset hash differs from the temporal snapshot")
forecast_id_source = "|".join([
    forecast["targetId"], forecast["issuedAt"], forecast["dataCutoff"], forecast["targetStart"],
    forecast["targetEnd"], forecast["baselineId"], canonical_number(forecast["pointForecast"]),
    canonical_number(forecast["lowerBound"]), canonical_number(forecast["upperBound"]), manifest["runId"]
])
if digest(forecast_id_source) != forecast["forecastId"]:
    raise SystemExit("Forecast ID does not match immutable forecast inputs")

evaluation = fixture["evaluation"]
if evaluation["forecastId"] != forecast["forecastId"]:
    raise SystemExit("Evaluation does not reference its forecast")
if instant(evaluation["scoredAt"]) < instant(forecast["targetEnd"]):
    raise SystemExit("Evaluation scored before target period ended")
if abs(evaluation["forecastValue"] - forecast["pointForecast"]) > 1e-12:
    raise SystemExit("Evaluation forecast value differs from frozen forecast")
expected_error = abs(evaluation["actualValue"] - forecast["pointForecast"])
if abs(evaluation["absoluteError"] - expected_error) > 1e-12:
    raise SystemExit("Evaluation absolute error mismatch")
if abs(evaluation["squaredError"] - expected_error ** 2) > 1e-12:
    raise SystemExit("Evaluation squared error mismatch")

daily_values = {instant(record["eventTime"]).date(): record["value"] for record in usable
                if record["missingness"] == "OBSERVED" and record["unit"] == fixture["dataset"]["targetUnit"]}
target_start = instant(forecast["targetStart"]).date()
last_week = sum(daily_values[target_start - timedelta(days=7 - day)] for day in range(7))
if abs(last_week - forecast["pointForecast"]) > 1e-12:
    raise SystemExit("Synthetic last-week baseline mismatch")

print(f"Forecast Ledger fixture passed: {len(usable)} as-of observations, two late records excluded, "
      "snapshot/run/forecast hashes verified, target window and evaluation checked.")
