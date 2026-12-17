package de.matrixgame.gravity;

import java.util.List;

/** Dependency-free checks for the elliptic Kepler reference and its numeric comparison. */
public final class KeplerOrbitSelfTest {
    private static int passed;

    private KeplerOrbitSelfTest() { }

    public static void main(String[] args) {
        testCircularLimit();
        testKeplerEquationResidualAcrossEccentricities();
        testPeriapsisAndApoapsisDistances();
        testBarycentricMassAndMomentum();
        testAnalyticPeriodClosure();
        testEllipticVelocityVerletConvergence();
        testRejectParabolicAndHyperbolicEccentricities();
        System.out.println("Kepler Orbit self-tests: " + passed + " passed.");
    }

    private static void testCircularLimit() {
        double mean = 1.234567890123;
        double solved = KeplerOrbit.solveEccentricAnomaly(mean, 0.0);
        near(solved, Math.IEEEremainder(mean, 2.0 * Math.PI), 0.0, "circular E=M");
        pass();
    }

    private static void testKeplerEquationResidualAcrossEccentricities() {
        double[] eccentricities = {0.0, 0.2, 0.6, 0.9, 0.99, 0.999};
        double[] anomalies = {-12.5, -Math.PI, -0.001, 0.0, 0.001, 1.1, Math.PI, 14.0};
        for (double eccentricity : eccentricities) {
            for (double mean : anomalies) {
                double eccentric = KeplerOrbit.solveEccentricAnomaly(mean, eccentricity);
                double reducedMean = Math.IEEEremainder(mean, 2.0 * Math.PI);
                double residual = eccentric - eccentricity * Math.sin(eccentric) - reducedMean;
                near(residual, 0.0, 5e-13, "Kepler equation residual");
            }
        }
        pass();
    }

    private static void testPeriapsisAndApoapsisDistances() {
        KeplerOrbit orbit = new KeplerOrbit(1.0, 1.0, 1.0, 2.0, 0.6, 0.0);
        near(relativeDistance(orbit.stateAt(0.0)), orbit.periapsisDistance(), 1e-14,
                "periapsis distance");
        near(relativeDistance(orbit.stateAt(orbit.orbitalPeriod() / 2.0)),
                orbit.apoapsisDistance(), 1e-13, "apoapsis distance");
        pass();
    }

    private static void testBarycentricMassAndMomentum() {
        KeplerOrbit orbit = new KeplerOrbit(1.0, 3.0, 2.0, 1.5, 0.7, 0.4);
        GravityState state = orbit.stateAt(123.456);
        GravityDiagnostics.Summary summary =
                GravityDiagnostics.measure(state, new GravityConfig(1.0, 0.0));
        near(summary.linearMomentum().norm(), 0.0, 1e-13, "barycentric momentum");
        near(summary.centerOfMass().norm(), 0.0, 1e-13, "barycentric centre of mass");
        near(summary.totalMass(), 5.0, 0.0, "total mass");
        pass();
    }

    private static void testAnalyticPeriodClosure() {
        KeplerOrbit orbit = new KeplerOrbit(1.0, 1.0, 1.0, 1.0, 0.75, 0.3);
        GravityState start = orbit.stateAt(0.0);
        GravityState end = orbit.stateAt(orbit.orbitalPeriod());
        KeplerOrbitDemo.ErrorSummary error = KeplerOrbitDemo.compare(end, start);
        near(error.positionError, 0.0, 2e-13, "analytic orbit position closure");
        near(error.velocityError, 0.0, 2e-13, "analytic orbit velocity closure");
        pass();
    }

    private static void testEllipticVelocityVerletConvergence() {
        KeplerOrbit orbit = new KeplerOrbit(1.0, 1.0, 1.0, 1.0, 0.6, 0.0);
        GravityConfig config = new GravityConfig(1.0, 0.0);
        double period = orbit.orbitalPeriod();
        KeplerOrbitDemo.ErrorSummary e80 =
                KeplerOrbitDemo.endpointError(orbit, config, period, 80);
        KeplerOrbitDemo.ErrorSummary e160 =
                KeplerOrbitDemo.endpointError(orbit, config, period, 160);
        KeplerOrbitDemo.ErrorSummary e320 =
                KeplerOrbitDemo.endpointError(orbit, config, period, 320);
        if (!(e160.positionError < e80.positionError
                && e320.positionError < e160.positionError
                && e160.velocityError < e80.velocityError
                && e320.velocityError < e160.velocityError)) {
            throw new AssertionError("elliptic Verlet error did not converge as dt was reduced");
        }
        pass();
    }

    private static void testRejectParabolicAndHyperbolicEccentricities() {
        boolean rejectedOne = rejectedOrbit(1.0);
        boolean rejectedHyperbolic = rejectedOrbit(1.2);
        if (!rejectedOne || !rejectedHyperbolic) {
            throw new AssertionError("elliptic reference must reject e >= 1");
        }
        pass();
    }

    private static boolean rejectedOrbit(double eccentricity) {
        try {
            new KeplerOrbit(1.0, 1.0, 1.0, 1.0, eccentricity, 0.0);
            return false;
        } catch (IllegalArgumentException expected) {
            return true;
        }
    }

    private static double relativeDistance(GravityState state) {
        List<MassPoint> bodies = state.bodies();
        return bodies.get(1).position().subtract(bodies.get(0).position()).norm();
    }

    private static void near(double actual, double expected, double tolerance, String label) {
        if (!Double.isFinite(actual) || Math.abs(actual - expected) > tolerance) {
            throw new AssertionError(label + ": expected " + expected
                    + " +/- " + tolerance + ", got " + actual);
        }
    }

    private static void pass() { passed++; }
}
