# LUMINI Human Language Layer v0.1.0

**Snapshot:** 2026-12-25  
**Status:** EXPERIMENTAL / PROPOSAL — not canonical.  
**Integration anchor:** Issue #22 — existing LUMINI compiler and typed Model IR.

## 1. Purpose and architecture boundary

This proposal adds a human-readable lexical and sentence layer to LUMINI. It does not replace the existing LUMINI formula/model DSL.

The existing formula compiler remains authoritative for technical models: lexer, parser, AST, name resolution, SI dimensional analysis, versioned Model IR, and the registered `formula.scalar` runner. The human-language layer produces stable concept IDs and typed semantic ConceptFrames. A future adapter may translate a reviewed ConceptFrame into the existing model DSL only when the mapping is explicit and supported.

`German / English / Latin / LUMINI → concept IDs → ConceptFrame → reviewed model DSL → existing compiler → existing Model IR`

No natural-language text, LUMINI sentence or imported learning package may execute arbitrary code, shell commands, network calls or filesystem operations.

## 2. Preserve the seven legacy roots

| Root | Existing project gloss | Status |
|---|---|---|
| Lu | existence / light / information | LEGACY_PROJECT_DEFINITION; polysemous |
| Mi | relation / connection | LEGACY_PROJECT_DEFINITION |
| Na | change / flow | LEGACY_PROJECT_DEFINITION |
| Ke | structure / order | LEGACY_PROJECT_DEFINITION |
| So | perception / input | LEGACY_PROJECT_DEFINITION |
| Ta | transformation | LEGACY_PROJECT_DEFINITION |
| Ve | output / manifestation | LEGACY_PROJECT_DEFINITION |

`Lu` has distinct sense IDs: `lu.existence`, `lu.light`, `lu.information`. It must not be reduced to one universal gloss where the distinction matters.

The legacy feedback motif `So → Ta → Ve → So` is retained as a project model: perception/input → transformation → output → new perception. It is not a natural law or a scientific proof about consciousness.

## 3. Proposed morphology

Derivational endings:

| Form | Category | Intended role | Example |
|---|---|---|---|
| `-a` | NOUN | concept/entity | `Mi-a`, `Ke-a` |
| `-e` | ADJECTIVE | quality/state | `Ke-e`, `Na-e` |
| `-o` | VERB | action/process | `Na-o`, `Ta-o` |
| `-i` | ADVERB | manner | `Na-i` |
| `-u` | AGENT_NOUN | actor/function bearer | `So-u` |

Inflectional endings:

- `-s`: plural for NOUN and AGENT_NOUN.
- `-t`: past tense for VERB.
- `-n`: future tense for VERB.
- Present and singular are unmarked.

Particles:

- `no` immediately before the verb: negation.
- `ka` at clause start: yes/no question.

Morpheme order is `ROOT-DERIVATION-INFLECTION`. The hyphen is mandatory in the v0.1 teaching notation. These endings are proposals, not established historical LUMINI grammar.

## 4. Syntax proposal

Base order: SVO (Subject – Verb – Object).

- Adjectives precede the noun.
- Adverbs precede the verb.
- `no` immediately precedes the verb.
- `ka` begins a yes/no question.
- Punctuation: `.`, `?`, `!`.

| LUMINI | German | English | Latin |
|---|---|---|---|
| `Mi-a Na-o Ke-a.` | Die Relation verändert die Struktur. | The relation changes the structure. | Relatio structuram mutat. |
| `ka So-u Ta-o Ve-a?` | Transformiert die wahrnehmende Person die Ausgabe? | Does the perceiver transform the output? | Num percipiens exitum transformat? |
| `Mi-a Na-o-t Ke-a.` | Die Relation veränderte die Struktur. | The relation changed the structure. | Relatio structuram mutavit. |
| `Mi-a Na-o-n Ke-a.` | Die Relation wird die Struktur verändern. | The relation will change the structure. | Relatio structuram mutabit. |
| `Mi-a no Na-o Ke-a.` | Die Relation verändert die Struktur nicht. | The relation does not change the structure. | Relatio structuram non mutat. |

These are curated phrase-level proposals, not unrestricted automatic translations. Latin case, agreement and word order follow Latin grammar; those rules are not suffixes of LUMINI.

Out of scope in v0.1: pronouns, person agreement, case, grammatical gender, articles, passive, aspect, subordinate clauses, coordination, free word order and wh-questions. Unsupported constructions must be reported as unsupported, not guessed.

## 5. ConceptFrame bridge

A ConceptFrame represents meaning independently of the surface language:

- stable concept IDs and explicit sense IDs;
- SUBJECT / PREDICATE / OBJECT semantic roles;
- tense, polarity and mood;
- optional units and quantity kind;
- epistemic status and provenance;
- lexical, morphological, syntactic and translation validation states.

A ConceptFrame is not executable code. A later adapter must perform a versioned, allow-listed mapping into the existing model DSL. Scientific quantities must use existing SI dimensional algebra and the existing Model IR schema.

## 6. Status dimensions

Keep these axes independent:

