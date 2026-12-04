# Matrixgame – Collective AI Game & Simulation Project

## Current Repository Status

This repository is an evolving collection of ideas, experiments, documentation, Java code fragments, simulation concepts, and previous development work related to the Matrixgame and Collective AI Games.

It brings together material developed over multiple iterations, including:

- Game and simulation concepts
- Java prototypes and code fragments
- AI agent and decision-making ideas
- Documentation, design notes, and development discussions
- Concepts for collective intelligence, cooperation, and modular simulation systems

**Important:** This repository currently represents an evolving research and development collection, not a single finished, fully integrated simulator.

Some concepts and architectural structures described in this documentation are goals for future development. They should not be interpreted as implemented or tested functionality unless the corresponding code is present and verified.

## Living Development Continuity

The operational roadmap for future human and AI-assisted development sessions is maintained in one place:

- [Development Orchestration & Continuity](docs/DEVELOPMENT_ORCHESTRATION_AND_CONTINUITY.md) — session-start reading order, priority and dependency map, autonomous execution boundaries, definition of done, and progress log. Future AI contributors should read this document before selecting work and refresh it after each completed development slice.

## Development Vision

The long-term goal is to transform the most useful existing Java implementations, prototypes, and ideas into a modular, extensible, and maintainable simulation framework.

Rather than continuously expanding individual monolithic Java classes, the project aims to combine reusable components from previous versions into a coherent architecture.

The planned architecture separates functionality into packages and classes with clearly defined responsibilities, interfaces, and dependencies.

This should make it easier to:

- Reuse existing simulation components
- Combine different AI agents and strategies
- Experiment with game theory and collective decision-making
- Extend simulations without rewriting the entire application
- Test individual components independently
- Develop the project incrementally with AI-assisted programming
- Share improvements with the open-source community

The existing code and documentation provide a starting point for this process. The modular architecture described below is a **development plan**, not a claim that all components already exist or work together.

## Collective Improvement Network

The broader vision for human–AI collaboration, cross-project improvement quests, evidence-aware knowledge sharing, and responsible automation is documented here:

- [Collective Improvement Network — Vision and Roadmap](docs/COLLECTIVE_IMPROVEMENT_NETWORK.md)

This is a proposed direction for future development, not a claim that the network or its automation is already implemented.

## Universal Knowledge Engine (proposed)

The Universal Knowledge Engine documentation connects scientific knowledge, personal and collective learning, simulations, evidence, quests, and future asynchronous research networks. These documents are specifications and learning maps, not claims that the described systems are already implemented.

- [Universal Knowledge Engine — Architecture](docs/UNIVERSAL_KNOWLEDGE_ENGINE.md)
- [Knowledge Node and Evidence Schema](docs/KNOWLEDGE_NODE_AND_EVIDENCE_SCHEMA.md)
- [Physics A–Z Atlas](docs/PHYSICS_AZ_ATLAS.md)
- [Learning Quests and Responsible Gamification](docs/LEARNING_QUESTS_AND_GAMIFICATION.md)
- [Interplanetary Knowledge Network](docs/INTERPLANETARY_KNOWLEDGE_NETWORK.md)
- [Proton–electron mass ratio and 2D shell-exchange research](docs/RESEARCH_PROTON_ELECTRON_RATIO_AND_2D_SHELL_EXCHANGE.md)
- [Planet Earth — Habitability and Evolution Project](docs/PLANET_EARTH_HABITABILITY_AND_EVOLUTION.md)
- [Collective AI Accessibility and Global Participation](docs/COLLECTIVE_AI_ACCESSIBILITY_AND_GLOBAL_PARTICIPATION.md)
- [Consciousness Simulator v0.14 Review and v0.15 Plan](docs/CONSCIOUSNESS_SIMULATOR_V014_REVIEW_AND_V015_PLAN.md)

The initial implementation target is deliberately small: one sourced density knowledge node, its equation and SI units, a dimensional validation test, one linked learning quest, and a reproducible example. Later search, agent collaboration, and DTN-inspired synchronization should build on that verified foundation.

## Global research update — 6 November 2026

The following research documents extend the Universal Knowledge Engine with a dated, evidence-aware snapshot of global progress, climate, AI, energy systems, space research, and collective intelligence.

- [Matrixgame Global Research 2026 — full report](research/MATRIXGAME_GLOBAL_RESEARCH_2026-11-06.md)
- [Global progress metrics — machine-readable JSON snapshot](research/MATRIXGAME_GLOBAL_PROGRESS_METRICS_2026-11-06.json)
- [Matrixgame Infinity Report v4.0 — archive](research/Matrixgame_Infinity_Report_v4_0_2026-11-06.md)

