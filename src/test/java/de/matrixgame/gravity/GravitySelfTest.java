package de.matrixgame.gravity;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/** Dependency-free deterministic checks for Newtonian gravity primitives. */
public final class GravitySelfTest {
    private static int passed;

    private GravitySelfTest() { }

    public static void main(String[] args) {
        testInverseSquareAcceleration();
        testMomentumAndAngularMomentumStayStable();
        testEnergyErrorRemainsBoundedForCircularOrbit();
        testSmallerStepImprovesAnalyticOrbitEndpoint();
        testTimestepAdvisorResolvesCloserPairs();
        testDeterministicRepeat();
        testSingularityRequiresExplicitSoftening();
        testSimulationClockRejectsNoProgressStep();
        testSnapshotContainsVersionAndModelProvenance();
        System.out.println("Gravity Lab self-tests: " + passed + " passed.");
    }

    private static void testInverseSquareAcceleration() {
        GravityConfig config = new GravityConfig(1.0, 0.0);
        Vec3 near = GravityEngine.accelerations(Arrays.asList(
                body("source", 1.0, 0.0, 0.0, 0.0),
                body("probe", 1.0, 1.0, 0.0, 0.0)), config)[1];
        Vec3 far = GravityEngine.accelerations(Arrays.asList(
                body("source", 1.0, 0.0, 0.0, 0.0),
                body("probe", 1.0, 2.0, 0.0, 0.0)), config)[1];
        near(near.norm() / far.norm(), 4.0, 1e-12, "inverse square ratio");
        pass();
    }

    private static void testMomentumAndAngularMomentumStayStable() {
        double g = 1.0;
        double period = 2.0 * Math.PI / Math.sqrt(2.0);
        GravityConfig config = new GravityConfig(g, 0.0);
        GravityState state = GravityDemo.circularBinary(g, 1.0, 1.0, 1.0);
        GravityDiagnostics.Summary before = GravityDiagnostics.measure(state, config);
        double dt = period / 500.0;
        for (int i = 0; i < 2500; i++) state = GravityEngine.step(state, config, dt);
        GravityDiagnostics.Summary after = GravityDiagnostics.measure(state, config);
        near(after.linearMomentum().subtract(before.linearMomentum()).norm(), 0.0, 1e-12,
                "linear momentum drift");
        near(after.angularMomentum().subtract(before.angularMomentum()).norm(), 0.0, 1e-10,
                "angular momentum drift");
        pass();
    }

    private static void testEnergyErrorRemainsBoundedForCircularOrbit() {
        double period = 2.0 * Math.PI / Math.sqrt(2.0);
        GravityConfig config = new GravityConfig(1.0, 0.0);
        GravityState state = GravityDemo.circularBinary(1.0, 1.0, 1.0, 1.0);
        double initial = GravityDiagnostics.measure(state, config).totalEnergy();
        double maximumRelativeError = 0.0;
        double dt = period / 250.0;
        for (int i = 0; i < 2500; i++) {
            state = GravityEngine.step(state, config, dt);
            double current = GravityDiagnostics.measure(state, config).totalEnergy();
            maximumRelativeError = Math.max(maximumRelativeError, Math.abs((current - initial) / initial));
        }
        if (!(maximumRelativeError < 2e-5)) fail("energy error exceeded tolerance: " + maximumRelativeError);
        pass();
    }

    private static void testSmallerStepImprovesAnalyticOrbitEndpoint() {
        double period = 2.0 * Math.PI / Math.sqrt(2.0);
        double e40 = GravityDemo.endpointErrorAfterOnePeriod(1.0, period, 40);
        double e80 = GravityDemo.endpointErrorAfterOnePeriod(1.0, period, 80);
        double e160 = GravityDemo.endpointErrorAfterOnePeriod(1.0, period, 160);
        if (!(e80 < e40 && e160 < e80)) {
            fail("endpoint error did not decrease with smaller dt: " + e40 + ", " + e80 + ", " + e160);
        }
        pass();
    }

