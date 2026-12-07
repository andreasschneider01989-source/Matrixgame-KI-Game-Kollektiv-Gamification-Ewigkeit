package matrixgame.boulderdash;

import java.util.List;
import java.util.Map;

/** Dependency-free headless tests for the agent, search and configurable neural graph. */
public final class BoulderDashAgentSelfTest {
    private BoulderDashAgentSelfTest() { }

    public static void main(String[] args) {
        testImmutableObservationAndActionMask();
        testBfsSolvesAndReplaysAuthoritativeLevel();
        testBfsDistinguishesNoSolutionFromSearchLimit();
        testMctsIsDeterministicAndReadOnly();
        testNeuralGraphCanBeRewiredAndReweighted();
        testNeuralGraphRejectsCyclesAndInvalidWeights();
        testStaleProposalIsRejected();
        System.out.println("BoulderDash agent self-tests: 7 passed.");
    }

    private static MatrixgameBoulderDash.GameModel emptyModel() {
        return new MatrixgameBoulderDash.GameModel(
                new MatrixgameBoulderDash.GameConfig(12, 10, 7L, 0.0, 0, 0, 0, 130, false));
    }

    private static LevelDefinition oneGemCorridor() {
        return new LevelDefinition(1, 10, 8, 42L, 1, List.of(
                "##########",
                "#P.G....E#",
                "#........#",
                "#........#",
                "#........#",
                "#........#",
                "#........#",
                "##########"));
    }

    private static void testImmutableObservationAndActionMask() {
        MatrixgameBoulderDash.GameModel model = emptyModel();
        BoulderDashAgent.Observation observation = BoulderDashAgent.observe(model);
        check(observation.playerX() == 1 && observation.playerY() == 1, "spawn observation");
        check(!observation.isLegal(BoulderDashAgent.Action.UP), "border move must be masked");
        check(!observation.isLegal(BoulderDashAgent.Action.LEFT), "left border move must be masked");
        check(observation.isLegal(BoulderDashAgent.Action.RIGHT), "right move should be legal");
        check(observation.isLegal(BoulderDashAgent.Action.WAIT), "wait must be a legal turn");
        String before = observation.rows().get(1);
        model.performMove(1, 0);
        check(observation.rows().get(1).equals(before), "observation must be detached from live grid");
    }

    private static void testBfsSolvesAndReplaysAuthoritativeLevel() {
        MatrixgameBoulderDash.GameModel model = emptyModel();
        model.applyLevel(oneGemCorridor());
        String before = MatrixgameBoulderDash.exportWorldSnapshot(model);
        BoulderDashAgent.SolveResult result = BoulderDashAgent.solveBreadthFirst(model,
                new BoulderDashAgent.BfsConfig(10_000, 30));
        check(result.status() == BoulderDashAgent.SearchStatus.SOLVED, "BFS should solve one-gem corridor");
        check(!result.actions().isEmpty(), "solution must contain actions");
        check(MatrixgameBoulderDash.exportWorldSnapshot(model).equals(before), "search must not mutate live model");
        for (BoulderDashAgent.Action action : result.actions()) {
            BoulderDashAgent.ActionProposal proposal = new BoulderDashAgent.ActionProposal(
                    action, "test replay", 1.0, result.expandedStates(), 0, model.ticks);
            check(BoulderDashAgent.executeProposal(model, proposal), "every replay action must be accepted");
        }
        check(model.gameOver && model.map[(int) model.player.y][(int) model.player.x]
                == MatrixgameBoulderDash.Tile.EXIT, "replayed solution must reach the exit");
        check(model.gemsCollected == 1, "replay must collect the required gem");
    }

    private static void testBfsDistinguishesNoSolutionFromSearchLimit() {
        MatrixgameBoulderDash.GameModel trapped = emptyModel();
        trapped.player.x = 4;
        trapped.player.y = 4;
        trapped.map[4][4] = MatrixgameBoulderDash.Tile.EMPTY;
        trapped.map[3][4] = MatrixgameBoulderDash.Tile.ROCK;
        trapped.map[5][4] = MatrixgameBoulderDash.Tile.ROCK;
        trapped.map[4][3] = MatrixgameBoulderDash.Tile.ROCK;
        trapped.map[4][5] = MatrixgameBoulderDash.Tile.ROCK;
        trapped.map[4][2] = MatrixgameBoulderDash.Tile.ROCK;
        trapped.map[4][6] = MatrixgameBoulderDash.Tile.ROCK;
        trapped.rebuildEntities();
        BoulderDashAgent.SolveResult noSolution = BoulderDashAgent.solveBreadthFirst(trapped,
                new BoulderDashAgent.BfsConfig(2_000, 20));
        check(noSolution.status() == BoulderDashAgent.SearchStatus.NO_SOLUTION,
                "trapped state must be reported as no solution after graph exhaustion");

        MatrixgameBoulderDash.GameModel solvable = emptyModel();
        solvable.applyLevel(oneGemCorridor());
        BoulderDashAgent.SolveResult limited = BoulderDashAgent.solveBreadthFirst(solvable,
                new BoulderDashAgent.BfsConfig(1, 1));
        check(limited.status() == BoulderDashAgent.SearchStatus.LIMIT_REACHED,
                "bounded search must not claim unsolvability");
    }

