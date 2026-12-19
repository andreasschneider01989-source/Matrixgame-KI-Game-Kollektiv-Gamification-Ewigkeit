"""Fetch a bounded Sentinel-2 L2A scene catalogue for a Darmstadt test area.

The script stores product metadata only. It does not download the imagery bands.
Run:
    python examples/agriculture/fetch_sentinel2_scene_catalog.py
"""
from __future__ import annotations

from datetime import datetime, timezone
import json
from pathlib import Path
import sys

ROOT = Path(__file__).resolve().parents[2]
sys.path.insert(0, str(ROOT))

from matrixgame_science.satellite_catalog import (  # noqa: E402
    build_sentinel_search_url,
    fetch_stac_json,
    filter_scenes_by_cloud_cover,
    parse_sentinel_feature_collection,
)

BBOX = (8.66, 49.87, 8.70, 49.90)
START = "2025-04-01T00:00:00Z"
END = "2025-09-30T23:59:59Z"
OUTPUT = Path(__file__).with_name("sentinel2_darmstadt_2025_scene_index.json")


def main() -> int:
    url = build_sentinel_search_url(BBOX, START, END, limit=100)
    scenes = []
    page_count = 0
    while url:
        page_count += 1
        if page_count > 20:
            raise RuntimeError("STAC pagination exceeded the safety limit.")
        page = parse_sentinel_feature_collection(fetch_stac_json(url))
        scenes.extend(page.scenes)
        url = page.next_url

    if not scenes:
        raise RuntimeError("The STAC catalogue returned no Sentinel-2 scenes.")

    clear_scenes = filter_scenes_by_cloud_cover(scenes, 20.0)
    example = min(clear_scenes, key=lambda scene: scene.cloud_cover_pct) if clear_scenes else None
    example_assets = []
    if example is not None:
        item = fetch_stac_json(example.product_url)
        for name in ("B04_10m", "B08_10m", "SCL_20m"):
            asset = item.get("assets", {}).get(name)
            if not isinstance(asset, dict):
                raise RuntimeError(f"Expected asset {name} was not present.")
            https = asset.get("alternate", {}).get("https", {})
            example_assets.append(
                {
                    "asset": name,
                    "title": asset.get("title"),
                    "ground_sample_distance_m": asset.get("gsd"),
                    "media_type": asset.get("type"),
                    "roles": asset.get("roles", []),
                    "alternate_https_available": bool(https.get("href")),
                    "https_auth_refs": https.get("auth:refs", []),
                }
            )

    snapshot = {
        "schema_version": "matrixgame.sentinel-scene-index.v0.1",
        "retrieved_at": datetime.now(timezone.utc).isoformat(),
        "provider": "Copernicus Data Space Ecosystem",
        "collection_id": "sentinel-2-l2a",
        "evidence_class": "satellite_product_catalogue_metadata",
        "catalogue_api": "https://stac.dataspace.copernicus.eu/v1/",
        "search": {
            "bbox_wgs84": list(BBOX),
            "datetime": f"{START}/{END}",
            "page_count": page_count,
            "matching_scene_count": len(scenes),
            "scene_count_cloud_cover_le_20pct": len(clear_scenes),
            "query_url": build_sentinel_search_url(BBOX, START, END, limit=100),
        },
        "scenes": [
            {
                "scene_id": scene.scene_id,
                "acquired_at": scene.acquired_at,
                "cloud_cover_pct": scene.cloud_cover_pct,
                "platform": scene.platform,
                "product_metadata_url": scene.product_url,
            }
            for scene in scenes
        ],
        "example_scene": (
            {
                "scene_id": example.scene_id,
                "acquired_at": example.acquired_at,
                "cloud_cover_pct": example.cloud_cover_pct,
                "product_metadata_url": example.product_url,
                "assets": example_assets,
                "access_note": (
                    "Metadata retrieved only; imagery pixel data were not downloaded."
                ),
            }
            if example is not None
            else None
        ),
        "interpretation_limits": [
            "The scene index is catalogue metadata, not a pixel time series.",
            "Cloud cover is tile-level; use the local scene-classification band for pixel screening.",
            "NDVI is a reflectance-derived vegetation index, not direct biomass or yield.",
            "Field boundaries and aggregation rules are needed for field-scale estimates.",
        ],
        "licence_reference": (
            "https://documentation.dataspace.copernicus.eu/General/TermsAndConditions.html"
        ),
    }
    OUTPUT.write_text(
        json.dumps(snapshot, ensure_ascii=False, indent=2) + "\\n",
        encoding="utf-8",
    )
    print(
        f"Saved {len(scenes)} product records; "
        f"{len(clear_scenes)} have tile cloud cover <= 20%."
    )
    print(f"Metadata snapshot: {OUTPUT}")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
