# Matrixgame Evolution Lab — Life, Biospheres and Regenerative Agriculture

**Version:** 0.1.0  
**Date:** 19 December 2026  
**Status:** RESEARCH / DESIGN SPECIFICATION — BACKLOG; no new simulator or game engine is implemented here.  
**Related work:** [Planet Earth: Habitability and Evolution](PLANET_EARTH_HABITABILITY_AND_EVOLUTION.md), [Master Quest #272](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/issues/272), [Research Intake #273](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/issues/273), [Gravity Lab #269](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/issues/269).

## 1. Mission

Build an evidence-aware, long-horizon learning and simulation scenario that follows possible pathways from planetary chemistry to living systems, ecosystems, human agriculture, regenerative habitats and hypothetical extraterrestrial biospheres.

The game may use an epoch-based progression inspired by historical strategy games, but it must not imply that evolution has one predetermined path, that life inevitably appears, or that all planets should become Earth-like.

**Core design principle:** progress means expanding the capacity of living systems to persist, adapt and flourish while respecting physical, ecological and social constraints.

All content uses explicit status labels:

- `FACT`: supported observation or well-established evidence.
- `MODEL`: equations and assumptions chosen for a simulation.
- `HYPOTHESIS`: testable explanation not yet established.
- `OPEN`: unresolved question or missing evidence.
- `FICTION / GAME RULE`: intentionally invented scenario or mechanic.

## 2. Causal spine: from planetary chemistry to biospheres

The following is a teaching sequence, not a claim that the actual history of life followed a single linear route. Branches, parallel pathways, failed transitions and extinction events are first-class possibilities.

1. **Planetary formation and boundary conditions** — stellar energy, orbital and rotational dynamics, interior activity, atmosphere, water/solvents, minerals, radiation and long-term climate.
2. **Prebiotic chemistry** — available elements and compounds, geochemical energy gradients, catalytic mineral surfaces, concentration cycles, wet-dry or freeze-thaw cycles, and reaction networks.
3. **Protocell-like systems** — compartments, exchange with surroundings, primitive metabolic cycles, information-bearing polymers and catalytic functions. The order and coupling of these components remain open research questions.
4. **Heritable evolution** — systems with replication, variation and differential persistence or reproduction can enter a Darwinian evolutionary regime. Do not equate any self-organizing chemical pattern with life automatically.
5. **Early cellular ecosystems** — metabolic guilds, competition, cooperation, nutrient cycles, environmental chemistry and ecological feedback.
6. **Photosynthesis and planetary change** — energy capture, carbon fixation and (for oxygenic photosynthesis) atmospheric and oceanic oxygenation, with major consequences for other organisms and planetary habitability.
7. **Cellular complexity and symbiosis** — endosymbiosis, eukaryotic cells, multicellularity, differentiated functions and increasingly complex ecological interactions.
8. **Soils, fungi, plants and terrestrial ecosystems** — weathering, organic matter, decomposers, mycorrhizae, water and nutrient cycling, succession and food webs.
9. **Human agriculture and knowledge systems** — domestication, crop diversity, soil and water management, selective breeding, measurement, science, institutions and exchange of know-how.
10. **Regenerative infrastructure** — circular nutrient systems, controlled-environment agriculture, bioreactors, energy systems, water recovery and resilient settlements.
11. **Astrobiological branches** — compare Earth-like and alternative planetary environments, potential biospheres, possible biosignatures and non-biological alternatives. Alternative biochemistries remain hypotheses unless evidence establishes them.

Each transition needs preconditions, state changes, timescale, evidence references, uncertainty and possible failure modes. A simulation epoch is a user interface for learning, not proof of an inevitable evolutionary ladder.

## 3. Astrobiology and dynamic habitability

Habitability is not a permanent binary flag. It varies across space and time, and depends on coupled conditions such as:

- liquid solvent availability and persistence;
- usable energy sources and gradients;
- essential elements and nutrient accessibility;
- temperature, pressure, pH, salinity and radiation;
- geological and atmospheric evolution;
- duration, stability and repeated disturbance;
- the effects of life itself on its environment.

Earth is currently our only confirmed inhabited world. Most criteria are therefore extrapolated from terrestrial life. The game must separate **habitability**, **actual presence of life**, and **detection of evidence for life**.

For possible alien biospheres, permit the scenario to vary solvent, energy source, chemistry, atmosphere, gravity, radiation, substrate and biological organization. Earth-based CHNOPS biochemistry is the reference case, not a universal proof that every possible life form must use the same molecular architecture.

Biosignature assessment must compare biological and abiotic explanations in planetary context. A gas or chemical disequilibrium alone is not proof of life. Distinguish:
- environment that could support life;
- prebiotic or abiotic organization;
- candidate biosignature;
- multiple independent supporting observations;
- confirmed life (only when the evidence standard is actually met).

**Planetary protection gate:** no scenario should introduce Earth organisms to a potentially inhabited body, or return potentially contaminated material without appropriate containment and review. Planetary protection is a scientific-integrity and biosafety requirement, not merely a game penalty.

## 4. Regenerative agriculture: Earth pilot and transferable protocol

Agriculture is a managed ecosystem. A farm extracts harvestable biomass, but also changes carbon, nitrogen, phosphorus, water, soil structure, biodiversity and downstream flows. The simulation must track these flows rather than treating soil fertility as an unexplained single score.

### 4.1 General protocol

1. **Observe before intervention.** Characterize climate, rainfall, soil/substrate, texture, pH, organic matter, water availability, slope, existing vegetation, biodiversity, local constraints and the production goal.
2. **Create budgets.** Track water inputs, storage, crop uptake, evapotranspiration, runoff and drainage; and carbon, nitrogen, phosphorus and other relevant nutrient inputs, exports, recycling and losses.
3. **Choose locally adapted species and varieties.** Account for climate, season length, soil, dietary or market needs, cultural knowledge, seed availability and ecological risks.
4. **Protect the substrate.** Where appropriate, maintain organic cover, reduce damaging disturbance, manage compaction and erosion, and return suitable residues or organic matter.
5. **Diversify in time and space.** Compare rotations, intercropping, legumes, agroforestry, cover crops and different rooting depths where locally suitable.
6. **Manage pests and nutrients by evidence.** Prefer integrated pest management, monitoring, biological controls and precise nutrient application; avoid both nutrient depletion and excessive leaching/runoff.
7. **Run controlled local trials.** Use a baseline/control, replicated plots where practical, a stated intervention, time horizon and outcome measures. Record failures as useful evidence.
8. **Share and adapt.** Publish a versioned practice record with its ecological context, source, confidence, costs, risks, licenses and conditions for transfer. Another community should adapt and retest it rather than copy a recipe blindly.

FAO's Conservation Agriculture framework emphasizes minimum soil disturbance, permanent soil cover and crop diversification, complemented by locally appropriate agronomy and integrated water, nutrient and pest management. These principles are not an instruction to apply exactly the same method to every climate or soil.

### 4.2 Measures of success

Use hard safety/ecological floors plus multi-objective comparison. Candidate measures include:

- usable crop yield and nutritional quality;
- water productivity and groundwater sustainability;
- soil organic carbon and soil structure;
- erosion, runoff and nutrient leakage;
- nitrogen and phosphorus balance;
- biodiversity and habitat quality;
- pest and disease pressure;
- greenhouse-gas and lifecycle impacts;
- energy, materials, labor and economic viability;
- resilience across drought, heat, flood and seasonal variability.

Use the existing Pareto-frontier helper in `matrixgame_science/collective.py` to identify non-dominated management options. Pareto analysis does not determine moral priorities or enforce ecological limits by itself; hard minimum thresholds and uncertainty ranges must be explicit.

A positive-sum result is not defined as unlimited material growth. It means an intervention raises one or more useful outcomes without pushing other essential systems below their safe or agreed floors, and with costs and benefits fairly accounted for.

### 4.3 Evidence caution

A 2026 global meta-analysis covering 2,975 paired yield/topsoil-carbon observations from 510 publications found that strong simultaneous gains in both yield and topsoil carbon occurred in only a minority of observations. Outcomes depended on crop, practice and environmental context. This is a reason to simulate and test locally, not a reason to abandon conservation practices.

Mycorrhizal networks should be represented as ecological interactions and potential transport pathways. Do not automatically model them as altruistic tree-to-tree communication: carbon transfer has been observed, but its net ecological significance, magnitude and pathways remain debated.

## 5. Off-world food systems and resource loops

The Moon and Mars are not ready-made farmland. Regolith, pressure, radiation, temperature, gravity, water accessibility, energy supply and nutrient availability create different engineering constraints from terrestrial agriculture.

For space habitats, separate two coupled domains:

- **ISRU (in-situ resource utilization):** acquiring and converting local ice, atmospheric gases, regolith and minerals.
- **BLSS (bioregenerative life support):** recycling internal water, gases and nutrients; using plants, algae and microbes for food, oxygen/carbon-dioxide management and waste processing.

No individual biological module closes every life-support loop. A habitat needs coupled physical, chemical and biological systems, energy input, spare capacity, contamination controls and failure recovery. The NASA/CSA/DLR Lunar Agriculture Module ground demonstrator is a current research direction for controlled-environment crop growing, not evidence that lunar farming is already operational.

## 6. Simulation architecture — reuse, do not duplicate

This quest is a domain model and scenario layer. It must reuse existing project infrastructure:

- `matrixgame_science/biology.py`: current discrete replicator-step toy model; do not present it as a complete ecosystem model.
- `matrixgame_science/collective.py`: current Pareto-frontier helper for multi-objective comparisons.
- Existing chemistry/enzyme kinetics, physics, units and mathematics modules where their assumptions apply.
- Existing LUMINI formula compiler and Model IR for typed, versioned formula inputs.
- Existing Causal State Engine for deterministic transitions and event traces.
- Existing Java game/QuestSystem for mission progression.
- Existing WorldSnapshot and Infinity Canvas for read-only inspection and visualization.
- Existing Knowledge Node / Evidence Schema and Research Inbox for evidence provenance and source routing.

Do not create another game engine, quest engine, causal engine, physics solver or Canvas renderer.

### 6.1 Candidate domain records

- `PlanetEnvironment`: gravity, atmosphere, temperature, radiation, solvent, geology, energy boundary conditions.
- `HabitatState`: spatial area/cell, time, local environmental ranges and uncertainty.
- `ResourcePool`: water, carbon, nitrogen, phosphorus, minerals, biomass and usable energy, with units.
- `MaterialFlux`: source, destination, amount, unit, process and time interval.
- `OrganismGuild`: functional traits (e.g. producer, decomposer, fixer, consumer), not a claim that all members are identical.
- `Interaction`: predation, competition, mutualism, parasitism, symbiosis or inhibition with explicit rate/condition assumptions.
- `LifeTransition`: trigger, preconditions, state changes, evidence, uncertainty and possible alternative pathways.
- `FarmPlan`: species/crop schedule, operations, water and nutrient inputs, residue/cover practices and costs.
- `ExperimentRecord`: baseline, intervention, sampling design, measurements, uncertainty and provenance.
- `WorldSnapshot`: canonical versioned state shared by console, JSONL and Canvas.

Every numeric quantity needs a unit, time basis, spatial basis, source or parameter provenance, and explicit status (measured, estimated, assumed, or synthetic).

### 6.2 Conservation and causality

For each simulated step, report resource balance residuals. For example:

`stock_next = stock_current + inflows - outflows + internal_transfers + external_sources - external_sinks`

Internal transfers must cancel at the whole-system boundary. Energy inputs and dissipation are accounted for separately from conserved material elements. The model must not create carbon, nitrogen, phosphorus or water merely because an agent has discovered an upgrade.

Causal edges show declared computational dependencies, not proof that the same causal relation has been established empirically in nature. Empirical causal claims require appropriate measurements, experiments or validated literature.

## 7. First executable vertical slice

Start with one deliberately small terrestrial field-patch model, not an entire planet:

- one bounded plot and one seasonal time interval;
- water storage and losses;
- mineral nitrogen and plant-available phosphorus pools;
- soil organic carbon and plant biomass;
- ground cover and one simple decomposition/recycling pathway;
- two or three contrasting crop/cover plans;
- one baseline plus documented interventions;
- deterministic seed and reproducible RunManifest;
- material-balance tests and plausible parameter ranges;
- uncertainty and sensitivity runs once the deterministic baseline is stable.

The first version can be a transparent process model rather than a detailed mechanistic soil simulator. It must state what it omits (for example, full microbial diversity, hydrological heterogeneity, complex weather, pests and spatial nutrient transport).

After that slice is tested, add an alternative planetary boundary-condition scenario. It should reuse the same interfaces where appropriate, but must not assume Earth crops or terrestrial life will function on another world.

## 8. Game design: epochs, branches and collective quests

The player does not conquer a planet. The player learns to model and sustain a world.

- **Discovery quests:** identify processes and distinguish observations from hypotheses.
- **Experiment quests:** test a change against a baseline and report uncertainty.
- **Systems quests:** connect energy, water, materials, organisms and environment.
- **Cooperation quests:** share verified knowledge and adapt it to a new context.
- **Resilience quests:** survive disturbances without collapsing essential resource or biodiversity floors.
- **Astrobiology quests:** assess habitability, biosignatures and abiotic alternatives while respecting planetary protection.

Unlocks should represent validated capabilities: better sensors, measurement protocols, seed selection, nutrient recycling, storage, controlled environments, models and communication—not magic resource generation.

A knowledge transfer to a different region, culture, species or planet succeeds only after adaptation and local validation. The record should explain why a practice is expected to transfer, what differs, and what new evidence is required.

## 9. Development sequence and definition of done

This document remains **BACKLOG** until the existing P0/P1 engineering stack is resolved. In particular, keep the current open draft dependency chain intact and review it in order; do not merge or bypass a parent just to start the biology game.

Later milestones:

1. Evidence audit and domain vocabulary.
2. One field-patch material-balance model in Python with tests.
3. Matching typed Model IR / LUMINI representation.
4. Java implementation or adapter with parity tests against the reference model.
5. Reproducible WorldSnapshot and event trace.
6. Read-only Infinity Canvas view: timeline, resource stocks, flows, biodiversity indicators, uncertainty and Pareto alternatives.
7. One playable regenerative-agriculture quest.
8. Additional evolutionary epochs and off-world branches only after the first slice is reproducible.

**Definition of done for the first slice:** clean build; repeatable run; tested material balances; declared units and assumptions; provenance for parameters; baseline comparison; visible failure cases; clear separation of measured facts, model outputs and game rules.

## 10. Research references

- FAO, [Conservation Agriculture](https://www.fao.org/sustainable-agricultural-mechanization/areas-of-work/conservation-agriculture/en) — soil cover, low disturbance, crop diversification and local adaptation.
- FAO, [Soil organic cover in practice](https://www.fao.org/conservation-agriculture/in-practice/soil-organic-cover/en) — cover-crop benefits and water-competition caveats.
- Encarnation et al. (2026), [Sustainable agriculture creates management trade-offs, not conflicts, between crop productivity and soil carbon storage goals](https://doi.org/10.1016/j.scitotenv.2026.181438).
- Preiner et al. (2020), [The Future of Origin of Life Research: Bridging Decades-Old Divisions](https://pmc.ncbi.nlm.nih.gov/articles/PMC7151616/).
- Abramov et al. (2026), [A Hadean timeline for the emergence of the RNA World](https://www.nature.com/articles/s41467-026-76978-3) — a model-based timing proposal, not an established date for abiogenesis.
- NASEM (2019), [Dynamic Habitability: Coevolution of Life and Environment](https://www.nationalacademies.org/read/25252/chapter/4).
- NASEM (2023), [Origins, Worlds, and Life: A Decadal Strategy for Planetary Science and Astrobiology 2023–2032](https://www.nationalacademies.org/read/26522/chapter/15).
- NASA (30 Sep 2026), [NASA, International Partners Advance Work on Space Crops](https://science.nasa.gov/science-research/biological-physical-sciences/nasa-international-partners-advance-work-on-space-crops/).
- NASA, [Planetary Protection](https://science.nasa.gov/planetary-science/astrobiology/planetary-protection/).
- Henriksson et al. (2023), [Re-examining the evidence for the mother tree hypothesis](https://doi.org/10.1111/nph.18935).
- Klein et al. (2023), [Belowground carbon transfer across mycorrhizal networks among trees: Facts, not fantasy](https://pmc.ncbi.nlm.nih.gov/articles/PMC10751480/).

**Project motto:** Make the world-model more accurate, the living system more resilient, and the knowledge easier to share — without pretending that one planet, species, culture or strategy has all the answers.
