# Matrixgame — Real-world data adapters and evidence contract

**Date:** 2026-12-06  
**Status:** PROPOSED / RESEARCH AND IMPLEMENTATION PLAN  
**Scope:** Historical, geographic, environmental, population-health, psychological-research and gamification data.

## 1. Goal

Make Matrixgame scenarios capable of using real-world observations without confusing data with model assumptions or game variables.

The core rule is:

> A source dataset is not a simulation model, a model is not a forecast, and a forecast is not an observed fact.

Every imported dataset must be traceable to its publisher, version or retrieval snapshot, licence, time period, geographic scope, variable definitions, units, uncertainty and permitted use. Adapters normalize data into a common observation contract but preserve source-specific metadata.

This is a data-ingestion architecture proposal. No live API connector or historical/medical/psychological dataset has been implemented by this document.

## 2. Data domains and preferred first sources

### A. Historical and socio-economic time series

**World Bank Indicators API v2**
- The World Bank documents access to nearly 16,000 time-series indicators across 45+ databases; many series extend over 50 years.
- API v2 is the supported API; API keys are no longer required according to the current documentation.
- Good first pilot: a single country and indicator with an exact query, observation period, units, missing-value handling and retrieval snapshot.

**Eurostat SDMX 3.0**
- Offers dataset discovery, structures and filtered or full data retrieval.
- Supports SDMX-ML, SDMX-CSV, JSON-stat and TSV.
- Important reproducibility limitation: the current statistical database exposes the latest version of each observation; an earlier observation value may no longer be retrievable after an update. Matrixgame must keep its own dated source snapshot and checksum when a run needs reproducibility.

**Maddison Project Database 2023**
- A historical research dataset with GDP-per-capita and population estimates for 169 countries and aggregate regions from year 1 through 2022.
- It is valuable for long-run historical scenarios, but remains a research estimate with source-specific methods and comparability limits. Keep the release and requested citation attached to every use.

### B. Geographic and environmental data

**GISCO / Eurostat geographic data**
- Provides country, NUTS, LAU and other European geographic reference layers.
- Available formats include GeoJSON, TopoJSON, Shapefile and GeoPackage, with multiple scales and projections.
- Boundaries have versions. A region code must be paired with its boundary vintage; never assume that a modern boundary perfectly represents an older historical unit.

**Copernicus Data Space Ecosystem**
- Provides discovery and processing interfaces for Earth-observation data, including STAC, OData, openEO and Sentinel Hub APIs.
- The current STAC catalogue documents STAC 1.1.0 at `https://stac.dataspace.copernicus.eu/v1/`.
- Satellite products are not automatically ground truth. Record acquisition time, sensor/product level, cloud or quality flags, processing method, spatial resolution and coordinate reference system.

**Spatial formats and interfaces**
- Use GeoJSON for suitable vector features and OGC API Features for standardized feature access.
- Use STAC for discoverable spatiotemporal assets such as satellite products.
- Use NetCDF with documented CF metadata conventions for appropriate gridded climate and Earth-system data.
- Coordinate reference systems, axis order, resolution, geometry validity and reprojection must be explicit.

### C. Population health and health-system indicators

**WHO Global Health Observatory**
- Provides a large set of country-level health indicators and an OData API.
- WHO explains that some values are WHO estimates using indicator-specific methods and may differ from national official estimates; datasets can be revised as newer information or methods become available.
- Every indicator therefore needs its own definition, reference population, estimate type, methodology, source date and uncertainty notes.

**OECD Data Explorer**
- Provides programmatic access through an API based on SDMX.
- Health datasets include indicators such as mortality, life expectancy, perceived health, disease incidence and other population-level measures.
- Prefer aggregate, population-level series for the first health-related scenarios. Do not treat them as individual clinical observations.

### D. Psychology and neuroscience research

**OpenNeuro / BIDS**
- OpenNeuro hosts biomedical and psychological research neuroimaging data organized according to the Brain Imaging Data Structure (BIDS).
- Its policies require dataset owners to have the rights and relevant ethics permissions to share data, and prohibit privacy, copyright or confidentiality violations.
- This is a specialist research-data route, not a general-purpose clinical database and not permission to import identifiable personal health records into Matrixgame.

