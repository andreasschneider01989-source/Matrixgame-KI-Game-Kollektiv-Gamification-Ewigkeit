# GRID-TACTICS-002 — Evaluate the king hunt

**Status:** voluntary strategy experiment  
**Game:** Grid Tactics AI Lab v0.2

## Mission

Compare two evaluation profiles and observe how search depth and time budget change the selected actions. The goal is to take the opposing king while protecting your own.

## Experiment

1. Set Team Blau and Team Rot to KI in the editor.
2. Assign different profiles, for example MATERIAL vs KING_HUNT.
3. Start an AI-vs-AI match. The interface pauses automatically after a bounded action batch.
4. Record the chosen profile, completed depth, time, visited nodes and winner/draw.
5. Run the side-swapped evaluator comparison. The same two profiles exchange team colors.
6. Repeat at a second depth or time budget, changing only one variable at a time.

## Observe

- Does KING_HUNT create more direct pressure on the opposing king?
- Does MOBILITY preserve useful options or create aimless movement?
- Does BALANCED avoid weaknesses of the single-feature profiles?
- Which depth completes within the chosen time limit?
- When does a deeper search change the selected action?
- Does the result survive swapping team colors?

## Evidence standard

A two-game side-swapped comparison is only a smoke test. It is not a reliable strength ranking or a calibrated win probability. A meaningful comparison needs many fixed seeds, both color assignments, identical budgets, several board profiles, and a held-out test set.

The 0–100 indicator shown by the editor is a heuristic tendency derived from the evaluation score, not a measured probability. No score, win, loss, pause or missed session carries a penalty.

## Next engineering step

Add a multi-seed round-robin runner, versioned JSON evaluation weights, transposition tables and a result export containing only synthetic match metadata.
