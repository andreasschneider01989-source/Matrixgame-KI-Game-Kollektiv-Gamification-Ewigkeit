"""Copernicus Sentinel-2 STAC scene-catalogue adapter.

This module ingests product metadata only. It does not download imagery pixels,
authenticate to asset storage, calculate vegetation indices or infer crop state.
"""
from __future__ import annotations

from dataclasses import dataclass
from datetime import datetime
import json
import math
from typing import Any, Mapping, Sequence
from urllib.parse import urlencode, urlparse
from urllib.request import Request, urlopen


STAC_API_BASE = "https://stac.dataspace.copernicus.eu/v1"
SENTINEL_COLLECTION = "sentinel-2-l2a"
DEFAULT_FIELDS = (
    "id",
    "properties.datetime",
    "properties.eo:cloud_cover",
    "properties.platform",
)


@dataclass(frozen=True)
class SentinelScene:
    scene_id: str
    acquired_at: str
    cloud_cover_pct: float
    platform: str
    product_url: str
    bbox_wgs84: tuple[float, ...]


@dataclass(frozen=True)
class SentinelCatalogPage:
    scenes: tuple[SentinelScene, ...]
    next_url: str | None


def _parse_datetime(value: str, name: str) -> datetime:
    if not isinstance(value, str) or not value.strip():
        raise ValueError(f"{name} must be a non-empty ISO-8601 date-time.")
    try:
        parsed = datetime.fromisoformat(value.replace("Z", "+00:00"))
    except ValueError as exc:
        raise ValueError(f"{name} must be an ISO-8601 date-time.") from exc
    if parsed.utcoffset() is None:
        raise ValueError(f"{name} must include a timezone.")
    return parsed


def _validate_catalogue_url(url: str) -> None:
    parsed = urlparse(url)
    if (
        parsed.scheme != "https"
        or parsed.netloc != "stac.dataspace.copernicus.eu"
        or not parsed.path.startswith("/v1/")
    ):
        raise ValueError("URL is not on the allow-listed Copernicus Data Space STAC v1 endpoint.")


def build_sentinel_search_url(
    bbox_wgs84: Sequence[float],
    start_datetime: str,
    end_datetime: str,
    limit: int = 100,
) -> str:
    """Build a bounded STAC search with product metadata fields only."""
    if len(bbox_wgs84) != 4:
        raise ValueError("bbox_wgs84 must contain west, south, east and north.")
    west, south, east, north = (float(value) for value in bbox_wgs84)
    if any(not math.isfinite(value) for value in (west, south, east, north)):
        raise ValueError("Bounding-box coordinates must be finite.")
    if not -180 <= west <= 180 or not -180 <= east <= 180:
        raise ValueError("Longitude values must be between -180 and 180.")
    if not -90 <= south <= 90 or not -90 <= north <= 90:
        raise ValueError("Latitude values must be between -90 and 90.")
    if west >= east or south >= north:
        raise ValueError("Bounding box must have positive width and height.")
    start = _parse_datetime(start_datetime, "start_datetime")
    end = _parse_datetime(end_datetime, "end_datetime")
    if start > end:
        raise ValueError("start_datetime must not be after end_datetime.")
    if isinstance(limit, bool) or not 1 <= int(limit) <= 1000:
        raise ValueError("limit must be an integer between 1 and 1000.")

    params = {
        "collections": SENTINEL_COLLECTION,
        "bbox": ",".join(str(value) for value in (west, south, east, north)),
        "datetime": f"{start.isoformat()}/{end.isoformat()}",
        "limit": str(int(limit)),
        "fields": ",".join(DEFAULT_FIELDS),
    }
    return f"{STAC_API_BASE}/search?{urlencode(params)}"


def fetch_stac_json(url: str, timeout_seconds: int = 30) -> Mapping[str, Any]:
    """Fetch JSON from the allow-listed Copernicus STAC endpoint."""
    _validate_catalogue_url(url)
    request = Request(
        url,
        headers={
            "Accept": "application/geo+json, application/json",
            "User-Agent": "Matrixgame-Evolution-Lab/0.1 (+open research prototype)",
        },
    )
    with urlopen(request, timeout=timeout_seconds) as response:
        payload = json.loads(response.read().decode("utf-8"))
    if not isinstance(payload, dict):
        raise ValueError("Copernicus STAC returned a non-object JSON payload.")
    return payload


