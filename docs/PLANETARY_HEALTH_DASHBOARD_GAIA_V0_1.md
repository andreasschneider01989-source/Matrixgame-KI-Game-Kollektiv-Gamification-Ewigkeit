# Planetary Health Dashboard — Gaia Commons v0.1

**Status:** DESIGN SPECIFICATION / RESEARCH BASELINE  
**Created:** 2026-12-13  
**Related work:** [Planet Earth — Habitability and Evolution](PLANET_EARTH_HABITABILITY_AND_EVOLUTION.md), [LIFE Quest 020 — Vision Portability, Human Collaboration & Resource Coordination](../issues/162), [Collective Improvement Protocol](../docs/COLLECTIVE_IMPROVEMENT_PROTOCOL_v0.1.md)  
**Evidence labels:** FACT / MODEL / HYPOTHESIS / OPEN / FICTION  
**Implementation status:** PLANNED — this document is not yet a working dashboard or a live data feed.

> **Guiding idea:** Observe the living Earth carefully, understand its feedbacks, and help people and tools cooperate to protect the conditions that allow life to thrive.

## 1. Mission

Build an open, evidence-aware dashboard and later a simulation that helps people explore planetary health and locally appropriate restoration. The system should connect:

- Earth-system observations and scientific assessments;
- regional ecosystems, including forests, savannas, grasslands, wetlands, drylands and oceans;
- human health, livelihoods, environmental justice and local knowledge;
- restoration proposals and their water, energy, biodiversity and maintenance costs;
- human and artificial intelligence working as reviewers, analysts and design partners;
- the environmental footprint of the digital infrastructure used by the project itself.

**Success is not “maximum trees”, “maximum oxygen”, “maximum biomass” or “maximum compute”.** Success means healthier, more resilient ecosystems and communities, with trade-offs and uncertainty made visible.

## 2. Gaia: scientific foundation and creative vision

### 2.1 Scientific framing — FACT / MODEL

The Gaia hypothesis, associated with James Lovelock and Lynn Margulis, drew attention to feedbacks between life and the physical environment. Modern Earth-system science studies coupled biological, chemical, geological and physical processes: organisms change atmospheric composition, water and energy flows; those environmental changes then affect organisms and ecosystems.

A 2024 review describes Earth's habitability as an emergent property of interactions among biological, chemical and physical components. It also stresses that many combined ecosystem–climate feedbacks remain difficult to quantify robustly. Feedbacks can be stabilising or amplifying; they are not automatically beneficial.

This project therefore uses **Gaia** as:
1. a scientific reminder to study the Earth as a coupled system; and
2. a creative design metaphor for cooperation, feedback, care and shared responsibility.

It does **not** assume that Earth is a single conscious organism, that ecosystems have human-like intentions, or that a planetary consciousness has been scientifically demonstrated.

### 2.2 Gaia Commons — HYPOTHESIS / DESIGN PROPOSAL

“Gaia Commons” is the proposed human–AI–science collaboration layer:

1. Sensors, satellites, field researchers and communities contribute observations.
2. Data stewards check provenance, units, spatial scale, time coverage and uncertainty.
3. Specialist AI agents propose interpretations, counter-hypotheses and questions.
4. Ecologists, hydrologists, climate scientists and local stakeholders review proposals.
5. Simulation tools test plausible interventions and side effects.
6. Humans decide whether to act; outcomes are monitored and fed back into the evidence base.

This is a coordination architecture, not a claim that biological and artificial intelligence literally fuse into one mind. In simulations, living organisms may be represented as ecological agents with bounded rules; AI agents remain analytical tools with no automatic authority over real ecosystems or communities.

## 3. Essential ecological principle: forests are not a universal upgrade over savannas

**FACT:** Natural savannas and old-growth grasslands can be ancient, biodiverse ecosystems. Many are maintained by interacting rainfall regimes, soils, fire and herbivory. Their open structure supports light-demanding grasses, forbs, specialist insects, birds and mammals. Some African savannas have ecological histories extending over millions of years.

Planting trees into a naturally open savanna can reduce its native grassland biodiversity, alter fire regimes and affect water yield. Research in the Brazilian Cerrado found that forest encroachment after fire suppression coincided with substantial losses of savanna specialist plants and ants. Research on central African mesic savannas likewise warns against treating ancient fire-dependent savannas as degraded forest.

Therefore:

