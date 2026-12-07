package matrixgame.boulderdash;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Random;
import java.util.Set;

/**
 * Headless agent/search layer for the authoritative BoulderDash GameModel.
 * Search never mutates the live model: every explored transition runs on a
 * private GameModel copy and is resolved by GameModel.performMove/performWait.
 */
public final class BoulderDashAgent {
    public static final int FEATURE_COUNT = 14;
    public static final List<String> FEATURE_NAMES = List.of(
            "player_x", "player_y", "energy", "motivation", "stress",
            "required_gem_progress", "remaining_gem_density", "exit_distance",
            "nearest_gem_distance", "legal_up", "legal_down", "legal_left",
            "legal_right", "legal_wait");

    private static final Action[] ACTION_ORDER = Action.values();

    private BoulderDashAgent() { }

    public enum Action {
        UP(0, -1), DOWN(0, 1), LEFT(-1, 0), RIGHT(1, 0), WAIT(0, 0);
        private final int dx;
        private final int dy;
        Action(int dx, int dy) { this.dx = dx; this.dy = dy; }
        int dx() { return dx; }
        int dy() { return dy; }
    }

    public enum SearchStatus { SOLVED, NO_SOLUTION, LIMIT_REACHED }

    public record Observation(
            int width, int height, List<String> rows, int playerX, int playerY,
            double energy, double motivation, double stress, int score,
            int gemsCollected, int gemsRequired, int ticks, boolean gameOver,
            List<Action> legalActions) {
        public Observation {
            if (width < 1 || height < 1 || rows == null || rows.size() != height)
                throw new IllegalArgumentException("Observation grid dimensions are invalid.");
            rows = List.copyOf(rows);
            for (String row : rows)
                if (row == null || row.length() != width)
                    throw new IllegalArgumentException("Observation rows must match the grid width.");
            legalActions = List.copyOf(Objects.requireNonNull(legalActions, "legalActions"));
            if (!Double.isFinite(energy) || !Double.isFinite(motivation) || !Double.isFinite(stress))
                throw new IllegalArgumentException("Observation values must be finite.");
        }

        public boolean isLegal(Action action) { return legalActions.contains(action); }

        /** Normalized MODEL features for configurable policies; not human measurements. */
        public double[] features() {
            double maxDistance = Math.max(1.0, width + height - 2.0);
            int exitX = -1, exitY = -1, nearestGem = Integer.MAX_VALUE, remainingGems = 0;
            for (int y = 0; y < height; y++) {
                String row = rows.get(y);
                for (int x = 0; x < width; x++) {
                    char cell = row.charAt(x);
                    if (cell == 'E') { exitX = x; exitY = y; }
                    if (cell == 'G') {
                        remainingGems++;
                        nearestGem = Math.min(nearestGem, Math.abs(x - playerX) + Math.abs(y - playerY));
                    }
                }
            }
            int exitDistance = exitX < 0 ? (int) maxDistance
                    : Math.abs(exitX - playerX) + Math.abs(exitY - playerY);
            if (nearestGem == Integer.MAX_VALUE) nearestGem = (int) maxDistance;
            double gemProgress = gemsRequired == 0 ? 1.0
                    : Math.min(1.0, gemsCollected / (double) gemsRequired);
            double[] values = new double[FEATURE_COUNT];
            values[0] = playerX / (double) Math.max(1, width - 1);
            values[1] = playerY / (double) Math.max(1, height - 1);
            values[2] = clamp01(energy);
            values[3] = clamp01(motivation);
            values[4] = clamp01(stress);
            values[5] = gemProgress;
            values[6] = remainingGems / (double) Math.max(1, width * height);
            values[7] = Math.min(1.0, exitDistance / maxDistance);
            values[8] = Math.min(1.0, nearestGem / maxDistance);
            values[9] = isLegal(Action.UP) ? 1.0 : 0.0;
            values[10] = isLegal(Action.DOWN) ? 1.0 : 0.0;
            values[11] = isLegal(Action.LEFT) ? 1.0 : 0.0;
            values[12] = isLegal(Action.RIGHT) ? 1.0 : 0.0;
            values[13] = isLegal(Action.WAIT) ? 1.0 : 0.0;
            return values;
        }
    }

