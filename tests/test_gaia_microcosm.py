from __future__ import annotations

from pathlib import Path

import pytest

from gaia_microcosm import load_lumini_overrides, simulate

ROOT = Path(__file__).parents[1]
LUMINI_PARAMETERS = ROOT / "examples" / "gaia" / "biocrust_parameters.lumini"


def test_same_seed_produces_identical_run() -> None:
    assert simulate(days=24, seed=71) == simulate(days=24, seed=71)


def test_different_seeds_change_rainfall_sequence() -> None:
    first = simulate(days=24, seed=11)
    second = simulate(days=24, seed=12)
    first_rain = [item["fluxes"].get("rain_mm", 0.0) for item in first["snapshots"]]
    second_rain = [item["fluxes"].get("rain_mm", 0.0) for item in second["snapshots"]]
    assert first_rain != second_rain


def test_water_and_carbon_mass_balances_close() -> None:
    run = simulate(days=60, seed=42)
    assert run["validation"]["mass_balance"] == "PASS"
    assert run["validation"]["max_abs_water_balance_residual_mm"] < 1e-8
    assert run["validation"]["max_abs_carbon_balance_residual_g_m2"] < 1e-8
    for snapshot in run["snapshots"]:
        assert abs(snapshot["checks"]["water_balance_residual_mm"]) < 1e-8
        assert abs(snapshot["checks"]["carbon_balance_residual_g_m2"]) < 1e-8
        assert snapshot["water_mm"] >= 0
        assert snapshot["total_carbon_g_m2"] >= 0


def test_water_storage_never_exceeds_capacity() -> None:
    run = simulate(days=100, seed=3)
    capacity = run["parameters"]["water_capacity_mm"]
    assert all(0 <= item["water_mm"] <= capacity for item in run["snapshots"])


def test_lumini_parameters_flow_into_python_model() -> None:
    overrides = load_lumini_overrides(LUMINI_PARAMETERS)
    assert overrides.eps_allocation_fraction == pytest.approx(0.18)
    assert overrides.fungal_assimilation_fraction == pytest.approx(0.32)
    run = simulate(days=8, seed=42, lumini_parameters=LUMINI_PARAMETERS)
    assert run["parameters"]["eps_allocation_fraction"] == pytest.approx(0.18)
    assert run["parameters"]["fungal_assimilation_fraction"] == pytest.approx(0.32)


def test_invalid_duration_is_rejected() -> None:
    with pytest.raises(ValueError, match="days must be"):
        simulate(days=0)