- Do not label every open or sparsely treed landscape as degraded.
- Do not maximise tree cover across all biomes.
- Do not suppress ecologically appropriate fire everywhere; distinguish natural fire regimes from destructive, human-caused wildfires.
- Do not use a single “green pixel” or NDVI increase as proof of biodiversity recovery.
- Restore the **appropriate native ecosystem state**: forest where native forest belongs; savanna, grassland, wetland or open woodland where those are the natural systems.
- Before an intervention, assess rainfall, soils, groundwater, native species, fire, herbivory, land tenure, local livelihoods and multi-year maintenance.

A forest is not a higher evolutionary level than a savanna. They are different ecological strategies adapted to different environmental conditions. A transition from forest to savanna can be a sign of degradation in a formerly forested site, but savanna itself is not a degraded forest.

## 4. Photosynthesis, oxygen, clean air and vitality

Photosynthesis is fundamental: plants, algae and cyanobacteria capture energy, fix carbon and release oxygen. It supports food webs and influences carbon, water and energy cycles. More appropriate native vegetation can provide shade, evapotranspirative cooling, soil protection, habitat and carbon storage.

But atmospheric oxygen should **not** be used as the main restoration success metric:

- Dry air contains about 20.95% oxygen by volume.
- Photosynthesis produces oxygen, while respiration and decomposition consume it.
- Most oxygen produced in ecosystems is used again by biological and chemical processes. Long-term atmospheric oxygen accumulation depends on geological processes such as the burial of reduced organic carbon.
- A local increase in tree cover is not expected to measurably raise breathable atmospheric oxygen.
- “Fresh air” and human health should be assessed through air pollutants and exposure — for example PM2.5/PM10, ozone, NO₂, smoke, temperature, humidity and access to shade — not by assuming that a greener place has more atmospheric oxygen.

For aquatic systems, distinguish photosynthetic oxygen production from dissolved oxygen. Warm water holds less dissolved oxygen, and decomposition of excess organic matter can cause hypoxia. Harmful algal or cyanobacterial blooms are not a restoration success.

Track **gross primary production (GPP), net ecosystem exchange or net biome production, carbon stocks, vegetation condition, water balance and biodiversity separately**. Do not equate photosynthesis rate with permanent carbon storage.

## 5. Dashboard architecture

The dashboard should avoid a single unexplained “Gaia score”. Show several dimensions side by side, with the source, date, spatial scale and uncertainty visible for each indicator.

### 5.1 Global context panel

Initial context indicators:

- Planetary Boundaries: the 2026 Planetary Health Check reports that 7 of 9 boundaries are transgressed; this is a global scientific assessment, not a regional score.
- Climate: global temperature anomaly, clearly labeled with baseline and averaging period.
- Carbon: fossil and land-use CO₂ emissions, atmospheric CO₂ concentration and land/ocean sinks.
- Biosphere: habitat integrity, biodiversity and land-system change indicators.
- Freshwater: water-cycle alteration and freshwater stress.
- Ocean: heat, acidification and deoxygenation indicators.
- Digital footprint: estimated project compute electricity, associated emissions and water where measurable.

### 5.2 Regional pilots

Start with four contrasting regions:

| Pilot | Ecosystem question | Initial focus |
|---|---|---|
| Sahel / West Africa | Where is vegetation recovering, degrading or shifting? | rainfall seasonality, soil moisture, native grass/shrub/tree cover, land use, livelihood and restoration survival |
| Amazon Basin | Where are forest condition, drought and fire risks changing? | forest loss/degradation, canopy condition, drought, heat, fire, river/water conditions |
| Congo Basin and forest–savanna mosaics | How can intact forests and ancient savannas both be protected? | biome boundaries, fire regime, native biodiversity, forest integrity, community land use |
| North African drylands | Which restoration approaches fit local water budgets? | aridity, soil condition, groundwater, native dryland vegetation, solar and water infrastructure impacts |

Add local South Hesse as a later learning region, using publicly available monitoring and citizen-science data only where collection permissions and data quality are clear.

### 5.3 Indicator families

| Family | Candidate indicators | Important distinction |
|---|---|---|
| Climate | 2 m air-temperature anomaly, heatwave days, rainfall and seasonality | Do not mix air temperature with satellite land-surface temperature |
| Water | soil moisture, evapotranspiration, runoff, groundwater and streamflow | Water withdrawal is not the same as water consumption |
| Vegetation | NDVI/EVI, tree cover, herbaceous cover, canopy loss, GPP | Greenness is not species diversity or ecosystem health |
| Carbon | above/below-ground biomass, soil carbon, net ecosystem exchange | Stocks, flows and annual fluxes are different quantities |
| Biodiversity | native species records, habitat integrity, connectivity, specialist taxa | Remote sensing is a proxy; field observations remain important |
| Disturbance | burned area, fire frequency, drought stress, erosion, land conversion | Fire can be ecologically necessary in some biomes and destructive in others |
| Human wellbeing | heat exposure, water/food security, health access, livelihood and participation | Avoid reducing communities to a single vulnerability score |
| Restoration | survival after 1/3/5 years, native recruitment, soil and water response | Count durable outcomes, not only seedlings planted |
| AI/compute footprint | incremental kWh, grid carbon intensity, cooling/water estimate, hardware lifecycle | Mark measured data separately from estimates |