For the first psychology-related work, prefer:
1. published aggregate findings and clearly defined population-level survey indicators;
2. synthetic data for UI and algorithm tests;
3. eligible public research datasets only after checking dataset-specific consent, ethics, licence, access conditions and documentation.

No individual diagnosis, treatment choice, medication decision or personal mental-health prediction is a project feature.

### E. Gamification and interaction data

There is no assumption that one external universal gamification dataset exists or is scientifically interchangeable across games.

Start with synthetic event logs generated by Matrixgame itself:
- quest offered, accepted, skipped or paused;
- action selected and validated;
- test attempted and passed;
- knowledge item corrected or sourced;
- collaboration event and voluntary contribution;
- self-reported feedback, separately labelled from objective task results.

Real player telemetry is a separate, opt-in domain. Collect the minimum necessary, document purpose and retention, allow withdrawal, avoid public exposure of individual histories, and never infer health, personality or human worth from XP, engagement time, streaks or game outcomes.

## 3. Shared data contract

Use a versioned JSON Schema for the canonical interchange contract. The first implementation may have language-specific data classes in Python and Java, but both must pass the same contract tests.

### DatasetManifest

Required conceptual fields:

- `schemaVersion`, `datasetId`, `datasetVersion`, `title`;
- `publisher`, `sourceUri`, `retrievedAt`, `snapshotHash`;
- `citation`, `licence`, `termsUri`, `permittedUses`;
- `domain`, `methodology`, `knownLimitations`;
- `temporalCoverage`, `spatialCoverage`, `spatialReference`;
- `variableDefinitions`, `updateCadence`, `revisionPolicy`;
- `privacyClass`, `accessConditions`, `qualityFlags`.

### Observation

A normalized observation should preserve:

- stable `observationId` and `datasetId`;
- source variable and mapped Matrixgame variable IDs;
- typed value, unit, scale and denominator where relevant;
- reference period, start/end timestamps and calendar convention;
- spatial-unit ID plus boundary version or explicit geometry reference;
- population scope and permitted stratification dimensions;
- sample size, standard error or interval where available;
- estimate type, source-record ID, missingness and quality flags;
- evidence status: observed data, derived statistic, model output or hypothesis.

Do not turn suppressed, missing or non-comparable data into zero. Distinguish zero, not reported, not applicable, suppressed and unknown.

### TransformationRecord

Every data transformation records:
- input dataset IDs, versions and snapshot hashes;
- transformation name, code version and parameters;
- unit conversions and spatial/temporal aggregation rules;
- rows excluded, missing-value treatment and quality filters;
- output hash, timestamp and responsible pipeline version.

A run must be reproducible from its scenario version, data snapshot hashes, model versions, parameters and random-seed policy.

## 4. Privacy and data-use classes

Suggested initial classes:

- **PUBLIC_AGGREGATE:** public statistical or geographic data with a verified licence and citation.
- **PUBLIC_RESEARCH:** public research data with explicit dataset-level terms, ethical and privacy checks.
- **RESTRICTED_RESEARCH:** data requiring approval or controlled access; not imported into public repository workflows.
- **PRIVATE_PERSONAL:** personal or health-related data; excluded from public repositories, public logs and default model context.

For health and psychological research, keep direct identifiers and sensitive individual-level records out of GitHub. Do not use a public game log as a substitute for clinical evidence. The data contract is not legal advice; every dataset's access terms and applicable governance must be checked before use.

## 5. Adapter architecture

Each provider is an isolated adapter implementing a common lifecycle:

1. **Discover:** enumerate datasets, variables, geographic/time coverage, licences and access rules.
2. **Fetch:** request only the required fields and periods; respect provider quotas and terms.
3. **Snapshot:** store an authorized local/cache copy or a reproducible source reference; calculate a content hash.
4. **Normalize:** map source-specific records to DatasetManifest and Observation.
5. **Validate:** check types, units, periods, geometry, duplicates, missingness, quality flags and privacy class.
6. **Bind:** map validated observations to a model parameter through a documented, versioned binding rule.
7. **Replay:** run with pinned source snapshots and the declared engine/scenario versions.

Adapters must not write directly to live GameWorld state. Only a validated import command and approved scenario resolver may apply data to a simulation.

