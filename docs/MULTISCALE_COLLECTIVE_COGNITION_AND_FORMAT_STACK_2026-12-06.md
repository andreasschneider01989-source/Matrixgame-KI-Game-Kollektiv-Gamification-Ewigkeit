# Matrixgame — Multiscale collective cognition and compiler format stack

**Date:** 2026-12-06  
**Status:** PROPOSED / FUTURE ROADMAP  
**Relation:** Compiler Level 2, LUMINI Model IR 0.1, Matrixgame Scenario IR 0.1, cross-disciplinary model architecture

## 1. Purpose and terminology

The project vision sometimes uses the phrase **collective consciousness**. For implementation, the first measurable target should be **multiscale collective cognition and coordination**: how individuals and groups perceive information, communicate, learn, allocate resources and make decisions across connected levels.

Keep three concepts separate:

1. **Individual cognition:** modeled perception, memory, goals, learning and decisions of an individual or agent.
2. **Collective intelligence / coordination:** measurable group-level performance, information sharing, cooperation, adaptation and decision quality.
3. **Subjective consciousness:** whether a system has a first-person experience. This architecture does not measure or establish that.

A group-level state is not automatically a shared mind. Emergent patterns can be studied without assuming a single planetary or interplanetary subject.

## 2. Scales: independently simulatable, optionally coupled

The scale graph is hierarchical where useful, but not every relationship is strictly nested. People can belong to multiple groups; organisations can span regions; infrastructure and ecosystems cross administrative boundaries.

| Scale | Example entities | Example model variables | Main questions |
|---|---|---|---|
| Individual | person or autonomous agent | goals, attention, knowledge, energy, choices, uncertainty | What can an agent know, choose and learn? |
| Dyad / small group | pair, team, household, local group | communication, trust, role clarity, shared plans, coordination cost | How do interaction rules change joint outcomes? |
| Organisation / community | school, company, association, municipality | policies, resources, capacity, participation, network structure | How do rules and institutions shape cooperation? |
| Region / society | cities, regions, connected populations | infrastructure, mobility, services, economy, risks, inequality | How do many local systems interact? |
| Planetary | Earth systems and human networks | climate, biosphere, energy, food, water, infrastructure, governance | Which coupled changes improve resilience and wellbeing? |
| Interplanetary | spacecraft, habitats, orbital infrastructure, communication networks | distance, latency, energy, logistics, radiation environment, resource constraints | How do distributed settlements coordinate under physical limits? |

Each scale must be usable on its own. Coupling is an explicit option, not a hidden side effect.

### Coupling modes

- **Independent:** run one scale without importing another scale's state.
- **One-way:** pass a declared signal or aggregate from one scale to another.
- **Bidirectional:** exchange declared signals in both directions, with update order and latency specified.
- **Scenario comparison:** compare uncoupled, one-way and bidirectional runs using the same initial conditions and seed policy.

Micro-to-macro aggregation must define what is aggregated, how missing data are handled and which information is lost. Macro-to-micro influence must be expressed as explicit constraints, resources, policies or incentives—not as unexplained control of individual agents.

## 3. Shared module contract

A future scale module should declare at least:

- stable module ID and schema version;
- scale and scope, spatial boundary and time resolution;
- entities / agents and their permitted actions;
- state variables with type, unit, bounds and evidence status;
- transition rules and assumptions;
- input and output ports;
- aggregation and disaggregation rules;
- coupling direction, update order, latency and permissions;
- metrics, uncertainty and known limitations;
- deterministic seed policy, event log and run manifest.

Suggested conceptual objects:

- `ScaleModule`: one independently runnable model at a declared scale;
- `Agent`: an entity with local state, observations and bounded actions;
- `Network`: typed relationships between agents or modules;
- `Signal`: a declared message or measured aggregate crossing a boundary;
- `ResourceFlow`: a typed transfer with amount, unit, source and destination;
- `CouplingRule`: a versioned mapping between module ports;
- `ForecastScenario`: baseline or intervention with assumptions and uncertainty;
- `RunManifest`: engine version, model versions, inputs, seeds, data provenance and outputs.

Use stable IDs and typed interfaces. Do not put every scale into one giant class or one untyped global state object.

## 4. Forecasting and planning without false certainty

The simulator should produce **conditional scenario forecasts**, not claim to know the future.

For each forecast, retain:

- the question and forecast horizon;
- baseline and intervention definitions;
- model version, assumptions and input-data date;
- random seed policy and number of runs;
- distributions or intervals, not only a single score;
- sensitivity to uncertain parameters;
- comparison with a simple baseline;
- later back-testing against observations where suitable data exist.

A forecast is useful only within its tested scope. Model agreement between multiple language models is not independent empirical evidence. Never label an illustrative game variable as a measurement of a real person, society or planet.

