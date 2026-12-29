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
