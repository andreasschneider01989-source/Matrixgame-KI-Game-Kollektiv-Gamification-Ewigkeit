package de.matrixgame.gravity;

/**
 * Pair-timescale guard for adaptive N-body integration.
 * Combines a dynamical timescale with a relative-motion crossing estimate.
 * This is a conservative heuristic, not a local truncation-error estimate.
 */
public final class TimestepAdvisor {
    private TimestepAdvisor() { }

    public static double suggest(GravityState state, GravityConfig config,
                                 double eta, double maximumStep) {
        if (state == null || config == null) {
            throw new IllegalArgumentException("state and config are required");
        }
        if (!Double.isFinite(eta) || eta <= 0.0 || eta > 1.0) {
            throw new IllegalArgumentException("eta must be in (0, 1]");
        }
        if (!Double.isFinite(maximumStep) || maximumStep <= 0.0) {
            throw new IllegalArgumentException("maximumStep must be finite and positive");
        }

        double suggested = maximumStep;
        double softening = config.softeningLength();
        double g = config.gravitationalConstant();

        for (int i = 0; i < state.bodies().size(); i++) {
            MassPoint a = state.bodies().get(i);
            for (int j = i + 1; j < state.bodies().size(); j++) {
                MassPoint b = state.bodies().get(j);
                Vec3 separation = b.position().subtract(a.position());
                double distanceSquared = separation.normSquared();
                if (distanceSquared == 0.0 && softening == 0.0) {
                    throw new IllegalArgumentException(
                            "cannot estimate a timestep at a singular encounter: "
                                    + a.id() + " / " + b.id());
                }

                double effectiveDistance = Math.sqrt(distanceSquared + softening * softening);
                double pairMass = a.mass() + b.mass();
                double dynamicalTime = Math.sqrt(
                        effectiveDistance * effectiveDistance * effectiveDistance / (g * pairMass));

                double relativeSpeed = b.velocity().subtract(a.velocity()).norm();
                double crossingTime = relativeSpeed > 0.0
                        ? effectiveDistance / relativeSpeed : Double.POSITIVE_INFINITY;

                suggested = Math.min(suggested, eta * Math.min(dynamicalTime, crossingTime));
            }
        }
        return suggested;
    }
}