    private static void testMctsIsDeterministicAndReadOnly() {
        MatrixgameBoulderDash.GameModel model = emptyModel();
        model.applyLevel(oneGemCorridor());
        String before = MatrixgameBoulderDash.exportWorldSnapshot(model);
        BoulderDashAgent.MctsConfig config = new BoulderDashAgent.MctsConfig(160, 12, 12345L, Math.sqrt(2.0));
        BoulderDashAgent.ActionProposal first = BoulderDashAgent.searchMonteCarlo(model, config);
        BoulderDashAgent.ActionProposal second = BoulderDashAgent.searchMonteCarlo(model, config);
        check(first.action() == second.action(), "same seed and config must yield the same action");
        check(first.score() == second.score(), "same seed and config must yield the same reward estimate");
        check(BoulderDashAgent.observe(model).isLegal(first.action()), "MCTS must propose a legal root action");
        check(MatrixgameBoulderDash.exportWorldSnapshot(model).equals(before), "MCTS must not mutate live model");
        check(first.rollouts() == config.iterations(), "one rollout is required per iteration");
    }

    private static void testNeuralGraphCanBeRewiredAndReweighted() {
        BoulderDashNeuralPolicy.Builder builder = BoulderDashNeuralPolicy.standardBuilder();
        builder.addHidden("hidden_right", BoulderDashNeuralPolicy.Activation.TANH, 0.0)
                .connect("in_legal_right", "hidden_right", 2.0)
                .connect("hidden_right", "out_right", 1.0);
        BoulderDashNeuralPolicy towardRight = builder.build();
        BoulderDashAgent.Observation observation = BoulderDashAgent.observe(emptyModel());
        BoulderDashAgent.ActionProposal right = towardRight.propose(observation);
        check(right.action() == BoulderDashAgent.Action.RIGHT, "positive right path should choose RIGHT");

        builder.setWeight("in_legal_right", "hidden_right", -2.0)
                .setBias("out_down", 0.1)
                .removeHidden("hidden_right")
                .connect("in_legal_down", "out_down", 1.5);
        BoulderDashNeuralPolicy towardDown = builder.build();
        BoulderDashAgent.ActionProposal down = towardDown.propose(observation);
        check(down.action() == BoulderDashAgent.Action.DOWN, "rewiring should change the preferred legal action");
        Map<BoulderDashAgent.Action, Double> scores = towardDown.scoreActions(observation);
        check(Double.isFinite(scores.get(BoulderDashAgent.Action.DOWN)), "network scores must be finite");
    }

    private static void testNeuralGraphRejectsCyclesAndInvalidWeights() {
        BoulderDashNeuralPolicy.Builder cyclic = BoulderDashNeuralPolicy.standardBuilder()
                .addHidden("h1", BoulderDashNeuralPolicy.Activation.TANH, 0.0)
                .addHidden("h2", BoulderDashNeuralPolicy.Activation.TANH, 0.0)
                .connect("h1", "h2", 1.0)
                .connect("h2", "h1", 1.0);
        boolean cycleRejected = false;
        try { cyclic.build(); } catch (IllegalArgumentException expected) { cycleRejected = true; }
        check(cycleRejected, "cyclic network must be rejected");
        boolean nanRejected = false;
        try { BoulderDashNeuralPolicy.standardBuilder().connect("in_energy", "out_wait", Double.NaN); }
        catch (IllegalArgumentException expected) { nanRejected = true; }
        check(nanRejected, "non-finite weight must be rejected");
    }

    private static void testStaleProposalIsRejected() {
        MatrixgameBoulderDash.GameModel model = emptyModel();
        BoulderDashAgent.ActionProposal proposal = new BoulderDashAgent.ActionProposal(
                BoulderDashAgent.Action.RIGHT, "stale test", 0.5, 1, 0, model.ticks);
        check(model.performMove(0, 1), "fixture move should advance the source tick");
        check(!BoulderDashAgent.executeProposal(model, proposal), "proposal from an old tick must be rejected");
    }

    private static void check(boolean value, String label) {
        if (!value) throw new AssertionError(label);
    }
}