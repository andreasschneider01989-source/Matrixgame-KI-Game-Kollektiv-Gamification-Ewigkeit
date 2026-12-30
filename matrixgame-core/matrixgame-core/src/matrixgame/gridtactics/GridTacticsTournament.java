package matrixgame.gridtactics;

import java.util.Objects;

/** Small reproducible AI-vs-AI match and side-swapped evaluator comparison harness. */
public final class GridTacticsTournament {
    public record MatchResult(int winner, int plies, boolean draw,
                              long nodesVisited, long searches, double finalBlueScore,
                              GridTacticsSearch.EvaluationProfile blueProfile,
                              GridTacticsSearch.EvaluationProfile redProfile) { }

    public record PairResult(int profileAWins, int profileBWins, int draws,
                             long totalNodesVisited, int matches,
                             GridTacticsSearch.EvaluationProfile profileA,
                             GridTacticsSearch.EvaluationProfile profileB) {
        public String summary() {
            return profileA + " wins " + profileAWins + " | " + profileB + " wins "
                    + profileBWins + " | draws " + draws + " (" + matches + " matches)";
        }
    }


    public record Standing(GridTacticsSearch.EvaluationProfile profile,
                           int wins, int losses, int draws, int games,
                           int points, long totalNodesVisited) {
        public double scoreRate() {
            return games == 0 ? 0.0 : (wins + 0.5 * draws) / games;
        }
    }

    public record LeagueResult(java.util.List<Standing> standings, int seedCount,
                               int games, int depth, long timeLimitMillis,
                               int maxPlies, long totalNodesVisited) {
        public String summary() {
            StringBuilder out = new StringBuilder("Seeds: ").append(seedCount)
                    .append(" | Games: ").append(games).append(" | Depth: ").append(depth)
                    .append(" | Budget: ").append(timeLimitMillis).append(" ms | Nodes: ")
                    .append(totalNodesVisited);
            for (int i = 0; i < standings.size(); i++) {
                Standing s = standings.get(i);
                out.append("\\n").append(i + 1).append(". ").append(s.profile())
                        .append(" — ").append(s.points()).append(" Pkt · ")
                        .append(s.wins()).append("S/").append(s.draws()).append("R/")
                        .append(s.losses()).append("N · ")
                        .append(String.format(java.util.Locale.ROOT, "%.1f%%", 100.0 * s.scoreRate()));
            }
            return out.toString();
        }
    }

    private static final class Tally {
        int wins, losses, draws, games, points;
        long nodes;
        void win(long visited) { wins++; games++; points += 3; nodes += visited; }
        void loss(long visited) { losses++; games++; nodes += visited; }
        void draw(long visited) { draws++; games++; points++; nodes += visited; }
    }

    /**
     * Deterministic all-profile round-robin. Every pair plays both team assignments
     * on each mirrored seed opening. Results are useful for experiments, not Elo claims.
     */
    public static LeagueResult roundRobin(GridTacticsGame game, GridTacticsGame.BoardRules rules,
                                          int seedCount, int depth, long timeLimitMillis,
                                          int maxPlies) {
        Objects.requireNonNull(game, "game");
        Objects.requireNonNull(rules, "rules");
        if (seedCount < 1 || seedCount > 20 || depth < 1 || depth > 16
                || timeLimitMillis < 1 || timeLimitMillis > 60_000 || maxPlies < 1 || maxPlies > 200) {
            throw new IllegalArgumentException("Invalid round-robin configuration.");
        }
        GridTacticsSearch.EvaluationProfile[] profiles = GridTacticsSearch.EvaluationProfile.values();
        java.util.EnumMap<GridTacticsSearch.EvaluationProfile, Tally> tallies =
                new java.util.EnumMap<>(GridTacticsSearch.EvaluationProfile.class);
        for (GridTacticsSearch.EvaluationProfile profile : profiles) tallies.put(profile, new Tally());
        long totalNodes = 0;
        int games = 0;

        for (int seed = 0; seed < seedCount; seed++) {
            GridTacticsGame.State opening = seededOpening(game, rules, seed);
            for (int i = 0; i < profiles.length; i++) {
                for (int j = i + 1; j < profiles.length; j++) {
                    GridTacticsSearch.EvaluationProfile a = profiles[i];
                    GridTacticsSearch.EvaluationProfile b = profiles[j];
                    MatchResult first = play(game, opening, a, b, depth, timeLimitMillis, maxPlies);
                    MatchResult swapped = play(game, opening, b, a, depth, timeLimitMillis, maxPlies);
                    totalNodes += first.nodesVisited() + swapped.nodesVisited();
                    games += 2;
                    record(tallies.get(a), tallies.get(b), first);
                    recordSwapped(tallies.get(a), tallies.get(b), swapped);
                }
            }
        }

        java.util.ArrayList<Standing> standings = new java.util.ArrayList<>();
        for (GridTacticsSearch.EvaluationProfile profile : profiles) {
            Tally t = tallies.get(profile);
            standings.add(new Standing(profile, t.wins, t.losses, t.draws,
                    t.games, t.points, t.nodes));
        }
        standings.sort(java.util.Comparator.comparingInt(Standing::points).reversed()
                .thenComparingInt(Standing::wins).reversed()
                .thenComparing(Standing::profile));
        return new LeagueResult(java.util.List.copyOf(standings), seedCount, games,
                depth, timeLimitMillis, maxPlies, totalNodes);
    }

