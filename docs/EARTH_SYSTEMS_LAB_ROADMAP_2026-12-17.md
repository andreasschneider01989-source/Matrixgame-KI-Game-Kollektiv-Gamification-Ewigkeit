# Earth Systems Lab — clustered architecture and development roadmap

**Date:** 17 December 2026  
**Status:** architecture / sequencing plan with one Java physics prototype  
**Related:** Earth Project #15, Earth Systems Issue #258, Gaia Commons draft PR #244, Living Biosphere draft PR #240, snapshot bridge Issue #97.

## Mission

Build an evidence-aware, spatially extensible Earth-system sandbox that couples atmosphere, surface energy, water, chemistry, soils and living organisms in small reproducible steps. The objective is not to claim an operational weather forecast or a complete digital twin. It is to make each physical or biological mechanism separately inspectable, testable and composable.

The architecture is deliberately reuse-first: Gaia Commons already has a seeded 2D landscape, soil/surface water, simplified downhill transport, plant/fungal/carbon pools, scenarios and a browser Canvas. The Java Living Biosphere already has a seeded grid, plant growth, pollinators, grazers, predators, seasonal moisture and a Swing view. Neither should be replaced by a parallel engine.

## 1. Existing implementation inventory

| Existing asset | Current scope | Important boundary |
|---|---|---|
| Gaia Water Cycle MVP, draft PR #26 | Canopy/root-zone stores, interception, throughfall, infiltration, runoff, soil storage, ET and water-balance tests | Synthetic forcing; no atmospheric transport or field calibration |
| Java Living Biosphere, draft PR #240 | Seeded 96×60 ecosystem, organisms, plant growth, pollination, grazing, nutrients, seasonal moisture, Swing viewer and CSV snapshot | Educational game ecology model; source is versioned as an archive; no calibrated weather or full hydrology |
| Gaia Commons v0.3, draft PR #244 | Python 2D spatial landscape, topographic downhill flow, soil/surface water, vegetation/fungal/litter/soil-carbon pools, nutrient proxy, drought-vs-fast-growth allele field, scenario comparison and browser Canvas layers | Seeded synthetic landscape; not georeferenced, field-calibrated or a forecast |
| Matrixgame Science / LUMINI | Reusable Python formula, SI dimensions, evidence and selected physics/chemistry primitives | Scalar LUMINI runner is not yet a spatial time-series engine |
| Java Gravity / Precision Labs, draft PRs #255/#256 | Deterministic Java simulation, fixed/adaptive stepping, time/coordinate precision, dense output | Separate PR stack; not yet merged or connected to Gaia |
| WorldSnapshot → LUMINI → Infinity Canvas, Issue #97 | Existing bridge design: one versioned snapshot, read-only rendering and inspection | Adapter and schema work still required for the selected simulation |
| Earth Systems Java, Issue #258 | Moist-air psychrometrics and one-tile surface-energy step | New prototype; no data assimilation, 2D atmosphere or field validation |

All draft PRs remain proposals until reviewed and merged. Software tests establish implementation behavior under the test cases; they do not prove ecological or meteorological predictive accuracy.

## 2. Functional clusters

### A. Atmosphere and surface physics

Purpose: determine how energy and water vapour move between the surface and nearby air.

- **Implemented prototype:** saturation vapour pressure over water/ice, actual vapour pressure, RH, absolute humidity, dew point, mixing ratio, specific humidity, moist-air density.
- **Implemented prototype:** local shortwave/longwave, sensible, latent and ground heat fluxes; albedo, emissivity, areal heat capacity; water-limited evaporation.
- **Next:** atmospheric parcel buoyancy, dry/moist adiabatic cooling, lifting-condensation-level approximation and a small vertical column.
- **Later:** boundary-layer mixing, horizontal advection, cloud condensation, precipitation formation and radiative transfer at greater fidelity.

### B. Hydrology and water-cycle transport

Purpose: conserve water as it moves through surface, soil, plants, atmosphere, rivers and groundwater.

- Reuse Gaia's existing interception, soil/root-zone storage, runoff and 2D downhill surface-water transport.
- Connect the new surface evaporation flux to a tile's atmospheric moisture store.
- Add wind-driven vapour transport between cells, condensation and precipitation as separate, mass-accounted transfers.
- Add infiltration, deep drainage, groundwater and river routing only with explicit storage and flux interfaces.
- Keep the water residual visible at each cell and for the complete grid. Never silently discard evaporation or rainfall.

