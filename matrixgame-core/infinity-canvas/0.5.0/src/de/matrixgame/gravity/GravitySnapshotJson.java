package de.matrixgame.gravity;

import java.util.List;

/** Versioned, read-only snapshot export for the Infinity Canvas data bridge. */
public final class GravitySnapshotJson {
    private GravitySnapshotJson() { }

    public static String export(String runId, String provenance, List<GravityState> frames) {
        if (runId == null || runId.trim().isEmpty()) throw new IllegalArgumentException("runId is required");
        if (provenance == null || frames == null || frames.isEmpty()) {
            throw new IllegalArgumentException("provenance and at least one frame are required");
        }
        StringBuilder json = new StringBuilder(2048 + frames.size() * 512);
        json.append("{\n")
            .append("  \"schemaVersion\": \"matrixgame.world-snapshot.v1\",\n")
            .append("  \"runId\": \"").append(escape(runId)).append("\",\n")
            .append("  \"engine\": \"matrixgame-java-adaptive-gravity-0.2.0\",\n")
            .append("  \"simulationType\": \"NewtonianNBodyVelocityVerletStepDoubling\",\n")
            .append("  \"epistemicStatus\": \"MODEL\",\n")
            .append("  \"provenance\": \"").append(escape(provenance)).append("\",\n")
            .append("  \"units\": {\"length\": \"model-length\", \"mass\": \"electron-mass-unit (m_e)\", \"time\": \"model-time\"},\n")
            .append("  \"frames\": [\n");
        for (int f = 0; f < frames.size(); f++) {
            GravityState state = frames.get(f);
            json.append("    {\"tick\": ").append(f).append(", \"time\": ")
                .append(number(state.time())).append(", \"bodies\": [");
            for (int b = 0; b < state.bodies().size(); b++) {
                MassPoint body = state.bodies().get(b);
                if (b > 0) json.append(", ");
                json.append("{\"id\": \"").append(escape(body.id()))
                    .append("\", \"mass\": ").append(number(body.mass()))
                    .append(", \"position\": ").append(vector(body.position()))
                    .append(", \"velocity\": ").append(vector(body.velocity())).append("}");
            }
            json.append("]}");
            if (f + 1 < frames.size()) json.append(',');
            json.append('\n');
        }
        return json.append("  ]\n}\n").toString();
    }

    private static String vector(Vec3 v) {
        return "[" + number(v.x()) + ", " + number(v.y()) + ", " + number(v.z()) + "]";
    }

    private static String number(double value) {
        if (!Double.isFinite(value)) throw new IllegalArgumentException("snapshot values must be finite");
        return Double.toString(value);
    }

    private static String escape(String value) {
        StringBuilder out = new StringBuilder();
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            switch (c) {
                case '"': out.append("\\\""); break;
                case '\\': out.append("\\\\"); break;
                case '\n': out.append("\\n"); break;
                case '\r': out.append("\\r"); break;
                case '\t': out.append("\\t"); break;
                default:
                    if (c < 0x20) out.append(String.format("\\u%04x", (int) c));
                    else out.append(c);
            }
        }
        return out.toString();
    }
}
