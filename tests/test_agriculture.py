import math
import pytest

from matrixgame_science.agriculture import FarmPatchState, ManagementPlan, SeasonConditions, run_season


STATE = FarmPatchState(80.0, 45.0, 15.0, 31_000.0)
CONDITIONS = SeasonConditions(
    rainfall_mm=130.0,
    irrigation_mm=15.0,
    infiltration_capacity_mm=130.0,
    reference_et_demand_mm=150.0,
    soil_evaporation_share=0.30,
    potential_biomass_kg_dm_ha=8_000.0,
    field_capacity_mm=150.0,
    wilting_point_mm=30.0,
    biomass_carbon_fraction=0.45,
    soil_carbon_decomposition_fraction=0.015,
    n_leaching_coefficient_per_mm=0.0008,
    p_leaching_coefficient_per_mm=0.00015,
)


def plan(**changes):
    values = dict(
        plan_id="baseline",
        infiltration_capacity_multiplier=1.0,
        soil_evaporation_reduction_fraction=0.0,
        fertilizer_n_kg_ha=70.0,
        fertilizer_p_kg_ha=14.0,
        net_biological_n_input_kg_ha=0.0,
        net_mineralization_n_kg_ha=18.0,
        net_mineralization_p_kg_ha=3.0,
        n_requirement_kg_per_kg_dm=0.018,
        p_requirement_kg_per_kg_dm=0.003,
        harvest_fraction=0.75,
        residue_fraction=0.25,
        potential_biomass_multiplier=1.0,
    )
    values.update(changes)
    return ManagementPlan(**values)


def test_all_balance_residuals_are_zero_within_floating_point_tolerance():
    result = run_season(STATE, CONDITIONS, plan())
    assert result.water_balance_residual_mm == pytest.approx(0.0, abs=1e-10)
    assert result.n_balance_residual_kg_ha == pytest.approx(0.0, abs=1e-10)
    assert result.p_balance_residual_kg_ha == pytest.approx(0.0, abs=1e-10)
    assert result.carbon_balance_residual_kg_c_ha == pytest.approx(0.0, abs=1e-8)


def test_baseline_reference_values_are_reproducible():
    result = run_season(STATE, CONDITIONS, plan())
    assert result.runoff_mm == pytest.approx(15.0)
    assert result.drainage_mm == pytest.approx(60.0)
    assert result.actual_et_mm == pytest.approx(120.0)
    assert result.biomass_produced_kg_dm_ha == pytest.approx(6400.0)
    assert result.harvestable_biomass_kg_dm_ha == pytest.approx(4800.0)
    assert result.soil_carbon_change_kg_c_ha == pytest.approx(255.0)
    assert result.limiting_factor == "water"


def test_soil_cover_can_reduce_runoff_but_increase_deep_drainage_and_n_loss():
    baseline = run_season(STATE, CONDITIONS, plan())
    cover = run_season(STATE, CONDITIONS, plan(
        plan_id="cover",
        infiltration_capacity_multiplier=1.15,
        soil_evaporation_reduction_fraction=0.50,
        fertilizer_n_kg_ha=60.0,
        harvest_fraction=0.65,
        residue_fraction=0.35,
    ))
    assert cover.runoff_mm < baseline.runoff_mm
    assert cover.drainage_mm > baseline.drainage_mm
    assert cover.n_leached_kg_ha > baseline.n_leached_kg_ha
    assert cover.soil_carbon_change_kg_c_ha > baseline.soil_carbon_change_kg_c_ha


def test_management_partitions_must_sum_to_one():
    with pytest.raises(ValueError, match="must sum to 1"):
        run_season(STATE, CONDITIONS, plan(harvest_fraction=0.70, residue_fraction=0.20))


def test_water_state_must_fit_the_soil_water_capacity_range():
    with pytest.raises(ValueError, match="Initial soil_water"):
        run_season(FarmPatchState(160.0, 45.0, 15.0, 31_000.0), CONDITIONS, plan())


def test_non_finite_and_negative_inputs_are_rejected():
    with pytest.raises(ValueError, match="rainfall_mm"):
        altered = SeasonConditions(**{**CONDITIONS.__dict__, "rainfall_mm": math.nan})
        run_season(STATE, altered, plan())
    with pytest.raises(ValueError, match="fertilizer_n_kg_ha"):
        run_season(STATE, CONDITIONS, plan(fertilizer_n_kg_ha=-1.0))


def test_inputs_are_immutable():
    before_state = STATE
    before_conditions = CONDITIONS
    before_plan = plan()
    run_season(before_state, before_conditions, before_plan)
    assert before_state == STATE
    assert before_conditions == CONDITIONS
    assert before_plan.plan_id == "baseline"


