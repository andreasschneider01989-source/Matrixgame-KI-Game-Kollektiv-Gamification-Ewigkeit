"""Deterministic, deliberately small seasonal farm-patch reference model.

This is a transparent teaching model, not an agronomic forecast. All model
coefficients are supplied by the scenario; no coefficient is silently inferred.
"""
from __future__ import annotations

from dataclasses import dataclass
import math


def _non_negative(value: float, name: str) -> float:
    number = float(value)
    if not math.isfinite(number) or number < 0.0:
        raise ValueError(f"{name} must be finite and non-negative.")
    return number


def _fraction(value: float, name: str) -> float:
    number = float(value)
    if not math.isfinite(number) or not 0.0 <= number <= 1.0:
        raise ValueError(f"{name} must be finite and between 0 and 1.")
    return number


@dataclass(frozen=True)
class FarmPatchState:
    """State at the beginning of a season.

    Water is mm in the modeled root zone. Nutrients are kg element/ha.
    Soil organic carbon is kg C/ha.
    """
    soil_water_mm: float
    mineral_n_kg_ha: float
    available_p_kg_ha: float
    soil_organic_carbon_kg_c_ha: float


@dataclass(frozen=True)
class SeasonConditions:
    """Season-level boundary conditions and deliberately coarse parameters."""
    rainfall_mm: float
    irrigation_mm: float
    infiltration_capacity_mm: float
    reference_et_demand_mm: float
    soil_evaporation_share: float
    potential_biomass_kg_dm_ha: float
    field_capacity_mm: float
    wilting_point_mm: float
    biomass_carbon_fraction: float
    soil_carbon_decomposition_fraction: float
    n_leaching_coefficient_per_mm: float
    p_leaching_coefficient_per_mm: float


@dataclass(frozen=True)
class ManagementPlan:
    """One management strategy and its explicit model parameters."""
    plan_id: str
    infiltration_capacity_multiplier: float
    soil_evaporation_reduction_fraction: float
    fertilizer_n_kg_ha: float
    fertilizer_p_kg_ha: float
    net_biological_n_input_kg_ha: float
    net_mineralization_n_kg_ha: float
    net_mineralization_p_kg_ha: float
    n_requirement_kg_per_kg_dm: float
    p_requirement_kg_per_kg_dm: float
    harvest_fraction: float
    residue_fraction: float
    potential_biomass_multiplier: float


@dataclass(frozen=True)
class FarmPatchResult:
    """End-of-season stocks, flows and elemental/water-balance residuals."""
    plan_id: str
    effective_et_demand_mm: float
    actual_et_mm: float
    water_stress_factor: float
    soil_water_next_mm: float
    runoff_mm: float
    drainage_mm: float
    mineral_n_next_kg_ha: float
    available_p_next_kg_ha: float
    n_leached_kg_ha: float
    p_leached_kg_ha: float
    n_uptake_kg_ha: float
    p_uptake_kg_ha: float
    biomass_produced_kg_dm_ha: float
    harvestable_biomass_kg_dm_ha: float
    residue_biomass_kg_dm_ha: float
    residue_carbon_kg_c_ha: float
    soil_carbon_decomposed_kg_c_ha: float
    soil_organic_carbon_next_kg_c_ha: float
    soil_carbon_change_kg_c_ha: float
    limiting_factor: str
    water_balance_residual_mm: float
    n_balance_residual_kg_ha: float
    p_balance_residual_kg_ha: float
    carbon_balance_residual_kg_c_ha: float


