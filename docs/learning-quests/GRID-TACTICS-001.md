# GRID-TACTICS-001 — Read the board, make a plan

**Status:** playable prototype / voluntary quest  
**Game:** Grid Tactics & Minimax Editor v0.1

## Mission

Play one short local match on the editable 2D grid. Change one unit profile or one terrain cell, then compare one human decision with the Minimax baseline.

## Steps

1. Open the editor in setup mode and inspect the two kings and unit types.
2. Change a unit value or add one obstacle. Start the match.
3. Make one move or attack with Team Blue.
4. Inspect the response from Team Red. Note the AI search depth and visited nodes.
5. Restart with one changed unit profile or board rule and observe what changed.

## Learning questions

- Does a larger movement budget create more reachable cells on this terrain?
- When is an attack better than moving closer?
- How does a blocked route alter the action space?
- Which unit-value weights make the Minimax agent protect its king?
- Which observed AI move exposes a weakness in the current evaluation function?

## Evidence and reward

Keep observations as short notes. An incorrect prediction is information, not a penalty. No timer, streak, XP loss or required daily repetition. Scores belong to this game category only and do not measure general intelligence.

## Next engineering quest

Add a JSON rule-profile format, reproducible match seeds, a tournament harness and a second independent evaluation function. Keep any future online multiplayer explicitly opt-in with consent and access controls.
