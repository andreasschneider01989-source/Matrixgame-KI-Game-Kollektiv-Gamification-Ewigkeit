package de.matrixgame.gravity;

/**
 * Step-doubling controller for the second-order velocity-Verlet method.
 *
 * The fixed-step GravityEngine remains unchanged. This controller compares
 * one step h with two steps h/2, estimates the local error of the refined
 * result, and accepts the two-half-step state when the scaled error is <= 1.
 *
 * Variable step sizes can reduce the long-term symplectic properties of
 * fixed-step Verlet; this class is an optional experiment, not a replacement.
 */
public final class AdaptiveGravityIntegrator {
    private static final double ERROR_ORDER = 3.0;

    private AdaptiveGravityIntegrator() { }

    public static StepResult advance(GravityState initial, GravityConfig gravity,
                                     double proposedDt, Options options) {
        if (initial == null || gravity == null || options == null) {
            throw new IllegalArgumentException("initial state, gravity config and options are required");
        }
        if (!Double.isFinite(proposedDt) || proposedDt <= 0.0) {
            throw new IllegalArgumentException("proposedDt must be finite and positive");
        }

        double dt = Math.min(proposedDt, options.maxStep());
        if (dt < options.minStep()) {
            throw new IllegalArgumentException("proposedDt is below the configured minimum step");
        }

        int rejected = 0;
        for (int attempt = 1; attempt <= options.maxAttempts(); attempt++) {
            if (dt < options.minStep()) {
                throw new IllegalStateException("adaptive step fell below minStep");
            }
            GravityState coarse = GravityEngine.step(initial, gravity, dt);
            double halfDt = 0.5 * dt;
            if (halfDt <= 0.0) {
                throw new IllegalStateException("step is too small to split into two positive half-steps");
            }
            GravityState half = GravityEngine.step(initial, gravity, halfDt);
            GravityState refined = GravityEngine.step(half, gravity, halfDt);

            double error = normalizedError(coarse, refined, options);
            double factor = suggestedFactor(error, options);
            double nextDt = clamp(dt * factor, options.minStep(), options.maxStep());

            if (error <= 1.0) {
                return new StepResult(refined, dt, nextDt, error, attempt, rejected);
            }

            rejected++;
            if (dt <= options.minStep() || nextDt >= dt) {
                throw new IllegalStateException(
                        "error tolerance cannot be met at minStep; normalized error=" + error);
            }
            dt = nextDt;
        }
        throw new IllegalStateException(
                "adaptive integrator exceeded maxAttempts=" + options.maxAttempts());
    }

    /**
     * Difference between one full step and two half steps is 3 times the
     * leading local error of the refined second-order solution.
     */
    static double normalizedError(GravityState coarse, GravityState refined, Options options) {
        if (coarse.bodies().size() != refined.bodies().size()) {
            throw new IllegalArgumentException("states contain different body counts");
        }

        Vec3 coarseCenter = centerOfMass(coarse, false);
        Vec3 refinedCenter = centerOfMass(refined, false);
        Vec3 coarseCenterVelocity = centerOfMass(coarse, true);
        Vec3 refinedCenterVelocity = centerOfMass(refined, true);
        double maximum = 0.0;

        for (int i = 0; i < coarse.bodies().size(); i++) {
            MassPoint a = coarse.bodies().get(i);
            MassPoint b = refined.bodies().get(i);
            if (!a.id().equals(b.id()) || a.mass() != b.mass()) {
                throw new IllegalArgumentException("states contain different bodies or masses");
            }

            double positionDifference =
                    a.position().subtract(b.position()).norm() / ERROR_ORDER;
            double positionScale = Math.max(
                    a.position().subtract(coarseCenter).norm(),
                    b.position().subtract(refinedCenter).norm());
            double positionTolerance = options.absolutePositionTolerance()
                    + options.relativePositionTolerance() * positionScale;
            maximum = Math.max(maximum, positionDifference / positionTolerance);

            double velocityDifference =
                    a.velocity().subtract(b.velocity()).norm() / ERROR_ORDER;
            double velocityScale = Math.max(
                    a.velocity().subtract(coarseCenterVelocity).norm(),
                    b.velocity().subtract(refinedCenterVelocity).norm());
            double velocityTolerance = options.absoluteVelocityTolerance()
                    + options.relativeVelocityTolerance() * velocityScale;
            maximum = Math.max(maximum, velocityDifference / velocityTolerance);
        }
        if (!Double.isFinite(maximum)) {
            throw new IllegalStateException("adaptive error estimate is not finite");
        }
        return maximum;
    }

    private static Vec3 centerOfMass(GravityState state, boolean velocity) {
        double totalMass = 0.0;
        Vec3 weighted = Vec3.ZERO;
        for (MassPoint body : state.bodies()) {
            totalMass += body.mass();
            weighted = weighted.add((velocity ? body.velocity() : body.position()).scale(body.mass()));
        }
        return weighted.scale(1.0 / totalMass);
    }