Suggested future adapters, not yet implemented:
- `WorldBankIndicatorsAdapter`
- `EurostatSdmxAdapter`
- `MaddisonDatasetAdapter`
- `GiscoBoundaryAdapter`
- `CopernicusStacAdapter`
- `WhoGhoAdapter`
- `OecdSdmxAdapter`
- `OpenNeuroBidsMetadataAdapter`
- `MatrixgameOptInEventAdapter`

## 6. From observed data to simulation and forecast

Keep five layers separate:

1. **Observation:** what the source reports, with scope, date, method and uncertainty.
2. **Derived measure:** a transparent transformation, aggregation or unit conversion.
3. **Model parameter:** an estimate or calibration value used by a defined model.
4. **Scenario assumption:** an intervention or condition chosen for a simulation.
5. **Forecast output:** conditional model results for a stated horizon and assumption set.

Forecast quality requires more than a plausible chart. Use time-aware holdout periods or rolling-origin hindcasts, compare with simple baselines, report errors and uncertainty intervals, inspect systematic bias, and record where the model fails. Use multiple seeds for stochastic systems and sensitivity analyses for uncertain inputs.

Historical fit is not proof of causal structure. Observational psychology and health indicators may contain confounding, changing definitions, sampling bias and ecological fallacy. A country-level relationship does not establish an individual-level relationship.

## 7. Cross-domain joins and model safeguards

- Match time periods explicitly: daily, monthly, annual and irregular survey waves are not interchangeable.
- Match spatial units explicitly: country, NUTS region, LAU, grid cell and point observations require defined aggregation or overlays.
- Never combine indicators solely because their labels sound similar. Compare definitions, denominators, population, collection method, units and revision history.
- Any unit conversion must be explicit and tested; dimensionally incompatible variables cannot be silently joined.
- Preserve uncertainty and source disagreement. Multiple datasets do not automatically represent independent evidence.
- Keep gamification scores separate from objective social, medical or psychological outcomes.

## 8. First implementation sequence

The data pipeline is downstream of the current scenario contract and action-resolver work. Recommended order:

**Stage 0 — finish the current runtime foundation**
- Scenario IR import/export and editor;
- validated adapter to the canonical Universal Grid Lab action resolver;
- deterministic replay and run manifest.

**Stage 1 — one low-risk public time-series pilot**
- Add a DatasetManifest and Observation schema.
- Import one World Bank API v2 indicator for one country and a defined period.
- Snapshot the raw response, metadata and hash.
- Normalize and validate units, time periods and missing-value states.
- Run a baseline/hindcast and document all limitations.

**Stage 2 — historical and spatial context**
- Add the Maddison Project Database 2023 as a separately versioned historical dataset.
- Add a compatible GISCO or Natural Earth spatial layer only with explicit boundary vintage and geography-code mapping.
- Test historical geography limitations before drawing maps or asserting regional comparability.

**Stage 3 — health and psychology**
- Add WHO/OECD aggregate indicator adapters first.
- Add research dataset metadata support for eligible BIDS/OpenNeuro studies only after licence, ethics, privacy and provenance checks.
- Keep all individual-level health and psychology data outside public code, issues and run artifacts.

**Stage 4 — gamification evaluation**
- Begin with synthetic event data and explicit opt-in test participants.
- Evaluate usability, learning and collaboration with validated measures appropriate to the task.
- Do not interpret engagement, XP or self-report as clinical outcomes without separate validation.

## 9. Proposed acceptance tests

- **D1 provenance:** every imported observation resolves to a dataset manifest, source reference, retrieval time and content hash.
- **D2 revision safety:** a changed source snapshot produces a distinct version/hash and cannot silently replace a historical run's inputs.
- **D3 unit guard:** incompatible dimensions are rejected; approved conversions are explicit and tested.
- **D4 temporal guard:** period, frequency and reference-calendar mismatch is rejected or handled by an explicit aggregation rule.
- **D5 spatial guard:** coordinate reference system, axis order and boundary vintage are declared; invalid geometry or unknown geography code is rejected.
- **D6 missingness:** null, suppressed, not applicable and zero remain distinct in normalization and export.
- **D7 evidence boundary:** observed data, derived values, model parameters, hypotheses and game-fiction are never conflated.
- **D8 privacy boundary:** private or restricted records cannot enter public repository fixtures, logs or default exports.
- **D9 replay:** same scenario, source hashes, model versions, parameters and seed policy reproduce the same state hash.
- **D10 forecast evaluation:** a baseline, holdout period, metric definition and uncertainty summary are recorded.

