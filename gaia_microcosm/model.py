"""Small, reproducible dryland-biocrust model for the Matrixgame Gaia MVP.

This is an educational flux model, not a calibrated ecological forecast.
It tracks water and carbon pools, with explicit conservation checks.
"""
from __future__ import annotations

from dataclasses import asdict, dataclass, replace
import hashlib
import json
import math
from pathlib import Path
import random
from typing import Any

from lumini_compiler import compile_file, run_ir

MODEL_ID = "gaia.dryland_biocrust.microcosm"
MODEL_VERSION = "0.1.0"
_ALLOWED_LUMINI_OVERRIDES = {
    "eps_allocation_fraction",
    "fungal_assimilation_fraction",
}


@dataclass(frozen=True)
class Parameters:
    water_capacity_mm: float = 8.0
    potential_evaporation_mm_day: float = 0.62
    max_photosynthesis_rate_per_day: float = 0.24
    eps_allocation_fraction: float = 0.18
    cyanobacteria_respiration_rate_per_day: float = 0.025
    cyanobacteria_mortality_rate_per_day: float = 0.006
    fungal_respiration_rate_per_day: float = 0.018
    fungal_mortality_rate_per_day: float = 0.004
    decomposition_rate_per_day: float = 0.10
    fungal_assimilation_fraction: float = 0.32
    eps_decay_rate_per_day: float = 0.018


@dataclass(frozen=True)
class InitialState:
    water_mm: float = 2.2
    cyanobacteria_biomass_c_g_m2: float = 1.6
    fungal_biomass_c_g_m2: float = 0.65
    eps_carbon_g_m2: float = 0.55
    detritus_carbon_g_m2: float = 1.0


def _clamp(value: float, lower: float, upper: float) -> float:
    return max(lower, min(upper, value))


def load_lumini_overrides(path: str | Path, parameters: Parameters | None = None) -> Parameters:
    """Compile safe LUMINI parameters and apply allow-listed fractions only."""
    base = parameters or Parameters()
    ir = compile_file(path)
    manifest = run_ir(ir)
    outputs = manifest.get("outputs", {})
    if not outputs:
        raise ValueError("LUMINI parameter model did not produce any outputs")

    overrides: dict[str, float] = {}
    for name, result in outputs.items():
        if name not in _ALLOWED_LUMINI_OVERRIDES:
            raise ValueError(f"LUMINI output {name!r} is not an allowed Gaia parameter")
        if result.get("dimension") != [0, 0, 0, 0, 0, 0, 0]:
            raise ValueError(f"LUMINI parameter {name!r} must be dimensionless")
        value = float(result["value_si"])
        if not math.isfinite(value) or not 0.0 <= value <= 1.0:
            raise ValueError(f"LUMINI parameter {name!r} must be finite and between 0 and 1")
        overrides[name] = value
    return replace(base, **overrides)


def _total_carbon(state: dict[str, float]) -> float:
    return sum(state[key] for key in (
        "cyanobacteria_biomass_c_g_m2",
        "fungal_biomass_c_g_m2",
        "eps_carbon_g_m2",
        "detritus_carbon_g_m2",
    ))


