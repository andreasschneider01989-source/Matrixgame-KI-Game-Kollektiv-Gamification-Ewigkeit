import pytest

from matrixgame_science.satellite_catalog import (
    build_sentinel_search_url,
    filter_scenes_by_cloud_cover,
    parse_sentinel_feature_collection,
)


def sample_payload():
    return {
        "type": "FeatureCollection",
        "links": [
            {
                "rel": "next",
                "href": (
                    "https://stac.dataspace.copernicus.eu/v1/search"
                    "?token=next-page"
                ),
            }
        ],
        "features": [
            {
                "type": "Feature",
                "id": "S2B_SCENE_CLEAR",
                "bbox": [8.6, 49.8, 8.8, 50.0],
                "properties": {
                    "datetime": "2025-08-11T10:25:59Z",
                    "eo:cloud_cover": 0.5,
                    "platform": "sentinel-2b",
                },
                "links": [
                    {
                        "rel": "self",
                        "href": (
                            "https://stac.dataspace.copernicus.eu/v1/collections/"
                            "sentinel-2-l2a/items/S2B_SCENE_CLEAR"
                        ),
                    }
                ],
            },
            {
                "type": "Feature",
                "id": "S2A_SCENE_CLOUDY",
                "bbox": [8.6, 49.8, 8.8, 50.0],
                "properties": {
                    "datetime": "2025-08-08T10:27:01Z",
                    "eo:cloud_cover": 85.0,
                    "platform": "sentinel-2a",
                },
                "links": [
                    {
                        "rel": "self",
                        "href": (
                            "https://stac.dataspace.copernicus.eu/v1/collections/"
                            "sentinel-2-l2a/items/S2A_SCENE_CLOUDY"
                        ),
                    }
                ],
            },
        ],
    }


def test_build_sentinel_search_url_has_explicit_space_time_and_fields():
    url = build_sentinel_search_url(
        (8.66, 49.87, 8.70, 49.90),
        "2025-04-01T00:00:00Z",
        "2025-09-30T23:59:59Z",
    )
    assert url.startswith("https://stac.dataspace.copernicus.eu/v1/search?")
    assert "sentinel-2-l2a" in url
    assert "2025-04-01" in url
    assert "2025-09-30" in url


def test_build_sentinel_search_rejects_invalid_bounding_box():
    with pytest.raises(ValueError, match="positive width"):
        build_sentinel_search_url(
            (8.7, 49.9, 8.6, 49.8),
            "2025-04-01T00:00:00Z",
            "2025-09-30T23:59:59Z",
        )


def test_build_sentinel_search_requires_timezone():
    with pytest.raises(ValueError, match="timezone"):
        build_sentinel_search_url(
            (8.6, 49.8, 8.8, 50.0),
            "2025-04-01T00:00:00",
            "2025-09-30T23:59:59Z",
        )


def test_parse_feature_collection_preserves_scene_metadata_and_next_link():
    page = parse_sentinel_feature_collection(sample_payload())
    assert len(page.scenes) == 2
    assert page.scenes[0].scene_id == "S2B_SCENE_CLEAR"
    assert page.scenes[0].cloud_cover_pct == pytest.approx(0.5)
    assert page.scenes[0].bbox_wgs84 == (8.6, 49.8, 8.8, 50.0)
    assert page.next_url.endswith("token=next-page")


def test_cloud_cover_filter_does_not_change_source_metadata():
    page = parse_sentinel_feature_collection(sample_payload())
    clear = filter_scenes_by_cloud_cover(page.scenes, 20)
    assert tuple(scene.scene_id for scene in clear) == ("S2B_SCENE_CLEAR",)
    assert page.scenes[1].cloud_cover_pct == 85.0


def test_parse_rejects_out_of_range_cloud_cover():
    payload = sample_payload()
    payload["features"][0]["properties"]["eo:cloud_cover"] = 101
    with pytest.raises(ValueError, match="between 0 and 100"):
        parse_sentinel_feature_collection(payload)


def test_parse_rejects_next_link_outside_the_allow_list():
    payload = sample_payload()
    payload["links"][0]["href"] = "https://example.com/redirect"
    with pytest.raises(ValueError, match="allow-listed"):
        parse_sentinel_feature_collection(payload)


def test_parse_rejects_duplicate_scene_ids():
    payload = sample_payload()
    payload["features"][1]["id"] = payload["features"][0]["id"]
    with pytest.raises(ValueError, match="Duplicate Sentinel"):
        parse_sentinel_feature_collection(payload)
