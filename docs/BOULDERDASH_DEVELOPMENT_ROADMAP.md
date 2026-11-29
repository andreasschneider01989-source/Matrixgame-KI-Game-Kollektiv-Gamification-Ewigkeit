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
| 2A | Versioned JSON level definition | Draft PR #105; earlier successful regression runs |
| 2B | Swing settings and model integration | Draft PR #107; automated regression previously successful |
| 2C | Mouse-based draft level editor | Draft PR #109; follow-up CI passed |
| 2D | Bounded editor undo/redo history | Draft PR #111; follow-up CI passed |
| 2E | Transactional brush strokes and editor affordances | Planned in Issue #112; not implemented |
| 2F | Rectangular selection / fill tools | Candidate follow-up; not committed to scope |
| Later | Replay, scenario analytics, Infinity Canvas integration | Exploratory backlog |

**Stacked review order:** #103 → #105 → #107 → #109 → #111.  
Do not merge draft pull requests without explicit user approval.

## 3. Verified Phase 2D behavior

GitHub Actions run 46222233575, workflow "BoulderDash Phase 2D Editor History", completed successfully:
- Java 17 compilation succeeded.
- JSON regression suite succeeded.
- model integration suite succeeded.
- mouse editor / history regression suite succeeded.

The PR regression run 46222233640 also completed successfully. Follow-up runs after the documentation and CI-scope update also passed:
- Phase 2C Mouse Editor: run 46222701799.
- Phase 2D PR Regression: run 46222701796.
- Phase 2D Editor History: run 46222701808.
- Phase 2 JSON core: run 46222701935.

These results validate headless compilation and automated tests, not actual Windows desktop interaction.

Phase 2D adds:
- Maximum 100 undo snapshots.
- Redo stack cleared by a new edit after undo.
- Grid and gem target stored together.
- Toolbar actions and Ctrl+Z / Ctrl+Y.
- No-op painting does not create history entries.
- Reload and successful apply reset the history baseline.

## 4. CI diagnosis and correction

On 2026-11-29, Phase 1 run 46222233607 and Phase 2B run 46222233608 failed on the Phase 2D pull-request merge ref because their pull_request triggers were too broad. Their compile steps were designed for earlier phase snapshots and did not include the newer editor classes.

This was a workflow-scope/configuration failure, not evidence that Phase 2D code failed. The Phase 1 and Phase 2B workflow files were updated on `feature/boulderdash-phase-2c-mouse-editor` to constrain pull_request events to their intended base branches:
- Phase 1 → `feature/boulderdash-phase-1-configurable-core`
- Phase 2B → `feature/boulderdash-phase-2-json-level-core`

Follow-up runs show only the intended Phase 2C/2D and Phase 2A checks on the latest Phase 2D commit; the unrelated Phase 1 and Phase 2B workflows no longer trigger for this later stacked PR. The trigger cleanup is therefore verified for the current PR path.

## 5. Phase 2E proposal

**Goal:** make drag painting behave like one user intention rather than dozens of independent edits.

Suggested scope:
1. Treat mouse press → drag → release as one editor transaction.
2. One Undo reverses the complete brush stroke; Redo restores it.
3. Keep direct single-cell edits and marker moves atomic.
4. Ensure a no-op stroke creates no history entry.
5. Keep the 100-state bound and existing draft isolation.
6. Disable Undo/Redo controls when their respective stacks are empty, and update them after every history transition.
7. Add deterministic headless regression tests for multi-cell strokes, cancellation, no-op strokes, and redo invalidation.

**Out of scope:** game simulation rewind, savegame history, collaborative editing, and changes to the game engine.

## 6. Engineering rules

- Stable Mode: preserve known-good behavior and existing public constructors.
- Exploratory Mode: new concepts live in isolated branches and do not replace stable code until tested.
- Prefer small PRs with explicit scope, tests, and a concise design note.
- Validate before applying: editor draft → schema validation → atomic model update.
- Keep CI workflows phase-scoped and sparse-checkout lists aligned with their compile commands.
- Report automated tests, manual GUI tests, and unverified assumptions separately.
- Never claim a desktop GUI test was performed unless it actually was.
- Do not merge draft PRs without explicit approval.

## 7. Next actions

1. Keep PR #111 stacked on PR #109 and draft.
2. Implement Phase 2E (Issue #112) only after confirming the current editor-history branch remains green.
3. Later create a reproducible Eclipse import package and JAR through a dedicated build workflow.
4. Schedule Windows GUI verification when the user is ready; no GitHub re-login is required for the current connector-based work.
