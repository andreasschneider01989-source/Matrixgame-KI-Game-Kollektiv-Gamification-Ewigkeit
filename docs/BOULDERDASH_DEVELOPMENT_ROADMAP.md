# BoulderDash Development Roadmap

**Last updated:** 2026-11-29  
**Current track:** Level authoring and safe iteration  
**Working rule:** Stable Mode first; Exploratory Mode isolated from tested functionality.

## 1. Product direction

BoulderDash is being developed as a compact, deterministic Java/Swing game and a proving ground for reusable Matrixgame/LUMINI systems:
- Configurable and reproducible simulation core.
- Versioned, portable level definitions.
- Safe visual level editing with validation before applying changes.
- Reversible editing operations.
- Later: richer authoring tools, replayable scenarios, measurable game variables, and bridges to Second Earth / Matrixgame.

Preserve existing gameplay, the variable projection view, and any established zoom/pan or Infinity Canvas behavior. New work should be additive and modular.

## 2. Current phase map

| Phase | Scope | State |
|---|---|---|
| 1 | Configurable deterministic core | Draft PR #103; earlier successful regression runs |
| 2A | Versioned JSON level definition | Draft PR #105; latest regression run passed |
| 2B | Swing settings and model integration | Draft PR #107; earlier regression passed; legacy trigger scope corrected |
| 2C | Mouse-based draft level editor | Draft PR #109; latest regression run passed |
| 2D | Bounded editor undo/redo history | Draft PR #111; latest regression run passed |
| 2E | Transactional brush strokes and editor affordances | Implemented in draft PR #112; Phase 2E CI passed |
| 3 | Single-pass entity synchronization in simulation | Implemented in Draft PR #114; Java 17 push and PR regression passed |
| 2F | Previewable connected-region fill | Draft PR #118 open; Java 17 branch and PR regression passed |
| 2G | Rectangular selection, safe copy/paste and move | Draft PR #119 open; Java 17 branch and PR regressions passed |
| Later | Replay, scenario analytics, Infinity Canvas integration | Exploratory backlog |

**Stacked review order:** #103 → #105 → #107 → #109 → #111 → #112 → #114 → #118 → #119.  
Do not merge draft pull requests without explicit user approval.

## 3. Verified automated validation

- Phase 2D Editor History: run 46222233575 — passed Java 17 compilation and JSON, model-integration, and editor-history tests.
- Phase 2D PR Regression: run 46222233640 — passed.
- Phase 2C Mouse Editor: run 46222701799 — passed.
- Phase 2D PR Regression: run 46222701796 — passed.
- Phase 2D Editor History: run 46222701808 — passed.
- Phase 2 JSON core: run 46222701935 — passed.
- Phase 2E Transactional Strokes: run 46222936045 — passed Java 17 compilation plus JSON, model-integration, and editor transaction tests.
- Phase 2C Mouse Editor: run 46222935957 — passed.
- Phase 2D Editor History: run 46222936016 — passed.
- Phase 2 JSON core: run 46222935943 — passed.

These results validate headless compilation and automated tests, not actual Windows desktop interaction.

## 4. CI diagnosis and correction

On 2026-11-29, Phase 1 and Phase 2B workflows ran on later stacked PRs because their pull_request triggers were too broad. Their older compile steps then failed against newer source layouts. The failures were workflow-scope/configuration failures, not evidence that the new Phase 2D/2E editor logic failed.

The Phase 1 and Phase 2B workflow files were updated on both the Phase 2C and Phase 2D branches to constrain pull_request events to their intended base branches:
- Phase 1 → `feature/boulderdash-phase-1-configurable-core`
- Phase 2B → `feature/boulderdash-phase-2-json-level-core`

Runs 46222935973 (Phase 1) and 46222936005 (Phase 2B) predate the latest Phase 2D-base correction and still show the old trigger behavior. A fresh PR merge-ref run is needed before declaring the trigger cleanup fully verified for Phase 2E.

## 5. Phase 2E delivered behavior

- Mouse press begins a draft transaction.
- Drag events paint into the transaction.
- Mouse release commits one history entry for the entire stroke.
- No-op strokes do not create history.
- Cancellation restores the pre-stroke draft without disturbing existing redo history.
- Undo/Redo controls reflect whether their stacks contain actions.
- Direct single-cell edits and marker moves remain undoable.
- The 100-state cap and draft isolation remain intact.

Phase 2E does not rewind simulation ticks, player actions, or savegames.

## 6. Phase 3 — simulation efficiency

