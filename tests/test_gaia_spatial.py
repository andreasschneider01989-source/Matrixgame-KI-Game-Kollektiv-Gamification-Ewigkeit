from __future__ import annotations

from gaia_microcosm.spatial import build_demo_bundle, simulate_spatial_world


def test_spatial_run_is_deterministic_for_same_seed() -> None:
    first = simulate_spatial_world(width=18, height=14, days=12, seed=51)
    second = simulate_spatial_world(width=18, height=14, days=12, seed=51)
    assert first == second


def test_water_and_carbon_mass_balances_close() -> None:
    run = simulate_spatial_world(width=24, height=18, days=32, seed=42)
    report = run["validation"]
    assert report["mass_balance"] == "PASS"
    assert report["max_abs_water_balance_residual_mm"] < 1e-8
    assert report["max_abs_carbon_balance_residual_g_c_m2"] < 1e-8


def test_map_has_multiple_native_habitat_types() -> None:
    bundle = build_demo_bundle(width=24, height=18, days=12, seed=42)
    biomes = set(bundle["map"]["biomes"])
    assert {0, 1, 2, 3, 4}.issubset(biomes)
    assert len(bundle["map"]["elevation"]) == 24 * 18


def test_run_contains_2d_transport_and_evolution_layers() -> None:
    run = simulate_spatial_world(width=18, height=14, days=8, seed=42)
    snapshot = run["snapshots"][-1]
    expected = {
        "soil_water_mm", "surface_water_mm", "flow_dx", "flow_dy", "flow_strength_mm",
        "grass_carbon_g_m2", "fungal_carbon_g_m2", "soil_carbon_g_m2",
        "drought_allele_frequency", "nutrient_index",
    }
    assert expected.issubset(snapshot)
    assert len(snapshot["soil_water_mm"]) == 18 * 14
    assert len(snapshot["flow_strength_mm"]) == 18 * 14
    assert all(0.0 <= value <= 1.0 for value in snapshot["drought_allele_frequency"])


def test_drought_and_wetter_scenarios_are_separate_and_reproducible() -> None:
    bundle = build_demo_bundle(width=18, height=14, days=12, seed=42)
    scenarios = {item["scenario_id"]: item for item in bundle["scenarios"]}
    assert set(scenarios) == {"baseline", "drought", "wetter"}
    assert scenarios["drought"]["rainfall_multiplier"] < scenarios["baseline"]["rainfall_multiplier"]
    assert scenarios["wetter"]["rainfall_multiplier"] > scenarios["baseline"]["rainfall_multiplier"]
    assert all(item["validation"]["mass_balance"] == "PASS" for item in scenarios.values())
    assert scenarios["drought"]["run_id"] != scenarios["baseline"]["run_id"]


def test_invalid_grid_and_rainfall_parameters_are_rejected() -> None:
    try:
        simulate_spatial_world(width=4)
    except ValueError as exc:
        assert "width" in str(exc)
    else:
        raise AssertionError("invalid width should be rejected")

    try:
        simulate_spatial_world(rainfall_multiplier=4.0)
    except ValueError as exc:
        assert "rainfall_multiplier" in str(exc)
    else:
        raise AssertionError("invalid rainfall multiplier should be rejected")
