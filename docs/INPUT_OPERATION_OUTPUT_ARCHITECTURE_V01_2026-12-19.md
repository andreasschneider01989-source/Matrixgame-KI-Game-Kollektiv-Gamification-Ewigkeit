# Matrixgame Input–Operation–Output Architecture v0.1

**Version:** 0.1.0  
**Date:** 19 December 2026  
**Status:** Cross-cutting contract and small tested Python primitives; not a deployed autonomous decision service.  
**Related work:** Evolution Lab #274; Farm Patch / real-data pipeline PR #275; Research Inbox; Knowledge Node / Evidence Schema; Universal Knowledge Engine; Collective Improvement Network; LUMINI Model IR; Causal State Engine; Infinity Canvas.

## 1. Design impulse — preserve the original framing

The architecture preserves the central idea:

> A growing input vector in the sense of the Input–Operation–Output model.
>
> External measurements and satellite/weather-station data as an **extension of natural perception**, combined carefully with human perception and user interaction.
>
> An explicit operation that transforms these perception data, impressions and measurements into improved decision support.
>
> An output that is synthesized and made useful to many people, with the possibility of open sharing, service delivery or commercial use where rights and permissions allow.
>
> The operation itself must remain observable, testable and improvable.

The IOO layer turns this framing into a reusable contract for Matrixgame simulations, research workflows, tools and future products.

## 2. One loop, three accountable layers

```text
WORLD + PEOPLE + KNOWLEDGE
   |         |          |
   v         v          v
INPUT VECTOR (many modalities, separately labelled)
   |
   v
OPERATION PIPELINE
  validate → classify → normalize → align → fuse
      → model/infer → compare options → decision gate
   |
   v
OUTPUT
  explanation / simulation / options / action / service
   |
   v
OUTCOME + HUMAN FEEDBACK + NEW OBSERVATIONS
   |
   v
EVALUATE OPERATION → propose versioned improvement
   |
   +--------------------> next input vector
```

This is a feedback system, not a one-way data pipe. A new measurement can update context; a new observation can challenge a model; an outcome can reveal that a decision rule did not work; a contributor can propose a better method. Each change must retain its provenance and version.

## 3. The growing input vector — extended perception

A useful conceptual representation is:

[
X_t =
left[
X_{mathrm{environment}},
X_{mathrm{satellite}},
X_{mathrm{station}},
X_{mathrm{field}},
X_{mathrm{knowledge}},
X_{mathrm{human}},
X_{mathrm{goal}}
ight]_t
]

The components are separate input streams:

| Input stream | Examples | What it can tell us | Important boundary |
|---|---|---|---|
| Environment / stations | DWD weather stations, hydrology, air quality | Local or regional physical observations | Retain station, time, QC flags and sensor method |
| Satellite / remote sensing | Sentinel-2 L2A, Landsat, MODIS, SMAP | Spatial patterns, surface reflectance, vegetation indices and soil-moisture retrievals | Pixel footprint, overpass time, cloud/quality flags and retrieval model matter |
| Gridded analysis / reanalysis | ERA5, ERA5-Land | Spatially complete weather fields constrained by observations | A model-analysis product, not a point station reading |
| Field and laboratory | Soil profiles, water probes, crop samples | Direct measurements of field or sample properties | Depth, sample date, method, calibration and sample geometry matter |
| Knowledge and computation | Papers, datasets, formulas, simulations, code and tests | Existing evidence, explanatory models and derived quantities | A simulation output is not an independent observation of the world |
| Human perception | Field notes, qualitative observations, reports | Things instruments may miss: context, experience, anomalies and local knowledge | A report is evidence that someone reported an experience; it is not automatically an objective sensor measurement |
| User goals and preferences | Explicit priorities, constraints, accessibility needs and feedback | What a person or community considers useful or acceptable | Preferences are not facts about the physical system; keep them identifiable as normative input |

The vector grows by adding new, versioned signals—not by overwriting old evidence or flattening everything into one anonymous number.

### Signal contract

Every signal should retain at least:

- stable signal and source IDs;
- modality and evidence class;
- observed/event time and ingestion time;
- spatial support and temporal coverage;
- variable names, values, units and missing-value reasons;
- source quality flags, uncertainty and transformations;
- licence, rights and privacy classification;
- sharing scope and consent reference where relevant.

**Evidence class and quality status are separate.** A reanalysis remains a reanalysis even after schema validation. A sensor reading can be quality controlled without being independently corroborated. A human report remains a human report even when it is useful and credible.