- Removed a redundant entity-projection rebuild from the player-move substep.
- The accepted action now performs one authoritative full-grid entity rebuild after its environment tick rather than one before and one after gravity.
- Added a diagnostic rebuild counter and regression checks for exactly one rebuild per accepted move.
- Verified projection consistency for gem collection and pushed/falling rocks.
- No gameplay rules or physics parameters changed.
- No wall-clock benchmark is claimed; the improvement is a reduction from two to one full-grid projection scans on the accepted-move path.

See `docs/BOULDERDASH_PHASE_3_SINGLE_PASS_ENTITY_SYNC.md`.

**Verified CI (Java 17):**
- Phase 3 branch workflow: run 46224645470 — passed compilation and all four regression suites.
- Phase 3 PR merge-ref workflow: run 46224650457 — passed; latest roadmap-only head run 46225999149 — passed.
- Phase 2D, Phase 2C, and Phase 2 JSON PR regressions: runs 46224650412, 46224650414, and 46224650441 — passed.
- The legacy Phase 1 and Phase 2B workflows no longer trigger on this later stacked PR after their base-branch filters were narrowed.
- Windows desktop GUI verification remains pending.

## 7. Phase 2G — rectangular selection and region transforms

- Drag-selects a normalized rectangular area of interior cells and draws a selection outline.
- Copies the selected region into an editor-local clipboard.
- Provides destination preview for paste and move operations.
- Paste and move are each one Undo/Redo transaction; overlapping moves are supported.
- Rejects boundary-crossing destinations and rectangles containing the unique player/exit markers.
- All transforms remain draft-only; schema validation and atomic Apply remain the runtime commit boundary.
- Headless tests cover selection normalization, copy/paste, move, boundary rejection, marker protection, and one-step undo/redo.

**Verified CI (Java 17):**
- Phase 2G branch workflow: run 46226010831 — passed compilation and all four regression suites.
- Phase 2G PR merge-ref workflow: run 46226015973 — passed compilation and all four regression suites.
- Phase 2D, Phase 2C, and Phase 2 JSON PR regressions: runs 46226015924, 46226015919, and 46226015941 — passed.
- Windows drag-selection and preview rendering remain pending manual verification.

**Later exploratory directions:**
- Level replay and deterministic scenario analytics.
- Richer tile metadata and environmental variables.
- Infinity Canvas integration as a separate additive module.
- Reproducible Eclipse import package and JAR build workflow.

## 8. Q84.1 — reproducible simulation benchmark

- Added an isolated fixed-seed benchmark harness in `benchmarks/boulderdash/BoulderDashSimulationBenchmark.java`.
- Reports per-run nanoseconds per environment tick and median; reports per-thread allocated bytes when supported by the JVM.
- Verifies exact entity projection rebuild accounting and identical final-state fingerprints across repeated runs.
- Default local and CI profile: 5,000 warm-up ticks, 20,000 measured ticks, 5 repetitions.
- First Ubuntu / Temurin Java 17.0.21+2 reference: median 4,448 ns/tick and 20,376 allocated bytes/tick; observed time range 3,659–5,007 ns/tick.
- All five final-state fingerprints matched; each run recorded 25,001 entity rebuilds (one initial plus one per tick).
- This is a first baseline, not a before/after comparison or speedup claim. Timing is runner-specific.
- Draft PR #120; Issue #120. No gameplay or physics changes.

See `docs/BOULDERDASH_Q84_1_SIMULATION_BENCHMARK.md`.

## 9. Personal Future Quest architecture

- Added a privacy-first design document for a human-controlled future-planning and motivation-support loop.
- Uses optional self-reflection dimensions: wellbeing, competence, connection, self-efficacy, and resources.
- Defines REGENERATION, STANDARD, and EXPLORATION modes, plus the flexible loop Stabilize → Connect → Create → Reflect.
- Models scenarios with explicit assumptions, uncertainty, reversibility, and review indicators; does not claim deterministic prediction.
- Public GitHub stores generic schemas and synthetic examples only. Private journals, health/medication details, finances, contact data, and identifiable personal history are explicitly excluded.
- Draft PR #121; Issue #121. Documentation only.

See `docs/PERSONAL_FUTURE_QUEST_ARCHITECTURE.md`.

## 10. Personal Future Quest P0 — offline-first data contracts

