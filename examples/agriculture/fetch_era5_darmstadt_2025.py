"""Fetch a fixed ERA5 growing-season snapshot for Darmstadt and Frankfurt.

Run from the repository root:
    python examples/agriculture/fetch_era5_darmstadt_2025.py
The script uses only the Python standard library. Re-querying may retrieve
revised upstream reanalysis values; the committed CSV is the preserved snapshot.
"""
from __future__ import annotations

import argparse
import csv
from dataclasses import asdict
from datetime import date
import json
from pathlib import Path
import sys

ROOT = Path(__file__).resolve().parents[2]
sys.path.insert(0, str(ROOT))

from matrixgame_science.weather_archive import (  # noqa: E402
    aggregate_season,
    build_archive_url,
    fetch_archive,
    normalize_open_meteo_daily,
)

LOCATIONS = (
    {"station_id": "00917", "name": "Darmstadt", "latitude": 49.8809, "longitude": 8.6779},
    {"station_id": "01420", "name": "Frankfurt/Main", "latitude": 50.0259, "longitude": 8.5213},
)
FIELDNAMES = (
    "station_id",
    "location_name",
    "date",
    "precipitation_sum_mm",
    "temperature_mean_c",
    "temperature_min_c",
    "temperature_max_c",
    "et0_fao_mm",
    "source_id",
)


def main() -> int:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--start-date", default="2025-04-01")
    parser.add_argument("--end-date", default="2025-09-30")
    parser.add_argument(
        "--output",
        type=Path,
        default=Path(__file__).with_name("era5_darmstadt_frankfurt_2025_apr_sep.csv"),
    )
    parser.add_argument(
        "--manifest",
        type=Path,
        default=Path(__file__).with_name("era5_darmstadt_frankfurt_2025_manifest.json"),
    )
    args = parser.parse_args()
    start = date.fromisoformat(args.start_date)
    end = date.fromisoformat(args.end_date)

    rows = []
    summaries = []
    requests = []
    for location in LOCATIONS:
        url = build_archive_url(
            location["latitude"],
            location["longitude"],
            start,
            end,
            model="era5",
        )
        payload = fetch_archive(url)
        observations = normalize_open_meteo_daily(payload)
        summary = aggregate_season(observations, start, end)
        if not summary.calendar_complete:
            raise RuntimeError(f"Incomplete calendar coverage for {location['name']}.")
        if summary.precipitation_total_mm is None or summary.et0_reference_total_mm is None:
            raise RuntimeError(f"Incomplete precipitation or ET0 data for {location['name']}.")

        for observation in observations:
            rows.append(
                {
                    "station_id": location["station_id"],
                    "location_name": location["name"],
                    "date": observation.day.isoformat(),
                    "precipitation_sum_mm": observation.precipitation_sum_mm,
                    "temperature_mean_c": observation.temperature_mean_c,
                    "temperature_min_c": observation.temperature_min_c,
                    "temperature_max_c": observation.temperature_max_c,
                    "et0_fao_mm": observation.et0_reference_mm,
                    "source_id": "openmeteo_era5_v1",
                }
            )
        summaries.append(
            {
                **location,
                "returned_grid_coordinates": {
                    "latitude": payload.get("latitude"),
                    "longitude": payload.get("longitude"),
                },
                "station_elevation_m": None,
                "grid_elevation_m": payload.get("elevation"),
                "spatial_resolution": "ERA5 0.25 degrees (~25 km)",
                "summary": asdict(summary),
                "units": payload.get("daily_units"),
                "evidence_class": "gridded_reanalysis",
                "direct_station_observation": False,
            }
        )
        requests.append({"station_id": location["station_id"], "url": url})

    args.output.parent.mkdir(parents=True, exist_ok=True)
    with args.output.open("w", newline="", encoding="utf-8") as handle:
        writer = csv.DictWriter(handle, fieldnames=FIELDNAMES)
        writer.writeheader()
        writer.writerows(rows)

    manifest = {
        "schema_version": "matrixgame.run-manifest.weather.v0.2",
        "run_id": f"era5-growing-season-{start.isoformat()}-{end.isoformat()}",
        "retrieved_on": date.today().isoformat(),
        "evidence_class": "gridded_reanalysis",
        "source": "Open-Meteo Historical Weather API; ERA5",
        "source_documentation": "https://open-meteo.com/en/docs/historical-weather-api",
        "license": "CC BY 4.0; attribution required",
        "period": {"start": start.isoformat(), "end": end.isoformat()},
        "locations": summaries,
        "requests": requests,
        "output_file": str(args.output),
        "record_count": len(rows),
        "limitations": [
            "Reanalysis is not a direct station observation.",
            "The requested coordinates are mapped to a grid cell; retain returned grid coordinates.",
            "No field soil observations are joined by this script.",
            "The existing aggregate Farm Patch model is not calibrated by this weather snapshot alone.",
        ],
    }
    args.manifest.write_text(
        json.dumps(manifest, ensure_ascii=False, indent=2) + "\n",
        encoding="utf-8",
    )
    print(f"Wrote {len(rows)} daily rows to {args.output}")
    print(f"Wrote source and run metadata to {args.manifest}")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