    private static double suggestedFactor(double normalizedError, Options options) {
        if (normalizedError == 0.0) return options.maxFactor();
        double raw = options.safetyFactor()
                * Math.pow(1.0 / normalizedError, 1.0 / ERROR_ORDER);
        return clamp(raw, options.minFactor(), options.maxFactor());
    }

    private static double clamp(double value, double minimum, double maximum) {
        return Math.max(minimum, Math.min(maximum, value));
    }

    /** Immutable controller tolerances and step-size guards. */
    public static final class Options {
        private final double absolutePositionTolerance;
        private final double relativePositionTolerance;
        private final double absoluteVelocityTolerance;
        private final double relativeVelocityTolerance;
        private final double minStep;
        private final double maxStep;
        private final double safetyFactor;
        private final double minFactor;
        private final double maxFactor;
        private final int maxAttempts;

        public Options(double absolutePositionTolerance, double relativePositionTolerance,
                       double absoluteVelocityTolerance, double relativeVelocityTolerance,
                       double minStep, double maxStep, double safetyFactor,
                       double minFactor, double maxFactor, int maxAttempts) {
            requirePositive(absolutePositionTolerance, "absolutePositionTolerance");
            requireNonNegative(relativePositionTolerance, "relativePositionTolerance");
            requirePositive(absoluteVelocityTolerance, "absoluteVelocityTolerance");
            requireNonNegative(relativeVelocityTolerance, "relativeVelocityTolerance");
            requirePositive(minStep, "minStep");
            requirePositive(maxStep, "maxStep");
            if (maxStep < minStep) throw new IllegalArgumentException("maxStep must be >= minStep");
            if (!Double.isFinite(safetyFactor) || safetyFactor <= 0.0 || safetyFactor > 1.0) {
                throw new IllegalArgumentException("safetyFactor must be in (0, 1]");
            }
            if (!Double.isFinite(minFactor) || minFactor <= 0.0 || minFactor >= 1.0) {
                throw new IllegalArgumentException("minFactor must be in (0, 1)");
            }
            if (!Double.isFinite(maxFactor) || maxFactor <= 1.0 || maxFactor < minFactor) {
                throw new IllegalArgumentException("maxFactor must be > 1 and >= minFactor");
            }
            if (maxAttempts < 1) throw new IllegalArgumentException("maxAttempts must be positive");
            this.absolutePositionTolerance = absolutePositionTolerance;
            this.relativePositionTolerance = relativePositionTolerance;
            this.absoluteVelocityTolerance = absoluteVelocityTolerance;
            this.relativeVelocityTolerance = relativeVelocityTolerance;
            this.minStep = minStep;
            this.maxStep = maxStep;
            this.safetyFactor = safetyFactor;
            this.minFactor = minFactor;
            this.maxFactor = maxFactor;
            this.maxAttempts = maxAttempts;
        }

        private static void requirePositive(double value, String name) {
            if (!Double.isFinite(value) || value <= 0.0) {
                throw new IllegalArgumentException(name + " must be finite and positive");
            }
        }

        private static void requireNonNegative(double value, String name) {
            if (!Double.isFinite(value) || value < 0.0) {
                throw new IllegalArgumentException(name + " must be finite and non-negative");
            }
        }

        public double absolutePositionTolerance() { return absolutePositionTolerance; }
        public double relativePositionTolerance() { return relativePositionTolerance; }
        public double absoluteVelocityTolerance() { return absoluteVelocityTolerance; }
        public double relativeVelocityTolerance() { return relativeVelocityTolerance; }
        public double minStep() { return minStep; }
        public double maxStep() { return maxStep; }
        public double safetyFactor() { return safetyFactor; }
        public double minFactor() { return minFactor; }
        public double maxFactor() { return maxFactor; }
        public int maxAttempts() { return maxAttempts; }
    }

    /** Accepted state and observable controller statistics for one macro-step. */
    public static final class StepResult {
        private final GravityState state;
        private final double acceptedDt;
        private final double nextSuggestedDt;
        private final double normalizedError;
        private final int attempts;
        private final int rejectedAttempts;

        private StepResult(GravityState state, double acceptedDt, double nextSuggestedDt,
                           double normalizedError, int attempts, int rejectedAttempts) {
            this.state = state;
            this.acceptedDt = acceptedDt;
            this.nextSuggestedDt = nextSuggestedDt;
            this.normalizedError = normalizedError;
            this.attempts = attempts;
            this.rejectedAttempts = rejectedAttempts;
        }

        public GravityState state() { return state; }
        public double acceptedDt() { return acceptedDt; }
        public double nextSuggestedDt() { return nextSuggestedDt; }
        public double normalizedError() { return normalizedError; }
        public int attempts() { return attempts; }
        public int rejectedAttempts() { return rejectedAttempts; }
    }
}
