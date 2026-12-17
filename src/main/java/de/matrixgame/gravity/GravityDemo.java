package de.matrixgame.gravity;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

/** Reproducible MODEL benchmark with an analytic circular two-body reference. */
public final class GravityDemo {
    private GravityDemo() { }

    public static void main(String[] args) throws Exception {
        Path output = args.length > 0 ? Paths.get(args[0]) : Paths.get("web/data/gravity-demo.json");
        double g = 1.0;
        double totalMass = 2.0;
        double separation = 1.0;
        double period = 2.0 * Math.PI * Math.sqrt(
                separation * separation * separation / (g * totalMass));
        double dt = period / 300.0;
        GravityConfig config = new GravityConfig(g, 0.0);
        GravityState state = circularBinary(g, 1.0, 1.0, separation);
        List<GravityState> frames = new ArrayList<GravityState>();
        frames.add(state);
        for (int i = 0; i < 300; i++) {
            state = GravityEngine.step(state, config, dt);
            frames.add(state);
        }

        GravityDiagnostics.Summary summary = GravityDiagnostics.measure(state, config);
        double endpointError = state.bodies().get(0).position()
                .subtract(new Vec3(-0.5, 0.0, 0.0)).norm();
        String json = GravitySnapshotJson.export(
                "gravity-two-body-circular-seedless-v1", "model-length", "model-mass", "model-time", frames);
        Files.createDirectories(output.toAbsolutePath().getParent());
        Files.write(output, json.getBytes(StandardCharsets.UTF_8));

        System.out.println("Gravity Lab MODEL demo: two equal point masses, circular orbit");
        System.out.printf("G=%.3f, m1=m2=1, separation=%.3f, analytic period=%.9f%n",
                g, separation, period);
        System.out.printf("dt=T/300=%.9f, frames=%d, endpoint error after one period=%.6g%n",
                dt, frames.size(), endpointError);
        System.out.printf("total energy=%.12f, COM=(%.6g, %.6g, %.6g), |P|=%.6g%n",
                summary.totalEnergy(), summary.centerOfMass().x(), summary.centerOfMass().y(),
                summary.centerOfMass().z(), summary.linearMomentum().norm());
        System.out.println("Snapshot written to " + output);
        printConvergence(g, period);
    }

    static GravityState circularBinary(double g, double m1, double m2, double separation) {
        double omega = Math.sqrt(g * (m1 + m2) / (separation * separation * separation));
        double radius1 = separation * m2 / (m1 + m2);
        double radius2 = separation * m1 / (m1 + m2);
        double speed1 = omega * radius1;
        double speed2 = omega * radius2;
        List<MassPoint> bodies = new ArrayList<MassPoint>();
        bodies.add(new MassPoint("mass-a", m1, new Vec3(-radius1, 0.0, 0.0),
                new Vec3(0.0, -speed1, 0.0)));
        bodies.add(new MassPoint("mass-b", m2, new Vec3(radius2, 0.0, 0.0),
                new Vec3(0.0, speed2, 0.0)));
        return new GravityState(0.0, bodies);
    }

    static double endpointErrorAfterOnePeriod(double g, double period, int steps) {
        GravityConfig config = new GravityConfig(g, 0.0);
        GravityState state = circularBinary(g, 1.0, 1.0, 1.0);
        double dt = period / steps;
        for (int i = 0; i < steps; i++) state = GravityEngine.step(state, config, dt);
        return state.bodies().get(0).position().subtract(new Vec3(-0.5, 0.0, 0.0)).norm();
    }

    private static void printConvergence(double g, double period) {
        int[] stepCounts = {40, 80, 160, 320};
        for (int count : stepCounts) {
            System.out.printf("convergence: %4d steps/orbit -> endpoint error %.8g%n",
                    count, endpointErrorAfterOnePeriod(g, period, count));
        }
    }
}
