"""Spatial Gaia landscape model v0.1.

A small, seeded 2D grid experiment with explicit water and carbon budgets,
local downhill surface-water transport, plant/fungal pools, and a simplified
drought-vs-fast-growth allele-frequency model.

This is an educational MODEL, not a calibrated forecast or field reconstruction.
"""
from __future__ import annotations

from dataclasses import asdict, dataclass
import hashlib
import json
import math
from pathlib import Path
import random
from typing import Any

BIOME_NAMES = {
    0: "SAVANNA",
    1: "WOODLAND",
    2: "WETLAND",
    3: "WATER",
    4: "ROCK",
}


@dataclass(frozen=True)
class SpatialParameters:
    soil_water_capacity_mm: float = 22.0
    rainfall_multiplier: float = 1.0
    surface_flow_fraction: float = 0.24
    infiltration_fraction: float = 0.28
    surface_evaporation_fraction: float = 0.035
    soil_evaporation_fraction: float = 0.012
    grass_photosynthesis_rate: float = 0.065
    shrub_photosynthesis_rate: float = 0.034
    tree_photosynthesis_rate: float = 0.027
    plant_respiration_fraction: float = 0.23
    plant_growth_allocation: float = 0.72
    fungal_allocation: float = 0.08
    litter_allocation: float = 0.20
    litter_decomposition_rate: float = 0.012
    soil_carbon_respiration_rate: float = 0.0003
    drought_selection_strength: float = 0.40
    wet_selection_strength: float = 0.35
    mutation_rate: float = 0.0015
    genotype_mixing_rate: float = 0.025


def _clamp(value: float, lower: float, upper: float) -> float:
    return max(lower, min(upper, value))


def _sum(values: list[float]) -> float:
    return math.fsum(values)


def _neighbors(index: int, width: int, height: int) -> list[tuple[int, int, int]]:
    x = index % width
    y = index // width
    result: list[tuple[int, int, int]] = []
    for dy in (-1, 0, 1):
        for dx in (-1, 0, 1):
            if dx == 0 and dy == 0:
                continue
            nx, ny = x + dx, y + dy
            if 0 <= nx < width and 0 <= ny < height:
                result.append((ny * width + nx, dx, dy))
    return result


