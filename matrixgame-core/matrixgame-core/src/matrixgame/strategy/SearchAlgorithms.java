package matrixgame.strategy;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Random;

/** Dependency-free reference implementations for deterministic game-search experiments. */
public final class SearchAlgorithms {
    private static final double EPSILON = 1.0e-9;
    private SearchAlgorithms() { }

    public record SearchResult<A>(String algorithm, A action, List<Double> predictedUtilities,
                                  long nodesVisited, long leafEvaluations, long prunedBranches,
                                  long iterations, long rolloutPlies) {
        public SearchResult {
            Objects.requireNonNull(algorithm, "algorithm");
            predictedUtilities = List.copyOf(predictedUtilities);
        }
    }

    private record NodeValue<A>(double[] utilities, A action) { }
    private static final class Counters {
        long nodes;
        long leaves;
        long pruned;
        long rolloutPlies;
    }

    /** Two-player minimax with alpha-beta. utilityVector[rootPlayer] is maximized/minimized. */
    public static <S, A> SearchResult<A> minimaxAlphaBeta(GameDefinition<S, A> game, S state, int depth) {
        requireSearchInput(game, state, depth);
        if (game.playerCount() != 2) {
            throw new IllegalArgumentException("Minimax/alpha-beta requires exactly two players.");
        }
        int rootPlayer = game.currentPlayer(state);
        Counters counters = new Counters();
        NodeValue<A> result = alphaBeta(game, state, depth, rootPlayer,
                Double.NEGATIVE_INFINITY, Double.POSITIVE_INFINITY, counters);
        return toResult("MINIMAX_ALPHA_BETA", result, counters, 0);
    }

    private static <S, A> NodeValue<A> alphaBeta(
            GameDefinition<S, A> game, S state, int depth, int rootPlayer,
            double alpha, double beta, Counters counters) {
        counters.nodes++;
        if (depth == 0 || game.isTerminal(state)) {
            counters.leaves++;
            return new NodeValue<>(checkedUtilities(game, state), null);
        }
        List<A> actions = sortedActions(game, state);
        if (actions.isEmpty()) {
            counters.leaves++;
            return new NodeValue<>(checkedUtilities(game, state), null);
        }

        boolean maximizing = game.currentPlayer(state) == rootPlayer;
        NodeValue<A> best = null;
        double bestValue = maximizing ? Double.NEGATIVE_INFINITY : Double.POSITIVE_INFINITY;
        for (int i = 0; i < actions.size(); i++) {
            A action = actions.get(i);
            NodeValue<A> child = alphaBeta(game, game.apply(state, action), depth - 1,
                    rootPlayer, alpha, beta, counters);
            double value = child.utilities()[rootPlayer];
            boolean strictlyBetter = maximizing ? value > bestValue + EPSILON : value < bestValue - EPSILON;
            boolean tiedAndPreferred = Math.abs(value - bestValue) <= EPSILON
                    && (best == null || game.actionKey(action).compareTo(game.actionKey(best.action())) < 0);
            if (best == null || strictlyBetter || tiedAndPreferred) {
                bestValue = value;
                best = new NodeValue<>(child.utilities(), action);
            }
            if (maximizing) alpha = Math.max(alpha, bestValue);
            else beta = Math.min(beta, bestValue);
            if (beta <= alpha + EPSILON) {
                counters.pruned += actions.size() - i - 1L;
                break;
            }
        }
        return best;
    }

    /** Max^n: the player to move maximizes their own component of the utility vector. */
    public static <S, A> SearchResult<A> maxN(GameDefinition<S, A> game, S state, int depth) {
        requireSearchInput(game, state, depth);
        Counters counters = new Counters();
        NodeValue<A> result = maxNNode(game, state, depth, counters);
        return toResult("MAX_N", result, counters, 0);
    }

    private static <S, A> NodeValue<A> maxNNode(
            GameDefinition<S, A> game, S state, int depth, Counters counters) {
        counters.nodes++;
        if (depth == 0 || game.isTerminal(state)) {
            counters.leaves++;
            return new NodeValue<>(checkedUtilities(game, state), null);
        }
        List<A> actions = sortedActions(game, state);
        if (actions.isEmpty()) {
            counters.leaves++;
            return new NodeValue<>(checkedUtilities(game, state), null);
        }
        int activePlayer = game.currentPlayer(state);
        NodeValue<A> best = null;
        double bestValue = Double.NEGATIVE_INFINITY;
        for (A action : actions) {
            NodeValue<A> child = maxNNode(game, game.apply(state, action), depth - 1, counters);
            double value = child.utilities()[activePlayer];
            boolean strictlyBetter = value > bestValue + EPSILON;
            boolean tiedAndPreferred = Math.abs(value - bestValue) <= EPSILON
                    && (best == null || game.actionKey(action).compareTo(game.actionKey(best.action())) < 0);
            if (best == null || strictlyBetter || tiedAndPreferred) {
                bestValue = value;
                best = new NodeValue<>(child.utilities(), action);
            }
        }
        return best;
    }