### C. Biosphere, biochemistry and evolution

Purpose: connect environmental conditions to living systems without treating one ecological indicator as universal success.

- Reuse the Gaia dryland biocrust and spatial vegetation/fungal/carbon pools.
- Reuse the Java Living Biosphere organism and food-web prototype.
- Couple light, temperature, soil moisture and nutrients to growth, respiration and decomposition through explicit response functions.
- Add cyanobacteria, photosynthesis, cellular respiration, carbon/nitrogen/phosphorus and dissolved-oxygen layers incrementally.
- Track population, traits, genetic variation, biodiversity, carbon stocks, nutrient fluxes and water costs separately.
- Test evolutionary or ecological interventions in isolated scenarios first. Report trade-offs, uncertainty and unintended effects; do not assume increased biomass, tree cover or one chosen trait always improves ecosystem health.

### D. Chemistry, materials and crafting

Purpose: use the periodic table and molecular structures as a sourced material foundation.

- Reuse Science Bridge PR #252's selected element data and atomic / reaction helpers.
- Reuse Chemistry Lab PR #257's neutral formula parser and exact atom-balancing algorithm.
- Extend the element dataset with source, conditions, uncertainty and applicability per property.
- Add ions, redox balancing, molecular connectivity, geometry, polarity and named materials as separate modules.
- Represent material recipes as resource-flow graphs. Use BFS/Dijkstra/A* or constraint search for crafting plans; keep chemical prediction distinct from a recipe lookup.
- Treat dangerous reactions and substances as simulated learning content, not instructions for unsupervised experimentation.

### E. Shared simulation, data and visualization contracts

Purpose: allow the same physical state to be inspected in Java, Python and the Infinity Canvas.

- One canonical, versioned WorldSnapshot per model run; renderers consume it read-only.
- Every variable carries a unit, time/tick, spatial scope, source or parameter identity, uncertainty and epistemic status.
- Simulation engines own the equations and state transitions. Canvas owns layout, camera, colour mapping, timeline and inspection only.
- 2D grid first; add vertical columns and 3D globe views after tile variables and transport are stable.
- Keep rendering colour distinct from physical albedo: an RGB display colour is not a measured reflectance spectrum.

### F. Agents, strategic planning and learning quests

Purpose: allocate AI algorithms to the decision problem they actually solve.

- Use BFS/Dijkstra/A* for routing, resource plans and crafting chains.
- Use Minimax/Alpha-Beta for deterministic adversarial board games.
- Use MCTS for large branching strategy games where rollouts and exploration are useful.
- Use evolutionary algorithms for explicit population/parameter search experiments, with constraints and reproducible seeds.
- Keep physical simulation separate from agent proposals. Agents may compare scenarios and identify trade-offs; human review gates consequential conclusions and real-world actions.
- Quests reward reproducibility, explanation, constructive counterexamples and careful review, not time spent or message volume.

## 3. Shared per-tile state proposal

The future tile snapshot should expose a small stable core, with optional versioned extensions:

