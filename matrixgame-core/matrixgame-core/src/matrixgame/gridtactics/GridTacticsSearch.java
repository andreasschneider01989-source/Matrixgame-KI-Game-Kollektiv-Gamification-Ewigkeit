package matrixgame.gridtactics;

import matrixgame.strategy.GameDefinition;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

/**
 * Time-bounded iterative-deepening minimax with alpha-beta pruning and
 * interchangeable, inspectable evaluation profiles for Grid Tactics.
 */
public final class GridTacticsSearch {
    public enum EvaluationProfile { MATERIAL, KING_HUNT, MOBILITY, BALANCED }

    public record SearchResult(GridTacticsGame.Action action, int completedDepth,
                               long nodesVisited, long leafEvaluations, long prunedBranches,
                               long elapsedMillis, long elapsedNanos, int rootActionCount,
                               double score, double heuristicTendency,
                               boolean timedOut, EvaluationProfile profile) {
        public double nodesPerSecond() {
            return elapsedNanos <= 0 ? 0.0 : nodesVisited * 1_000_000_000.0 / elapsedNanos;
        }
        public String stopReason(int requestedDepth) {
            if (timedOut) return "TIME_BUDGET";
            return completedDepth >= requestedDepth ? "DEPTH_LIMIT" : "SEARCH_FINISHED";
        }
    }

    private static final double WIN = 1_000_000.0;
    private static final double EPS = 1.0e-9;

    private GridTacticsSearch() { }

    public static SearchResult search(GridTacticsGame game, GridTacticsGame.State state,
                                      int maxDepth, long timeLimitMillis,
                                      EvaluationProfile profile) {
        Objects.requireNonNull(game, "game");
        Objects.requireNonNull(state, "state");
        Objects.requireNonNull(profile, "profile");
        if (game.isTerminal(state)) throw new IllegalArgumentException("Cannot search a terminal position.");
        if (maxDepth < 1 || maxDepth > 16 || timeLimitMillis < 1 || timeLimitMillis > 60_000) {
            throw new IllegalArgumentException("Depth must be 1..16 and time budget 1..60000 ms.");
        }
        List<GridTacticsGame.Action> rootActions = orderedActions(game, state);
        if (rootActions.isEmpty()) throw new IllegalArgumentException("No legal root action.");
        long started = System.nanoTime();
        long budgetNanos = timeLimitMillis * 1_000_000L;
        long deadline = started + budgetNanos;
        int rootPlayer = state.currentPlayer();
        Counters counters = new Counters();
        GridTacticsGame.Action bestAction = rootActions.get(0);
        double bestScore = evaluate(game, state, rootPlayer, profile);
        int completedDepth = 0;
        boolean timedOut = false;

        for (int depth = 1; depth <= maxDepth; depth++) {
            try {
                checkDeadline(deadline);
                NodeValue candidate = alphaBeta(game, state, depth, rootPlayer,
                        Double.NEGATIVE_INFINITY, Double.POSITIVE_INFINITY,
                        profile, deadline, counters);
                if (candidate.action != null) {
                    bestAction = candidate.action;
                    bestScore = candidate.score;
                }
                completedDepth = depth;
            } catch (SearchTimeout ignored) {
                timedOut = true;
                break;
            }
        }
        long elapsedNanos = Math.max(1L, System.nanoTime() - started);
        long elapsed = elapsedNanos / 1_000_000L;
        double tendency = 50.0 + 50.0 * Math.tanh(bestScore / 160.0);
        return new SearchResult(bestAction, completedDepth, counters.nodes, counters.leaves,
                counters.pruned, elapsed, elapsedNanos, rootActions.size(),
                bestScore, tendency, timedOut, profile);
    }

