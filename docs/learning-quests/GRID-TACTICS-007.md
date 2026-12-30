# GRID-TACTICS-007 — Progressive Tactical Puzzle Campaign v0.2

**Status:** Implemented on branch feature/grid-tactics-campaign-v0.2-progressive-puzzles-2026-12-30  
**Depends on:** Grid Tactics AI Lab v0.5 and campaign v0.1  
**Mode:** Local single-player, Blue human vs Red AI  
**Campaign:** Six progressive, deterministic scenarios

## Design correction from v0.1

The v0.1 player log showed Red moving between Blue's movement actions in GT-002 and GT-003. The games were won, but those logs did not demonstrate the advertised same-activation move-plus-attack. v0.2 keeps the original wins and XP intact while adding explicit state-based validation of this tactical mechanic. A normal king-capture win remains a win; the precision objective bonus is earned only when the intended action sequence is actually completed.

## Progressive learning sequence

1. **GT-001 — Der direkte Schlag:** identify and take an immediate legal winning attack.
2. **GT-002 — Vorrücken und abschließen:** choose a movement destination that leaves the same flexible unit an immediate attack in the same activation.
3. **GT-003 — Der freie Schusskorridor:** route around blocked terrain and preserve an unobstructed straight/diagonal line of sight before attacking in the same activation.
4. **GT-004 — Die Gabel über den Umweg:** move one unit to threaten two different Red units from the same resulting position.
5. **GT-005 — Der sichere Rückzug:** move the Blue king from an initially threatened square to a legal square not currently attackable by any Red unit.
6. **GT-006 — Zwei Treffer, ein Ziel:** use two different Blue attackers against the same Red king, with a Red pass between the two attacks.

## Objective contract

- KING_CAPTURE: Blue wins by removing the Red king.
- MOVE_AND_ATTACK_CAPTURE: Blue wins and the same unit's move is followed by its attack before Red receives a turn.
- FORK: one Blue move leaves at least two Red units legally attackable by the moving Blue unit.
- KING_ESCAPE: a Blue king move makes the king safe from all current Red attacks.
- FOCUS_FIRE_CAPTURE: Blue wins after at least two different Blue units attacked the same Red target.

Fork and king-escape are tactical micro-puzzles that complete as soon as the position predicate is reached; they do not falsely require the whole game to terminate. The other scenarios retain king capture as their game-ending condition.

## Reward and measurement

- 100 XP base for a completed scenario.
- +20 XP when the specific tactical objective is independently verified.
- Up to +15 XP from the soft decision-time window.
- No XP loss for hints, errors, retries or choosing a longer line.
- Session XP counts each successful attempt. Best-of-Level XP sums the highest successful score for each distinct scenario in the local v0.2 score ledger.
- Export includes tacticalObjectiveMet, blueActionCount, sameActivationMoveAttack, coordinatedFocusFire, action/decision times, and the reference-opening-action comparison.

The reference opening action remains diagnostic only. It is not labelled as optimal-play accuracy, nor used as a substitute for checking the complete tactical objective. Decision time is elapsed UI time, not pure cognition or a general intelligence measure.

## Validation

The Java self-check suite uses the actual game engine to test all six objective classes:
- GT-001: immediate king capture.
- GT-002 and GT-003: existence of a legal move followed by a same-activation winning attack.
- GT-004: existence of a legal move that creates a two-target fork.
- GT-005: the Blue king starts threatened and has at least one safe legal escape.
- GT-006: two different Blue attackers can damage the immobile, surrounded Red king in sequence, with the Red team passing between attacks.

The workflow and artifact are tied to the v0.2 branch. The Swing interface has automated build and game-engine tests; those do not claim a visual launch on the user's Windows desktop.

## Deferred mechanics

Cooldowns, multiple team actions per tick, initiative/tempo variants, extra teams, online leaderboard synchronization, and new search algorithms are separate future research tasks. v0.2 keeps the current two-team move/action economy stable so tactical comparisons remain interpretable.

## User result baseline

The player's v0.1 run is preserved independently:
- 484 session XP across four successful attempts.
- Three distinct levels completed.
- No hints used.
- 364 best-of-level XP across those three v0.1 scenarios.
- A correction to GT-002/GT-003 action-sequence interpretation is recorded in GRID-TACTICS-006-RESULTS-2026-12-30.md.