| Axis | Values |
|---|---|
| Epistemic kind | FACT / MODEL / HYPOTHESIS / OPEN / FICTION |
| Language maturity | LEGACY_PROJECT_DEFINITION / PROPOSED / EXPERIMENTAL / REVIEWED / CANONICAL / DEPRECATED |
| Test maturity | NOT_TESTED / UNIT_TESTED / HUMAN_REVIEWED / FIELD_TESTED |
| Change effort | C0 editorial / C1 lexicon / C2 morphology / C3 syntax / C4 compiler or contract |
| Dependency criticality | D0 style / D1 lexical meaning / D2 grammar invariant / D3 cross-module interface / D4 safety, privacy or scientific-integrity boundary |

A high XP score, popularity, agreement among language models or a green unit test does not establish truth or human comprehensibility. D4 changes require human review and cannot be outweighed by XP.

## 7. Gamification proposal

XP rewards learning and contribution quality, not truth or personal worth.

| Action | XP |
|---|---:|
| Correct recall | +10 |
| Correct transfer to new example | +15 |
| Explain in own words | +5 |
| Add/check source provenance | +10 |
| Independent human review | +15 |
| Find and document counterexample/collision | +10 |
| Verified fix plus regression test | +15 |
| Review after an error | +5 |
| Hint use | 0 penalty |
| Incorrect answer | 0 penalty |

Maturity gates: G0 captured → G1 internally consistent → G2 automated tests pass → G3 independent human review → G4 human comprehension/translation trials with recorded sample and scope. No rule becomes CANONICAL without G3 and relevant G4 evidence.

## 8. Scientific and personal-goal adapters

LUMINI may provide stable multilingual labels for SI units, IUPAC chemical terms, biochemistry, biology, evolution and measurement concepts. It must not redefine standards or make a claim true by naming it.

Separate adapters may model:
- learning and skill progression;
- work, time, cost, income and resources;
- private, user-controlled health and appointment goals;
- Earth-system, water, soil, biodiversity, climate and habitability scenarios;
- civilization energy use and technological capacity.

Personal health, family, contact and detailed financial information must remain private. Public goal models are generic. Health tracking supports user-chosen preparation for qualified care; it does not diagnose, prescribe or guarantee treatment. Work/resource scenarios show assumptions and uncertainty, not guaranteed income or employment.

Kardashev-style scales describe energy throughput, not wellbeing or moral progress. Hawkins' Map of Consciousness is not treated as a validated psychometric measure or human-ranking system.

## 9. Sources and public-history boundary

Project roots are preserved from the Matrixgame LUMINI codex (Library material dated 2026-07-23 and later copies). The existing compiler and Model IR are documented in:
- [Issue #22](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/issues/22)
- [LUMINI formula compiler MVP](LUMINI_FORMULA_COMPILER_MVP_2026-11-23.md)
- [LUMINI compiler architecture](LUMINI_COMPILER_SIMULATION_AND_CAREER_ENGINE_2026-11-07.md)
- [Model IR schema](../matrixgame-protocol/lumini-model-ir.schema.json)
- [Universal Knowledge Engine](UNIVERSAL_KNOWLEDGE_ENGINE.md)
- [Knowledge Node and Evidence Schema](KNOWLEDGE_NODE_AND_EVIDENCE_SCHEMA.md)

Linguistic references:
- Lieber, “Derivational Morphology”, Oxford Bibliographies: https://doi.org/10.1093/obo/9780199772810-0043
- Stump, “Inflectional Morphology”, Oxford Research Encyclopedia: https://doi.org/10.1093/acrefore/9780199384655.013.246
- Bickel & Nichols, “Inflectional morphology”: https://doi.org/10.1017/CBO9780511618437.003

Terminology references:
- IUPAC Color Books: https://iupac.org/what-we-do/books/color-books/
- IUPAC Gold Book: https://goldbook.iupac.org/
- IUPAC Principles of Chemical Nomenclature: https://iupac.org/what-we-do/books/principles/

Data/interop references:
- W3C PROV-DM: https://www.w3.org/TR/prov-dm/
- JSON-LD 1.1: https://www.w3.org/TR/json-ld11/

The project may incorporate the user's own accessible historical files, supplied exports, visible authorized tabs, public research and open-source projects after source, licence and privacy checks. Other users' private conversations are not accessible and must not be treated as available material.

## 10. Acceptance criteria for v0.1

1. Seven roots and all stable IDs resolve.
2. Lu ambiguity is preserved and requires sense selection when relevant.
3. Ending/category assignments are unique in the v0.1 proposal.
4. Unknown roots and invalid root/category combinations are rejected by the teaching asset validator.
5. Plural suffix only applies to nouns and agent nouns; tense only to verbs.
6. Particle placement and SVO examples are checked.
7. Five phrase maps preserve semantic frame IDs across German, English and Latin.
8. ConceptFrame serialization preserves roles, tense, polarity, mood, senses and provenance.
9. Automated tests pass.
10. Human reviewers check translations and comprehension before any promotion to REVIEWED/CANONICAL.

**Decision:** accept this as an additive experimental language-layer proposal for review. Do not fork the formula compiler or change the current Model IR contract in this PR.
