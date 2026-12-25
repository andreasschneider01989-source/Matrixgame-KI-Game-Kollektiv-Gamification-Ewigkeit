# Planetary Health Dashboard & Gaia Simulator — Gaia Commons v0.2

**Status:** DESIGN SPECIFICATION / RESEARCH BASELINE / POLYGLOT + MICROBIAL ECOLOGY EXTENSION  
**Created:** 2026-12-13  
**Related work:** [Planet Earth — Habitability and Evolution](PLANET_EARTH_HABITABILITY_AND_EVOLUTION.md), [LIFE Quest 020 — Vision Portability, Human Collaboration & Resource Coordination](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/issues/162), [Collective Improvement Network](COLLECTIVE_IMPROVEMENT_NETWORK.md)  
**Evidence labels:** FACT / MODEL / HYPOTHESIS / OPEN / FICTION  
**Implementation status:** PARTIAL PROTOTYPE — this branch now includes a Python dryland-biocrust micro-model, a spatial 2D ecosystem model, versioned JSON contracts, an allow-listed LUMINI parameter bridge, and a browser Canvas viewer with spatial layers, scenario comparisons and separate satellite/photo references. It is not a live Java/Python runtime, calibrated ecological forecast, field-validated model or operational planetary dashboard.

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

**Next decision:** establish the shared JSON contract and the first small Python experiment before connecting a browser canvas. Keep each vertical slice independently testable; do not replace the existing biosphere simulator or alter unrelated Java build configurations.


## 12. Polyglot architecture: Java + Python + browser

The simulator should be a **polyglot system with explicit boundaries**, not one enormous application or an automatic translation of every component into every language.

### 12.1 Responsibilities

| Layer | Primary responsibility | Initial implementation |
|---|---|---|
| Java core | Existing Matrixgame rules, deterministic world state, agents, game loop and mature simulator modules | Keep the current Java/Swing implementation working; expose snapshots and events through the shared contract |
| Python research runtime | Ecological submodels, microbial metabolism, parameter sweeps, evolutionary experiments, statistics and ML | Small independent package with reproducible seeds and tests |
| HTML / JavaScript | Browser-based Infinity Canvas, maps, layers, timelines, inspection and editing | Standalone HTML viewer that imports and exports versioned JSON |
| Shared contract | World snapshots, events, model parameters, observations and results | JSON Schema + documented SI units + versioned fixtures |
| Colab / Jupyter | Optional notebook workspace for Python experiments and ML | Exportable `.ipynb` notebooks; GitHub remains the durable source of truth |

The first version should use **file-based JSON exchange**. It is easier to debug, inspect, archive and reproduce than a live multi-process connection. Later, a local adapter may exchange JSON Lines over standard input/output or use a local HTTP/WebSocket service. A remote notebook must not silently become the authoritative game server.

### 12.2 Shared contract

Every simulation run should identify at least:

- `schema_version`, `world_id`, `run_id`, `seed`, `step`, `timestamp`;
- `engine_id`, `engine_version`, `model_id`, `model_version`;
- spatial grid or geometry, coordinate reference and spatial resolution;
- time step and time unit;
- entity IDs, species / functional guild, traits and state variables;
- resource pools and fluxes with units;
- actions, events, observations and output provenance;
- `evidence_class`: OBSERVED, DERIVED, MODEL, ESTIMATE, HYPOTHESIS, SCENARIO or FICTION.

The data contract must distinguish **stocks** from **flows**: for example, soil carbon stock (kg C m⁻²) is not an annual carbon flux (kg C m⁻² yr⁻¹). Water content is not rainfall, and gross photosynthesis is not net ecosystem carbon storage. Units and time bases are mandatory for quantitative fields.

Only one engine owns the evolving state of a given run at a time. A Python experiment may consume a Java snapshot and return a proposed result, but it may not quietly overwrite the Java world. The run manifest records which engine made each state transition.

### 12.3 Python code generation, compilation and execution

A language model may propose Python modules, notebooks and adapters. Generated code is not trusted merely because it looks plausible.

Recommended pipeline:

1. Generate source code plus a short description, dependencies, expected inputs/outputs and tests.
2. Parse and compile-check the source using Python's compiler interface, for example `python -m py_compile`.
3. Run formatting, static checks and type checks when those tools are included in the environment.
4. Execute unit tests with deterministic fixtures and fixed random seeds.
5. Run the module in a restricted process with CPU, memory, wall-clock and file-access limits; network access is off by default.
6. Compare outputs with known fixtures and, where a Java equivalent exists, run differential tests against the same inputs.
7. Save the source, tests, environment/dependency manifest, logs and output metadata in GitHub.

**Terminology:** Python source is compiled to Python bytecode (for example `.pyc`) and executed by a Python runtime. A successful bytecode compilation checks syntax; it does not prove scientific correctness or make the program a standalone native executable. Optional ahead-of-time packaging can be evaluated later, but it is not the first milestone.

Cross-language "translation" should mean **porting a defined model or adapter while preserving its tests and data contract**. An LLM-generated Java-to-Python or Python-to-Java translation must pass the same fixtures and differential tests before it is treated as equivalent.

Never execute newly generated code automatically with unrestricted access to the user's files, credentials, network or machine. Human review remains required before enabling additional permissions.

### 12.4 Browser Infinity Canvas

The browser layer should visualise, not secretly redefine, the simulation:

- canvas layers for terrain, vegetation, microbial mats, roots / hyphae, water, temperature and agent activity;
- zoom, pan, time scrubber, region selection and inspect mode;
- overlays for biomass, moisture, carbon, nutrients, species richness and uncertainty;
- click-to-inspect provenance: model, version, assumptions, source data and evidence label;
- JSON import/export as the first integration path.

For the first browser prototype, a single local HTML file can load a selected JSON file through a file picker. A later local service can enable live play and bidirectional editing. This avoids fragile assumptions about browser permissions for reading local files.

### 12.5 Google Colab as an optional research workstation

Colab is useful for Python notebooks, data science, model training and GPU experiments. It is not a permanent backend: its hosted virtual machines may be deleted after idle time and have a maximum lifetime; free resources and accelerators are not guaranteed. Therefore:

- keep canonical source, tests and data contracts in GitHub;
- export notebooks and reusable logic as `.ipynb` and `.py`;
- store experiment metadata, package versions, seeds and results;
- copy results back into the repository only after review;
- do not require Colab to be online for the Java game or browser viewer to work.

### 12.6 First integration milestones

1. **Contract first:** add a small JSON Schema and two sample world snapshots.
2. **Python micro-model:** one seeded model with unit tests and a reproducible JSON result.
3. **Browser viewer:** load that result and render it on a zoomable canvas.
4. **Java adapter:** export the same contract from the existing Java simulator.
5. **Differential tests:** verify shared units, IDs, event meanings and deterministic fixtures.
6. **Optional Colab notebook:** run the Python experiment in a notebook and export the same result format.

This sequence creates useful standalone pieces before introducing a complex live bridge.

### 12.7 Implemented prototype slice — 13 December 2026

The current PR branch contains the first runnable vertical slice:

- `gaia_microcosm`: pure-Python daily microcosm model for a dryland biocrust, with seeded rainfall variation and explicit water / carbon pools.
- `examples/gaia/biocrust_parameters.lumini`: two dimensionless parameters compiled through the existing safe LUMINI `formula.scalar` engine. Only named, bounded outputs are accepted by the Python adapter; arbitrary Python or shell code is not executed.
- `matrixgame-protocol/gaia-microcosm-run.schema.json`: versioned JSON output contract for run metadata, units, snapshots and balance checks.
- `tests/test_gaia_microcosm.py`: reproducibility, mass-balance, water-capacity, LUMINI-parameter and input-boundary checks.
- `web/gaia-canvas/index.html`: standalone browser viewer with JSON file import, pan, zoom, timeline playback, snapshot inspector and carbon / water history. The canvas is read-only and contains no external JavaScript dependency.
- `examples/gaia/README.md`: local and optional Colab quick start.

**Current verification boundary:** the local six-test run used a temporary test double for the LUMINI module because the repository compiler was not installed in the local scratch workspace. The real LUMINI API has been inspected in the repository; the branch CI must verify the end-to-end import and runtime integration. The code has also been checked with Python bytecode compilation. Do not treat either check as scientific validation.

**Not yet implemented:** Java snapshot export/import, live JSONL or HTTP/WebSocket communication, field-data ingestion, browser editing, Colab notebook, nitrogen/phosphorus/oxygen-pore models, species-level biodiversity and parameter calibration. The existing Java simulator and build configuration remain unchanged. The Java adapter should be designed against the real Living Biosphere implementation after PR #240 is reviewed or integrated.