    private static void record(Tally a, Tally b, MatchResult result) {
        if (result.draw()) {
            a.draw(result.nodesVisited() / 2);
            b.draw(result.nodesVisited() - result.nodesVisited() / 2);
        } else if (result.winner() == 0) {
            a.win(result.nodesVisited() / 2);
            b.loss(result.nodesVisited() - result.nodesVisited() / 2);
        } else {
            a.loss(result.nodesVisited() / 2);
            b.win(result.nodesVisited() - result.nodesVisited() / 2);
        }
    }

    private static void recordSwapped(Tally a, Tally b, MatchResult result) {
        if (result.draw()) {
            a.draw(result.nodesVisited() / 2);
            b.draw(result.nodesVisited() - result.nodesVisited() / 2);
        } else if (result.winner() == 1) {
            a.win(result.nodesVisited() / 2);
            b.loss(result.nodesVisited() - result.nodesVisited() / 2);
        } else {
            a.loss(result.nodesVisited() / 2);
            b.win(result.nodesVisited() - result.nodesVisited() / 2);
        }
    }

    private static GridTacticsGame.State seededOpening(GridTacticsGame game,
                                                         GridTacticsGame.BoardRules rules, int seed) {
        int w = rules.width(), h = rules.height(), mid = h / 2;
        int offset = (seed % 3) - 1;
        GridTacticsGame.State state = game.emptyState(rules);
        GridTacticsGame.UnitSpec king = new GridTacticsGame.UnitSpec("König", 18, 4, 1, 1, true);
        GridTacticsGame.UnitSpec infantry = new GridTacticsGame.UnitSpec("Infanterie", 12, 5, 2, 1, false);
        GridTacticsGame.UnitSpec archer = new GridTacticsGame.UnitSpec(
                "Fernkämpfer", 8, 3, 1, 3, false, GridTacticsGame.ActionEconomy.MOVE_AND_ATTACK);
        GridTacticsGame.UnitSpec scout = new GridTacticsGame.UnitSpec(
                "Späher", 7, 3, 3, 1, false, GridTacticsGame.ActionEconomy.MOVE_AND_ATTACK);
        state = game.addUnit(state, 0, new GridTacticsGame.Position(0, mid), king);
        state = game.addUnit(state, 1, new GridTacticsGame.Position(w - 1, mid), king);
        state = game.addUnit(state, 0, new GridTacticsGame.Position(1, clamp(mid + offset, 1, h - 2)), infantry);
        state = game.addUnit(state, 1, new GridTacticsGame.Position(w - 2, clamp(mid - offset, 1, h - 2)), infantry);
        state = game.addUnit(state, 0, new GridTacticsGame.Position(2, clamp(mid + 1 - offset, 1, h - 2)), archer);
        state = game.addUnit(state, 1, new GridTacticsGame.Position(w - 3, clamp(mid - 1 + offset, 1, h - 2)), archer);
        state = game.addUnit(state, 0, new GridTacticsGame.Position(1, h - 1), scout);
        state = game.addUnit(state, 1, new GridTacticsGame.Position(w - 2, 0), scout);
        return state;
    }

    private static int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }

    private GridTacticsTournament() { }

    public static MatchResult play(GridTacticsGame game, GridTacticsGame.State initial,
                                   GridTacticsSearch.EvaluationProfile blueProfile,
                                   GridTacticsSearch.EvaluationProfile redProfile,
                                   int depth, long timeLimitMillis, int maxPlies) {
        Objects.requireNonNull(game, "game");
        Objects.requireNonNull(initial, "initial");
        Objects.requireNonNull(blueProfile, "blueProfile");
        Objects.requireNonNull(redProfile, "redProfile");
        if (depth < 1 || timeLimitMillis < 1 || maxPlies < 1) {
            throw new IllegalArgumentException("Search depth, time budget and match cap must be positive.");
        }
        GridTacticsGame.State state = initial;
        long nodes = 0;
        long searches = 0;
        while (!game.isTerminal(state) && state.ply() - initial.ply() < maxPlies) {
            int active = state.currentPlayer();
            GridTacticsSearch.EvaluationProfile profile = active == 0 ? blueProfile : redProfile;
            GridTacticsSearch.SearchResult decision = GridTacticsSearch.search(
                    game, state, depth, timeLimitMillis, profile);
            if (decision.action() == null) break;
            nodes += decision.nodesVisited();
            searches++;
            state = game.apply(state, decision.action());
        }
        boolean draw = !game.isTerminal(state);
        return new MatchResult(draw ? -1 : game.winner(state),
                state.ply() - initial.ply(), draw, nodes, searches,
                game.utilityVector(state)[0], blueProfile, redProfile);
    }

    /**
     * Plays two matches and swaps team assignments to reduce first-side bias.
     * The result is a tiny experiment, not a statistically calibrated strength rating.
     */
    public static PairResult comparePair(GridTacticsGame game, GridTacticsGame.State initial,
                                         GridTacticsSearch.EvaluationProfile profileA,
                                         GridTacticsSearch.EvaluationProfile profileB,
                                         int depth, long timeLimitMillis, int maxPlies) {
        MatchResult first = play(game, initial, profileA, profileB, depth, timeLimitMillis, maxPlies);
        MatchResult swapped = play(game, initial, profileB, profileA, depth, timeLimitMillis, maxPlies);
        int aWins = 0, bWins = 0, draws = 0;
        if (first.draw()) draws++;
        else if (first.winner() == 0) aWins++;
        else bWins++;
        if (swapped.draw()) draws++;
        else if (swapped.winner() == 1) aWins++;
        else bWins++;
        return new PairResult(aWins, bWins, draws,
                first.nodesVisited() + swapped.nodesVisited(), 2, profileA, profileB);
    }
}
