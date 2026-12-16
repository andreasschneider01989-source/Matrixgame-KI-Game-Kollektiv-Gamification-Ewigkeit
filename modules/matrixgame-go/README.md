# Matrixgame Go — Evaluation Lab, Minimax / Alpha-Beta

Java 17+, standard library only. Swing GUI. The current downloadable Eclipse archive contains the full Java source, executable JAR and default evaluation profile.

## Board and rules
- Rectangular dimensions 2×2 through 19×19; configurable Komi (0–1000, increment 0.5).
- Human Black vs AI White, AI Black vs Human White, Human vs Human, AI vs AI.
- Black begins; opponent groups without liberties are captured before own-suicide is checked.
- Suicide is illegal; positional superko prevents recreating any previously seen board position.
- Pass is always available; two consecutive passes end the game.
- Scoring: stones plus empty regions bordered exclusively by one color. Mixed/unbordered regions are neutral; White receives Komi.

This remains the project's simplified Matrixgame area-control ruleset, not a complete implementation of all tournament Go rules.

## Search
Select plain Minimax (reference mode) or Alpha-Beta-Pruning. Both use iterative deepening, depth 1–200, time budget 50–60,000 ms and background execution.

The analysis panel displays:
- recommended move and minimax search value;
- immediate one-ply heuristic for every listed root candidate;
- feature breakdown after the best candidate move;
- completed depth, nodes, elapsed time, terminal/horizon leaves and active algorithm.

Alpha-beta values for inferior root candidates can be bound estimates rather than exact values.

## Tunable evaluation function

`V = area + liberties + captures + centrality + connectivity + atariRisk + isolationRisk`

| Feature | Meaning | Default coefficient |
|---|---|---:|
| Area | Matrixgame area-score margin | 100.00 |
| Liberties | Difference in capped group-liberty signal | 2.50 |
| Captures | Difference in captured-stone count | 1.50 |
| Centrality | Bonus for occupying one or two safe inward layers from the board edge | 1.25 |
| Connectivity | Stones minus number of separate groups | 0.45 |
| Atari risk | Penalty for groups with one/two liberties; enemy contact increases risk | 2.80 |
| Isolation risk | Extra penalty for singleton groups in direct enemy contact | 1.00 |

Centrality preference is an **experimental Matrixgame hypothesis**, not a universal Go principle. Connectedness and isolation coefficients are likewise hypotheses to test. No rule legality is changed by the evaluation function.

Click **Gewichtung / Zufall** to edit coefficients, restore defaults, create a seeded reproducible random profile, load a .properties file or save a profile. Area weight varies only ±10% during random generation; other weights vary from 0.25× to 2× their defaults. Saving to `matrixgame-go-evaluation.properties` in the program's working directory makes the profile load automatically on the next launch. Other profiles are loaded manually.

Random weights are candidates, not trained parameters. A fixed-position tournament with alternating colors and multiple seeds is the next step before accepting any new default.

## Verification
**35 self-test assertions passed** locally. New checks cover centre-vs-corner ordering, connected formation signal, atari exposure, isolated-stone danger, seed reproducibility, profile save/load and evaluation breakdown consistency, alongside the underlying Go rules and Minimax/Alpha-Beta agreement.

## Known search limits
A 15-second deep search completed 2×2 at depth 58 with zero horizon leaves; 2×3 reached depth 18 but remained unresolved. With a 10-second budget, 3×3 reached depth 9 and 4×4 depth 6; neither was fully resolved. On a separate 1.5-second/depth-5 run, depths reached were 5 on 2×2, 2×3, 3×3 and 4×4; 2 on 9×9; 1 on 19×19. These are local observations, not universal performance guarantees.

## Next steps
1. Deterministic evaluation tournament: candidate profile vs baseline, alternate colors, fixed positions/seeds.
2. Record wins/draws, score margins, move quality and search costs; retain only reproducible improvements.
3. Add transposition tables and move ordering, taking superko history into account.
4. Improve life-and-death, influence and connection features.
5. MCTS, self-play, policy/value learning and AlphaZero-style didactics.

Principle: **Preserve → Recover → Verify → Improve → Evolve.**

**Source status:** The updated Java source and executable are in the delivered Eclipse ZIP; README and quest documents are in this GitHub branch. The default weight profile is versioned at `modules/matrixgame-go/evaluation/default.properties`. The Java source itself is not yet committed here.
