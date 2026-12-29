package matrixgame.learning.quest;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

/** Dependency-free deterministic checks for the generic condition engine and Sudoku adapter. */
public final class ConditionQuestSelfTest {
    private static int checks;
    private ConditionQuestSelfTest() { }

    public static void main(String[] args) throws Exception {
        testConditionTree();
        testRisingEdgeAndCap();
        testCountIncrease();
        testUndoAndClock();
        testTimedExpiry();
        testSudokuScoringAndFundamentalViolations();
        testPhysicsConservationPreset();
        testLocalHighScorePersistence();
        System.out.println("ConditionQuestSelfTest: PASS — " + checks + " assertions across 8 test groups.");
    }

    private static void testConditionTree() {
        GameSnapshot state = snapshot(0, 0, Map.of("a", true, "score", 7, "mode", "training"));
        Condition condition = Condition.all(Condition.eq("a", true),
                Condition.any(Condition.gte("score", 7), Condition.eq("mode", "ranked")),
                Condition.not(Condition.eq("mode", "paused")));
        check(condition.matches(state), "Nested ALL/ANY/NOT expression should match");
        check(!Condition.gt("score", 7).matches(state), "Strict greater-than should not match equality");
        check(Condition.gte("score", 7).matches(state), "Greater-than-or-equal should match equality");
        check(Condition.not(Condition.exists("missing")).matches(state), "Missing fact should be detectable");
    }

    private static void testRisingEdgeAndCap() {
        ConditionRule rule = ConditionRule.edge("milestone", "Milestone reached", Condition.eq("done", true),
                10, 1, ConditionRule.Severity.MAJOR, false);
        ConditionQuestEngine engine = new ConditionQuestEngine(List.of(rule), snapshot(0, 0, Map.of("done", false)));
        check(engine.apply(snapshot(1, 100, Map.of("done", true))).score() == 10, "First false->true edge should award points");
        check(engine.apply(snapshot(2, 200, Map.of("done", true))).score() == 10, "Stable true state must not farm points");
        engine.apply(snapshot(3, 300, Map.of("done", false)));
        check(engine.apply(snapshot(4, 400, Map.of("done", true))).score() == 10, "Session cap must prevent re-awarding a milestone");
        check(engine.activationCounts().get("milestone") == 1, "Activation cap should be exactly one");
    }

    private static void testCountIncrease() {
        ConditionRule rule = ConditionRule.countIncrease("per-item", "Per item", Condition.gte("items", 1),
                "items", 2, 3, ConditionRule.Severity.INFO, false);
        ConditionQuestEngine engine = new ConditionQuestEngine(List.of(rule), snapshot(0, 0, Map.of("items", 0)));
        check(engine.apply(snapshot(1, 10, Map.of("items", 2))).score() == 4, "Counter increase by two should award twice");
        check(engine.apply(snapshot(2, 20, Map.of("items", 5))).score() == 6, "Activation cap should limit total triggers to three");
        check(engine.apply(snapshot(3, 30, Map.of("items", 8))).score() == 6, "Counter cap should stop excess triggers");
    }

    private static void testUndoAndClock() {
        ConditionRule rule = ConditionRule.edge("done", "Completed", Condition.eq("done", true),
                7, 1, ConditionRule.Severity.INFO, false);
        ConditionQuestEngine engine = new ConditionQuestEngine(List.of(rule), snapshot(0, 0, Map.of("done", false)));
        engine.apply(snapshot(1, 100, Map.of("done", true)));
        engine.advanceTime(900);
        check(engine.undoLast(), "Undo should restore previous action");
        check(engine.score() == 0 && engine.ledger().isEmpty(), "Undo should restore score and ledger exactly");
        check(engine.currentSnapshot().elapsedMillis() == 900, "Undo must not rewind the clock");
        engine.apply(snapshot(2, 900, Map.of("done", true)));
        check(engine.score() == 7, "A new branch after undo should score deterministically");
    }

    private static void testTimedExpiry() {
        TimedConditionQuestSession session = new TimedConditionQuestSession(List.of(),
                snapshot(0, 0, Map.of()), 1_000);
        session.advanceClock(999);
        check(session.status() == TimedConditionQuestSession.Status.RUNNING, "Session should remain active before deadline");
        session.advanceClock(1_000);
        check(session.status() == TimedConditionQuestSession.Status.TIME_UP, "Session should finish at deadline");
        check(!session.apply(snapshot(1, 1_000, Map.of("action", true))), "Actions after deadline must be rejected");
        check(session.remainingMillis() == 0, "Remaining time should be zero at deadline");
    }

