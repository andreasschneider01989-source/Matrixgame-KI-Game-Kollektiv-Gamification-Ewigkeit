# Matrixgame Science Library

**Version:** 0.1.0  
**Status:** Experimental MVP — model primitives, not a unified theory.

A small dependency-free Python package that turns selected Matrixgame formulae into documented, testable functions.

## Learning and modeling layers

1. **Language, logic and provenance:** preserve concepts, symbolic expressions, assumptions, sources and evidence labels. Numeric parameters must be explicit; free text is never silently converted into physical values.
2. **Mathematics:** probability, Shannon information entropy, stable softmax and SI dimensional algebra.
3. **Physics:** Newtonian point-source gravity, kinetic energy, relative position and constant-acceleration kinematics.
4. **Chemistry / biochemistry:** Michaelis–Menten enzyme kinetics.
5. **Biology / evolution:** discrete proportional-fitness replicator step.
6. **Neuroscience / cognition:** simple artificial-neuron activation.
7. **Psychology / decisions:** utility-to-probability models with explicit context shifts.
8. **Collective decisions:** Pareto-frontier analysis without arbitrary universal value weights.

This is a didactic dependency map, not a claim that science is strictly one-way or that higher-level phenomena can all be reduced to lower-level equations. Model composition needs explicit interfaces, units, assumptions and provenance.

## Run

Python 3.10+; runtime package has no third-party dependencies.

~~~bash
python -m pip install -e .
python -m pytest
python examples/cross_layer_demo.py
~~~

## Boundaries

- Shannon entropy is measured in bits here, not thermodynamic entropy in J/K.
- Newtonian gravity assumes classical mechanics and point-source fields.
- Michaelis–Menten applies to a class of enzyme-kinetics settings, not every reaction.
- Replicator dynamics is an abstract model, not a real-world population forecast.
- The sigmoid unit is an artificial neuron, not a biological neuron model.
- Softmax choices are not clinical measurements or validated psychological assessments.
- Pareto analysis exposes trade-offs; it does not decide which values should dominate.
- The package does not determine a person's will. Goals, consent, constraints and final decisions remain with the person.

Every future formula should include symbolic form, variable definitions, units, assumptions, source, tests, and evidence/implementation status. See the main architecture document.


## LUMINI formula compiler

The `lumini_compiler` package uses this library's SI dimensional algebra to compile a restricted, safe formula language into versioned Model IR. See [the compiler guide](../docs/LUMINI_FORMULA_COMPILER_MVP_2026-11-23.md). The compiler verifies syntax, symbol dependencies and dimensional consistency; it does not establish empirical validity.


## Agriculture / ecology — Farm Patch v0.1

- `agriculture.py` provides a deterministic, seasonal single-field-patch reference model with explicit water, nitrogen, phosphorus and soil-carbon balances.
- The model is a teaching/reference slice, not an empirically calibrated yield predictor.
- The shared CSV scenario and runner are in `examples/agriculture/`.
- A Java 11 implementation and dependency-free executable checks are in `src/main/java/de/matrixgame/ecology/` and `src/test/java/de/matrixgame/ecology/`.
- See [Farm Patch Simulation v0.1](../docs/FARM_PATCH_SIMULATION_V01_2026-12-19.md) for units, equations, assumptions, outputs and validation instructions.

Run the Python reference with `python examples/agriculture/run_farm_patch.py`. The targeted tests include balance checks, edge cases, Pareto comparison and parity with the Java 11 reference output.


## Evidence pipeline / real weather v0.2

- `provenance.py` distinguishes station observations, gridded reanalysis, measured soil samples, modelled soil estimates and scenario assumptions.
- `weather_archive.py` validates Open-Meteo daily weather payloads, units, calendar completeness and missing values before aggregation.
- The committed ERA5 sample covers 1 April–30 September 2025 for the Darmstadt and Frankfurt DWD reference coordinates; it is reanalysis, not direct station data.
- See [Real-data evidence pipeline v0.2](../docs/REAL_DATA_EVIDENCE_PIPELINE_V02_2026-12-19.md), the source registry in `examples/agriculture/data_sources_v01.json`, and the reproducer `python examples/agriculture/fetch_era5_darmstadt_2025.py`.


## Input–Operation–Output layer v0.1

- `iop.py` adds provenance-aware input signals, explicit measurement units/missing values, private-by-default handling for personal inputs, mixed-direction Pareto review and bias/MAE/RMSE evaluation helpers.
- The new IOO layer reuses the existing Pareto helper and Research Signal / Knowledge Node / LUMINI structures; it is not a second knowledge engine.
- Human reports and user feedback remain distinct from sensor and reanalysis evidence. The code does not store raw payloads in the shared IOO vector or select a consequential decision automatically.
- See [Input–Operation–Output Architecture v0.1](../docs/INPUT_OPERATION_OUTPUT_ARCHITECTURE_V01_2026-12-19.md), the [IOO Run Schema](../matrixgame-protocol/iop-run.schema.json) and `examples/iop/era5_and_farm_patch_review_run_v01.json`.


## Satellite observation catalogue — Sentinel-2 / SMAP

- `satellite_catalog.py` validates Copernicus STAC v1 product metadata, spatial/time queries, scene identifiers, acquisition times, cloud-cover values and safe pagination links.
- The adapter intentionally retrieves product metadata only; it does not download imagery pixels, calculate NDVI or infer biomass.
- `examples/agriculture/fetch_sentinel2_scene_catalog.py` refreshes the Darmstadt test-area catalogue; the committed snapshot is `examples/agriculture/sentinel2_darmstadt_2025_scene_index.json`.
- The current snapshot contains 56 Sentinel-2 L2A scenes for Apr–Sep 2025, 14 with tile cloud cover <=20%. Local SCL pixel masking remains mandatory before reflectance analysis.
- NASA SMAP L3 and L4 are registered as future soil-moisture inputs. L3 is a satellite retrieval; L4 is a data-assimilation/model estimate. Neither is currently ingested as a Matrixgame time series.
- See [Sentinel-2 and SMAP input source note](../docs/SATELLITE_INPUT_SOURCES_SENTINEL2_SMAP_2026-12-19.md).
