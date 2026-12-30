package matrixgame.gridtactics;

import java.util.List;

/** Fast deterministic checks for the campaign scenarios and their tactical solution lines. */
public final class GridTacticsCampaignSelfCheck {
    private GridTacticsCampaignSelfCheck() { }

    public static void main(String[] args) {
        GridTacticsGame game = new GridTacticsGame();
        int scenariosChecked = 0;

        for (GridTacticsCampaign.Scenario scenario : GridTacticsCampaign.scenarios()) {
            GridTacticsGame.State initial = GridTacticsCampaign.createInitialState(scenario);
            require(initial.hasKing(0), scenario.id() + " must contain a blue king");
            require(initial.hasKing(1), scenario.id() + " must contain a red king");
            require(initial.currentPlayer() == 0, scenario.id() + " must start with blue");
            require(!game.legalActions(initial).isEmpty(), scenario.id() + " must offer a legal opening action");

            GridTacticsSearch.SearchResult reference = GridTacticsSearch.search(
                    game, initial, 4, 3_000L, GridTacticsSearch.EvaluationProfile.BALANCED);
            require(reference.action() != null, scenario.id() + " reference search must return an action");
            require(game.legalActions(initial).contains(reference.action()),
                    scenario.id() + " reference action must be legal");

            GridTacticsGame.State afterFirst = game.apply(initial, reference.action());
            boolean winningLine = game.isTerminal(afterFirst) && game.winner(afterFirst) == 0;
            if (!winningLine && afterFirst.currentPlayer() == 0) {
                List<GridTacticsGame.Action> followUps = game.legalActions(afterFirst);
                for (GridTacticsGame.Action followUp : followUps) {
                    GridTacticsGame.State afterSecond = game.apply(afterFirst, followUp);
                    if (game.isTerminal(afterSecond) && game.winner(afterSecond) == 0) {
                        winningLine = true;
                        break;
                    }
                }
            }
            require(winningLine, scenario.id() + " must have an engine-discovered blue winning line");
            scenariosChecked++;
            System.out.println("PASS " + scenario.id() + " · " + scenario.title()
                    + " · referenceDepth=" + reference.completedDepth()
                    + " · timeMs=" + reference.elapsedMillis());
        }

        require(scenariosChecked == 3, "the initial campaign must contain three scenarios");
        System.out.println("GridTacticsCampaignSelfCheck: " + scenariosChecked + "/"
                + scenariosChecked + " scenario checks passed.");
    }

    private static void require(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
}