## 4. The operation layer — transparent transformation

The operation is not a mysterious single AI score. It is an auditable sequence of typed operations:

1. **Validate intake:** check structure, identifiers, data types, units, allowed ranges and missing values.
2. **Classify evidence:** retain station observation, satellite retrieval, reanalysis, sample, model output, hypothesis, assumption and human feedback as distinct types.
3. **Normalize:** convert units only through explicit, recorded conversion rules; never discard original values.
4. **Align support:** reconcile times, spatial footprints, measurement depth, sampling period and system boundaries. Reject or flag incompatible joins.
5. **Fuse carefully:** generate a derived view while retaining all input references, disagreements, uncertainty and missing coverage. Do not average incompatible evidence into false certainty.
6. **Model or infer:** run versioned equations, statistical methods or simulations with explicit assumptions, parameters and code references.
7. **Evaluate options:** apply hard constraints first, then compare declared objectives. Retain trade-offs.
8. **Decision gate:** expose the evidence, frontier, uncertainty and authority. Abstain or defer when inputs are insufficient; require an authorized human for consequential choices.
9. **Synthesize output:** produce a report, simulation, decision-support package, learning quest, API resource or product candidate with provenance and reuse rules.

Every operation records its method ID and version, inputs, outputs, parameters, deterministic status, validation references and known limitations.

### No universal hidden weights

The existing `matrixgame_science/collective.py` already provides a Pareto-frontier helper. The new `matrixgame_science/iop.py` adds objective directions (maximize/minimize), constraint filtering and a review result. It deliberately does not choose one frontier candidate.

For objectives such as harvest, carbon storage, water use, cost, biodiversity and user effort, trade-offs should remain visible. A single weighted score may be used only when the weights, units, owner, rationale and sensitivity are explicit. It is not the default.

## 5. Output — useful, reusable and accountable

Possible outputs include:

- a plain-language explanation with linked evidence;
- a reproducible simulation and run manifest;
- a set of feasible options and their trade-offs;
- an action proposal or human-approved operational instruction;
- a reusable dataset, API, educational quest or visualization;
- a service or commercial product candidate.

An output must disclose what is measured, modelled, inferred, assumed and unknown. It should include expected benefit, constraints, failure modes, uncertainty, intended users and outcome measures.

**Open-source and commercial reuse are distribution paths, not automatic permissions.** Before public or commercial release, check source licences, derivative-data terms, API terms, privacy, third-party rights, attribution, product liability and human approval. A `commercial_candidate` is only a candidate, not an authorization to sell or publish.

## 6. Human interaction, consent and privacy

User interaction is an additional perception and goal channel, not hidden telemetry.

- Structured reports and feedback are opt-in.
- Private is the default sharing scope.
- Human reports and user feedback have their own evidence classes.
- A personal preference can guide a decision without being misrepresented as a scientific fact.
- Raw conversation text is not stored in the shared IOO vector by default.
- Personal or sensitive material requires explicit consent and a privacy review before sharing; access and retention should be limited.
- Contributors must be able to correct or withdraw contributions where the underlying platform permits.
- No participation streak, click count or quantity of feedback is treated as a proxy for truth or wellbeing.

The current implementation validates metadata and sharing gates. It does not yet deploy a user-facing upload interface, identity system, consent-management service or telemetry pipeline.

## 7. The improvement loop — test the operation, not just its outputs

The feedback loop has three distinct evidence families:

**A. Prediction/model performance:** compare predicted values with matched independent observations; report bias, MAE, RMSE, sample size, uncertainty, missingness and the evaluation period.

**B. Decision outcomes:** compare the intended outcome with what actually happened, while recording confounders, external changes and constraints. A good prediction does not guarantee a good decision; a good outcome does not prove the method was sound.

**C. Human usefulness:** collect voluntary feedback about clarity, accessibility, relevance, effort and unintended consequences. Subjective feedback is meaningful but must not be collapsed into sensor accuracy.

An operation improvement follows a controlled lifecycle:

```text
CURRENT VERSION
  → identify failure / opportunity
  → formulate change proposal
  → sandbox new version
  → run fixed regression benchmarks
  → evaluate holdout data and edge cases
  → independent/human review
  → approve and promote new version
  → retain old version and full change history
```

No live operation silently rewrites itself. Every update is a new version that can be compared, rejected, rolled back or reproduced.

## 8. Metrics for a healthy IOO system

