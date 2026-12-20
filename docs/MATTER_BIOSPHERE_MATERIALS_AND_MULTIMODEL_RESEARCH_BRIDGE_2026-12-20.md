# Matrixgame — Matter, Biosphere, Materials and Multi-Model Research Bridge

**Captured:** 20 December 2026  
**Status:** BACKLOG / research integration note  
**Implementation status:** DOCUMENTATION ONLY — no new simulation engine, schema implementation, material database or provider synchronization is claimed.  
**Primary links:** [Issue #272 — Genesis → Geometry → Dynamics → Matter](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/issues/272) · [Issue #273 — Research Signals → Evidence-aware Quest Router](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/issues/273)

> One world, many scales, one evidence-aware method: observe → model → test → compare → revise → share.

## 1. Purpose and scope

This note preserves a set of connected research directions raised during the 20 December 2026 Matrixgame session:

1. link Earth-system material cycles to the existing biosphere work;
2. connect the periodic table to a traceable material-property knowledge layer;
3. distinguish collision detection from physically specified contact, impact, deformation and thermal effects;
4. make research signals from browser sources and multiple language models more discoverable and comparable;
5. define a privacy-preserving boundary between public collective knowledge and a user's personal/social reflection model.

This is a **research map and backlog**, not a claim that the proposed systems already exist. It extends the existing Knowledge Node / Evidence Schema, Research Inbox → Quest Router, LUMINI Model IR, Causal State Engine, WorldSnapshot and Infinity Canvas. It must not create a second knowledge engine, simulation engine, compiler, social network or LLM platform.

### Epistemic and implementation labels

Keep two independent dimensions:

| Claim / knowledge status | Meaning |
|---|---|
| `FACT` | Supported by an identified source, measurement or reproducible observation; scope and date still matter. |
| `MODEL` | Equations, rules and assumptions define a representation. |
| `HYPOTHESIS` | Testable proposition not yet established. |
| `OPEN` | Missing evidence, unresolved method or unknown value. |
| `FICTION` | Intentional scenario or game rule, not a real-world claim. |

| Software status | Meaning |
|---|---|
| `PLANNED` | Described only. |
| `PROTOTYPE` | A first implementation exists with known limits. |
| `IMPLEMENTED` | The component exists in a named revision. |
| `TESTED` | Named tests have actually run and their results are recorded. |
| `VERIFIED` | Explicit acceptance criteria passed in a stated environment; this does not automatically mean scientifically validated. |

Do not collapse formal proof, numerical verification, empirical validation, source agreement and model plausibility into one “confidence” number.

## 2. Existing Matrixgame assets to reuse

The following repository work already provides the right architectural anchors:

| Existing asset | Relevance | Current boundary |
|---|---|---|
| [Issue #272 — Genesis → Geometry → Dynamics → Matter](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/issues/272) | Master research spine from foundations to matter and later Earth systems. | Its M6 milestone explicitly places broader matter / chemistry / Earth-system expansion after a reproducible first proof-to-simulation slice. |
| [Issue #273 — Research Signals → Quest Router](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/issues/273) | Capture public sources, extract claims, cross-link and route them. | New curiosity is not automatically a new active implementation task. |
| [PR #240 — Living Biosphere simulator 0.1.0](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/pull/240) | Existing educational world with seasonal moisture, biomass, nutrients and organisms. | Open draft; its model is not empirically calibrated, and persistent save/load and Canvas adapter remain absent. |
| [PR #243 — OpenAI-compatible Java chat client MVP](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/pull/243) | Existing provider-neutral starting point for compatible chat-completion endpoints. | Open draft; not yet a multi-provider orchestrator, and it does not provide streaming, tool calling, image input or automatic execution. |
| [PR #168](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/pull/168), [#174](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/pull/174), [#175](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/pull/175), [#177](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/pull/177) | Axis Mapping → Causal State Engine → Causal Graph Adapter → read-only Canvas trace view. | Open draft dependency stack; #177 still needs manual browser acceptance. Preserve its order. |
| [LUMINI compiler MVP](LUMINI_FORMULA_COMPILER_MVP_2026-11-23.md) | Typed, unit-aware scalar formulas and deterministic Model IR. | The current executable engine is restricted to `formula.scalar`; it is not yet a general dynamical-system or agent simulator. |
| [Knowledge Node and Evidence Schema](KNOWLEDGE_NODE_AND_EVIDENCE_SCHEMA.md) and [Universal Knowledge Engine](UNIVERSAL_KNOWLEDGE_ENGINE.md) | Traceable, revisable, linkable knowledge objects. | The broader knowledge engine remains a proposal; do not describe it as a deployed database. |
| [Physics A–Z Atlas](PHYSICS_AZ_ATLAS.md) and [Life to Biosphere roadmap](LIFE_TO_BIOSPHERE_EVOLUTION_AND_REGENERATIVE_AGRICULTURE_2026-12-19.md) | Learning navigation and biosphere research sequence. | Educational maps / roadmaps, not validated predictive engines. |

### Legacy collision-code audit: important boundary

The legacy `src/main/java/de/matrixgame/physics/PhysicsEngine.java` contains N-body gravity, integration and a collision routine. The current collision routine detects overlapping movable units and **merges / absorbs** them, accumulating mass and volume and using a mass-weighted velocity. It does not implement a general material-aware elastic/inelastic impact law, restitution, contact forces, deformation, fracture or heat accounting.

The same legacy engine also modifies the Newtonian gravity force with a global entropy multiplier, uses a simple semi-implicit Euler update, and contains random movement. Those may be game rules, but must not be presented as unmodified Newtonian mechanics or a reproducible scientific experiment. `Vector3D` is a reusable 3D helper, not a general-dimensional vector library.

The repository's LUMINI architecture review already records these concerns and recommends preserving the legacy code while adding tested adapters and using the smaller Matrixgame Core as the reproducible experiment base. Do not silently rewrite the legacy engine during this documentation task.

## 3. Browser and multi-model source layer

### 3.1 Browser inventory captured on 20 December 2026

The connected browser tab list exposed page metadata for these source families:

- **Language-model / AI services:** ChatGPT, Gemini, DeepSeek, Perplexity, Grok, Mistral, Qwen and Meta AI.
- **Social / community services:** X, Facebook, Reddit, Discord and WhatsApp.
- **Media and creative sources:** YouTube and SoundCloud.
- **Research / work surfaces:** Google Docs, Google Sheets, Google Colab, GitLab, a course platform and a university course landing page.

This is a **tab inventory only**. It does not establish that accounts are synchronized, that messages were read, that APIs are connected, or that the content was fully accessible. Some pages could not be read by the connected browser extension. The user's YouTube channel page visibly contained their own “Vision der zwei Welten” videos and affirmation-themed material; the screenshot and page metadata support treating these as **creator-originated creative signals**, not as evidence for cosmological or psychological claims. No full transcript analysis is claimed here.

### 3.2 Multi-model collaboration contract

Use PR #243 as a narrow starting point, after its review and integration gates. A future adapter may represent model/provider calls with the following fields:

- provider and model identifier, including version or snapshot where supplied;
- request timestamp, endpoint class and explicit user-approved purpose;
- prompt/template version and selected source IDs;
- output text or structured result, plus content-access and truncation status;
- claims extracted from the response, each with its own status and evidence;
- disagreements, unknowns and abstentions;
- human review / acceptance status.

**Comparison protocol:**

1. Ask models the same well-scoped question against the same selected source set.
2. Keep the original outputs and provenance separate.
3. Compare claims, assumptions, calculations, citations and omissions—not just writing style.
4. Verify material claims against primary sources, reproducible tests or independent measurements.
5. Preserve disagreement; model consensus is not evidence by itself.
6. Treat model output as untrusted input. Never execute generated code or publish a post automatically.
7. Keep API keys in local secret storage or an approved runtime secret manager; never commit them or include them in logs.

The goal is not to connect every social platform automatically. First support intentional source capture and export in the existing Research Inbox contract. Any direct provider API or social-platform integration must be explicit, permissioned, revocable and separately reviewed.

### 3.3 ResearchSignal routing

Use the existing routes from Issue #273:

- `ACTIVE_QUEST`: advances an existing acceptance criterion and is ready to act on;
- `BACKLOG`: valuable, but blocked by the current priority sequence;
- `WATCHLIST`: worth revisiting when better evidence or source access appears;
- `ARCHIVE`: preserved for provenance or historical context, with no active commitment.

A source record should state whether it was read in full, transcript-accessible, description-only, metadata-only or inaccessible. Do not infer the contents of a video, private feed or conversation from its title.

## 4. Personal and social model — private by default

A future personal model may help a person plan meaningful goals, identify practical constraints, learn skills, reflect on routines and discover useful opportunities for voluntary social interaction. It must not become a hidden score of a person's worth, a clinical diagnosis, a deterministic personality label or a system that tries to control other people.

Potential **user-controlled private fields** include:

- goals chosen by the user and their current priority;
- interests, skills, learning history and projects;
- self-described strengths, preferences and working conditions;
- available time, resources and practical constraints;
- optional reflection on mood, energy, focus or task completion;
- social opportunities and contact preferences that the user deliberately chooses to record.

Privacy contract:

- Local/private storage by default; no inclusion in the public repository.
- No transmission to an LLM provider unless the user explicitly selects the data and confirms the destination and purpose.
- User can inspect, correct, export or delete the private record.
- Avoid collecting third-party details; store only the minimum context needed for a user's own planning.
- Do not infer diagnoses, intentions, consent, relationship status or legal circumstances of another person.
- Never send unsolicited messages or take social actions on the user's behalf.
- No single “life score”; use plural, explainable indicators and qualitative notes, with an explicit “unknown / not measured” state.
- Rest, changing goals and declining an activity are valid choices.

The shared technical abstraction can still use **state → observation → choice → action → feedback → revision**, but human relationships are not equivalent to physical flows or machine-control loops. Consent, autonomy, context and uncertainty are first-class constraints.

No personal health history, legal information, direct-message content, relationship detail or identifiable third-party information from this session is part of this public research artifact.

## 5. Earth-system material cycles

### 5.1 Common model representation

Represent a biogeochemical cycle as a network of **reservoirs (stocks), fluxes, transformations and boundary conditions**. A first-order bookkeeping equation for reservoir `i` is:

`dS_i/dt = Σ_j F_{j→i} − Σ_k F_{i→k} + R_i`

where:

- `S_i` is a measured or estimated stock (e.g. kg C, mol N, m³ water);
- `F` is a flux per time (e.g. kg C/year, m³/day);
- `R_i` is a net internal reaction/source/sink term, defined carefully to avoid double-counting transfers already represented as fluxes.

For a closed accounting boundary, elemental mass balance should close within stated numerical and measurement tolerances. For chemical reactions, check stoichiometry and track the same conserved atoms across species. Water additionally needs phase changes and partitioning among liquid, vapour, ice, soil, groundwater and organisms.

Every model record should state:
- system boundary and spatial scale;
- stock and flux units;
- timestep and simulated duration;
- initial conditions and forcing data;
- reaction / transfer rules and stoichiometric coefficients;
- measured, estimated or assumed parameter status;
- uncertainty, missing data and provenance;
- conservation residual and its tolerance.

Cycles are coupled, but a shared graph does not mean they have identical dynamics. Start with one reservoir network and one conservation test at a time.

### 5.2 Suggested learning / modeling order

| Cycle | Main reservoirs / processes to learn | First tractable model slice |
|---|---|---|
| **Water** | Atmosphere, surface water, soil, groundwater, ice and biosphere; precipitation, interception, infiltration, runoff, evapotranspiration, recharge and phase change. | Extend the existing water-bucket prototype; close a water balance before adding more processes. |
| **Carbon** | Atmosphere, vegetation, soils, ocean and geological stores; photosynthesis, respiration, decomposition, ocean exchange, weathering and combustion. | Two- or three-reservoir carbon budget with explicit units and clearly scoped fluxes. |
| **Nitrogen** | Atmospheric N₂, reactive soil and water nitrogen, biomass; fixation, assimilation, mineralization / ammonification, nitrification, denitrification and transport. | Soil–plant–microbe teaching model with nitrogen conservation and separated chemical species. |
| **Phosphorus** | Rocks, soil, dissolved phosphate, biomass, sediments; weathering, uptake, decomposition, runoff and sedimentation. | Soil–plant–water phosphate budget; include runoff and eutrophication as a downstream water-quality concern, not as an automatic biomass bonus. |
| **Oxygen / sulfur** | Atmospheric and dissolved oxygen, mineral and biological pools, redox transformations, sulfur minerals, gases and dissolved species. | Add only after the C/N/P interfaces and reaction accounting are stable; distinguish oxygen production from oxygen consumption and redox chemistry. |
| **Molecular hydrogen (H₂)** | Geological and biological H₂ sources and sinks; microbial oxidation and links to redox and carbon metabolism. | Specialist sub-cycle at a later stage; do not confuse H₂ biogeochemistry with the water cycle or hydrogen atoms bound in water and organic molecules. |

**Important distinctions:** the hydrological cycle moves water among environmental stores and phases. A molecular H₂ cycle concerns molecular hydrogen as a chemical species and includes geological and microbial processes. The latter is a specialist research topic; some source mechanisms and their relative importance remain active research.

### 5.3 Earth / terraforming scenario boundary

A future terraforming or habitat-engineering scenario can explore conditional questions such as: “What happens to water availability, carbon storage, nutrient limitation or ecosystem stability when this parameter changes?” It must not be described as a real intervention recommendation.

Before any intervention-like conclusion, require:
- place-specific baseline observations and validated boundary conditions;
- species and habitat dependencies;
- water, energy, nutrient and material budgets;
- biodiversity, toxicity and unintended-effect checks;
- timescale and reversibility assessment;
- uncertainty / sensitivity analysis;
- legal, ethical and community review where real places or people are affected.

The existing South Hesse learning region and Living Biosphere prototype remain educational / research starting points, not proof of regional or planetary predictive capability.

## 6. Periodic table → material knowledge

The periodic table provides an elemental basis and vocabulary. It does **not** by itself define an engineering material or all of its properties.

A material record should distinguish at least:

1. **Composition:** elements, chemical formula, alloying / dopant fractions and impurities.
2. **Structure:** crystalline phase, space group or amorphous state; microstructure, grain size and defects where known.
3. **Processing history:** casting, rolling, heat treatment, sintering, additive manufacturing, ageing and surface treatment.
4. **Conditions:** temperature, pressure, environment, loading direction, strain rate and exposure time.
5. **Property measurement:** value, unit, method, specimen state, source, uncertainty and applicability range.

Candidate property families:

| Family | Example properties | Important qualifications |
|---|---|---|
| Basic / intensive | Density, molar mass, composition | State the temperature, pressure and phase where relevant. |
| Thermal / phase | Melting and boiling range, heat capacity, thermal conductivity, expansion coefficient, latent heat | Phase diagrams and mixtures may not have one sharp melting point. |
| Elastic | Young's modulus, shear modulus, bulk modulus, Poisson ratio, elastic tensor | Can be anisotropic; define crystal orientation and temperature. |
| Plastic / strength | Yield strength, tensile strength, ductility / elongation, creep | Depends on processing, microstructure, temperature and strain rate. |
| Damage / failure | Hardness (with scale and test), toughness, fracture toughness, fatigue strength, wear | Different tests measure different failure modes; hardness is not a universal substitute for toughness. |
| Electrical / optical / chemical | Conductivity, dielectric response, reflectance / absorption / colour, corrosion and chemical stability | Colour depends on illumination, surface, oxidation, thickness and measurement method. |

A machine-readable record should never store a lone number without units, conditions, method and provenance. Unknown property values should remain null / unknown rather than being invented or borrowed from a vaguely similar alloy.

**Data-source roles:**

- [NIST Chemistry WebBook](https://webbook.nist.gov/chemistry/) is useful for chemical and thermochemical reference data, including phase-transition and heat-capacity data for many substances. It is not a complete engineering-materials database.
- [Materials Project](https://materialsproject.org/) and its [API documentation](https://docs.materialsproject.org/) provide computed materials and crystal-structure properties, including elastic tensors for suitable calculations. These are computational results with method-dependent limitations; they do not supply every processing-dependent engineering property such as measured ductility, hardness or fracture toughness for every manufactured material.
- Experimental standards and material certificates remain essential for application-grade claims.

### Illustrative record shape — not a deployed schema

```json
{
  "id": "material.example.structure-and-state",
  "status": "OPEN",
  "composition": {"basis": "mass_fraction", "components": [{"element": "Fe", "fraction": 0.995}, {"element": "C", "fraction": 0.005}]},
  "structure": {"phase": null, "microstructure": null},
  "processing": null,
  "conditions": {"temperature_K": null, "pressure_Pa": null, "orientation": null},
  "properties": {
    "density": {"value": null, "unit": "kg/m3", "method": null, "source": null},
    "young_modulus": {"value": null, "unit": "Pa", "method": null, "source": null},
    "ductility": {"value": null, "unit": null, "method": null, "source": null}
  },
  "evidence": [],
  "uncertainty": "Values intentionally absent until a specific material grade and source are selected."
}
```

This example is intentionally incomplete. “Fe–C” alone is not a unique steel grade or a sufficient specification for predicting properties.

## 7. Collision mechanics and thermodynamics

### 7.1 Separate detection from response

Collision detection answers: “Are the geometric contact conditions satisfied?” Collision response answers: “What forces, impulses, deformation and energy transfers follow under a specified physical model?”

Keep these layers separate. A contact event should carry:
- object IDs and material-state references;
- contact point and normal;
- pre-impact velocities and angular velocities;
- masses / inertias and geometry;
- model version, timestep and units;
- response law and parameters;
- post-impact state and conservation residuals.

### 7.2 Level 0: rigid-body impulse baseline

For a simplified two-body impact, define the unit contact normal `n` to point from body 2 toward body 1, the relative velocity `v_rel = v_1 − v_2`, the masses `m_1,m_2`, and the coefficient of restitution `e`. For approaching bodies, `v_rel · n < 0`.

For a frictionless normal impulse, a standard idealized expression is:

`J = −(1 + e)(v_rel · n) / (1/m_1 + 1/m_2)`

The velocity changes are `Δv_1 = (J/m_1)n` and `Δv_2 = −(J/m_2)n`. The impulse is equal and opposite, so total momentum is conserved for this isolated two-body system. The normal relative separation speed after impact is `e` times the magnitude of the approach speed in this idealization.

- `e = 1`: ideal elastic normal impact; kinetic energy is conserved in the simple isolated frictionless model.
- `e = 0`: perfectly inelastic normal response; no normal rebound in this idealization.
- `0 < e < 1`: some translational kinetic energy is converted to internal energy and/or other modes not represented by the rigid-body translational state.

Momentum conservation for the isolated system is not the same as conservation of translational kinetic energy. In real materials, impact energy may enter elastic vibration, plastic deformation, heat, sound, fracture, surface damage or other degrees of freedom.

The coefficient of restitution is an **effective interaction parameter**, not a universal constant determined only by a material name. It can depend on temperature, impact speed, geometry, surface state, material pairing, shape, strain rate and experimental method.

### 7.3 Later extensions — do not skip validation levels

- **Level 1 — compliant contact:** spring / damper or another stated force-time model; validate timestep dependence, penetration and energy behavior.
- **Level 2 — friction / rotation:** tangential impulse, angular momentum, friction law and spin.
- **Level 3 — deformable / plastic bodies:** constitutive law, yield, strain, plastic work and thermal coupling.
- **Level 4 — fracture / fragmentation:** crack initiation, fracture energy, fragment generation and mass / energy accounting.
- **Level 5 — multiscale material response:** only with suitable material data and validated numerical methods; full finite-element or molecular-dynamics work is not implied by the current Matrixgame engine.

Minimum tests for Level 0:
- pair momentum conservation within tolerance;
- correct limiting cases for (e=0) and (e=1);
- no impulse when bodies are already separating;
- finite output for valid non-overlapping / touching states;
- equal-and-opposite impulse;
- invariance under swapping body labels;
- correct normal direction and no unintended tangential velocity change in the frictionless case;
- reproducibility from explicit inputs;
- energy difference explained by the chosen idealization;
- timestep and collision-order sensitivity documented for multi-contact scenes.

### 7.4 Thermodynamic bridge

The mechanical model should expose an explicit energy ledger:

`E_before = E_kin + E_rot + E_elastic + E_thermal + E_other`

and track transfers, not simply label lost kinetic energy as “entropy”. Entropy is a thermodynamic state function with a defined system and process; it is not a generic visual effect or universal multiplier for gravity.

A minimal rigid-body collision demo may report translational kinetic-energy change, but cannot claim to compute the resulting temperature rise unless it also defines heat capacity, participating mass, energy partition and an appropriate thermal model.

The Infinity Canvas should visualize the event log and energy channels read-only. Canvas geometry and colours are visualization, not the physical state.

## 8. Suggested staged roadmap

This is deliberately sequenced behind the current foundation:

| Stage | Work | Gate |
|---|---|---|
| **P0 / P1 — current** | Review and validate the existing dependency stack #168 → #174 → #175 → #177, including the manual Canvas test. | Exact branch ancestry, passing CI and human review; no bypass or automatic merge. |
| **Current draft review** | Review PR #240 biosphere and PR #243 LLM client on their own merits and complete documented manual checks. | Reproducible tests, explicit adapter contracts, privacy / secrets review and human approval. |
| **M0 / M5 of #272** | Complete a reproducible proof-to-simulation slice and a learning view. | Same assumptions / claim ID, reproducible checks and read-only Canvas projection. |
| **Backlog A** | Extend the water budget with a versioned stock/flux example and conservation fixture. | Dimensional and mass-balance tests. |
| **Backlog B** | Add one carbon / nitrogen / phosphorus reservoir model at a time. | Atom balance, stoichiometry, source provenance and parameter sensitivity. |
| **Backlog C** | Define a material-property record and one sourced example. | Grade / phase / processing / conditions specified; no fabricated property data. |
| **Backlog D** | Prototype Level 0 two-body impacts in the existing experiment core or a clearly bounded adapter. | Momentum, restitution, energy and reproducibility tests pass. |
| **Backlog E** | Connect simulation snapshots / event traces to Infinity Canvas. | Read-only view and existing Canvas contracts; no competing renderer or state engine. |
| **Later** | Couple multiple cycles, heat transfer, plasticity, fracture, agent/ecosystem feedback and scenario studies. | Each subsystem independently validated before coupling. |

Do not start all backlog items in parallel. Select one vertical slice with the highest reuse and easiest falsifiable test.

## 9. Machine discovery and model-to-model handoff

For future language models, keep the discovery path short:

1. `00_START_HERE.md`
2. `llms.txt`
3. `docs/DEVELOPMENT_ORCHESTRATION_AND_CONTINUITY.md`
4. `docs/RESEARCH_INBOX_AND_QUEST_ROUTER.md`
5. this bridge note
6. the linked source code, schemas, tests and primary references for the chosen claim.

Each new Knowledge Node should include:
- stable ID, title, type and language;
- claim status and implementation status separately;
- scope, definition, units, assumptions and conditions;
- source URLs, capture date, attribution and access status;
- relationships such as `SUPPORTS`, `CHALLENGES`, `EXTENDS`, `ANALOGY_ONLY`, `INSPIRES`, `DUPLICATES` or `CONTEXT_FOR`;
- test / proof records and exact reproducibility instructions;
- revision history and unresolved questions.

A shared schema helps models find and compare knowledge. It does not make different domains' causal mechanisms interchangeable.

## 10. References and source boundaries

Sources accessed or checked on 20 December 2026. A source supports only the claims in its scope; it does not automatically validate Matrixgame parameters.

### Earth cycles

- [USGS — The Water Cycle](https://www.usgs.gov/special-topics/water-science-school/science/water-cycle): hydrological stores, transitions and driving processes.
- [simpleclub — Wasserkreislauf](https://simpleclub.com/lessons/erdkunde-wasserkreislauf): German learning explanation of water movement through Earth-system spheres.
- [NOAA — The Carbon Cycle](https://oceanservice.noaa.gov/facts/carbon-cycle.html): carbon reservoirs and exchanges among atmosphere, ocean, living systems and geological stores.
- [NASA — Carbon Cycle](https://science.nasa.gov/earth/earth-observatory/carbon-cycle/): slow and fast carbon-cycle framing.
- [simpleclub — Stickstoffkreislauf](https://simpleclub.com/lessons/biologie-stickstoffkreislauf): nitrogen transformations and reservoirs.
- [NASA My NASA Data — Nitrogen Cycle](https://mynasadata.larc.nasa.gov/basic-page/nitrogen-cycle): nitrogen movement among atmosphere, soil, organisms and microbes.
- [simpleclub — Phosphorkreislauf](https://simpleclub.com/lessons/biologie-phosphorkreislauf): phosphorus weathering, uptake, decomposition and sediment transport.
- [Molecular Hydrogen, a Neglected Key Driver of Soil Biogeochemical Processes](https://pmc.ncbi.nlm.nih.gov/articles/PMC6414374/): review literature on H₂ production and consumption in soils; search the exact title in PubMed Central because this is a specialist and evolving topic.

### Materials and mechanics

- [NIST Chemistry WebBook, SRD 69](https://webbook.nist.gov/chemistry/): reference thermochemical and selected thermophysical data.
- [Materials Project](https://materialsproject.org/) and [API documentation](https://docs.materialsproject.org/): computational materials / crystal-property data; API access may require an account or API key.
- [OpenStax — Elastic and Inelastic Collisions](https://openstax.org/books/college-physics-2e/pages/8-3-elastic-and-inelastic-collisions): momentum and kinetic-energy distinctions in collision models.

### Matrixgame primary project references

- [Development Orchestration & Continuity](DEVELOPMENT_ORCHESTRATION_AND_CONTINUITY.md)
- [Research Inbox → Quest Router](RESEARCH_INBOX_AND_QUEST_ROUTER.md)
- [Knowledge Node and Evidence Schema](KNOWLEDGE_NODE_AND_EVIDENCE_SCHEMA.md)
- [Universal Knowledge Engine](UNIVERSAL_KNOWLEDGE_ENGINE.md)
- [LUMINI Formula Compiler MVP](LUMINI_FORMULA_COMPILER_MVP_2026-11-23.md)
- [Life to Biosphere: Evolution and Regenerative Agriculture](LIFE_TO_BIOSPHERE_EVOLUTION_AND_REGENERATIVE_AGRICULTURE_2026-12-19.md)
- [Physics A–Z Atlas](PHYSICS_AZ_ATLAS.md)

---

**Preservation note:** This document captures a research direction. It does not alter the original Matrixgame formula corpus, implement a new engine, certify a material property, validate a planetary model, synchronize social accounts or authorize automatic actions.