def _validate_inputs(
    state: FarmPatchState,
    conditions: SeasonConditions,
    plan: ManagementPlan,
) -> None:
    if not plan.plan_id or not plan.plan_id.strip():
        raise ValueError("plan_id must be a non-empty string.")

    for name in (
        "soil_water_mm", "mineral_n_kg_ha", "available_p_kg_ha",
        "soil_organic_carbon_kg_c_ha",
    ):
        _non_negative(getattr(state, name), name)

    for name in (
        "rainfall_mm", "irrigation_mm", "infiltration_capacity_mm",
        "reference_et_demand_mm", "potential_biomass_kg_dm_ha",
        "field_capacity_mm", "wilting_point_mm",
        "n_leaching_coefficient_per_mm", "p_leaching_coefficient_per_mm",
    ):
        _non_negative(getattr(conditions, name), name)

    _fraction(conditions.soil_evaporation_share, "soil_evaporation_share")
    _fraction(conditions.biomass_carbon_fraction, "biomass_carbon_fraction")
    _fraction(conditions.soil_carbon_decomposition_fraction, "soil_carbon_decomposition_fraction")
    if conditions.field_capacity_mm <= 0.0:
        raise ValueError("field_capacity_mm must be positive.")
    if conditions.wilting_point_mm >= conditions.field_capacity_mm:
        raise ValueError("wilting_point_mm must be below field_capacity_mm.")
    if not conditions.wilting_point_mm <= state.soil_water_mm <= conditions.field_capacity_mm:
        raise ValueError("Initial soil_water_mm must lie between wilting point and field capacity.")

    _non_negative(plan.infiltration_capacity_multiplier, "infiltration_capacity_multiplier")
    if plan.infiltration_capacity_multiplier <= 0.0:
        raise ValueError("infiltration_capacity_multiplier must be positive.")
    _fraction(plan.soil_evaporation_reduction_fraction, "soil_evaporation_reduction_fraction")
    for name in (
        "fertilizer_n_kg_ha", "fertilizer_p_kg_ha", "net_biological_n_input_kg_ha",
        "net_mineralization_n_kg_ha", "net_mineralization_p_kg_ha",
        "n_requirement_kg_per_kg_dm", "p_requirement_kg_per_kg_dm",
        "potential_biomass_multiplier",
    ):
        _non_negative(getattr(plan, name), name)
    if plan.n_requirement_kg_per_kg_dm <= 0.0 or plan.p_requirement_kg_per_kg_dm <= 0.0:
        raise ValueError("N and P requirements per kg dry biomass must be positive.")
    if plan.potential_biomass_multiplier <= 0.0:
        raise ValueError("potential_biomass_multiplier must be positive.")
    _fraction(plan.harvest_fraction, "harvest_fraction")
    _fraction(plan.residue_fraction, "residue_fraction")
    if not math.isclose(plan.harvest_fraction + plan.residue_fraction, 1.0, rel_tol=0.0, abs_tol=1e-9):
        raise ValueError("harvest_fraction and residue_fraction must sum to 1.")