def _make_initial_map(width: int, height: int, seed: int, capacity: float) -> dict[str, list[Any]]:
    rng = random.Random(seed)
    elevation: list[float] = []
    biomes: list[int] = []
    soil_water: list[float] = []
    surface_water: list[float] = []
    grass: list[float] = []
    shrub: list[float] = []
    tree: list[float] = []
    fungi: list[float] = []
    litter: list[float] = []
    soil_carbon: list[float] = []
    nutrient: list[float] = []
    drought_allele: list[float] = []

    for y in range(height):
        for x in range(width):
            xn = x / max(1, width - 1)
            yn = y / max(1, height - 1)
            noise = rng.uniform(-0.035, 0.035)
            ridge = (
                0.12 * math.sin(xn * 7.0)
                + 0.10 * math.cos(yn * 6.0)
                + 0.055 * math.sin((xn + yn) * 9.0)
            )
            height_value = _clamp(0.48 + ridge + noise, 0.02, 0.98)

            # A fixed habitat mosaic: savanna, woodland, wetland, water and rock.
            # Open savanna is a native habitat, not an automatic candidate for forest.
            river_center = 0.70 * width + 2.2 * math.sin(yn * 8.0)
            is_river = abs(x - river_center) < 0.75 and yn > 0.30
            if is_river:
                biome = 3
            elif yn > 0.70 and xn > 0.42 and height_value < 0.62:
                biome = 2
            elif height_value > 0.70 and yn < 0.72:
                biome = 4
            elif xn > 0.66 and height_value < 0.78:
                biome = 1
            else:
                biome = 0

            elevation.append(height_value)
            biomes.append(biome)
            if biome == 3:
                soil_water.append(0.0)
                surface_water.append(9.0 + rng.random() * 2.0)
                grass.append(0.0)
                shrub.append(0.0)
                tree.append(0.0)
                fungi.append(0.01)
                litter.append(0.0)
                soil_carbon.append(0.05)
                nutrient.append(0.0)
                drought_allele.append(0.5)
                continue

            moisture_gradient = 0.55 + 0.55 * yn
            soil_water.append(min(capacity, capacity * (0.16 + 0.15 * moisture_gradient + rng.random() * 0.07)))
            surface_water.append(0.0)
            if biome == 4:
                grass.append(0.0)
                shrub.append(0.0)
                tree.append(0.0)
                fungi.append(0.01)
                litter.append(0.01)
                soil_carbon.append(0.03)
                nutrient.append(0.08)
                drought_allele.append(0.65)
            elif biome == 1:
                grass.append(0.35 + rng.random() * 0.28)
                shrub.append(0.20 + rng.random() * 0.30)
                tree.append(0.85 + rng.random() * 0.75)
                fungi.append(0.25 + rng.random() * 0.18)
                litter.append(0.75 + rng.random() * 0.50)
                soil_carbon.append(1.6 + rng.random() * 0.7)
                nutrient.append(0.58 + rng.random() * 0.20)
                drought_allele.append(0.24 + rng.random() * 0.08)
            elif biome == 2:
                grass.append(0.55 + rng.random() * 0.55)
                shrub.append(0.08 + rng.random() * 0.14)
                tree.append(0.05 + rng.random() * 0.15)
                fungi.append(0.20 + rng.random() * 0.20)
                litter.append(0.45 + rng.random() * 0.40)
                soil_carbon.append(1.1 + rng.random() * 0.6)
                nutrient.append(0.62 + rng.random() * 0.18)
                drought_allele.append(0.34 + rng.random() * 0.10)
            else:
                grass.append(0.90 + rng.random() * 0.90)
                shrub.append(0.12 + rng.random() * 0.25)
                tree.append(0.04 + rng.random() * 0.12)
                fungi.append(0.11 + rng.random() * 0.15)
                litter.append(0.40 + rng.random() * 0.38)
                soil_carbon.append(0.7 + rng.random() * 0.45)
                nutrient.append(0.36 + rng.random() * 0.24)
                drought_allele.append(0.55 + rng.random() * 0.12)

    return {
        "elevation": elevation,
        "biomes": biomes,
        "soil_water_mm": soil_water,
        "surface_water_mm": surface_water,
        "grass_carbon_g_m2": grass,
        "shrub_carbon_g_m2": shrub,
        "tree_carbon_g_m2": tree,
        "fungal_carbon_g_m2": fungi,
        "litter_carbon_g_m2": litter,
        "soil_carbon_g_m2": soil_carbon,
        "nutrient_index": nutrient,
        "drought_allele_frequency": drought_allele,
    }


def _carbon_total(state: dict[str, list[float]]) -> float:
    keys = (
        "grass_carbon_g_m2", "shrub_carbon_g_m2", "tree_carbon_g_m2",
        "fungal_carbon_g_m2", "litter_carbon_g_m2", "soil_carbon_g_m2",
    )
    return math.fsum(_sum(state[key]) for key in keys)


def _water_total(state: dict[str, list[float]]) -> float:
    return _sum(state["soil_water_mm"]) + _sum(state["surface_water_mm"])


def _round_array(values: list[float], digits: int = 4) -> list[float]:
    return [round(float(value), digits) for value in values]


