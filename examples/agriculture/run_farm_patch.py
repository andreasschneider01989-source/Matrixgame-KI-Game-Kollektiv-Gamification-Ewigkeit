"""Run the deterministic synthetic FarmPatch v0.1 scenario."""
from __future__ import annotations

import csv
import json
from pathlib import Path
import sys

ROOT = Path(__file__).resolve().parents[2]
sys.path.insert(0, str(ROOT))

from matrixgame_science.agriculture import FarmPatchState, ManagementPlan, SeasonConditions, run_season  # noqa: E402
from matrixgame_science.collective import pareto_frontier  # noqa: E402

INPUT = Path(__file__).with_name("farm_patch_synthetic_v01.csv")
OUTPUT = Path(__file__).with_name("farm_patch_results_v01.csv")
MANIFEST = Path(__file__).with_name("farm_patch_run_manifest_v01.json")


def as_float(row: dict[str, str], name: str) -> float:
    return float(row[name])


def main() -> None:
    results = []
    with INPUT.open(newline="", encoding="utf-8") as handle:
        rows = list(csv.DictReader(handle))

    if not rows:
        raise SystemExit("Scenario CSV contains no management plans.")

    scenario_ids = {row["scenario_id"] for row in rows}
    source_statuses = {row["source_status"] for row in rows}
    if len(scenario_ids) != 1 or len(source_statuses) != 1:
        raise SystemExit("Rows must share exactly one scenario_id and source_status.")

    for row in rows:
        state = FarmPatchState(
            soil_water_mm=as_float(row, "initial_soil_water_mm"),
            mineral_n_kg_ha=as_float(row, "initial_mineral_n_kg_ha"),
            available_p_kg_ha=as_float(row, "initial_available_p_kg_ha"),
            soil_organic_carbon_kg_c_ha=as_float(row, "initial_soil_organic_carbon_kg_c_ha"),
        )
        conditions = SeasonConditions(
            rainfall_mm=as_float(row, "rainfall_mm"),
            irrigation_mm=as_float(row, "irrigation_mm"),
            infiltration_capacity_mm=as_float(row, "infiltration_capacity_mm"),
            reference_et_demand_mm=as_float(row, "reference_et_demand_mm"),
            soil_evaporation_share=as_float(row, "soil_evaporation_share"),
            potential_biomass_kg_dm_ha=as_float(row, "potential_biomass_kg_dm_ha"),
            field_capacity_mm=as_float(row, "field_capacity_mm"),
            wilting_point_mm=as_float(row, "wilting_point_mm"),
            biomass_carbon_fraction=as_float(row, "biomass_carbon_fraction"),
            soil_carbon_decomposition_fraction=as_float(row, "soil_carbon_decomposition_fraction"),
            n_leaching_coefficient_per_mm=as_float(row, "n_leaching_coefficient_per_mm"),
            p_leaching_coefficient_per_mm=as_float(row, "p_leaching_coefficient_per_mm"),
        )
        plan = ManagementPlan(
            plan_id=row["plan_id"],
            infiltration_capacity_multiplier=as_float(row, "infiltration_capacity_multiplier"),
            soil_evaporation_reduction_fraction=as_float(row, "soil_evaporation_reduction_fraction"),
            fertilizer_n_kg_ha=as_float(row, "fertilizer_n_kg_ha"),
            fertilizer_p_kg_ha=as_float(row, "fertilizer_p_kg_ha"),
            net_biological_n_input_kg_ha=as_float(row, "net_biological_n_input_kg_ha"),
            net_mineralization_n_kg_ha=as_float(row, "net_mineralization_n_kg_ha"),
            net_mineralization_p_kg_ha=as_float(row, "net_mineralization_p_kg_ha"),
            n_requirement_kg_per_kg_dm=as_float(row, "n_requirement_kg_per_kg_dm"),
            p_requirement_kg_per_kg_dm=as_float(row, "p_requirement_kg_per_kg_dm"),
            harvest_fraction=as_float(row, "harvest_fraction"),
            residue_fraction=as_float(row, "residue_fraction"),
            potential_biomass_multiplier=as_float(row, "potential_biomass_multiplier"),
        )
        results.append(run_season(state, conditions, plan))

    objective_rows = [
        (
            result.harvestable_biomass_kg_dm_ha,
            result.soil_carbon_change_kg_c_ha,
            -result.n_leached_kg_ha,
            -result.p_leached_kg_ha,
            -result.runoff_mm,
        )
        for result in results
    ]
    frontier_indices = set(pareto_frontier(objective_rows))

    columns = [
        "plan_id", "harvestable_biomass_kg_dm_ha", "biomass_produced_kg_dm_ha",
        "soil_carbon_change_kg_c_ha", "runoff_mm", "drainage_mm", "actual_et_mm",
        "n_leached_kg_ha", "p_leached_kg_ha", "mineral_n_next_kg_ha",
        "available_p_next_kg_ha", "limiting_factor", "pareto_frontier",
        "water_balance_residual_mm", "n_balance_residual_kg_ha",
        "p_balance_residual_kg_ha", "carbon_balance_residual_kg_c_ha",
    ]
    with OUTPUT.open("w", newline="", encoding="utf-8") as handle:
        writer = csv.DictWriter(handle, fieldnames=columns)
        writer.writeheader()
        for index, result in enumerate(results):
            writer.writerow({
                "plan_id": result.plan_id,
                "harvestable_biomass_kg_dm_ha": f"{result.harvestable_biomass_kg_dm_ha:.9f}",
                "biomass_produced_kg_dm_ha": f"{result.biomass_produced_kg_dm_ha:.9f}",
                "soil_carbon_change_kg_c_ha": f"{result.soil_carbon_change_kg_c_ha:.9f}",
                "runoff_mm": f"{result.runoff_mm:.9f}",
                "drainage_mm": f"{result.drainage_mm:.9f}",
                "actual_et_mm": f"{result.actual_et_mm:.9f}",
                "n_leached_kg_ha": f"{result.n_leached_kg_ha:.9f}",
                "p_leached_kg_ha": f"{result.p_leached_kg_ha:.9f}",
                "mineral_n_next_kg_ha": f"{result.mineral_n_next_kg_ha:.9f}",
                "available_p_next_kg_ha": f"{result.available_p_next_kg_ha:.9f}",
                "limiting_factor": result.limiting_factor,
                "pareto_frontier": str(index in frontier_indices).lower(),
                "water_balance_residual_mm": f"{result.water_balance_residual_mm:.12g}",
                "n_balance_residual_kg_ha": f"{result.n_balance_residual_kg_ha:.12g}",
                "p_balance_residual_kg_ha": f"{result.p_balance_residual_kg_ha:.12g}",
                "carbon_balance_residual_kg_c_ha": f"{result.carbon_balance_residual_kg_c_ha:.12g}",
            })

    manifest = {
        "schema_version": "matrixgame.run-manifest.farm-patch.v0.1",
        "run_id": "farm-patch-synthetic-v01-seedless",
        "scenario_id": next(iter(scenario_ids)),
        "source_status": next(iter(source_statuses)),
        "model": "FarmPatchModel v0.1 seasonal aggregate",
        "model_status": "EXPLORATORY_MODEL_NOT_CALIBRATED",
        "randomness": "none; deterministic; no random seed required",
        "input_file": INPUT.name,
        "output_file": OUTPUT.name,
        "management_plans": [result.plan_id for result in results],
        "objective_directions": {
            "maximize": ["harvestable_biomass_kg_dm_ha", "soil_carbon_change_kg_c_ha"],
            "minimize": ["n_leached_kg_ha", "p_leached_kg_ha", "runoff_mm"],
        },
        "limitations": [
            "one aggregated season; no within-season weather sequence",
            "no spatial heterogeneity, crop phenology, roots, pests or microbial guilds",
            "net biological nitrogen input is an explicit pool-level proxy",
            "leaching and carbon decomposition coefficients are synthetic and uncalibrated",
            "harvestable biomass is dry matter, not grain yield or nutrition",
        ],
    }
    MANIFEST.write_text(json.dumps(manifest, indent=2) + "\n", encoding="utf-8")

    print(f"Scenario: {next(iter(scenario_ids))} [{next(iter(source_statuses))}]")
    for index, result in enumerate(results):
        label = "PARETO" if index in frontier_indices else "dominated"
        print(
            f"{result.plan_id}: harvest={result.harvestable_biomass_kg_dm_ha:.1f} kg DM/ha; "
            f"soil-C Δ={result.soil_carbon_change_kg_c_ha:.1f} kg C/ha; "
            f"runoff={result.runoff_mm:.1f} mm; N loss={result.n_leached_kg_ha:.2f} kg N/ha; "
            f"limiting={result.limiting_factor}; {label}"
        )
    print(f"Wrote {OUTPUT.name} and {MANIFEST.name}")


if __name__ == "__main__":
    main()
