package de.matrixgame.ecology;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Dependency-free executable checks and CSV parity runner for Java 11. */
public final class FarmPatchModelChecks {
    private FarmPatchModelChecks() { }

    public static void main(String[] args) throws Exception {
        String csvPath = args.length > 0 ? args[0] : "examples/agriculture/farm_patch_synthetic_v01.csv";
        List<Map<String, String>> rows = readCsv(csvPath);
        check(rows.size() == 3, "Expected three management plans in the scenario fixture.");
        System.out.println("plan_id,harvestable_biomass_kg_dm_ha,biomass_produced_kg_dm_ha,"
                + "soil_carbon_change_kg_c_ha,runoff_mm,drainage_mm,actual_et_mm,"
                + "n_leached_kg_ha,p_leached_kg_ha,mineral_n_next_kg_ha,available_p_next_kg_ha,"
                + "limiting_factor,water_balance_residual_mm,n_balance_residual_kg_ha,"
                + "p_balance_residual_kg_ha,carbon_balance_residual_kg_c_ha");

        for (Map<String, String> row : rows) {
            FarmPatchModel.State state = new FarmPatchModel.State(
                    d(row, "initial_soil_water_mm"), d(row, "initial_mineral_n_kg_ha"),
                    d(row, "initial_available_p_kg_ha"), d(row, "initial_soil_organic_carbon_kg_c_ha"));
            FarmPatchModel.Conditions c = new FarmPatchModel.Conditions(
                    d(row, "rainfall_mm"), d(row, "irrigation_mm"), d(row, "infiltration_capacity_mm"),
                    d(row, "reference_et_demand_mm"), d(row, "soil_evaporation_share"),
                    d(row, "potential_biomass_kg_dm_ha"), d(row, "field_capacity_mm"),
                    d(row, "wilting_point_mm"), d(row, "biomass_carbon_fraction"),
                    d(row, "soil_carbon_decomposition_fraction"), d(row, "n_leaching_coefficient_per_mm"),
                    d(row, "p_leaching_coefficient_per_mm"));
            FarmPatchModel.Plan p = new FarmPatchModel.Plan(
                    row.get("plan_id"), d(row, "infiltration_capacity_multiplier"),
                    d(row, "soil_evaporation_reduction_fraction"), d(row, "fertilizer_n_kg_ha"),
                    d(row, "fertilizer_p_kg_ha"), d(row, "net_biological_n_input_kg_ha"),
                    d(row, "net_mineralization_n_kg_ha"), d(row, "net_mineralization_p_kg_ha"),
                    d(row, "n_requirement_kg_per_kg_dm"), d(row, "p_requirement_kg_per_kg_dm"),
                    d(row, "harvest_fraction"), d(row, "residue_fraction"),
                    d(row, "potential_biomass_multiplier"));

            FarmPatchModel.Result r = FarmPatchModel.runSeason(state, c, p);
            check(Math.abs(r.waterBalanceResidualMm) < 1e-9, "Water balance failed: " + p.planId);
            check(Math.abs(r.nBalanceResidualKgHa) < 1e-9, "Nitrogen balance failed: " + p.planId);
            check(Math.abs(r.pBalanceResidualKgHa) < 1e-9, "Phosphorus balance failed: " + p.planId);
            check(Math.abs(r.carbonBalanceResidualKgCHa) < 1e-8, "Carbon balance failed: " + p.planId);
            check(r.soilWaterNextMm >= c.wiltingPointMm - 1e-9, "Soil water below wilting point.");
            check(r.soilWaterNextMm <= c.fieldCapacityMm + 1e-9, "Soil water above field capacity.");

            System.out.printf(java.util.Locale.ROOT,
                    "%s,%.9f,%.9f,%.9f,%.9f,%.9f,%.9f,%.9f,%.9f,%.9f,%.9f,%s,%.12g,%.12g,%.12g,%.12g%n",
                    r.planId, r.harvestableBiomassKgDmHa, r.biomassProducedKgDmHa,
                    r.soilCarbonChangeKgCHa, r.runoffMm, r.drainageMm, r.actualEtMm,
                    r.nLeachedKgHa, r.pLeachedKgHa, r.mineralNNextKgHa, r.availablePNextKgHa,
                    r.limitingFactor, r.waterBalanceResidualMm, r.nBalanceResidualKgHa,
                    r.pBalanceResidualKgHa, r.carbonBalanceResidualKgCHa);
        }

        check(Math.abs(FarmPatchModel.runSeason(rowsToState(rows.get(0)),
                rowsToConditions(rows.get(0)), rowsToPlan(rows.get(0))).harvestableBiomassKgDmHa - 4800.0) < 1e-8,
                "Baseline cross-language reference value changed unexpectedly.");
        System.err.println("PASS: three CSV scenarios; water, N, P and C balances; reference output.");
    }

