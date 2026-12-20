# Matrixgame — Input / Operation / Output: Gaia, Autonomous Systems and Resource Futures

**Date:** 20 December 2026  
**Status:** Architecture / BACKLOG extension  
**Implementation status:** design and source audit only; no new runtime, real-data import, autonomous controller, BCI connection or terraforming operation is implemented by this document.

**Related work:** [Issue #15 — Earth Project](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/issues/15) · [Issue #135 — Gaia/EcoGrid → WorldSnapshot](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/issues/135) · [Issue #200 — Real-world data adapters](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/issues/200) · [Issue #244 — Gaia Commons v0.3](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/pull/244) · [Issue #249 — Cosmic Civilization](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/issues/249) · [Issue #258 — Earth Systems Lab](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/issues/258) · [Issue #274 — Evolution Lab](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/issues/274) · [Draft PR #276 — integrated model architecture](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/pull/276)

> Measure carefully. Model causally. Compare alternatives. Let people and communities choose. Automate only bounded, verified work.

## 1. Core loop: Input → Operation → Output → Feedback

Matrixgame should use one common experiment loop across personal planning, Earth observations, biosphere models, resource systems and collective decisions. The domains remain separate; their interfaces and experiment records become compatible.

~~~text
INPUT
  measurements + source data + model parameters
  user-selected goals + constraints + permissions
  previous run states + uncertainty + knowledge
            |
            v
QUALITY / PROVENANCE / UNIT / SCOPE CHECKS
            |
            v
OPERATION
  process-based models + causal state transitions
  numerical solvers + statistics + optional ML
  search / optimisation / collective review
            |
            v
OUTPUT
  state estimates + fluxes + uncertainty
  reproducible snapshots + scenario comparisons
  resource ledgers + decision proposals
            |
            v
HUMAN / COMMUNITY REVIEW AND AUTHORISATION
            |
            v
BOUNDED ACTION OR NO ACTION
            |
            v
NEW MEASUREMENTS + OUTCOME EVALUATION
            |
            +------------------------------> INPUT
~~~

A compact mathematical description is:

`x_(t+Δt) = F(x_t, u_t, θ, m)`  
`y_t = G(x_t, u_t, θ, m)`

where:
- `x_t` is the current modeled state;
- `u_t` is the versioned input package (observations, boundary conditions and approved scenario inputs);
- `θ` is the parameter set and its provenance/status;
- `m` identifies the selected model and version;
- `F` is the declared state-transition operation;
- `G` defines reported outputs.

This is an interface pattern, not a universal law of nature. Inputs must identify time and spatial support, units, missingness, quality flags, uncertainty, source version and permission class. A user preference is not a physical measurement; a model estimate is not an observation; a prediction is not a causal explanation.

## 2. Reuse the repository's existing contracts

Do not create a new universal I/O schema, compiler, world state or simulation engine.

| Need | Existing asset to reuse | Current boundary |
|---|---|---|
| Measured datasets | Dataset Package schema and synthetic fixture on draft PR #195; Issue #200 | The schema and notebook are proposed/draft; Issue #200 depends on Issue #194. |
| Formula / dimensional checks | LUMINI scalar compiler and Model IR | Scalar formulas only; not a time-series, agent or spatial compiler. |
| Gaia spatial state | Gaia Spatial World Bundle 0.1.0 in PR #244 | Existing output format for the synthetic spatial model; not yet a full external-data forcing contract. |
| Reproducible experiments | RunManifest / WorldSnapshot concepts and Matrixgame Core Experiment / Result | Verify the actual implementation/schema before asserting every field is already present. |
| Causal events and traces | Causal State Engine PR #174 and adapter PR #175 | Open drafts, still behind the existing P0/P1 dependency chain. |
| Visualisation | Infinity Canvas / PR #177 | Read-only view of canonical snapshots; do not make the renderer a second engine. |
| Biosphere components | Living Biosphere PR #240; Gaia Commons PR #244; `matrixgame_science/biology.py` | Educational prototypes and primitives, not calibrated field ecology. |
| Collective choices | Matrixgame Core Commons Arena; multi-scale cognition design in PR #195 | Toy-game results and a proposed scale architecture, not universal models of society. |
| Provider/model collaboration | OpenAI-compatible Java client PR #243; Research Inbox Issue #273 | Client draft, not a synchronized multi-provider network. |

Keep implementation state, mathematical validity, scientific support and field validation as separate status dimensions.

## 3. Verified Gaia Commons audit — a critical input gap

PR #244 already contains a useful spatial ecosystem experiment. Its current `simulate_spatial_world` implementation, however, generates daily rainfall internally. The code uses a synthetic seasonal-event pattern, a spatial north/south gradient and seeded random variation for each eligible grid cell. The public parameter `rainfall_multiplier` scales this synthetic field; it is **not** a daily measured-rainfall input.

The current run output records the seed, days, rainfall multiplier, parameters, snapshots and water/carbon residuals. The current spatial bundle describes a synthetic non-georeferenced map. The PR reports a successful GitHub Actions build and 50 Python tests, including conservation checks. It also explicitly reports that scientific and field validation have not been performed.

Consequences:
1. We can use the current PR #244 baseline as a **synthetic reference run**.
2. We cannot honestly call a PR #244 run DWD-driven by changing only `rainfall_multiplier`.
3. The first DWD-backed experiment should be a point-scale or single representative soil-water budget with a true daily forcing series.
4. A single DWD station is one observation point. Applying it uniformly to all 864 cells of a 36×24 landscape would be a clearly labelled sensitivity experiment, not a measured spatial rainfall field.
5. A spatially resolved Gaia forcing needs adequate gridded rainfall (for example a suitable radar/reanalysis product) or multiple compatible stations plus an explicit interpolation method and uncertainty assessment.

### Proposed external-forcing interface — future implementation

The future adapter should accept a typed forcing package, not arbitrary generated code:

- `forcing_id`, source dataset ID/version and raw-file SHA-256;
- variable ID, source field and unit (daily RSK in mm for the selected DWD daily KL dataset);
- ordered reference dates, calendar and observation-window convention;
- quality code and an explicitly selected acceptance/exclusion policy;
- missing-value convention confirmed against the actual data package;
- station metadata and coordinate reference, or explicit grid geometry for gridded data;
- spatial mapping mode: `POINT`, `SINGLE_TILE`, `UNIFORM_SCENARIO_ONLY`, `MULTI_STATION_INTERPOLATION` or `GRIDDED_FIELD`;
- mapping method/version, uncertainty and known coverage limitations;
- provenance and licence / attribution.

The simulation adapter should reject unsorted or duplicate dates, station/product mismatches, incompatible units, unsupported quality values, unknown missing-value codes, gaps that violate the selected run policy, and a forcing series whose length does not match the model time window.

For a spatial grid, each day should receive a per-cell field only when an appropriate spatial product or documented interpolation supports it. A single station may be used for a point model, or as a deliberately uniform scenario input; neither should be represented as spatially observed conditions.

### DWD first pilot

The candidate source is DWD Climate Data Center daily station 917 (Darmstadt), precipitation field `RSK`, date `MESS_DATUM`, quality field `QN_4` and precipitation-form code `RSKF`. Keep historical and recent files versioned separately, preserve the original bytes and attribution, and inspect station geography / history before spatial interpretation.

The raw DWD ZIP payload was not successfully retrieved in the current research environment. Therefore, no RSK observations, gap statistics, annual totals, calibration, or model forcing have yet been generated. The exact missing-value code remains OPEN until the exact package is inspected. Do not infer it from numeric-format notation.

## 4. Operations: physics first, machine learning where it earns its place

The operation layer should select algorithms by the question and evidence available.

**A. Conservation and process models**

Use explicit process models for water, carbon, nitrogen, phosphorus, energy, momentum and material flows. Require dimensional checks, bounded states, mass/energy residuals, deterministic replay and limiting-case tests. These models expose causal mechanisms under declared assumptions.

**B. Statistics and state estimation**

Use descriptive statistics, robust summaries, time-series diagnostics, uncertainty estimates, sensor-quality checks and data assimilation where a validated method exists. Preserve missing data as missing; do not invent rainfall, species observations or personal information to fill gaps.

**C. Artificial neural networks and other ML**

Neural networks may later help with pattern recognition, remote-sensing classification, forecasting, surrogate models or residual correction. They should not be the default replacement for process models.

Before using them, require:
- enough relevant observations and a documented sampling process;
- train/validation/test separation by time and, where relevant, by location;
- a simple baseline and a process-model comparison;
- leakage checks and documented hyperparameter selection;
- uncertainty / calibration evaluation and drift monitoring;
- reproducible model weights, training-data hashes and code versions.

A network can predict well without identifying the causal mechanism. A correlation or model attribution is not proof of causation. Where the data volume is small or the system is outside its training domain, keep the output as HYPOTHESIS / EXPLORATORY and prefer a transparent baseline.

**D. Optimisation and decision algorithms**

Use constrained multi-objective methods, scenario search and Pareto-frontier comparison. Keep safety, rights, ecological integrity and planetary protection as hard constraints, not low-weight terms that can be traded away for production speed. Show non-dominated alternatives and the trade-offs between them; let authorised people decide which values matter.

## 5. Output: from ecological state to useful resources

The output of a Gaia run should be a set of inspectable state and resource ledgers, not one “planet health” or “paradise” number.

### Environmental and biosphere output
- water stocks and fluxes (precipitation, infiltration, soil storage, evapotranspiration, runoff);
- carbon pools and fluxes, with any greenhouse-gas accounting boundaries stated;
- nitrogen and phosphorus pools only when species, transfers and units are explicitly modelled;
- energy balance and surface-temperature / moisture variables when the surface-energy model is integrated;
- plant functional-group biomass, habitat state and biodiversity observations / indicators;
- residuals, uncertainty, sensitivity and out-of-domain warnings.

### Resource-production output

Represent each production pathway as a typed flow network:

`resource in → extraction → processing → product → storage → use / recycling / waste`

Every pathway should record:
- raw material and product identity, mass, composition and purity;
- water and energy inputs, including their source and unit;
- conversion yield, losses, waste streams and emissions;
- equipment, maintenance, lifetime, reliability and spare parts;
- location, transport, environmental boundary and uncertainty;
- lifecycle impacts and alternative uses of the same resource.

This allows the same accounting approach to connect soil restoration, regenerative agriculture, water treatment, material production, habitat construction and off-world resource utilisation. It prevents “more output” from being mistaken for “better outcome” when it requires excessive energy, water, habitat loss, waste or maintenance.

## 6. Automation and recursive improvement — bounded levels

The project may investigate increasingly capable automation, but autonomy must be granted by capability and risk, not by a general instruction to “improve everything”.

| Level | Permitted function | Required gate |
|---|---|---|
| **A0 — Observe** | Read approved datasets, monitor state, detect anomalies, prepare reports. | Read-only credentials, source validation and audit trail. |
| **A1 — Propose** | Suggest hypotheses, code changes, schedules, resource plans and experiments. | Provenance, uncertainty and alternatives visible; no side effects. |
| **A2 — Sandbox** | Execute tests, compare strategies, run simulations and develop candidate patches in an isolated environment. | Resource limits, capability allowlist, deterministic tests and rollback. |
| **A3 — Bounded operation** | Perform narrowly scoped, reversible tasks on explicitly approved infrastructure. | Named operator, least privilege, monitoring, emergency stop, fail-safe state and after-action review. |
| **A4 — System improvement proposal** | Propose changes to the agent's own code, model, tools or evaluation process. | Separate editor/target evaluation, hidden held-out tasks, security review, independent reproduction and human approval before deployment. |

No unrestricted self-replication, unreviewed objective rewriting, autonomous external publication, ecological release or planetary engineering is in scope. A system that improves on its own benchmark has not thereby demonstrated general intelligence, safe objectives or the ability to improve a planet.

Current research agents have demonstrated bounded self-editing and benchmark optimisation, while recent studies also show that improvements to the agent's ability to improve itself are not consistent across evaluations. Treat these papers as research-frontier evidence, not proof of open-ended autonomous self-development.

## 7. People, collective participation and optional interfaces

The intended future is not a machine-managed planet from which people are absent. It is an environment in which humans and other participating intelligences can contribute, inspect, learn, contest decisions, define goals and create new possibilities.

- Every personal planning model is private and user-directed by default.
- Group, organisation, regional and planetary modules couple only through declared, permissioned signals and aggregation rules.
- The phrase “collective consciousness” may remain a philosophical or creative idea; the measurable engineering target is collective information processing, coordination and decision quality.
- Voice, text, conventional controls and accessible interfaces remain first-class participation routes.
- Brain–computer interfaces may be studied as optional assistive interfaces, never as a prerequisite for participation or a default way to collect personal data.
- Neural signals are highly sensitive data. Any BCI integration needs explicit consent, purpose limitation, local control where possible, security, withdrawal and independent clinical / regulatory review. Implantable BCIs remain investigational and clinical access is limited; recent reviews highlight unresolved privacy and deployment challenges.

A “paradise” objective cannot be chosen by one model or reduced to a universal scalar. Keep human-defined preferences, wellbeing, freedom, fairness, accessibility, biodiversity, safety, curiosity and meaningful participation visible as distinct objectives and constraints. Individuals and communities may disagree; the model should reveal trade-offs rather than silently erase dissent.

## 8. Off-world development and terraforming scenarios

The same resource accounting can support a staged Solar-System / interplanetary research program.

1. **Earth testbeds:** closed-loop water, energy, waste recovery, food-growing systems and robotic maintenance tested under controlled conditions.
2. **Lunar analogue / ISRU:** prospecting, excavation, power, water/oxygen production, regolith handling, storage and habitat construction.
3. **Mars habitat scenarios:** closed life-support systems, local resource extraction, shielding, maintenance, reliability, logistics and human factors.
4. **Long-horizon planetary scenarios:** compare hypothetical environmental-engineering approaches only after scientific, ecological, legal, ethical and planetary-protection review.
5. **Interplanetary / galactic scenarios:** use physics, communication latency, energy and material limits to compare hypothetical settlement and exploration paths. Keep speculative self-replicating probes / von Neumann-style machines labelled as FICTION / HYPOTHESIS unless a specific engineering claim is experimentally supported.

NASA's current lunar-technology work explicitly links autonomous robotics, surface power, excavation, construction and ISRU. NASA's ISRU program discusses potential conversion of local water / volatiles and regolith into water, oxygen, propellants and construction materials, while noting that resource distribution and extraction performance remain knowledge gaps. These are engineering development pathways, not proof that a complete self-sustaining outpost or terraforming system already exists.

Planetary protection must be a hard gate. Forward contamination can compromise the search for indigenous life and alter environments; backward contamination concerns returned material and Earth's biosphere. COSPAR's policy and NASA / ESA mission requirements must be checked for each target body and mission class before any biological or environmental intervention. The model must preserve protected worlds as scientific and ethical interests, not automatically treat them as available construction sites.

## 9. Video and research intake — access status

The connected browser exposed a YouTube Short by **Stab der Maschinen**, titled **“Wenn die KI alle Grenzen sprengt”** (`https://www.youtube.com/shorts/T1-HE2QQzVI`). YouTube marked the short as AI-generated and its page exposed an AI-synthesised-voice notice. Playback failed in the browser, and no reliable transcript or claim-level content was available in this research pass. Status: **METADATA_ONLY / CONTENT_NOT_VERIFIED**. Do not infer the video's detailed argument from the title.

Related research/context sources:
- PBS Space Time, [Self-Replicating Robots and Galactic Domination](https://www.youtube.com/watch?v=4H55wybU3rI) — conceptual discussion of von Neumann-style self-replicating machines, not a demonstration of a deployed technology.
- Isaac Arthur, [Self-Repairing Machines](https://www.youtube.com/watch?v=qwSkIL6aQis) — speculative engineering discussion of sensing, diagnostics, materials, robotics and AI.
- Srikanth et al. (2026), [Recursive self-improvement of AI research agents](https://arxiv.org/abs/2609.26457) — a preprint describing a bounded agent that proposes code edits and evaluates them on research tasks.
- Surina et al. (2026), [Waiting for Gödel: Do Self-Improving Agents Improve at Improving?](https://arxiv.org/abs/2612.06167) — a preprint showing why benchmark gains should be separated from measured gains in an agent's ability to improve itself.

These sources are routed as context / research leads, not as evidence that autonomous machines can produce a Gaia biosphere or a universally desired paradise.

## 10. Smallest executable progression after existing dependencies

1. **Baseline record:** preserve the existing Gaia Commons synthetic baseline and its successful test/CI evidence. No new run is claimed here.
2. **Real input package:** retrieve the DWD historical archive and station metadata; verify actual RSK missing-value semantics, quality-code meanings, coordinates, temporal convention and checksum.
3. **Point-scale forcing:** add an externally supplied daily precipitation series to one bounded water-budget experiment, using the existing Dataset Package contract after its dependency gate. Test missingness, quality filtering, units, replay and water balance.
4. **Gaia interface:** add an explicit rainfall-forcing API to the existing Gaia module. Preserve internal synthetic forcing as a separate mode and include source dataset hash / forcing mode in the run identity.
5. **Spatial forcing:** only after suitable gridded rainfall or multiple compatible station series exist, define and validate the station-to-grid mapping. Keep a single-station uniform scenario labelled as a sensitivity case, not a spatial observation.
6. **Biosphere coupling:** compare soil-water forcing with one plant / functional group and carbon response; test water and carbon ledgers separately.
7. **Learning / ML:** only after a sufficient observed dataset exists, benchmark simple process and statistical baselines against suitable neural-network models using time/spatial holdouts.
8. **WorldSnapshot and Canvas:** export the versioned run, provenance, uncertainties, events and trade-offs through the existing canonical snapshot path; the Canvas remains read-only.
9. **Resource / collective planning:** compare user/community-approved resource scenarios through Pareto alternatives; external actions remain human-authorised.

**Priority rule:** preserve the existing P0/P1 dependency sequence #168 → #174 → #175 → #177 and the relevant runtime/data dependencies. This document does not activate the Gaia forcing implementation ahead of review, does not create a second model or data schema, and does not authorise real-world environmental or off-world operations.

## 11. Sources checked on 20 December 2026

### Autonomous robotics and in-situ resource use
- NASA, [Lunar Surface Technology](https://www.nasa.gov/lunar-surface-technology/) — autonomous systems, cooperative rovers, robotic construction, power, excavation and ISRU.
- NASA, [Overview: In-Situ Resource Utilization](https://www.nasa.gov/overview-in-situ-resource-utilization/) and [ISRU development and testing](https://www.nasa.gov/reference/jsc-in-situ-resource-utilization/).
- NASA, [Moon Base Systems](https://www.nasa.gov/moonbase-systems/).
- NASA, [ISS research advances future Moon and Mars infrastructure (10 Dec 2026)](https://www.nasa.gov/missions/station/iss-research/nasas-space-station-research-advances-future-moon-mars-infrastructure/).

### AI governance and self-improvement
- NIST, [AI Risk Management Framework](https://www.nist.gov/itl/ai-risk-management-framework) and [Trustworthiness characteristics](https://airc.nist.gov/airmf-resources/airmf/3-sec-characteristics/).
- NIST AI RMF Playbook, [Measure human oversight and accountability](https://airc.nist.gov/airmf-resources/playbook/measure/).
- Srikanth et al. (2026), [Recursive self-improvement of AI research agents](https://arxiv.org/abs/2609.26457) (preprint).
- Surina et al. (2026), [Waiting for Gödel](https://arxiv.org/abs/2612.06167) (preprint).

### Brain–computer interfaces
- Fujiwara & Saotome (2026), [Characteristics and challenges of clinical BCI applications](https://link.springer.com/article/10.1007/s12553-026-01081-y).
- Sandbrink & Young (2026), [Advancing data protections for implantable BCIs](https://www.nature.com/articles/s43856-026-01797-y).
- Patrick-Krueger et al. (2025), [The state of clinical trials of implantable BCIs](https://www.nature.com/articles/s44222-024-00239-5).

### Planetary protection
- NASA, [Planetary Protection](https://sma.nasa.gov/sma-disciplines/planetary-protection).
- COSPAR, [Panel on Planetary Protection and current policy](https://cosparhq.cnes.fr/scientific-structure/panels/panel-on-planetary-protection-ppp/).
- ESA, [Planetary Protection](https://technology.esa.int/page/planetary-protection).

---

**Preservation rule:** personal records, neural data, private chats, credentials, unapproved third-party content and sensitive habitat coordinates do not enter public model artifacts. Keep source records, assumptions, tests, dissent, model versions and human approvals discoverable so future contributors can reproduce and improve the work.