    @FunctionalInterface
    public interface Policy {
        ActionProposal propose(Observation observation);
    }

    public record ActionProposal(Action action, String reason, double score,
                                 int exploredStates, int rollouts, long sourceTick) {
        public ActionProposal {
            Objects.requireNonNull(action, "action");
            if (reason == null || reason.isBlank() || !Double.isFinite(score)
                    || exploredStates < 0 || rollouts < 0 || sourceTick < 0)
                throw new IllegalArgumentException("Proposal metadata is invalid.");
        }
    }

    public record BfsConfig(int maxExpandedStates, int maxDepth) {
        public BfsConfig {
            if (maxExpandedStates < 1 || maxDepth < 1)
                throw new IllegalArgumentException("BFS limits must be positive.");
        }
    }

    public record MctsConfig(int iterations, int rolloutDepth, long seed, double explorationConstant) {
        public MctsConfig {
            if (iterations < 1 || rolloutDepth < 1 || !Double.isFinite(explorationConstant)
                    || explorationConstant < 0.0)
                throw new IllegalArgumentException("MCTS configuration is invalid.");
        }
    }

    public record SolveResult(SearchStatus status, List<Action> actions, int expandedStates, String reason) {
        public SolveResult {
            Objects.requireNonNull(status, "status");
            actions = List.copyOf(Objects.requireNonNull(actions, "actions"));
            if (expandedStates < 0 || reason == null || reason.isBlank())
                throw new IllegalArgumentException("Search result metadata is invalid.");
            if (status != SearchStatus.SOLVED && !actions.isEmpty())
                throw new IllegalArgumentException("Only a solved result may contain an action path.");
        }
        public ActionProposal firstProposal(long sourceTick) {
            if (status != SearchStatus.SOLVED || actions.isEmpty()) return null;
            return new ActionProposal(actions.get(0), "BFS: first action on an exact GameModel path.",
                    1.0, expandedStates, 0, sourceTick);
        }
    }

    /** Create an immutable observation without exposing mutable model arrays or entities. */
    public static Observation observe(MatrixgameBoulderDash.GameModel model) {
        Objects.requireNonNull(model, "model");
        List<String> rows = new ArrayList<>(model.height);
        for (int y = 0; y < model.height; y++) {
            StringBuilder row = new StringBuilder(model.width);
            for (int x = 0; x < model.width; x++) {
                MatrixgameBoulderDash.Tile tile = Objects.requireNonNull(model.map[y][x], "grid tile");
                char symbol = switch (tile) {
                    case EMPTY -> '.';
                    case DIRT -> 'd';
                    case GEM -> 'G';
                    case EXIT -> 'E';
                    case ROCK -> (x == 0 || y == 0 || x == model.width - 1 || y == model.height - 1) ? '#' : 'R';
                };
                row.append(symbol);
            }
            rows.add(row.toString());
        }
        int px = (int) model.player.x, py = (int) model.player.y;
        List<Action> legal = new ArrayList<>();
        for (Action action : ACTION_ORDER) if (isLegal(model, action)) legal.add(action);
        return new Observation(model.width, model.height, rows, px, py,
                model.player.energy, model.player.motivation, model.player.stress, model.score,
                model.gemsCollected, model.gemsRequired, model.ticks, model.gameOver, legal);
    }