## 6. Evidence and data contract

Every displayed value must be stored as an observation or estimate with a provenance record. Minimum fields:

- indicator_id, value, unit
- spatial_scope, geometry_or_region_id, spatial_resolution
- period_start, period_end, published_at
- method, sensor_or_dataset, source_url, license
- evidence_class (FACT, SATELLITE_DERIVED, MODEL, ESTIMATE, HYPOTHESIS, SCENARIO)
- uncertainty_or_quality_flag, coverage_note
- baseline_definition where relevant
- review_status and last_verified_at

Do not silently combine different baselines, sensors, resolutions, seasons or definitions. A provisional estimate must never be shown as a finalized annual observation. Missing data should appear as “unknown / not reported”, not as zero.

### Initial open-data sources to evaluate

- PIK Planetary Health Check 2026 — global planetary-boundary context.
- WMO State of the Climate / regional climate reports — climate observations and summaries.
- Copernicus Climate Change Service (C3S) and ERA5 — climate and reanalysis products.
- NASA MODIS / VIIRS and ESA Sentinel — vegetation, land-cover, fire and surface observations.
- Global Forest Watch / University of Maryland GLAD — tree-cover loss and forest monitoring, with product definitions preserved.
- FAO Global Forest Resources Assessment — forest-area and forest-condition reporting.
- CHIRPS and relevant national meteorological services — rainfall products; compare gauge coverage and satellite estimates.
- SoilGrids / ISRIC and national soil services — soil properties, not substitutes for local field sampling.
- GBIF and national biodiversity monitoring — occurrence records, with sampling bias clearly marked.
- Global Carbon Project — carbon-budget context.
- IEA — energy-system and data-centre context.

Before adopting any data feed, verify API terms, update cadence, spatial resolution, license, attribution requirements and whether historical revisions occur.

## 7. AI and digital infrastructure must have an ecological budget

The project must not assume that “AI is virtual” or that “local inference is automatically carbon-free”.

- Training and inference both use electricity and hardware.
- Data centres also use water directly for cooling and indirectly through electricity generation and supply chains.
- Local inference uses the laptop or workstation's electricity; its footprint depends on device efficiency, workload, utilization and the local grid.
- A highly efficient data centre may use less electricity per answer than an inefficient local setup; compare measured workloads rather than assuming either local or cloud is always better.
- Prefer the smallest model and shortest sufficient context for a task; cache reusable results; avoid repeated full-context prompts; batch tasks when appropriate; do not generate large speculative outputs without a purpose.
- Use local models for privacy or offline operation when the local device is efficient enough; use cloud models when there is a clear benefit and the environmental trade-off is understood.
- Prefer compute scheduling when low-carbon electricity is available, where the service exposes that information.

### Proposed compute record

ComputeEvent: task ID, model/tool, hardware class, duration, measured or estimated kWh, grid carbon-intensity source/time, estimated CO₂e, water estimate (if known), measurement method, uncertainty and privacy classification.

A compute event should be marked MEASURED, PROXY_ESTIMATE or UNKNOWN. Do not invent per-prompt footprints. IEA estimates show that data-centre electricity demand, emissions and water constraints are material and growing; those sector totals do not determine the footprint of any one individual prompt.

## 8. Simulation and intervention rules

Every intervention proposal must state:

1. Target ecosystem and baseline condition.
2. Intended benefits and beneficiaries.
3. Water, energy, nutrient and material budgets.
4. Native species and habitat impacts.
5. Fire, grazing and disturbance interactions.
6. Land tenure, local participation and consent.
7. Maintenance and long-term survival plan.
8. Possible maladaptation, leakage or displacement effects.
9. Monitoring indicators, comparison site and review interval.
10. Stop / rollback criteria if harm is observed.

Example intervention cards:

- SAHEL_REGENERATION: farmer-managed natural regeneration, native shrubs/trees where suitable, soil cover and rainwater infiltration; compare with untreated reference areas.
- SAVANNA_CONSERVATION: maintain native open-habitat species and ecological disturbance regimes; do not afforest by default.
- AMAZON_FOREST_GUARDIAN: reduce forest loss, degradation and ignition risk; monitor canopy, drought, fire and biodiversity.
- CONGO_MOSAIC_GUARDIAN: protect both intact forest and ancient savanna mosaics; avoid a one-biome tree-cover target.
- DRYLAND_SOLAR_WATER: assess solar-powered water infrastructure only after groundwater recharge, ecosystem needs and demand are quantified.