| Field | Unit / type | Meaning |
|---|---|---|
| \`tile_id\`, \`x\`, \`y\`, optional \`z\` | ID / grid coordinate | Stable spatial identity |
| \`tick\`, \`time_utc\`, \`duration_s\` | integer / timestamp / s | Simulation and source time |
| \`elevation_m\`, \`biome_id\`, \`surface_material_id\` | m / ID / ID | Terrain and material descriptor |
| \`shortwave_albedo\`, \`thermal_emissivity\` | fraction [0..1] | Separate optical and thermal properties |
| \`surface_temperature_c\`, \`subsurface_temperature_c\`, \`air_temperature_2m_c\` | °C | Thermal state |
| \`surface_pressure_pa\`, \`relative_humidity_pct\`, \`vapour_pressure_pa\`, \`dew_point_c\` | Pa / % / Pa / °C | Atmospheric moisture state |
| \`surface_water_mm\`, \`soil_water_mm\`, \`precipitation_mm\`, \`evaporation_mm\`, \`runoff_mm\` | mm water equivalent | Water stores and transfers |
| \`shortwave_absorbed_w_m2\`, \`net_longwave_w_m2\`, \`sensible_heat_w_m2\`, \`latent_heat_w_m2\`, \`ground_heat_w_m2\` | W/m² | Surface energy exchange |
| \`wind_u_m_s\`, \`wind_v_m_s\`, later \`wind_w_m_s\) | m/s | Wind vector components |
| \`source_id\`, \`parameter_set_id\`, \`uncertainty\`, \`epistemic_status\` | IDs / typed metadata | Provenance and interpretation |

This is a proposal, not yet the WorldSnapshot schema. Avoid adding every variable to the first schema version; begin with the fields required by a tested vertical slice and preserve unknown values as unknown, not zero.

## 4. Data path for calibration

### ERA5 / ERA5-Land

Copernicus / ECMWF ERA5-Land offers hourly land-focused variables including 2 m temperature and dew point, surface pressure, downward solar and thermal radiation, precipitation, soil temperature, soil water and wind. ERA5 single-level time series also include sensible/latent heat flux and total cloud cover. The product is a reanalysis: it combines modelling and observations; its grid values should not be mislabeled as direct station measurements.

### DWD and local stations

For a regional pilot, add a separate DWD station adapter with station ID, coordinates, elevation, observation interval, units, missing-value codes, quality flags and provider revision. Keep point measurements distinct from a gridded reanalysis cell.

### Calibration sequence

1. Start with one location/grid cell and a bounded time period.
2. Align source timestamps, time zones, accumulation periods, grid cell and units.
3. Preserve raw forcing and metadata in a checked-in small fixture; no live downloads in unit tests.
4. Compare modelled variables against independent observations over a held-out interval.
5. Report bias, MAE/RMSE, coverage, missingness and parameter sensitivity; do not select parameters against the test period.
6. Only then extend to neighbouring cells and spatial fluxes.

## 5. Visualization progression

- **Stage 1 — tile inspector:** current state, units, input forcing, parameters, each energy flux and water residual.
- **Stage 2 — 2D layers:** surface temperature, RH, soil moisture, surface water, vegetation and uncertainty.
- **Stage 3 — time animation:** precipitation, evaporation, runoff and changing tile variables; render water transport as vectors or particles.
- **Stage 4 — vertical atmosphere:** temperature and humidity profiles, condensation level and cloud layers; distinguish conceptual particles from observed cloud fields.
- **Stage 5 — 3D planet:** georeferenced grid tiles on a globe, with atmosphere/soil/biome layers and selectable scale.
- **Stage 6 — material/crafting view:** blocks expose material properties and simulated heat/water response. Volume and mass are derived from geometry and density, not inferred from a decorative texture.

## 6. Ordered development sequence

1. **Earth Systems Java #258 (this slice):** psychrometrics and local surface-energy exchange; 13 dependency-free tests.
2. **WorldSnapshot adapter (#97):** export the local surface step and Gaia tile data through one versioned read-only contract.
3. **Atmospheric moisture storage:** add an air-column state per tile so evaporation has a destination; test total water conservation.
4. **Vertical parcel model:** dry/moist adiabatic cooling and buoyancy; compare idealized cases, then add a conservative horizontal moisture transport step.
5. **Hydrology coupling:** connect surface precipitation, canopy interception, infiltration, root-zone storage, runoff and groundwater.
6. **Reference evapotranspiration:** implement or adapt the FAO-56 Penman–Monteith reference method and compare daily ET₀ under its stated assumptions.
7. **Measured forcing:** add ERA5-Land / DWD adapters and provenance-preserving fixtures.
8. **Biosphere coupling:** feed light, temperature, moisture and nutrients into the existing Gaia and Living Biosphere models.
9. **Biochemistry/evolution:** extend metabolic and ecosystem pools, with separate carbon, nutrient, oxygen and biodiversity indicators.
10. **3D Canvas integration:** render versioned outputs; do not duplicate any physics in the viewer.

## 7. Safety, evidence and human review

- Simulation output is MODEL unless independently supported as an observation.
- Forecast quality requires independent data, error metrics and validation over more than one selected example.
- AI agents can propose scenarios, sensitivity analyses and counterexamples; no model result authorizes a real-world ecological intervention.
- Real-world projects require site-specific evidence, permissions, ecological expertise, local participation and monitoring.
- A single universal “Gaia score” is not a substitute for showing separate ecosystem dimensions and trade-offs.