    /**
     * Exact bounded BFS. Every successor uses a copied GameModel and the real
     * performMove/performWait transition, including gravity and terminal rules.
     */
    public static SolveResult solveBreadthFirst(MatrixgameBoulderDash.GameModel initial, BfsConfig config) {
        Objects.requireNonNull(initial, "initial");
        Objects.requireNonNull(config, "config");
        if (hasWon(initial)) return new SolveResult(SearchStatus.SOLVED, List.of(), 0, "Already at the goal.");
        if (initial.gameOver) return new SolveResult(SearchStatus.NO_SOLUTION, List.of(), 0,
                "The initial state is terminal and unsuccessful.");

        ArrayDeque<SearchNode> queue = new ArrayDeque<>();
        Set<StateKey> visited = new HashSet<>();
        SearchNode root = new SearchNode(copyModel(initial), List.of(), 0);
        queue.add(root);
        visited.add(stateKey(root.state));
        int expanded = 0;
        boolean depthLimitHit = false;

        while (!queue.isEmpty()) {
            if (expanded >= config.maxExpandedStates())
                return new SolveResult(SearchStatus.LIMIT_REACHED, List.of(), expanded,
                        "Expanded-state limit reached; no unsolvability claim is made.");
            SearchNode current = queue.removeFirst();
            expanded++;
            if (current.depth >= config.maxDepth()) {
                if (!current.state.gameOver && !hasWon(current.state)) depthLimitHit = true;
                continue;
            }
            for (Action action : ACTION_ORDER) {
                if (!isLegal(current.state, action)) continue;
                MatrixgameBoulderDash.GameModel next = copyModel(current.state);
                if (!apply(next, action)) continue;
                List<Action> path = new ArrayList<>(current.path);
                path.add(action);
                if (hasWon(next))
                    return new SolveResult(SearchStatus.SOLVED, path, expanded,
                            "Goal reached using authoritative GameModel transitions.");
                if (next.gameOver) continue;
                StateKey key = stateKey(next);
                if (visited.add(key)) queue.addLast(new SearchNode(next, List.copyOf(path), current.depth + 1));
            }
        }
        if (depthLimitHit)
            return new SolveResult(SearchStatus.LIMIT_REACHED, List.of(), expanded,
                    "Depth limit reached; no unsolvability claim is made.");
        return new SolveResult(SearchStatus.NO_SOLUTION, List.of(), expanded,
                "The bounded reachable state graph was exhausted without a winning state.");
    }

    /** Single-player UCT Monte-Carlo Tree Search using deterministic seeded rollouts. */
    public static ActionProposal searchMonteCarlo(MatrixgameBoulderDash.GameModel initial, MctsConfig config) {
        Objects.requireNonNull(initial, "initial");
        Objects.requireNonNull(config, "config");
        if (initial.gameOver) throw new IllegalArgumentException("Cannot search from a terminal GameModel.");
        Random random = new Random(config.seed());
        MctsNode root = new MctsNode(copyModel(initial), null, null, 0);
        int rollouts = 0, createdNodes = 1;

        for (int iteration = 0; iteration < config.iterations(); iteration++) {
            MctsNode selected = root;
            while (selected.untried.isEmpty() && !selected.children.isEmpty() && !selected.state.gameOver)
                selected = selectUctChild(selected, config.explorationConstant());

            if (!selected.state.gameOver && !selected.untried.isEmpty()) {
                int choice = random.nextInt(selected.untried.size());
                Action action = selected.untried.remove(choice);
                MatrixgameBoulderDash.GameModel childState = copyModel(selected.state);
                if (apply(childState, action)) {
                    MctsNode child = new MctsNode(childState, selected, action, selected.depth + 1);
                    selected.children.add(child);
                    selected = child;
                    createdNodes++;
                }
            }

            MatrixgameBoulderDash.GameModel rolloutState = copyModel(selected.state);
            for (int depth = 0; depth < config.rolloutDepth() && !rolloutState.gameOver; depth++) {
                List<Action> legal = legalActions(rolloutState);
                if (legal.isEmpty()) break;
                Action action = legal.get(random.nextInt(legal.size()));
                if (!apply(rolloutState, action)) break;
            }
            rollouts++;
            double reward = evaluate(rolloutState);
            for (MctsNode cursor = selected; cursor != null; cursor = cursor.parent) {
                cursor.visits++;
                cursor.totalReward += reward;
            }
        }

        if (root.children.isEmpty()) {
            Action fallback = legalActions(initial).get(0);
            return new ActionProposal(fallback, "MCTS: no expanded child; deterministic legal fallback.",
                    evaluate(initial), createdNodes, rollouts, initial.ticks);
        }
        MctsNode best = root.children.stream().max((a, b) -> {
            int byMean = Double.compare(a.meanReward(), b.meanReward());
            if (byMean != 0) return byMean;
            int byVisits = Integer.compare(a.visits, b.visits);
            if (byVisits != 0) return byVisits;
            return Integer.compare(b.action.ordinal(), a.action.ordinal());
        }).orElseThrow();
        return new ActionProposal(best.action,
                "MCTS/UCT: highest sampled mean reward; MODEL heuristic, not a proof of optimality.",
                best.meanReward(), createdNodes, rollouts, initial.ticks);
    }