    /** Paranoid N-player search: all non-root players are modelled as a coalition against root. */
    public static <S, A> SearchResult<A> paranoid(GameDefinition<S, A> game, S state, int depth) {
        requireSearchInput(game, state, depth);
        int rootPlayer = game.currentPlayer(state);
        Counters counters = new Counters();
        NodeValue<A> result = paranoidNode(game, state, depth, rootPlayer,
                Double.NEGATIVE_INFINITY, Double.POSITIVE_INFINITY, counters);
        return toResult("PARANOID", result, counters, 0);
    }

    private static <S, A> NodeValue<A> paranoidNode(
            GameDefinition<S, A> game, S state, int depth, int rootPlayer,
            double alpha, double beta, Counters counters) {
        counters.nodes++;
        if (depth == 0 || game.isTerminal(state)) {
            counters.leaves++;
            return new NodeValue<>(checkedUtilities(game, state), null);
        }
        List<A> actions = sortedActions(game, state);
        if (actions.isEmpty()) {
            counters.leaves++;
            return new NodeValue<>(checkedUtilities(game, state), null);
        }
        boolean maximizing = game.currentPlayer(state) == rootPlayer;
        NodeValue<A> best = null;
        double bestValue = maximizing ? Double.NEGATIVE_INFINITY : Double.POSITIVE_INFINITY;
        for (int i = 0; i < actions.size(); i++) {
            A action = actions.get(i);
            NodeValue<A> child = paranoidNode(game, game.apply(state, action), depth - 1,
                    rootPlayer, alpha, beta, counters);
            double value = child.utilities()[rootPlayer];
            boolean strictlyBetter = maximizing ? value > bestValue + EPSILON : value < bestValue - EPSILON;
            boolean tiedAndPreferred = Math.abs(value - bestValue) <= EPSILON
                    && (best == null || game.actionKey(action).compareTo(game.actionKey(best.action())) < 0);
            if (best == null || strictlyBetter || tiedAndPreferred) {
                bestValue = value;
                best = new NodeValue<>(child.utilities(), action);
            }
            if (maximizing) alpha = Math.max(alpha, bestValue);
            else beta = Math.min(beta, bestValue);
            if (beta <= alpha + EPSILON) {
                counters.pruned += actions.size() - i - 1L;
                break;
            }
        }
        return best;
    }

    /** Seeded multi-player UCT: each node selects according to the active player's utility. */
    public static <S, A> SearchResult<A> monteCarloTreeSearch(
            GameDefinition<S, A> game, S state, int iterations,
            int rolloutLimit, double explorationConstant, long seed) {
        Objects.requireNonNull(game, "game");
        Objects.requireNonNull(state, "state");
        if (iterations < 1 || rolloutLimit < 1 || explorationConstant < 0.0
                || !Double.isFinite(explorationConstant)) {
            throw new IllegalArgumentException("Invalid MCTS budget or exploration constant.");
        }
        if (game.isTerminal(state)) throw new IllegalArgumentException("Cannot search from a terminal state.");
        List<A> rootActions = sortedActions(game, state);
        if (rootActions.isEmpty()) throw new IllegalArgumentException("The root state has no legal actions.");

        Random random = new Random(seed);
        Counters counters = new Counters();
        MctsNode<S, A> root = new MctsNode<>(game, state, null, null, rootActions);
        int rootPlayer = game.currentPlayer(state);

        for (int i = 0; i < iterations; i++) {
            MctsNode<S, A> node = root;
            while (!game.isTerminal(node.state)) {
                if (!node.unexpanded.isEmpty()) {
                    int selectedIndex = random.nextInt(node.unexpanded.size());
                    A action = node.unexpanded.remove(selectedIndex);
                    S childState = game.apply(node.state, action);
                    List<A> nextActions = game.isTerminal(childState) ? List.of() : sortedActions(game, childState);
                    MctsNode<S, A> child = new MctsNode<>(game, childState, node, action, nextActions);
                    node.children.add(child);
                    node = child;
                    break;
                }
                if (node.children.isEmpty()) break;
                node = selectUctChild(node, game.currentPlayer(node.state), explorationConstant);
            }

            double[] reward = rollout(game, node.state, rolloutLimit, random, counters);
            for (MctsNode<S, A> cursor = node; cursor != null; cursor = cursor.parent) {
                cursor.visits++;
                for (int p = 0; p < reward.length; p++) cursor.rewardSums[p] += reward[p];
            }
        }

        if (root.children.isEmpty()) throw new IllegalStateException("MCTS expanded no root action.");
        MctsNode<S, A> best = null;
        for (MctsNode<S, A> child : root.children) {
            if (best == null || child.visits > best.visits
                    || (child.visits == best.visits && mean(child, rootPlayer) > mean(best, rootPlayer) + EPSILON)
                    || (child.visits == best.visits
                    && Math.abs(mean(child, rootPlayer) - mean(best, rootPlayer)) <= EPSILON
                    && child.actionKey.compareTo(best.actionKey) < 0)) {
                best = child;
            }
        }
        List<Double> predictions = new ArrayList<>(game.playerCount());
        for (int p = 0; p < game.playerCount(); p++) {
            predictions.add(best.visits == 0 ? 0.0 : best.rewardSums[p] / best.visits);
        }
        counters.nodes = countNodes(root);
        counters.leaves = iterations;
        return new SearchResult<>("MCTS_UCT", best.action, predictions,
                counters.nodes, counters.leaves, 0, iterations, counters.rolloutPlies);
    }

