# Matrixgame Knowledge Forge — progress report
**Date:** 2026-12-25  
**Prototype:** Knowledge Forge 0.2.1  
**Evidence status:** user-supplied browser run export plus local automated software tests

## Observed learning result

The 12-item German recall round (seed 42) recorded 11 correct answers, one incorrect answer, 22 points and no hint use: **91.67% accuracy**. The round duration was 385,345 ms (6 min 25 s).

| Difficulty | Correct | Attempts |
|---|---:|---:|
| Level 1 | 3 | 4 |
| Level 2 | 5 | 5 |
| Level 3 | 3 | 3 |

The sole error was a level-1 biochemistry question about the cellular location of glycolysis. It is recorded as a narrow review target, not as evidence of a general knowledge deficit. The local v0.2.1 question bank adds three foundation questions on glycolysis location, pyruvate product and net ATP yield. Scientific source: OpenStax Biology 2e, section 7.2.

## Current prototype changes

- 36 curated questions across 11 domains, bilingual German/English.
- Existing LUMINI seven-root lexicon and IOO feedback motif retained as project definitions, not scientific laws.
- Source-of-truth files separated into JSON question bank, JavaScript application, CSS and HTML template.
- Python builder generates offline HTML and a byte-identical .html.txt source mirror.
- Automated Node tests cover question-bank invariants, generated output and seeded UI smoke test.
- A detailed user-supplied per-question export is retained locally only; this repository contains aggregate metrics only.

## Cross-tab synthesis

Project contexts reviewed on 2026-12-25 repeatedly point to one design direction: a reusable knowledge layer, provenance-aware learning records, open modular tools, resilient offline operation and a shared didactic loop.

The useful interdisciplinary chain is:
logic and mathematics → computing and data models → SI/physics → chemistry nomenclature → biochemistry and metabolism → biology and evolution → measurement and causal inference → language/LUMINI → learning/didactics → cooperative simulation and future planning.

A future shared knowledge object should have stable concept ID, multilingual labels, scoped definition, epistemic status, source/provenance, relations, version and tests. JSON/JSON-LD and W3C PROV are possible standards references; they are proposals for mapping, not yet a canonical Matrixgame contract.

## Evidence and model boundaries

- LUMINI roots and the IOO cycle are project-defined vocabulary and models. The meaning of Lu remains contextual until a reviewed grammar decision is made.
- AlphaZero-style self-play is a future didactic inspiration, not a feature claimed to exist in this browser prototype.
- The Tak Eternal Protocol snippet visible in a project chat requires repair and compilation before it can be treated as working code.
- "rho" / flow resistance remains a metaphor unless operationally defined through measurable quantities such as build failures, retrieval time, unresolved dependencies, schema errors and sync conflicts.
- Longevity questions distinguish biomarkers and mechanisms from validated clinical outcomes; no eternal-youth claim is made.

## Existing GitHub integration points

- Issue #22: existing LUMINI compiler and typed Model IR.
- Issue #279: first reproducible shared 2D world and common human/AI action interface.
- Issue #283: declarative mini-game packages, explicitly reusing existing engines and contracts.
- Draft PR #291: Java training register. Browser exports are not silently labelled as Java console transcripts or chat transcripts.
- Draft PR #293: standalone Java Condition Quest component; not yet the shared Canvas quest runtime.

Knowledge Forge remains an offline learning client. Any future adapter to PR #291 must explicitly recognize browser-export provenance. No second compiler, Canvas, game-state or quest engine is introduced.

## Resilience pattern

Local-first capture → schema validation → deterministic build/test → versioned aggregate → reviewable draft PR → human-approved merge. A later offline synchronization layer can use queued, idempotent events, checksums, conflict detection and recovery tests. NASA's delay/disruption tolerant networking is a useful store-and-forward architecture reference, not a claim that a Matrixgame interplanetary network exists.

## Automated checks

- 36 question records, 11 domains, unique IDs and bilingual answer data: PASS.
- HTML build, embedded bank and byte-identical text mirror: PASS.
- Seeded UI initialization and four-choice rendering: PASS.
- Full visual browser and clean Windows manual playtest: still OPEN.

## Privacy

The public record contains only an anonymous aggregate: attempt count, accuracy, points, hint count, level/domain summaries and the one review topic. Raw event timestamps and selected/correct answer indices remain in the learner's local private export and are not included in this branch.
