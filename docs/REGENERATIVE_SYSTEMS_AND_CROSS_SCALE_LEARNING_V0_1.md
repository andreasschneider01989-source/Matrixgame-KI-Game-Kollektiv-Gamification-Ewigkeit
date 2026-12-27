# Matrixgame — Regenerative Systems & Cross-Scale Learning v0.1

**Date:** 2026-12-27  
**Status:** synthesis specification + reference prototype  
**Implementation:** in-memory Python event journal/checkpoint policy; JSON Schema and SQLite reference schema. No deployed multi-agent service, biological simulator, medical system, or always-on runtime is claimed.

## 1. Purpose

This module connects selected ideas from molecular biophysics, cell biology, neuroscience, psychology, social systems, scientific method and regenerative engineering. It extends—not replaces—the existing Universal Knowledge Engine, Knowledge Node and Evidence Schema, Research Inbox → Quest Router, Matrixgame Science Library, LUMINI Model IR, Collective Escalation Network and opt-in learning/karma protocols.

A useful cross-domain design motif is:

**structure → signal → processing → action → feedback → adaptation → repair / regeneration**

This is a design pattern, not a universal biological law. Each domain keeps its own mechanisms, variables, scales, units, boundary conditions and evidence requirements. Similar control-flow shapes do not prove that cells, neurons, people, communities and AI agents work by the same mechanism.

## 2. Source coverage and evidence boundaries