The HTML viewer's embedded preview is illustrative. For model output, run the Python CLI and load the resulting JSON file. The viewer does not update or control the simulation.

### 12.8 Spatial World Lab v0.1 — 13 December 2026

A second, spatial vertical slice now complements the scalar biocrust microcosm:

- Grid: seeded synthetic savanna–woodland–wetland mosaic with fixed habitat classes, relative elevation and a meandering water channel.
- Hydrology: rainfall input, soil-water storage, surface water, downhill neighbour routing, infiltration, surface/soil evaporation, transpiration and boundary runoff.
- Carbon: grass, shrub, tree, fungal, litter and soil-carbon pools, with photosynthesis, respiration, mortality and decomposition transfers.
- Evolution: local frequency of two simplified plant strategies (drought-adapted vs. faster growth under moist conditions), with selection, low mutation and weak neighbour mixing.
- Other overlays: fungal biomass/connectivity proxy, a dimensionless nutrient availability proxy, elevation and habitat types.
- Scenarios: baseline, drought and wetter variants from the same initial grid/seed.
- Browser: timeline playback, pan/zoom, layer selector, flow arrows/particles, cell inspector, separate metric trajectories, scenario comparisons, local photo import and NASA GIBS/MODIS reference imagery.
- Tests: deterministic repeatability, water and carbon conservation, habitat mix, field completeness and scenario separation; Node tests validate the browser data contract and its core helpers.

**Interpretation boundaries:** water and carbon are conserved within the model's declared compartments and outputs. The nutrient index is a heuristic proxy, not a nitrogen/phosphorus budget. The evolution field is an explicitly simplified two-strategy selection model, not genome-resolved evolution. The map is synthetic and not georeferenced. Satellite images and user-added photos are displayed separately and are not assumed to be observations of the modelled grid. Scientific and field validation remain NOT_PERFORMED.



## 13. Microbial ecology: a living surface beneath and alongside forests

The proposed fungal–cyanobacterial layer is scientifically interesting, but it should be modelled as **several related ecological systems**, not as one universal super-organism.

### 13.1 Distinguish the biological structures

- **Biological soil crusts (biocrusts):** surface communities that may include cyanobacteria, algae, fungi, lichens, mosses, bacteria and archaea embedded among soil particles. They can stabilise soil, influence water infiltration/retention, erosion, carbon and nutrient cycling. They are especially important in arid and semi-arid environments.
- **Lichens:** stable symbioses in which a fungus hosts a photosynthetic partner, usually a green alga and/or cyanobacterium. This is not identical to a free-living fungal mycelium growing beside cyanobacteria.
- **Mycorrhizae:** fungal associations with plant roots. Fungi can help acquire phosphorus, nitrogen and water while receiving carbon compounds from the plant. Benefits depend on partners, resource availability and environmental context; the relationship is not guaranteed to be mutually beneficial in every circumstance.
- **Saprotrophic fungi:** decomposers that release enzymes and break down dead organic matter, returning nutrients to circulation.
- **Pathogenic / parasitic fungi:** some fungi exploit living hosts and reduce their performance. The simulation must represent costs and antagonism as well as cooperation.
- **Microbial mats and biofilms:** spatially structured communities attached to surfaces or minerals. Their extracellular polymeric substances (EPS) can create protective microenvironments and help retain water or bind particles.

A deep tropical rainforest is not simply a giant cyanobacterial carpet. Its defining architecture includes vascular plants, canopy and understory layers, roots, mycorrhizal fungi, decomposers and highly diverse microbial communities. Cyanobacteria and microbial biofilms can occupy specialised wet, shaded, exposed or mineral-associated niches, but a continuous cyanobacteria–mycelium layer should be treated as a specific hypothesis or habitat, not assumed to be the default rainforest state.

### 13.2 What the current evidence supports

**FACT — controlled experiments:** A 2024 experiment co-inoculated a desert cyanobacterium (`Phormidium tenue`) with a high-EPS-producing fungus on sand. The two partners had distinguishable associations with soil carbon/nitrogen pools, enzyme activities and dissolved organic matter. The experiment ran for 35 days; it is not proof of a universal field-scale restoration effect.

