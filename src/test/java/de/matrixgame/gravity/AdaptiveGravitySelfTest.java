package de.matrixgame.gravity;

import java.util.Arrays;

/** Dependency-free checks for the optional adaptive step-doubling controller. */
public final class AdaptiveGravitySelfTest {
    private static int passed;

    private AdaptiveGravitySelfTest() { }

    public static void main(String[] args) {
        testAcceptedStepAdvancesAndReportsNextStep();
        testRejectedLargeStepRetriesSmaller();
        testTighterToleranceImprovesKeplerEndpoint();
        testAdaptiveControllerUsesVariableStepsForEccentricOrbit();
        testInvalidOptionsAreRejected();
        System.out.println("Adaptive Gravity self-tests: " + passed + " passed.");
    }

    private static void testAcceptedStepAdvancesAndReportsNextStep() {
        GravityState state = new GravityState(0.0, Arrays.asList(
                new MassPoint("probe", 1.0, Vec3.ZERO, Vec3.ZERO)));
        GravityConfig gravity = new GravityConfig(1.0, 0.0);
        AdaptiveGravityIntegrator.StepResult result = AdaptiveGravityIntegrator.advance(
                state, gravity, 0.1, options(1e-8, 1e-8, 0.001, 1.0));
        near(result.state().time(), 0.1, 1e-15, "accepted macro-step time");
        if (!(result.nextSuggestedDt() > result.acceptedDt())) fail("zero-error case should grow next step");
        if (result.rejectedAttempts() != 0) fail("zero-error case must not reject");
        pass();
    }

    private static void testRejectedLargeStepRetriesSmaller() {
        KeplerOrbit orbit = new KeplerOrbit(1.0, 1.0, 1.0, 1.0, 0.6, 0.0);
        AdaptiveGravityIntegrator.StepResult result = AdaptiveGravityIntegrator.advance(
                orbit.stateAt(0.0), new GravityConfig(1.0, 0.0),
                orbit.orbitalPeriod() / 4.0, options(1e-9, 1e-9, 1e-8, orbit.orbitalPeriod()));
        if (result.rejectedAttempts() <= 0) fail("large proposed step should trigger at least one rejection");
        if (!(result.acceptedDt() < orbit.orbitalPeriod() / 4.0)) {
            fail("controller should retry the large step with a smaller interval");
        }
        if (!(result.normalizedError() <= 1.0)) fail("accepted step must satisfy normalized error tolerance");
        pass();
    }

    private static void testTighterToleranceImprovesKeplerEndpoint() {
        KeplerOrbit orbit = new KeplerOrbit(1.0, 1.0, 1.0, 1.0, 0.6, 0.0);
        GravityConfig gravity = new GravityConfig(1.0, 0.0);
        RunSummary loose = runOrbit(orbit, gravity, options(2e-5, 2e-5, 1e-8, orbit.orbitalPeriod()));
        RunSummary tight = runOrbit(orbit, gravity, options(2e-7, 2e-7, 1e-8, orbit.orbitalPeriod()));
        if (!(tight.endpointError < loose.endpointError)) {
            fail("tighter adaptive tolerance should improve endpoint error: loose="
                    + loose.endpointError + ", tight=" + tight.endpointError);
        }
        if (!(tight.acceptedSteps > loose.acceptedSteps)) {
            fail("tighter tolerance should require more accepted steps");
        }
        pass();
    }

    private static void testAdaptiveControllerUsesVariableStepsForEccentricOrbit() {
        KeplerOrbit orbit = new KeplerOrbit(1.0, 1.0, 1.0, 1.0, 0.9, 0.0);
        RunSummary result = runOrbit(orbit, new GravityConfig(1.0, 0.0),
                options(5e-10, 5e-10, orbit.orbitalPeriod() * 1e-12, orbit.orbitalPeriod() / 10.0));
        if (!(result.minimumStep < result.maximumStep)) {
            fail("eccentric orbit should exercise more than one accepted step size");
        }
        if (!(result.endpointError < 1e-3)) {
            fail("high-eccentricity orbit endpoint error too large: " + result.endpointError);
        }
        pass();
    }

    private static RunSummary runOrbit(KeplerOrbit orbit, GravityConfig gravity,
                                       AdaptiveGravityIntegrator.Options options) {
        GravityState state = orbit.stateAt(0.0);
        double suggested = options.maxStep();
        double minimum = Double.POSITIVE_INFINITY;
        double maximum = 0.0;
        int accepted = 0;
        int rejected = 0;
        while (state.time() < orbit.orbitalPeriod()) {
            if (accepted > 100000) fail("adaptive orbit did not reach its target time");
            double remaining = orbit.orbitalPeriod() - state.time();
            AdaptiveGravityIntegrator.StepResult result = AdaptiveGravityIntegrator.advance(
                    state, gravity, Math.min(suggested, remaining), options);
            state = result.state();
            suggested = result.nextSuggestedDt();
            minimum = Math.min(minimum, result.acceptedDt());
            maximum = Math.max(maximum, result.acceptedDt());
            accepted++;
            rejected += result.rejectedAttempts();
        }
        KeplerOrbitDemo.ErrorSummary error =
                KeplerOrbitDemo.compare(state, orbit.stateAt(orbit.orbitalPeriod()));
        return new RunSummary(error.positionError + error.velocityError,
                accepted, rejected, minimum, maximum);
    }

    private static AdaptiveGravityIntegrator.Options options(double absoluteTolerance,
                                                               double relativeTolerance,
                                                               double minimumStep,
                                                               double maximumStep) {
        return new AdaptiveGravityIntegrator.Options(
                absoluteTolerance, relativeTolerance,
                absoluteTolerance, relativeTolerance,
                minimumStep, maximumStep, 0.85, 0.2, 2.0, 40);
    }

    private static void testInvalidOptionsAreRejected() {
        boolean rejected = false;
        try {
            new AdaptiveGravityIntegrator.Options(
                    1e-8, 1e-8, 1e-8, 1e-8,
                    1.0, 0.5, 0.85, 0.2, 2.0, 10);
        } catch (IllegalArgumentException expected) {
            rejected = true;
        }
        if (!rejected) fail("maxStep smaller than minStep must be rejected");
        pass();
    }

    private static void near(double actual, double expected, double tolerance, String label) {
        if (!Double.isFinite(actual) || Math.abs(actual - expected) > tolerance) {
            fail(label + ": expected " + expected + " +/- " + tolerance + ", got " + actual);
        }
    }

    private static void pass() { passed++; }
    private static void fail(String message) { throw new AssertionError(message); }

    private static final class RunSummary {
        final double endpointError;
        final int acceptedSteps;
        final int rejectedSteps;
        final double minimumStep;
        final double maximumStep;

        RunSummary(double endpointError, int acceptedSteps, int rejectedSteps,
                   double minimumStep, double maximumStep) {
            this.endpointError = endpointError;
            this.acceptedSteps = acceptedSteps;
            this.rejectedSteps = rejectedSteps;
            this.minimumStep = minimumStep;
            this.maximumStep = maximumStep;
        }
    }
}