| Source | Material available | Use and limitation |
|---|---|---|
| [The Body: What Sex Really Does to Body and Psyche](https://www.youtube.com/watch?v=df-vrM9RPTU), Secretos del Cuerpo, 2025-02-04 | Description/topic summary, not full transcript | Treat dopamine, oxytocin, endorphins, immunity, cardiovascular health and longevity as topics/claims to check individually. |
| [Our Brain — Structure and Function](https://www.youtube.com/watch?v=KsUc_VCSYeM), Neurologie mit Dr. Janis, 2023-01-29 | Description and section outline | Introductory anatomy index; not a source for detailed localization or clinical conclusions. |
| [Psychology Full Course for Beginners](https://www.youtube.com/watch?v=u9d1NVn1Og8), Accounting Guy | Long transcript supplied | Introductory framework for behavior, scientific method, brain, perception, learning, memory, development, motivation, emotion, personality, social psychology and mental health. |
| [This Physics Rule Built Biology’s Language](https://www.youtube.com/watch?v=iuf5BK-bgGM), NanoRooms | Long transcript supplied | Introductory account of molecular interactions, DNA, protein recognition and DNA→RNA→protein; some explanations are simplified. |
| [The Human Body: The Fascinating World of Cell Regeneration](https://www.youtube.com/watch?v=pLFROEHkC2o), Secretos del Cuerpo | User-provided Spanish auto-transcript | Source report for cell-cycle checkpoints, tissue repair, regeneration, sleep, nutrition, movement, stress and regenerative medicine. Captions are noisy; claims require qualification. |
| [Emergent Complexity](https://www.youtube.com/watch?v=0HqUYpGQIfs), Emergent Garden | Open-tab metadata/channel description | Watchlist signal for artificial life, AI and emergence; no transcript-level claims imported. |
| [Statistics and Probability: Full Course](https://www.youtube.com/watch?v=CuT94RZovQU) | Open-tab metadata only | Watchlist for measurement, uncertainty, probability and inference; no transcript-level claims imported. |
| [Eukaryotic Transcription](https://www.youtube.com/watch?v=HZAmbbTcQ3M) | Open-tab title/metadata only | Watchlist for gene regulation; no uninspected claim imported. |

The source's upload date is not the date of every underlying study. A video description is not a full transcript; a transcript is not independent validation. Claims are scoped and kept distinct from external scientific references.

## 3. Cross-scale map

| Scale | Main interactions | State/process | Observable output | Candidate adapter |
|---|---|---|---|---|
| Molecular | charge distribution, geometry, solvent, concentration | bonds, non-covalent interaction, self-assembly, molecular recognition | conformation, binding, reaction rate | MolecularInteractionModel |
| Cellular | DNA/RNA/proteins, nutrients, signals, damage | expression, cell cycle, repair, senescence, apoptosis | division, differentiation, repair, cell death | CellStateModel |
| Tissue/organ | cell populations, matrix, blood supply, mechanics | remodeling, immune response, regeneration or scarring | tissue function and recovery | TissueRepairModel |
| Nervous system | sensory input, neural and endocrine signals | perception, attention, memory, learning, regulation | behavior and physiological response | NeuroCognitiveModel |
| Individual | needs, goals, history, context, resources | appraisal, motivation, emotion, decision | chosen action and consequences | ChoiceQuestAdapter |
| Social | messages, norms, roles, trust, resources, consent | coordination, negotiation, cooperation, conflict | agreements, participation, shared outcomes | CommunicationCoordinator / EscalationRouter |
| Ecological/collective | energy, materials, habitat, information, rules | feedback, adaptation, selection, governance | resilience, sustainability, emergent patterns | WorldStateEngine / ResourceFlowModel |
| AI simulation | observations, prompts, tools, grants, state history | inference, planning, tool calls, review | proposals, code, simulated actions | scoped agent adapters |

This is a compositional model, not strict reductionism. A molecular model alone cannot predict a person's decision or a society's future. Higher-level outcomes need domain-specific variables, institutions, history and boundary conditions.

## 4. Molecular principles

The NanoRooms transcript is useful as a first intuition, with these refinements:

- **Covalent bonds:** atoms share electron density. They are chemical bonds, not merely another weak intermolecular attraction.
- **Ionic/electrostatic interactions:** full or partial charges interact; solvent and ions screen and reshape effective interactions.
- **Permanent dipoles:** uneven charge distributions create molecular polarity and orientation-dependent interactions.
- **Induced dipoles / dispersion:** fluctuating electron distributions produce London dispersion contributions.
- **Hydrogen bonds:** directional, geometry-dependent interactions; they are not adequately described by a simple fixed-strength ranking in all environments.
- **Hydrophobic effect:** not a simple pairwise force. It is an emergent solvent/free-energy effect involving water organization around non-polar surfaces.
- **Molecular recognition:** binding depends on shape, flexibility, solvation, desolvation, entropy, electrostatics and multiple contacts—not charge complementarity alone.

DNA has complementary A–T and G–C pairing, with two and three canonical hydrogen bonds respectively. Base stacking is also a major stabilizing contribution. The negatively charged phosphate backbones repel; counterions and solvent influence effective electrostatics. The double helix is not explained by one attractive force or by a simplistic claim that twisting only separates like charges.

The transcript's protein-binding example is a useful recognition analogy, but a receptor does not "know" its ligand through charges alone. Geometry, local flexibility, hydrogen bonding, electrostatics, hydrophobic contacts, solvent and entropic contributions all matter.

The introductory information-flow map is **DNA → RNA → protein → cellular function**. Transcription and translation involve intermediate components and regulation. Promoter binding depends on DNA sequence and shape, transcription factors, chromatin accessibility and cellular context. A mutation can increase, reduce or otherwise alter transcription; there is no universal monotonic rule.

## 5. Regeneration as quality control and recovery

The cell-regeneration transcript highlights several real themes: cell populations coordinate specialized roles; DNA replication and division are regulated; damage checkpoints can pause progression; repair may be attempted; senescence or apoptosis can follow severe damage; tissue repair uses immune cells, fibroblasts, extracellular matrix, progenitors and remodeling; regenerative capacity varies substantially by tissue, age and species.

Important qualifications:

- Adult/somatic stem cells are generally tissue-associated and have more restricted differentiation potential than pluripotent embryonic or induced pluripotent stem cells. "Can become any cell" is not a safe general description of adult stem cells.
- Liver mass restoration after resection is compensatory growth/remodeling, not the regrowth of a removed piece with identical original architecture.
- Skin turnover varies by layer, anatomical location, age and physiological conditions; a universal monthly renewal rate is too simple.
- Adult human cardiac regeneration is limited. Progenitor-cell research is not proof that the adult heart can reliably regenerate clinically meaningful lost muscle.
- Telomere shortening is one of several cellular aging processes, not a single complete explanation of organismal aging.
- Exercise, sleep, nutrition and stress management support health, but the transcript does not justify claims that one routine reverses aging or guarantees cellular rejuvenation.
- Stem-cell therapies, gene editing, bio-printing and organ engineering differ greatly in clinical maturity. A futuristic possibility must not be represented as an available treatment.

**Matrixgame translation:** a well-designed subsystem needs a checkpoint before unsafe state transitions; a recoverable defect may pause for repair; a critical or irreversible defect should stop; a conflict of interest should route to an independent reviewer. The Python checkpoint function only returns a route recommendation—it does not perform repair, diagnosis, adjudication or resumption.

## 6. Psychology, decisions and social systems

The psychology transcript offers a useful integrated frame:

**biology + mental processes + learning/experience + social environment → behavior**

Operational sub-processes include:
- sensation detects physical information; perception interprets it using context and expectation;
- attention allocates limited processing resources;
- learning changes knowledge or behavior through experience and feedback;
- memory involves encoding, storage and retrieval and can be reconstructed or interfered with;
- motivation initiates, directs and sustains goal-directed behavior;
- emotion includes physiological response, subjective experience and expression;
- personality describes relatively enduring tendencies, not fixed destinies;
- social influence includes norms, conformity, obedience, persuasion and attribution.

For the Matrixgame, a decision record should capture observed context, chosen goal, available options, expected benefits/costs, uncertainty, reversible next step and later outcome. Keep observation separate from interpretation. Do not infer another person's motives from a delayed response or a single message; do not score people or relationships by responsiveness, silence or perceived loyalty.

Scientific safeguards: correlation is not causation; identify confounders and selection effects; distinguish within-person change from between-person differences; predefine measurements where possible; preserve negative results; use independent sources and counter-hypotheses. Repeated outputs from models sharing the same sources are not independent corroboration.

### Sexual health and consent

Use a broad sexual-health frame: physical, emotional, mental and social wellbeing, respect, safety and free consent. The video description raises plausible areas for research but does not establish that sex automatically improves immunity, extends life or produces a fixed neurochemical response. Wellbeing correlations can be bidirectional and confounded. In the social-quest layer, affection, intimacy, dating and family goals remain voluntary, mutual and non-instrumental; no XP or reward can be conditioned on another person's consent or response.

## 7. Evidence contract

Reuse the existing Knowledge Node and Research Signal contracts. For each important claim record:

- stable ID, exact wording, domain, scope, population/material, unit and time period;
- epistemic status (FACT, MODEL, HYPOTHESIS, OPEN, FICTION, or the existing signal-level statuses);
- source, primary source where available, publication date, access date, methods and license;
- supporting and challenging evidence, counter-hypotheses and known confounders;
- uncertainty, replication status, version and next falsifiable test.

Keep scientific claim status separate from software status (PLANNED, PROTOTYPE, IMPLEMENTED, TESTED, VERIFIED). A passing unit test confirms only the tested software behavior, not an external scientific model. Never promote evidence because multiple LLMs repeat an unsupported claim.

## 8. Static and dynamic persistence

### 8.1 Static, version-controlled assets

GitHub is appropriate for source code, schemas, documentation, module manifests, migrations, deterministic synthetic fixtures, test cases and non-sensitive result summaries. Each model manifest should identify model ID/version, domain/scale, equations or code references, units, assumptions, source references, parameter-set version, license and implementation/evidence status.

### 8.2 Dynamic runtime state

Do **not** use Git commits as a live database for every unit movement, neural tick, chat event or simulation frame. Use a runtime data store with:

- append-only event records (event ID, aggregate ID, sequence, type, timestamp, payload, schema version, source, idempotency key and visibility);
- periodic state snapshots (aggregate, sequence, state, code/schema version, timestamp and checksum);
- deterministic reducers/replay for rebuilding a state;
- validation/run manifests (code version, input references, parameters, random seed, environment, output hashes and test results);
- retention and privacy policy per data class.

The included SQLite schema is a local reference implementation. A shared concurrent service may later use PostgreSQL or another transactional database. Large immutable snapshots, datasets and render outputs may use object storage with content hashes and a manifest. Add a message queue/event bus only when measured throughput and concurrency justify it.

### 8.3 Reproducible simulation time

Keep simulation tick/time separate from wall-clock and human event time. Store seeds and numerical parameters. High-frequency state can be compacted into periodic snapshots and meaningful transitions; raw frame-level logs are needed only when a specific replay or audit requires them. Define ordering per aggregate, not by assuming a single global clock.

### 8.4 Privacy and least privilege

Public repository assets may include generic docs, code, schemas, synthetic fixtures and aggregated non-sensitive results. Do not place private health records, intimate or relationship logs, private messages, third-party personal data, raw sensitive telemetry or credentials in public files. Personal clinical and social quests belong in the private chat/calendar or another private store with explicit retention and access controls.

Agent grants default to read, summarize, classify, research, draft and test. External messages, account changes, payments, publication and consequential acts require explicit scoped authorization and any required per-action approval. Silence is never consent. Non-response, pause and rest never create penalties.

## 9. Reusable adapters and contracts

These are proposed boundaries; only the event-journal/checkpoint prototype and declared schema/SQL are implemented in this slice.

- KnowledgeNodeAdapter: maps claims/concepts to the existing Knowledge Node schema.
- ResearchSignalAdapter: imports selected source/tab metadata into the existing Research Inbox.
- ModelManifest: declares model ID/version, scale, units, assumptions, references and status.
- StateJournal: append-only events with sequence/idempotency validation.
- SnapshotStore: stores versioned state snapshots and hashes.
- ProjectionReducer: deterministic event-to-state projection.
- CheckpointPolicy: pure evaluation that returns continue, pause, independent-review, safe-stop or needs-evidence.
- QuestAdapter: maps verified learning goals to voluntary micro-quests.
- ScopedAgentAdapter: enforces least privilege and human approval around external side effects.

Do not create a second knowledge graph, formula compiler, research inbox or universal reward currency. Extend existing contracts and reuse stable concept IDs already present.

## 10. Training data and learning quests

Build teaching material as **small, labeled examples**, not as a dump of user conversations. A reusable six-record synthetic JSONL fixture now lives at `matrixgame-protocol/cross-scale-training-examples.jsonl`, validated against `matrixgame-protocol/cross-scale-training-example.schema.json`. GitHub Actions validates each record. These are transparent instructional fixtures, not a validated scientific corpus or an automatically suitable fine-tuning dataset.

1. a synthetic molecular interaction graph (charges, geometry, solvent context, bond/interaction type);
2. a synthetic cell-cycle state machine (damage detected → pause → repair result → continue or stop);
3. a simple cognition/decision trace (stimulus → appraisal → option comparison → user-chosen action → outcome);
4. a social coordination example (consent, availability, alternative, graceful pause; no person score);
5. an event-journal replay fixture (initial state, ordered events, snapshot, expected output).

Each item should include source, scope, epistemic label, intended teaching objective, expected answer, common misconception and test. Do not train on private chats or medical details. The current example is synthetic game state only.

Suggested quests:
- **Cross-scale map:** link one molecular claim, one cell checkpoint and one software gate; identify which links are analogy-only.
- **Reproducible world state:** replay synthetic events from a seed and compare replayed vs snapshot-derived state.
- **Scientific method:** convert one video claim into a measurable, falsifiable hypothesis with a counter-hypothesis.
- **Social participation (private):** choose one low-pressure real-world community opportunity; attendance/listening is a complete first step, with an easy exit and a Plan B.
- **Clinical coordination (private):** organize existing ADHD assessment documents and ask the qualified practice for exact outstanding steps, cost and prescribing consultation. No guarantee of medication or timetable.

## 11. Roadmap

**0.1 — current slice:** synthesis document, schema/example, SQLite reference schema, dependency-free event journal, deterministic replay, checkpoint routing and unit tests.

**0.2 — next:** integrate the protocol into the shared validation workflow; add JSON Schema semantic validation, checksum utilities, migration tests and a deterministic sample replay CLI.

**0.3 — later:** connect model manifests to LUMINI Model IR and existing Knowledge Node IDs; provide a read-only inspector for static and dynamic state.

**0.4 — later:** benchmark event volume, snapshot frequency, replay time, storage cost and adapter interoperability before choosing a shared runtime architecture.

Acceptance requires that a contributor can reproduce the example, run tests, inspect provenance, distinguish model from evidence, and identify which data must never be published.

## 12. References and source links

- [NanoRooms — This physics rule built biology’s language](https://www.youtube.com/watch?v=iuf5BK-bgGM)
- [Accounting Guy — Psychology Full Course](https://www.youtube.com/watch?v=u9d1NVn1Og8)
- [Secretos del Cuerpo — Cell regeneration documentary](https://www.youtube.com/watch?v=pLFROEHkC2o)
- [Secretos del Cuerpo — Sexual health documentary](https://www.youtube.com/watch?v=df-vrM9RPTU)
- [NIH — Stem Cell Basics](https://stemcells.nih.gov/info/basics/stc-basics)
- [WHO — Sexual health](https://www.who.int/health-topics/sexual-health)
- [Nature Reviews Cardiology](https://www.nature.com/)
- Existing project contracts: docs/UNIVERSAL_KNOWLEDGE_ENGINE.md, docs/KNOWLEDGE_NODE_AND_EVIDENCE_SCHEMA.md, docs/RESEARCH_INBOX_AND_QUEST_ROUTER.md, matrixgame-protocol/research-signal.schema.json, matrixgame_science/README.md.

---

*Wissen verbinden. Unterschiede bewahren. Zustände reproduzierbar machen. Menschen Autonomie lassen. Systeme reparierbar bauen.*


## 13. Matrixgame-wide synthesis from the current research workspace

**Scope of this addendum (2026-12-27):** I inspected the accessible project-related browser tabs, selected transcript excerpts, the visible outline of the long-running Matrixgame journal, current repository contracts and the related Knowledge Forge notes. The journal tab exposed an outline rather than its complete body. ChatGPT pages were blocked by the browser's access policy. Private messaging and social-network tabs were intentionally excluded. This is therefore a source-bounded synthesis, not a claim that every historical conversation or open tab was completely read.

### 13.1 The cross-scale map

The most useful unifying structure is not one giant theory. It is a set of domain-specific models connected by explicit, typed interfaces:

| Layer | Questions | Matrixgame connection |
|---|---|---|
| Logic and mathematics | What follows from definitions, axioms, constraints and units? | LUMINI compiler, Model IR, Cognitive Lab, proof/model review quests |
| Information and language | How are observations encoded, concepts named and instructions interpreted? | LUMINI human-language layer, SignalFrame, ConceptFrame, Research Signal |
| Physics and chemistry | What states, interactions, conservation laws and boundary conditions apply? | Gravity Lab, Chemistry Lab, Grid Physics, Run Manifest |
| Molecular and cellular biology | How do molecular interactions, gene expression, energy conversion and cell-state transitions work? | Molecular/cell model adapters, regenerative-state protocol |
| Organisms and ecosystems | How do resources, energy, habitats, adaptation and recovery interact across time? | Evolution Lab, Gaia Commons, Life & Energy, ecological resource ledgers |
| Cognition and learning | How do attention, retrieval, feedback, memory and transfer support a task? | Knowledge Forge, Training Ledger, Cognitive Lab, Learning Quests |
| Social and collective systems | How do consent, trust, roles, cooperation and governance shape shared outcomes? | CollectiveNodes, Choice Guard, Communication Coordinator, contribution review |
| Games and AI systems | How can humans and agents act under the same rules and learn from comparable outcomes? | Q279 shared world, Infinity Canvas, Go Strategy Lab, tactical and evolution agents |

The layers are connected, but not interchangeable. An energy budget in a cell, compute budget in an AI agent, attention budget in a learner and resource budget in an ecosystem may be compared as *design abstractions*; their physical units and causal mechanisms must not be conflated.

### 13.2 A single knowledge-to-play pipeline

Use existing Matrixgame contracts to connect research, models, code, runs and teaching:

`ResearchSignal → SourceObservation → Claim / Evidence → ConceptFrame → ModelManifest / Model IR → Engine Adapter → RunManifest + EventJournal → Validation / Review → Learning Quest → New ResearchSignal`

This is a proposed routing of existing records, not a new parallel database or compiler. Each stage should preserve stable IDs and provenance. A research item may be archived, challenged or routed to an existing issue without automatically becoming a project or changing implementation priorities.

**Causal and logical relation discipline**

Use different relation semantics rather than a generic arrow called `causes`:

- `derived_from`, `supports`, `contradicts`, `part_of`, `requires`, `implemented_as`, and `tested_by` connect provenance, logical dependency and software implementation.
- `state_transition` describes a deterministic or rule-governed software state change.
- `causes_within_model` is permitted only when the model, variables, parameters, time scale and boundary conditions are explicit.
- An empirical causal claim requires suitable study design, temporal ordering, confounder analysis and evidence appropriate to the domain.
- `analogy_to` marks a useful design comparison that is **not** evidence of shared mechanism.

For example, a cell-cycle checkpoint and a software validation gate can inspire similar pause/repair/stop patterns. This is an engineering analogy, not a claim that software and cells repair themselves by the same biological process. Likewise, a simulated relationship between two variables is not proof of real-world causation.

### 13.3 Concrete science connections from the accessible tabs

**Cellular energy and system budgets.** The accessible biology transcripts followed glucose through glycolysis and oxygen through mitochondrial respiration. The standard teaching chain is: glycolysis occurs in the cytosol and yields, per glucose, two pyruvate, net two ATP and two NADH; subsequent aerobic metabolism transfers electrons through the respiratory chain, builds a proton gradient and uses ATP synthase for oxidative phosphorylation. Oxygen is the terminal electron acceptor in the aerobic electron transport chain. Use OpenStax as the checked instructional reference, not a video transcript alone: [Glycolysis](https://openstax.org/books/biology-2e/pages/7-2-glycolysis), [Oxidative Phosphorylation](https://openstax.org/books/biology-2e/pages/7-4-oxidative-phosphorylation) and [Regulation of Cellular Respiration](https://openstax.org/books/biology-2e/pages/7-7-regulation-of-cellular-respiration).

**Molecular information and cellular function.** The genome and molecular-biology tabs provide a natural learning path from DNA sequence and regulation, through transcription and RNA, to protein structure, molecular recognition and cell function. The model must preserve intervening processes and context: sequence alone does not determine every phenotype, and molecular recognition is not explained by charge complementarity alone. Link the path to the existing chemistry, molecular-interaction and biology work rather than flattening it into one universal formula.

**Synthetic-cell engineering.** The University of Minnesota reported SpudCell on 1 July 2026: a chemically assembled synthetic cell system with genome replication, resource uptake, growth and division. The university account describes a 90-kbp genome split across seven plasmids and emphasizes that substantial engineering and standardization work remains. The associated bioRxiv paper is a preprint; treat the result as an important proof-of-concept, not as a mature, self-sufficient organism or a deployed medical technology. Sources: [University of Minnesota research brief](https://twin-cities.umn.edu/news-events/worlds-first-synthetic-cell-complete-life-cycle-could-revolutionize-biological) and [the preprint](https://www.biorxiv.org/content/10.64898/2026.07.01.735724v1).

**Life-cycle reversal and regeneration.** A Cell paper published 10 December 2026 investigated reverse development in the hydrozoan *Turritopsis dohrnii*. Its abstract reports somatic-cell transdifferentiation and coordinated genome/epigenome/transcriptome reprogramming during the reverse life cycle. This is a species-specific biological finding. It does not show that humans can reproduce the process, reverse organismal aging or obtain a clinical treatment from it. Reference: [PubMed record, Cell (2026), DOI 10.1016/j.cell.2026.10.048](https://pubmed.ncbi.nlm.nih.gov/43166466/). The open video about the “immortal jellyfish” is a learning prompt; the paper is the more suitable scientific source.

**Learning science.** A 2026 three-level meta-analysis of 53 classroom studies and 7,303 learners reported average effects for retrieval practice, distributed practice and interleaving, while also finding meaningful moderators. The practical conclusion is not “one teaching method fits everyone”; it is to use retrieval, spacing and mixed practice when the underlying cognitive task and feedback support them, then measure delayed retention and transfer. Reference: [Meta-analysis in Educational Psychology Review (2026)](https://link.springer.com/article/10.1007/s10648-026-10225-5); background review: [The science of effective learning with spacing and retrieval practice](https://www.nature.com/articles/s44159-022-00089-1).

The accessible “Human 2.0” video is best treated as a scenario horizon for electronics, programmable biology and AI—not as evidence that any particular enhancement will be safe, effective, affordable or available by a predicted year. Future technology quests should store probability, source date, uncertainty, trial stage and counterevidence separately.

### 13.4 Cross-project combinations worth testing

1. **Energy Relay Quest:** teach glucose → glycolysis → pyruvate → respiratory chain → ATP with a visual flow ledger. Learners predict where a process occurs, track matter and energy separately, then explain why ATP is a usable transfer currency rather than a free energy source.
2. **Cell Checkpoint ↔ Software Gate:** compare cell-cycle quality-control states with Matrixgame validation states. Label the connection `analogy_to`; test pause, repairable error, unrecoverable error, review and safe-stop transitions in the existing regenerative event journal.
3. **Genome-to-Function Quest:** connect sequence, transcription, translation and protein function to the existing LUMINI concept/term pipeline and Chemistry Lab. Require one source, a counterexample and explicit uncertainty before accepting a factual claim.
4. **Regeneration-to-Ecology Quest:** relate cellular repair, organism recovery and ecological resilience through domain-specific models of resource budgets, feedback and time scales. Do not equate cellular regeneration with ecosystem restoration; test each system with its own variables.
5. **Human + AI Strategy Lab:** use the existing Go/strategy draft as a controlled comparison of human, baseline-policy and self-play agents. Match legal actions, observations, rules, seeds and compute budgets; report distributions and explanatory traces rather than a universal intelligence ranking.
6. **Knowledge Forge → Playable World:** turn a verified concept into a small quest that runs inside the first shared Matrixgame world. The learner predicts, acts, observes the state change, checks the run and explains the result.
7. **Earth Systems Lab:** connect chemistry, energy, atmosphere, water, soil, biodiversity and resource-flow ledgers through adapters. Track conservation and ecological outcomes separately from game score and use dated, licensed data only when real-world values are imported.

### 13.5 Didactic progression and feedback

A reusable learning loop should be:

1. Observe one concrete phenomenon or game state.
2. Retrieve an answer or prediction before showing the explanation.
3. Give short, kind corrective feedback and a worked example when needed.
4. Practice a near-neighbour problem and later a spaced retrieval.
5. Interleave related concepts when comparison is part of the learning objective.
6. Transfer the concept to a new context, simulation or strategic decision.
7. Ask the learner to explain what changed, what remains uncertain and what they want to explore next.

Rewards should recognize verified explanations, reproducible experiments, useful counterexamples, corrections and peer-reviewed contributions—not only speed, streaks, agreement or volume. Hints, mistakes, pauses and rest should not create penalties. Social participation remains opt-in; non-response is not consent and is not a negative score. XP is a game feedback signal, never a measure of a person's worth, health, IQ or general intelligence.

### 13.6 Collective intelligence: roles and boundaries

A useful division of work is:

- **Researcher:** finds sources and records date, licensing, context and method.
- **Skeptical reviewer:** searches for counterevidence, hidden assumptions and alternative explanations.
- **Model builder:** creates a domain-bounded model with typed variables, units and assumptions.
- **Implementer:** connects the model to an existing engine or client through a reviewed adapter.
- **Tester:** checks invariants, negative cases, determinism and replay.
- **Teacher:** builds accessible recall, explanation and transfer tasks.
- **Archivist:** preserves stable IDs, provenance, decisions and reproducible artifacts.
- **Human maintainer/governor:** approves merges, external side effects, scope changes and consequential decisions.

AI agents can draft, analyze, propose and test within scoped permissions. They should not independently publish, change accounts, contact people, spend money, alter private records or merge high-impact changes without explicit approval.

### 13.7 Development routing: reuse the current project spine

| Priority | Existing anchor | Integration decision |
|---|---|---|
| P0 | Current dependency chains and draft PRs | Inspect branch ancestry, changed files, human review and CI before merge; keep the present PR #323 in Draft. |
| P1 | [Q279 — first playable shared world](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/issues/279) | Stabilize one small deterministic 2D scenario. Human and AI use the same validated logical action contract; simulation owns state; Canvas reads versioned snapshots. |
| P1 | [Issue #22 — LUMINI compiler and Model IR](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/issues/22) | Continue one compiler/model pipeline. Keep human language, concept representation, compiler lexer, model DSL and executable runtime distinct. |
| P1 | [PR #248 — Run Manifest adapter](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/pull/248) and [PR #311 — Simulation Bridge](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/pull/311) | Preserve run provenance, seed, versions, units, validation status and output hashes. Software success must not be reported as scientific validation. |
| P2 | [PR #304 — Knowledge Forge](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/pull/304), [PR #291 — Training Ledger](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/pull/291), [PR #293 — Cognitive Lab](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/pull/293) | Connect learning records through explicit adapters; preserve source-specific formats and do not claim these separate prototypes are already integrated. |
| P2 | [Q283 — declarative mini-game editor](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/issues/283) | Start only after Q279 and its Canvas/input/snapshot dependencies. Reuse typed blocks and reject arbitrary imported code. |
| P2 | [PR #324 — Go Strategy Lab](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/pull/324) | Treat as a parallel learning/game module; link it through common experiment, action and evidence contracts rather than copying its engine. |

### 13.8 Evaluation without a universal score

Report a vector of task-specific measures:

- **Evidence quality:** source traceability, independent corroboration, counterevidence and provenance completeness.
- **Model quality:** dimensional consistency, assumptions, calibration, sensitivity and agreement with appropriate reference cases.
- **Software quality:** tests, deterministic replay, schema validity, reproducible build and recovery behavior.
- **Learning quality:** immediate and delayed retrieval, explanation quality, transfer to a novel example and learner-chosen goal completion.
- **Collective quality:** cooperation outcomes and their distribution, accessibility, voluntary participation and equitable contribution opportunities.
- **Regenerative quality:** domain-specific resource balance, recovery, ecological impact and long-horizon resilience.

Do not collapse these into one IQ, consciousness, morality, human-value or general-capability score. Report weights and trade-offs only for a named game scenario, with a transparent explanation of why those weights were chosen.

### 13.9 Immediate next experiments

- [ ] Add one cross-scale teaching fixture for cellular energy and one for the difference between biological regeneration and software recovery, using existing labels and source provenance.
- [ ] Add an explicit relation-semantics note to the existing causal graph / Knowledge Node work before any new graph schema is proposed.
- [ ] Make Q279's shared 2D slice the first integrated demonstration: prediction → action → event → snapshot → replay → explanation.
- [ ] Add delayed-recall and transfer checkpoints to one Knowledge Forge quest and compare more than one schedule; preserve individual privacy.
- [ ] Connect one ecology/resource-flow example only after units, boundaries and real-data provenance are declared.
- [ ] Review the existing LUMINI, Run Manifest, training and game-editor PRs for branch ancestry and duplicate interfaces before merging.

**Exit criterion:** a contributor can follow a source to a claim, claim to a bounded model, model to a reproducible run, run to a reviewed result and result to a useful learning quest—without losing provenance, confusing analogy with causation, exposing private information or creating a second engine.

