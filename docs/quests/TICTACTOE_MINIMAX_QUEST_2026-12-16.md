# Quest: Tic-Tac-Toe and Perfect Minimax

**Date:** 2026-12-16  
**Module:** Matrixgame Tic-Tac-Toe

## Learning goals

1. Represent a board as a state.
2. Generate legal actions.
3. Apply an action to obtain a successor state.
4. Detect terminal states: X wins, O wins, or draw.
5. Search the game tree with Minimax.
6. Explain why optimal play by both sides produces a draw.
7. Compare candidate moves and identify all equally optimal moves.

## Modes

- Human X vs AI O.
- Human O vs AI X.
- AI vs AI observation mode.
- Two-human mode.

The AI is deterministic and uses full Minimax. It does not rely on random moves. It may choose any of several equally optimal moves.

## Verification

The 22 self-test assertions check:
- X has no forced loss from the empty board.
- O has no forced loss from the empty board.
- An immediate winning move is taken.
- An opponent's immediate winning threat is blocked for both X and O. In addition, every legal human reply path was explored with the AI playing only Minimax-optimal moves; no path resulted in a human win, whether the AI played X or O.
- All legal terminal game sequences are enumerated.

Reference enumeration:
| Outcome | Game sequences |
|---|---:|
| X wins | 131,184 |
| O wins | 77,904 |
| Draw | 46,080 |
| Total | 255,168 |

These are move sequences, not unique board states.

## Future extensions

- Alpha-beta pruning with node-count comparison.
- Transposition table and symmetry reduction.
- Human-vs-human replay and move history.
- Misère Tic-Tac-Toe and variable board dimensions.
- General game interface for Connect Four or small Nim variants.
- Elo rating for move difficulty and player performance.

## Integrity note

The minimax engine is verified for standard 3x3 Tic-Tac-Toe. The UI offers an analysis button that reveals best moves; this is intentionally a learning aid.
