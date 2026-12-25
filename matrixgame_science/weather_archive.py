"""Open-Meteo ERA5 daily weather ingestion and strict seasonal aggregation.

The normalizer accepts an API payload or a saved JSON response. It validates
unit labels and array lengths, preserves missing values, and refuses to call
a partial interval total a complete seasonal total.
"""
from __future__ import annotations

from dataclasses import dataclass
from datetime import date, timedelta
import json
import math
from typing import Any, Mapping
from urllib.parse import urlencode
from urllib.request import Request, urlopen


API_BASE = "https://archive-api.open-meteo.com/v1/archive"
DAILY_VARIABLES = (
    "precipitation_sum",
    "temperature_2m_mean",
    "temperature_2m_max",
    "temperature_2m_min",
    "et0_fao_evapotranspiration",
)
EXPECTED_UNITS = {
    "precipitation_sum": "mm",
    "temperature_2m_mean": "°C",
    "temperature_2m_max": "°C",
    "temperature_2m_min": "°C",
    "et0_fao_evapotranspiration": "mm",
}


@dataclass(frozen=True)
class DailyWeatherObservation:
    day: date
    precipitation_sum_mm: float | None
    temperature_mean_c: float | None
    temperature_min_c: float | None
    temperature_max_c: float | None
    et0_reference_mm: float | None


@dataclass(frozen=True)
class SeasonWeatherSummary:
    date_start: str
    date_end: str
    expected_days: int
    records_in_window: int
    calendar_complete: bool
    precipitation_valid_days: int
    et0_valid_days: int
    mean_temperature_valid_days: int
    precipitation_total_mm: float | None
    et0_reference_total_mm: float | None
    mean_temperature_c: float | None
    coldest_daily_min_c: float | None
    warmest_daily_max_c: float | None


def _parse_date(value: str | date, name: str) -> date:
    try:
        return value if isinstance(value, date) else date.fromisoformat(value)
    except (TypeError, ValueError) as exc:
        raise ValueError(f"{name} must be an ISO-8601 date.") from exc


def build_archive_url(
    latitude: float,
    longitude: float,
    start_date: str | date,
    end_date: str | date,
    model: str = "era5",
    timezone: str = "Europe/Berlin",
) -> str:
    """Build a reproducible API URL with explicit model and variable selection."""
    start = _parse_date(start_date, "start_date")
    end = _parse_date(end_date, "end_date")
    if start > end:
        raise ValueError("start_date must not be after end_date.")
    lat = float(latitude)
    lon = float(longitude)
    if not math.isfinite(lat) or not -90.0 <= lat <= 90.0:
        raise ValueError("latitude must be finite and between -90 and 90.")
    if not math.isfinite(lon) or not -180.0 <= lon <= 180.0:
        raise ValueError("longitude must be finite and between -180 and 180.")
    if not model or not model.strip():
        raise ValueError("model must be non-empty.")
    params = {
        "latitude": str(lat),
        "longitude": str(lon),
        "start_date": start.isoformat(),
        "end_date": end.isoformat(),
        "daily": ",".join(DAILY_VARIABLES),
        "timezone": timezone,
        "models": model,
    }
    return API_BASE + "?" + urlencode(params)


def fetch_archive(url: str, timeout_seconds: int = 30) -> Mapping[str, Any]:
    """Fetch one public JSON archive response; tests should use saved fixtures."""
    if not url.startswith(API_BASE + "?"):
        raise ValueError("Only the configured Open-Meteo archive endpoint is accepted.")
    request = Request(
        url,
        headers={"User-Agent": "Matrixgame-Evolution-Lab/0.2 (+open research prototype)"},
    )
    with urlopen(request, timeout=timeout_seconds) as response:
        payload = json.loads(response.read().decode("utf-8"))
    if not isinstance(payload, dict):
        raise ValueError("Open-Meteo returned a non-object JSON payload.")
    return payload


def _optional_number(value: Any, name: str, non_negative: bool = False) -> float | None:
    if value is None:
        return None
    if isinstance(value, bool):
        raise ValueError(f"{name} must be numeric or null.")
    try:
        number = float(value)
    except (TypeError, ValueError) as exc:
        raise ValueError(f"{name} must be numeric or null.") from exc
    if not math.isfinite(number):
        raise ValueError(f"{name} must be finite.")
    if non_negative and number < 0.0:
        raise ValueError(f"{name} must be non-negative.")
    return number


