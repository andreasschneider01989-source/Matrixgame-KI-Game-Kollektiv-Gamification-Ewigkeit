# Matrixgame Go — Configurable Board + Minimax / Alpha-Beta

Java 17+, standard library only. Swing GUI. The current downloadable Eclipse archive contains the complete Java source and executable JAR.

## Board and rules
- Rectangular dimensions from 2×2 through 19×19; configurable Komi (0–1000, increment 0.5).
- Human Black vs AI White, AI Black vs Human White, Human vs Human, AI vs AI.
- Black starts; groups are orthogonally connected; opponent groups without liberties are captured before own-suicide is checked.
- Suicide is illegal; positional superko prevents recreating any previously seen board position.
- A pass is always available; two consecutive passes end the game.
- Scoring: stones plus empty connected regions bordered exclusively by one color; mixed or unbordered areas are neutral. White receives the selected Komi.

The scoring is the project's simplified area-control rule, not a complete implementation of every tournament Go rule (dead-stone agreement after passing is not implemented).

## Search
The same Engine is used by human and AI players. Select:
1. Minimax without pruning (reference mode).
2. Minimax with Alpha-Beta-Pruning.

Both use iterative deepening, depth 1–200 and a time budget 50–60,000 ms. Search runs in a background worker so the UI remains responsive. The analysis panel reports the recommended move, current-player perspective, algorithm, completed depth, cumulative nodes, elapsed time, terminal/horizon leaves and the top 20 root moves.

At non-terminal leaves:
`value = area-score margin × 100 + liberty-signal difference × 2.5 + capture difference × 1.5`.
Terminal wins/losses dominate. This is a transparent educational baseline, not a proof of strong Go play. Alpha-beta scores for inferior root candidates can be bound estimates rather than exact values.

"Fully solved at completed depth" means that completed iteration had no heuristic horizon leaves. It does not claim larger boards are solved.

## Validation
27 self-test assertions passed locally, including rectangular boards, configurable Komi, turns, pass termination, occupied points, group liberties, single-stone capture, suicide rejection, state-copy preservation, and same-depth Minimax/Alpha-Beta value agreement.

Observed in one local environment with a 1.5-second budget and depth cap 5 (timings vary): 2×2 depth 5 / 341 cumulative nodes; 2×3 depth 5 / 2,118; 3×3 depth 5 / 7,954; 4×4 depth 5 / 56,870; 9×9 depth 2 / 14,970; 19×19 depth 1 / 6,613.

A deeper 15-second run fully resolved 2×2 at depth 58 with zero horizon leaves. 2×3 reached depth 18 but remained unresolved. With a 10-second budget, 3×3 reached depth 9 (about 1.16 million cumulative nodes) and 4×4 reached depth 6 (about 754,000 cumulative nodes); neither was fully resolved.

## Next steps
1. More exhaustive tests: ko/superko fixtures, multi-group capture, territory edge cases, undo.
2. Better move ordering and transposition table that respects superko history.
3. Improve evaluation: eyes, group safety, influence, connections/cuts.
4. MCTS, self-play, policy/value learning and AlphaZero-style didactics.

**Artifact status:** Complete source and executable archive are provided as `MatrixgameGo_Eclipse.zip` in the current ChatGPT delivery. The Java source file has not yet been committed into this GitHub branch; this README records the verified implementation and roadmap without implying that the source upload has happened.
