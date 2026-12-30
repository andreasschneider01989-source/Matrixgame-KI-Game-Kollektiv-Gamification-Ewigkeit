package matrixgame.gridtactics;

import java.util.List;

/** Focused regression tests for per-unit action economy, timed search and AI comparisons. */
public final class GridTacticsAdvancedSelfCheck {
    private static int passed;
    private GridTacticsAdvancedSelfCheck() { }

    public static void main(String[] args) {
        checkCombinedMoveAndAttack();
        checkSingleActionBudget();
        checkTurnEndResetsUsage();
        checkIterativeSearchProfiles();
        checkSideSwappedTournament();
        checkRoundRobinLeague();
        System.out.println("GridTacticsAdvancedSelfCheck: " + passed + "/" + passed + " checks passed.");
    }

    private static void checkCombinedMoveAndAttack() {
        GridTacticsGame game = new GridTacticsGame();
        GridTacticsGame.BoardRules rules = rules();
        GridTacticsGame.State state = game.emptyState(rules);
        state = game.addUnit(state, 0, new GridTacticsGame.Position(0, 0), immobileKing());
        state = game.addUnit(state, 1, new GridTacticsGame.Position(7, 7), immobileKing());
        GridTacticsGame.UnitSpec skirmisher = new GridTacticsGame.UnitSpec(
                "Skirmisher", 10, 4, 1, 1, false, GridTacticsGame.ActionEconomy.MOVE_AND_ATTACK);
        state = game.addUnit(state, 0, new GridTacticsGame.Position(2, 2), skirmisher);
        state = game.addUnit(state, 1, new GridTacticsGame.Position(4, 2),
                new GridTacticsGame.UnitSpec("Dummy", 8, 0, 0, 0, false));
        state = game.addUnit(state, 0, new GridTacticsGame.Position(1, 4),
                new GridTacticsGame.UnitSpec("Support", 7, 2, 1, 1, false));

        GridTacticsGame.Action move = game.legalActions(state).stream()
                .filter(a -> a.type() == GridTacticsGame.ActionType.MOVE
                        && a.unitId().equals("U003")
                        && a.destination().equals(new GridTacticsGame.Position(3, 2)))
                .findFirst().orElseThrow();
        state = game.apply(state, move);
        check(state.currentPlayer() == 0 && "U003".equals(state.activeUnitId()),
                "Flexible move keeps the same unit active for its second action");
        check(game.legalActions(state).stream().noneMatch(a -> "U005".equals(a.unitId())),
                "Other friendly units cannot act during the active unit's turn");
        check(state.usage("U003").moved() && state.usage("U003").canAttack(skirmisher.actionEconomy()),
                "Flexible unit spends movement but retains its attack");

        GridTacticsGame.Action attack = game.legalActions(state).stream()
                .filter(a -> a.type() == GridTacticsGame.ActionType.ATTACK
                        && a.unitId().equals("U003") && a.targetUnitId().equals("U004"))
                .findFirst().orElseThrow();
        state = game.apply(state, attack);
        check(state.unit("U004").health() == 4, "Flexible unit may attack after moving in the same team turn");
        check(state.currentPlayer() == 1 && state.activeUnitId() == null
                        && state.usage("U003").equals(GridTacticsGame.ActionUsage.unused()),
                "Completing both actions automatically ends the unit activation and resets usage");
        check(game.legalActions(state).stream().noneMatch(a -> a.unitId() != null && a.unitId().equals("U003")),
                "A flexible unit cannot move or attack twice in one team turn");
    }

    private static void checkSingleActionBudget() {
        GridTacticsGame game = new GridTacticsGame();
        GridTacticsGame.State state = game.emptyState(rules());
        state = game.addUnit(state, 0, new GridTacticsGame.Position(0, 0), immobileKing());
        state = game.addUnit(state, 1, new GridTacticsGame.Position(7, 7), immobileKing());
        state = game.addUnit(state, 0, new GridTacticsGame.Position(2, 2),
                new GridTacticsGame.UnitSpec("Soldier", 8, 3, 1, 1, false));
        state = game.addUnit(state, 1, new GridTacticsGame.Position(4, 2),
                new GridTacticsGame.UnitSpec("Dummy", 8, 0, 0, 0, false));
        GridTacticsGame.Action move = game.legalActions(state).stream()
                .filter(a -> a.type() == GridTacticsGame.ActionType.MOVE && a.unitId().equals("U003"))
                .findFirst().orElseThrow();
        state = game.apply(state, move);
        check(state.currentPlayer() == 1 && state.usage("U003").equals(GridTacticsGame.ActionUsage.unused()),
                "Single-action activation ends immediately and hands the turn to the opponent");
        check(game.legalActions(state).stream().noneMatch(a -> "U003".equals(a.unitId())),
                "Single-action unit cannot take another action before its next activation");
    }

