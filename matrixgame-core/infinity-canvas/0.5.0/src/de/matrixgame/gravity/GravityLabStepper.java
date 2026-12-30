package de.matrixgame.gravity;

/**
 * Combines the pair-encounter guard with the optional step-doubling integrator.
 * The adaptive error controller remains the authority for accepting/rejecting a step.
 */
public final class GravityLabStepper {
    private GravityLabStepper() { }

    public static AdaptiveGravityIntegrator.StepResult advance(
            GravityState state, GravityConfig gravity, double proposedDt,
            AdaptiveGravityIntegrator.Options options, double encounterSafety) {
        if (!Double.isFinite(proposedDt) || proposedDt <= 0.0) {
            throw new IllegalArgumentException("proposedDt must be finite and positive");
        }
        double guarded = TimestepAdvisor.suggest(
                state, gravity, encounterSafety, Math.min(proposedDt, options.maxStep()));
        if (guarded < options.minStep()) {
            throw new IllegalStateException(
                    "pair-encounter guard requires a step below configured minStep: " + guarded);
        }
        return AdaptiveGravityIntegrator.advance(state, gravity, guarded, options);
    }
}