    /** Apply a proposal only if it still refers to the current tick and remains legal. */
    public static boolean executeProposal(MatrixgameBoulderDash.GameModel liveModel, ActionProposal proposal) {
        Objects.requireNonNull(liveModel, "liveModel");
        Objects.requireNonNull(proposal, "proposal");
        if (liveModel.gameOver || proposal.sourceTick() != liveModel.ticks
                || !isLegal(liveModel, proposal.action())) return false;
        return apply(liveModel, proposal.action());
    }

    static MatrixgameBoulderDash.GameModel copyModel(MatrixgameBoulderDash.GameModel source) {
        MatrixgameBoulderDash.GameModel copy = new MatrixgameBoulderDash.GameModel(source.config);
        copy.config = source.config;
        copy.width = source.width;
        copy.height = source.height;
        copy.seed = source.seed;
        copy.random = new Random(source.seed); // No random transition occurs after level creation.
        copy.activeLevel = source.activeLevel;
        copy.map = new MatrixgameBoulderDash.Tile[source.height][source.width];
        for (int y = 0; y < source.height; y++) copy.map[y] = source.map[y].clone();
        copy.player = copyEntity(source.player);
        copy.entities.clear();
        copy.entities.add(copy.player);
        copy.gemsCollected = source.gemsCollected;
        copy.gemsRequired = source.gemsRequired;
        copy.score = source.score;
        copy.ticks = source.ticks;
        copy.gameOver = source.gameOver;
        copy.message = source.message;
        copy.rebuildEntities();
        copy.entityRebuildCount = source.entityRebuildCount;
        return copy;
    }

    private static MatrixgameBoulderDash.Entity copyEntity(MatrixgameBoulderDash.Entity source) {
        MatrixgameBoulderDash.Entity entity = new MatrixgameBoulderDash.Entity(
                source.id, source.type, source.x, source.y);
        entity.energy = source.energy;
        entity.motivation = source.motivation;
        entity.cooperation = source.cooperation;
        entity.stress = source.stress;
        entity.health = source.health;
        entity.score = source.score;
        entity.age = source.age;
        return entity;
    }

    private static boolean apply(MatrixgameBoulderDash.GameModel state, Action action) {
        return action == Action.WAIT ? state.performWait() : state.performMove(action.dx(), action.dy());
    }

    private static List<Action> legalActions(MatrixgameBoulderDash.GameModel state) {
        List<Action> actions = new ArrayList<>();
        for (Action action : ACTION_ORDER) if (isLegal(state, action)) actions.add(action);
        return actions;
    }

    private static boolean isLegal(MatrixgameBoulderDash.GameModel state, Action action) {
        if (state.gameOver) return false;
        if (action == Action.WAIT) return true;
        int px = (int) state.player.x, py = (int) state.player.y;
        int nx = px + action.dx(), ny = py + action.dy();
        if (!state.inside(nx, ny)) return false;
        MatrixgameBoulderDash.Tile target = state.map[ny][nx];
        if (target == MatrixgameBoulderDash.Tile.ROCK) {
            if (action.dy() != 0) return false;
            int beyondX = nx + action.dx();
            return state.inside(beyondX, ny) && state.map[ny][beyondX] == MatrixgameBoulderDash.Tile.EMPTY;
        }
        return target != MatrixgameBoulderDash.Tile.EXIT || state.gemsCollected >= state.gemsRequired;
    }

