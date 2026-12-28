# LUMINI Human Language Layer v0.1.0

This is an experimental, human-readable language layer. It is not the existing LUMINI formula/model DSL.

## Contents
- `roots.v0.1.json`: the seven legacy project roots and separate senses for polysemous `Lu`.
- `morphology.v0.1.json`: proposed derivational and inflectional endings.
- `phrase_translations.v0.1.json`: phrase-level German/English/Latin maps and semantic frames.
- `concept-frame.schema.json`: a small typed semantic bridge.
- `quest_questions.v0.1.json` and `quest_rules.v0.1.json`: bilingual learning items and nonpunitive XP/review governance.
- `LUMINI_SURFACE_V0_1.ebnf`: the proposed surface grammar.
- `examples/phrases.v0.1.lumini`: present, question, past, future and negation examples.
- `tests/validate_assets.py`: dependency-free checks for data invariants.

## Validate
Run:
```bash
python tests/validate_assets.py
```

All suffixes and syntax remain PROPOSED/EXPERIMENTAL. A passing test checks consistency with this proposal, not linguistic quality, human comprehension or scientific truth. Latin target phrases need independent review.

## Integration
The existing formula compiler, SI dimensional algebra and Model IR remain authoritative for technical models. This language layer creates concepts and semantic roles only; it does not run code or introduce a second compiler.

## v0.2 proposal — concept graph, nomenclature and physics bridge

This is a proposal layer alongside v0.1, not a canonical language release.

- `docs/CONCEPT_GRAPH_AND_NOMENCLATURE_V0_2.md`: separates morphemes, model tokens, lexical senses, concepts, entities, typed properties and embeddings.
- `docs/GRAMMAR_REFINEMENT_V0_2.md`: proposes explicit semantic roles, operator scope, ambiguity handling and measurable flow-resistance indicators.
- `docs/LUMINI_MATH_PHYSICS_MATRIXGAME_BRIDGE.md`: links ConceptFrames to the existing formula compiler, SI Model IR, simulation contracts, Newtonian test cases and game vertical slices.
- `schemas/lexicon-concept-entity-v0.2.schema.json`: typed lexical/concept/entity graph contract.
- `lexicon.v0.2.json`: seven legacy LUMINI roots and linked German/English/Latin target-language entries; `Lu` retains three separate senses.
- `quest_questions.v0.2.json`: bilingual quests for morphology, meanings, English/Latin vocabulary, biology, ontology, number bases, SI units and physics.
- `schemas/concept-frame-v0.2-proposal.schema.json`: expanded semantic-role, operator, measurement and interpretation contract.
- `examples/concept-graph-biology-materials.v0.2.json`: taxonomy, lexical senses, measured/labelled properties and typed entity examples.
- `examples/embedding-analogy.v0.2.json`: distributional analogy demonstration with non-authoritative guardrails.
- `examples/math-physics-concept-frames.v0.1.json`: arithmetic, base conversion and kinematics frame examples.
- `tests/validate_v02_assets.py`: dependency-free cross-reference and data-invariant checks.

Run both validators:

```bash
python tests/validate_assets.py
python tests/validate_v02_assets.py
```

All v0.2 additions remain PROPOSED/EXPERIMENTAL. A passing validator establishes data consistency only; it does not validate linguistic quality, biological taxonomy beyond the cited source snapshot, physical-model accuracy, or human comprehension.

## v0.3 proposal — IntentFrame and Collective Language Foundation

- `docs/LUMINI_MATRIXGAME_COLLECTIVE_LANGUAGE_FOUNDATION_V0_3.md`: read-aloud-friendly architecture report, tab-access notes, science foundation, operations vocabulary, tree didactics and phased roadmap.
- `schemas/intent-frame-v0.1-proposal.schema.json`: typed declarative speech-act and operation request; not executable and not a Matrixgame Action.
- `examples/intent-frames.v0.1.json`: safe public examples for an explanation request and a simulation preview proposal.
- `tests/validate_intent_frames.py`: dependency-free project-specific invariants and safety checks.

Run the additional check:

```bash
python tests/validate_intent_frames.py
```

The IntentFrame proposal separates a meaning representation (ConceptFrame) from an intended operation. An existing, permission-checked Matrixgame resolver remains responsible for any valid action. No second compiler, game-state schema, quest engine or simulation engine is introduced.

All v0.3 additions remain PROPOSED/EXPERIMENTAL. The invariant validator is not a full JSON Schema validator and does not establish human comprehension or linguistic correctness.

## v0.4 proposal — interoperability, multimodal signals and recovery

