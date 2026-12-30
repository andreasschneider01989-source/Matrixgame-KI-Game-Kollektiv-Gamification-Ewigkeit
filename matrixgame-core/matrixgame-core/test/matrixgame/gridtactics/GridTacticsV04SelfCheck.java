package matrixgame.gridtactics;

import java.util.List;

/** v0.4 regression checks for handoff, repetition draws, unit identity and conservation. */
public final class GridTacticsV04SelfCheck {
    private static int passed;
    private GridTacticsV04SelfCheck() { }

    public static void main(String[] args) {
        checkHumanToAiHandoff();
        checkThreefoldRepetition();
        checkCustomUnitAppearance();
        checkConservationLedger();
        System.out.println("GridTacticsV04SelfCheck: " + passed + "/" + passed + " checks passed.");
    }

    private static void checkHumanToAiHandoff() {
        GridTacticsGame game = new GridTacticsGame();
        GridTacticsGame.State start = game.newGame(rules());
        GridTacticsGame.Action humanMove = game.legalActions(start).stream()
                .filter(a -> a.type() == GridTacticsGame.ActionType.MOVE)
                .findFirst().orElseThrow();
        GridTacticsGame.State afterHuman = game.apply(start, humanMove);
        check(afterHuman.currentPlayer() == 1 && afterHuman.activeUnitId() == null,
                "The default demo hands the turn to the other color after one human action");
        GridTacticsSearch.SearchResult ai = GridTacticsSearch.search(game, afterHuman, 1, 100,
                GridTacticsSearch.EvaluationProfile.BALANCED);
        check(ai.action() != null && game.legalActions(afterHuman).contains(ai.action()),
                "The next-side AI returns a legal response after a human move");
    }

    private static void checkThreefoldRepetition() {
        GridTacticsGame game = new GridTacticsGame();
        GridTacticsGame.State state = game.emptyState(rules());
        GridTacticsGame.UnitSpec immobileKing = new GridTacticsGame.UnitSpec("König", 10, 0, 0, 0, true);
        GridTacticsGame.UnitSpec runner = new GridTacticsGame.UnitSpec("Läufer", 8, 0, 1, 0, false);
        state = game.addUnit(state, 0, new GridTacticsGame.Position(0, 0), immobileKing);
        state = game.addUnit(state, 1, new GridTacticsGame.Position(5, 5), immobileKing);
        state = game.addUnit(state, 0, new GridTacticsGame.Position(2, 1), runner);
        state = game.addUnit(state, 1, new GridTacticsGame.Position(3, 4), runner);
        state = game.resetRepetitionHistory(state);

        for (int round = 0; round < 2; round++) {
            state = move(game, state, "U003", new GridTacticsGame.Position(2, 2));
            state = move(game, state, "U004", new GridTacticsGame.Position(3, 3));
            state = move(game, state, "U003", new GridTacticsGame.Position(2, 1));
            state = move(game, state, "U004", new GridTacticsGame.Position(3, 4));
            if (round == 0) check(!game.isTerminal(state), "The second occurrence is not yet a draw");
        }
        check(state.repetitionCount() == 3 && game.isTerminal(state) && game.winner(state) == -1,
                "The third occurrence of the same complete position is a draw");
        check(game.legalActions(state).isEmpty(), "A repetition draw has no further legal actions");
    }

    private static GridTacticsGame.State move(GridTacticsGame game, GridTacticsGame.State state,
                                               String unitId, GridTacticsGame.Position destination) {
        GridTacticsGame.Action action = game.legalActions(state).stream()
                .filter(a -> a.type() == GridTacticsGame.ActionType.MOVE
                        && unitId.equals(a.unitId()) && destination.equals(a.destination()))
                .findFirst().orElseThrow(() -> new AssertionError("Missing move for " + unitId + " to " + destination));
        return game.apply(state, action);
    }

    private static void checkCustomUnitAppearance() {
        GridTacticsGame.UnitSpec spec = new GridTacticsGame.UnitSpec("Alchemist", 9, 2, 1, 1,
                false, GridTacticsGame.ActionEconomy.SINGLE_ACTION, 'q', 0x2ECC71);
        check(spec.symbol() == 'Q' && spec.displayColorRgb() == 0x2ECC71,
                "A custom unit can store a freely chosen letter and individual display color");
    }

    private static void checkConservationLedger() {
        GridTacticsGame game = new GridTacticsGame();
        GridTacticsGame.State initial = game.emptyState(rules());
        GridTacticsGame.UnitSpec king = new GridTacticsGame.UnitSpec("König", 10, 0, 0, 0, true);
        initial = game.addUnit(initial, 0, new GridTacticsGame.Position(0, 0), king);
        initial = game.addUnit(initial, 1, new GridTacticsGame.Position(7, 7), king);
        initial = game.addUnit(initial, 0, new GridTacticsGame.Position(1, 0),
                new GridTacticsGame.UnitSpec("Brecher", 5, 6, 0, 2, false));
        initial = game.addUnit(initial, 1, new GridTacticsGame.Position(2, 0),
                new GridTacticsGame.UnitSpec("Ziel", 6, 0, 0, 0, false));
        initial = game.resetRepetitionHistory(initial);
        GridTacticsGame.Action capture = game.legalActions(initial).stream()
                .filter(a -> a.type() == GridTacticsGame.ActionType.ATTACK
                        && "U003".equals(a.unitId()) && "U004".equals(a.targetUnitId()))
                .findFirst().orElseThrow();
        GridTacticsGame.State after = game.apply(initial, capture);
        GridTacticsPhysics.ConservationReport report = GridTacticsPhysics.measure(initial, after);
        check(report.destroyedMassUnits() == 1 && report.livingMassUnits() == 3
                        && report.massConserved(),
                "Destroyed-unit mass is carried into the wreck reservoir");
        check(report.dissipatedEnergy() == 6.0 && report.energyConserved(),
                "Removed HP is booked as released energy without changing the total");
    }

    private static GridTacticsGame.BoardRules rules() {
        return new GridTacticsGame.BoardRules(8, 8, GridTacticsGame.DistanceMetric.MANHATTAN, false);
    }

    private static void check(boolean condition, String label) {
        if (!condition) throw new AssertionError("FAILED: " + label);
        passed++;
    }
}
