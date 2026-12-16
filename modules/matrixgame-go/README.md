# Matrixgame Go — Side-specific AI profiles and paired strategy tournament

Java 17+, standard library only, Swing. Configurable rectangular boards from 2×2 through 19×19; configurable Komi.

## Current functionality
- Human Black vs AI White, AI Black vs Human White, Human vs Human, AI vs AI.
- Independent evaluators for Black and White. Each side can edit, randomize, load and save its own nine-weight profile.
- Profile files: `matrixgame-go-black.properties`, `matrixgame-go-white.properties`. Example profiles are stored in `profiles/`.
- **Paired tournament:** each pair plays A(Black) vs B(White), then swaps colors. Reports wins, draws, score margin, plies, searched nodes and elapsed search time separately for each profile.
- Iterative Minimax or Alpha-Beta with selectable depth and per-move time budget.

## Evaluation features
Area, liberties, captures, general centrality, connectivity, atari risk, isolated-stone risk, opening-centre bonus and diagonal-opening-spacing bonus.

During the first two plies, the 4×4 central 2×2 is preferred. The second player gets a bonus for the diagonally opposite central point and a penalty for orthogonal contact with the first stone. This is a soft, editable Matrixgame opening policy, not a legality rule or universal Go theorem.

A 4×4 smoke test confirms: Black opens inside the central 2×2; White chooses a diagonally opposite central point at depth 1 with the default profile.

## Search semantics for different agent profiles
In AI-vs-AI, the side to move uses its own profile when choosing its actual move. For each such decision, that agent runs its own adversarial Minimax/Alpha-Beta search from its perspective. The opponent is treated as trying to minimize that agent's current utility during that single search. The opponent's actual next move is then independently computed with the opponent's own profile.

Therefore this is an empirical contest between two independent agent policies. Different heuristic utility functions do not form one shared zero-sum payoff; ordinary Alpha-Beta does not establish a Nash equilibrium for the overall profile contest. Maxⁿ / vector-utility search is a planned alternative research mode.

## Tournament protocol
Each pair contains exactly two games with swapped colours, using the same board, Komi, search depth, time budget and algorithm. This helps control first-player colour bias while preserving equal Komi. Metrics are aggregated by profile, not by board colour.

## Verification
**42 self-test assertions passed** locally:
- rules, liberty/capture/suicide/superko-related baseline tests;
- evaluation and persistence tests;
- 4×4 central opening and diagonal second move;
- two-leg tournament colour swap and result accounting.

The Swing app launches under a virtual display without startup errors. The test runner is `java -jar MatrixgameGo.jar --self-test`.

## Start
- Windows: `run-matrixgame-go.bat`
- Tests: `run-self-tests.bat`
- Rebuild: `build.bat`
- Eclipse: unzip, then File → Import → Existing Projects into Workspace.

## Next experiments
1. Fixed position suites and 10–100 paired games across 2×2, 2×3, 3×3 and 4×4.
2. CSV exports and win-rate / score-margin statistics.
3. Per-agent search budgets and algorithms.
4. Maxⁿ utility-vector search for genuinely asymmetric utilities.
5. Transposition table, move ordering, MCTS and self-play.

**Source-delivery note:** Updated Java source and executable are in the current Eclipse ZIP. The Java source file has not yet been committed into this GitHub branch; this README and the experiment profiles are tracked here.
