# Matrixgame Go — Separate AI Profiles, MaxN and Paired Tournament

Java 17+, standard library only, Swing. Configurable rectangular boards from 2×2 through 19×19; configurable Komi.

## Current functionality
- Human Black vs AI White, AI Black vs Human White, Human vs Human, AI vs AI.
- Independent profiles for Black and White. Each profile carries nine numeric weights and two opening-policy switches.
- Three search modes: Alpha-Beta-Pruning, plain Minimax and MaxN with separate utility values.
- AI-vs-AI defaults to MaxN, which models the other player's distinct profile at their decision nodes.
- Paired tournament: A as Black vs B as White, then swap colours. Reports score, winner, plies, nodes and search time per profile.
- CSV export records full tournament configuration, profile weights and game rows.

## Opening policy
Two independent per-profile switches:
- `centralOpeningPolicy`: first AI placement is restricted to the central band if a central legal move exists.
- `diagonalSpacingPolicy`: the second opening placement is restricted to a diagonal neighbour of the first stone that is at least two grid lines from the edge, if such legal candidates exist.

On 4×4 this yields exactly the desired opening: a first stone in the central 2×2, followed by the diagonally opposite central point. If a board is too small to provide a safe diagonal field (e.g. 2×2 or 3×3), the candidate generator falls back to all legal moves. These are **AI policy filters, not Go rules**; human players can still play any legal move. Each colour can enable/disable its own switches.

Numeric opening bonuses remain in the evaluation function, separate from the optional filters. The 4×4 opening has been verified at search depth 3 for both Alpha-Beta and MaxN.

## Evaluation features
Area, liberties, captures, general centrality, connectivity, atari risk, isolated-stone risk, opening-centre bonus and diagonal-opening-spacing bonus. When a numeric coefficient is zero, the corresponding feature computation is skipped. Liberty, atari and isolation signals share one group traversal to avoid repeating the same work.

## Search semantics
**Alpha-Beta / plain Minimax:** one scalar utility from the current root agent's perspective. The root maximizes that value; hypothetical opponent nodes minimize it. In AI-vs-AI the acting side uses its own profile on its real turn, but this scalar search assumes the opponent minimizes the acting agent's utility.

**MaxN:** carries `(U_black, U_white)`. At each node the side to move selects the child that maximizes its own component, using that side's own profile and opening policy. This is the more direct model for asymmetric agents. MaxN uses iterative deepening and a time limit but **does not use ordinary Alpha-Beta pruning**; vector-utility MaxN does not generally provide the scalar bounds needed for classical pruning.

When switching to AI-vs-AI, the UI selects MaxN by default. Alpha-Beta and plain Minimax remain selectable for comparison.

## Paired tournament protocol
Each pair contains:
1. Profile A Black vs Profile B White.
2. Profile B Black vs Profile A White.

Both games use the same board, Komi, algorithm, maximum depth and per-move time budget. In the return leg, complete MaxN profiles—including opening switches—are exchanged with the colours. This reduces first-colour bias while keeping Komi fixed. Reports include wins, draws, score margin, plies, nodes and time per profile. Use **Turnier-CSV** after a tournament to save all match data and profile weights.

This is an empirical policy contest, not a proof of Nash equilibrium.

## Profiles
Example presets:
- `evaluation/center-and-spacing.properties`
- `evaluation/connected-defensive.properties`
- `evaluation/aggressive-capture.properties`

The module repository contains example presets plus separate default profiles for Black and White. The delivered Eclipse ZIP contains the ready-to-run copies. Profiles can be edited, randomized reproducibly by seed, loaded and saved independently.

## Verification
**54 self-test assertions passed** locally, including:
- existing Go-rule/search tests;
- central-first and diagonal-second 4×4 policy candidates;
- depth-3 opening choice for Alpha-Beta and MaxN;
- independent opening-policy toggles and save/load persistence;
- MaxN return-leg profile swapping;
- paired result accounting and CSV export;
- disabled-weight fast path.

The Swing GUI launches under a virtual display without startup errors.

## Start
Windows: `run-matrixgame-go.bat`; tests: `run-self-tests.bat`; rebuild: `build.bat`. Eclipse: unzip, then File → Import → Existing Projects into Workspace.

## Next experiments
1. 10–100 paired games on 2×2, 2×3, 3×3 and 4×4 using fixed position suites and several seeds.
2. CSV analysis of win rate, score margin, variance, nodes/sec and depth.
3. Per-agent search budgets and depths.
4. Transposition tables, then MCTS, self-play and policy/value learning.

**Source status:** The verified Java source is now committed at `src/MatrixgameGo.java`; Eclipse descriptors, Windows build/test scripts and profile presets are also tracked in this module. The executable JAR and complete Eclipse ZIP remain available as downloadable release artifacts from the conversation.


## Strategic Game Core / Infinity Layer Savepoint

The stable architecture snapshot for further work is tracked in:
- [Strategic Grid Games Savepoint](../../docs/savepoints/MATRIXGAME_STRATEGIC_GRID_GAMES_SAVEPOINT_2026-12-16.md)
- [Graph-based Strategic Game Core v0.1](../../docs/architecture/STRATEGIC_GAME_CORE_GRAPH_SPEC_V0_1.md)
- [Infinity Layer Editor Roadmap](../../docs/roadmaps/INFINITY_LAYER_EDITOR_INTEGRATION_2026-12-16.md)
- [AlphaZero Didactic Path](../../docs/quests/ALPHAZERO_DIDACTIC_PATH_2026-12-16.md)
- [Next Quest: Irregular Topology](../../docs/quests/STRATEGIC_GAME_CORE_V0_1_QUEST.md)

The current Go implementation still uses rectangular boards. Arbitrary graph topology, an expandable 2×2 chunk grid and more than two players are future milestones specified in the documents above, not current runtime features.
