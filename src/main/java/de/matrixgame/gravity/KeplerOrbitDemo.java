package de.matrixgame.gravity;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

/** Synthetic eccentric two-body benchmark against the analytic Kepler solution. */
public final class KeplerOrbitDemo {
    private static final double G = 1.0;
    private static final double MASS_1 = 1.0;
    private static final double MASS_2 = 1.0;
    private static final double SEMI_MAJOR_AXIS = 1.0;
    private static final double ECCENTRICITY = 0.6;
    private static final int INTEGRATOR_STEPS_PER_ORBIT = 1600;
    private static final int SNAPSHOT_STRIDE = 16;

    private KeplerOrbitDemo() { }

    public static void main(String[] args) throws Exception {
        Path output = args.length > 0
                ? Paths.get(args[0])
                : Paths.get("web/data/kepler-ellipse.json");
        KeplerOrbit orbit = new KeplerOrbit(
                G, MASS_1, MASS_2, SEMI_MAJOR_AXIS, ECCENTRICITY, 0.0);
        GravityConfig config = new GravityConfig(G, 0.0);
        double period = orbit.orbitalPeriod();
        double dt = period / INTEGRATOR_STEPS_PER_ORBIT;

        GravityState state = orbit.stateAt(0.0);
        GravityState initial = state;
        double initialEnergy = GravityDiagnostics.measure(state, config).totalEnergy();
        double maximumRelativeEnergyError = 0.0;
        List<GravityState> frames = new ArrayList<GravityState>();
        frames.add(state);

        for (int step = 1; step <= INTEGRATOR_STEPS_PER_ORBIT; step++) {
            state = GravityEngine.step(state, config, dt);
            double energy = GravityDiagnostics.measure(state, config).totalEnergy();
            maximumRelativeEnergyError = Math.max(maximumRelativeEnergyError,
                    Math.abs((energy - initialEnergy) / initialEnergy));
            if (step % SNAPSHOT_STRIDE == 0) {
                frames.add(state);
            }
        }

        GravityState analyticEnd = orbit.stateAt(period);
        ErrorSummary error = compare(state, analyticEnd);
        String snapshot = GravitySnapshotJson.export(
                "kepler-ellipse-e-0.6-a-1-v1",
                "model-length", "model-mass", "model-time", frames);
        Files.createDirectories(output.toAbsolutePath().getParent());
        Files.write(output, snapshot.getBytes(StandardCharsets.UTF_8));

        System.out.println("Gravity Lab MODEL demo: eccentric two-body Kepler orbit");
        System.out.printf("G=%.3f, m1=m2=1, a=%.3f, e=%.3f, periapsis=%.3f, apoapsis=%.3f%n",
                G, SEMI_MAJOR_AXIS, ECCENTRICITY,
                orbit.periapsisDistance(), orbit.apoapsisDistance());
        System.out.printf("analytic period=%.9f, dt=T/%d=%.9f, snapshot frames=%d%n",
                period, INTEGRATOR_STEPS_PER_ORBIT, dt, frames.size());
        System.out.printf("one-period position error=%.9g, velocity error=%.9g, max relative energy error=%.9g%n",
                error.positionError, error.velocityError, maximumRelativeEnergyError);
        System.out.println("Initial state deterministic: " + (initial.time() == 0.0));
        System.out.println("Snapshot written to " + output);

        int[] stepCounts = {80, 160, 320, 640, 1280};
        for (int count : stepCounts) {
            ErrorSummary convergence = endpointError(orbit, config, period, count);
            System.out.printf("ellipse convergence: %4d steps/orbit -> position %.9g, velocity %.9g%n",
                    count, convergence.positionError, convergence.velocityError);
        }
    }

    static ErrorSummary endpointError(KeplerOrbit orbit, GravityConfig config,
                                      double period, int steps) {
        GravityState state = orbit.stateAt(0.0);
        double dt = period / steps;
        for (int i = 0; i < steps; i++) {
            state = GravityEngine.step(state, config, dt);
        }
        return compare(state, orbit.stateAt(period));
    }

    static ErrorSummary compare(GravityState numerical, GravityState analytic) {
        double positionSquared = 0.0;
        double velocitySquared = 0.0;
        for (int i = 0; i < numerical.bodies().size(); i++) {
            MassPoint actual = numerical.bodies().get(i);
            MassPoint expected = analytic.bodies().get(i);
            positionSquared += actual.position().subtract(expected.position()).normSquared();
            velocitySquared += actual.velocity().subtract(expected.velocity()).normSquared();
        }
        return new ErrorSummary(Math.sqrt(positionSquared), Math.sqrt(velocitySquared));
    }

    static final class ErrorSummary {
        final double positionError;
        final double velocityError;

        ErrorSummary(double positionError, double velocityError) {
            this.positionError = positionError;
            this.velocityError = velocityError;
        }
    }
}