| Layer | Example metrics |
|---|---|
| Input | provenance completeness, freshness, coverage, missingness, quality flags, spatial/temporal mismatch, licence/privacy readiness |
| Operation | reproducibility, runtime, latency, numerical stability, bias, MAE/RMSE, calibration, sensitivity, failure rate |
| Decision | feasibility, constraint violations, Pareto coverage, robustness, regret where measurable, distribution of benefits and harms |
| Output | usefulness, clarity, accessibility, reuse, adoption, cost, safety and environmental impact |
| Feedback loop | correction time, regression rate, independent reproduction, resolved uncertainty, reversibility |

Do not optimize for raw data volume, number of agents, messages, clicks or model calls. The goal is better evidence, more transparent operations and beneficial outcomes.

## 9. Connection to existing Matrixgame structures

This is an integration contract, not a parallel knowledge platform:

- **Research Inbox / Research Signal:** captures new sources and routes them into existing quests.
- **Knowledge Node / Evidence Schema:** stores scoped claims, evidence and revisions.
- **Data-source registry / provenance:** identifies data providers, licenses and evidence classes.
- **LUMINI Model IR:** carries typed formula definitions, units and validation metadata.
- **Causal State Engine:** executes explicit state transitions and retains event traces.
- **Matrixgame Science:** supplies units, domain models, Pareto comparisons and the new IOO primitives.
- **Evolution Lab:** uses the contract to ingest weather, soil, biodiversity and crop data.
- **WorldSnapshot / Infinity Canvas:** can later display read-only input lineage, operations, options, feedback and causal traces after the existing P0/P1 integration checkpoint.
- **Collective Improvement Network:** coordinates human and AI contributions while retaining consent, review and governance.

### Satellite input example — Darmstadt

The Copernicus Data Space STAC v1 catalogue was queried for a small Darmstadt test box during the 2025 growing season. It returned 56 Sentinel-2 L2A scene metadata records; 14 had tile-level cloud cover at or below 20%. The clearest listed scene was `S2B_MSIL2A_20250811T102559_N0511_R108_T32UMA_20250811T131147` (0.004353% tile-level cloud cover). Its metadata advertises red and NIR 10-metre assets and a 20-metre SCL layer. The product pixel rasters were not downloaded; the IOO example therefore labels this as catalogue/satellite metadata, not a calculated NDVI time series.

NASA SMAP is registered as a second satellite input family: L3 daily 9-km surface-soil-moisture retrievals and L4 three-hourly 9-km surface/root-zone estimates. L4 is classified as a model estimate because a land-surface model and data assimilation are involved.

## 10. Implemented slice and boundaries

| Component | State |
|---|---|
| IOO JSON Schema 0.1.0 | Added |
| Typed input signal and measurement validation | Added in `matrixgame_science/iop.py` |
| Human feedback classification and privacy-sharing gates | Added |
| Mixed maximize/minimize Pareto review | Added; no automatic winner selection |
| Bias, MAE and RMSE helper | Added |
| Example IOO run linking ERA5 and synthetic Farm Patch without falsely calibrating one from the other | Added |
| User-facing upload/feedback UI | Not implemented |
| Sentinel-2 STAC scene-catalogue metadata adapter and fixed Darmstadt snapshot | Implemented and tested; raster pixels not ingested |
| Autonomous decision execution or self-modifying operation | Not implemented |
| Product release / commercial authorization | Not implemented |

## 11. Next implementation sequence

1. **DWD-vs-ERA5 paired comparison:** import quality-controlled daily station observations, align same dates and variables, calculate bias/MAE/RMSE and retain QC flags.
2. **Soil and satellite inputs:** ingest one measured HLNUG/LUCAS soil profile and one carefully scoped public remote-sensing layer; preserve sample/pixel geometry, time, cloud/quality flags and licence.
3. **Daily water-state model:** use aligned daily weather to drive explicit root-zone water transitions, then compare against independent soil moisture where an appropriate measured series exists.
4. **Decision option layer:** extend the Farm Patch strategy comparison with hard ecological/nutrient constraints and explainable Pareto alternatives.
5. **Outcome and user feedback contract:** build a minimal opt-in, private-by-default feedback fixture and a versioned operation evaluation record; do not activate telemetry.
6. **Canvas and reusable output:** after the repository's P0/P1 foundation checkpoint, expose IOO traces through a read-only WorldSnapshot/Infinity Canvas view and produce a portable report/API package.

*Extend perception. Make operations inspectable. Keep decisions accountable. Let improvements be reproducible.*