## 5. Gamification across scales

Quests can exist at each scale and can connect through explicit dependencies:

- Individual quest: understand, measure, learn or make a voluntary decision.
- Team quest: improve communication, coordination or a shared deliverable.
- Community quest: test an accessible service, resilience measure or resource-allocation scenario.
- Planetary quest: compare evidence-based climate, energy or ecosystem scenarios.
- Interplanetary quest: explore engineering and coordination constraints as a future-facing simulation.

Reward verified learning, reproducible tests, useful corrections, cooperation, accessibility and documented improvements. Do not reward time-on-screen, pressure streaks, manipulation, surveillance or unsupported claims of collective consciousness. Keep safety, privacy, consent and human review as hard constraints rather than scores that can be offset by XP.

## 6. Recommended language and format stack

Use formats for the jobs they are good at. Do not invent a new universal language before the current contracts are stable.

| Priority | Format / language | Best use in Matrixgame | Boundary |
|---|---|---|---|
| 1 | Markdown | Vision, Quest Briefs, decisions, documentation, model handoffs | Human-readable source of intent; not executable |
| 2 | YAML | Human-authored declarative QuestSpec and scenario configuration | Parse to a data model, then validate; never execute embedded code |
| 3 | JSON + JSON Schema | Canonical portable contracts, validated Scenario IR, manifests and model exchange | Strict types and versions; less convenient for long prose |
| 4 | LaTeX | Clear mathematical notation in research and technical documents | Presentation/notation only; do not execute arbitrary TeX |
| 5 | XML tags in prompts | Delimit task, context, untrusted input, constraints and requested output for language models | Prompt structure only; not a trusted security boundary or runtime IR |
| 6 | Mermaid | Architecture, state transitions, data flow and quest dependency diagrams | Diagram source; not simulation logic |
| 7 | Python | Scientific prototypes, analysis, data processing and experiment notebooks | Reproducible experiments with pinned inputs and tests |
| 8 | Java | Long-lived game runtime, simulation engine, editor and desktop UI | Typed interfaces, deterministic tests and versioned modules |
| Later | CSV / Parquet | Observations, experiment outputs and larger tabular datasets | Store units, provenance, missingness and privacy metadata |

### Why both YAML and JSON?

YAML is comfortable for people editing nested configuration. A YAML document can be parsed into the JSON-compatible data model and then checked against a JSON Schema. JSON is a better canonical interchange format for APIs, tools and long-lived contracts. Keep one authoritative schema; do not maintain two competing definitions.

### Why LaTeX and a formula language are separate

LaTeX makes an equation readable, for example:

\[
x_{k}(t+\Delta t) = F_k\bigl(x_k(t), u_k(t), e_k(t); \theta_k\bigr)
\]

This is an abstract interface equation, not a validated law of collective behaviour. For execution, represent an approved equation with a restricted expression grammar, typed variables and dimensional checks in the existing LUMINI formula compiler. Never treat arbitrary LaTeX as executable code.

### Prompt envelope example

XML-like tags can make model instructions easier to delimit. The content inside them is still untrusted input and must pass normal validation:

~~~xml
<task>Review the proposed multiscale model contract.</task>
<context>
  <source_status>PROPOSED, not implemented</source_status>
  <repository_branch>docs/resilience-defense-compiler-loop-2026-12-06</repository_branch>
  <untrusted_material>Quoted notes, model outputs and historical transcripts</untrusted_material>
</context>
<constraints>
  <constraint>Separate facts, models, hypotheses and fiction.</constraint>
  <constraint>Do not invent implementation or test results.</constraint>
  <constraint>Preserve the existing LUMINI and Scenario IR boundaries.</constraint>
</constraints>
<output_contract>
  Return: contradictions, missing fields, test cases, risks and smallest next step.
</output_contract>
~~~

The XML tags improve clarity; they do not prevent prompt injection, guarantee truth or authorize tool actions.

## 7. Compiler Level 2 path

1. **Vision / source material:** Markdown notes with attribution and evidence labels.
2. **Quest Brief:** goal, user story, scope, non-goals, constraints and Definition of Done.
3. **Authoring specification:** a proposed YAML QuestSpec, edited by a human and versioned.
4. **Parse and validate:** convert YAML to a typed data model; validate required fields, references, units, bounds, permissions and schema version.
5. **Intermediate representation:** emit JSON contracts. Reuse `matrixgame.scenario/0.1` where it fits. Keep existing `LUMINI Model IR 0.1` for its restricted scalar formula scope. A future multiscale IR should be introduced only when concrete requirements exceed those contracts.
6. **Typed application model:** map validated data to Java records/classes or Python data classes; no direct execution of model-generated code.
7. **Simulation and tests:** deterministic runs, invariant and boundary checks, coupling tests, multi-seed sensitivity analysis.
8. **Review and release:** inspect diffs, provenance, validation results, limitations and human approval.