    private static boolean hasWon(MatrixgameBoulderDash.GameModel state) {
        if (!state.gameOver) return false;
        int x = (int) state.player.x, y = (int) state.player.y;
        return state.inside(x, y) && state.map[y][x] == MatrixgameBoulderDash.Tile.EXIT
                && state.gemsCollected >= state.gemsRequired;
    }

    private static StateKey stateKey(MatrixgameBoulderDash.GameModel state) {
        StringBuilder grid = new StringBuilder(state.width * state.height);
        for (MatrixgameBoulderDash.Tile[] row : state.map)
            for (MatrixgameBoulderDash.Tile tile : row) grid.append((char) ('A' + tile.ordinal()));
        return new StateKey(grid.toString(), (int) state.player.x, (int) state.player.y,
                Double.doubleToLongBits(state.player.energy), state.gemsCollected,
                state.gemsRequired, state.gameOver);
    }

    private static double evaluate(MatrixgameBoulderDash.GameModel state) {
        if (hasWon(state)) return 1.0;
        if (state.gameOver) return 0.0;
        double maxDistance = Math.max(1.0, state.width + state.height - 2.0);
        int targetDistance = Integer.MAX_VALUE;
        if (state.gemsCollected < state.gemsRequired) {
            for (int y = 0; y < state.height; y++)
                for (int x = 0; x < state.width; x++)
                    if (state.map[y][x] == MatrixgameBoulderDash.Tile.GEM)
                        targetDistance = Math.min(targetDistance,
                                Math.abs(x - (int) state.player.x) + Math.abs(y - (int) state.player.y));
        } else {
            for (int y = 0; y < state.height; y++)
                for (int x = 0; x < state.width; x++)
                    if (state.map[y][x] == MatrixgameBoulderDash.Tile.EXIT)
                        targetDistance = Math.abs(x - (int) state.player.x) + Math.abs(y - (int) state.player.y);
        }
        if (targetDistance == Integer.MAX_VALUE) targetDistance = (int) maxDistance;
        double closeness = 1.0 - Math.min(1.0, targetDistance / maxDistance);
        double gemProgress = state.gemsRequired == 0 ? 1.0
                : Math.min(1.0, state.gemsCollected / (double) state.gemsRequired);
        double timePenalty = Math.min(0.35, state.ticks * 0.002);
        return clamp01(0.10 + 0.55 * gemProgress + 0.20 * closeness
                + 0.05 * clamp01(state.player.energy) - timePenalty);
    }

    private static MctsNode selectUctChild(MctsNode parent, double exploration) {
        double logParentVisits = Math.log(Math.max(1, parent.visits));
        MctsNode best = null;
        double bestValue = Double.NEGATIVE_INFINITY;
        for (MctsNode child : parent.children) {
            double exploitation = child.meanReward();
            double explorationTerm = exploration * Math.sqrt(logParentVisits / Math.max(1, child.visits));
            double value = exploitation + explorationTerm;
            if (value > bestValue || (Double.compare(value, bestValue) == 0
                    && child.action.ordinal() < best.action.ordinal())) {
                bestValue = value;
                best = child;
            }
        }
        return Objects.requireNonNull(best, "UCT selection needs a child.");
    }

    private static double clamp01(double value) { return Math.max(0.0, Math.min(1.0, value)); }

    private record SearchNode(MatrixgameBoulderDash.GameModel state, List<Action> path, int depth) { }
    private record StateKey(String grid, int playerX, int playerY, long energyBits,
                            int gemsCollected, int gemsRequired, boolean gameOver) { }

    private static final class MctsNode {
        final MatrixgameBoulderDash.GameModel state;
        final MctsNode parent;
        final Action action;
        final int depth;
        final List<Action> untried;
        final List<MctsNode> children = new ArrayList<>();
        int visits;
        double totalReward;

        MctsNode(MatrixgameBoulderDash.GameModel state, MctsNode parent, Action action, int depth) {
            this.state = state;
            this.parent = parent;
            this.action = action;
            this.depth = depth;
            this.untried = new ArrayList<>(legalActions(state));
        }
        double meanReward() { return visits == 0 ? 0.0 : totalReward / visits; }
    }
}