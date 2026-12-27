package matrixgame.strategy;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

/**
 * Immutable, serialization-friendly description of one selected game action.
 * The record stores stable keys and search metrics, not the full game state.
 */
public record DecisionTrace(
        String runId,
        String eventId,
        Instant recordedAt,
        String gameId,
        String rulesetVersion,
        int turnIndex,
        int playerIndex,
        String stateKeyBefore,
        List<String> legalActionKeys,
        String selectedActionKey,
        List<Double> predictedUtilities,
        String algorithm,
        long randomSeed,
        int depth,
        long iterations,
        SearchStats searchStats) {

    public DecisionTrace {
        requireText(runId, "runId");
        requireText(eventId, "eventId");
        Objects.requireNonNull(recordedAt, "recordedAt");
        requireText(gameId, "gameId");
        requireText(rulesetVersion, "rulesetVersion");
        if (turnIndex < 0 || playerIndex < 0 || depth < 0 || iterations < 0) {
            throw new IllegalArgumentException("Indices, depth and iterations must be non-negative.");
        }
        requireText(stateKeyBefore, "stateKeyBefore");
        legalActionKeys = List.copyOf(Objects.requireNonNull(legalActionKeys, "legalActionKeys"));
        if (legalActionKeys.isEmpty() || legalActionKeys.stream().anyMatch(k -> k == null || k.isBlank())) {
            throw new IllegalArgumentException("legalActionKeys must contain non-blank keys.");
        }
        if (!legalActionKeys.contains(selectedActionKey)) {
            throw new IllegalArgumentException("Selected action must be in the legal action set.");
        }
        predictedUtilities = List.copyOf(Objects.requireNonNull(predictedUtilities, "predictedUtilities"));
        for (double utility : predictedUtilities) {
            if (!Double.isFinite(utility)) throw new IllegalArgumentException("Utilities must be finite.");
        }
        requireText(algorithm, "algorithm");
        Objects.requireNonNull(searchStats, "searchStats");
    }

    /** Counters retained from a SearchAlgorithms.SearchResult. */
    public record SearchStats(long nodesVisited, long leafEvaluations, long prunedBranches,
                              long rolloutPlies) {
        public SearchStats {
            if (nodesVisited < 0 || leafEvaluations < 0 || prunedBranches < 0 || rolloutPlies < 0) {
                throw new IllegalArgumentException("Search counters must be non-negative.");
            }
        }
    }

    /**
     * Capture a trace from the exact observation and search result used to choose the action.
     * The caller supplies run IDs, engine/ruleset versions and seed metadata.
     */
    public static <S, A> DecisionTrace capture(
            String runId, String eventId, Instant recordedAt,
            String gameId, String rulesetVersion, int turnIndex,
            long randomSeed, int depth,
            GameDefinition<S, A> game, S state,
            SearchAlgorithms.SearchResult<A> result) {
        Objects.requireNonNull(game, "game");
        Objects.requireNonNull(state, "state");
        Objects.requireNonNull(result, "result");
        A selectedAction = Objects.requireNonNull(result.action(), "Search result contains no action.");
        List<String> legalKeys = new ArrayList<>();
        for (A action : game.legalActions(state)) legalKeys.add(game.actionKey(action));
        legalKeys.sort(Comparator.naturalOrder());
        String selectedKey = game.actionKey(selectedAction);
        return new DecisionTrace(runId, eventId, recordedAt, gameId, rulesetVersion,
                turnIndex, game.currentPlayer(state), game.stateKey(state), legalKeys,
                selectedKey, result.predictedUtilities(), result.algorithm(),
                randomSeed, depth, result.iterations(),
                new SearchStats(result.nodesVisited(), result.leafEvaluations(),
                        result.prunedBranches(), result.rolloutPlies()));
    }

    private static void requireText(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(field + " must not be blank.");
        }
    }
}