**FACT — controlled experiment, 2026:** A 60-day microcosm study of cyanobacterial crusts with and without a fungal partner found higher chlorophyll a, photosynthetic performance, soil carbon and nitrogen, several enzyme activities and tightly bound EPS in the composite crusts, especially under strong water limitation. Important limitations: the experiment used one cyanobacterium–fungus pairing and controlled moisture treatments; it did not include a fungus-only treatment; and water-retention benefits were proposed as a mechanism but were not directly measured. Long-term field validation remains necessary.

**FACT — astrobiology review:** Microbial biofilms and EPS are relevant Earth analogues for survival in dry, cold, saline, high-radiation or mineral-associated environments. Biofilms may create local microhabitats and leave mineral-associated signatures. They are useful analogues for asking what life could do in extreme environments; they do not demonstrate life on an exoplanet.

### 13.3 Rainforest connection and mycorrhizal uncertainty

Mycorrhizal fungi are important for nutrient acquisition and carbon exchange in forests. But popular descriptions of a forest-wide, altruistic "Wood Wide Web" often go beyond evidence.

The research contains competing interpretations:
- Some researchers argue that mycoheterotrophic plants and shared fungal partners provide evidence for real resource transfers through common mycorrhizal networks.
- Critical reviews argue that the frequency, ecological benefit and forest-wide generality of such transfers are still poorly established; the popular "mother tree" narrative and claims of intentional assistance are not demonstrated.

The simulator must therefore model measurable exchange pathways and their costs, not assume altruism, intentional communication or universal network benefits.

### 13.4 A useful set of habitat scenarios

| Scenario ID | Habitat concept | Core question | Evidence status |
|---|---|---|---|
| `DRYLAND_BIOCRUST` | Cyanobacteria–fungus–EPS crust on mineral soil | Can a surface community stabilise soil and remain active through drying/rewetting? | Earth analogue; lab and field evidence, context dependent |
| `LICHEN_ROCK` | Fungus + photobiont on exposed rock | How do symbiosis, mineral contact and microclimate support colonisation? | Natural Earth system |
| `RAINFOREST_RHIZOSPHERE` | Roots, mycorrhiza, decomposers and soil microbes | How do plant carbon inputs and fungal nutrient acquisition shape forest soil? | Natural Earth system |
| `RAINFOREST_MICROBIAL_NICHE` | Local biofilms / cyanobacteria in suitable light, moisture and substrate niches | Where can phototrophic microbial layers coexist with forest structure? | Natural Earth system; spatially specific |
| `HYPERARID_MINERAL_BIOFILM` | Sparse, stress-tolerant microbial communities on/within rock | What microhabitats can persist with rare water pulses? | Earth analogue for astrobiology |
| `EXOPLANET_MICROBIAL_BIOSPHERE` | Hypothetical phototroph / heterotroph / mineral ecosystem under specified stellar and atmospheric conditions | What energy and chemistry could sustain a modelled biosphere? | HYPOTHESIS / SCENARIO, not a prediction |
| `DOGSCAPE_INSPIRED` | Continuous organic-surface world as a speculative visual concept | What changes if most of the visible substrate is living or biofilm-like? | FICTION only; not an established biological biome |

Do not merge these into one "higher" biome. Evolution does not have a universal ladder from savanna to forest to mycelial world. Different systems are adapted to different energy, water, nutrient, temperature, disturbance and substrate regimes.

## 14. Metabolism and evolution model

The first microbial model should be a transparent **resource-and-flux model** before it attempts to simulate detailed genomes or cell-level biochemistry.

### 14.1 Compartments and pools

Minimum state variables:

- water in substrate and biofilm;
- light availability, temperature, pH and salinity;
- inorganic carbon / dissolved CO₂ and organic carbon pools;
- oxygen in the local water or pore space (not global atmospheric oxygen);
- nitrogen pools: N₂, ammonium, nitrite/nitrate and organic nitrogen;
- phosphorus and available mineral nutrients;
- living biomass by functional guild;
- dead organic matter / detritus;
- extracellular polymeric substances (EPS);
- mineral / soil particle cohesion and erosion susceptibility.

Mass balance should be explicit: a reaction may move material between pools, but must not create carbon, nitrogen, phosphorus or water without an identified input. Photosynthesis, respiration, decomposition, nitrogen fixation, mineralisation, uptake and leaching must be separate fluxes.

