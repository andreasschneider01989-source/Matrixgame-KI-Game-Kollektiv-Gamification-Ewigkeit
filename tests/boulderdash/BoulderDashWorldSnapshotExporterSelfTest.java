package matrixgame.boulderdash;

import java.util.Arrays;

/** Dependency-free checks for the read-only WorldSnapshot exporter. */
public final class BoulderDashWorldSnapshotExporterSelfTest {
    private BoulderDashWorldSnapshotExporterSelfTest() { }

    public static void main(String[] args) {
        testDeterministicExport();
        testExportDoesNotMutateGameModel();
        testSnapshotReflectsAcceptedMove();
        testRejectsInvalidNumericState();
        System.out.println("BoulderDash WorldSnapshot exporter tests: 4 passed.");
    }

    private static MatrixgameBoulderDash.GameModel emptyModel() {
        return new MatrixgameBoulderDash.GameModel(
                new MatrixgameBoulderDash.GameConfig(12, 10, 7L, 0.0, 0, 0, 0, 130, false));
    }

    private static void testDeterministicExport() {
        MatrixgameBoulderDash.GameModel model = emptyModel();
        String first = BoulderDashWorldSnapshotExporter.export(model);
        String second = BoulderDashWorldSnapshotExporter.export(model);
        check(first.equals(second), "same model state must produce identical JSON");
        check(first.startsWith("{\"snapshotId\":\"boulderdash-"), "snapshot id missing");
        check(first.contains("\"schemaVersion\":\"matrixgame.world-snapshot.v1\""),
                "schema version missing");
        check(first.contains("\"entityType\":\"PLAYER\""), "player entity missing");
        check(first.contains("\"entityType\":\"EXIT\""), "exit entity missing");
        check(first.contains("\"gridPosition\":{\"x\":1.0,\"y\":1.0}"),
                "canonical player grid position missing");
        check(first.contains("not clinical or real-world measurements"),
                "symbolic variable semantics missing");
    }

    private static void testExportDoesNotMutateGameModel() {
        MatrixgameBoulderDash.GameModel model = emptyModel();
        MatrixgameBoulderDash.Tile[][] beforeMap = copy(model.map);
        int beforeTicks = model.ticks;
        int beforeScore = model.score;
        double beforeX = model.player.x;
        double beforeY = model.player.y;
        long beforeRebuilds = model.entityRebuildCount;

        BoulderDashWorldSnapshotExporter.export(model);

        check(Arrays.deepEquals(beforeMap, model.map), "export changed the grid");
        check(model.ticks == beforeTicks, "export advanced the simulation");
        check(model.score == beforeScore, "export changed the score");
        check(model.player.x == beforeX && model.player.y == beforeY, "export moved the player");
        check(model.entityRebuildCount == beforeRebuilds, "export rebuilt the entity index");
    }

    private static void testSnapshotReflectsAcceptedMove() {
        MatrixgameBoulderDash.GameModel model = emptyModel();
        String before = BoulderDashWorldSnapshotExporter.export(model);
        check(model.performMove(1, 0), "fixture move should be accepted");
        String after = BoulderDashWorldSnapshotExporter.export(model);
        check(!before.equals(after), "snapshot must reflect a changed model state");
        check(after.contains("\"gridPosition\":{\"x\":2.0,\"y\":1.0}"),
                "updated player position missing");
        check(after.contains("\"tick\":1"), "updated tick missing");
    }

    private static void testRejectsInvalidNumericState() {
        MatrixgameBoulderDash.GameModel model = emptyModel();
        model.player.energy = Double.NaN;
        boolean rejected = false;
        try {
            BoulderDashWorldSnapshotExporter.export(model);
        } catch (IllegalArgumentException expected) {
            rejected = true;
        }
        check(rejected, "non-finite model values must be rejected");
    }

    private static MatrixgameBoulderDash.Tile[][] copy(MatrixgameBoulderDash.Tile[][] source) {
        MatrixgameBoulderDash.Tile[][] result = new MatrixgameBoulderDash.Tile[source.length][];
        for (int i = 0; i < source.length; i++) result[i] = source[i].clone();
        return result;
    }

    private static void check(boolean ok, String message) {
        if (!ok) throw new AssertionError(message);
    }
}
