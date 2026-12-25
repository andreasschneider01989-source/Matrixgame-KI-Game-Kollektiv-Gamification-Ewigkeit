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