These are proposed acceptance tests; no adapter or CI result is implied.

## 10. Initial source register

Reviewed for this proposal on 2026-12-06:

- World Bank Indicators API v2 documentation: https://datahelpdesk.worldbank.org/knowledgebase/articles/889392
- Eurostat API introduction: https://ec.europa.eu/eurostat/en/web/user-guides/data-browser/api-data-access/api-introduction
- Eurostat SDMX 3.0 guide: https://ec.europa.eu/eurostat/en/web/user-guides/data-browser/api-data-access/api-getting-started/sdmx3.0
- Maddison Project Database 2023 record and citation: https://research.rug.nl/en/datasets/maddison-project-database-2023/
- GISCO geographic data distribution: https://gisco-services.ec.europa.eu/distribution/v2/
- Copernicus Data Space APIs: https://dataspace.copernicus.eu/analyse/apis
- Copernicus STAC documentation: https://documentation.dataspace.copernicus.eu/APIs/STAC.html
- WHO Global Health Observatory: https://www.who.int/data/gho/info/about-the-observatory
- WHO GHO OData API: https://www.who.int/data/gho/info/gho-odata-api
- OECD API documentation (updated 2026-10-22): https://www.oecd.org/en/data/insights/data-explainers/2024/09/api.html
- OpenNeuro general policies (updated 2026-10-13): https://docs.openneuro.org/policy/general.html
- OpenNeuro user guide: https://docs.openneuro.org/user_guide.html
- Open Geospatial Consortium STAC standard: https://www.ogc.org/standards/stac/
- Open Geospatial Consortium API Features: https://www.ogc.org/standards/ogcapi-features/
- NetCDF Climate and Forecast metadata conventions: https://cfconventions.org/cf-conventions/cf-conventions.html
- W3C PROV-O provenance ontology: https://www.w3.org/TR/prov-o/
- Our World in Data reuse guidance: https://ourworldindata.org/faqs

Provider interfaces, versions, access conditions and licences can change. Check the original source again at each ingestion and record the exact retrieval date.


## 11. First low-risk API pilot: World Bank population series

The first adapter can target one narrowly defined public series, without immediately binding it to the simulator:

- Country: Germany, World Bank economy code `DEU`.
- Indicator: `SP.POP.TOTL` (population, total).
- Source: World Development Indicators, World Bank Indicators API v2.
- Request shape: `https://api.worldbank.org/v2/country/DEU/indicator/SP.POP.TOTL?date=2000:2024&format=json`.
- Preserve the API response metadata, indicator code/name/unit, country code, period, observation status and null values. The World Bank documents `format=json`, date ranges, pagination, indicator metadata and observation status in its V2 documentation.
- This is a proposed request template, not a claim that the request has been executed or its values downloaded in this session.

Official API references:
- Indicators API v2: https://datahelpdesk.worldbank.org/knowledgebase/articles/889392
- Basic call structure and date ranges: https://datahelpdesk.worldbank.org/knowledgebase/articles/898581
- Indicator metadata and response fields: https://datahelpdesk.worldbank.org/knowledgebase/articles/898599-indicator-api-queries
- V2 response enhancements, including observation status: https://datahelpdesk.worldbank.org/knowledgebase/articles/1886674-new-features-and-enhancements-in-the-v2-api

The current fixture in `docs/examples/dataset-package-synthetic-v0.1.json` is deliberately synthetic and is not a World Bank extract. It tests the contract only.


## 12. Colab notebook starter

A repository notebook is provided at `notebooks/Matrixgame_Data_Contract_Lab_0_1.ipynb`. It:
- loads the schema and explicitly synthetic fixture from this branch;
- validates using the full JSON Schema Draft 2020-12 validator (`jsonschema`);
- performs cross-record consistency checks;
- preserves and displays missingness separately from numeric zero;
- plots synthetic values with a clear not-for-inference label;
- records a canonical package fingerprint.

It intentionally does not query the World Bank or bind data to the simulator. The next live-data step should be a separate, reviewed change. Colab supports notebook-level Gemini Custom Instructions and Learn Mode according to Google's April 8, 2026 announcement; this may help explain code step by step, but does not replace tests or source review.
