package matrixgame.boulderdash;

import java.util.List;

public final class BoulderDashLevelIntegrationSelfTest {
    private static final List<String> LEVEL_ROWS = List.of(
        "##########",
        "#P..d...E#",
        "#..G.....#",
        "#........#",
        "#....R...#",
        "#........#",
        "#........#",
        "##########"
    );

    public static void main(String[] args) {
        LevelDefinition level = new LevelDefinition(1, 10, 8, 42L, 1, LEVEL_ROWS);
        MatrixgameBoulderDash.GameModel model =
                new MatrixgameBoulderDash.GameModel(MatrixgameBoulderDash.GameConfig.defaultConfig());

        model.applyLevel(level);
        check(model.width == 10 && model.height == 8, "imported dimensions");
        check((int) model.player.x == 1 && (int) model.player.y == 1, "imported player start");
        check(model.gemsRequired == 1 && model.gemsCollected == 0, "imported gem target");
        check(model.entities.stream().filter(e -> e.type == MatrixgameBoulderDash.EntityType.GEM).count() == 1,
                "imported gem entity");

        model.performMove(1, 0);
        check(model.ticks == 1 && (int) model.player.x == 2, "player action after import");
        model.reset();
        check(model.ticks == 0 && (int) model.player.x == 1 && (int) model.player.y == 1,
                "reset restores imported level");
        check(model.map[2][3] == MatrixgameBoulderDash.Tile.GEM, "reset restores collected gem");

        LevelDefinition exported = model.toLevelDefinition();
        LevelDefinition roundTrip = LevelDefinition.fromJson(exported.toJson());
        check(roundTrip.rows().equals(LEVEL_ROWS), "model export round-trip");

        model.performMove(1, 0);
        model.performMove(0, 1);
        model.performMove(1, 0);
        check(model.gemsCollected == 1, "gem collection before export");
        LevelDefinition collectedExport = model.toLevelDefinition();
        check(collectedExport.requiredGems() == 0, "export normalizes target to remaining gems");

        MatrixgameBoulderDash.GameConfig config =
                new MatrixgameBoulderDash.GameConfig(12, 10, 77L, 0.25, 4, 3, 2, 130, false);
        model.configure(config);
        check(model.width == 12 && model.height == 10 && model.seed == 77L, "reconfiguration dimensions and seed");
        check(model.config.rockCount == 4 && model.config.gemCount == 3, "reconfiguration object counts");

        int beforeWidth = model.width;
        int beforeTicks = model.ticks;
        expectFailure(() -> model.applyLevel(null), "null level rejected");
        check(model.width == beforeWidth && model.ticks == beforeTicks, "failed import leaves model unchanged");

        System.out.println("BoulderDash level integration self-tests: 13 passed.");
    }

    private static void expectFailure(Runnable action, String label) {
        try {
            action.run();
            throw new AssertionError("Expected failure: " + label);
        } catch (NullPointerException | IllegalArgumentException expected) {
            // Expected validation failure.
        }
    }

    private static void check(boolean value, String label) {
        if (!value) throw new AssertionError(label);
    }
}
