package matrixgame.strategy;

import java.time.Instant;

import matrixgame.go.MultiplayerGo;
import matrixgame.go.MultiplayerGo.GoAction;
import matrixgame.go.MultiplayerGo.GoState;
import java.util.List;
import java.util.Map;

/** Dependency-free checks for search parity, deterministic Go rules and multi-player play. */
public final class StrategyAndGoSelfCheck {
    private StrategyAndGoSelfCheck() { }
    private record TinyState(String node, int currentPlayer) { }

    private static final class TinyTwoPlayerGame implements GameDefinition<TinyState, String> {
        private final Map<String, List<String>> edges = Map.of(
                "root", List.of("A", "B"),
                "A", List.of("A1", "A2"),
                "B", List.of("B1", "B2"));
        private final Map<String, Double> leafScores = Map.of(
                "A1", 3.0, "A2", 5.0, "B1", 2.0, "B2", 9.0);
        @Override public int playerCount() { return 2; }
        @Override public int currentPlayer(TinyState state) { return state.currentPlayer(); }
        @Override public List<String> legalActions(TinyState state) { return edges.getOrDefault(state.node(), List.of()); }
        @Override public TinyState apply(TinyState state, String action) {
            if (!legalActions(state).contains(action)) throw new IllegalArgumentException("Illegal action");
            return new TinyState(action, 1 - state.currentPlayer());
        }
        @Override public boolean isTerminal(TinyState state) { return leafScores.containsKey(state.node()); }
        @Override public double[] utilityVector(TinyState state) {
            double score = leafScores.getOrDefault(state.node(), 0.0);
            return new double[] { score, -score };
        }
        @Override public String stateKey(TinyState state) { return state.node() + ":" + state.currentPlayer(); }
        @Override public String actionKey(String action) { return action; }
    }

    public static void main(String[] args) {
        checkSearchParity();
        checkMaxNTieBreaking();
        checkTwoPlayerCapture();
        checkMultiColourCapture();
        checkSuicideAndPassCycle();
        checkGoMcts();
        System.out.println("StrategyAndGoSelfCheck: 6 checks passed.");
    }

    private static void checkSearchParity() {
        TinyTwoPlayerGame game = new TinyTwoPlayerGame();
        TinyState start = new TinyState("root", 0);
        SearchAlgorithms.SearchResult<String> minimax = SearchAlgorithms.minimaxAlphaBeta(game, start, 2);
        SearchAlgorithms.SearchResult<String> maxN = SearchAlgorithms.maxN(game, start, 2);
        SearchAlgorithms.SearchResult<String> paranoid = SearchAlgorithms.paranoid(game, start, 2);
        require("A".equals(minimax.action()), "minimax chooses the higher guaranteed branch");
        require("A".equals(maxN.action()), "two-player Max^n agrees with minimax on a zero-sum tree");
        require("A".equals(paranoid.action()), "two-player paranoid agrees with minimax on a zero-sum tree");
        require(Math.abs(minimax.predictedUtilities().get(0) - 3.0) < 1e-9, "minimax value matches exact tree value");
        require(minimax.prunedBranches() > 0, "alpha-beta prunes at least one branch");
    }

    private static void checkMaxNTieBreaking() {
        TinyTwoPlayerGame game = new TinyTwoPlayerGame();
        SearchAlgorithms.SearchResult<String> first = SearchAlgorithms.maxN(game, new TinyState("root", 0), 2);
        SearchAlgorithms.SearchResult<String> second = SearchAlgorithms.maxN(game, new TinyState("root", 0), 2);
        require(first.action().equals(second.action()), "Max^n tie-breaking is deterministic");
    }

    private static void checkTwoPlayerCapture() {
        MultiplayerGo game = new MultiplayerGo(3, 2);
        int[] board = { 0, 1, 0, 1, 2, 0, 0, 1, 0 };
        GoState start = game.fromPosition(board, 0);
        GoState after = game.apply(start, GoAction.play(1, 2));
        require(after.stoneAt(1, 1) == MultiplayerGo.EMPTY, "surrounded opponent stone is captured");
        require(after.stoneAt(1, 2) == 1, "capturing stone remains on board");
        require(start.stoneAt(1, 1) == 2, "apply returns a new state and leaves input unchanged");
    }

    private static void checkMultiColourCapture() {
        MultiplayerGo game = new MultiplayerGo(3, 4);
        int[] board = { 0, 1, 0, 3, 2, 0, 0, 4, 0 };
        GoState start = game.fromPosition(board, 0);
        GoState after = game.apply(start, GoAction.play(1, 2));
        require(after.stoneAt(1, 1) == MultiplayerGo.EMPTY,
                "multi-colour enclosure removes the target group when its last liberty is filled");
        require(after.stoneAt(1, 2) == 1, "fourth player's capturing stone remains");
    }

    private static void checkSuicideAndPassCycle() {
        MultiplayerGo twoPlayer = new MultiplayerGo(3, 2);
        int[] cross = { 0, 2, 0, 2, 0, 2, 0, 2, 0 };
        GoState surrounded = twoPlayer.fromPosition(cross, 0);
        boolean rejected = false;
        try {
            twoPlayer.apply(surrounded, GoAction.play(1, 1));
        } catch (IllegalArgumentException expected) {
            rejected = expected.getMessage().contains("Suicide");
        }
        require(rejected, "suicide is explicitly rejected");

        MultiplayerGo threePlayer = new MultiplayerGo(3, 3);
        GoState state = threePlayer.createInitialState();
        state = threePlayer.apply(state, GoAction.passTurn());
        state = threePlayer.apply(state, GoAction.passTurn());
        require(!threePlayer.isTerminal(state), "two passes do not end a three-player round");
        state = threePlayer.apply(state, GoAction.passTurn());
        require(threePlayer.isTerminal(state), "one full pass cycle ends a multiplayer round");
    }

    private static void checkGoMcts() {
        MultiplayerGo game = new MultiplayerGo(3, 3);
        GoState state = game.createInitialState();
        SearchAlgorithms.SearchResult<GoAction> result = SearchAlgorithms.monteCarloTreeSearch(
                game, state, 40, 30, 1.2, 42L);
        require(result.action() != null, "MCTS returns a root action");
        require(game.legalActions(state).contains(result.action()), "MCTS action belongs to legal action set");
        require(result.iterations() == 40, "MCTS uses requested iteration budget");
        require(result.predictedUtilities().size() == 3, "MCTS preserves the multiplayer utility vector");
        DecisionTrace trace = DecisionTrace.capture(
                "test-run", "turn-0", Instant.parse("2026-12-27T18:00:00Z"),
                "multiplayer-go", "rules-v0.1", 0, 42L, 2, game, state, result);
        require(trace.legalActionKeys().contains(trace.selectedActionKey()),
                "decision trace preserves the legal action set and selected action");
        require(trace.stateKeyBefore().equals(game.stateKey(state)),
                "decision trace pins the exact pre-move state key");
        require(trace.searchStats().nodesVisited() > 0,
                "decision trace exposes rollout/search counters; node count remains available");
    }

    private static void require(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
}