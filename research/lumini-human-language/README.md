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
- `lexicon.v0.2.json`: 7 legacy LUMINI roots and 27 linked German/English/Latin target-language entries, using 9 preserved sense IDs; `Lu` retains three separate senses.
- `quest_questions.v0.2.json`: 16 bilingual quests for morphology, meanings, English/Latin vocabulary, biology, ontology, number bases, SI units and physics; hints and incorrect answers incur no XP penalty.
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

All v0.2 additions remain PROPOSED / EXPERIMENTAL. A passing validator establishes data consistency only; it does not validate linguistic quality, biological taxonomy beyond the cited source snapshot, physical-model accuracy, or human comprehension.
