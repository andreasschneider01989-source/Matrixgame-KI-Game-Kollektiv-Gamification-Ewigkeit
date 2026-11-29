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
| 3 | Single-pass entity synchronization in simulation | Implemented in draft PR (Issue #113); CI pending |
| 2F | Previewable connected-region fill | Implemented in Draft PR #117; Java 17 push and PR regressions pending |
| Later | Replay, scenario analytics, Infinity Canvas integration | Exploratory backlog |

**Stacked review order:** #103 → #105 → #107 → #109 → #111 → #112 → #113 → #117.  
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

## 7. Phase 2F — previewable connected-region fill

- Added one-shot fill mode using the selected tile tool.
- Hover preview shows the four-neighbor connected region before mutation.
- Iterative flood fill avoids recursion and limits work to the selected region.
- Outer boundary and unique player/exit markers are protected.
- The bulk edit is one undo/redo transaction.
- Gem target is recalculated once after the operation.
- Draft isolation and atomic Apply remain unchanged.

See `docs/BOULDERDASH_PHASE_2F_REGION_FILL.md`.

## 8. Next candidate increments

**Phase 2G — rectangular selection (candidate only):**
- Optional rectangle selection for moving or copying a tile region.
- Preview selected cells before applying a transform.
- One selection transform equals one undo transaction.
- Preserve boundary and marker invariants.

**Later exploratory directions:**
- Level replay and deterministic scenario analytics.
- Richer tile metadata and environmental variables.
- Infinity Canvas integration as a separate additive module.
- Reproducible Eclipse import package and JAR build workflow.

## 8. Engineering rules

- Stable Mode: preserve known-good behavior and existing public constructors.
- Exploratory Mode: new concepts live in isolated branches and do not replace stable code until tested.
- Prefer small PRs with explicit scope, tests, and a concise design note.
- Validate before applying: editor draft → schema validation → atomic model update.
- Keep CI workflows phase-scoped and sparse-checkout lists aligned with their compile commands.
- Report automated tests, manual GUI tests, and unverified assumptions separately.
- Never claim a desktop GUI test was performed unless it actually was.
- Do not merge draft PRs without explicit approval.

## 9. Next actions

1. Confirm Phase 2E workflow trigger cleanup with refreshed PR runs.
2. Keep PR #112 stacked on PR #111 and in Draft.
3. Validate Phase 3 single-pass entity synchronization with the focused Java 17 workflow and PR checks.
4. Continue with Phase 2F region-fill editor work in its separate stacked PR.
5. Later create a reproducible Eclipse import package and JAR through a dedicated build workflow.
6. Schedule Windows GUI verification when ready; connector-based GitHub work does not require a new login.