    private static NodeValue alphaBeta(GameDefinition<GridTacticsGame.State, GridTacticsGame.Action> game,
                                       GridTacticsGame.State state, int depth, int rootPlayer,
                                       double alpha, double beta, EvaluationProfile profile,
                                       long deadline, Counters counters) {
        checkDeadline(deadline);
        counters.nodes++;
        if (depth == 0 || game.isTerminal(state)) {
            counters.leaves++;
            return new NodeValue(null, evaluate((GridTacticsGame) game, state, rootPlayer, profile));
        }
        List<GridTacticsGame.Action> actions = orderedActions((GridTacticsGame) game, state);
        if (actions.isEmpty()) {
            counters.leaves++;
            return new NodeValue(null, evaluate((GridTacticsGame) game, state, rootPlayer, profile));
        }
        boolean maximizing = state.currentPlayer() == rootPlayer;
        double best = maximizing ? Double.NEGATIVE_INFINITY : Double.POSITIVE_INFINITY;
        GridTacticsGame.Action bestAction = null;
        for (int i = 0; i < actions.size(); i++) {
            GridTacticsGame.Action action = actions.get(i);
            GridTacticsGame.State childState = game.apply(state, action);
            int nextDepth = childState.currentPlayer() == state.currentPlayer() ? depth : depth - 1;
            NodeValue child = alphaBeta(game, childState, nextDepth, rootPlayer,
                    alpha, beta, profile, deadline, counters);
            boolean better = maximizing ? child.score > best + EPS : child.score < best - EPS;
            boolean tied = Math.abs(child.score - best) <= EPS
                    && (bestAction == null || game.actionKey(action).compareTo(game.actionKey(bestAction)) < 0);
            if (bestAction == null || better || tied) {
                best = child.score;
                bestAction = action;
            }
            if (maximizing) alpha = Math.max(alpha, best);
            else beta = Math.min(beta, best);
            if (beta <= alpha + EPS) {
                counters.pruned += actions.size() - i - 1L;
                break;
            }
        }
        return new NodeValue(bestAction, best);
    }

    private static double evaluate(GridTacticsGame game, GridTacticsGame.State state,
                                   int rootPlayer, EvaluationProfile profile) {
        if (game.isTerminal(state)) {
            int winner = game.winner(state);
            if (winner == rootPlayer) return WIN - state.ply();
            if (winner >= 0) return -WIN + state.ply();
            return 0.0;
        }
        int opponent = 1 - rootPlayer;
        double rootMaterial = material(game, state, rootPlayer);
        double opponentMaterial = material(game, state, opponent);
        double score = rootMaterial - opponentMaterial;
        if (profile == EvaluationProfile.MATERIAL) return score;

        double rootThreat = threatPotential(game, state, rootPlayer);
        double opponentThreat = threatPotential(game, state, opponent);
        double rootMobility = mobility(game, state, rootPlayer);
        double opponentMobility = mobility(game, state, opponent);
        double rootHunt = kingPursuit(game, state, rootPlayer);
        double opponentHunt = kingPursuit(game, state, opponent);

        return switch (profile) {
            case MATERIAL -> score;
            case KING_HUNT -> score + 3.2 * (rootThreat - opponentThreat)
                    + 2.4 * (rootHunt - opponentHunt);
            case MOBILITY -> score + 1.8 * (rootMobility - opponentMobility);
            case BALANCED -> score + 2.8 * (rootThreat - opponentThreat)
                    + 1.15 * (rootMobility - opponentMobility)
                    + 1.7 * (rootHunt - opponentHunt);
        };
    }

    private static double material(GridTacticsGame game, GridTacticsGame.State state, int team) {
        double total = 0.0;
        for (GridTacticsGame.Unit unit : state.units()) {
            if (unit.team() != team) continue;
            GridTacticsGame.UnitSpec spec = unit.spec();
            double survival = (double) unit.health() / spec.maxHealth();
            double base = spec.king() ? 260.0 : 14.0 + spec.maxHealth() * 0.75
                    + spec.damage() * 2.0 + spec.moveRange() * 1.6 + spec.attackRange() * 2.0;
            if (spec.actionEconomy() == GridTacticsGame.ActionEconomy.MOVE_AND_ATTACK) base += 9.0;
            total += base * (0.25 + 0.75 * survival);
        }
        return total;
    }