The report distinguishes observations, estimates, forecasts, models, hypotheses, and fiction. Metrics must be interpreted with their own period, unit, definition, and source. In particular, installed capacity is not electricity generation; target gain is not net fusion-plant output; and a one-year temperature anomaly is not identical to a long-term warming level.

## Social connection, wellbeing and safety — 6 November 2026

A new research note integrates social connection, respectful dating and communication, emotion regulation, recovery-aware safeguards, and non-addictive gamification. It separates evidence from design models and open questions; it is a public concept document, not a clinical guide or an implemented feature.

- [Social connection, wellbeing and safe self-regulation — research and design note](research/MATRIXGAME_CONNECTION_WELLBEING_SAFETY_2026-11-06.md)

## Fragment 6 — historical synthesis and future architecture (23 November 2026)

The long-running Matrixgame Journal / Fragment 6 has been analyzed as a historical source. Its scientific ideas, software sketches, personal notes, links and speculative narratives are separated into a traceable architecture. Sensitive personal material and harmful calls to violence are intentionally excluded from public implementation. The synthesis connects the Genesis registry, evidence provenance, LUMINI compiler, engine registry, reproducible experiments, collective review, Infinity Canvas, learning and Earth systems research.

- [Fragment 6 — complete synthesis and realization roadmap](docs/FRAGMENT_6_SYNTHESIS_AND_FUTURE_ARCHITECTURE_2026-11-23.md)
- [Fragment 6 — curated link register](docs/FRAGMENT_6_CURATED_LINK_REGISTER_2026-11-23.md)
- [Original Fragment 6 journal](https://docs.google.com/document/d/1VIEINT69AqQbLZ66iTAUlLH1q5Av51JvDzKioHKTKc4/edit)

## LUMINI compiler, simulation and career scenario lab — 7 November 2026

The broader compiler and simulation architecture remains a staged roadmap. A first executable Python MVP now implements a restricted scalar-formula subset: lexer, parser, AST, SI dimensional analysis, versioned Model IR, and a deterministic `formula.scalar` runner. Physics, agent, dataset, career and natural-language pipelines remain planned, not implemented.

- [LUMINI — compiler, modeling, simulation and career engine architecture](docs/LUMINI_COMPILER_SIMULATION_AND_CAREER_ENGINE_2026-11-07.md)
- [Engineering Kanban and acceptance criteria — issue #22](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/issues/22)

## LUMINI formula compiler MVP — 23 November 2026

A working, deliberately limited compiler is now available in `lumini_compiler/`. It converts a safe `.lumini` formula subset into typed Model IR, checks SI dimensions and dependencies, and produces a deterministic Run Manifest. It does not execute arbitrary code and does not claim scientific validation.

- [Executable compiler, DSL reference, tests and roadmap](docs/LUMINI_FORMULA_COMPILER_MVP_2026-11-23.md)
- [LUMINI Model IR 0.1 JSON Schema](matrixgame-protocol/lumini-model-ir.schema.json)
- [Runnable Earth-surface-gravity example](examples/lumini/earth_surface_gravity.lumini)

Quick start: `python -m pip install -e .`, then `lumini check examples/lumini/earth_surface_gravity.lumini` and `lumini run examples/lumini/earth_surface_gravity.lumini`.

## LUMINI Idea Inbox, compiler filters and multilingual interoperability — 11 November 2026

A specification for preserving raw ideas, tracing transparent compiler filters, separating evidence from models and hypotheses, proposing causal graphs, routing ideas into quests or code modules, and translating a shared semantic model into multiple natural languages and programming targets. Includes multi-LLM proposal/review roles, privacy and provenance rules, and a staged Java MVP. This is a design, not an implemented compiler.

- [LUMINI Idea Inbox, compiler filters and multilingual interoperability](docs/LUMINI_IDEA_COMPILER_FILTERS_MULTILINGUAL_INTEROP_2026-11-11.md)

## Infinite Canvas, dual interfaces and model quality — 11 November 2026

A specification for one shared simulation snapshot with human-readable console output, machine-readable JSONL events and an interactive Infinite Canvas. It defines variable-driven axes, a dynamic scale legend, reproducible RunManifests, agent communication phases, transcript-to-module provenance and testable quality gates. This is a design and acceptance document, not a claim that the full implementation already exists.

- [Infinite Canvas, dual interface and quality model](docs/INFINITE_CANVAS_DUAL_INTERFACE_AND_QUALITY_MODEL_2026-11-11.md)

## Human flourishing without coercion — birth safety and anti-dystopia research (7 November 2026)

A research and design module connecting evidence-informed birth safety, sustainable wellbeing, the fictional drug Soma, and the autonomy lessons of Aldous Huxley's *Brave New World*. It separates facts, models, hypotheses and open questions; the module is a research concept, not a medical guide or an implemented feature.

- [Human Flourishing ohne Zwang — research and design note](research/MATRIXGAME_PARADISE_WITHOUT_COERCION_2026-11-07.md)
- [Kanban-ready implementation and evidence-review issue #21](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/issues/21)

## Potential to progress — inspiration and research brief (6 November 2026)

A concise synthesis of current energy, AI-for-science, restoration, health and climate developments, translated into evidence-aware Matrixgame quests and a practical collaboration model.

- [Matrixgame Infinity — From potential to progress](research/MATRIXGAME_POTENTIAL_TO_PROGRESS_2026-11-06.md)

## Gaia Commons — Earth systems, astrobiology and water-cycle MVP (8 November 2026)

The Gaia research chapter is extended with a review of new astrobiology research, the supplied Harald Lesch transcript, rainforest monitoring, responsible AI-energy accounting, and a staged Earth-systems roadmap.

- [Gaia Commons — astrobiology, Earth systems and responsible AI](docs/GAIA_ASTROBIOLOGY_AI_AND_EARTH_SIMULATION_2026-11-08.md)
- [Matrixgame Earth Lab — executable water-cycle MVP](matrixgame-earth-lab/README.md)
- [Planet Earth — Habitability and Evolution Project](docs/PLANET_EARTH_HABITABILITY_AND_EVOLUTION.md)
- [Earth Project implementation issue #15](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/issues/15)

The Java 21 prototype is a single-bucket water-balance model with synthetic demonstration inputs and deterministic self-tests. It is not a validated rainforest or climate prediction model. CI status must be checked on the pull request before calling the implementation tested.

## Gaia Commons — canopy/root-zone water model (8 November 2026)

Gaia Earth Lab now includes a second, two-store conceptual model for canopy interception, throughfall, root-zone storage, ET, runoff and drainage, alongside the original soil bucket. It includes an independent test suite and Java 21 CI.

- [Gaia Earth Lab module](matrixgame-earth-lab/README.md)
- [Gaia research and astrobiology review](docs/GAIA_ASTROBIOLOGY_AI_AND_EARTH_SIMULATION_2026-11-08.md)
- [Draft PR #26](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/pull/26)

The two-store model is still a MODEL prototype with synthetic forcing, not a calibrated rainforest predictor.

## KIM — cross-platform knowledge and research atlas (8 November 2026)

A first source inventory connects the visible KIM/Matrixgame YouTube playlists, Instagram project entry points, Google Drive document titles, and the four GitHub repositories. It defines source records, typed knowledge-graph relationships, multi-agent review, and human-approved publishing.

- [KIM cross-platform knowledge and research atlas](docs/KIM_INTEROPERABILITY_ATLAS_2026-11-08.md)
- [Integration issue #27](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/issues/27)

The atlas records only visible titles and links. It does not claim to have reviewed every external document, playlist video, or private conversation.

## Open implementation quests

The initial work is tracked as separate, reviewable GitHub issues:

- [MVP: KnowledgeNode and evidence validator](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/issues/6)
- [Learning: Physics A–Z atlas and sourced quests](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/issues/7)
- [Simulation: Two-node offline knowledge synchronization](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/issues/8)
- [Research: Collective proof and verification workflow](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/issues/9)
- [Research: Test the 8–27–51 mass-ratio pattern](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/issues/10)
- [Simulation: 2D two-core/four-satellite exchange](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/issues/11)
- [Performance: simulation throughput and convergence](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/issues/12)
- [Validation: compare with reference He₂ potentials](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/issues/13)
- [Earth Project: habitability simulator and regional learning quests](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/issues/15)

Issues define proposed next steps and acceptance criteria. They do not imply that the corresponding functionality is already implemented.

## Implementation Roadmap

The next development phase is intended to focus on:

1. Reviewing and identifying the most useful existing Java implementations.
2. Establishing a minimal, working simulation core.
3. Defining interfaces and data structures between components.
4. Integrating existing functionality incrementally.
5. Testing and documenting each integration step.
6. Gradually introducing the planned modular package structure.

The priority is to achieve a small, functional, verifiable system before expanding its complexity.

The architecture and package structure described in the following sections should therefore be understood as the intended direction of development.




# Matrixgame Simulator

## Kollektives KI-Spiel mit Physik, Bewusstsein und Gamification

**Version 1.0.0**

Ein hochmodularer, erweiterbarer Simulator, der Physik, Bewusstseinsentwicklung und Gamification-Elemente vereint. Perfekt für kollektives Spiel, Experimentieren und Prognostizieren.

---

## 🎮 Überblick

Der Matrixgame Simulator ist ein Java-basiertes Framework, das:

- **Physik-Simulation**: N-Körper-Gravitation, Kollisionen, Entropie und Relativität
- **Bewusstseins-Engine**: Hawkins-Bewusstseins-Skala mit dynamischer Entwicklung
- **Gamification**: Level, Erfahrung, Quests, Achievements und Belohnungen
- **Spieltheorie**: Entscheidungsbäume, Koalitionen und Vertrauensmodelle
- **Prognose**: Zukunftsvorhersagen mit Wahrscheinlichkeiten
- **Interaktive UI**: Swing-basierte Visualisierung mit Steuerung

---

## 📦 Struktur

```
matrixgame-simulator/
├── src/main/java/de/matrixgame/
│   ├── core/                   # Kernklassen
│   │   ├── MatrixGameCore.java      # Haupt-Simulationskern
│   │   ├── MatrixGameConfig.java     # Konfiguration
│   │   ├── Unit.java                # Einheit (physikalisches Objekt mit Bewusstsein)
│   │   ├── SimulationStatistics.java # Statistiken
│   │   └── GameStatePrediction.java # Prognosen
│   │
│   ├── physics/                 # Physik-Engine
│   │   ├── PhysicsEngine.java        # Gravitation, Kollisionen, Entropie
│   │   └── Vector3D.java            # 3D-Vektor
│   │
│   ├── consciousness/            # Bewusstseins-Engine
│   │   └── ConsciousnessEngine.java  # Hawkins-Skala, Modi, Entwicklung
│   │
│   ├── game/                    # Spiel-Logik
│   │   ├── QuestSystem.java         # Quests und Achievements
│   │   ├── RewardSystem.java        # Belohnungssystem
│   │   ├── DecisionTree.java        # Entscheidungsbäume
│   │   └── GameTheoryEngine.java    # Spieltheorie-Modelle
│   │
│   ├── api/                     # Programmierbare Schnittstelle
│   │   └── MatrixGameAPI.java       # Externe Steuerung
│   │
│   ├── ui/                      # Benutzeroberfläche
│   │   └── MatrixGameUI.java        # Swing-UI
│   │
│   └── util/                    # Hilfsklassen
│       └── MatrixGameUtils.java     # Utility-Methoden
│
├── pom.xml                      # Maven-Konfiguration
└── README.md                     # Diese Datei
```

---

## 🚀 Schnellstart

### Voraussetzungen

- Java 11 oder höher
- Maven (optional, für Build)

### Ausführung

#### 1. Konsolenanwendung (Test)

```bash
# Kompilieren und ausführen
javac -d bin src/main/java/de/matrixgame/core/*.java \
       src/main/java/de/matrixgame/physics/*.java \
       src/main/java/de/matrixgame/consciousness/*.java \
       src/main/java/de/matrixgame/game/*.java \
       src/main/java/de/matrixgame/api/*.java \
       src/main/java/de/matrixgame/util/*.java

java -cp bin de.matrixgame.core.MatrixGameCore
```

#### 2. Graphische Benutzeroberfläche

```bash
# UI starten
java -cp bin de.matrixgame.ui.MatrixGameUI
```

#### 3. Mit Maven

```bash
# Projekt bauen
mvn clean package

# Ausführen
java -jar target/matrixgame-simulator-1.0.0.jar
```

## KIM source registry and cross-platform research — 9 November 2026

A small privacy-aware source-ingestion slice is now available on the Gaia draft branch:

- [KIM source registry (JSON)](research/KIM_SOURCE_REGISTRY_2026-11-09.json)
- [Registry schema (JSON Schema 2020-12)](schemas/kim-source-registry.schema.json)
- [Dependency-free validator](scripts/validate_kim_source_registry.py)
- [Cross-platform research synthesis](docs/GENESIS_COMMONS_CROSS_PLATFORM_SYNTHESIS_2026-11-09.md)
- [KIM interoperability atlas](docs/KIM_INTEROPERABILITY_ATLAS_2026-11-08.md)

The registry is a manually curated snapshot, not a live crawler. It distinguishes public source links from private workspace metadata and does not publish private Drive, Docs, Sheets, notebook, chat or Discord URLs. Its validator and focused CI workflow are intended to make source discovery reusable without silently promoting title-only pages or copied AI context into verified evidence.