- Implemented an independent Java 17 module in `src/matrixgame/personalquest/PersonalFutureQuest.java`.
- Defines DailyState, Quest, DecisionOption, Outcome, and Evidence records.
- Human-selected modes: REGENERATION, STANDARD, EXPLORATION; capacity caps effort without inferring the mode from self-reports.
- Deterministic QuestGenerator returns at most three suggestions and may return none.
- Suggestions are reversible, never scheduled or executed automatically, and rest is a valid outcome.
- Seven synthetic regression groups pass on the branch and PR merge ref.
- Draft PR #122 follows architecture PR #121. No personal data or free-text journals are stored.

See `docs/PERSONAL_FUTURE_QUEST_P0.md`.



## 11. Personal Future Quest P1 — local learning and public-safe sharing

- Added `QuestLearningStore` as an opt-in, offline-only storage contract.
- The caller must choose the file path and explicitly invoke save; no default path, network, telemetry, identity, free-text journal, or automatic upload exists.
- Only five coarse counters are stored: COMPLETED, PARTIAL, DEFERRED, DECLINED, RESTED.
- Only explicitly user-confirmed outcomes may update the learning counters.
- `PublicShareCard` produces generic Markdown template information and excludes personal outcomes and measurements; generation does not publish.
- Four synthetic P1 test cases are included. The Java 17 workflow is configured; a successful CI result has not yet been confirmed.
- Draft PR #124; Issue #123.

See `docs/PERSONAL_FUTURE_QUEST_P1.md`.

## 12. Eclipse import and reusable library JAR

- Source and test files are moved to package-conventional paths matching `matrixgame.personalquest`.
- Focused Eclipse `.project` and `.classpath` metadata target JavaSE-17 and include only the Personal Future Quest package.
- Local Windows PowerShell instructions are documented.
- A GitHub Actions workflow compiles the module, runs P0/P1 synthetic tests, builds a reusable library JAR, and uploads the artifact.
- The JAR is a library, not a standalone application; no Main-Class is claimed.
- Draft PR #126; Issue #125. Automated result and local Windows Eclipse import are pending.

See `docs/ECLIPSE_PERSONAL_FUTURE_QUEST.md`.

## 13. Public participation and community onboarding

- Added a contribution guide with participation paths for players, learners, researchers, testers, translators, developers, and reviewers.
- Added a public participation plan that builds on the existing Collective Improvement Network and accessibility research.
- README entry links are proposed in Draft PR #128; Issue #127.
- Issue #129 (PUB-001) invites a first-time reader review without coding or personal disclosure.
- This is a documentation/onboarding proposal, not evidence that a functioning global participation network or autonomous agent network already exists.

See `docs/MATRIXGAME_PUBLIC_PARTICIPATION_PLAN.md` and `CONTRIBUTING.md`.

## 14. Engineering rules

- Stable Mode: preserve known-good behavior and existing public constructors.
- Exploratory Mode: new concepts live in isolated branches and do not replace stable code until tested.
- Prefer small PRs with explicit scope, tests, and a concise design note.
- Validate before applying: editor draft → schema validation → atomic model update.
- Keep CI workflows phase-scoped and sparse-checkout lists aligned with their compile commands.
- Report automated tests, manual GUI tests, and unverified assumptions separately.
- Never claim a desktop GUI test was performed unless it actually was.
- Do not merge draft PRs without explicit approval.

## 15. Next actions

1. Keep PR #112 → #114 → #118 → #119 in the editor/simulation chain; review PRs #120 (benchmark) and #121 (future-quest architecture) as separate follow-ons from #119; PR #122 is the offline P0 implementation stacked after #121. Keep all Draft; do not merge without approval.
2. Phase 3, Phase 2F, and Phase 2G automated Java 17 regressions are green.
3. Q84.1 has a first recorded baseline (4,448 ns/tick median; 20,376 bytes/tick on the documented runner). Next, compare any candidate optimization against this exact fixed-seed profile before claiming improvement.
4. Schedule Windows GUI verification of editor layout, file dialogs, fill preview, rectangle drag-selection, transform preview, keyboard focus, and existing zoom/pan when ready.
5. Personal Future Quest P1 is implemented in a draft branch: opt-in local aggregate counts, explicit user confirmation, and a separate generic share-card contract. Java 17 CI result is not yet confirmed.
6. Eclipse import metadata and a reproducible Java 17 library-JAR workflow are prepared in Draft PR #126; Windows Eclipse verification and the Actions artifact remain pending.
7. Public onboarding and contribution guidance are proposed in Draft PR #128; Issue #129 is the first non-code newcomer review quest.
8. Keep the public participation plan aligned with the existing Collective Improvement Network and global accessibility documents.
9. After editor stabilization, explore deterministic replay/scenario analytics as an isolated module for Matrixgame and Second Earth integrations.
