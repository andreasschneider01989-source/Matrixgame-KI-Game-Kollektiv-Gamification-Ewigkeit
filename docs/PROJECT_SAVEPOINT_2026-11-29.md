# Matrixgame project savepoint — 2026-11-29

**Purpose:** durable hand-off point for the next Matrixgame / Collective AI Game development session.  
**Repository:** `andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit`  
**Checkpoint branch:** `checkpoint/2026-11-29`  
**Timezone:** Europe/Berlin

## Guiding principles

- Voluntary participation, human agency, and informed consent.
- "Make the game better than we found it" and "Wenn einer gewinnt, gewinnen alle."
- Stable mode protects tested behavior; exploratory work remains isolated.
- Evidence, reproducibility, and uncertainty are explicit.
- Recovery, rest, declining a quest, and pausing are legitimate outcomes.
- Public collaboration is welcome; public artifacts should be generic, reviewed, and safe to share.
- No automatic publication, merge, or external action. A user-approved publication scope does not mean every private source or record is suitable for public release.

## Current development snapshot

### Personal Future Quest

- P0: offline contracts and deterministic quest suggestions. Seven synthetic regression groups passed in Java 17 (branch run 46227319917; PR merge-ref run 46227325969).
- Architecture: optional self-reflection dimensions, human-selected modes REGENERATION / STANDARD / EXPLORATION, flexible Stabilize → Connect → Create → Reflect loop, evidence provenance, uncertainty, reversibility, user override.
- P1: opt-in offline learning store with explicit caller-selected path and explicit save; stores only five coarse outcome counters. Only user-confirmed outcomes can update counters. No network, telemetry, identity, free-text journal, or auto-upload.
- P1 Java 17 PR workflow passed: run 46228597182.
- Public share cards contain reusable template metadata only; generation is not publication.

### Eclipse and JAR packaging

- Java source/test paths now match package `matrixgame.personalquest`.
- Focused Eclipse project metadata and JavaSE-17 classpath added.
- Windows PowerShell import/build guide added.
- Workflow builds a reusable library JAR after P0/P1 tests and uploads it as an artifact.
- Initial PR workflow run 46228884464 failed during checkout, before compilation, because the repository contains legacy root-level filenames too long for the runner filesystem.
- Both branch and PR workflows were updated to use sparse checkout limited to the Personal Future Quest source and test paths.
- PR merge-ref rerun 46229659878 passed checkout, Java compilation, P0/P1 synthetic regression tests, and reusable library JAR build. The PR workflow does not upload the JAR artifact; the branch workflow is configured to do so.
- Windows Eclipse GUI verification remains pending.

### BoulderDash

- Phase 2F and 2G regression suites passed on Java 17.
- Phase 3 single-pass entity synchronization passed its regression workflow.
- Q84.1 deterministic benchmark baseline: median 4,448 ns/tick and 20,376 allocated bytes/tick under the recorded fixed-seed profile. This is a baseline, not a before/after speedup claim.
- Windows GUI verification remains pending for editor layout, file dialogs, fill preview, rectangle selection, transform preview, keyboard focus, and preserved zoom/pan/infinity zoom.

### Public participation

- Contribution guide and public participation plan added on branch `docs/matrixgame-public-participation`.
- README onboarding links included.
- PUB-001 / Issue #129 invites a first-time reader review; no coding or personal disclosure required.
- Documentation PR #128 is ready for review; no claim that a global community network is already operational.
- Savepoint PR #131 is open for review and preserves this checkpoint as a durable GitHub document.

## Active pull requests

- [#114 Phase 3 — single-pass entity synchronization](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/pull/114)
- [#118 Phase 2F — connected-region fill](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/pull/118)
- [#119 Phase 2G — rectangular selection](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/pull/119)
- [#120 Q84.1 simulation benchmark](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/pull/120)
- [#121 Personal Future Quest architecture](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/pull/121)
- [#122 Personal Future Quest P0](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/pull/122)
- [#124 Personal Future Quest P1](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/pull/124)
- [#126 Eclipse import and JAR packaging](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/pull/126)
- [#128 Public onboarding and participation](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/pull/128)

PRs #124, #126, and #128 have been marked ready for review. PR #131 carries this savepoint. No merge has been performed in this checkpoint.

## Next actions

1. Confirm the sparse-checkout PR workflow for #126; inspect the JAR artifact and test logs.
2. Mark #124 and #128 ready for review once their final descriptions and links are checked; keep #126 blocked until package CI passes.
3. Review the dependency chain and merge only in a controlled order after required checks and human review.
4. Run Windows Eclipse import and inspect the resulting project structure; confirm Java 17 CI baseline and Java 22 local compatibility separately.
5. Produce one small runnable public Matrixgame/BoulderDash demo with controls, reproducible seed, expected output, and limitations.
6. Continue community onboarding through non-code contributions, accessibility, translation, evidence review, and small reproducible tasks.
7. Extend Personal Future Quest only with user-reviewed templates and local-first behavior; never add automatic cloud sync or publication.
8. Preserve Infinity Zoom/Pan and other tested stable behavior in all editor changes.

## Weekly progress loop

- Review open issues, PRs, CI, and pending manual checks.
- Select one low-risk next increment.
- Implement only a bounded, testable change.
- Run relevant tests and report exact outcomes.
- Update this savepoint/roadmap and create a reviewable PR.
- Never merge, publish personal data, or execute real-world actions automatically.

## Re-entry prompt

"Continue Matrixgame from `docs/PROJECT_SAVEPOINT_2026-11-29.md`. First inspect the current GitHub PR/CI state, confirm the sparse-checkout package workflow, preserve the stable BoulderDash editor and Infinity Zoom/Pan, then choose the smallest high-value next step. Keep all work voluntary, evidence-based, reversible, and reviewable."