No automatic real-world intervention. All actions require local expertise, permissions and human approval.

## 9. Human + AI collective roles

Suggested specialist roles:

- **Gaia Systems Mapper:** maps interactions and feedback loops; no claims of planetary consciousness.
- **Climate Analyst:** validates anomalies, periods and baselines.
- **Ecologist / Biome Steward:** checks native ecosystem identity and restoration suitability.
- **Hydrologist:** checks water balance, groundwater and catchment effects.
- **Soil and Carbon Analyst:** distinguishes soil quality, carbon stocks and annual fluxes.
- **Biodiversity Reviewer:** prioritizes native species and habitat integrity.
- **Community / Rights Reviewer:** checks consent, land tenure, benefit sharing and local knowledge.
- **Compute Steward:** measures digital energy, emissions and water where possible.
- **Data Steward:** validates units, provenance, licensing and uncertainty.
- **Critical Reviewer:** seeks counterexamples, trade-offs and unintended effects.

AI agents may draft analyses, code and simulation proposals. Humans and qualified domain experts review factual claims and every real-world intervention.

## 10. First implementation sequence

Avoid a planet-scale model or live-data integration at the start.

**Slice 0 — Dashboard specification (this document)**
- agree the evidence classes, biome safeguards and indicator catalogue;
- establish source and update metadata;
- confirm no single composite score.

**Slice 1 — Static evidence dashboard**
- four regional cards;
- global Planetary Boundaries context;
- 8–12 curated indicators;
- publication dates, definitions, source links and uncertainty;
- no auto-refresh and no invented data.

**Slice 2 — Machine-readable data package**
- versioned JSON schema and a small set of sourced observations;
- validation for units, dates, duplicates, missing values and evidence labels;
- synthetic fixtures visibly marked as synthetic.

**Slice 3 — Visual interface**
- first render using an open-source engine or lightweight web UI;
- map, region selector, indicator panels and source drill-down;
- keyboard-accessible and usable on modest hardware.

**Slice 4 — Reproducible regional models**
- begin with a small water–soil–vegetation balance model;
- include unit tests, seeded simulations, sensitivity analysis and comparison with observations;
- keep model outputs distinct from measured values.

**Slice 5 — Collective AI review**
- agents critique data, model assumptions and interventions;
- record disagreement and uncertainty;
- keep approval and publication under human control.

## 11. Acceptance criteria

The first dashboard slice is acceptable only if:

- every numeric claim has a source, date, unit, region and evidence label;
- satellite-derived greenness is never presented as biodiversity on its own;
- natural savannas and old-growth grasslands are not classified as degraded simply for lacking closed-canopy trees;
- photosynthesis, carbon sequestration and oxygen concentration are separate concepts;
- there is no global “more trees is always better” objective;
- measured, estimated, simulated and fictional values are visually distinct;
- the AI compute-footprint panel reports unknown values honestly instead of fabricating estimates;
- all suggested interventions show water, biodiversity, social and maintenance trade-offs;
- no action on land or communities is automated.

## 12. Initial research references

- Planetary Boundaries Science Lab / PIK (2026), *Planetary Health Check 2026*: https://doi.org/10.48485/pik.2026.26
- Selden et al. (2024), *Is our understanding of aquatic ecosystems sufficient to quantify ecologically driven climate feedbacks?*, Global Change Biology: https://doi.org/10.1111/gcb.17351
- Loft et al. (2024), *Central Africa's mesic savannas should be conserved, not afforested*, Global Change Biology: https://doi.org/10.1111/gcb.17369
- Veldman et al. (2017), *The biodiversity cost of carbon sequestration in tropical savanna*, Science: https://doi.org/10.1126/science.aam7672
- National Oceanic and Atmospheric Administration, *The Atmosphere*: https://www.noaa.gov/jetstream/atmosphere
- NOAA Ocean Service, *How much oxygen comes from the ocean?*: https://oceanservice.noaa.gov/facts/ocean-oxygen.html
- International Energy Agency (2026), *Powering Artificial Intelligence*: https://www.iea.org/reports/powering-artificial-intelligence
- NASA Earth Observatory / science resources on atmospheric composition and carbon cycle: https://science.nasa.gov/earth/

---

**Next decision:** agree the first four regional cards and 8–12 indicators before coding the visual interface. Keep this as an additive, reviewable vertical slice; do not replace the existing biosphere simulator or alter unrelated Java build configurations.