    private static void testSudokuScoringAndFundamentalViolations() {
        int[][] solution = {
                {5,3,4,6,7,8,9,1,2}, {6,7,2,1,9,5,3,4,8}, {1,9,8,3,4,2,5,6,7},
                {8,5,9,7,6,1,4,2,3}, {4,2,6,8,5,3,7,9,1}, {7,1,3,9,2,4,8,5,6},
                {9,6,1,5,3,7,2,8,4}, {2,8,7,4,1,9,6,3,5}, {3,4,5,2,8,6,1,7,9}
        };
        int[][] almostSolved = copy(solution);
        almostSolved[0][0] = 0;
        SudokuBoard oneCell = new SudokuBoard(almostSolved, solution);
        TimedConditionQuestSession perfect = new TimedConditionQuestSession(
                SudokuConditionQuestAdapter.createRules(almostSolved),
                SudokuConditionQuestAdapter.snapshot(oneCell, 0, 0), 30_000);
        oneCell.setCell(0, 0, 5);
        perfect.apply(SudokuConditionQuestAdapter.snapshot(oneCell, 1, 10));
        check(perfect.score() == 44, "Correct cell + row + column + box + full Sudoku should total 44 points");
        check(oneCell.isSolved(), "Adapter should recognize a complete correct Sudoku");

        int[][] puzzle = {
                {5,3,0,0,7,0,0,0,0}, {6,0,0,1,9,5,0,0,0}, {0,9,8,0,0,0,0,6,0},
                {8,0,0,0,6,0,0,0,3}, {4,0,0,8,0,3,0,0,1}, {7,0,0,0,2,0,0,0,6},
                {0,6,0,0,0,0,2,8,0}, {0,0,0,4,1,9,0,0,5}, {0,0,0,0,8,0,0,7,9}
        };
        SudokuBoard board = new SudokuBoard(puzzle, solution);
        TimedConditionQuestSession scored = new TimedConditionQuestSession(
                SudokuConditionQuestAdapter.createRules(puzzle),
                SudokuConditionQuestAdapter.snapshot(board, 0, 0), 60_000);
        board.setCell(0, 2, 4);
        scored.apply(SudokuConditionQuestAdapter.snapshot(board, 1, 100));
        check(scored.score() == 1, "A correct individual entry should award one point");
        board.setCell(0, 3, 5);
        scored.apply(SudokuConditionQuestAdapter.snapshot(board, 2, 200));
        check(scored.score() == -8, "Wrong entry (-2), row duplicate (-3) and box duplicate (-4) should be added to prior +1");
        check(scored.ledger().stream().anyMatch(ConditionQuestEngine.ScoreEvent::fundamental),
                "Sudoku duplicate rules should be marked as fundamental constraints");
        check(scored.ledger().stream().anyMatch(event -> event.pointsDelta() == -3),
                "A row duplicate should generate a weighted penalty");
    }

    private static void testPhysicsConservationPreset() {
        List<ConditionRule> rules = ConditionRulePresets.physicsConservation(1.0e-8, 1.0e-7);
        ConditionQuestEngine engine = new ConditionQuestEngine(rules,
                snapshot(0, 0, Map.of("physics.massResidualAbs", 0.0, "physics.energyResidualAbs", 0.0)));
        engine.apply(snapshot(1, 10, Map.of("physics.massResidualAbs", 1.0e-5, "physics.energyResidualAbs", 2.0e-7)));
        check(engine.score() == -90, "Mass and energy residual violations should incur separate critical penalties");
        check(engine.ledger().stream().allMatch(ConditionQuestEngine.ScoreEvent::fundamental),
                "Conservation violations must be explicitly flagged fundamental");
    }

    private static void testLocalHighScorePersistence() throws Exception {
        Path directory = Files.createTempDirectory("condition-quest-test");
        Path file = directory.resolve("scores.jsonl");
        HighScoreStore.append(file, "Test Player", "test-game", 42, 12_345);
        String contents = Files.readString(file);
        check(contents.contains("\"score\":42") && contents.contains("Test Player"),
                "Highscore must be appended locally as JSONL");
        check(Files.readAllLines(file).size() == 1, "One save should append one JSONL record");
        Files.deleteIfExists(file);
        Files.deleteIfExists(directory);
    }

    private static GameSnapshot snapshot(long turn, long elapsed, Map<String, Object> facts) {
        return new GameSnapshot(turn, elapsed, facts);
    }
    private static int[][] copy(int[][] source) {
        int[][] result = new int[source.length][];
        for (int i = 0; i < source.length; i++) result[i] = source[i].clone();
        return result;
    }
    private static void check(boolean condition, String message) {
        checks++;
        if (!condition) throw new AssertionError(message);
    }
}