    private static FarmPatchModel.State rowsToState(Map<String, String> r) {
        return new FarmPatchModel.State(d(r, "initial_soil_water_mm"), d(r, "initial_mineral_n_kg_ha"),
                d(r, "initial_available_p_kg_ha"), d(r, "initial_soil_organic_carbon_kg_c_ha"));
    }

    private static FarmPatchModel.Conditions rowsToConditions(Map<String, String> r) {
        return new FarmPatchModel.Conditions(d(r, "rainfall_mm"), d(r, "irrigation_mm"),
                d(r, "infiltration_capacity_mm"), d(r, "reference_et_demand_mm"),
                d(r, "soil_evaporation_share"), d(r, "potential_biomass_kg_dm_ha"),
                d(r, "field_capacity_mm"), d(r, "wilting_point_mm"),
                d(r, "biomass_carbon_fraction"), d(r, "soil_carbon_decomposition_fraction"),
                d(r, "n_leaching_coefficient_per_mm"), d(r, "p_leaching_coefficient_per_mm"));
    }

    private static FarmPatchModel.Plan rowsToPlan(Map<String, String> r) {
        return new FarmPatchModel.Plan(r.get("plan_id"), d(r, "infiltration_capacity_multiplier"),
                d(r, "soil_evaporation_reduction_fraction"), d(r, "fertilizer_n_kg_ha"),
                d(r, "fertilizer_p_kg_ha"), d(r, "net_biological_n_input_kg_ha"),
                d(r, "net_mineralization_n_kg_ha"), d(r, "net_mineralization_p_kg_ha"),
                d(r, "n_requirement_kg_per_kg_dm"), d(r, "p_requirement_kg_per_kg_dm"),
                d(r, "harvest_fraction"), d(r, "residue_fraction"), d(r, "potential_biomass_multiplier"));
    }

    private static double d(Map<String, String> row, String name) {
        String value = row.get(name);
        if (value == null) throw new IllegalArgumentException("Missing CSV field: " + name);
        return Double.parseDouble(value);
    }

    private static List<Map<String, String>> readCsv(String path) throws IOException {
        List<String> lines = Files.readAllLines(Paths.get(path), StandardCharsets.UTF_8);
        if (lines.size() < 2) throw new IllegalArgumentException("CSV must include a header and data rows.");
        String[] header = lines.get(0).split(",", -1);
        List<Map<String, String>> rows = new ArrayList<>();
        for (int lineNo = 1; lineNo < lines.size(); lineNo++) {
            if (lines.get(lineNo).trim().isEmpty()) continue;
            String[] values = lines.get(lineNo).split(",", -1);
            if (values.length != header.length) {
                throw new IllegalArgumentException("Wrong CSV column count at line " + (lineNo + 1));
            }
            Map<String, String> row = new HashMap<>();
            for (int i = 0; i < header.length; i++) row.put(header[i], values[i]);
            rows.add(row);
        }
        return rows;
    }

    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
}
