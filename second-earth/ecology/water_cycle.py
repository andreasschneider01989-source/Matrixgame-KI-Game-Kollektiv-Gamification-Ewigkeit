"""Quest 009: deterministic water storage and transfer reference model.

Water volumes are cubic metres per synthetic model cell. Biomass is kilograms.
This is a small educational model, not a calibrated hydrology or ecology model.
"""
from __future__ import annotations

from dataclasses import asdict, dataclass
import math


MODEL_VERSION = "quest-009-water-cycle-0.1"
BALANCE_TOLERANCE_M3 = 1e-12


def _finite_nonnegative(value: float, name: str) -> None:
    if not math.isfinite(value) or value < 0:
        raise ValueError(f"{name} must be finite and non-negative")


@dataclass(frozen=True)
class EcosystemState:
    soil_water_m3: float
    surface_water_m3: float
    biomass_kg: float

    def __post_init__(self) -> None:
        _finite_nonnegative(self.soil_water_m3, "soil_water_m3")
        _finite_nonnegative(self.surface_water_m3, "surface_water_m3")
        _finite_nonnegative(self.biomass_kg, "biomass_kg")


@dataclass(frozen=True)
class WaterCycleParameters:
    soil_capacity_m3: float
    surface_capacity_m3: float
    field_capacity_m3: float
    infiltration_capacity_m3_per_step: float
    drainage_capacity_m3_per_step: float
    evapotranspiration_capacity_m3_per_step: float
    max_growth_kg_per_step: float

    def __post_init__(self) -> None:
        _finite_nonnegative(self.soil_capacity_m3, "soil_capacity_m3")
        if self.soil_capacity_m3 <= 0:
            raise ValueError("soil_capacity_m3 must be positive")
        _finite_nonnegative(self.surface_capacity_m3, "surface_capacity_m3")
        _finite_nonnegative(self.field_capacity_m3, "field_capacity_m3")
        if self.field_capacity_m3 > self.soil_capacity_m3:
            raise ValueError("field_capacity_m3 cannot exceed soil_capacity_m3")
        _finite_nonnegative(
            self.infiltration_capacity_m3_per_step,
            "infiltration_capacity_m3_per_step",
        )
        _finite_nonnegative(
            self.drainage_capacity_m3_per_step,
            "drainage_capacity_m3_per_step",
        )
        _finite_nonnegative(
            self.evapotranspiration_capacity_m3_per_step,
            "evapotranspiration_capacity_m3_per_step",
        )
        _finite_nonnegative(self.max_growth_kg_per_step, "max_growth_kg_per_step")


@dataclass(frozen=True)
class StepForcing:
    rainfall_m3: float
    light_fraction: float

    def __post_init__(self) -> None:
        _finite_nonnegative(self.rainfall_m3, "rainfall_m3")
        if not math.isfinite(self.light_fraction) or not 0 <= self.light_fraction <= 1:
            raise ValueError("light_fraction must be in [0, 1]")


@dataclass(frozen=True)
class WaterBudget:
    initial_storage_m3: float
    rainfall_in_m3: float
    infiltration_internal_m3: float
    runoff_out_m3: float
    drainage_out_m3: float
    evapotranspiration_out_m3: float
    final_storage_m3: float
    balance_residual_m3: float
    soil_moisture_fraction: float
    plant_growth_kg: float


def step_ecosystem(
    state: EcosystemState,
    forcing: StepForcing,
    parameters: WaterCycleParameters,
) -> tuple[EcosystemState, WaterBudget]:
    """Advance one step without mutating the input state.

    Infiltration is an internal transfer. Runoff, drainage and
    evapotranspiration leave the two modelled water stores.
    """
    if state.soil_water_m3 > parameters.soil_capacity_m3:
        raise ValueError("soil water exceeds soil capacity")
    if state.surface_water_m3 > parameters.surface_capacity_m3:
        raise ValueError("surface water exceeds surface capacity")

    initial_storage = state.soil_water_m3 + state.surface_water_m3
    soil = state.soil_water_m3
    surface = state.surface_water_m3 + forcing.rainfall_m3

    infiltration = min(
        surface,
        parameters.infiltration_capacity_m3_per_step,
        parameters.soil_capacity_m3 - soil,
    )
    surface -= infiltration
    soil += infiltration

    runoff = max(0.0, surface - parameters.surface_capacity_m3)
    surface -= runoff

    drainage = min(
        max(0.0, soil - parameters.field_capacity_m3),
        parameters.drainage_capacity_m3_per_step,
    )
    soil -= drainage

    moisture = soil / parameters.soil_capacity_m3
    growth = (
        parameters.max_growth_kg_per_step
        * moisture
        * forcing.light_fraction
    )

    evapotranspiration = min(
        soil, parameters.evapotranspiration_capacity_m3_per_step
    )
    soil -= evapotranspiration

    next_state = EcosystemState(
        soil_water_m3=soil,
        surface_water_m3=surface,
        biomass_kg=state.biomass_kg + growth,
    )
    final_storage = soil + surface
    residual = (
        initial_storage + forcing.rainfall_m3
        - final_storage - runoff - drainage - evapotranspiration
    )
    budget = WaterBudget(
        initial_storage_m3=initial_storage,
        rainfall_in_m3=forcing.rainfall_m3,
        infiltration_internal_m3=infiltration,
        runoff_out_m3=runoff,
        drainage_out_m3=drainage,
        evapotranspiration_out_m3=evapotranspiration,
        final_storage_m3=final_storage,
        balance_residual_m3=residual,
        soil_moisture_fraction=moisture,
        plant_growth_kg=growth,
    )
    if abs(residual) > BALANCE_TOLERANCE_M3:
        raise ArithmeticError("water balance failed to close")
    return next_state, budget


def run_reference_experiment() -> dict:
    """Return a deterministic four-step, serializable soil/plant experiment."""
    parameters = WaterCycleParameters(
        soil_capacity_m3=0.010,
        surface_capacity_m3=0.003,
        field_capacity_m3=0.008,
        infiltration_capacity_m3_per_step=0.002,
        drainage_capacity_m3_per_step=0.0005,
        evapotranspiration_capacity_m3_per_step=0.0003,
        max_growth_kg_per_step=0.020,
    )
    initial = EcosystemState(
        soil_water_m3=0.004,
        surface_water_m3=0.001,
        biomass_kg=0.100,
    )
    forcings = (
        StepForcing(rainfall_m3=0.004, light_fraction=0.8),
        StepForcing(rainfall_m3=0.000, light_fraction=0.9),
        StepForcing(rainfall_m3=0.001, light_fraction=1.0),
        StepForcing(rainfall_m3=0.000, light_fraction=0.7),
    )
    state = initial
    records = []
    for index, forcing in enumerate(forcings, start=1):
        state, budget = step_ecosystem(state, forcing, parameters)
        records.append({
            "step": index,
            "forcing": asdict(forcing),
            "state": asdict(state),
            "budget": asdict(budget),
        })
    return {
        "model_version": MODEL_VERSION,
        "status": "SYNTHETIC_DETERMINISTIC_REFERENCE_MODEL",
        "seed": None,
        "units": {
            "water": "m^3 per synthetic model cell",
            "biomass": "kg",
            "light_fraction": "dimensionless [0, 1]",
        },
        "parameters": asdict(parameters),
        "initial_state": asdict(initial),
        "steps": records,
        "final_state": asdict(state),
    }