def normalize_open_meteo_daily(
    payload: Mapping[str, Any],
) -> list[DailyWeatherObservation]:
    """Normalize daily values to the package's canonical units."""
    daily = payload.get("daily")
    units = payload.get("daily_units")
    if not isinstance(daily, Mapping) or not isinstance(units, Mapping):
        raise ValueError("Payload must contain daily and daily_units objects.")

    for variable, expected_unit in EXPECTED_UNITS.items():
        if units.get(variable) != expected_unit:
            raise ValueError(
                f"Unexpected unit for {variable}: {units.get(variable)!r}; "
                f"expected {expected_unit!r}."
            )

    dates = daily.get("time")
    if not isinstance(dates, list) or not dates:
        raise ValueError("daily.time must be a non-empty list.")

    arrays: dict[str, list[Any]] = {}
    for variable in DAILY_VARIABLES:
        values = daily.get(variable)
        if not isinstance(values, list) or len(values) != len(dates):
            raise ValueError(f"{variable} must be a list matching daily.time.")
        arrays[variable] = values

    result: list[DailyWeatherObservation] = []
    previous_day: date | None = None
    for index, raw_day in enumerate(dates):
        current_day = _parse_date(raw_day, "daily.time")
        if previous_day is not None and current_day <= previous_day:
            raise ValueError("Daily dates must be strictly increasing and unique.")
        previous_day = current_day
        result.append(
            DailyWeatherObservation(
                day=current_day,
                precipitation_sum_mm=_optional_number(
                    arrays["precipitation_sum"][index],
                    "precipitation_sum",
                    non_negative=True,
                ),
                temperature_mean_c=_optional_number(
                    arrays["temperature_2m_mean"][index], "temperature_2m_mean"
                ),
                temperature_min_c=_optional_number(
                    arrays["temperature_2m_min"][index], "temperature_2m_min"
                ),
                temperature_max_c=_optional_number(
                    arrays["temperature_2m_max"][index], "temperature_2m_max"
                ),
                et0_reference_mm=_optional_number(
                    arrays["et0_fao_evapotranspiration"][index],
                    "et0_fao_evapotranspiration",
                    non_negative=True,
                ),
            )
        )
    return result


def aggregate_season(
    observations: list[DailyWeatherObservation],
    start_date: str | date,
    end_date: str | date,
) -> SeasonWeatherSummary:
    """Aggregate a date window; totals are None unless calendar and values are complete."""
    start = _parse_date(start_date, "start_date")
    end = _parse_date(end_date, "end_date")
    if start > end:
        raise ValueError("start_date must not be after end_date.")

    selected = sorted(
        (row for row in observations if start <= row.day <= end),
        key=lambda row: row.day,
    )
    selected_dates = [row.day for row in selected]
    expected_days = (end - start).days + 1
    expected_dates = [start + timedelta(days=offset) for offset in range(expected_days)]
    if len(set(selected_dates)) != len(selected_dates):
        raise ValueError("Duplicate daily observations in aggregation window.")
    calendar_complete = selected_dates == expected_dates

    precipitation = [row.precipitation_sum_mm for row in selected]
    et0 = [row.et0_reference_mm for row in selected]
    mean_temp = [row.temperature_mean_c for row in selected]
    min_temp = [row.temperature_min_c for row in selected]
    max_temp = [row.temperature_max_c for row in selected]

    precipitation_valid = sum(value is not None for value in precipitation)
    et0_valid = sum(value is not None for value in et0)
    temperature_valid = sum(value is not None for value in mean_temp)

    precipitation_total = (
        sum(value for value in precipitation if value is not None)
        if calendar_complete and precipitation_valid == expected_days
        else None
    )
    et0_total = (
        sum(value for value in et0 if value is not None)
        if calendar_complete and et0_valid == expected_days
        else None
    )
    valid_temperatures = [value for value in mean_temp if value is not None]
    valid_min = [value for value in min_temp if value is not None]
    valid_max = [value for value in max_temp if value is not None]

    return SeasonWeatherSummary(
        date_start=start.isoformat(),
        date_end=end.isoformat(),
        expected_days=expected_days,
        records_in_window=len(selected),
        calendar_complete=calendar_complete,
        precipitation_valid_days=precipitation_valid,
        et0_valid_days=et0_valid,
        mean_temperature_valid_days=temperature_valid,
        precipitation_total_mm=precipitation_total,
        et0_reference_total_mm=et0_total,
        mean_temperature_c=(
            sum(valid_temperatures) / len(valid_temperatures)
            if valid_temperatures
            else None
        ),
        coldest_daily_min_c=min(valid_min) if valid_min else None,
        warmest_daily_max_c=max(valid_max) if valid_max else None,
    )