def simulate_spatial_world(
    *,
    width: int = 36,
    height: int = 24,
    days: int = 32,
    seed: int = 42,
    scenario_id: str = "balanced",
    rainfall_multiplier: float = 1.0,
    snapshot_interval: int = 2,
    parameters: SpatialParameters | None = None,
) -> dict[str, Any]:
    """Simulate a synthetic 2D habitat mosaic with spatial hydrology and adaptation."""
    if not isinstance(width, int) or not 8 <= width <= 96:
        raise ValueError("width must be an integer between 8 and 96")
    if not isinstance(height, int) or not 8 <= height <= 72:
        raise ValueError("height must be an integer between 8 and 72")
    if not isinstance(days, int) or not 1 <= days <= 365:
        raise ValueError("days must be an integer between 1 and 365")
    if not isinstance(seed, int) or seed < 0:
        raise ValueError("seed must be a non-negative integer")
    if not isinstance(snapshot_interval, int) or snapshot_interval < 1:
        raise ValueError("snapshot_interval must be a positive integer")
    if not math.isfinite(rainfall_multiplier) or not 0.0 <= rainfall_multiplier <= 3.0:
        raise ValueError("rainfall_multiplier must be finite and between 0 and 3")

    params = parameters or SpatialParameters()
    if not math.isfinite(params.soil_water_capacity_mm) or params.soil_water_capacity_mm <= 0:
        raise ValueError("soil_water_capacity_mm must be positive and finite")
    fractions = (
        params.surface_flow_fraction, params.infiltration_fraction,
        params.surface_evaporation_fraction, params.soil_evaporation_fraction,
        params.plant_respiration_fraction, params.plant_growth_allocation,
        params.fungal_allocation, params.litter_allocation,
        params.mutation_rate, params.genotype_mixing_rate,
    )
    if any(not math.isfinite(value) or not 0.0 <= value <= 1.0 for value in fractions):
        raise ValueError("fractions must be finite and between 0 and 1")
    if abs(params.plant_growth_allocation + params.fungal_allocation + params.litter_allocation - 1.0) > 1e-9:
        raise ValueError("carbon allocation fractions must sum to 1")

    rng = random.Random(seed)
    state = _make_initial_map(width, height, seed, params.soil_water_capacity_mm)
    cell_count = width * height
    neighbours = [_neighbors(i, width, height) for i in range(cell_count)]
    initial_water = _water_total(state)
    initial_carbon = _carbon_total(state)
    snapshots: list[dict[str, Any]] = []
    cumulative_rain = 0.0
    cumulative_evaporation = 0.0
    cumulative_transpiration = 0.0
    cumulative_runoff = 0.0
    cumulative_gpp = 0.0
    cumulative_co2 = 0.0
    max_water_residual = 0.0
    max_carbon_residual = 0.0

    def make_snapshot(day: int, flow_dx: list[float], flow_dy: list[float], flow_strength: list[float], daily_gpp: list[float]) -> None:
        grass = state["grass_carbon_g_m2"]
        shrub = state["shrub_carbon_g_m2"]
        tree = state["tree_carbon_g_m2"]
        land = [i for i, biome in enumerate(state["biomes"]) if biome not in (3, 4)]
        drought_mean = (
            math.fsum(state["drought_allele_frequency"][i] * grass[i] for i in land)
            / max(1e-12, math.fsum(grass[i] for i in land))
        )
        richness_total = 0
        woody_cover = 0
        for i in land:
            richness_total += int(grass[i] > 0.08) + int(shrub[i] > 0.08) + int(tree[i] > 0.08)
            woody_cover += int(shrub[i] + tree[i] > 0.18)
        avg_richness = richness_total / max(1, len(land))
        total_veg = _sum(grass) + _sum(shrub) + _sum(tree)
        total_fungi = _sum(state["fungal_carbon_g_m2"])
        total_carbon = _carbon_total(state)
        total_water = _water_total(state)
        snapshots.append({
            "day": day,
            "soil_water_mm": _round_array(state["soil_water_mm"]),
            "surface_water_mm": _round_array(state["surface_water_mm"]),
            "grass_carbon_g_m2": _round_array(grass),
            "shrub_carbon_g_m2": _round_array(shrub),
            "tree_carbon_g_m2": _round_array(tree),
            "fungal_carbon_g_m2": _round_array(state["fungal_carbon_g_m2"]),
            "litter_carbon_g_m2": _round_array(state["litter_carbon_g_m2"]),
            "soil_carbon_g_m2": _round_array(state["soil_carbon_g_m2"]),
            "nutrient_index": _round_array(state["nutrient_index"]),
            "drought_allele_frequency": _round_array(state["drought_allele_frequency"]),
            "flow_dx": flow_dx[:],
            "flow_dy": flow_dy[:],
            "flow_strength_mm": _round_array(flow_strength),
            "gpp_g_c_m2_day": _round_array(daily_gpp),
            "metrics": {
                "total_water_mm": round(total_water, 5),
                "mean_soil_moisture_fraction": round(
                    _sum(state["soil_water_mm"][i] for i in land)
                    / (max(1, len(land)) * params.soil_water_capacity_mm), 5
                ),
                "total_vegetation_carbon_g_m2": round(total_veg, 5),
                "total_fungal_carbon_g_m2": round(total_fungi, 5),
                "total_carbon_g_m2": round(total_carbon, 5),
                "mean_drought_allele_frequency": round(drought_mean, 5),
                "mean_guild_richness_proxy": round(avg_richness, 5),
                "woody_cover_cells": woody_cover,
                "gross_photosynthesis_g_c_m2_day": round(_sum(daily_gpp), 5),
                "cumulative_gross_photosynthesis_g_c_m2": round(cumulative_gpp, 5),
                "cumulative_co2_returned_g_c_m2": round(cumulative_co2, 5),
                "cumulative_rain_mm": round(cumulative_rain, 5),
                "cumulative_evaporation_mm": round(cumulative_evaporation, 5),
                "cumulative_transpiration_mm": round(cumulative_transpiration, 5),
                "cumulative_runoff_out_mm": round(cumulative_runoff, 5),
            },
        })

    zero = [0.0] * cell_count
    make_snapshot(0, zero, zero, zero, zero)

    for day in range(1, days + 1):
        water_start = _water_total(state)
        carbon_start = _carbon_total(state)
        soil = state["soil_water_mm"]
        surface = state["surface_water_mm"]
        rain_total = 0.0
        seasonal_window = day % 16
        event_strength = 1.0 if seasonal_window in (1, 2, 3, 4, 5) else 0.08
        seasonal_factor = 0.85 + 0.25 * math.sin((day / 16.0) * 2.0 * math.pi)
        for i, biome in enumerate(state["biomes"]):
            if biome == 3:
                continue
            y = i // width
            south_gradient = 0.72 + 0.58 * (y / max(1, height - 1))
            rain = (
                params.rainfall_multiplier * rainfall_multiplier * event_strength
                * seasonal_factor * south_gradient * rng.uniform(0.65, 1.35)
            )
            rain_total += rain
            soil[i] += rain * 0.64
            surface[i] += rain * 0.36
            overflow = max(0.0, soil[i] - params.soil_water_capacity_mm)
            if overflow:
                soil[i] -= overflow
                surface[i] += overflow

        # Route surface water to the steepest lower neighbour. Transfers are simultaneous.
        incoming = [0.0] * cell_count
        outgoing = [0.0] * cell_count
        flow_dx = [0.0] * cell_count
        flow_dy = [0.0] * cell_count
        flow_strength = [0.0] * cell_count
        runoff_out = 0.0
        elevation = state["elevation"]
        for i, water in enumerate(surface):
            if water <= 1e-12:
                continue
            best = None
            best_drop = 0.0
            for j, dx, dy in neighbours[i]:
                drop = elevation[i] - elevation[j]
                if drop > best_drop:
                    best_drop = drop
                    best = (j, dx, dy)
            if best is not None:
                j, dx, dy = best
                amount = water * min(0.46, params.surface_flow_fraction + best_drop * 0.34)
                outgoing[i] += amount
                incoming[j] += amount
                flow_dx[i] = float(dx)
                flow_dy[i] = float(dy)
                flow_strength[i] = amount
            else:
                x, y = i % width, i // width
                if x in (0, width - 1) or y in (0, height - 1):
                    amount = water * 0.025
                    outgoing[i] += amount
                    runoff_out += amount

        next_surface = [surface[i] - outgoing[i] + incoming[i] for i in range(cell_count)]
        surface_evap_total = 0.0
        soil_evap_total = 0.0
        transpiration_total = 0.0
        for i, biome in enumerate(state["biomes"]):
            if biome == 3:
                evap = next_surface[i] * 0.006
                next_surface[i] -= evap
                surface_evap_total += evap
                continue
            infiltration = min(
                next_surface[i],
                max(0.0, params.soil_water_capacity_mm - soil[i]) * params.infiltration_fraction,
            )
            soil[i] += infiltration
            next_surface[i] -= infiltration
            surface_evap = next_surface[i] * params.surface_evaporation_fraction
            next_surface[i] -= surface_evap
            surface_evap_total += surface_evap
            vegetation = (
                state["grass_carbon_g_m2"][i]
                + state["shrub_carbon_g_m2"][i]
                + state["tree_carbon_g_m2"][i]
            )
            soil_evap = min(soil[i], soil[i] * params.soil_evaporation_fraction)
            transpiration = min(max(0.0, soil[i] - soil_evap), vegetation * 0.0018)
            soil[i] -= soil_evap + transpiration
            soil_evap_total += soil_evap
            transpiration_total += transpiration

        # Photosynthesis and carbon allocation to plants, fungi and litter.
        gpp = [0.0] * cell_count
        co2_return = 0.0
        grass = state["grass_carbon_g_m2"]
        shrub = state["shrub_carbon_g_m2"]
        tree = state["tree_carbon_g_m2"]
        fungi = state["fungal_carbon_g_m2"]
        litter = state["litter_carbon_g_m2"]
        soil_c = state["soil_carbon_g_m2"]
        nutrient = state["nutrient_index"]
        drought_p = state["drought_allele_frequency"]
        new_drought_p = drought_p[:]

        for i, biome in enumerate(state["biomes"]):
            if biome in (3, 4):
                continue
            moisture = _clamp(soil[i] / params.soil_water_capacity_mm, 0.0, 1.0)
            shade = _clamp(1.0 - tree[i] * 0.035 - shrub[i] * 0.025, 0.35, 1.0)
            light = shade * (0.90 + 0.10 * math.sin(day * 0.7))
            p = drought_p[i]
            adaptation = 0.72 + 0.34 * p * (1.0 - moisture) + 0.18 * (1.0 - p) * moisture
            nutrient_factor = 0.55 + 0.45 * _clamp(nutrient[i], 0.0, 1.0)
            temp_factor = 0.94 + 0.06 * math.sin(day * 0.22)
            g_grass = grass[i] * params.grass_photosynthesis_rate * (0.12 + 0.88 * moisture) * light * adaptation * nutrient_factor * temp_factor
            g_shrub = shrub[i] * params.shrub_photosynthesis_rate * (0.10 + 0.90 * moisture) * light * nutrient_factor * temp_factor
            g_tree = tree[i] * params.tree_photosynthesis_rate * (0.08 + 0.92 * moisture) * light * nutrient_factor * temp_factor
            total_gpp = g_grass + g_shrub + g_tree
            gpp[i] = total_gpp
            plant_resp = total_gpp * params.plant_respiration_fraction
            net_assimilation = total_gpp - plant_resp
            plant_growth = net_assimilation * params.plant_growth_allocation
            fungal_input = net_assimilation * params.fungal_allocation
            litter_input = net_assimilation * params.litter_allocation
            if total_gpp > 1e-12:
                grass[i] += plant_growth * (g_grass / total_gpp)
                shrub[i] += plant_growth * (g_shrub / total_gpp)
                tree[i] += plant_growth * (g_tree / total_gpp)
            fungi[i] += fungal_input
            litter[i] += litter_input
            co2_return += plant_resp

            # Plant and fungal mortality is transferred to detritus, not lost.
            grass_mortality = grass[i] * 0.0012
            shrub_mortality = shrub[i] * 0.0008
            tree_mortality = tree[i] * 0.0005
            grass[i] -= grass_mortality
            shrub[i] -= shrub_mortality
            tree[i] -= tree_mortality
            litter[i] += grass_mortality + shrub_mortality + tree_mortality

            fungal_resp = fungi[i] * 0.0042 * (0.30 + 0.70 * moisture)
            fungal_mortality = fungi[i] * 0.0008
            fungi[i] -= fungal_resp + fungal_mortality
            litter[i] += fungal_mortality
            co2_return += fungal_resp

            fungal_factor = _clamp(fungi[i] / (fungi[i] + 0.35), 0.0, 1.0)
            decomposition = min(
                litter[i],
                litter[i] * params.litter_decomposition_rate * (0.20 + 0.80 * moisture) * (0.45 + 0.55 * fungal_factor),
            )
            litter[i] -= decomposition
            fungi[i] += decomposition * 0.12
            soil_c[i] += decomposition * 0.28
            co2_return += decomposition * 0.60
            soil_resp = soil_c[i] * params.soil_carbon_respiration_rate * (0.25 + 0.75 * moisture)
            soil_c[i] -= soil_resp
            co2_return += soil_resp
            nutrient[i] = _clamp(nutrient[i] + decomposition * 0.008 - plant_growth * 0.003, 0.0, 1.0)

            # Local selection + weak neighbour mixing + mutation between two strategies.
            drought_fitness = 1.0 + params.drought_selection_strength * (1.0 - moisture)
            fast_fitness = 1.0 + params.wet_selection_strength * moisture
            selected = (p * drought_fitness) / max(1e-12, p * drought_fitness + (1.0 - p) * fast_fitness)
            local_values = [drought_p[j] for j, _, _ in neighbours[i] if state["biomes"][j] not in (3, 4)]
            local_mean = math.fsum(local_values) / len(local_values) if local_values else p
            mutation = (rng.random() - 0.5) * 2.0 * params.mutation_rate
            new_drought_p[i] = _clamp(
                selected + (local_mean - selected) * params.genotype_mixing_rate + mutation,
                0.01,
                0.99,
            )
        state["drought_allele_frequency"] = new_drought_p

        water_end = _water_total({"soil_water_mm": soil, "surface_water_mm": next_surface})
        evaporation = surface_evap_total + soil_evap_total
        water_residual = water_start + rain_total - (water_end + evaporation + transpiration_total + runoff_out)
        carbon_end = _carbon_total(state)
        carbon_residual = carbon_start + _sum(gpp) - co2_return - carbon_end
        max_water_residual = max(max_water_residual, abs(water_residual))
        max_carbon_residual = max(max_carbon_residual, abs(carbon_residual))

        state["surface_water_mm"] = next_surface
        cumulative_rain += rain_total
        cumulative_evaporation += evaporation
        cumulative_transpiration += transpiration_total
        cumulative_runoff += runoff_out
        cumulative_gpp += _sum(gpp)
        cumulative_co2 += co2_return

        if day % snapshot_interval == 0 or day == days:
            make_snapshot(day, flow_dx, flow_dy, flow_strength, gpp)

    identity = {
        "model_id": "gaia.spatial_world.grid_ecology",
        "model_version": "0.1.0",
        "scenario_id": scenario_id,
        "seed": seed,
        "width": width,
        "height": height,
        "days": days,
        "rainfall_multiplier": rainfall_multiplier,
        "parameters": asdict(params),
    }
    canonical = json.dumps(identity, sort_keys=True, separators=(",", ":"))
    run_id = "gaia-world-" + hashlib.sha256(canonical.encode("utf-8")).hexdigest()[:16]
    return {
        "scenario_id": scenario_id,
        "run_id": run_id,
        "model_id": "gaia.spatial_world.grid_ecology",
        "model_version": "0.1.0",
        "seed": seed,
        "days": days,
        "rainfall_multiplier": rainfall_multiplier,
        "parameters": asdict(params),
        "snapshots": snapshots,
        "validation": {
            "mass_balance": "PASS" if max_water_residual < 1e-8 and max_carbon_residual < 1e-8 else "FAIL",
            "initial_water_mm": initial_water,
            "final_water_mm": _water_total(state),
            "cumulative_rain_mm": cumulative_rain,
            "cumulative_evaporation_mm": cumulative_evaporation,
            "cumulative_transpiration_mm": cumulative_transpiration,
            "cumulative_runoff_out_mm": cumulative_runoff,
            "max_abs_water_balance_residual_mm": max_water_residual,
            "initial_carbon_g_m2": initial_carbon,
            "final_carbon_g_m2": _carbon_total(state),
            "cumulative_gross_photosynthesis_g_c_m2": cumulative_gpp,
            "cumulative_co2_returned_g_c_m2": cumulative_co2,
            "max_abs_carbon_balance_residual_g_c_m2": max_carbon_residual,
            "empirical_validation": "NOT_PERFORMED",
            "field_validation": "NOT_PERFORMED",
        },
    }


