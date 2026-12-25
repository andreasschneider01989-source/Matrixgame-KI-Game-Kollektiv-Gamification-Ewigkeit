# LUMINI language–computing bridge v0.1

**Status:** architecture proposal; not an implemented end-to-end compiler.  
**Parent:** LUMINI Human Language Layer v0.1 and existing Issue #22.

## 1. Keep representation layers distinct

The same meaning can be represented in multiple ways. These layers are related, but they are not interchangeable:

1. **Concept:** a stable meaning identifier, for example `matrix.relation`.
2. **Lexeme:** a language-specific word linked to that concept, e.g. German `Relation`, English `relation`, Latin `relatio`, proposed LUMINI `Mi-a`.
3. **Morphology:** word formation and grammatical features, e.g. `Mi-a-s` where `-s` is a proposed plural marker.
4. **Sentence / phrase:** an ordered combination of words and grammatical features.
5. **ConceptFrame:** typed semantic roles and features (subject, predicate, object, tense, polarity, mood).
6. **Unicode text:** characters are represented as code points; UTF-8 encodes those code points into bytes. User-visible characters are not always one code point: combining marks and emoji sequences are examples.
7. **Compiler tokens:** a lexer groups characters into language-specific tokens. A parser consumes tokens according to a formal grammar and creates an AST. A language-model tokenizer instead maps text to model-specific token IDs; it is not the same thing as a compiler lexer.
8. **Typed model DSL:** only an explicitly reviewed adapter may map supported ConceptFrames to the existing LUMINI formula/model DSL.
9. **Model IR:** the existing versioned JSON Model IR is the language-independent contract for the scalar formula compiler.
10. **Registered execution:** only an existing, registered and validated engine may run a model. A compiler/toolchain can ultimately translate implementation code into target-specific bytecode or machine instructions.
11. **Hardware and network:** machine instructions are executed by processors and digital circuits. Systems use electrical signal levels internally and may transmit data electrically or optically over networks. This physical layer is not a literal one-to-one translation of a word into an electron or photon.

## 2. Why separate lexer, tokenizer, parser and semantic analysis?

- A **Unicode decoder** interprets encoded bytes as text.
- A **model tokenizer** creates token IDs for one model family.
- A **compiler lexer** recognizes the tokens defined by a specific programming or domain-specific language.
- A **parser** checks how those tokens combine into grammatical structures.
- A **semantic analyzer** resolves meaning, roles, names, types and units.
- A **compiler back-end** emits an explicitly supported target representation.

A translation model may propose an intermediate representation, but the schema validator, parser, type checker, dimensional checks, tests and human review remain authoritative.

## 3. Multilingual learning plan

German, English and Latin provide complementary training material:

- German: articles, grammatical gender, four cases, agreement and word order.
- English: auxiliaries, tense/aspect, questions and relatively limited noun inflection.
- Latin: declension, case marking, agreement and verb conjugation.

Future comparative modules may add Mandarin, other scripts and Morse/code transmission. Unicode normalization, transliteration, diacritics and script-specific ordering must be explicit. The v0.1 LUMINI surface grammar is ASCII-like and does not yet solve all multilingual orthographic needs.

## 4. Data contracts and implementation boundaries

- Stable concept and sense IDs are the cross-language anchor.
- Phrase maps preserve the target language's grammar; do not concatenate dictionary lemmas mechanically.
- ConceptFrame is a semantic bridge, not an executable program.
- The existing formula/model DSL and Model IR remain authoritative for mathematical models.
- No arbitrary `eval`, `exec`, shell, network or filesystem operations are allowed in language records.
- Any future code-generation or engine mapping requires a registered allowlist, source mapping, deterministic tests and version compatibility.

## 5. Suggested quests

1. Distinguish derivation from inflection.
2. Identify subject, predicate and object in German, English and Latin examples.
3. Distinguish Unicode code points, UTF-8 bytes, model token IDs and compiler tokens.
4. Parse a sentence into a ConceptFrame.
5. Check whether a phrase map preserves meaning, tense, polarity and semantic roles.
6. Explain why a ConceptFrame must not directly trigger machine-code execution.

## 6. Sources

- Unicode Standard: https://www.unicode.org/versions/latest/
- Unicode UTF FAQ: https://www.unicode.org/faq/utf_bom.html
- W3C JSON-LD 1.1: https://www.w3.org/TR/json-ld11/
- W3C PROV Data Model: https://www.w3.org/TR/prov-dm/
- Existing [LUMINI formula compiler MVP](LUMINI_FORMULA_COMPILER_MVP_2026-11-23.md) and [Model IR schema](../matrixgame-protocol/lumini-model-ir.schema.json).

The chain is a didactic architecture, not a claim that one language can be losslessly or automatically compiled into every programming language or processor instruction set.
