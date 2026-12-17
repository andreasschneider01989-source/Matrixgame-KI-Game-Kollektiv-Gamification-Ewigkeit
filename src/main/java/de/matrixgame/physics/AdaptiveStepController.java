package de.matrixgame.physics;

/**
 * Error controller for step-doubling with a second-order integrator.
 *
 * The caller supplies an error ratio normalized by absolute/relative state
 * tolerances. An error ratio <= 1 is acceptable. The controller assumes
 * local error proportional to h^(order+1); it does not choose an integrator.
 */
public final class AdaptiveStepController {
    private final double absolutePositionToleranceM;
    private final double relativePositionTolerance;
    private final double absoluteVelocityToleranceMPerS;
    private final double relativeVelocityTolerance;
    private final double safetyFactor;
    private final double minimumStepSeconds;
    private final double maximumStepSeconds;

    public AdaptiveStepController(double absolutePositionToleranceM,
                                   double relativePositionTolerance,
                                   double absoluteVelocityToleranceMPerS,
                                   double relativeVelocityTolerance,
                                   double safetyFactor,
                                   double minimumStepSeconds,
                                   double maximumStepSeconds) {
        requireNonNegativeFinite(absolutePositionToleranceM, "absolutePositionToleranceM");
        requireNonNegativeFinite(relativePositionTolerance, "relativePositionTolerance");
        requireNonNegativeFinite(absoluteVelocityToleranceMPerS, "absoluteVelocityToleranceMPerS");
        requireNonNegativeFinite(relativeVelocityTolerance, "relativeVelocityTolerance");
        if (absolutePositionToleranceM == 0.0 && relativePositionTolerance == 0.0) {
            throw new IllegalArgumentException("position tolerance cannot be all zero");
        }
        if (absoluteVelocityToleranceMPerS == 0.0 && relativeVelocityTolerance == 0.0) {
            throw new IllegalArgumentException("velocity tolerance cannot be all zero");
        }
        if (!(safetyFactor > 0.0 && safetyFactor <= 1.0) || !Double.isFinite(safetyFactor)) {
            throw new IllegalArgumentException("safetyFactor must be finite and in (0, 1]");
        }
        if (!(minimumStepSeconds > 0.0) || !Double.isFinite(minimumStepSeconds)) {
            throw new IllegalArgumentException("minimumStepSeconds must be finite and > 0");
        }
        if (!(maximumStepSeconds >= minimumStepSeconds) || !Double.isFinite(maximumStepSeconds)) {
            throw new IllegalArgumentException("maximumStepSeconds must be finite and >= minimumStepSeconds");
        }
        this.absolutePositionToleranceM = absolutePositionToleranceM;
        this.relativePositionTolerance = relativePositionTolerance;
        this.absoluteVelocityToleranceMPerS = absoluteVelocityToleranceMPerS;
        this.relativeVelocityTolerance = relativeVelocityTolerance;
        this.safetyFactor = safetyFactor;
        this.minimumStepSeconds = minimumStepSeconds;
        this.maximumStepSeconds = maximumStepSeconds;
    }

    public double positionScale(double firstNorm, double secondNorm) {
        return absolutePositionToleranceM
            + relativePositionTolerance * Math.max(Math.abs(firstNorm), Math.abs(secondNorm));
    }

    public double velocityScale(double firstNorm, double secondNorm) {
        return absoluteVelocityToleranceMPerS
            + relativeVelocityTolerance * Math.max(Math.abs(firstNorm), Math.abs(secondNorm));
    }

    public boolean accepts(double errorRatio) {
        return Double.isFinite(errorRatio) && errorRatio <= 1.0;
    }

    /** Suggest a new step from the step-doubling error ratio. */
    public double nextStepSeconds(double currentStepSeconds, double errorRatio, int integratorOrder) {
        if (!(currentStepSeconds > 0.0) || !Double.isFinite(currentStepSeconds)) {
            throw new IllegalArgumentException("currentStepSeconds must be finite and > 0");
        }
        if (!(errorRatio >= 0.0) || !Double.isFinite(errorRatio)) {
            throw new IllegalArgumentException("errorRatio must be finite and >= 0");
        }
        if (integratorOrder < 1) throw new IllegalArgumentException("integratorOrder must be >= 1");

        double safeRatio = Math.max(errorRatio, 1.0e-16);
        double exponent = -1.0 / (integratorOrder + 1.0);
        double factor = safetyFactor * Math.pow(safeRatio, exponent);
        factor = Math.max(0.2, Math.min(2.0, factor));
        double proposed = currentStepSeconds * factor;
        if (!Double.isFinite(proposed)) proposed = maximumStepSeconds;
        return Math.max(minimumStepSeconds, Math.min(maximumStepSeconds, proposed));
    }

    public double getMinimumStepSeconds() { return minimumStepSeconds; }
    public double getMaximumStepSeconds() { return maximumStepSeconds; }

    private static void requireNonNegativeFinite(double value, String name) {
        if (!(value >= 0.0) || !Double.isFinite(value)) {
            throw new IllegalArgumentException(name + " must be finite and >= 0");
        }
    }
}
