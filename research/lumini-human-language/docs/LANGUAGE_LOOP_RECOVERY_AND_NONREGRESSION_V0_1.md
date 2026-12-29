# LUMINI Language Loop — Recovery and Non-Regression Protocol v0.1

**Date:** 2026-12-25  
**Status:** PROPOSED / EXPERIMENTAL  
**Scope:** historical incident analysis, multilingual preservation, regression tests and safe reuse.  
**Compatibility:** additive only; preserves the existing seven LUMINI roots, current lexicon, ConceptFrame, IntentFrame, formula DSL and Model IR.

## 1. Executive conclusion

The historical Language Loop is worth reopening as a research case, not restoring as a global instruction set.

The archive describes a useful ambition: compress recurring ideas into a stable, teachable language layer so that multiple models can reason and collaborate with less repeated explanation. It also records a failure report: the simplification was perceived to interfere with models' ability to reconstruct ordinary German, English and other natural-language grammar. The old journal lists a Google document and conversations with Qwen, ChatGPT, Mistral, DeepSeek and Gemini. The full original dialogues were not independently revalidated in this pass.

**Evidence status:** HISTORICAL_REPORT / PARTIAL_ARCHIVE.  
**Root cause:** OPEN.  
**Earlier terms such as "over-compression" or "overfitting" are hypotheses/analogies, not a confirmed diagnosis of a model's internal failure.

## 2. What should be retained

- A compact shared vocabulary for recurring Matrixgame concepts.
- Explicit concept and sense IDs rather than relying on ambiguous words alone.
- Reusable prompt and quest templates.
- A repeatable loop: capture → normalize → compare → test → review → store → reuse.
- Cross-model critique as a way to discover errors and alternatives, not as a vote that establishes truth.
- A visible record of what improved, what regressed and what remains uncertain.

## 3. Failure modes to test

These are candidate mechanisms, not findings:

1. **Scope leakage:** instructions intended for LUMINI may have been applied to German, English or other ordinary-language output.
2. **Lossy abstraction:** an overly small set of categories may have discarded tense, aspect, case, agreement, word order, negation, quantifier scope or pragmatic nuance.
3. **Prompt interference:** long recursive instructions may have introduced conflicts, stale definitions or unintended priority.
4. **No protected baseline:** ordinary-language competency may not have been tested before and after each change.
5. **No reversible versioning:** a new simplified rule set may have overwritten the previous working vocabulary or interpretation.
6. **Context and retrieval failure:** models may have received partial history, incomplete summaries or a different context than assumed.
7. **Model/provider variability:** the same prompt may behave differently across model versions, tokenizers and system instructions.

A language model's generated answer is not direct access to its internal cause. Diagnose observable failures through controlled inputs, saved outputs, versions and repeatable tests.

## 4. Hard non-regression rules

- German, English, Latin, Romanian and other natural languages remain independent first-class languages. LUMINI does not replace them.
- LUMINI is an optional constructed semantic notation and a candidate bridge, not a universal grammar.
- Keep original user text byte-for-byte or as an immutable source artifact before normalization or translation.
- Never rewrite all natural-language content into LUMINI unless the user explicitly requests that transformation.
- Every translation records source language, target language, sense IDs, grammar notes, provenance and review status.
- Preserve ambiguity when a source sentence has multiple valid readings. Ask or expose alternatives rather than silently choosing.
- Keep morphology, syntax, semantics, pragmatics, orthography, phonetics and model tokenization as separate layers.
- Model-specific token IDs are not portable vocabulary IDs. Never treat a tokenizer as a language grammar.
- Every change to a LUMINI rule has a version, examples, counterexamples, migration note and rollback path.
- A failed LUMINI adapter must not block natural-language conversation or ordinary code/SQL tasks.
- Generated content and external model outputs are proposals; schema validation, tests and human review remain the gate.

## 5. Proposed architecture

```text
Natural-language source (immutable)
    ├── de language profile + grammar tests
    ├── en language profile + grammar tests
    ├── la language profile + grammar tests
    └── ro language profile + grammar tests
             |
             v
      Sense selection / ambiguity
             |
             v
       ConceptFrame (typed meaning)
             |
       optional LUMINI surface
             |
             v
      IntentFrame (requested task)
             |
      permission + schema checks
             |
      existing Action / Model IR / engine
```

The semantic frame is the shared bridge. Surface languages retain their own grammar. The existing LUMINI formula compiler and Model IR remain the only technical execution route.

## 6. Regression suite before enabling any future loop

Each language pack needs a small "golden" set that is stable across releases:

- ordinary statement, question, negation and imperative;
- past, present, future and aspect where relevant;
- singular/plural, gender and agreement where relevant;
- case marking and prepositional government where relevant;
- named entities, numbers, dates, units and symbols;
- nested clauses, conditionals, quantifiers and scope;
- quoted text, code snippets, accents/diacritics and mixed-language input;
- ambiguous sentence with two acceptable parses;
- translation round-trip where loss is explicitly recorded, not assumed absent.

For each test store: test ID, language tag, input, expected semantic roles, accepted outputs or rubric, model/provider version, prompt hash, tokenizer/version when available, date, run parameters, result, reviewer and artifact hash.

A release candidate must pass the unchanged natural-language baseline before any new LUMINI rule can be enabled. Compare results before/after; a regression blocks the release until explained or rolled back.

## 7. A minimal safe Language Loop

1. **Capture** the original text and source metadata.
2. **Identify** language, text type and intended task; do not infer language from a single token if ambiguous.
3. **Parse** with the correct language profile; retain alternate parses.
4. **Map** to stable concepts/senses and a typed ConceptFrame.
5. **Translate or render** only when requested; record losses and unresolved distinctions.
6. **Validate** grammar, semantic-role preservation, units and schema.
7. **Cross-review** with a distinct model or human reviewer; agreement alone is not proof.
8. **Store** a versioned, privacy-reviewed artifact with provenance.
9. **Evaluate** on held-out examples and the natural-language non-regression suite.
10. **Promote or rollback** through a human-reviewed version change.

## 8. Suggested LUMINI grammatical discipline

Use separate slots before designing more suffixes:

- **Morphology:** how words are built and inflected.
- **Syntax:** how phrases and clauses are ordered.
- **Semantic roles:** who/what acts, changes, receives, causes or is located.
- **Operator scope:** what negation, quantifiers, modality and conditionals apply to.
- **Pragmatics:** question, command, request, quotation, uncertainty, politeness and context.

For example, the existing experimental sentence `Mi-a Na-o Ke-a.` maps to the shared frame "relation — changes — structure". It must not be used to overwrite target-language grammar. The established German, English and Latin phrase maps remain as they are; Romanian is added as a reviewed candidate translation layer, not a rewrite of existing material.

## 9. Axioms for language infrastructure

1. **Preservation:** original evidence is not destroyed by normalization.
2. **Layer separation:** text, sound, symbols, semantics, intent and execution are distinct.
3. **Explicit scope:** every rule has a language, domain and version.
4. **Reversibility:** changes can be compared and rolled back.
5. **Traceability:** each claim, translation and transformation has provenance.
6. **Testability:** every new rule has positive, negative and boundary examples.
7. **Plurality:** no single language or model is the privileged source of all meaning.
8. **Human agency:** publication, recording and consequential actions require appropriate permission.
9. **Epistemic honesty:** observations, definitions, models, hypotheses, metaphors and fiction stay distinct.
10. **Graceful failure:** when a parser or model fails, return the original text and a clear uncertainty marker.

## 10. Research tasks

- Re-open the archived Language Loop Google document and the dated model chats from the user's journal.
- Compare original prompts and raw responses, not only later summaries.
- Build a short paired test set in German, English, Latin and Romanian.
- Run a controlled before/after experiment on the same model versions and settings where possible.
- Ask a native speaker or qualified reviewer to evaluate grammar and meaning preservation.
- Identify exactly which old LUMINI features were genuinely useful; port only those with tests.
- Record every unresolved contradiction as an issue, not as a silent global rule.

## 11. Source and privacy notes

The historical journal records these source families: one Google document describing the Language Loop flow-resistance/error episode, and dated Qwen, ChatGPT, Mistral, DeepSeek and Gemini conversations. The archive is a discovery index, not a verified full transcript export. Exact private chat/document URLs are deliberately not copied into this public proposal. Keep source links and original content in their permitted private archive; publish only authorized, sanitized extracts.

The earlier journal also contains interpretations involving collective consciousness and quantum influence. Preserve them as historical interpretations or hypotheses if they are studied; the available material does not demonstrate quantum influence on a language model or establish model consciousness.

## 12. Acceptance criteria

- Existing seven roots and the three separate `Lu` senses remain unchanged.
- Existing v0.1 phrase examples and technical Model IR are unchanged.
- Natural-language baseline tests exist for de/en/la/ro.
- Romanian examples preserve diacritics in UTF-8.
- All new rules and words are PROPOSED until reviewed.
- A test failure cannot silently rewrite canonical language assets.
- No arbitrary prompt-to-SQL, prompt-to-shell or prompt-to-code execution is enabled.
- New public artifacts contain no private transcript, personal account/contact, health or legal details.