def run_season(
    state: FarmPatchState,
    conditions: SeasonConditions,
    plan: ManagementPlan,
) -> FarmPatchResult:
    """Run one deterministic seasonal transition of a single field patch.

    Process order: water input/runoff/infiltration/drainage/ET; nutrient inputs
    and drainage-linked leaching; nutrient-limited biomass; harvest/residue;
    soil-carbon decomposition and residue return.

    Net biological N input is a coarse available-pool proxy. The model omits
    within-season timing, root-zone stratification, weather sequence, crops'
    explicit N/P partitioning, root residues, microbial diversity and pests.
    """
    _validate_inputs(state, conditions, plan)

    # 1) Water: all seasonal precipitation and irrigation enter as one aggregate.
    total_water_input = conditions.rainfall_mm + conditions.irrigation_mm
    effective_infiltration_capacity = (
        conditions.infiltration_capacity_mm * plan.infiltration_capacity_multiplier
    )
    runoff = max(0.0, total_water_input - effective_infiltration_capacity)
    infiltrated_water = total_water_input - runoff
    pre_drainage_water = state.soil_water_mm + infiltrated_water
    drainage = max(0.0, pre_drainage_water - conditions.field_capacity_mm)
    stored_water = min(conditions.field_capacity_mm, pre_drainage_water)

    # Cover can reduce only the soil-evaporation share, not crop transpiration.
    effective_et_demand = conditions.reference_et_demand_mm * (
        1.0 - conditions.soil_evaporation_share * plan.soil_evaporation_reduction_fraction
    )
    plant_available_water = max(0.0, stored_water - conditions.wilting_point_mm)
    actual_et = min(effective_et_demand, plant_available_water)
    soil_water_next = stored_water - actual_et
    water_stress = actual_et / effective_et_demand if effective_et_demand > 0.0 else 1.0
    water_residual = (
        state.soil_water_mm + total_water_input - runoff - drainage - actual_et - soil_water_next
    )

    # 2) Nutrients: drainage-linked leaching is an explicit, simplified proxy.
    n_input = (
        plan.fertilizer_n_kg_ha
        + plan.net_mineralization_n_kg_ha
        + plan.net_biological_n_input_kg_ha
    )
    p_input = plan.fertilizer_p_kg_ha + plan.net_mineralization_p_kg_ha
    n_pool_before_leaching = state.mineral_n_kg_ha + n_input
    p_pool_before_leaching = state.available_p_kg_ha + p_input
    n_leached_fraction = min(1.0, conditions.n_leaching_coefficient_per_mm * drainage)
    p_leached_fraction = min(1.0, conditions.p_leaching_coefficient_per_mm * drainage)
    n_leached = n_pool_before_leaching * n_leached_fraction
    p_leached = p_pool_before_leaching * p_leached_fraction
    n_available = n_pool_before_leaching - n_leached
    p_available = p_pool_before_leaching - p_leached

    # 3) Biomass is limited by the minimum of water, N and P supply factors.
    potential_biomass = conditions.potential_biomass_kg_dm_ha * plan.potential_biomass_multiplier
    if potential_biomass > 0.0:
        n_factor = min(1.0, n_available / (potential_biomass * plan.n_requirement_kg_per_kg_dm))
        p_factor = min(1.0, p_available / (potential_biomass * plan.p_requirement_kg_per_kg_dm))
    else:
        n_factor = p_factor = 1.0
    factors = (("water", water_stress), ("nitrogen", n_factor), ("phosphorus", p_factor))
    limiting_factor, limiting_value = min(factors, key=lambda pair: pair[1])
    biomass_produced = potential_biomass * limiting_value
    n_uptake = biomass_produced * plan.n_requirement_kg_per_kg_dm
    p_uptake = biomass_produced * plan.p_requirement_kg_per_kg_dm
    n_next = n_available - n_uptake
    p_next = p_available - p_uptake
    n_residual = n_pool_before_leaching - n_leached - n_uptake - n_next
    p_residual = p_pool_before_leaching - p_leached - p_uptake - p_next

    # 4) Plant biomass is partitioned into harvested dry matter and residues.
    harvestable_biomass = biomass_produced * plan.harvest_fraction
    residue_biomass = biomass_produced * plan.residue_fraction
    residue_carbon = residue_biomass * conditions.biomass_carbon_fraction
    harvested_carbon = harvestable_biomass * conditions.biomass_carbon_fraction

    # 5) Soil carbon: one seasonal first-order decomposition approximation.
    carbon_decomposed = (
        state.soil_organic_carbon_kg_c_ha * conditions.soil_carbon_decomposition_fraction
    )
    soil_carbon_next = state.soil_organic_carbon_kg_c_ha - carbon_decomposed + residue_carbon
    carbon_residual = (
        state.soil_organic_carbon_kg_c_ha
        + biomass_produced * conditions.biomass_carbon_fraction
        - carbon_decomposed
        - harvested_carbon
        - soil_carbon_next
    )

    return FarmPatchResult(
        plan_id=plan.plan_id,
        effective_et_demand_mm=effective_et_demand,
        actual_et_mm=actual_et,
        water_stress_factor=water_stress,
        soil_water_next_mm=soil_water_next,
        runoff_mm=runoff,
        drainage_mm=drainage,
        mineral_n_next_kg_ha=n_next,
        available_p_next_kg_ha=p_next,
        n_leached_kg_ha=n_leached,
        p_leached_kg_ha=p_leached,
        n_uptake_kg_ha=n_uptake,
        p_uptake_kg_ha=p_uptake,
        biomass_produced_kg_dm_ha=biomass_produced,
        harvestable_biomass_kg_dm_ha=harvestable_biomass,
        residue_biomass_kg_dm_ha=residue_biomass,
        residue_carbon_kg_c_ha=residue_carbon,
        soil_carbon_decomposed_kg_c_ha=carbon_decomposed,
        soil_organic_carbon_next_kg_c_ha=soil_carbon_next,
        soil_carbon_change_kg_c_ha=soil_carbon_next - state.soil_organic_carbon_kg_c_ha,
        limiting_factor=limiting_factor,
        water_balance_residual_mm=water_residual,
        n_balance_residual_kg_ha=n_residual,
        p_balance_residual_kg_ha=p_residual,
        carbon_balance_residual_kg_c_ha=carbon_residual,
    )
