package matrixgame.boulderdash;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

/**
 * Read-only, deterministic JSON export of the current BoulderDash GameModel.
 * Grid coordinates remain canonical; Canvas layout coordinates are not exported.
 */
public final class BoulderDashWorldSnapshotExporter {
    private BoulderDashWorldSnapshotExporter() { }

    static String export(MatrixgameBoulderDash.GameModel model) {
        Objects.requireNonNull(model, "model");
        String canonical = buildCanonicalPayload(model);
        return "{\"snapshotId\":\"boulderdash-" + sha256(canonical) + "\","
                + canonical.substring(1);
    }

    private static String buildCanonicalPayload(MatrixgameBoulderDash.GameModel model) {
        if (model.map == null || model.map.length != model.height) {
            throw new IllegalArgumentException("GameModel grid is inconsistent.");
        }
        StringBuilder out = new StringBuilder(2048);
        out.append("{")
           .append("\"schemaVersion\":\"matrixgame.world-snapshot.v1\",")
           .append("\"modelVersion\":\"boulderdash-game-model-phase-3\",")
           .append("\"scenarioId\":").append(quote(
                   "boulderdash-seed-" + model.seed + "-" + model.width + "x" + model.height)).append(",")
           .append("\"epistemicStatus\":\"MODEL\",")
           .append("\"dataClass\":\"SIMULATION_STATE\",")
           .append("\"tick\":").append(model.ticks).append(",")
           .append("\"configuration\":{")
           .append("\"width\":").append(model.config.width).append(",")
           .append("\"height\":").append(model.config.height).append(",")
           .append("\"seed\":").append(model.config.seed).append(",")
           .append("\"dirtDensity\":").append(number(model.config.dirtDensity)).append(",")
           .append("\"rockCount\":").append(model.config.rockCount).append(",")
           .append("\"gemCount\":").append(model.config.gemCount).append(",")
           .append("\"gemsRequired\":").append(model.config.gemsRequired).append(",")
           .append("\"tickMillis\":").append(model.config.tickMillis).append(",")
           .append("\"realtimeMode\":").append(model.config.realtimeMode)
           .append("},")
           .append("\"status\":{")
           .append("\"score\":").append(model.score).append(",")
           .append("\"gemsCollected\":").append(model.gemsCollected).append(",")
           .append("\"gemsRequired\":").append(model.gemsRequired).append(",")
           .append("\"gameOver\":").append(model.gameOver)
           .append("},")
           .append("\"grid\":{")
           .append("\"width\":").append(model.width).append(",")
           .append("\"height\":").append(model.height).append(",")
           .append("\"rows\":[");
        for (int y = 0; y < model.height; y++) {
            if (model.map[y] == null || model.map[y].length != model.width) {
                throw new IllegalArgumentException("GameModel row " + y + " has invalid width.");
            }
            if (y > 0) out.append(",");
            StringBuilder row = new StringBuilder(model.width);
            for (int x = 0; x < model.width; x++) {
                MatrixgameBoulderDash.Tile tile = Objects.requireNonNull(
                        model.map[y][x], "grid tile " + x + "," + y);
                row.append(switch (tile) {
                    case EMPTY -> '.';
                    case DIRT -> 'd';
                    case ROCK -> (x == 0 || y == 0 || x == model.width - 1 || y == model.height - 1)
                            ? '#' : 'R';
                    case GEM -> 'G';
                    case EXIT -> 'E';
                });
            }
            out.append(quote(row.toString()));
        }
        out.append("]},\"entities\":[");
        List<MatrixgameBoulderDash.Entity> entities = new ArrayList<>(model.entities);
        entities.sort(Comparator.comparing(entity -> entity.id));
        for (int i = 0; i < entities.size(); i++) {
            MatrixgameBoulderDash.Entity entity = entities.get(i);
            if (entity == null || entity.id == null || entity.type == null) {
                throw new IllegalArgumentException("Entity identity and type are required.");
            }
            if (i > 0) out.append(",");
            out.append("{")
               .append("\"id\":").append(quote(entity.id)).append(",")
               .append("\"entityType\":").append(quote(entity.type.name())).append(",")
               .append("\"gridPosition\":{\"x\":").append(number(entity.x))
               .append(",\"y\":").append(number(entity.y)).append("},")
               .append("\"variables\":{")
               .append("\"energy\":").append(number(entity.energy)).append(",")
               .append("\"motivation\":").append(number(entity.motivation)).append(",")
               .append("\"cooperation\":").append(number(entity.cooperation)).append(",")
               .append("\"stress\":").append(number(entity.stress)).append(",")
               .append("\"health\":").append(number(entity.health)).append(",")
               .append("\"score\":").append(number(entity.score)).append(",")
               .append("\"age\":").append(number(entity.age))
               .append("},")
               .append("\"variableSemantics\":\"Symbolic game values only; not clinical or real-world measurements.\"")
               .append("}");
        }
        out.append("],")
           .append("\"units\":{")
           .append("\"gridPosition\":\"GRID_CELL\",")
           .append("\"energy\":\"GAME_UNIT\",")
           .append("\"motivation\":\"GAME_UNIT\",")
           .append("\"cooperation\":\"GAME_UNIT\",")
           .append("\"stress\":\"GAME_UNIT\",")
           .append("\"health\":\"GAME_UNIT\",")
           .append("\"score\":\"GAME_SCORE\",")
           .append("\"age\":\"GAME_TICK\"")
           .append("},")
           .append("\"provenance\":{")
           .append("\"source\":\"MatrixgameBoulderDash.GameModel\",")
           .append("\"seed\":").append(model.seed).append(",")
           .append("\"sourceType\":\"LOCAL_DETERMINISTIC_SIMULATION\"")
           .append("}")
           .append("}");
        return out.toString();
    }

    private static String number(double value) {
        if (!Double.isFinite(value)) throw new IllegalArgumentException("Snapshot numbers must be finite.");
        return Double.toString(value);
    }

    private static String quote(String value) {
        StringBuilder out = new StringBuilder(value.length() + 2).append('"');
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            switch (c) {
                case '"' -> out.append("\\\"");
                case '\\' -> out.append("\\\\");
                case '\n' -> out.append("\\n");
                case '\r' -> out.append("\\r");
                case '\t' -> out.append("\\t");
                default -> {
                    if (c < 0x20) out.append(String.format("\\u%04x", (int) c));
                    else out.append(c);
                }
            }
        }
        return out.append('"').toString();
    }

    private static String sha256(String value) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256")
                    .digest(value.getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder(digest.length * 2);
            for (byte b : digest) hex.append(String.format("%02x", b & 0xff));
            return hex.toString();
        } catch (NoSuchAlgorithmException impossible) {
            throw new IllegalStateException("SHA-256 is required by the Java runtime.", impossible);
        }
    }
}
