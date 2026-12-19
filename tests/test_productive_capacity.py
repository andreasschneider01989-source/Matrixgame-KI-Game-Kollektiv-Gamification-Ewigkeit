import math

import pytest

from matrixgame_science.productive_capacity import (
    ProductionRecipe,
    ResourceAvailability,
    plan_production,
)


def resources(**overrides):
    values = {
        "energy_kwh": 1000.0,
        "virgin_material_kg": 1200.0,
        "recycled_material_kg": 200.0,
        "skilled_hours": 500.0,
        "machine_hours": 250.0,
        "emissions_budget_kg": 1000.0,
    }
    values.update(overrides)
    return ResourceAvailability(**values)


def recipe(**overrides):
    values = {
        "energy_kwh_per_unit": 10.0,
        "material_kg_per_unit": 2.0,
        "recycled_material_share": 0.25,
        "skilled_hours_per_unit": 5.0,
        "machine_hours_per_unit": 2.0,
        "emissions_kg_per_unit": 1.0,
    }
    values.update(overrides)
    return ProductionRecipe(**values)


def test_energy_and_skill_are_joint_bottlenecks():
    plan = plan_production(
        resources(energy_kwh=500.0, skilled_hours=250.0),
        recipe(),
        demand_units=100.0,
    )
    assert plan.capacity_units == pytest.approx(50.0)
    assert plan.produced_units == pytest.approx(50.0)
    assert plan.binding_constraints == ("energy_kwh", "skilled_hours")
    assert plan.remaining.energy_kwh == pytest.approx(0.0)
    assert plan.remaining.skilled_hours == pytest.approx(0.0)


def test_recycled_and_virgin_material_shares_are_separate_constraints():
    plan = plan_production(
        resources(recycled_material_kg=20.0),
        recipe(),
        demand_units=100.0,
    )
    assert plan.capacity_units == pytest.approx(40.0)
    assert plan.produced_units == pytest.approx(40.0)
    assert plan.binding_constraints == ("recycled_material_kg",)
    assert plan.resource_use.recycled_material_kg == pytest.approx(20.0)


def test_zero_share_does_not_require_recycled_material():
    plan = plan_production(
        resources(recycled_material_kg=0.0),
        recipe(recycled_material_share=0.0),
        demand_units=80.0,
    )
    assert plan.produced_units == pytest.approx(80.0)
    assert "recycled_material_kg" not in plan.binding_constraints


def test_access_is_reported_separately_from_production():
    plan = plan_production(resources(), recipe(), demand_units=80.0, access_fraction=0.4)
    assert plan.produced_units == pytest.approx(80.0)
    assert plan.delivered_units == pytest.approx(32.0)
    assert plan.produced_not_accessible_units == pytest.approx(48.0)
    assert plan.unmet_production_demand_units == pytest.approx(0.0)


def test_zero_emissions_recipe_has_no_emissions_bottleneck():
    plan = plan_production(
        resources(emissions_budget_kg=0.0),
        recipe(emissions_kg_per_unit=0.0),
        demand_units=10.0,
    )
    assert plan.produced_units == pytest.approx(10.0)
    assert "emissions_budget_kg" not in plan.binding_constraints


def test_demand_limits_output_even_when_capacity_is_higher():
    plan = plan_production(resources(), recipe(), demand_units=10.0)
    assert plan.capacity_units > 10.0
    assert plan.produced_units == pytest.approx(10.0)
    assert plan.unmet_production_demand_units == pytest.approx(0.0)


@pytest.mark.parametrize(
    "kwargs",
    [
        {"energy_kwh": -1.0},
        {"virgin_material_kg": math.nan},
        {"skilled_hours": math.inf},
    ],
)
def test_resource_availability_rejects_invalid_values(kwargs):
    with pytest.raises((TypeError, ValueError)):
        resources(**kwargs)


def test_recipe_rejects_invalid_recycled_share():
    with pytest.raises(ValueError):
        recipe(recycled_material_share=1.2)


def test_plan_rejects_invalid_demand_and_access_fraction():
    with pytest.raises(ValueError):
        plan_production(resources(), recipe(), demand_units=-1.0)
    with pytest.raises(ValueError):
        plan_production(resources(), recipe(), demand_units=1.0, access_fraction=1.1)