This preserves the existing architecture boundary: LUMINI scalar formulas, Matrixgame scenario configuration, live game state and run results remain separate artifacts linked by versioned adapters.

## 8. Suggested first multiscale experiment — later phase

Do not start with a planetary super-simulation. First complete the current Scenario IR import/export and canonical action-resolver integration tracked by issue #194.

When that foundation is stable, the smallest multiscale experiment should connect only two layers:

1. several simulated individuals with private local state;
2. one small group module receiving a declared aggregate or message stream.

Compare independent, one-way and bidirectional coupling with identical initial conditions. Test reproducibility, information loss, latency, privacy boundaries, invalid signals and whether coupling improves a clearly defined group task over a baseline.

Only after that should the project consider organisation, region, planetary and interplanetary modules. Those later scales must each have separate evidence, physical constraints and validation datasets.

## 9. Status and non-goals

- This document is an architecture proposal, not an implemented multiscale simulator.
- It does not claim that a planet or group has a scientifically established unified subjective consciousness.
- It does not replace the existing LUMINI compiler, Scenario IR, Universal Grid Lab or current PR sequence.
- Historical two-worlds / Aethel / plant-network narratives can remain useful as **FICTION / GAME WORLD** inspiration; telepathy, bio-photonic interstellar links and entropy-collapse mechanisms must not be presented as established physics.
- Public model files must not contain private personal, health, financial or third-party conversation data.

**Development principle:** Build each scale independently, connect only through explicit contracts, and let evidence—not narrative excitement—decide when the next layer is ready.


## 10. Cross-model review: boundary rules to add before coupling

A review response surfaced in the connected Mistral tab on 2026-12-06. The following points have been checked against this document and the existing draft schemas; they are design recommendations, not implemented validators.

### A. Port type and unit compatibility

Every `SignalPort` should declare a data type and, for quantities, a unit or dimension. A coupling adapter must reject a type or dimension mismatch. No silent conversion is allowed. A conversion is permitted only through a registered, versioned converter with explicit source unit, target unit, method and test coverage. Unit equality is stricter than dimensional compatibility; the contract should state which rule applies for each port.

### B. Many-to-many membership and aggregation

Agents may belong to multiple groups. That is valid and must not be erased by global deduplication. Instead, each aggregation declares its counting domain and identity key:

- group-local member count: one agent may count once in each distinct group;
- combined unique-population count: the same agent counts once across the union;
- resource flow: each contribution has a stable `contributionId` / `dedupeKey`, so replay or overlapping imports cannot count the same transfer twice.

Aggregates expose the method and missing-data handling. Private agent state is not exported by default; only the declared minimum aggregate crosses the boundary.

### C. Evidence freshness

`lastReviewed` is already required by the immune-memory catalog record. Freshness should be a separate derived status, not a rewrite of `evidenceStatus`. In the first viewer, a configurable review-age threshold (provisional default: 365 days) may flag entries for review. Apply the flag to FACT records too: facts can remain well established yet still need current source checking. Later, use source-specific review intervals where appropriate. A stale flag does not mean a claim is false.

### D. Semantic validation beyond JSON Schema

The safe-capability policy schema has `policyId` per item. JSON Schema's `uniqueItems` compares whole array items; it does not by itself guarantee uniqueness of one property across otherwise different objects. Add a semantic validator test that rejects duplicate `policyId` values. Keep `DENY_UNDECLARED_CAPABILITY` as the fail-closed default.

The first immune-memory viewer remains READ_ONLY. It must not execute imported content, trigger network access from catalog records or turn records into medical guidance.

## 11. Proposed acceptance tests for later implementation

- **T-C1 deterministic replay:** for each fixed coupling mode, identical engine/model versions, inputs, seed and action trace reproduce the same state hash. Different coupling modes are compared, not expected to produce identical results.
- **T-C2 port guard:** reject an incompatible type or dimension; accept a conversion only when a registered converter is declared and tested.
- **T-C3 capability registry:** undeclared capability is denied; duplicate `policyId` values fail semantic validation.
- **T-C4 evidence filter:** a query explicitly restricted to `FACT` excludes `FICTION`; a general query may still show FICTION with its visible label.
- **T-C5 multiscale aggregation:** five individual agents and one group module produce a declared aggregate without exporting private state; overlapping group memberships do not double-count a contribution in a combined flow.
- **T-C6 read-only catalog:** import and search do not execute content, perform network calls or mutate catalog records.

These are future tests, not current CI results.
