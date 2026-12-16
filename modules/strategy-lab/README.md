# Matrixgame Tic-Tac-Toe and Equation-to-Truth Bridge

Two additive Java 17+ learning modules, suitable for Eclipse and Java 22, without third-party dependencies.

## Module A — Tic-Tac-Toe with perfect Minimax

Source: `modules/tictactoe/src/MatrixgameTicTacToe.java`

Modes:
- Human plays X against the AI as O.
- Human plays O against the AI as X.
- AI versus AI (watch optimal play).
- Two humans.

The Swing interface displays a 3x3 board, turn status, counters, and an optional position analysis. Minimax searches the full game tree and returns all equally optimal moves. With optimal play by both sides, Tic-Tac-Toe ends in a draw.

Run the self-tests with program argument `--self-test`. Tests include immediate win/block positions and exhaustive enumeration of all legal game sequences:
- 255,168 games
- 131,184 X wins
- 77,904 O wins
- 46,080 draws

## Module B — Equation-to-Truth Bridge

Source: `modules/equation-bridge/src/EquationTruthBridge.java`

Demonstrates rearrangements and checks of:
- Newton's equation (F=m a)
- Uniform motion (s=v t)
- Kinetic energy (E=\frac12 mv^2)
- Pythagoras (c^2=a^2+b^2)

The program separates algebraic derivation, numerical examples, dimensional consistency, and validity conditions. It is a curated educational verifier, not a general symbolic theorem prover. Numerical examples support checks but do not replace general proofs or empirical validation of physical models.

## Learning sequence

Derive → Rearrange → Substitute → Check dimensions → State validity conditions → Verify.

Then apply strategic state-space search:
Board state → Legal moves → Successor states → Minimax evaluation → Optimal move.

Principle: Preserve → Recover → Verify → Improve → Evolve.
