package matrixgame.gridtactics;

import matrixgame.strategy.SearchAlgorithms;

import java.util.List;

/** Dependency-free deterministic checks for Grid Tactics v0.1. */
public final class GridTacticsSelfCheck {
    private static int passed;
    private GridTacticsSelfCheck() { }

    private static void check(boolean condition, String label) {
        if (!condition) throw new AssertionError("FAILED: " + label);
        passed++;
        System.out.println("PASS " + passed + " — " + label);
    }

    private static GridTacticsGame.UnitSpec king() {
        return new GridTacticsGame.UnitSpec("König", 10, 4, 1, 1, true);
    }
    private static GridTacticsGame.UnitSpec soldier() {
        return new GridTacticsGame.UnitSpec("Infanterie", 8, 3, 2, 1, false);
    }

    public static void main(String[] args) {
        GridTacticsGame game = new GridTacticsGame();
        GridTacticsGame.BoardRules rules = new GridTacticsGame.BoardRules(
                8, 8, GridTacticsGame.DistanceMetric.MANHATTAN, false);
        GridTacticsGame.State start = game.newGame(rules);
        check(start.units().size() == 8 && start.hasKing(0) && start.hasKing(1), "Demo has two kings and eight units");
        check(start.currentPlayer() == 0 && !game.isTerminal(start), "Blue starts and the game is live");

        List<GridTacticsGame.Action> firstMoves = game.legalActions(start);
        GridTacticsGame.Action move = firstMoves.stream()
                .filter(a -> a.type() == GridTacticsGame.ActionType.MOVE).findFirst().orElseThrow();
        GridTacticsGame.State afterMove = game.apply(start, move);
        check(afterMove.currentPlayer() == 1 && afterMove.activeUnitId() == null && afterMove.ply() == 1, "A completed single-unit activation hands the turn to the opponent");
        check(!game.stateKey(start).equals(game.stateKey(afterMove)), "Applying an action creates a new immutable state");
        check(!start.unit(move.unitId()).position().equals(afterMove.unit(move.unitId()).position()),
                "Original state remains unchanged after transition");

        GridTacticsGame.State duel = game.emptyState(rules);
        duel = game.addUnit(duel, 0, new GridTacticsGame.Position(0, 0), king());
        duel = game.addUnit(duel, 1, new GridTacticsGame.Position(7, 7), king());
        duel = game.addUnit(duel, 0, new GridTacticsGame.Position(2, 2),
                new GridTacticsGame.UnitSpec("Fernkämpfer", 6, 3, 1, 3, false));
        duel = game.addUnit(duel, 1, new GridTacticsGame.Position(4, 2), soldier());
        String attacker = duel.units().stream().filter(u -> u.team() == 0 && !u.spec().king()).findFirst().orElseThrow().id();
        String target = duel.units().stream().filter(u -> u.team() == 1 && !u.spec().king()).findFirst().orElseThrow().id();
        GridTacticsGame.Action attack = game.legalActions(duel).stream()
                .filter(a -> a.type() == GridTacticsGame.ActionType.ATTACK && a.unitId().equals(attacker)
                        && a.targetUnitId().equals(target)).findFirst().orElseThrow();
        GridTacticsGame.State afterAttack = game.apply(duel, attack);
        check(afterAttack.unit(target).health() == 5, "Attack applies configured damage to target health");
        check(duel.unit(target).health() == 8, "Attack does not mutate prior state");

        GridTacticsGame.State capture = game.emptyState(rules);
        capture = game.addUnit(capture, 0, new GridTacticsGame.Position(0, 0), king());
        capture = game.addUnit(capture, 1, new GridTacticsGame.Position(2, 0),
                new GridTacticsGame.UnitSpec("König", 3, 4, 1, 1, true));
        capture = game.addUnit(capture, 0, new GridTacticsGame.Position(1, 0),
                new GridTacticsGame.UnitSpec("Wächter", 5, 5, 1, 1, false));
        GridTacticsGame.Action kingHit = game.legalActions(capture).stream()
                .filter(a -> a.type() == GridTacticsGame.ActionType.ATTACK && a.targetUnitId().equals("U002"))
                .findFirst().orElseThrow();
        GridTacticsGame.State won = game.apply(capture, kingHit);
        check(game.isTerminal(won) && game.winner(won) == 0, "Defeating the enemy king ends the game");
        check(game.utilityVector(won)[0] > game.utilityVector(won)[1], "Terminal utility rewards the winner");

        GridTacticsGame.State blocked = game.emptyState(rules);
        blocked = game.addUnit(blocked, 0, new GridTacticsGame.Position(1, 1), king());
        blocked = game.addUnit(blocked, 1, new GridTacticsGame.Position(7, 7), king());
        blocked = game.addUnit(blocked, 0, new GridTacticsGame.Position(1, 2),
                new GridTacticsGame.UnitSpec("Späher", 5, 2, 3, 1, false));
        blocked = game.toggleBlocked(blocked, new GridTacticsGame.Position(2, 1));
        blocked = game.toggleBlocked(blocked, new GridTacticsGame.Position(2, 2));
        blocked = game.toggleBlocked(blocked, new GridTacticsGame.Position(0, 1));
        blocked = game.toggleBlocked(blocked, new GridTacticsGame.Position(1, 0));
        check(!game.legalActions(blocked).stream().anyMatch(a -> a.type() == GridTacticsGame.ActionType.MOVE
                && a.unitId().equals("U003") && a.destination().equals(new GridTacticsGame.Position(3, 1))),
                "Movement cannot pass through blocked cells");

        GridTacticsGame.BoardRules diagonalRules = new GridTacticsGame.BoardRules(
                8, 8, GridTacticsGame.DistanceMetric.CHEBYSHEV, false);
        GridTacticsGame.State diagonal = game.emptyState(diagonalRules);
        diagonal = game.addUnit(diagonal, 0, new GridTacticsGame.Position(1, 1), king());
        diagonal = game.addUnit(diagonal, 1, new GridTacticsGame.Position(7, 7), king());
        GridTacticsGame.UnitSpec shortArcher = new GridTacticsGame.UnitSpec("Bogen", 4, 2, 0, 2, false);
        diagonal = game.addUnit(diagonal, 0, new GridTacticsGame.Position(2, 2), shortArcher);
        diagonal = game.addUnit(diagonal, 1, new GridTacticsGame.Position(4, 4), soldier());
        check(game.legalActions(diagonal).stream().anyMatch(a -> a.type() == GridTacticsGame.ActionType.ATTACK
                && a.unitId().equals("U003") && a.targetUnitId().equals("U004")),
                "Chebyshev distance enables diagonal range");

        GridTacticsGame.State editable = game.emptyState(rules);
        editable = game.addUnit(editable, 0, new GridTacticsGame.Position(0, 0), king());
        editable = game.addUnit(editable, 1, new GridTacticsGame.Position(7, 7), king());
        editable = game.addUnit(editable, 0, new GridTacticsGame.Position(2, 2), soldier());
        editable = game.updateUnitSpec(editable, "U003", new GridTacticsGame.UnitSpec("Veteran", 20, 7, 3, 2, false));
        check(editable.unit("U003").spec().damage() == 7 && editable.unit("U003").health() == 8,
                "Unit profile can be edited without healing existing damage");

        SearchAlgorithms.SearchResult<GridTacticsGame.Action> search =
                SearchAlgorithms.minimaxAlphaBeta(game, start, 2);
        check(search.action() != null && game.legalActions(start).contains(search.action()),
                "Minimax/alpha-beta returns a legal action for the grid game");
        check(search.nodesVisited() >= 1 && search.leafEvaluations() >= 1,
                "Decision search reports measurable search statistics");

        GridTacticsGame.BoardRules losRules = new GridTacticsGame.BoardRules(
                8, 8, GridTacticsGame.DistanceMetric.MANHATTAN, true);
        GridTacticsGame.State los = game.emptyState(losRules);
        los = game.addUnit(los, 0, new GridTacticsGame.Position(0, 0), king());
        los = game.addUnit(los, 1, new GridTacticsGame.Position(7, 7), king());
        los = game.addUnit(los, 0, new GridTacticsGame.Position(1, 2),
                new GridTacticsGame.UnitSpec("Bogen", 5, 2, 0, 4, false));
        los = game.addUnit(los, 1, new GridTacticsGame.Position(4, 2), soldier());
        los = game.toggleBlocked(los, new GridTacticsGame.Position(2, 2));
        check(los.blocked().contains(new GridTacticsGame.Position(2, 2))
                && game.legalActions(los).stream().noneMatch(a -> a.type() == GridTacticsGame.ActionType.ATTACK
                && a.unitId().equals("U003") && a.targetUnitId().equals("U004")),
                "Optional line-of-sight rule respects blocking terrain");

        GridTacticsGame.State immobilized = game.emptyState(rules);
        GridTacticsGame.UnitSpec immobileKing = new GridTacticsGame.UnitSpec("König", 10, 0, 0, 0, true);
        immobilized = game.addUnit(immobilized, 0, new GridTacticsGame.Position(0, 0), immobileKing);
        immobilized = game.addUnit(immobilized, 1, new GridTacticsGame.Position(7, 7), immobileKing);
        List<GridTacticsGame.Action> passOnly = game.legalActions(immobilized);
        GridTacticsGame.State afterPass = game.apply(immobilized, passOnly.get(0));
        check(passOnly.size() == 1 && passOnly.get(0).type() == GridTacticsGame.ActionType.PASS
                && afterPass.currentPlayer() == 1, "A team with no legal action may pass and hand over the turn");

        System.out.println("GridTacticsSelfCheck: " + passed + "/" + passed + " checks passed.");
    }
}
