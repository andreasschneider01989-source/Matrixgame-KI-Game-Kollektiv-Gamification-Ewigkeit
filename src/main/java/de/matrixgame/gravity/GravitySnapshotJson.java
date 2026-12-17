package de.matrixgame.gravity;

import java.util.List;

/** Dependency-free, deterministic JSON export for read-only Canvas visualization. */
public final class GravitySnapshotJson {
    private GravitySnapshotJson() { }

    public static String export(String runId, String lengthUnit, String massUnit,
                                String timeUnit, List<GravityState> frames) {
        if (runId == null || runId.trim().isEmpty()) throw new IllegalArgumentException("runId is required");
        if (lengthUnit == null || massUnit == null || timeUnit == null) {
            throw new IllegalArgumentException("unit labels are required");
        }
        if (frames == null || frames.isEmpty()) throw new IllegalArgumentException("at least one frame is required");

        StringBuilder json = new StringBuilder(1024 + frames.size() * 256);
        json.append("{\n")
            .append("  \"schemaVersion\": \"matrixgame.world-snapshot.v1\",\n")
            .append("  \"runId\": \"").append(escape(runId)).append("\",\n")
            .append("  \"engine\": \"matrixgame-java-gravity-0.1.0\",\n")
            .append("  \"simulationType\": \"NewtonianNBodyVelocityVerlet\",\n")
            .append("  \"epistemicStatus\": \"MODEL\",\n")
            .append("  \"provenance\": \"Synthetic two-body circular-orbit benchmark; not measured ephemeris data.\",\n")
            .append("  \"units\": {\"length\": \"").append(escape(lengthUnit))
            .append("\", \"mass\": \"").append(escape(massUnit))
            .append("\", \"time\": \"").append(escape(timeUnit)).append("\"},\n")
            .append("  \"frames\": [\n");

        for (int frameIndex = 0; frameIndex < frames.size(); frameIndex++) {
            GravityState state = frames.get(frameIndex);
            json.append("    {\"tick\": ").append(frameIndex)
                .append(", \"time\": ").append(number(state.time()))
                .append(", \"bodies\": [");
            for (int bodyIndex = 0; bodyIndex < state.bodies().size(); bodyIndex++) {
                MassPoint body = state.bodies().get(bodyIndex);
                if (bodyIndex > 0) json.append(", ");
                json.append("{\"id\": \"").append(escape(body.id()))
                    .append("\", \"mass\": ").append(number(body.mass()))
                    .append(", \"position\": ").append(vector(body.position()))
                    .append(", \"velocity\": ").append(vector(body.velocity())).append("}");
            }
            json.append("]}");
            if (frameIndex + 1 < frames.size()) json.append(',');
            json.append('\n');
        }
        json.append("  ]\n}\n");
        return json.toString();
    }

    private static String vector(Vec3 value) {
        return "[" + number(value.x()) + ", " + number(value.y()) + ", " + number(value.z()) + "]";
    }

    private static String number(double value) {
        if (!Double.isFinite(value)) throw new IllegalArgumentException("JSON snapshot cannot contain non-finite numbers");
        return Double.toString(value);
    }

    private static String escape(String value) {
        StringBuilder escaped = new StringBuilder();
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            switch (c) {
                case '"': escaped.append("\\\""); break;
                case '\\': escaped.append("\\\\"); break;
                case '\n': escaped.append("\\n"); break;
                case '\r': escaped.append("\\r"); break;
                case '\t': escaped.append("\\t"); break;
                default:
                    if (c < 0x20) escaped.append(String.format("\\u%04x", (int) c));
                    else escaped.append(c);
            }
        }
        return escaped.toString();
    }
}