def simulate(
    days: int = 21,
    seed: int = 42,
    parameters: Parameters | None = None,
    initial_state: InitialState | None = None,
    lumini_parameters: str | Path | None = None,
) -> dict[str, Any]:
    """Run a deterministic-for-seed daily microcosm experiment and return JSON data."""
    if not isinstance(days, int) or not 1 <= days <= 3650:
        raise ValueError("days must be an integer between 1 and 3650")
    if not isinstance(seed, int) or seed < 0:
        raise ValueError("seed must be a non-negative integer")

    params = parameters or Parameters()
    if lumini_parameters is not None:
        params = load_lumini_overrides(lumini_parameters, params)
    initial = initial_state or InitialState()

    if not math.isfinite(params.water_capacity_mm) or params.water_capacity_mm <= 0:
        raise ValueError("water_capacity_mm must be finite and positive")
    fraction_parameters = (params.eps_allocation_fraction, params.fungal_assimilation_fraction)
    if any(not math.isfinite(value) or not 0.0 <= value <= 1.0 for value in fraction_parameters):
        raise ValueError("allocation and assimilation fractions must be finite and between 0 and 1")
    rate_parameters = (
        params.potential_evaporation_mm_day, params.max_photosynthesis_rate_per_day,
        params.cyanobacteria_respiration_rate_per_day, params.cyanobacteria_mortality_rate_per_day,
        params.fungal_respiration_rate_per_day, params.fungal_mortality_rate_per_day,
        params.decomposition_rate_per_day, params.eps_decay_rate_per_day,
    )
    if any(not math.isfinite(value) or value < 0 for value in rate_parameters):
        raise ValueError("all daily rates must be finite and non-negative")

    if not math.isfinite(initial.water_mm) or not 0.0 <= initial.water_mm <= params.water_capacity_mm:
        raise ValueError("initial water must be within the configured storage capacity")
    for name in (
        "cyanobacteria_biomass_c_g_m2",
        "fungal_biomass_c_g_m2",
        "eps_carbon_g_m2",
        "detritus_carbon_g_m2",
    ):
        value = getattr(initial, name)
        if not math.isfinite(value) or value < 0:
            raise ValueError(f"initial pool {name} must be finite and non-negative")

    state = asdict(initial)
    rng = random.Random(seed)
    rain_pattern_mm = (0.0, 0.8, 0.0, 0.0, 2.6, 0.0, 0.2)
    snapshots: list[dict[str, Any]] = []
    cumulative_fixed = 0.0
    cumulative_co2 = 0.0
    cumulative_rain = 0.0
    cumulative_evaporation = 0.0
    cumulative_runoff = 0.0
    max_water_residual = 0.0
    max_carbon_residual = 0.0

    def snapshot(tick: int, fluxes: dict[str, float], water_residual: float, carbon_residual: float) -> dict[str, Any]:
        carbon_total = _total_carbon(state)
        moisture = _clamp(state["water_mm"] / params.water_capacity_mm, 0.0, 1.0)
        return {
            "tick": tick,
            "day": tick,
            **{key: round(value, 10) for key, value in state.items()},
            "living_biomass_carbon_g_m2": round(
                state["cyanobacteria_biomass_c_g_m2"] + state["fungal_biomass_c_g_m2"], 10
            ),
            "total_carbon_g_m2": round(carbon_total, 10),
            "moisture_fraction": round(moisture, 10),
            "cumulative_carbon_fixed_g_m2": round(cumulative_fixed, 10),
            "cumulative_co2_returned_g_m2": round(cumulative_co2, 10),
            "cumulative_rain_mm": round(cumulative_rain, 10),
            "cumulative_evaporation_mm": round(cumulative_evaporation, 10),
            "cumulative_runoff_mm": round(cumulative_runoff, 10),
            "fluxes": {key: round(value, 10) for key, value in fluxes.items()},
            "checks": {
                "water_balance_residual_mm": round(water_residual, 12),
                "carbon_balance_residual_g_m2": round(carbon_residual, 12),
            },
        }

    snapshots.append(snapshot(0, {}, 0.0, 0.0))

    for day in range(days):
        water_start = state["water_mm"]
        carbon_start = _total_carbon(state)
        rain_nominal = rain_pattern_mm[day % len(rain_pattern_mm)]
        rain_mm = rain_nominal * rng.uniform(0.85, 1.15) if rain_nominal > 0 else 0.0
        water_before_evaporation = water_start + rain_mm
        runoff_mm = max(0.0, water_before_evaporation - params.water_capacity_mm)
        available_water = min(params.water_capacity_mm, water_before_evaporation)
        moisture = _clamp(available_water / params.water_capacity_mm, 0.0, 1.0)

        temperature_c = 23.0 + 3.0 * math.sin((day + 1) * 2.0 * math.pi / 11.0)
        temperature_factor = _clamp(1.0 + 0.015 * (temperature_c - 20.0), 0.5, 1.5)
        light_fraction = _clamp(0.82 + 0.12 * math.sin((day + 2) * 2.0 * math.pi / 7.0), 0.0, 1.0)

        cyano_start = state["cyanobacteria_biomass_c_g_m2"]
        fungal_start = state["fungal_biomass_c_g_m2"]
        eps_start = state["eps_carbon_g_m2"]
        detritus_start = state["detritus_carbon_g_m2"]

        gross_photosynthesis = (
            params.max_photosynthesis_rate_per_day
            * cyano_start
            * light_fraction
            * moisture
            * temperature_factor
        )
        eps_input = gross_photosynthesis * params.eps_allocation_fraction
        cyanobacteria_growth = gross_photosynthesis - eps_input

        cyanobacteria_respiration = min(
            cyano_start,
            cyano_start * params.cyanobacteria_respiration_rate_per_day * temperature_factor,
        )
        cyanobacteria_mortality = min(
            max(0.0, cyano_start - cyanobacteria_respiration),
            cyano_start * params.cyanobacteria_mortality_rate_per_day,
        )
        fungal_respiration = min(
            fungal_start,
            fungal_start * params.fungal_respiration_rate_per_day * temperature_factor,
        )
        fungal_mortality = min(
            max(0.0, fungal_start - fungal_respiration),
            fungal_start * params.fungal_mortality_rate_per_day,
        )

        fungal_activity = fungal_start / (fungal_start + 0.4) if fungal_start > 0 else 0.0
        decomposition = min(
            detritus_start,
            detritus_start * params.decomposition_rate_per_day * moisture * fungal_activity,
        )
        fungal_assimilation = decomposition * params.fungal_assimilation_fraction
        eps_available = eps_start + eps_input
        eps_decay = min(
            eps_available,
            eps_available * params.eps_decay_rate_per_day * (0.5 + 0.5 * moisture),
        )

        state["cyanobacteria_biomass_c_g_m2"] = (
            cyano_start + cyanobacteria_growth - cyanobacteria_respiration - cyanobacteria_mortality
        )
        state["fungal_biomass_c_g_m2"] = (
            fungal_start + fungal_assimilation - fungal_respiration - fungal_mortality
        )
        state["eps_carbon_g_m2"] = eps_available - eps_decay
        state["detritus_carbon_g_m2"] = (
            detritus_start + cyanobacteria_mortality + fungal_mortality + eps_decay - decomposition
        )

        eps_cover = _clamp(state["eps_carbon_g_m2"] / (state["eps_carbon_g_m2"] + 2.0), 0.0, 1.0)
        potential_evaporation = (
            params.potential_evaporation_mm_day
            * temperature_factor
            * (1.0 - 0.15 * eps_cover)
        )
        evaporation_mm = min(available_water, potential_evaporation)
        state["water_mm"] = available_water - evaporation_mm

        co2_returned = (
            cyanobacteria_respiration
            + fungal_respiration
            + decomposition
            - fungal_assimilation
        )
        cumulative_fixed += gross_photosynthesis
        cumulative_co2 += co2_returned
        cumulative_rain += rain_mm
        cumulative_evaporation += evaporation_mm
        cumulative_runoff += runoff_mm

        water_residual = water_start + rain_mm - (state["water_mm"] + evaporation_mm + runoff_mm)
        carbon_end = _total_carbon(state)
        carbon_residual = carbon_start + gross_photosynthesis - co2_returned - carbon_end
        max_water_residual = max(max_water_residual, abs(water_residual))
        max_carbon_residual = max(max_carbon_residual, abs(carbon_residual))

        snapshots.append(snapshot(day + 1, {
            "rain_mm": rain_mm,
            "evaporation_mm": evaporation_mm,
            "runoff_mm": runoff_mm,
            "gross_photosynthesis_g_m2": gross_photosynthesis,
            "eps_production_g_m2": eps_input,
            "cyanobacteria_respiration_g_m2": cyanobacteria_respiration,
            "fungal_respiration_g_m2": fungal_respiration,
            "decomposition_g_m2": decomposition,
            "fungal_assimilation_g_m2": fungal_assimilation,
            "co2_returned_g_m2": co2_returned,
        }, water_residual, carbon_residual))

    parameter_data = asdict(params)
    identity = {
        "model_id": MODEL_ID,
        "model_version": MODEL_VERSION,
        "seed": seed,
        "days": days,
        "parameters": parameter_data,
        "initial_state": asdict(initial),
    }
    canonical = json.dumps(identity, sort_keys=True, separators=(",", ":"))
    run_id = "gaia-" + hashlib.sha256(canonical.encode("utf-8")).hexdigest()[:16]

    return {
        "schema_id": "matrixgame.gaia_microcosm.run",
        "schema_version": "0.1.0",
        "meta": {
            "run_id": run_id,
            "model_id": MODEL_ID,
            "model_version": MODEL_VERSION,
            "epistemic_status": "MODEL",
            "implementation_status": "PROTOTYPE",
            "scientific_validation": "NOT_PERFORMED",
            "field_validation": "NOT_PERFORMED",
            "seed": seed,
            "days": days,
            "biome_scenario": "DRYLAND_BIOCRUST",
            "units": {
                "water": "mm",
                "carbon_pools_and_fluxes": "g C m-2",
                "time_step": "day",
            },
            "note": (
                "Illustrative flux model only. It is not calibrated to a field site and does not model "
                "nitrogen, phosphorus, oxygen concentration, species-level diversity or atmospheric oxygen."
            ),
        },
        "parameters": parameter_data,
        "snapshots": snapshots,
        "validation": {
            "mass_balance": "PASS" if max_water_residual < 1e-8 and max_carbon_residual < 1e-8 else "FAIL",
            "max_abs_water_balance_residual_mm": max_water_residual,
            "max_abs_carbon_balance_residual_g_m2": max_carbon_residual,
            "empirical_validation": "NOT_PERFORMED",
        },
    }


def write_run(run: dict[str, Any], path: str | Path) -> Path:
    target = Path(path)
    target.parent.mkdir(parents=True, exist_ok=True)
    target.write_text(json.dumps(run, indent=2, sort_keys=True) + "\n", encoding="utf-8")
    return target
