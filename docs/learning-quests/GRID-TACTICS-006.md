# GRID-TACTICS-006 — Tactical Puzzle Campaign v0.1

**Status:** Implemented on branch `feature/grid-tactics-campaign-v0.1-eclipse-2026-12-30`
**Depends on:** Grid Tactics v0.5 / Thinking Trace
**Mode:** Local single-player campaign, Blue human vs Red AI

## Player goals

Train transferable tactical habits with deterministic, replayable positions:

1. **GT-001 — Der direkte Schlag:** identify an immediate winning attack.
2. **GT-002 — Vorrücken und abschließen:** sequence movement and attack with a flexible unit activation.
3. **GT-003 — Der freie Schusskorridor:** route around blocked terrain, then exploit a clear diagonal line of sight.

## Training loop

- Each level loads a fixed board and a reference Minimax/Alpha-Beta search result.
- The player acts as Blue. The Red AI uses the v0.5 BALANCED evaluation profile.
- The player's decision clock is per action, with level-specific target windows from 45 to 75 seconds.
- The clock is a performance measurement, not a hard fail condition. Continuing after the limit is allowed.
- A solved level awards 100 XP, up to 20 XP for matching the reference opening action, and up to 15 XP for time remaining on the slowest decision.
- Hints and failed attempts do not subtract XP.
- Session results can be saved as JSON or copied to the clipboard for chat review.
- Local personal bests are stored in the user's home folder. Nothing is uploaded automatically.

## Measurement contract

The exported result contains scenario ID, win/loss, XP, total and slowest decision time, hint count, reference-action match, human/AI action log, and AI search trace. It supports later scoring and cross-session comparison without treating game performance as a measure of general intelligence.

## Rules kept stable

The first campaign retains the editor's two-team rules, single-action economy where appropriate, and existing flexible move-plus-attack mechanic. Cooldowns, multi-unit-per-tick actions, and extra teams are postponed until a controlled benchmark demonstrates that they add value rather than confound the tactics being trained.

## Stability note: AI-vs-AI stopping

The v0.5 editor intentionally pauses an automatic AI-vs-AI duel after 120 consecutive AI actions and exposes **KI-Duell fortsetzen**. A stop before that point should be investigated as a search exception or a stale/failed worker completion; the status line and Thinking Trace are the evidence to capture. The campaign avoids an endless AI-vs-AI loop and has a bounded AI continuation guard plus a visible retry path.

## Follow-on work

- Add puzzle types for fork, pin, discovered attack, defensive interposition, tempo, and forced draw.
- Add a puzzle authoring format (JSON) so scenarios can be contributed without modifying Java.
- Add a tournament mode with fixed positions, paired evaluation profiles, and a reproducibility seed.
- Consider cooldowns and multiple team actions only as a separate ruleset with its own tests and scoreboards.
- Add collective leaderboard synchronization only behind explicit export/import or an opt-in service; v0.1 remains offline-first.