    private static double threatPotential(GridTacticsGame game, GridTacticsGame.State state, int team) {
        double threat = 0.0;
        for (GridTacticsGame.Unit attacker : state.units()) {
            if (attacker.team() != team || !state.usage(attacker.id()).canAttack(attacker.spec().actionEconomy())) continue;
            for (GridTacticsGame.Unit target : state.units()) {
                if (target.team() == team || !game.canAttack(state, attacker, target)) continue;
                double value = target.spec().king() ? 15.0 : 5.0;
                if (attacker.spec().damage() >= target.health()) value += target.spec().king() ? 90.0 : 8.0;
                threat += value;
            }
        }
        return threat;
    }

    private static double mobility(GridTacticsGame game, GridTacticsGame.State state, int team) {
        double total = 0.0;
        for (GridTacticsGame.Unit unit : state.units()) {
            if (unit.team() != team || !state.usage(unit.id()).canMove(unit.spec().actionEconomy())) continue;
            total += Math.min(12, game.reachableCells(state, unit).size());
        }
        return total;
    }

    private static double kingPursuit(GridTacticsGame game, GridTacticsGame.State state, int team) {
        GridTacticsGame.Unit enemyKing = state.units().stream()
                .filter(u -> u.team() != team && u.spec().king()).findFirst().orElse(null);
        GridTacticsGame.Unit ownKing = state.units().stream()
                .filter(u -> u.team() == team && u.spec().king()).findFirst().orElse(null);
        if (enemyKing == null || ownKing == null) return 0.0;
        double score = 0.0;
        for (GridTacticsGame.Unit unit : state.units()) {
            if (unit.team() != team || unit.spec().king()) continue;
            int distance = state.rules().distance(unit.position(), enemyKing.position());
            score += Math.max(0, 7 - distance) * 0.85;
        }
        for (GridTacticsGame.Unit enemy : state.units()) {
            if (enemy.team() == team || !game.canAttack(state, enemy, ownKing)) continue;
            score -= enemy.spec().damage() >= ownKing.health() ? 100.0 : 28.0;
        }
        return score;
    }

    private static List<GridTacticsGame.Action> orderedActions(
            GridTacticsGame game, GridTacticsGame.State state) {
        ArrayList<GridTacticsGame.Action> actions = new ArrayList<>(game.legalActions(state));
        actions.sort(Comparator
                .comparingDouble((GridTacticsGame.Action a) -> actionOrder(game, state, a)).reversed()
                .thenComparing(game::actionKey));
        return actions;
    }

    private static double actionOrder(GridTacticsGame game, GridTacticsGame.State state,
                                      GridTacticsGame.Action action) {
        if (action.type() == GridTacticsGame.ActionType.ATTACK) {
            GridTacticsGame.Unit attacker = state.unit(action.unitId());
            GridTacticsGame.Unit target = state.unit(action.targetUnitId());
            if (target == null || attacker == null) return 0.0;
            return 100.0 + (target.spec().king() ? 500.0 : 0.0)
                    + (attacker.spec().damage() >= target.health() ? 80.0 : 0.0);
        }
        if (action.type() == GridTacticsGame.ActionType.MOVE) {
            GridTacticsGame.Unit unit = state.unit(action.unitId());
            GridTacticsGame.Unit enemyKing = state.units().stream()
                    .filter(u -> u.team() != state.currentPlayer() && u.spec().king()).findFirst().orElse(null);
            if (unit == null || enemyKing == null) return 2.0;
            int before = state.rules().distance(unit.position(), enemyKing.position());
            int after = state.rules().distance(action.destination(), enemyKing.position());
            return 10.0 + Math.max(-5, Math.min(5, before - after));
        }
        return action.type() == GridTacticsGame.ActionType.END_TURN ? 1.0 : 0.0;
    }

    private static void checkDeadline(long deadline) {
        if (System.nanoTime() - deadline >= 0) throw new SearchTimeout();
    }

    private static final class Counters {
        long nodes;
        long leaves;
        long pruned;
    }
    private record NodeValue(GridTacticsGame.Action action, double score) { }
    private static final class SearchTimeout extends RuntimeException {
        private static final long serialVersionUID = 1L;
    }
}
