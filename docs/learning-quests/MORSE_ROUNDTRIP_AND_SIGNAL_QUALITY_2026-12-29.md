# MORSE-ROUNDTRIP-001 — Bidirektionale Codierung, Normalisierung und unabhängige Prüfung

**Status:** SPECIFIED / next playtest  
**Game family:** Morse bidirectional translation  
**Evidence input:** aggregate run dated 2026-12-29; no raw per-item event stream is published  
**Primary objective:** distinguish symbol knowledge, sequence handling and response-format correctness.

## Why this quest exists

The latest visible run reached 69 points with 69/69 game-marked correct answers: 32 Alphabet → Morse and 37 Morse → Alphabet. The preceding attempt had one marked error where the submitted answer was "t s" and the game expected "TS". That event may be a separator-normalization problem, but the exact grader code has not been inspected.

This quest therefore tests both knowledge directions and the interface contract between human-readable text and encoded symbols. It does not treat the run score as an IQ or general-intelligence measure.

## Learning stages

1. **Recognize:** map individual letters to their Morse codes and back.
2. **Encode:** convert multi-letter strings to Morse while preserving letter order.
3. **Decode:** convert multi-symbol sequences back to letters.
4. **Round trip:** verify encode(decode(code)) and decode(encode(text)) under a declared profile.
5. **Normalize:** handle case and harmless spacing consistently while preserving actual word boundaries.
6. **Transfer:** apply the same parse/normalize/validate method to another symbol system, such as binary/hexadecimal or a LUMINI token stream.

## Parser and grader contract

The implementation should define these separately:

- **Character token:** one letter or one supported extended character.
- **Letter boundary:** separates adjacent Morse code symbols in a word.
- **Word boundary:** explicit separator between words; it must not be erased by blanket whitespace deletion.
- **Normalization:** trim leading/trailing whitespace, Unicode-normalize to NFC, and apply case-folding only to decoded alphabetic output.
- **Profile:** versioned International Morse base plus any selected national extensions. German Ä/Ü handling must be explicit, not silently assumed universal.
- **Grading:** report semantic mapping errors separately from formatting/segmentation errors.

### Required examples

- A → .- and .- → A.
- TS → - ... and - ... → TS under the declared letter-boundary convention.
- German extension examples for Ä and Ü using the exact game profile.
- Negative tests where a missing symbol, reordered symbol or changed word boundary must still fail.

Do not globally remove every space from every mode. A space may separate Morse letters in an encoded word, while a slash or another declared token may represent a word boundary. Normalization must be mode-aware.

## Acceptance criteria

- [ ] A deterministic task seed reproduces the same prompt and expected result.
- [ ] Both directions are measured independently.
- [ ] Round-trip tests pass for the supported alphabet profile.
- [ ] Whitespace normalization accepts only harmless variations.
- [ ] Word boundaries, missing letters and reordered tokens remain detectable.
- [ ] Ä/Ü mappings have explicit profile identifiers and tests.
- [ ] Every scored response can be traced to a task ID and ruleset version locally.
- [ ] Public sharing emits aggregate-only data by default; raw item logs remain local unless separately opted in.
- [ ] A verifier independent of the task generator checks a sample of generated tasks.
- [ ] No speed penalty, streak punishment or loss of earned XP is used.

## Collective AI task routing

A small task packet can be divided into bounded roles:

| Role | Responsibility | Output |
|---|---|---|
| Task generator | Create seeded items and declared profile | TaskSpec |
| Coach | Offer one hint without disclosing the answer | Hint |
| Independent verifier | Recompute expected mapping using a separate table or implementation | VerificationResult |
| Run analyst | Calculate counts, mode splits, accuracy and provenance | TrainingRunAggregate |
| Quest router | Select the next task from verified error categories | NextQuest |
| Human learner/reviewer | Decide whether the explanation and normalization are fair | Accepted / revise |

The task router may recommend a learning exercise. It must not infer clinical state, general intelligence or personal worth from a score. Any action in a real-life workflow remains under the person's control; the game does not automatically execute consequential actions.

## Responsible reward model

- XP may reward completion, a correct answer, a reproducible round trip or a useful verified correction.
- No XP is removed for a wrong response, skipped item, pause or unfinished session.
- Accuracy, duration and mode coverage remain separate dimensions.
- A public leaderboard may compare only entries sharing the same game, build, ruleset and mode profile.
- Cross-game raw score rankings are not meaningful and must not be created.

## Interfaces to existing Matrixgame structures

- **Run aggregate:** [training-run-aggregate.schema.json](../../matrixgame-protocol/training-run-aggregate.schema.json)
- **Local validation:** [validator](../../scripts/validate_training_run_aggregate.py)
- **Comparable leaderboard helper:** [training-run-aggregate.js](../../matrixgame-protocol/training-run-aggregate.js)
- **Shared state protocol:** [Matrixgame Protocol](../../matrixgame-protocol/README.md)
- **Strategy decision traces:** [Cognitive Training & Multiplayer Go Strategy Lab PR #324](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/pull/324)
- **Portable quest/action contracts:** [Cross-game QuestSpec PR #326](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/pull/326)
- **Collective integration hub:** [Issue #300](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/issues/300)

## Next micro-action

Run a short, untimed 10-item round with both directions and the extended character profile enabled. Preserve only the aggregate unless the learner explicitly chooses a local raw-log export.
