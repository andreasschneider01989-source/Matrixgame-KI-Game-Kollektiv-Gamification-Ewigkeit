# Matrixgame Regenerative Safe Point — 1 January 2027

**Savepoint ID:** `matrixgame-regenerative-2027-01-01`  
**Status:** CURATED HANDOFF / OPEN DRAFT PR  
**Purpose:** establish a recoverable starting point for the next Matrixgame session.

## Canonical repository

`andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit`

Default branch: `main`  
Main was not modified by this savepoint. All new material is on the feature branch `research/2027-01-01-matrixgame-grand-synthesis` and its review PR.

## Stable game and simulation anchors

| Anchor | Where to find it | Preservation rule |
|---|---|---|
| Collective RTS Lab v0.8 | `games/collective-rts/`, savepoint branch `savepoint/matrixgame-collective-rts-v0.8-2026-12-26`, PR #313 | Do not overwrite; 17/17 adapter tests reported and owner-playtested |
| Gravity Java engine | `gravity/` and existing Java sources | Keep Java engine authoritative; use explicit snapshots and units |
| Gravity Infinity Workbench v0.2 | PR #359 savepoint note, Issue #350 precision programme | Keep v~1/r observation as hypothesis; run convergence tests |
| Gravity & Decision Workbench Web | PR #364, branch `feature/gravity-matrixgame-web-workbench-2027` | Additive companion; binary parity only is currently verified |
| Infinity Simulation Lab 0.1.0 | PR #361, branch `feature/infinity-simulation-lab-0.1.0-2027-01-01`, Issue #362 | Follow M0–M8; do not start parallel engines |
| Matrix Control Deck v0.3.0 | PR #365, branch `feature/matrix-control-deck-v0.3.0-2027-01-01` | UI navigation/sidecar only; not canonical simulation state |
| LUMINI language layer | PR #305 and stacked PR #326 | Preserve current compiler/Model IR; review dependency order |
| Grid Tactics | PR #348 and preceding feature branches | Keep GUI visual test distinct from engine self-tests |

## Open PRs relevant to this savepoint

- #313 — RTS v0.8 stable group-control savepoint.
- #305 — LUMINI human-language layer (parent for #326).
- #326 — Grid/Canvas cross-game QuestSpec reference slice, stacked on #305.
- #342 / #345 — 143-video Aristotle-to-String-Theory learning pipeline.
- #359 — Gravity Infinity Workbench v0.2 savepoint documentation.
- #360 — 31 Dec open-tab ResearchSignal batch.
- #361 — Infinity Simulation Lab 0.1.0.
- #363 — voice/chat interaction specification only.
- #364 — Gravity & Decision Workbench Web.
- #365 — Matrix Control Deck state adapter v0.3.0.

All are open drafts or open PRs at the time of this snapshot. Verify current state before starting future work.

## Verified CI snapshot

- This safe-point PR #366: Python application run #53129901111 passed; pytest reports **51 passed**. The previous 31 Dec baseline run had 45 passed, so the six new checks were included.

- PR #361 Python workflow #53095029676: success.
- PR #364 Matrixgame CI #53097488381: success (browser gravity tests and Java tests).
- PR #365 Python workflow #53099042437: success.
- PR #360 Python workflow #53082640189: success.

Do not upgrade these to claims of complete integration or scientific validation. They verify the workflows and tests that actually ran.

## Session refresh — Gravity Web Workbench and decision records (1 January 2027)

### Verified remote state