    private static void testTimestepAdvisorResolvesCloserPairs() {
        GravityConfig config = new GravityConfig(1.0, 0.0);
        double far = TimestepAdvisor.suggest(twoBodyAt(1.0), config, 0.05, 10.0);
        double close = TimestepAdvisor.suggest(twoBodyAt(0.25), config, 0.05, 10.0);
        if (!(close < far)) fail("closer encounter should suggest a smaller time step");
        pass();
    }

    private static void testDeterministicRepeat() {
        GravityConfig config = new GravityConfig(1.0, 0.01);
        GravityState start = GravityDemo.circularBinary(1.0, 1.0, 1.0, 1.0);
        GravityState a = start, b = start;
        for (int i = 0; i < 100; i++) {
            a = GravityEngine.step(a, config, 0.001);
            b = GravityEngine.step(b, config, 0.001);
        }
        for (int i = 0; i < a.bodies().size(); i++) {
            near(a.bodies().get(i).position().subtract(b.bodies().get(i).position()).norm(),
                    0.0, 0.0, "deterministic position");
            near(a.bodies().get(i).velocity().subtract(b.bodies().get(i).velocity()).norm(),
                    0.0, 0.0, "deterministic velocity");
        }
        pass();
    }

    private static void testSingularityRequiresExplicitSoftening() {
        GravityState coincident = new GravityState(0.0, Arrays.asList(
                new MassPoint("a", 1.0, Vec3.ZERO, Vec3.ZERO),
                new MassPoint("b", 1.0, Vec3.ZERO, Vec3.ZERO)));
        boolean rejected = false;
        try {
            GravityEngine.accelerations(coincident.bodies(), new GravityConfig(1.0, 0.0));
        } catch (IllegalArgumentException expected) {
            rejected = true;
        }
        if (!rejected) fail("coincident point masses without softening must be rejected");
        GravityEngine.accelerations(coincident.bodies(), new GravityConfig(1.0, 0.1));
        pass();
    }

    private static void testSimulationClockRejectsNoProgressStep() {
        GravityState state = new GravityState(1.0e16, Arrays.asList(
                new MassPoint("a", 1.0, Vec3.ZERO, Vec3.ZERO)));
        boolean rejected = false;
        try {
            GravityEngine.step(state, new GravityConfig(1.0, 0.0), 0.25);
        } catch (IllegalArgumentException expected) {
            rejected = true;
        }
        if (!rejected) fail("a step too small to advance the floating-point clock must be rejected");
        pass();
    }

    private static void testSnapshotContainsVersionAndModelProvenance() {
        List<GravityState> frames = new ArrayList<GravityState>();
        frames.add(GravityDemo.circularBinary(1.0, 1.0, 1.0, 1.0));
        String json = GravitySnapshotJson.export("test-run", "uL", "uM", "uT", frames);
        if (!json.contains("\"schemaVersion\": \"matrixgame.world-snapshot.v1\"")
                || !json.contains("\"epistemicStatus\": \"MODEL\"")
                || !json.contains("\"position\"")) {
            fail("snapshot is missing schema/provenance/body fields");
        }
        pass();
    }

    private static GravityState twoBodyAt(double separation) {
        return new GravityState(0.0, Arrays.asList(
                body("a", 1.0, -separation / 2.0, 0.0, 0.0),
                body("b", 1.0, separation / 2.0, 0.0, 0.0)));
    }

    private static MassPoint body(String id, double mass, double x, double y, double z) {
        return new MassPoint(id, mass, new Vec3(x, y, z), Vec3.ZERO);
    }

    private static void near(double actual, double expected, double tolerance, String label) {
        if (!Double.isFinite(actual) || Math.abs(actual - expected) > tolerance) {
            fail(label + ": expected " + expected + " ± " + tolerance + ", got " + actual);
        }
    }

    private static void pass() { passed++; }
    private static void fail(String message) { throw new AssertionError(message); }
}