### 14.2 Functional guilds and interactions

| Guild | Modelled function | Main resources / costs | Possible interactions |
|---|---|---|---|
| Cyanobacteria / algae | Photosynthesis; selected strains may fix nitrogen | Light, water, inorganic carbon, nutrients; energy cost for N fixation | EPS production, competition, facilitation |
| Lichen photobiont | Photosynthetic partner in a lichen symbiosis | Light, water, CO₂, nutrients | Carbon supply to fungal partner |
| Lichen-forming fungus | Structure, attachment and protection in lichen | Carbon from photobiont; mineral nutrients and water | Protection, competition and environmental filtering |
| Mycorrhizal fungi | Root-associated nutrient acquisition | Plant-derived carbon; soil nutrients and water | Context-dependent mutualism / parasitism |
| Saprotrophic fungi | Organic-matter decomposition | Dead biomass and oxygen / suitable electron acceptors | Nutrient mineralisation; competition |
| Heterotrophic bacteria / archaea | Decomposition and selected redox / nutrient transformations | Organic or inorganic substrates, electron donors/acceptors | Cross-feeding, competition and inhibition |
| Plants / mosses | Photosynthesis, roots, canopy and habitat structure | Light, water, CO₂, nutrients | Shading, litter, root exudates, mycorrhiza |
| Grazers / detritivores | Consumption and nutrient recycling | Biomass and detritus | Top-down regulation and disturbance |

Do not assign nitrogen fixation to every cyanobacterium. It is a strain- and condition-dependent trait. Likewise, not every fungus is mycorrhizal, decomposer or beneficial.

### 14.3 Core fluxes and feedback loops

- Photosynthesis: light + inorganic carbon + water → biomass / organic carbon + oxygen.
- Respiration: organic carbon + oxygen → CO₂ + water + usable energy.
- Decomposition: detritus → dissolved and mineral nutrient pools + CO₂, with rates depending on temperature, moisture, oxygen and substrate quality.
- Nitrogen fixation: atmospheric N₂ → biologically available nitrogen, with an energetic cost and strain-specific constraints.
- Mineralisation / uptake: organic nutrient pools → inorganic nutrients → organism biomass.
- EPS formation: allocation of fixed carbon and energy to extracellular polymers; may improve attachment, aggregation and protection, but reduces carbon available for growth and reproduction.
- Fungal nutrient acquisition: fungal biomass and hyphae invest resources to mobilise / acquire nutrients; exchange with plant partners is conditional, not free.
- Water stress: moisture affects photosynthesis, growth, enzyme activity, diffusion and recovery after rewetting.

### 14.4 Evolution without a fake "progress score"

Organisms can carry heritable traits such as:
- drought and temperature tolerance;
- photosynthetic efficiency under light / shade;
- EPS investment;
- nitrogen-fixation capability and energetic cost;
- nutrient-acquisition capacity;
- decomposition strategy;
- growth and reproduction rate;
- symbiosis preference and compatibility;
- dispersal, dormancy and recovery traits.

Mutation and selection should operate under explicit trade-offs. For example, more EPS may improve survival during desiccation but consume carbon; rapid growth may win in wet periods but lose under prolonged drought; broad tolerance may reduce peak performance in a specialised habitat.

Do not use a single "evolution level". Report survival, reproduction, resource efficiency, diversity, ecosystem function and resilience as separate outcomes. Compare scenarios using Pareto trade-offs rather than maximising biomass alone.

## 15. Contradiction lab: compare perspectives, mechanisms and tests

The simulator should not simply average conflicting opinions. It should turn disagreements into falsifiable questions.

For each conflict, record:
1. claim and counterclaim;
2. evidence class and source;
3. ecological context and spatial / temporal scale;
4. proposed mechanism;
5. missing observations and uncertainty;
6. model variants and parameter ranges;
7. a test that could distinguish the variants;
8. who would review the result and whether the test is safe and ethical.

### Initial contradiction set