    private static <S, A> MctsNode<S, A> selectUctChild(
            MctsNode<S, A> parent, int selectingPlayer, double explorationConstant) {
        MctsNode<S, A> best = null;
        double bestScore = Double.NEGATIVE_INFINITY;
        double parentLog = Math.log(Math.max(1, parent.visits));
        for (MctsNode<S, A> child : parent.children) {
            double score = child.visits == 0 ? Double.POSITIVE_INFINITY
                    : mean(child, selectingPlayer)
                    + explorationConstant * Math.sqrt(parentLog / child.visits);
            if (best == null || score > bestScore + EPSILON
                    || (Math.abs(score - bestScore) <= EPSILON && child.actionKey.compareTo(best.actionKey) < 0)) {
                best = child;
                bestScore = score;
            }
        }
        return best;
    }

    private static double mean(MctsNode<?, ?> node, int player) {
        return node.visits == 0 ? 0.0 : node.rewardSums[player] / node.visits;
    }

    private static <S, A> double[] rollout(
            GameDefinition<S, A> game, S start, int rolloutLimit, Random random, Counters counters) {
        S cursor = start;
        int plies = 0;
        while (!game.isTerminal(cursor) && plies < rolloutLimit) {
            List<A> actions = sortedActions(game, cursor);
            if (actions.isEmpty()) break;
            A action = actions.get(random.nextInt(actions.size()));
            cursor = game.apply(cursor, action);
            plies++;
            counters.rolloutPlies++;
        }
        return checkedUtilities(game, cursor);
    }

    private static long countNodes(MctsNode<?, ?> root) {
        long count = 1;
        for (MctsNode<?, ?> child : root.children) count += countNodes(child);
        return count;
    }

    private static final class MctsNode<S, A> {
        final S state;
        final MctsNode<S, A> parent;
        final A action;
        final String actionKey;
        final List<A> unexpanded;
        final List<MctsNode<S, A>> children = new ArrayList<>();
        final double[] rewardSums;
        long visits;

        MctsNode(GameDefinition<S, A> game, S state, MctsNode<S, A> parent,
                 A action, List<A> actions) {
            this.state = state;
            this.parent = parent;
            this.action = action;
            this.actionKey = action == null ? "ROOT" : game.actionKey(action);
            this.unexpanded = new ArrayList<>(actions);
            this.rewardSums = new double[game.playerCount()];
        }
    }

    private static <S, A> List<A> sortedActions(GameDefinition<S, A> game, S state) {
        List<A> actions = new ArrayList<>(game.legalActions(state));
        actions.sort(Comparator.comparing(game::actionKey));
        return actions;
    }

    private static <S, A> void requireSearchInput(GameDefinition<S, A> game, S state, int depth) {
        Objects.requireNonNull(game, "game");
        Objects.requireNonNull(state, "state");
        if (game.playerCount() < 2 || depth < 1) {
            throw new IllegalArgumentException("Search requires at least two players and depth >= 1.");
        }
        int current = game.currentPlayer(state);
        if (current < 0 || current >= game.playerCount()) {
            throw new IllegalArgumentException("Game returned an invalid current player.");
        }
    }

    private static <S, A> double[] checkedUtilities(GameDefinition<S, A> game, S state) {
        double[] utilities = game.utilityVector(state);
        if (utilities == null || utilities.length != game.playerCount()) {
            throw new IllegalStateException("utilityVector must contain one value per player.");
        }
        double[] copy = utilities.clone();
        for (double value : copy) {
            if (!Double.isFinite(value)) throw new IllegalStateException("Utility values must be finite.");
        }
        return copy;
    }

    private static <A> SearchResult<A> toResult(
            String algorithm, NodeValue<A> value, Counters counters, long iterations) {
        List<Double> vector = new ArrayList<>(value.utilities().length);
        for (double utility : value.utilities()) vector.add(utility);
        return new SearchResult<>(algorithm, value.action(), vector,
                counters.nodes, counters.leaves, counters.pruned, iterations, counters.rolloutPlies);
    }

    private static final class Counters {
        long nodes;
        long leaves;
        long pruned;
        long rolloutPlies;
    }
}