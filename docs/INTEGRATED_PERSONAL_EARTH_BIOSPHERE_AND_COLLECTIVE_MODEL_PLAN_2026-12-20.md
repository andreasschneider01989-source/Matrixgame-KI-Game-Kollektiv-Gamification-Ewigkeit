# Matrixgame — Integrated Personal, Earth, Biosphere and Collective Model Plan

**Captured:** 20 December 2026  
**Status:** Architecture consolidation / BACKLOG  
**Implementation status:** DOCUMENTATION AND EXISTING-COMPONENT AUDIT. This plan does not claim that a complete Earth model, full biosphere, private personal planner, collective-intelligence platform or unified consciousness model is implemented.

**Related work:** [Issue #272 — Genesis → Geometry → Dynamics → Matter](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/issues/272) · [Issue #273 — Research Signals → Quest Router](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/issues/273) · [Draft PR #276 — Matter, Biosphere, Materials and Multi-Model Research Bridge](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/pull/276)

> One evidence-aware model family, multiple domains and scales, clear boundaries, independently testable modules.

## 1. Executive synthesis

The project owner wants four connected modeling domains:

1. **Personal situation and future planning:** self-chosen goals, capabilities, constraints, opportunities, learning, relationships and voluntary next actions.
2. **Biosphere:** organisms, populations, habitats, interactions, resource cycles, evolution and ecological resilience.
3. **Earth system:** atmosphere, ocean, land, cryosphere, hydrology, energy, geochemistry, life and human activity, from a regional pilot toward global datasets and coupled scenarios.
4. **Collective intelligence and future design:** human and AI contributors, information exchange, deliberation, evidence review, resource governance and coordinated decisions.

The integration insight is not to place all four domains into one enormous formula or one universal agent. It is to give them **compatible data contracts, provenance, experiment records and visualization**, while preserving domain-specific equations, validation methods, privacy and governance.

This plan consolidates and extends existing documents:
- [Cross-disciplinary Model Architecture](MATRIXGAME_CROSS_DISCIPLINARY_MODEL_ARCHITECTURE.md)
- [Integrated Earth × Neurogame × Social Intelligence Roadmap](roadmaps/INTEGRATED_EARTH_NEUROGAME_SOCIAL_INTELLIGENCE_ROADMAP.md)
- [Planet Earth: Habitability and Evolution](PLANET_EARTH_HABITABILITY_AND_EVOLUTION.md)
- [Life to Biosphere: Evolution and Regenerative Agriculture](LIFE_TO_BIOSPHERE_EVOLUTION_AND_REGENERATIVE_AGRICULTURE_2026-12-19.md)
- [Infinite Canvas Dual Interface and Quality Model](INFINITE_CANVAS_DUAL_INTERFACE_AND_QUALITY_MODEL_2026-11-11.md)
- [Universal Knowledge Engine](UNIVERSAL_KNOWLEDGE_ENGINE.md)
- [Research Inbox → Quest Router](RESEARCH_INBOX_AND_QUEST_ROUTER.md)

Companion implementation / control-loop design: [Gaia Input–Operation–Output, Autonomous Systems and Resource Futures](GAIA_INPUT_OPERATION_OUTPUT_AUTONOMOUS_RESOURCE_LOOP_2026-12-20.md). This companion records the exact current rainfall-input gap in Gaia Commons, the proposed point-first forcing path, ML / optimisation boundaries, bounded autonomy levels and resource-accounting requirements.

It does **not** create a second knowledge graph, compiler, simulation engine, data lake, agent framework or project tracker.

## 2. Existing implementation map — what can actually be reused

| Existing asset | Verified scope | Limitation / next use |
|---|---|---|
| `matrixgame_science/` Python package 0.1.0 | Dependency-free tested primitives: SI dimensions and quantities, Newtonian point-source acceleration, kinematics, kinetic energy, Michaelis–Menten kinetics, replicator step, artificial-neuron activation, softmax decision probabilities, provenance records and Pareto frontier. | Experimental primitives, not a unified theory, full physics engine, ecosystem model or psychological assessment. Extend only through tested contracts. |
| `lumini_compiler/` | Restricted scalar formula compiler: parser/AST, symbol and SI dimensional checks, versioned Model IR, deterministic `formula.scalar` runner. | Not a general time-series, differential-equation, agent, spatial or Earth-system language yet. |
| PR #174 — Causal State Engine | Draft implementation of deterministic, time-stepped state transitions and trace output. | Still open draft and on a stacked branch; review and integrate only after its parents. |
| PR #175 — Causal Graph Adapter | Draft transformation of causal event traces into a renderer-neutral graph. | Still open draft; depends on #174 and Axis Mapping. |
| PR #177 — Infinity Canvas causal view | Draft read-only visualization/import of causal traces. | Still open draft; manual browser acceptance remains outstanding. |
| PR #240 — Living Biosphere 0.1.0 | Draft Java educational biosphere simulator with seasonal moisture, biomass and nutrients, organisms, reproduction, mutation, and telemetry. | Not an empirically calibrated biosphere model; its PR body reports no complete persistent save/load or MatrixGameCore / Canvas adapter yet. |
| PR #244 — Gaia Commons v0.3 — Spatial Ecosystem World Lab | Draft Python spatial 2D landscape model: synthetic savanna/woodland/wetland mosaic, downhill surface-water routing, infiltration, soil/surface water, evaporation/transpiration, plant/fungal/litter/soil-carbon pools, nutrient proxy, drought-vs-wet strategy frequency, run snapshots and a read-only browser view. Its PR reports successful Actions build and 50 Python tests, including water/carbon balance checks. | Synthetic rainfall, synthetic non-georeferenced map, nutrient index is a proxy, no empirical/field calibration, no Java/WorldSnapshot adapter yet; use as existing spatial experiment, not as observed Darmstadt ecology or a third engine. |
| `matrixgame-core/matrixgame-core/` | Existing Java 21 experiment core, `World`, `Simulation`, `Agent`, `Action`, `Observation`, `Feedback`, `Experiment`, `Result`, `Claim`, `Pal`; seeded Commons scenario. | The Commons results apply only to their specified game rules and parameters. The current experiment statistic is a simple heuristic, not a general causal or policy-evaluation method. |
| Java Commons Arena results | Existing 200-seed comparison of Greedy, N-Max-Max and Reciprocity strategies. The repository records counterexamples: N-Max-Max agents underperform Greedy agents in a mixed population; a simple Reciprocity strategy outperforms N-Max-Max in one welfare comparison. | Toy-game results only; do not generalize to real people or institutions. Use as a baseline for further rule, incentive, reputation and information-sharing experiments. |
| Multiscale collective-cognition design (in open PR #195) | Existing proposed scale graph: individual → dyad/group → organisation/community → region/society → planetary → interplanetary. It defines independent, one-way, bidirectional and scenario-comparison coupling modes. | Proposal, not implemented service; PR #195 is an open draft stacked on #196. Use its explicit port, aggregation, privacy, latency and many-to-many membership rules rather than duplicating a second specification. |
| Multi-agent collaboration playbook (in open PR #195) | Existing handoff process for ChatGPT, Mistral, Claude/IDE, Colab, humans and open-source contributors; recommends separate tasks/branches, independent review, provenance and human approval. | Proposed workflow; model/provider access is not synchronized or automatically granted. Preserve source permissions and verify each tool's actual access. |
| PR #243 — OpenAI-compatible Java chat client | Draft Java 21 adapter for a chat-completions request, with runtime token input and a local mock-server test. | Not a multi-provider orchestrator; no automatic cross-model synchronization, streaming, tool execution or social-platform integration. |
| PR #168 — Axis Mapping; PR #177 | Existing Canvas snapshot projection and read-only view direction. | Preserve dependency order; do not build a competing renderer or mutate canonical model state from a view. |
| ResearchSignal / Knowledge Node / RunManifest / WorldSnapshot documentation | Existing source capture, epistemic labels, shared snapshot, machine-readable event output and reproducibility concepts. | Some are documented contracts or proposals, not all deployed schemas or services. Read the status of each artifact before relying on it. |

### Critical status gate

Live GitHub state checked on 20 December 2026:
- PR #168, #174, #175 and #177 remain **open drafts**, in a dependency chain.
- PR #240 and #243 remain **open drafts**.
- PR #276 is an open draft and has not been merged.

The current development continuity document puts P0/P1 foundation and Canvas validation before broader simulation expansion. That priority remains in force. This architecture is a durable plan and cross-link, not permission to bypass the dependency stack.

## 3. Shared architecture: one pipeline, domain-specific engines

~~~text
PUBLIC SOURCES / MEASUREMENTS / HUMAN-SELECTED INPUTS
          |                         |
          |                         +--> PRIVATE PERSONAL INPUT
          |                              (local / user-controlled only)
          v
RESEARCH INBOX + DATASET PROVENANCE
          |
          v
CLAIMS / KNOWLEDGE NODES / EVIDENCE STATUS
          |
          v
DOMAIN CONTRACTS + UNITS + SPATIAL/TEMPORAL SCOPE
          |
          v
LUMINI SOURCE -> AST -> TYPED MODEL IR
          |
          v
REGISTERED DOMAIN ENGINES / ADAPTERS
  | Physics | Chemistry | Hydrology | Biosphere |
  | Materials | Human systems | Collective decisions |
          |
          v
DETERMINISTIC STEP / EXPERIMENT / MULTI-RATE COUPLING
          |
          v
RUN MANIFEST + WORLD SNAPSHOT + EVENT / DECISION TRACES
          |
          +--> Human-readable report
          +--> JSON / JSONL and datasets
          +--> Read-only Infinity Canvas
          +--> Collective review and human approval
          |
          v
REVISED CLAIMS / LEARNING QUESTS / OPEN RESEARCH QUESTIONS
~~~

### 3.1 Shared module contract — proposed, not yet a new schema

Each domain module should publish a small descriptor containing:

- stable `module_id`, semantic version and purpose;
- domain and supported model class;
- typed inputs and outputs, with units and null/unknown semantics;
- spatial scale / coordinate reference and temporal resolution;
- state variables, parameters and boundary conditions;
- assumptions and validity domain;
- conservation laws or other invariants, where applicable;
- data sources and claim/evidence references;
- numerical method, timestep and stochastic seed requirements;
- tests, reference cases, validation status and known limitations;
- permissions, data classification and state-mutation boundary.

Do not create another schema until the existing Model IR, WorldSnapshot, RunManifest and Knowledge/Evidence contracts have been compared and a concrete gap is demonstrated.

### 3.2 Common observation record — design shape

All measurements and derived products should be traceable to an observation record with equivalents of:

`observation_id, observed_at, variable_id, value, unit, spatial_extent, time_window, method, source_id, product_version, quality_flag, uncertainty, license, checksum`

This is a conceptual field list, not an implemented schema. Unknown or absent observations must remain explicitly unknown; missing rainfall is not zero rainfall, a missing species count is not species absence, and an inaccessible social feed is not an empty feed.

### 3.3 Multi-rate time and cross-scale coupling

A person planning a daily activity, a catchment water budget, a forest population model and a climate model do not naturally share one timestep. Give each module an explicit clock, then define when outputs are exchanged and how they are aggregated.

Every cross-scale link must identify:
- source and target variable;
- aggregation or downscaling method;
- units and spatial support;
- time window and lag;
- uncertainty propagated across the bridge;
- whether the relation is empirical, mathematical, assumed or merely analogous.

Do not assume that a relation that works at cell scale automatically holds at watershed, biome, national or planetary scale.

## 4. Personal future model — useful, private and user-directed

### 4.1 Purpose

A personal planning module can help the person organize goals, available resources, interests, skills, constraints, learning opportunities and reversible next actions. It should reduce cognitive load and make options easier to compare—not decide a person's worth, identity or future.

The public repository may define a generic interface. It must not store this user's private profile, personal timeline, health information, legal information, family details, contact records or other sensitive material.

### 4.2 Candidate private objects

These are proposed local-only object types, not implemented software:

- `PersonalGoal`: user-authored goal, priority, desired horizon and review date.
- `Capability`: self-described skill, interest or resource; evidence/source is optional and user-controlled.
- `Constraint`: time, money, access, energy or other practical limit, with an explicit unknown state.
- `Opportunity`: a user-selected option with source, cost, prerequisites and reversibility.
- `Reflection`: optional self-report over a time window; not a diagnosis and not an AI-inferred mental state.
- `PlanOption`: candidate action, expected benefits, effort, risks, uncertainty and alternatives.
- `ConsentRecord`: what data may be used, for what purpose, by which tool/provider, and until when.

### 4.3 Privacy and autonomy rules

1. Private data stays in a user-controlled local store by default; no personal values are committed to GitHub.
2. No health, legal, relationship or third-party data is sent to another model unless the user selects the specific content and confirms the destination and purpose.
3. The user can inspect, correct, export and delete local planning data.
4. Only user-selected goals and self-reports are used; no hidden personality scoring or speculative inference.
5. Every plan is optional, reversible where possible, and open to rejection or revision.
6. Rest and no action are valid options. No streak penalty, coercive reward loop or “life score”.
7. This is a planning / reflection aid, not a medical, legal, psychological or financial decision authority.

A personal model may be connected conceptually to the other domains—e.g. compare a person's chosen learning goal with available time—but personal records must not leak into public social or ecological datasets.

## 5. Earth system model — from regional observations to coupled planetary science

### 5.1 Earth as a set of coupled components

Use a modular Earth-system decomposition:

- **Atmosphere:** energy balance, circulation, water vapour, clouds, aerosols and chemical composition.
- **Ocean and freshwater:** circulation, heat storage, salinity, dissolved gases, rivers and lakes.
- **Cryosphere:** snow, glaciers, ice sheets, sea ice and frozen ground.
- **Land and soils:** land cover, surface energy, soil moisture, groundwater, runoff, carbon and nutrients.
- **Biosphere:** terrestrial, freshwater and marine organisms, food webs, biogeochemical exchange and habitat change.
- **Human systems:** land use, agriculture, urban areas, energy, infrastructure, extraction, governance and adaptation.

Large professional Earth System Models couple several of these components and biogeochemical processes. NASA GISS ModelE describes coupled atmosphere-ocean configurations with chemistry, aerosols and carbon-cycle tracers; NOAA GFDL ESM4 describes atmosphere, ocean, sea ice, land vegetation, microbes and interactive biogeochemistry. These are architecture references, not engines Matrixgame should attempt to reproduce immediately.

### 5.2 Local pilot: South Hesse / Darmstadt region

The existing Planet Earth roadmap already designates Darmstadt and South Hesse as a learning and observation region. The first Earth model should begin with a small local water budget, not an uncalibrated global digital twin.

Useful publicly documented regional data routes include:

- **HLNUG rainfall:** the Hessian agency describes its precipitation network and WISKI-Web downloads. The page currently describes 69 state precipitation stations, 58 of them with telemetry; the exact station and temporal coverage must be checked before selecting a series.
- **HLNUG hydrology:** WISKI-Web exposes downloadable station data for water level, discharge and precipitation; the agency also publishes WMS/WFS geoservices for groundwater, surface waters, protected areas and flood-risk features.
- **DWD Climate Data Center:** station and gridded observations, station metadata and versioned recent / historical files. Recent files may not yet have completed the same quality control as historical archives; station relocations and metadata matter.
- **Copernicus Data Space / Land Monitoring Service:** the current STAC catalogue endpoint is `https://stac.dataspace.copernicus.eu/v1/` (STAC 1.1.0); OData remains complementary, and openEO / Sentinel Hub provide processing APIs. The earlier `https://catalogue.dataspace.copernicus.eu/stac` endpoint was deprecated from 17 November 2025. Current STAC collection coverage is still limited / expanding, so inspect actual collection and asset availability before building an adapter. CLMS includes land-cover, vegetation, water-cycle and surface-energy products.
- **NASA / NOAA Earth-system products:** useful for global context and model-comparison research, not a substitute for local station observations.

Recommended first data experiment:
1. Select one rainfall station and one explicit time window.
2. Save station ID, coordinates, units, sampling frequency, quality status, file URL, retrieval date and checksum.
3. Inspect missing values, duplicate timestamps, station changes and measurement conventions.
4. Use this measured precipitation series as forcing for the existing / planned local water-budget model.
5. Compare model storage and runoff only against observations that actually measure those quantities, with compatible space/time support.
6. Keep the synthetic baseline separate from the measured-data run.


#### 5.2.1 First public observation pilot — DWD daily station Darmstadt (ID 00917)

The DWD Climate Data Center time-series overview identifies station **917 — Darmstadt, Hesse** for the daily precipitation parameter series `RSK`, with a listed coverage from **1 August 1995 to 20 August 2026** in the overview accessed during this research pass. This is a station series, not a city-wide spatial average and not a complete description of the South Hesse water system.

Useful official files and metadata:
- Historical, quality-checked package: [`tageswerte_KL_00917_19950801_20251231_hist.zip`](https://opendata.dwd.de/climate_environment/CDC/observations_germany/climate/daily/kl/historical/tageswerte_KL_00917_19950801_20251231_hist.zip).
- Recent, continuously updated package: [`tageswerte_KL_00917_akt.zip`](https://opendata.dwd.de/climate_environment/CDC/observations_germany/climate/daily/kl/recent/tageswerte_KL_00917_akt.zip). Directory timestamps are only package-maintenance metadata and do not, by themselves, establish the most recent valid observation date.
- [DWD daily climate dataset description (German, v24.3)](https://opendata.dwd.de/climate_environment/CDC/observations_germany/climate/daily/kl/BESCHREIBUNG_obsgermany-climate-daily-kl_de.pdf) and [English format description](https://opendata.dwd.de/climate_environment/CDC/observations_germany/climate/daily/kl/DESCRIPTION_obsgermany-climate-daily-kl_en.pdf).
- [DWD daily precipitation time-series overview for stations with at least 30 years](https://opendata.dwd.de/climate_environment/CDC/observations_germany/climate/daily/kl/timeseries_overview/ZeitReihen_klima_tag_GE_30Jahre_RSK.html).
- [DWD Open Data terms](https://www.dwd.de/EN/service/copyright/copyright_node.html) — DWD Open Data are published under CC BY 4.0; retain attribution and dataset citation.

The daily `kl` station CSV contract lists:
- `STATIONS_ID`: station identifier;
- `MESS_DATUM`: reference date in `YYYYMMDD` (retain as a date label; do not silently assume a midnight-to-midnight accumulation window);
- `QN_3`: quality level for the wind columns;
- `QN_4`: quality level for subsequent precipitation / sunshine / snow columns;
- `RSK`: daily precipitation height in **mm** in this daily `kl` product;
- `RSKF`: precipitation-form code.

Use the units declared for the selected daily `kl` product. Do not copy a scale factor from a different legacy/subdaily DWD standard-format table. The DWD station metadata and product description must be checked for reference-time conventions, station moves and instrument changes before interpreting daily totals across the whole record.

The documented file dialect uses semicolon delimiters and a header. The DWD table places `9990.0` in the numeric-format column; this notation alone does **not** establish it as the missing-value sentinel. The exact missing-value code for `RSK` must be confirmed from the matching historical/recent dataset documentation and actual file payload before parsing. Preserve raw value, parsed value, `QN_4`, `RSKF`, source filename and row identity. Never silently convert a missing marker to 0 mm; zero precipitation is a valid observation and must remain distinct.

Quality handling is essential. The DWD describes quality levels including formal checks, individually defined checks, automated quality control/correction and fully completed correction (QN=10); historical and current records may have different quality states. Keep `historical/` and `recent/` as distinct source versions and do not silently concatenate them as equally finalized data. The station metadata package must also be inspected for coordinates, elevation, operator, relocation periods, instruments and reference-time changes before any geospatial or microclimate interpretation.

**Status of this research pass:** the public DWD directory listings, station time-series overview, dataset description, variable/unit fields and quality-level definitions were inspected. The ZIP payloads themselves could not be retrieved into this environment, so no daily values, missing-value counts, annual totals, trends or model forcings have been calculated or committed. This is a source-selection decision, not an imported observation dataset.

#### 5.2.2 Cross-checks and synthetic-data boundary

- **HLNUG WISKI-Web** is a useful regional second source. Its public interface describes downloadable station observations for water level, discharge and precipitation, including hourly/daily precipitation sums. Treat it as a documented download workflow unless a stable machine-readable endpoint is separately confirmed. Save the selected station metadata and exact export file.
- **HLNUG NiedSim** can generate statistically realistic 5-minute rainfall time series for points in its supported region, but these are synthetic series with rainfall statistics designed to resemble observed patterns; they are not the historical rainfall record at the selected point. A service fee may apply. If used later, label it `SYNTHETIC_SCENARIO`, never `OBSERVED`.
- For a first reproducible pilot, prefer the DWD historical station series for baseline observations, then compare with a relevant HLNUG station/export where temporal coverage and measurement conventions are compatible. The recent DWD file may be added as a separately versioned update after quality review.

#### 5.2.3 Dataset contract and first mapping

Reuse the Dataset Package contract already proposed in [PR #195](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/pull/195), tracked by [Issue #200 — real-world data adapters](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/issues/200). Do not create a new dataset schema for the DWD pilot.

Proposed source-to-observation mapping:
- `datasetId`: `dwd.cdc.daily.kl.station.00917`;
- `sourceVariableCode`: `RSK`;
- `variableId`: a versioned Matrixgame identifier such as `earth.precipitation.daily_total`;
- `value`: the parsed daily precipitation amount, in mm, or null when the source reports its missing marker;
- `period`: the DWD reference date and daily frequency;
- `geography`: station 00917, with coordinate reference / boundary fields filled only after station metadata is fetched and verified;
- `qualityFlags`: include source quality code, historic/recent status, parsed/missing status and any exclusions;
- `source`: exact DWD file URL, source dataset ID/version, citation and CC BY 4.0 attribution;
- `snapshot`: retrieved timestamp, raw-file SHA-256 and parser version.

The first adapter acceptance checks should reject duplicate dates, wrong station IDs, non-numeric or out-of-range values, unknown quality codes, absent units, missing station metadata and invalid file hashes. Only after the source-specific missing-value code has been confirmed should it be parsed to explicit null; retain zero precipitation as a valid zero, and record the parsing rule and any quality filtering in a TransformationRecord. The model input should be built only from an explicitly selected quality policy.

**Priority rule:** Issue #200 and PR #195 define the existing general data-ingestion contract and dependency on Issue #194. This DWD environmental series is an additional pilot candidate after that chain is ready; it does not replace the already proposed World Bank API v2 pilot or connect live data directly to simulation state ahead of the canonical adapter.


### 5.3 Earth-system data standards and adapters

Prefer existing community interfaces rather than custom format parsing:

- **STAC** for discoverable spatiotemporal assets and their metadata.
- **OGC WMS/WFS** for map and feature services where the provider exposes them.
- **openEO / provider processing APIs** for server-side Earth-observation processing when appropriate.
- **CSV / JSON / NetCDF / GeoTIFF** only with an explicit product specification, coordinate reference, units and metadata.
- **Dataset hash + product/version metadata** in the RunManifest so the same model can be replayed against the same source revision.

An adapter should describe access and normalization; it should not silently turn a satellite-derived index into a direct ground measurement.

## 6. Biosphere model — organisms, ecology and material cycles

### 6.1 Domain structure

The biosphere layer should distinguish at least:

- `HabitatPatch`: area, land/water class, conditions, seasonality and spatial neighbours.
- `PopulationState`: taxon or functional group, abundance, biomass, age/stage structure and observation method.
- `OrganismTraits`: temperature/moisture/nutrient ranges, functional role, reproduction and dispersal parameters, with sources and uncertainty.
- `Interaction`: competition, predation, herbivory, pollination, parasitism, mutualism and decomposition.
- `ResourcePool`: water, carbon, nitrogen, phosphorus, minerals and usable energy, each with a unit and a system boundary.
- `Disturbance`: drought, flood, heat, fire, disease, land-use change or other explicitly modeled event.
- `BiodiversityIndicator`: defined metric, sampling design, taxa, spatial resolution, coverage and limitations.

The existing replicator step in `matrixgame_science/biology.py` is a population-share toy model. It is a useful mathematical primitive, not an ecosystem model. PR #240 is a separate educational biosphere draft, not yet a validated ecological model. The intended path is to connect existing components through adapters after their limitations and persistence contracts are reviewed—not to create a third biosphere engine.

### 6.2 Coupling to substance cycles

Start with water; then add one biogeochemical budget at a time:
1. Water: precipitation, interception, infiltration, soil storage, evapotranspiration, runoff, recharge and withdrawals.
2. Carbon: atmosphere, biomass, soil organic matter, aquatic pools and documented fluxes.
3. Nitrogen: organic / mineral / dissolved species and fixation, uptake, mineralization, nitrification, denitrification and transport.
4. Phosphorus: weathering, soil pools, uptake, decomposition, runoff and sedimentation.
5. Oxygen / sulfur and molecular hydrogen only when the relevant chemical species and redox reactions are defined well enough to balance.

For a closed material boundary, internal transfers must cancel and conserved elements must balance within a declared tolerance. Energy is tracked separately from elemental mass. Do not infer “ecosystem health” from biomass, greenness, oxygen, carbon uptake or one biodiversity index alone.

### 6.3 Biodiversity evidence

GEO BON's Essential Biodiversity Variables (EBVs) provide a useful reference for standardized measurements across genes, species, traits, communities and ecosystems; their six broad classes include genetic composition, species populations, species traits, community composition, ecosystem structure and ecosystem function. GBIF provides occurrence-data APIs and downloadable occurrence records. An occurrence record is evidence of a reported observation, not automatically a population-abundance estimate; absence of a GBIF record is not proof of species absence. Check spatial/temporal coverage, taxonomic quality, sampling bias, sensitive-location policy and dataset terms.

## 7. Collective intelligence, decision-making and the “collective consciousness” concept

### 7.1 Operational definition

For empirical and computational research, model **collective intelligence** as the task-specific ability of a group of human and/or artificial contributors to pool information, detect errors, compare options, coordinate work and produce reproducible outcomes.

The phrase **collective consciousness** may remain as a creative or philosophical project metaphor. It is not currently a single standardized scientific variable that this software can directly measure. Do not represent a group as one literal mind or claim that a model has measured shared consciousness.

The existing Matrixgame Commons experiment is a valuable starting point: agents make decisions about a shared regenerative resource, with results compared over seeds. The existing 200-seed arena includes useful counterexamples: a mixed population of N-Max-Max and Greedy agents did not behave like a purely cooperative population, and one welfare comparison found simple Reciprocity ahead of N-Max-Max. These are findings **only within the current model, payoff rules, and parameters**. They motivate new hypotheses about incentives, sanctions, reputation, communication, strategic adaptation and robustness; they do not prove how real people or societies behave.

The already proposed [Multiscale Collective Cognition and Format Stack](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/blob/docs/resilience-defense-compiler-loop-2026-12-06/docs/MULTISCALE_COLLECTIVE_COGNITION_AND_FORMAT_STACK_2026-12-06.md), included in open draft PR #195, supplies a useful six-level map: individual, dyad/group, organisation/community, region/society, planetary and interplanetary. It defines independently runnable modules and optional independent, one-way, bidirectional or scenario-comparison coupling. Preserve many-to-many group membership; declare what is aggregated and what information is lost. Macro-level influence must be explicit resources, constraints or policies, not hidden control of individuals.

For the next collective experiment, compare:
1. independent private judgments with no communication;
2. one-way evidence sharing before decisions;
3. structured group review with a critic and minority report;
4. post-decision feedback / reputation or rule adaptation.

Use the same tasks, initial conditions, resource constraints and seed schedule; record accuracy or task performance, calibration, error correction, distribution of benefits, cooperation, dissent preservation, communication cost and failure modes. Keep a baseline, report distributions across seeds and preserve inconclusive results. Do not select a winning collective rule from one aggregate score.

### 7.2 Proposed decision-cycle contract

~~~text
QUESTION / OBJECTIVE
       |
       v
INDEPENDENT OBSERVATIONS AND PROPOSALS
       |
       v
SOURCE AND CLAIM CHECK
       |
       v
DIVERSE REVIEW ROLES
       |
       v
OPTION GENERATION + TRADE-OFFS
       |
       v
DELIBERATION / CHALLENGE / MINORITY REPORT
       |
       v
DECISION TRACE + HUMAN AUTHORITY
       |
       v
ACTION (SANDBOX FIRST)
       |
       v
OUTCOME, SIDE EFFECTS, LEARNING AND REVISION
~~~

Core records to reuse or extend:
- `Observation`, `EvidenceRecord`, `Claim`, `Proposal`, `DecisionTrace`, `AgentContribution`, `Action`, `OutcomeRecord`.
- Preserve source diversity, independent first-pass judgments, critical review, dissent, abstention and unresolved uncertainty.
- Weight an expert contribution only when expertise is relevant and the claimed performance is calibrated on an appropriate task. Otherwise keep perspectives separate and expose assumptions.
- Distinguish consensus-required decisions from combined / parallel decisions where independent outputs can be aggregated.
- Record whether multiple language models share the same source, model family or prompt; repeated agreement is not necessarily independent corroboration.

### 7.3 Human governance and collective resource management

Useful research anchors:
- Collective-intelligence reviews emphasize heterogeneous information, appropriate aggregation and division of cognitive labor; they distinguish consensus from combined decisions.
- Meta-analytic work on group task performance finds group collaboration process is important, while skills and group composition also matter. This does not mean one demographic or one team composition guarantees good outcomes.
- OECD deliberative-process guidance emphasizes clear tasks, representative inclusion, access to relevant evidence, careful listening, time for deliberation, privacy and visible follow-up.
- Ostrom's work on long-lived commons institutions motivates local adaptation, user participation in rule-making, monitoring, conflict resolution and nested governance.

These should be translated into testable process design—not universal fixed rules. A water-catchment community, an online research team and a simulated game population have different rights, institutions and ecological boundaries.

### 7.4 Metrics: a dashboard, not one consciousness score

Possible operational indicators include:
- task performance on held-out tasks;
- factual claim error rate and source traceability;
- calibration of probabilistic forecasts;
- diversity of useful information and independence of evidence;
- participation distribution and accessibility;
- rate of detected/corrected errors;
- quality of minority reports and unresolved-issue tracking;
- decision robustness across scenarios and seeds;
- ecological / resource outcomes and distributional trade-offs;
- process integrity, privacy and autonomy.

Do not optimize the dashboard as one weighted scalar by default. Keep hard safety/ecological floors and use Pareto comparisons to show non-dominated alternatives; final value judgments remain human-governed.

## 8. Multi-model and open-source research coordination

Use PR #243 as the starting provider adapter after review. Use the existing Research Inbox to capture deliberate source choices. Do not scrape private feeds or attempt to synchronize every open social-media account.

Every model contribution should identify provider/model/version where available, prompt/template version, source IDs, timestamp, content-access status, claims, references, uncertainty and review outcome. Model outputs remain untrusted input. Generated code is not executed and external posts are not published automatically.

Open public contributions may be linked across repositories through CIN/ResearchSignal records. The network cannot assume every model shares memory, context, identity, capability or permissions.

## 9. Validation and quality gates

A model moves from draft to a stronger status only when the corresponding tests and evidence exist.

| Gate | Questions / checks |
|---|---|
| Provenance | Can every input, parameter, claim and dataset version be traced? |
| Dimensional correctness | Are units compatible and transformations explicit? |
| Conservation / invariants | Do water, carbon, nitrogen, phosphorus, mass, momentum or energy ledgers close where the model says they should? |
| Deterministic replay | Does the same seed / input / code version reproduce the expected result? |
| Reference comparison | Is there an analytical, published or measured reference with compatible scope? |
| Sensitivity / uncertainty | Which assumptions dominate the result, and how does uncertainty propagate? |
| Cross-scale validity | Does aggregation/downscaling preserve the meaning and relevant uncertainty? |
| Decision quality | Are options, dissent, limitations and value trade-offs visible? |
| Privacy / permissions | Are personal records, credentials, protected species locations and third-party data excluded or properly authorized? |
| Independent review | Can another contributor reproduce or challenge the result? |

A model can pass its software tests while still being ecologically invalid. A formal proof can validate a mathematical statement without proving that the chosen physical assumptions describe Earth. These statuses must remain separate.

## 10. Phased execution plan

This follows the existing repository priority order. Phases 1–3 are not started until the current P0/P1 stack is appropriately reviewed and integrated.

| Phase | Deliverable | Reuse | Acceptance gate |
|---|---|---|---|
| **0 — Foundation** | Resolve review / ancestry / manual validation of #168 → #174 → #175 → #177. | Axis Mapping, Causal State Engine, Graph Adapter, Canvas. | Topological review, CI and manual Canvas checks; human merge approval. |
| **1 — Existing primitives inventory** | Re-run Python package tests and demos; map each primitive to a domain contract. | `matrixgame_science/`, LUMINI, existing test suite. | Record exact test outputs, versions, uncovered gaps; no duplicate implementation. |
| **2 — Regional observation package** | Retrieve the DWD station 00917 historical package and station metadata; normalize and validate a point time series without yet claiming a Gaia spatial run. | Issue #200 / PR #195 Dataset Package contract after Issue #194; Issue #15 / #135; DWD CDC and optional HLNUG WISKI cross-check. | Raw bytes, checksum, station history, license, time convention, quality and missing-value rules captured; parser tests and dataset package validation pass; no missing data silently filled. |
| **3 — External-forcing vertical slice** | Add an explicit daily-rainfall input to a bounded point-scale soil-water model, then connect a documented forcing API to the existing Gaia model. Preserve the current synthetic Gaia baseline. | Existing Gaia Commons PR #244, Issue #135, Dataset Package contract, WorldSnapshot / RunManifest. | Current code's synthetic rainfall generation is replaced only when an external forcing mode is explicitly selected; point-station forcing is never presented as a spatially observed grid. A single station may be tested as a uniform sensitivity scenario, but spatial simulation requires multiple stations or an appropriate gridded product and a validated mapping method. Water/carbon residuals and provenance tests pass; empirical and field validation remain separate. |
| **4 — Earth components** | Add surface energy / land cover / evapotranspiration and then further Earth subsystems only as needed. | Copernicus, NASA/NOAA references, local observation adapter. | Each component validated before coupling; explicit multi-rate exchange. |
| **5 — Collective decision lab** | Compare deliberation procedures in the existing Commons / Matrixgame Core setting. | `matrixgame-core`, `matrixgame_science/collective.py`, CIN, OECD/Ostrom principles. | Baselines, independent proposals, review/dissent, multiple seeds and outcome metrics. |
| **6 — Personal private planner** | Optional local-only profile and user-directed plan comparison. | Existing learning quests and generic cross-disciplinary contracts. | No personal data in GitHub; inspect/correct/delete; explicit consent; no clinical claims. |
| **7 — Materials and collisions** | One sourced material record and one bounded impact model. | PR #276 materials note, legacy PhysicsEngine audit, dimensional algebra. | Momentum/energy ledger, property conditions and independent tests. |
| **8 — Coupled scenario studio** | Explore regional/ecological/collective scenarios with multiple horizons. | Existing engines, RunManifest, WorldSnapshot, read-only Canvas. | Independent modules remain validated; coupled model exposes uncertainty and interactions. |

### First executable vertical slice after the foundation

A small but genuinely useful first integration is:

**Measured rainfall → local water budget → soil-water state → one plant/functional-group response → reproducible event trace → read-only Canvas.**

This slice joins Earth observations and a biosphere response without claiming to model the complete Earth or all of life. It supplies the common pattern to extend later to carbon/nitrogen/phosphorus, habitat/biodiversity, human resource choices and collective governance.

## 11. Research sources checked on 20 December 2026

### Earth-system architecture and data

- NASA GISS, [GISS Earth System Model: ModelE](https://www.giss.nasa.gov/tools/modelE/).
- NOAA GFDL, [Earth System Models](https://www.gfdl.noaa.gov/earth-system-models/).
- Copernicus Data Space, [APIs](https://documentation.dataspace.copernicus.eu/APIs.html), [CLMS product access and scope](https://documentation.dataspace.copernicus.eu/Data/CopernicusServices/CLMS.html).
- HLNUG, [Precipitation network and data access](https://www.hlnug.de/themen/wasser/niederschlag), [WISKI-Web](https://www.hlnug.de/themen/wasser/wasserstands-und-durchflusswerte-pegel/wiski-web), [geospatial services](https://www.hlnug.de/themen/geografische-informationssysteme/geodienste).
- DWD Climate Data Center, [daily station dataset description](https://opendata.dwd.de/climate_environment/CDC/observations_germany/climate/daily/kl/BESCHREIBUNG_obsgermany-climate-daily-kl_de.pdf), [daily station format and quality-code description](https://opendata.dwd.de/climate_environment/CDC/observations_germany/climate/daily/kl/DESCRIPTION_obsgermany-climate-daily-kl_en.pdf), [Darmstadt precipitation series overview for station 917](https://opendata.dwd.de/climate_environment/CDC/observations_germany/climate/daily/kl/timeseries_overview/ZeitReihen_klima_tag_GE_30Jahre_RSK.html), and [OpenData terms / CC BY 4.0](https://www.dwd.de/EN/service/copyright/copyright_node.html). Historical and recent packages are separately versioned; only historical files are described as completed quality-control records.
- GEO BON, [Essential Biodiversity Variables](https://geobon.org/ebvs/what-are-ebvs/).
- GBIF, [API reference](https://techdocs.gbif.org/en/openapi/) and [occurrence download formats](https://techdocs.gbif.org/en/data-use/download-formats).
- IPBES, [What is an IPBES assessment?](https://www.ipbes.net/assessment-guide_what-is-an-ipbes-assessment).

### Collective intelligence and governance

- Kameda, Toyokawa & Tindale (2022), [Information aggregation and collective intelligence beyond the wisdom of crowds](https://www.nature.com/articles/s44159-022-00054-y).
- Woolley, Aggarwal & Malone (2015), [Collective Intelligence and Group Performance](https://journals.sagepub.com/doi/10.1177/0963721415599543).
- [Quantifying collective intelligence in human groups](https://pmc.ncbi.nlm.nih.gov/articles/PMC8166150/) (2021).
- OECD (2020), [Good practice principles for deliberative processes](https://www.oecd.org/en/publications/innovative-citizen-participation-and-new-democratic-institutions_339306da-en/full-report/component-9.html).
- Elinor Ostrom, [Nobel Prize Lecture](https://www.nobelprize.org/uploads/2018/06/ostrom_lecture.pdf).

### Repository architecture

- [Development Orchestration & Continuity](DEVELOPMENT_ORCHESTRATION_AND_CONTINUITY.md)
- [Cross-disciplinary Model Architecture](MATRIXGAME_CROSS_DISCIPLINARY_MODEL_ARCHITECTURE.md)
- [Integrated Earth × Neurogame × Social Intelligence Roadmap](roadmaps/INTEGRATED_EARTH_NEUROGAME_SOCIAL_INTELLIGENCE_ROADMAP.md)
- [Matter, Biosphere, Materials and Multi-Model Research Bridge](MATTER_BIOSPHERE_MATERIALS_AND_MULTIMODEL_RESEARCH_BRIDGE_2026-12-20.md)
- [LUMINI Formula Compiler MVP](LUMINI_FORMULA_COMPILER_MVP_2026-11-23.md)

---

**Preservation and priority note:** This is an additive architecture plan. It does not publish private personal information, alter the historical formula corpus, create a second engine, connect private social accounts, merge a draft PR, or claim a validated planetary digital twin.
