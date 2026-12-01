package matrixgame.boulderdash;

/**
 * Package-local facade for the read-only BoulderDash WorldSnapshot exporter.
 * The implementation lives with the GameModel so legacy compile paths that
 * compile MatrixgameBoulderDash.java alone remain source-compatible.
 */
public final class BoulderDashWorldSnapshotExporter {
    private BoulderDashWorldSnapshotExporter() { }

    static String export(MatrixgameBoulderDash.GameModel model) {
        return MatrixgameBoulderDash.exportWorldSnapshot(model);
    }
}
