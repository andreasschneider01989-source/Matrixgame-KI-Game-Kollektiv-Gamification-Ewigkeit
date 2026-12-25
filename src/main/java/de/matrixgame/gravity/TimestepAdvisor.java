package de.matrixgame.gravity;

/**
 * Advisory dynamical timescale estimate for resolving close gravitational pairs.
 * This is a conservative heuristic, not a local-error estimate or integrator.
 */
public final class TimestepAdvisor {
    private TimestepAdvisor() { }

    public static double suggest(GravityState state, GravityConfig config,
                                 double eta, double maximumStep) {
        if (state == null || config == null) throw new IllegalArgumentException("state and config are required");
        if (!Double.isFinite(eta) || eta <= 0.0 || eta > 1.0) {
            throw new IllegalArgumentException("eta must be in (0, 1]");
        }
        if (!Double.isFinite(maximumStep) || maximumStep <= 0.0) {
            throw new IllegalArgumentException("maximumStep must be finite and positive");
        }

        double suggested = maximumStep;
        for (int i = 0; i < state.bodies().size(); i++) {
            MassPoint a = state.bodies().get(i);
            for (int j = i + 1; j < state.bodies().size(); j++) {
                MassPoint b = state.bodies().get(j);
                double distance = a.position().subtract(b.position()).norm();
                double pairMass = a.mass() + b.mass();
                if (distance == 0.0 && config.softeningLength() == 0.0) {
                    throw new IllegalArgumentException("cannot estimate a timestep at a singular encounter");
                }
                double effectiveDistance = Math.sqrt(distance * distance
                        + config.softeningLength() * config.softeningLength());
                double dynamicalTime = Math.sqrt(
                        effectiveDistance * effectiveDistance * effectiveDistance
                                / (config.gravitationalConstant() * pairMass));
                suggested = Math.min(suggested, eta * dynamicalTime);
            }
        }
        return suggested;
    }
}
