package matrixgame.gridtactics;

import java.util.List;

/** Deterministic tactical-objective checks for the progressive v0.2 campaign. */
public final class GridTacticsCampaignSelfCheck {
    private GridTacticsCampaignSelfCheck() { }

    public static void main(String[] args) {
        List<GridTacticsCampaign.Scenario> scenarios = GridTacticsCampaign.scenarios();
        require(scenarios.size() == 6, "v0.2 must expose six progressive levels");
        checkDirectStrike(find(scenarios, "GT-001"));
        checkMoveAttack(find(scenarios, "GT-002"));
        checkMoveAttack(find(scenarios, "GT-003"));
        checkFork(find(scenarios, "GT-004"));
        checkKingEscape(find(scenarios, "GT-005"));
        checkFocusFire(find(scenarios, "GT-006"));
        System.out.println("GridTacticsCampaignSelfCheck: 6/6 tactical objectives passed.");
    }

    private static GridTacticsCampaign.Scenario find(
            List<GridTacticsCampaign.Scenario> scenarios, String id) {
        return scenarios.stream().filter(s -> s.id().equals(id)).findFirst()
                .orElseThrow(() -> new AssertionError("Missing scenario " + id));
    }

    private static void checkDirectStrike(GridTacticsCampaign.Scenario scenario) {
        GridTacticsGame game = new GridTacticsGame();
        GridTacticsGame.State state = GridTacticsCampaign.createInitialState(scenario);
        GridTacticsGame.Unit redKing = king(state, 1);
        GridTacticsGame.Action strike = game.legalActions(state).stream()
                .filter(a -> a.type() == GridTacticsGame.ActionType.ATTACK)
                .filter(a -> redKing.id().equals(a.targetUnitId()))
                .findFirst().orElseThrow(() -> new AssertionError("GT-001 needs a legal immediate strike"));
        GridTacticsGame.State won = game.apply(state, strike);
        require(game.isTerminal(won) && game.winner(won) == 0, "GT-001 must win with the direct strike");
        System.out.println("PASS GT-001 · immediate winning attack");
    }

    private static void checkMoveAttack(GridTacticsCampaign.Scenario scenario) {
        GridTacticsGame game = new GridTacticsGame();
        GridTacticsGame.State initial = GridTacticsCampaign.createInitialState(scenario);
        GridTacticsGame.Unit redKing = king(initial, 1);
        boolean solved = false;
        for (GridTacticsGame.Action move : game.legalActions(initial)) {
            if (move.type() != GridTacticsGame.ActionType.MOVE) continue;
            GridTacticsGame.State afterMove = game.apply(initial, move);
            if (afterMove.currentPlayer() != 0 || !move.unitId().equals(afterMove.activeUnitId())) continue;
            for (GridTacticsGame.Action attack : game.legalActions(afterMove)) {
                if (attack.type() != GridTacticsGame.ActionType.ATTACK
                        || !move.unitId().equals(attack.unitId())
                        || !redKing.id().equals(attack.targetUnitId())) continue;
                GridTacticsGame.State afterAttack = game.apply(afterMove, attack);
                if (game.isTerminal(afterAttack) && game.winner(afterAttack) == 0) {
                    solved = true;
                    break;
                }
            }
            if (solved) break;
        }
        require(solved, scenario.id() + " must have a verified same-activation move+attack win");
        System.out.println("PASS " + scenario.id() + " · same unit moves and attacks before Red responds");
    }

    private static void checkFork(GridTacticsCampaign.Scenario scenario) {
        GridTacticsGame game = new GridTacticsGame();
        GridTacticsGame.State initial = GridTacticsCampaign.createInitialState(scenario);
        boolean solved = false;
        for (GridTacticsGame.Action action : game.legalActions(initial)) {
            if (action.type() != GridTacticsGame.ActionType.MOVE) continue;
            GridTacticsGame.State after = game.apply(initial, action);
            if (GridTacticsCampaign.hasFork(game, after, action.unitId())) {
                solved = true;
                break;
            }
        }
        require(solved, "GT-004 must contain a legal move creating a double threat");
        System.out.println("PASS GT-004 · one move creates a fork against two Red units");
    }

    private static void checkKingEscape(GridTacticsCampaign.Scenario scenario) {
        GridTacticsGame game = new GridTacticsGame();
        GridTacticsGame.State initial = GridTacticsCampaign.createInitialState(scenario);
        require(!GridTacticsCampaign.kingIsSafe(game, initial, 0),
                "GT-005 must start with the Blue king under attack");
        GridTacticsGame.Unit blueKing = king(initial, 0);
        boolean safeExit = false;
        for (GridTacticsGame.Action action : game.legalActions(initial)) {
            if (action.type() != GridTacticsGame.ActionType.MOVE
                    || !blueKing.id().equals(action.unitId())) continue;
            GridTacticsGame.State after = game.apply(initial, action);
            if (GridTacticsCampaign.kingIsSafe(game, after, 0)) {
                safeExit = true;
                break;
            }
        }
        require(safeExit, "GT-005 must have at least one safe king move");
        System.out.println("PASS GT-005 · king escapes all current enemy attack zones");
    }

    private static void checkFocusFire(GridTacticsCampaign.Scenario scenario) {
        GridTacticsGame game = new GridTacticsGame();
        GridTacticsGame.State state = GridTacticsCampaign.createInitialState(scenario);
        GridTacticsGame.Unit redKing = king(state, 1);

        GridTacticsGame.Action firstAttack = game.legalActions(state).stream()
                .filter(a -> a.type() == GridTacticsGame.ActionType.ATTACK)
                .filter(a -> redKing.id().equals(a.targetUnitId()))
                .findFirst().orElseThrow(() -> new AssertionError("GT-006 needs a first attack"));
        state = game.apply(state, firstAttack);
        require(!game.isTerminal(state), "GT-006 must require more than one hit");
        require(state.currentPlayer() == 1, "Red must receive a response between the two Blue units");
        List<GridTacticsGame.Action> redActions = game.legalActions(state);
        require(redActions.size() == 1 && redActions.get(0).type() == GridTacticsGame.ActionType.PASS,
                "The surrounded Red king should have no move or attack and must pass");
        state = game.apply(state, redActions.get(0));
        require(state.currentPlayer() == 0, "The pass must return the turn to Blue");

        String firstAttacker = firstAttack.unitId();
        GridTacticsGame.Action secondAttack = game.legalActions(state).stream()
                .filter(a -> a.type() == GridTacticsGame.ActionType.ATTACK)
                .filter(a -> redKing.id().equals(a.targetUnitId()))
                .filter(a -> !firstAttacker.equals(a.unitId()))
                .findFirst().orElseThrow(() -> new AssertionError("GT-006 needs a second, different attacker"));
        GridTacticsGame.State won = game.apply(state, secondAttack);
        require(game.isTerminal(won) && game.winner(won) == 0,
                "GT-006 must win after two different units focus the same king");
        System.out.println("PASS GT-006 · two separate units focus-fire one target");
    }

    private static GridTacticsGame.Unit king(GridTacticsGame.State state, int team) {
        return state.units().stream().filter(u -> u.team() == team && u.spec().king())
                .findFirst().orElseThrow(() -> new AssertionError("Missing king for team " + team));
    }

    private static void require(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
}