    private static void checkTurnEndResetsUsage() {
        GridTacticsGame game = new GridTacticsGame();
        GridTacticsGame.State state = game.emptyState(rules());
        state = game.addUnit(state, 0, new GridTacticsGame.Position(0, 0), immobileKing());
        state = game.addUnit(state, 1, new GridTacticsGame.Position(7, 7), immobileKing());
        state = game.addUnit(state, 0, new GridTacticsGame.Position(2, 2),
                new GridTacticsGame.UnitSpec("Runner", 8, 2, 1, 1, false,
                        GridTacticsGame.ActionEconomy.MOVE_AND_ATTACK));
        state = game.addUnit(state, 1, new GridTacticsGame.Position(4, 2),
                new GridTacticsGame.UnitSpec("Target", 8, 0, 0, 0, false));
        GridTacticsGame.Action move = game.legalActions(state).stream()
                .filter(a -> a.type() == GridTacticsGame.ActionType.MOVE && a.unitId().equals("U003")
                        && a.destination().equals(new GridTacticsGame.Position(3, 2)))
                .findFirst().orElseThrow();
        state = game.apply(state, move);
        GridTacticsGame.Action end = game.legalActions(state).stream()
                .filter(a -> a.type() == GridTacticsGame.ActionType.END_TURN
                        || a.type() == GridTacticsGame.ActionType.PASS).findFirst().orElseThrow();
        state = game.apply(state, end);
        check(state.currentPlayer() == 1, "Explicit activation end hands control to the opposing team");
        check(state.usage("U003").equals(GridTacticsGame.ActionUsage.unused()),
                "The next team's activation begins with a fresh action budget");
    }

    private static void checkIterativeSearchProfiles() {
        GridTacticsGame game = new GridTacticsGame();
        GridTacticsGame.State state = game.newGame(rules());
        for (GridTacticsSearch.EvaluationProfile profile : GridTacticsSearch.EvaluationProfile.values()) {
            GridTacticsSearch.SearchResult result = GridTacticsSearch.search(game, state, 2, 500, profile);
            check(result.action() != null && game.legalActions(state).contains(result.action()),
                    profile + " search returns a legal action");
            check(result.completedDepth() >= 1 && result.nodesVisited() > 0,
                    profile + " search reports completed depth and node counts");
            check(result.rootActionCount() == game.legalActions(state).size(),
                    profile + " search reports the actual root branching factor");
            check(result.elapsedNanos() > 0 && Double.isFinite(result.nodesPerSecond())
                            && result.nodesPerSecond() > 0,
                    profile + " search reports measurable elapsed time and throughput");
            check(result.stopReason(2).equals("DEPTH_LIMIT") || result.stopReason(2).equals("TIME_BUDGET"),
                    profile + " search explains whether depth or time ended the search");
            check(result.heuristicTendency() >= 0.0 && result.heuristicTendency() <= 100.0,
                    profile + " heuristic tendency remains inside its display scale");
        }
    }

    private static void checkSideSwappedTournament() {
        GridTacticsGame game = new GridTacticsGame();
        GridTacticsTournament.PairResult result = GridTacticsTournament.comparePair(
                game, game.newGame(rules()),
                GridTacticsSearch.EvaluationProfile.MATERIAL,
                GridTacticsSearch.EvaluationProfile.BALANCED,
                1, 10, 4);
        check(result.matches() == 2 && result.profileAWins() + result.profileBWins() + result.draws() == 2,
                "Evaluator comparison runs two matches with swapped team assignments");
        check(result.totalNodesVisited() > 0, "Tournament aggregates search effort across matches");
    }

    private static void checkRoundRobinLeague() {
        GridTacticsGame game = new GridTacticsGame();
        GridTacticsTournament.LeagueResult result = GridTacticsTournament.roundRobin(
                game, rules(), 1, 1, 10, 2);
        check(result.seedCount() == 1 && result.standings().size() == 4,
                "Round-robin league covers all four evaluation profiles on one seed");
        check(result.games() == 12 && result.standings().stream().allMatch(s -> s.games() == 6),
                "Every profile plays each opponent with both team assignments");
        check(result.totalNodesVisited() > 0 && result.depth() == 1,
                "Round-robin report includes search effort and depth configuration");
    }

    private static GridTacticsGame.BoardRules rules() {
        return new GridTacticsGame.BoardRules(8, 8, GridTacticsGame.DistanceMetric.MANHATTAN, false);
    }
    private static GridTacticsGame.UnitSpec immobileKing() {
        return new GridTacticsGame.UnitSpec("King", 10, 0, 0, 0, true);
    }
    private static void check(boolean condition, String label) {
        if (!condition) throw new AssertionError("FAILED: " + label);
        passed++;
    }
}
