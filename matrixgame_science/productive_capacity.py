"""Transparent, resource-constrained production planning primitives.

All quantities are scenario inputs, not live economic measurements.
The model estimates an upper bound from explicit per-unit requirements.
It does not model prices, markets, monetary transfers, or ecological systems
beyond the explicitly supplied emissions budget.
"""
from __future__ import annotations

from dataclasses import dataclass
import math


def _require_non_negative_finite(value: float, name: str) -> None:
    if isinstance(value, bool) or not isinstance(value, (int, float)):
        raise TypeError(f"{name} must be a numeric value.")
    if not math.isfinite(float(value)) or value < 0:
        raise ValueError(f"{name} must be finite and non-negative.")


@dataclass(frozen=True)
class ResourceAvailability:
    """Available inputs for one planning period; units are explicit SI/common units."""

    energy_kwh: float
    virgin_material_kg: float
    recycled_material_kg: float
    skilled_hours: float
    machine_hours: float
    emissions_budget_kg: float

    def __post_init__(self) -> None:
        for name, value in vars(self).items():
            _require_non_negative_finite(value, name)


@dataclass(frozen=True)
class ProductionRecipe:
    """Input requirements to produce one unit of a specified useful output."""

    energy_kwh_per_unit: float
    material_kg_per_unit: float
    recycled_material_share: float
    skilled_hours_per_unit: float
    machine_hours_per_unit: float
    emissions_kg_per_unit: float

    def __post_init__(self) -> None:
        positive_fields = (
            "energy_kwh_per_unit",
            "material_kg_per_unit",
            "skilled_hours_per_unit",
            "machine_hours_per_unit",
        )
        for name in positive_fields:
            value = getattr(self, name)
            if isinstance(value, bool) or not isinstance(value, (int, float)):
                raise TypeError(f"{name} must be numeric.")
            if not math.isfinite(float(value)) or value <= 0:
                raise ValueError(f"{name} must be finite and positive.")

        _require_non_negative_finite(self.emissions_kg_per_unit, "emissions_kg_per_unit")
        share = self.recycled_material_share
        if isinstance(share, bool) or not isinstance(share, (int, float)):
            raise TypeError("recycled_material_share must be numeric.")
        if not math.isfinite(float(share)) or not 0 <= share <= 1:
            raise ValueError("recycled_material_share must be between 0 and 1.")


@dataclass(frozen=True)
class ResourceUse:
    """Inputs consumed by the proposed production quantity."""

    energy_kwh: float
    virgin_material_kg: float
    recycled_material_kg: float
    skilled_hours: float
    machine_hours: float
    emissions_kg: float


@dataclass(frozen=True)
class ProductionPlan:
    """A transparent, single-period production plan with bottleneck diagnostics."""

    capacity_units: float
    demand_units: float
    produced_units: float
    delivered_units: float
    produced_not_accessible_units: float
    unmet_production_demand_units: float
    binding_constraints: tuple[str, ...]
    resource_use: ResourceUse
    remaining: ResourceAvailability


def plan_production(
    resources: ResourceAvailability,
    recipe: ProductionRecipe,
    demand_units: float,
    access_fraction: float = 1.0,
) -> ProductionPlan:
    """Compute feasible output from the tightest physical input constraint.

    access_fraction separates output from the share that reaches its target
    users. It is not a measure of fairness or actual household access; it is an
    explicit scenario assumption in [0, 1].

    Resource constraints are calculated independently and the minimum sets the
    production capacity. No prices or currency enter the calculation.
    """
    _require_non_negative_finite(demand_units, "demand_units")
    if isinstance(access_fraction, bool) or not isinstance(access_fraction, (int, float)):
        raise TypeError("access_fraction must be numeric.")
    if not math.isfinite(float(access_fraction)) or not 0 <= access_fraction <= 1:
        raise ValueError("access_fraction must be between 0 and 1.")

    virgin_share = 1.0 - recipe.recycled_material_share
    virgin_kg_per_unit = recipe.material_kg_per_unit * virgin_share
    recycled_kg_per_unit = recipe.material_kg_per_unit * recipe.recycled_material_share

    constraints = {
        "energy_kwh": resources.energy_kwh / recipe.energy_kwh_per_unit,
        "virgin_material_kg": (
            math.inf if virgin_kg_per_unit == 0
            else resources.virgin_material_kg / virgin_kg_per_unit
        ),
        "recycled_material_kg": (
            math.inf if recycled_kg_per_unit == 0
            else resources.recycled_material_kg / recycled_kg_per_unit
        ),
        "skilled_hours": resources.skilled_hours / recipe.skilled_hours_per_unit,
        "machine_hours": resources.machine_hours / recipe.machine_hours_per_unit,
        "emissions_budget_kg": (
            math.inf if recipe.emissions_kg_per_unit == 0
            else resources.emissions_budget_kg / recipe.emissions_kg_per_unit
        ),
    }

    capacity = min(constraints.values())
    binding = tuple(
        name
        for name, limit in constraints.items()
        if math.isclose(limit, capacity, rel_tol=1e-10, abs_tol=1e-12)
    )
    produced = min(float(demand_units), capacity)

    use = ResourceUse(
        energy_kwh=produced * recipe.energy_kwh_per_unit,
        virgin_material_kg=produced * virgin_kg_per_unit,
        recycled_material_kg=produced * recycled_kg_per_unit,
        skilled_hours=produced * recipe.skilled_hours_per_unit,
        machine_hours=produced * recipe.machine_hours_per_unit,
        emissions_kg=produced * recipe.emissions_kg_per_unit,
    )

    def remaining_value(available: float, consumed: float) -> float:
        remainder = available - consumed
        return 0.0 if abs(remainder) <= 1e-10 else max(0.0, remainder)

    remaining = ResourceAvailability(
        energy_kwh=remaining_value(resources.energy_kwh, use.energy_kwh),
        virgin_material_kg=remaining_value(resources.virgin_material_kg, use.virgin_material_kg),
        recycled_material_kg=remaining_value(resources.recycled_material_kg, use.recycled_material_kg),
        skilled_hours=remaining_value(resources.skilled_hours, use.skilled_hours),
        machine_hours=remaining_value(resources.machine_hours, use.machine_hours),
        emissions_budget_kg=remaining_value(resources.emissions_budget_kg, use.emissions_kg),
    )

    delivered = produced * float(access_fraction)
    return ProductionPlan(
        capacity_units=capacity,
        demand_units=float(demand_units),
        produced_units=produced,
        delivered_units=delivered,
        produced_not_accessible_units=produced - delivered,
        unmet_production_demand_units=float(demand_units) - produced,
        binding_constraints=binding,
        resource_use=use,
        remaining=remaining,
    )