def parse_sentinel_feature_collection(
    payload: Mapping[str, Any],
) -> SentinelCatalogPage:
    """Normalize STAC product metadata while retaining the source product URL."""
    if payload.get("type") != "FeatureCollection":
        raise ValueError("STAC response must be a FeatureCollection.")
    raw_features = payload.get("features")
    if not isinstance(raw_features, list):
        raise ValueError("STAC FeatureCollection must contain a features array.")

    scenes: list[SentinelScene] = []
    scene_ids: set[str] = set()
    for feature in raw_features:
        if not isinstance(feature, Mapping):
            raise ValueError("Each STAC feature must be an object.")
        scene_id = feature.get("id")
        properties = feature.get("properties")
        if not isinstance(scene_id, str) or not scene_id.strip():
            raise ValueError("Every STAC feature must have a non-empty id.")
        if scene_id in scene_ids:
            raise ValueError(f"Duplicate Sentinel scene ID: {scene_id}")
        if not isinstance(properties, Mapping):
            raise ValueError(f"{scene_id}: properties must be an object.")

        acquired_at = properties.get("datetime")
        _parse_datetime(acquired_at, f"{scene_id}.datetime")
        cloud_cover = properties.get("eo:cloud_cover")
        if isinstance(cloud_cover, bool):
            raise ValueError(f"{scene_id}: cloud cover must be numeric.")
        try:
            cloud_value = float(cloud_cover)
        except (TypeError, ValueError) as exc:
            raise ValueError(f"{scene_id}: cloud cover must be numeric.") from exc
        if not math.isfinite(cloud_value) or not 0 <= cloud_value <= 100:
            raise ValueError(f"{scene_id}: cloud cover must be between 0 and 100.")

        platform = properties.get("platform")
        if not isinstance(platform, str) or not platform.strip():
            raise ValueError(f"{scene_id}: platform must be a non-empty string.")
        links = feature.get("links", [])
        product_link = next(
            (
                link.get("href")
                for link in links
                if isinstance(link, Mapping) and link.get("rel") == "self"
            ),
            None,
        )
        if not isinstance(product_link, str):
            raise ValueError(f"{scene_id}: a product self link is required.")
        _validate_catalogue_url(product_link)

        raw_bbox = feature.get("bbox")
        if (
            not isinstance(raw_bbox, list)
            or len(raw_bbox) not in {4, 6}
            or any(not math.isfinite(float(value)) for value in raw_bbox)
        ):
            raise ValueError(f"{scene_id}: bbox must have four or six finite values.")

        scenes.append(
            SentinelScene(
                scene_id=scene_id,
                acquired_at=acquired_at,
                cloud_cover_pct=cloud_value,
                platform=platform,
                product_url=product_link,
                bbox_wgs84=tuple(float(value) for value in raw_bbox),
            )
        )
        scene_ids.add(scene_id)

    next_url = None
    for link in payload.get("links", []):
        if isinstance(link, Mapping) and link.get("rel") == "next":
            candidate_url = link.get("href")
            if not isinstance(candidate_url, str):
                raise ValueError("STAC next link must contain a URL.")
            _validate_catalogue_url(candidate_url)
            next_url = candidate_url
            break

    return SentinelCatalogPage(scenes=tuple(scenes), next_url=next_url)


def filter_scenes_by_cloud_cover(
    scenes: Sequence[SentinelScene],
    max_cloud_cover_pct: float,
) -> tuple[SentinelScene, ...]:
    """Screen candidate products by tile-level cloud cover, not local pixel quality."""
    threshold = float(max_cloud_cover_pct)
    if not math.isfinite(threshold) or not 0 <= threshold <= 100:
        raise ValueError("max_cloud_cover_pct must be between 0 and 100.")
    return tuple(
        scene for scene in scenes if scene.cloud_cover_pct <= threshold
    )
