# Matrixgame Farm Patch — Reproducible Simulation v0.1

**Date:** 19 December 2026  
**Status:** Experimental reference slice; deterministic and tested, but not calibrated to a real farm or field site.  
**Branch policy:** isolated feature branch; no changes to main and no merge into the existing P0/P1 PR stack.  
**Related quest:** [#274 — Evolution Lab](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/issues/274)

## 1. Purpose and boundary

This is the first executable piece of the Evolution Lab: one field patch, one aggregate season, three alternative management plans. It demonstrates how the same model can be represented in Python and Java, supplied from one CSV scenario table, and checked with explicit water, nitrogen, phosphorus and carbon balances.

It is a **teaching/reference model**, not an agricultural recommendation, yield forecast, carbon-credit calculation or farm-management optimizer. Every numeric scenario parameter is marked SYNTHETIC_ILLUSTRATIVE_NOT_CALIBRATED. The model is deliberately small so its equations and accounting can be inspected.

## 2. Evidence basis and what is not claimed

FAO describes Conservation Agriculture through three linked principles: minimum soil disturbance, permanent soil cover and crop diversification, with practices adapted to local soil and environmental conditions. FAO also notes that cover crops can use residual soil moisture and therefore need to be terminated before they compete with the following crop.

A 2026 global meta-analysis by Encarnation et al. compared 2,975 paired crop-yield/topsoil-carbon observations (and 498 subsoil observations) from 510 publications. Strong simultaneous coupling of crop-yield and topsoil-carbon gains occurred in 18.1% of observations; significant gains in at least one of the two outcomes occurred in 55.6%. Crop, practice and environmental context mattered. This is why the Matrixgame scenario includes trade-offs and does not encode “regenerative” as an automatic bonus.

Sources:
- FAO, [What is Conservation Agriculture?](https://www.fao.org/conservation-agriculture/overview/what-is-conservation-agriculture)
- FAO, [Soil organic cover in practice](https://www.fao.org/conservation-agriculture/in-practice/soil-organic-cover/en)
- Encarnation et al. (2026), [Sustainable agriculture creates management trade-offs, not conflicts, between crop productivity and soil carbon storage goals](https://doi.org/10.1016/j.scitotenv.2026.181438)

These sources motivate which processes and trade-offs are worth representing. They do **not** calibrate the coefficients in the synthetic CSV. The numerical coefficients in this example are assumptions selected to demonstrate model behavior and balance accounting.

## 3. Shared data contract

All quantities are explicit and use one coherent basis:

| Variable | Unit | Meaning |
|---|---:|---|
| soil_water_mm | mm | Water stored in the modeled root-zone bucket |
| mineral_n_kg_ha | kg N/ha | Simplified mineral nitrogen pool |
| available_p_kg_ha | kg P/ha | Simplified plant-available phosphorus pool |
| soil_organic_carbon_kg_c_ha | kg C/ha | Soil organic carbon stock |
| rainfall / irrigation / runoff / drainage / ET | mm/season | Aggregate seasonal water flows |
| biomass / harvest / residues | kg dry matter/ha | Simplified crop dry-matter flows, **not grain yield** |
| nutrient input / uptake / leaching | kg element/ha | Elemental N and P flows |
| carbon residue / decomposition / change | kg C/ha | Soil-carbon flows and stock change |

Python uses immutable dataclass objects. Java 11 uses immutable nested value classes. The CSV scenario is the common input fixture for both implementations. Field names are snake_case in the CSV/Python interface and camelCase in Java; units and definitions remain the same. No implicit unit conversion is performed.

## 4. Object model

| Object | Role |
|---|---|
| FarmPatchState / State | Initial canonical stocks |
| SeasonConditions / Conditions | Weather totals, soil bounds and process coefficients |
| ManagementPlan / Plan | Management choices and crop/resource parameters |
| FarmPatchResult / Result | Next stocks, fluxes, limiting factor and balance residuals |
| RunManifest JSON | Scenario identity, status, limitations and output provenance |

The pure transition is:

    run_season(state, conditions, plan) -> result

It does not read the file system, access the network, mutate inputs or use randomness. The example runner is separate from the model function.

## 5. Pseudocode: one seasonal transition

    INPUT: initial stocks, seasonal conditions, one management plan

    water_in = rainfall + irrigation
    runoff = max(0, water_in - adjusted_infiltration_capacity)
    infiltration = water_in - runoff
    water_before_drainage = initial_water + infiltration
    drainage = max(0, water_before_drainage - field_capacity)
    stored_water = min(field_capacity, water_before_drainage)

    ET_demand = reference_ET * (1 - soil_evaporation_share * cover_reduction)
    actual_ET = min(ET_demand, stored_water - wilting_point)
    water_stress = actual_ET / ET_demand

    N_pool = initial_N + fertilizer_N + mineralized_N + net_N_fixation_input
    P_pool = initial_P + fertilizer_P + mineralized_P
    N_leaching = N_pool * min(1, N_leaching_coefficient * drainage)
    P_leaching = P_pool * min(1, P_leaching_coefficient * drainage)

    N_factor = min(1, N_available / (potential_biomass * N_requirement))
    P_factor = min(1, P_available / (potential_biomass * P_requirement))
    biomass = potential_biomass * min(water_stress, N_factor, P_factor)

    harvest = biomass * harvest_fraction
    residue = biomass * residue_fraction
    residue_C = residue * biomass_carbon_fraction
    SOC_decomposition = initial_SOC * decomposition_fraction
    next_SOC = initial_SOC - SOC_decomposition + residue_C

    OUTPUT: all next stocks, flows, limiting factor and balance residuals

The model validates that harvest_fraction + residue_fraction = 1, all stocks/flows are finite and non-negative, fractions are in [0, 1], and initial root-zone water lies between wilting point and field capacity.

## 6. Accounting equations and assumptions

Water balance:

\[
W_{next}=W_{initial}+P+I-R-D-ET
\]

Nitrogen and phosphorus balances:

\[
N_{next}=N_{initial}+N_{fert}+N_{min}+N_{fix}-N_{leach}-N_{uptake}
\]

\[
P_{next}=P_{initial}+P_{fert}+P_{min}-P_{leach}-P_{uptake}
\]

Soil-carbon accounting:

\[
SOC_{next}=SOC_{initial}-C_{decomp}+C_{residue}
\]

The reported carbon residual additionally accounts for carbon in new plant biomass split between harvest and residues. Internal transfers must balance. Net biological nitrogen input is deliberately represented as a **coarse external-input proxy to the available N pool**, not a full legume/soil microbial process model. Leaching is a drainage-linked first-order proxy. Decomposition is a single seasonal fraction. These assumptions must be replaced with better process models and site data before empirical use.

## 7. Synthetic scenario

The shared CSV contains one synthetic field state and three management plans:

1. baseline
2. soil_cover_reduced_disturbance
3. diversified_legume_rotation

The baseline uses 80 mm initial root-zone water, 45 kg N/ha mineral N, 15 kg P/ha available P, and 31,000 kg C/ha soil organic carbon. Seasonal precipitation is 130 mm, irrigation is 15 mm, reference ET demand is 150 mm, field capacity is 150 mm, and wilting point is 30 mm. These are **illustrative input values**, not a Darmstadt weather station record or a soil test.

### Executed reference results

| Plan | Harvestable dry biomass kg/ha | Soil-C change kg C/ha | Runoff mm | Drainage mm | N leached kg N/ha | Limiting factor |
|---|---:|---:|---:|---:|---:|---|
| Baseline | 4,800.0 | +255.0 | 15.0 | 60.0 | 6.384 | Water |
| Soil cover / reduced disturbance | 4,175.2 | +546.7 | 0.0 | 75.0 | 7.380 | Nitrogen |
| Diversified legume rotation | 3,653.2 | +631.0 | 4.6 | 70.4 | 6.927 | Water |

All three alternatives are non-dominated for the current five-objective comparison (harvestable dry biomass and soil-C change up; N/P leaching and runoff down). This is only a comparison of the synthetic candidate set; it does not establish that any plan is acceptable. For example, the soil-cover scenario ends with a modeled mineral-N pool of zero, which should trigger a nutrient-reserve constraint in a more complete model.

**Interpretation:** under these chosen assumptions, the cover plan avoids modeled runoff and increases modeled soil-carbon input, but has more drainage, more N leaching than the baseline, and exhausts its modeled available mineral-N pool. The diverse/legume plan has a larger modeled soil-C change but lower harvestable dry biomass. These are model-generated trade-offs, not field observations or validated expected outcomes.

## 8. Files and reproducibility

- Python model: matrixgame_science/agriculture.py
- Python tests: tests/test_agriculture.py
- Java 11 model: src/main/java/de/matrixgame/ecology/FarmPatchModel.java
- Java dependency-free executable checks: src/test/java/de/matrixgame/ecology/FarmPatchModelChecks.java
- Shared synthetic input: examples/agriculture/farm_patch_synthetic_v01.csv
- Python runner: examples/agriculture/run_farm_patch.py
- Python output: examples/agriculture/farm_patch_results_v01.csv
- Java reference output: examples/agriculture/farm_patch_results_java_reference_v01.csv
- Run manifest: examples/agriculture/farm_patch_run_manifest_v01.json

Python:

    python -m pytest -q tests/test_agriculture.py
    python examples/agriculture/run_farm_patch.py

Java 11+ compiler (no Maven or third-party dependency needed for this isolated check):

    mkdir -p target/farm-patch target/farm-patch-test
    javac --release 11 -d target/farm-patch src/main/java/de/matrixgame/ecology/FarmPatchModel.java
    javac --release 11 -cp target/farm-patch -d target/farm-patch-test src/test/java/de/matrixgame/ecology/FarmPatchModelChecks.java
    java -cp target/farm-patch:target/farm-patch-test de.matrixgame.ecology.FarmPatchModelChecks examples/agriculture/farm_patch_synthetic_v01.csv

The Java check emits a CSV result and verifies all four balance residuals for all three plans. The Python suite compares the Java reference output against its own computation. A zero residual verifies internal accounting under the stated model; it does **not** establish that the model accurately predicts a real farm.

No random events are used, so this run is deterministic without a random seed. The manifest records that explicitly.

## 9. Next scientific/engineering steps

1. Replace synthetic meteorological inputs with a sourced local weather series and record station, period, units, missing-data policy and provenance.
2. Add a soil profile from an actual documented sampling protocol: texture, field capacity, wilting point, organic carbon, mineral N and plant-available P.
3. Add within-season time steps and crop phenology rather than aggregating the entire season into one transition.
4. Split crop transpiration and soil evaporation explicitly; model rooting depth and water-stress response with calibrated parameters.
5. Improve N/P cycling (fixation allocation, organic pools, mineralization, immobilization, runoff and leaching) and carbon inputs from roots.
6. Add replicated local experiments or published field datasets and compare model residuals and uncertainty before calling the model predictive.
7. Convert each result into a versioned WorldSnapshot; expose stocks, fluxes, time series, limiting factors and Pareto options in the existing Infinity Canvas as a read-only view.
8. Add an epoch/quest layer only after the scientific model and data contracts are stable. Reuse the existing Java QuestSystem; do not create another game engine.

**Rule:** the game may reward good experiments, transparent failures, reproduced results and successful knowledge transfer. It must not reward a claimed yield or ecological benefit that has not been measured or validated.