- Gravity Web Workbench PR [#364](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/pull/364) is **open, draft, and not merged**. Its branch is `feature/gravity-matrixgame-web-workbench-2027`, at verified head commit `5668654a96bb6a281431da5b7dbc54232600ee6e`.
- Its GitHub Actions run **#472** (run ID `53097488381`) completed with conclusion **success** on that exact head commit: [Matrixgame CI run #472](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/actions/runs/53097488381).
- Verified browser workbench files include `index.html`, `app.mjs`, `gravity-engine.mjs`, `decision-engine.mjs`, `package.json`, `README.md`, `Run-Workbench.bat`, snapshot schema/examples, Node tests, and the Java snapshot CLI adapter.
- CI covers Java compilation, browser syntax and Node tests, existing Matrix Core and Infinity Canvas tests, and Java/Browser parity for the binary baseline after 12,566 steps at tolerance 2e-12.
- **Parity boundary:** only the binary baseline is cross-runtime parity-verified. Close-encounter and figure-eight scenarios still need dedicated Java/Browser parity fixtures.
- **Runtime boundary:** the UI is local browser software, not a deployed hosted service. The Windows launcher requires Python and serves the files over localhost. A manual browser smoke test is still outstanding.
- The current Decision Engine is a deterministic, rule-based diagnostic layer. Its thresholds are engineering heuristics, not calibrated probabilities, trained strategy selection, or autonomous control. It does not yet learn from stored outcomes.

### New requirement captured — persist strategy outcomes

The next Decision Engine improvement should preserve each run as an auditable, replayable record before adding any learning behavior.

Proposed `DecisionRunRecord v0.1` fields (specification only; not yet implemented):

- `record_id`, `schema_version`, timestamp, run status, and source/provenance;
- `strategy_id`, strategy/version, decision proposal, and human acceptance or rejection;
- `scenario_id`, initial-state snapshot, engine/integrator version, parameters, units, and deterministic random seed (when stochasticity is enabled);
- explicit objective/goal and success criteria defined before the run;
- measured outcomes: energy drift, momentum, minimum separation, completion/failure reason, runtime, and other scenario-specific metrics;
- links to the input snapshot, output snapshot, test evidence, and replay instructions.

Recommended learning loop: **propose → run under recorded conditions → validate metrics → append the result → compare like-for-like runs → report uncertainty → human review → promote a strategy version**. Do not overwrite unsuccessful runs. Do not infer general success from one result or call observed frequencies calibrated probabilities. Keep stochastic seeds replayable and the physics engine separate from the strategy policy.

### Browser capture boundary for this refresh

The existing curated browser digest and ResearchSignal records are preserved in this PR's `research/inbox/` files. A fresh read of the currently open local browser tabs was attempted during this refresh, but the browser connection did not return tab IDs; therefore **no new live-tab content is claimed as captured**. Continue to exclude private messages, email, social accounts, personal journal content, credentials, and personal data from public repository files.

### Resume order for this workstream

1. Open the local browser workbench and perform a manual interaction/smoke test; record any UI defects.
2. Add Java/Browser parity fixtures for close encounter and figure-eight scenarios, with explicit model-unit assumptions.
3. Define and test the versioned `DecisionRunRecord` contract and append-only local persistence.
4. Add seeded parameter/strategy sweeps and comparable-run summaries.
5. Only after enough validated records exist, evaluate a transparent strategy-ranking or learning method; retain baselines and human approval.

## Current next action

**P1: review M0 of Issue #362 and complete the shared WorldSnapshot / RunManifest contract (M1).**

The target is one small integration:
1. read one existing RTS or Gravity snapshot;
2. validate it against a versioned contract;
3. display it in Infinity Canvas through a read-only adapter;
4. preserve seed, engine version, units and provenance;
5. prove that camera/zoom/selection do not mutate the snapshot;
6. store a replayable fixture and automated tests.

Do not begin with a new universal engine, large 3D world, automatic multiplayer or an LLM call per simulation frame.

## Browser and workspace recovery notes

- The private Google Docs journal tab showed an unsaved-changes indicator. The owner should save it manually before closing the tab. No journal content was copied into this public savepoint.
- The Qwen Coder checkout showed a path-length failure and a local task snapshot with mass deletions. No push was verified. Do not push that local workspace; compare it with the remote branch and recover files by hash before reuse.
- Private messaging, social-account, email and personal data were excluded from public artifacts.

## Recovery procedure for a future agent

1. Read `docs/DEVELOPMENT_ORCHESTRATION_AND_CONTINUITY.md`.
2. Read this savepoint and `research/inbox/2027-01-01-matrixgame-grand-synthesis.md`.
3. Check current PR/Issue status and default-branch SHA.
4. Check the named baseline files before editing.
5. Select one bounded task from Issue #362 / the current P1 list.
6. Work on a new feature branch, run the exact tests, and record commit + CI + unresolved limitations.
7. Update this file only after a verified state change.

A savepoint is a recoverable record of what is known, not a promise that every draft is merged or every integration is complete.
