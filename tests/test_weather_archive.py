from datetime import date

import pytest

from matrixgame_science.weather_archive import (
    aggregate_season,
    build_archive_url,
    normalize_open_meteo_daily,
)


def sample_payload():
    return {
        "daily_units": {
            "precipitation_sum": "mm",
            "temperature_2m_mean": "°C",
            "temperature_2m_max": "°C",
            "temperature_2m_min": "°C",
            "et0_fao_evapotranspiration": "mm",
        },
        "daily": {
            "time": ["2025-04-01", "2025-04-02"],
            "precipitation_sum": [2.0, 3.0],
            "temperature_2m_mean": [10.0, 12.0],
            "temperature_2m_min": [4.0, 5.0],
            "temperature_2m_max": [15.0, 17.0],
            "et0_fao_evapotranspiration": [1.0, 2.0],
        },
    }


def test_normalize_and_aggregate_complete_window():
    rows = normalize_open_meteo_daily(sample_payload())
    summary = aggregate_season(rows, date(2025, 4, 1), date(2025, 4, 2))
    assert summary.calendar_complete is True
    assert summary.precipitation_total_mm == pytest.approx(5.0)
    assert summary.et0_reference_total_mm == pytest.approx(3.0)
    assert summary.mean_temperature_c == pytest.approx(11.0)
    assert summary.coldest_daily_min_c == pytest.approx(4.0)
    assert summary.warmest_daily_max_c == pytest.approx(17.0)


def test_partial_precipitation_does_not_claim_complete_total():
    payload = sample_payload()
    payload["daily"]["precipitation_sum"][1] = None
    rows = normalize_open_meteo_daily(payload)
    summary = aggregate_season(rows, "2025-04-01", "2025-04-02")
    assert summary.precipitation_valid_days == 1
    assert summary.precipitation_total_mm is None
    assert summary.et0_reference_total_mm == pytest.approx(3.0)


def test_missing_calendar_day_does_not_claim_complete_total():
    rows = normalize_open_meteo_daily(sample_payload())
    summary = aggregate_season(rows, "2025-04-01", "2025-04-03")
    assert summary.calendar_complete is False
    assert summary.precipitation_total_mm is None


def test_rejects_unexpected_unit_instead_of_silent_conversion():
    payload = sample_payload()
    payload["daily_units"]["precipitation_sum"] = "cm"
    with pytest.raises(ValueError, match="Unexpected unit"):
        normalize_open_meteo_daily(payload)


def test_rejects_mismatched_array_lengths():
    payload = sample_payload()
    payload["daily"]["et0_fao_evapotranspiration"] = [1.0]
    with pytest.raises(ValueError, match="matching daily.time"):
        normalize_open_meteo_daily(payload)


def test_rejects_duplicate_or_unsorted_dates():
    payload = sample_payload()
    payload["daily"]["time"] = ["2025-04-02", "2025-04-02"]
    with pytest.raises(ValueError, match="strictly increasing"):
        normalize_open_meteo_daily(payload)


def test_rejects_negative_precipitation():
    payload = sample_payload()
    payload["daily"]["precipitation_sum"][0] = -0.1
    with pytest.raises(ValueError, match="non-negative"):
        normalize_open_meteo_daily(payload)


def test_archive_url_is_explicit_and_validated():
    url = build_archive_url(49.8809, 8.6779, "2025-04-01", "2025-09-30", model="era5")
    assert url.startswith("https://archive-api.open-meteo.com/v1/archive?")
    assert "models=era5" in url
    assert "start_date=2025-04-01" in url
    with pytest.raises(ValueError):
        build_archive_url(91, 8.0, "2025-04-01", "2025-09-30")