- `docs/INTEROPERABILITY_AND_RECOVERY_PROTOCOL_V0_1.md`: adapter boundaries for GitHub, Notion, Google Docs/Drive, Meet, Calendar, browser tabs, LLM providers and local/offline storage; source-of-record responsibilities; least-privilege permissions; idempotent retry and recovery.
- `schemas/adapter-capability-registry-v0.1.schema.json` and `examples/adapter-capability-registry.v0.1.json`: machine-readable adapter inventory; descriptive only, not an authorization grant.
- `schemas/signal-frame-v0.1-proposal.schema.json` and `examples/signal-frame-meeting.v0.1.json`: synthetic multimodal signal record that separates transcript, speaker attribution, measured prosody, gesture observations and uncertain interpretations.
- `tests/validate_interop_assets.py`: dependency-free project-specific invariant checks.

SignalFrame is upstream of ConceptFrame and IntentFrame: observed data → interpreted meaning → intended operation. A transcript or provider speaker label is not automatically a verified identity; affect labels remain interpretations/hypotheses. Private meeting data must not be copied to public examples.

All v0.4 interoperability additions remain PROPOSED / EXPERIMENTAL. They do not install extensions, connect calendars, grant scopes, capture meetings or execute actions.

- `docs/HISTORICAL_LUMINI_SOURCE_SYNTHESIS_2026-12-25.md`: source-access-qualified synthesis of the 2025 epoch outline, July 2026 axiom revisions, number-base/prime research headings, chemistry/IUPAC destination and reusable quest progression.

## v0.5 proposal — Language Loop recovery, multilingual seed, SQL projection and signal research

- `docs/LANGUAGE_LOOP_RECOVERY_AND_NONREGRESSION_V0_1.md`: historical Language Loop failure report, hypotheses to test, scope boundaries and natural-language non-regression suite.
- `docs/MULTIMODAL_PHONETIC_AND_NEURAL_SIGNAL_BRIDGE_V0_1.md`: phonetics, IPA, audio measurements, Morse, Unicode, MP3, LLM activations and biological neuroscience as separate layers.
- `docs/RELATIONAL_SQL_PROJECTION_AND_EVENT_LEDGER_V0_1.md`: reuse of historical SQL ideas and mapping to the existing Matrixgame contracts.
- `examples/lexicon-seed-de-en-la-ro.v0.1.json`: 4-language teaching seed with Romanian diacritics; all entries require linguistic review.
- `examples/language-signal-quests.v0.1.json`: non-punitive bilingual tasks for language recovery, phonetics, encodings, SQL and neural-signal interpretation.
- `sql/matrixgame_knowledge_projection.v0.1.sql`: proposed SQLite projection with foreign keys, event provenance and append-only quest events.
- `tests/validate_language_loop_assets.py`: dependency-free checks for legacy-root preservation, multilingual seed structure, non-punitive quests and SQL invariants.

Run the complete proposal checks:

```bash
python tests/validate_assets.py
python tests/validate_v02_assets.py
python tests/validate_intent_frames.py
python tests/validate_interop_assets.py
python tests/validate_language_loop_assets.py
```

The new dictionary and grammar are proposals, not reviewed translations. The SQL schema is a projection; JSON contracts remain authoritative. Acoustic and neural measurements require consent, modality-specific methods and independent expert review. All v0.5 assets remain PROPOSED / EXPERIMENTAL.

## v0.6 proposal — cross-game learning and simulation architecture

- `docs/CROSS_GAME_LEARNING_AND_SIMULATION_ARCHITECTURE_V0_1.md`: reusable contracts and transfer-learning patterns across Infinity Canvas, 2D Grid/BoulderDash, chess, Go, Tak, Sudoku, sandbox, Earthmaker, N-body/gravity and spaceship simulations.
- `examples/cross-game-transfer-quests.v0.1.json`: eight bilingual transfer quests for graph connectivity, search, constraints, conservation, feedback, evidence, resource loops and AI explanation/calibration.

All v0.6 artifacts are PROPOSED. They do not imply that each listed game mode is implemented or integrated. Domain adapters retain their own rules and engines; shared QuestSpec and evidence contracts are reused.


## v0.7 proposal — executable cross-game vertical slice

- `../cross-game-vertical-slice/README.md`: small dependency-free reference implementation for a shared route-reasoning quest across a 2D grid and an Infinity Canvas-style graph.
- `../cross-game-vertical-slice/schemas/quest-spec.v0.1.schema.json`: reusable bilingual QuestSpec contract.
- `../cross-game-vertical-slice/schemas/run-record.v0.1.schema.json` and `quest-event.v0.1.schema.json`: proposed run evidence and append-only event envelopes.
- `../cross-game-vertical-slice/src/route_core.py`: deterministic Dijkstra solver and read-only grid/graph adapters.
- `../cross-game-vertical-slice/tests/test_vertical_slice.py`: dependency-free tests; CI workflow validates the reference slice.

The slice is PROPOSED / REFERENCE and uses synthetic inputs. It does not yet integrate the real Java grid or Canvas application. Existing simulation engines, WorldSnapshot, RunManifest and canonical event storage remain authoritative.