| Claim A | Claim B / counter-perspective | Discriminating test |
|---|---|---|
| More tree cover increases ecosystem health | Afforestation can damage native savannas and old-growth grasslands | Compare biome-appropriate restoration against tree planting using native biodiversity, water, fire and livelihood outcomes |
| Fungal partners always improve cyanobacterial crusts | Effects may depend on strain, moisture, substrate, community and time | Factorial experiments across strains, fungus-only controls, moisture cycles and field plots |
| Mycorrhizal networks create forest-wide cooperation | Transfer and benefits vary; some popular claims remain unsupported | Track labelled carbon/nutrients and plant performance under controlled network access and alternative-pathway controls |
| Higher photosynthesis always means better carbon storage | Respiration, decomposition, disturbance and export can offset fixation | Measure GPP, respiration, net ecosystem exchange and long-term carbon stocks separately |
| A dense microbial layer is always more advanced | A dense mat may outcompete other organisms or alter water / oxygen / nutrient conditions | Compare diversity, net ecosystem function and local water / oxygen profiles across succession stages |
| Faster evolutionary change is always better | Specialisation can increase performance in one regime but reduce resilience to change | Compare fitness across multiple environmental regimes and after disturbance |

An AI reviewer should be able to return ACCEPT, REJECT, UNCERTAIN, ABSTAIN or PROPOSE TEST — with a short reason and the evidence it relied on. Different model outputs must remain distinguishable from measured ecological data.

## 16. Updated implementation roadmap

1. **Specification and evidence registry:** this document, source register, biome guardrails and explicit unresolved questions.
2. **Shared data contract:** JSON Schema, unit definitions and seeded example fixtures; no live service yet.
3. **Python micro-model v0.1:** one biocrust or lichen microcosm with carbon, nitrogen, water and EPS pools; pure-Python baseline before optional numerical or ML dependencies.
4. **Automated validation:** syntax compilation, unit tests, mass-balance tests, deterministic seed tests and bounded execution.
5. **HTML Infinity Canvas v0.1:** import the Python-produced JSON and inspect the state, layers and time series in a browser.
6. **Java interoperability:** export / import the same fixtures from the existing Java simulator; keep Java's current game build intact.
7. **Colab notebook:** optional experiment and ML playground with reproducible environment metadata.
8. **Model comparison:** compare alternative guild assumptions and parameters; label simulated outcomes as MODEL, not FACT.
9. **Field-data validation:** only after data licensing, local context, ecological review and suitable field evidence are established.

### Acceptance criteria for the polyglot slice

- Java, Python and browser layers use the same documented, versioned data contract.
- A Python model can be compiled, tested and run without relying on Colab.
- Every run records model version, seed, units and parameter values.
- Mass-balance checks detect unexplained creation or loss of key elements.
- The HTML viewer displays model outputs and uncertainty without presenting them as observations.
- Colab is optional; GitHub contains the durable source and experiment record.
- No generated code receives unrestricted system access by default.
- No biome is considered more evolved simply because it has more trees, more biomass or a denser microbial mat.

## 17. Additional research references

- Zhou et al. (2026), *Fungal co-inoculation enhances drought tolerance and soil functioning during cyanobacterial biological soil crust development*, Frontiers in Microbiology: https://doi.org/10.3389/fmicb.2026.1947519
- Zhou et al. (2024), *Co-inoculation of fungi and desert cyanobacteria facilitates biological soil crust formation and soil fertility*, Frontiers in Microbiology: https://doi.org/10.3389/fmicb.2024.1377732
- Gonzalez-Henao & Schrenk (2025), *An astrobiological perspective on microbial biofilms: their importance for habitability and production of detectable and lasting biosignatures*, Applied and Environmental Microbiology: https://doi.org/10.1128/aem.01778-24
- Pena & Tibbett (2024), *Mycorrhizal symbiosis and the nitrogen nutrition of forest trees*, Applied Microbiology and Biotechnology: https://doi.org/10.1007/s00253-024-13298-w
- Merckx et al. (2024), *Mycoheterotrophy in the wood-wide web*, Nature Plants: https://doi.org/10.1038/s41477-024-01677-0
- Robinson et al. (2024), *Mother trees, altruistic fungi, and the perils of plant personification*, Trends in Plant Science: https://doi.org/10.1016/j.tplants.2023.08.010
- Karst et al. (2023), *Positive citation bias and overinterpreted results lead to misinformation on common mycorrhizal networks in forests*, Nature Ecology & Evolution: https://doi.org/10.1038/s41559-023-01986-1
- Python documentation, `py_compile`: https://docs.python.org/3/library/py_compile.html
- Google Colab FAQ — runtime lifecycle and resource limits: https://research.google.com/colaboratory/faq.html
