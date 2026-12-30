# GRID-TACTICS-006 — First campaign result (2026-12-30)

## Verified run summary

The player submitted a local campaign result export from v0.1.

| Metric | Result |
|---|---:|
| Campaign levels completed | 3 / 3 |
| Successful attempts | 4 / 4 |
| Hints used | 0 |
| Session XP earned | **484 XP** |
| Total measured decision-window time | 91,952 ms |
| Recorded player decisions | 9 |
| Exact reference-opening-action matches | 2 / 4 |

### Per-attempt ledger

| Level | Result | XP | Decisions | Total time | Slowest decision | Reference opening action |
|---|---|---:|---:|---:|---:|---|
| GT-001 — Der direkte Schlag | Win | 120 | 1 | 44,872 ms | 44,872 ms | Match |
| GT-001 — Der direkte Schlag (replay) | Win | 134 | 1 | 2,223 ms | 2,223 ms | Match |
| GT-002 — Vorrücken und abschließen | Win | 115 | 4 | 27,137 ms | 9,538 ms | No exact match |
| GT-003 — Der freie Schusskorridor | Win | 115 | 3 | 17,720 ms | 9,636 ms | No exact match |

The arithmetic reconciles: 120 + 134 + 115 + 115 = 484 XP. The per-level best-of-level aggregate is 134 + 115 + 115 = **364 XP**. These are different views: session XP counts all successful attempts; the best-of-level aggregate counts only the best result per distinct level.

### Tactical reading

- **GT-001:** Both attempts selected the engine's exact reference opening attack. The second attempt took 2.223 seconds, compared with 44.872 seconds on the first attempt. This is a strong within-task improvement signal, but two repeated attempts do not establish a general cognitive change.
- **GT-002:** The action log shows Red moving between Blue's movement actions. Therefore this run did **not** demonstrate one uninterrupted move-plus-attack activation, even though the game was won. The 115 XP win remains valid; the v0.1 log did not contain a separate objective check, so the move-plus-attack bonus cannot be inferred retroactively.
- **GT-003:** The action log shows one Red repositioning between Blue's movement actions, followed by movement into the vacated square and an attack. This is a valid adaptive win, but it does **not** prove that move and attack happened within one uninterrupted activation.

### Measurement caveats

- matchedReference compares only the first human action against one engine-selected opening action. It is not a full-line evaluation, proof of optimality, or a measure of tactical quality for the completed game.
- The decision timer records elapsed time between the UI clock starting and a player action being committed. It is not a direct measure of active cognition, reaction speed, or general intelligence.
- XP is a game-specific reward ledger, not a standardized ability score.

## Product lessons for v0.2

1. Preserve two clearly separate campaign metrics: **session XP** (all wins) and **best-of-level XP** (one best score per distinct level), to make replay value visible without making repeat farming look like new level progress.
2. Rename the current boolean to referenceOpeningActionMatch in a future result schema, or add explanatory metadata. Do not label it as optimal-play accuracy.
3. Add a tactical objective / par-efficiency layer that evaluates the complete action sequence and turn count. A win should remain a win; optional precision/efficiency bonuses can distinguish cleaner solutions without subtracting base XP.
4. For move-plus-attack puzzles, explicitly record whether the move and attack happened within the same unit activation, and reward that mechanic as a tactical objective.
5. Keep decision-time measurement soft and transparent. No forced loss, penalty, or clinical interpretation should be attached to elapsed time.

## Current campaign record

- Session earned XP: **484**
- Best-of-level aggregate: **364**
- GT-001 best: **134 XP**
- GT-002 best: **115 XP**
- GT-003 best: **115 XP**
- All three initial levels cleared without hints.


### Correction for tactical-activation interpretation

The submitted action logs are authoritative for the action sequence. They do not support the earlier interpretation that GT-002 and GT-003 were completed with one uninterrupted same-unit move-plus-attack activation. This distinction is explicitly instrumented in v0.2. No previously earned v0.1 XP has been withdrawn; the old score measures its original win/reward rules.
