package gravity;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/**
 * Emits a version-1 JSON snapshot from the production Java GravityEngine.
 *
 * Usage:
 *   java gravity.GravitySnapshotCli [steps] [output-file]
 *
 * With no arguments the default is 0 steps and JSON is written to stdout.
 * This intentionally exports only a deterministic binary baseline so that
 * the Java and browser engines can be compared on the same initial conditions.
 */
public final class GravitySnapshotCli {
    private static final double G = 1.0;
    private static final double SOFTENING = 0.0;
    private static final double DT = 0.001;

    private GravitySnapshotCli() { }

    public static void main(String[] args) throws Exception {
        int steps = args.length > 0 ? Integer.parseInt(args[0]) : 0;
        if (steps < 0 || steps > 10000000) {
            throw new IllegalArgumentException("steps must be between 0 and 10000000");
        }

        GravityConfig config = new GravityConfig(G, SOFTENING);
        List<MassPoint> bodies = new ArrayList<MassPoint>();
        bodies.add(new MassPoint("A", 1.0, new Vec3(-1.0, 0.0, 0.0), new Vec3(0.0, -0.5, 0.0)));
        bodies.add(new MassPoint("B", 1.0, new Vec3(1.0, 0.0, 0.0), new Vec3(0.0, 0.5, 0.0)));

        GravityState initial = new GravityState(0.0, bodies);
        double initialEnergy = energy(initial, config);
        GravityState state = initial;
        for (int i = 0; i < steps; i++) {
            state = GravityEngine.step(state, config, DT);
        }

        String json = snapshotJson(state, config, initialEnergy, steps);
        if (args.length > 1) {
            java.nio.file.Files.write(
                    java.nio.file.Paths.get(args[1]),
                    json.getBytes(java.nio.charset.StandardCharsets.UTF_8));
        } else {
            System.out.println(json);
        }
    }

    private static double energy(GravityState state, GravityConfig config) {
        double kinetic = 0.0;
        double potential = 0.0;
        List<MassPoint> bodies = state.bodies();
        for (int i = 0; i < bodies.size(); i++) {
            MassPoint a = bodies.get(i);
            kinetic += 0.5 * a.mass() * a.velocity().normSquared();
            for (int j = i + 1; j < bodies.size(); j++) {
                MassPoint b = bodies.get(j);
                double distanceSquared = a.position().subtract(b.position()).normSquared();
                double effectiveRadius = Math.sqrt(
                        distanceSquared + config.softeningLength() * config.softeningLength());
                potential -= config.gravitationalConstant() * a.mass() * b.mass() / effectiveRadius;
            }
        }
        return kinetic + potential;
    }

    private static String snapshotJson(
            GravityState state, GravityConfig config, double initialEnergy, int steps) {
        double kinetic = 0.0;
        double potential = 0.0;
        double px = 0.0, py = 0.0, pz = 0.0;
        double minDistance = Double.POSITIVE_INFINITY;
        List<MassPoint> bodies = state.bodies();

        for (int i = 0; i < bodies.size(); i++) {
            MassPoint a = bodies.get(i);
            Vec3 velocity = a.velocity();
            kinetic += 0.5 * a.mass() * velocity.normSquared();
            px += a.mass() * velocity.x();
            py += a.mass() * velocity.y();
            pz += a.mass() * velocity.z();
            for (int j = i + 1; j < bodies.size(); j++) {
                MassPoint b = bodies.get(j);
                double distanceSquared = a.position().subtract(b.position()).normSquared();
                double distance = Math.sqrt(distanceSquared);
                minDistance = Math.min(minDistance, distance);
                double effectiveRadius = Math.sqrt(
                        distanceSquared + config.softeningLength() * config.softeningLength());
                potential -= config.gravitationalConstant() * a.mass() * b.mass() / effectiveRadius;
            }
        }
        double total = kinetic + potential;
        double drift = Math.abs(initialEnergy) < Double.MIN_NORMAL
                ? 0.0 : Math.abs(total - initialEnergy) / Math.abs(initialEnergy);
        double momentum = Math.sqrt(px * px + py * py + pz * pz);

        StringBuilder out = new StringBuilder(1600);
        out.append("{\n");
        out.append("  \"schema\": \"https://matrixgame.example/schemas/gravity-snapshot-v1\",\n");
        out.append("  \"schemaVersion\": 1,\n");
        out.append("  \"engine\": \"matrixgame-java-newtonian-nbody-velocity-verlet\",\n");
        out.append("  \"integrator\": \"velocity-verlet\",\n");
        out.append("  \"model\": \"newtonian-point-mass-direct-sum\",\n");
        out.append("  \"generatedAt\": \"").append(Instant.now().toString()).append("\",\n");
        out.append("  \"scenario\": \"binary\",\n");
        out.append("  \"steps\": ").append(steps).append(",\n");
        out.append("  \"units\": {\"system\": \"MODEL\", \"note\": \"Normalized model units; not SI calibrated.\"},\n");
        out.append("  \"parameters\": {\"G\": ").append(number(config.gravitationalConstant()));
        out.append(", \"softening\": ").append(number(config.softeningLength()));
        out.append(", \"dt\": ").append(number(DT)).append("},\n");
        out.append("  \"state\": {\"time\": ").append(number(state.time())).append(", \"bodies\": [\n");

        for (int i = 0; i < bodies.size(); i++) {
            MassPoint body = bodies.get(i);
            Vec3 position = body.position();
            Vec3 velocity = body.velocity();
            out.append("    {\"id\": \"").append(body.id()).append("\", \"mass\": ")
                    .append(number(body.mass())).append(", \"position\": {\"x\": ")
                    .append(number(position.x())).append(", \"y\": ").append(number(position.y()))
                    .append(", \"z\": ").append(number(position.z())).append("}, \"velocity\": {\"x\": ")
                    .append(number(velocity.x())).append(", \"y\": ").append(number(velocity.y()))
                    .append(", \"z\": ").append(number(velocity.z())).append("}}");
            if (i + 1 < bodies.size()) out.append(",");
            out.append("\n");
        }

        out.append("  ]},\n");
        out.append("  \"metrics\": {\"kinetic\": ").append(number(kinetic));
        out.append(", \"potential\": ").append(number(potential));
        out.append(", \"total\": ").append(number(total));
        out.append(", \"momentum\": ").append(number(momentum));
        out.append(", \"minDistance\": ").append(number(minDistance));
        out.append(", \"energyDrift\": ").append(number(drift)).append("},\n");
        out.append("  \"provenance\": {\"implementation\": \"production Java GravityEngine runtime\", ");
        out.append("\"javaReference\": \"gravity/GravityEngine.java\", ");
        out.append("\"parityStatus\": \"exported by Java; browser parity is checked by tests/java-parity.mjs\"}\n");
        out.append("}\n");
        return out.toString();
    }

    private static String number(double value) {
        if (!Double.isFinite(value)) throw new IllegalStateException("non-finite value cannot be exported as JSON");
        return Double.toString(value);
    }
}