def build_demo_bundle(
    *,
    width: int = 36,
    height: int = 24,
    days: int = 32,
    seed: int = 42,
    snapshot_interval: int = 4,
) -> dict[str, Any]:
    """Build baseline, drought and wet scenarios on the same initial grid."""
    first_state = _make_initial_map(width, height, seed, SpatialParameters().soil_water_capacity_mm)
    static_map = {
        "width": width,
        "height": height,
        "elevation": _round_array(first_state["elevation"]),
        "biomes": first_state["biomes"],
        "biome_names": BIOME_NAMES,
        "grid_reference": "synthetic, not georeferenced",
    }
    scenarios = [
        simulate_spatial_world(width=width, height=height, days=days, seed=seed, scenario_id="baseline", rainfall_multiplier=1.0, snapshot_interval=snapshot_interval),
        simulate_spatial_world(width=width, height=height, days=days, seed=seed, scenario_id="drought", rainfall_multiplier=0.48, snapshot_interval=snapshot_interval),
        simulate_spatial_world(width=width, height=height, days=days, seed=seed, scenario_id="wetter", rainfall_multiplier=1.35, snapshot_interval=snapshot_interval),
    ]
    return {
        "schema_id": "matrixgame.gaia_spatial_world.bundle",
        "schema_version": "0.1.0",
        "meta": {
            "title": "Gaia Commons — spatial ecosystem evolution lab",
            "epistemic_status": "MODEL",
            "implementation_status": "PROTOTYPE",
            "scientific_validation": "NOT_PERFORMED",
            "field_validation": "NOT_PERFORMED",
            "region_label": "Synthetic savanna–woodland–wetland mosaic",
            "seed": seed,
            "days": days,
            "units": {
                "water": "mm per cell",
                "carbon": "g C m-2 per cell",
                "nutrient_index": "dimensionless illustrative proxy (not measured N/P)",
                "elevation": "relative synthetic elevation (0..1)",
                "evolution": "local drought-adapted allele frequency (0..1)",
            },
            "note": (
                "A synthetic 2D teaching model. Satellite imagery shown in the viewer is a separate real-world reference, "
                "not a georeferenced input or validation dataset for this grid."
            ),
        },
        "map": static_map,
        "scenarios": scenarios,
    }


def write_bundle(bundle: dict[str, Any], path: str | Path) -> Path:
    target = Path(path)
    target.parent.mkdir(parents=True, exist_ok=True)
    target.write_text(json.dumps(bundle, separators=(",", ":"), ensure_ascii=False) + "\n", encoding="utf-8")
    return target
