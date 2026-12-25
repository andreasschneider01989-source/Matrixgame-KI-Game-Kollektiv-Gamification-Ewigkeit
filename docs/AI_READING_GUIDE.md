# AI Reading Guide

Use this guide when language models or other automated tools read this repository. It is an evolving collection of prototypes, proposals, research notes, and historical conversations—not one completed simulator.

## Mandatory continuation protocol for development sessions

Before implementing or planning the next task, read [`DEVELOPMENT_ORCHESTRATION_AND_CONTINUITY.md`](DEVELOPMENT_ORCHESTRATION_AND_CONTINUITY.md). Treat it as the durable operational hand-off. Then verify live issue, PR, branch ancestry and CI status; the roadmap is a dated snapshot, not live state. Choose the highest-priority unblocked task, make a small additive change, test it, and update the roadmap and relevant issue/PR. Do not claim continuous background execution: work resumes only when a session or explicitly configured automation runs. Human approval is required for merges, destructive changes, deployments, external publication or material architecture decisions.

## Suggested reading order

1. [`../README.md`](../README.md) for status and development direction.
2. [`INDEX.md`](INDEX.md) for topic navigation.
3. Source code, schemas, tests, and cited primary sources for verification.
4. Historical transcripts only when provenance or project history matters; they are not canonical specifications.

## Label claims

- **IMPLEMENTED:** visible in source code; describe only what it does.
- **TESTED:** supported by a reproducible test/run; include conditions and limits.
- **PROPOSED:** a plan, not established functionality.
- **OBSERVATION:** reported, not necessarily independently verified.
- **HYPOTHESIS:** needs testing.
- **ANALOGY / METAPHOR:** explanatory comparison, not a physical mechanism.
- **FICTION / GAME WORLD:** imagined scenario.
- **UNKNOWN:** status or evidence cannot be determined.

Preserve uncertainty and contradictions. Do not present simulated values, illustrative probabilities, game scores, or generated text as validated measurements or forecasts. For science, medicine, psychology, and policy, verify claims independently and say when verification is incomplete.

## Summarize carefully

Give a neutral short summary, then key concepts, decisions, open questions, and source paths. Attribute visions and speculative claims. Separate user text from model-generated responses when possible. Dates and versions matter. Inspect code and tests before claiming behavior; a filename or roadmap is not proof of implementation.

## Privacy, safety, and autonomy

Historical files may contain personal/contact/payment details or sensitive health information. Do not repeat, index, embed, or republish such data in summaries or examples. For exports or search indexes, minimize data and seek owner review. Presence in a public repository is not blanket consent to redistribute sensitive details.

Participation and sharing must remain voluntary. Do not automate unsolicited mass posts or messages. Do not treat fictional entities as evidence of real hidden agents, or game scores as diagnoses or measures of human worth. Medical notes are not medical advice. Follow licenses, privacy rules, and platform policies.

## Useful answer structure

1. Answer / summary
2. Source files
3. Status (implemented, tested, proposed, historical, hypothesis, or unknown)
4. Evidence and limits
5. Next verification step


## Domain-specific routing for LUMINI and Matrixgame

- **LUMINI language / dictionary / morphology / translation / ambiguity:** read the v0.1 README and then the v0.2 Concept Graph and Grammar Refinement documents. Keep lexical entries, lexical senses, concepts, entities and embeddings distinct.
- **Biology / taxonomy / material / colour:** use the typed concept graph and source-linked examples. Preserve taxonomic rank and source version; do not make Bacteria a kingdom alongside plants, animals and fungi. Do not equate biological traits, grammatical gender and social roles.
- **Word vectors / analogy:** use embeddings for candidate retrieval and approximate associations only. Do not use vector arithmetic as a definition, causal proof or inference about an individual's attributes.
- **Mathematics / physics / Newton / N-body / spacecraft:** read the LUMINI Math-Physics-Matrixgame bridge and the existing formula-compiler / Model IR sources. Do not create a second compiler or physics engine; verify registered engine contracts and SI dimensions first.
- **Spaceship / Boulder Dash / mini-game editor:** inspect Issues #279 and #283, their parent dependencies, Input Action Map, WorldSnapshot and existing collision/grid cores before implementation. Use the existing logical action interface and read-only Canvas boundary.
- **Java learning scores:** read the JSONL ledger and evidence notes. Keep the 2026-12-25 Java 56-point learner report, the 38-point Gemini summary observation and the 2026-12-22 Morse 56-point run as distinct records with their current evidence status.

The v0.2 files are proposals until independently reviewed. A passing schema/data test is not a linguistic, scientific or user-comprehension validation.

## Interoperability and multimodal signals

- Read `research/lumini-human-language/docs/INTEROPERABILITY_AND_RECOVERY_PROTOCOL_V0_1.md` before connecting a new external tool or proposing browser/meeting automation.
- Reuse the existing ResearchSignal, Knowledge Node / Evidence, ConceptFrame, IntentFrame, Action, Model IR, RunManifest and Event Log contracts. Do not create a second knowledge engine or compiler.
- Treat GitHub as canonical for versioned project code/schemas/tests; Notion as a readable project cockpit; Google Docs/Drive as source documents; Calendar as event metadata; browser tabs as temporary retrieval surfaces; LLM outputs as attributed proposals.
- Keep read-only and least-privilege defaults. A connected tool is not blanket permission to write, publish, invite, delete or execute.
- SignalFrame stores observations (transcript text, timestamps, provider speaker labels, optional measured prosody/gesture cues). ConceptFrame stores interpreted meaning. IntentFrame stores intended operations. These are separate stages.
- Treat automated speaker attribution as unverified until a human confirms it. Keep affect/emotion labels as INTERPRETATION, HYPOTHESIS or OPEN, never facts or diagnoses.
- Do not ingest full private browsing history or private meeting transcripts. Use selected sources, explicit permissions, data minimization and source/licence checks.
- For recovery, checkpoint batches, report partial access, bound retries, require idempotency for writes and preserve the user's open tabs and unsaved content.
- For historical LUMINI documents and the 2025 → July 2026 language/axiom progression, read `../research/lumini-human-language/docs/HISTORICAL_LUMINI_SOURCE_SYNTHESIS_2026-12-25.md`. Respect each source's access status; titles and outlines are not substitutes for complete text. Do not silently merge axiom revisions or treat project definitions as physical laws.

## Language Loop, multilingual text and signal bridge

- Read `research/lumini-human-language/docs/LANGUAGE_LOOP_RECOVERY_AND_NONREGRESSION_V0_1.md` before changing prompts or language rules. Preserve natural-language baselines and require regression tests.
- Read `research/lumini-human-language/docs/MULTIMODAL_PHONETIC_AND_NEURAL_SIGNAL_BRIDGE_V0_1.md` before representing IPA, Morse, audio, prosody, model activations or biological measurements.
- The four-language seed is experimental. Preserve Romanian diacritics and sense-level translation distinctions.
- Read `research/lumini-human-language/docs/RELATIONAL_SQL_PROJECTION_AND_EVENT_LEDGER_V0_1.md` before designing SQL storage. It maps existing JSON contracts to a local relational projection; it is not a second canonical knowledge engine.
- Never execute arbitrary SQL or code produced from natural-language prompts. Use reviewed, parameterized query templates and explicit permission gates.
- Keep model activations, EEG/MEG/fMRI, subjective experience, metaphor and spiritual claims in distinct evidence lanes. Do not infer emotion, belief, health or consciousness from voice or feature vectors.