def test_java_11_reference_csv_matches_python_for_all_three_plans():
    import csv
    from pathlib import Path

    example_dir = Path(__file__).resolve().parents[1] / "examples" / "agriculture"
    with (example_dir / "farm_patch_synthetic_v01.csv").open(newline="", encoding="utf-8") as handle:
        input_rows = list(csv.DictReader(handle))
    with (example_dir / "farm_patch_results_java_reference_v01.csv").open(newline="", encoding="utf-8") as handle:
        java_rows = list(csv.DictReader(handle))

    assert len(input_rows) == len(java_rows) == 3
    for source, java in zip(input_rows, java_rows):
        state = FarmPatchState(
            float(source["initial_soil_water_mm"]),
            float(source["initial_mineral_n_kg_ha"]),
            float(source["initial_available_p_kg_ha"]),
            float(source["initial_soil_organic_carbon_kg_c_ha"]),
        )
        conditions = SeasonConditions(
            float(source["rainfall_mm"]), float(source["irrigation_mm"]),
            float(source["infiltration_capacity_mm"]), float(source["reference_et_demand_mm"]),
            float(source["soil_evaporation_share"]), float(source["potential_biomass_kg_dm_ha"]),
            float(source["field_capacity_mm"]), float(source["wilting_point_mm"]),
            float(source["biomass_carbon_fraction"]), float(source["soil_carbon_decomposition_fraction"]),
            float(source["n_leaching_coefficient_per_mm"]), float(source["p_leaching_coefficient_per_mm"]),
        )
        management = ManagementPlan(
            source["plan_id"], float(source["infiltration_capacity_multiplier"]),
            float(source["soil_evaporation_reduction_fraction"]), float(source["fertilizer_n_kg_ha"]),
            float(source["fertilizer_p_kg_ha"]), float(source["net_biological_n_input_kg_ha"]),
            float(source["net_mineralization_n_kg_ha"]), float(source["net_mineralization_p_kg_ha"]),
            float(source["n_requirement_kg_per_kg_dm"]), float(source["p_requirement_kg_per_kg_dm"]),
            float(source["harvest_fraction"]), float(source["residue_fraction"]),
            float(source["potential_biomass_multiplier"]),
        )
        py = run_season(state, conditions, management)
        assert java["plan_id"] == py.plan_id
        numeric_fields = {
            "harvestable_biomass_kg_dm_ha": py.harvestable_biomass_kg_dm_ha,
            "biomass_produced_kg_dm_ha": py.biomass_produced_kg_dm_ha,
            "soil_carbon_change_kg_c_ha": py.soil_carbon_change_kg_c_ha,
            "runoff_mm": py.runoff_mm,
            "drainage_mm": py.drainage_mm,
            "actual_et_mm": py.actual_et_mm,
            "n_leached_kg_ha": py.n_leached_kg_ha,
            "p_leached_kg_ha": py.p_leached_kg_ha,
            "mineral_n_next_kg_ha": py.mineral_n_next_kg_ha,
            "available_p_next_kg_ha": py.available_p_next_kg_ha,
            "water_balance_residual_mm": py.water_balance_residual_mm,
            "n_balance_residual_kg_ha": py.n_balance_residual_kg_ha,
            "p_balance_residual_kg_ha": py.p_balance_residual_kg_ha,
            "carbon_balance_residual_kg_c_ha": py.carbon_balance_residual_kg_c_ha,
        }
        for field, expected in numeric_fields.items():
            assert float(java[field]) == pytest.approx(expected, abs=1e-8), field
        assert java["limiting_factor"] == py.limiting_factor


def test_management_comparison_uses_existing_pareto_frontier_without_one_score():
    from matrixgame_science.collective import pareto_frontier

    baseline = run_season(STATE, CONDITIONS, plan())
    cover = run_season(STATE, CONDITIONS, plan(
        plan_id="cover", infiltration_capacity_multiplier=1.15,
        soil_evaporation_reduction_fraction=0.50, fertilizer_n_kg_ha=60.0,
        harvest_fraction=0.65, residue_fraction=0.35,
    ))
    diversified = run_season(STATE, CONDITIONS, plan(
        plan_id="diversified_legume", infiltration_capacity_multiplier=1.08,
        soil_evaporation_reduction_fraction=0.25, fertilizer_n_kg_ha=25.0,
        fertilizer_p_kg_ha=12.0, net_biological_n_input_kg_ha=35.0,
        harvest_fraction=0.60, residue_fraction=0.40, potential_biomass_multiplier=0.88,
    ))
    scores = tuple(
        (r.harvestable_biomass_kg_dm_ha, r.soil_carbon_change_kg_c_ha,
         -r.n_leached_kg_ha, -r.p_leached_kg_ha, -r.runoff_mm)
        for r in (baseline, cover, diversified)
    )
    assert pareto_frontier(scores) == (0, 1, 2)
