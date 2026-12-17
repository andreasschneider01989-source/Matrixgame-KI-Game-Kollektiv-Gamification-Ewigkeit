package de.matrixgame.gravity;

/** Compares adaptive step-doubling with an analytic eccentric Kepler orbit. */
public final class AdaptiveGravityDemo {
    private static final double G = 1.0;
    private static final double ECCENTRICITY = 0.6;

    private AdaptiveGravityDemo() { }

    public static void main(String[] args) {
        KeplerOrbit orbit = new KeplerOrbit(G, 1.0, 1.0, 1.0, ECCENTRICITY, 0.0);
        GravityConfig gravity = new GravityConfig(G, 0.0);
        double period = orbit.orbitalPeriod();
        AdaptiveGravityIntegrator.Options options = new AdaptiveGravityIntegrator.Options(
                2e-7, 2e-7, 2e-7, 2e-7,
                period * 1e-9, period / 20.0,
                0.85, 0.2, 2.0, 30);

        GravityState state = orbit.stateAt(0.0);
        GravityDiagnostics.Summary initial = GravityDiagnostics.measure(state, gravity);
        double initialEnergy = initial.totalEnergy();
        Vec3 initialAngularMomentum = initial.angularMomentum();
        double suggestedDt = period / 20.0;
        double minimumAcceptedDt = Double.POSITIVE_INFINITY;
        double maximumAcceptedDt = 0.0;
        double maximumRelativeEnergyError = 0.0;
        double maximumRelativeAngularMomentumError = 0.0;
        int accepted = 0;
        int rejected = 0;
        int trialSteps = 0;

        while (state.time() < period) {
            if (accepted >= 100000) throw new IllegalStateException("adaptive demo exceeded step limit");
            double remaining = period - state.time();
            double proposed = Math.min(suggestedDt, remaining);
            AdaptiveGravityIntegrator.StepResult result =
                    AdaptiveGravityIntegrator.advance(state, gravity, proposed, options);
            state = result.state();
            suggestedDt = result.nextSuggestedDt();
            minimumAcceptedDt = Math.min(minimumAcceptedDt, result.acceptedDt());
            maximumAcceptedDt = Math.max(maximumAcceptedDt, result.acceptedDt());
            accepted++;
            rejected += result.rejectedAttempts();
            trialSteps += 3 * result.attempts();

            GravityDiagnostics.Summary current = GravityDiagnostics.measure(state, gravity);
            maximumRelativeEnergyError = Math.max(maximumRelativeEnergyError,
                    Math.abs((current.totalEnergy() - initialEnergy) / initialEnergy));
            maximumRelativeAngularMomentumError = Math.max(maximumRelativeAngularMomentumError,
                    current.angularMomentum().subtract(initialAngularMomentum).norm()
                            / initialAngularMomentum.norm());
        }

        KeplerOrbitDemo.ErrorSummary endpoint =
                KeplerOrbitDemo.compare(state, orbit.stateAt(period));
        System.out.println("Gravity Lab MODEL demo: adaptive step-doubling, elliptic Kepler e=0.6");
        System.out.printf("period=%.9f, endpoint position error=%.9g, velocity error=%.9g%n",
                period, endpoint.positionError, endpoint.velocityError);
        System.out.printf("accepted macro-steps=%d, rejected trials=%d, trial Velocity-Verlet steps=%d%n",
                accepted, rejected, trialSteps);
        System.out.printf("accepted dt range=[%.9g, %.9g], max normalized local error<=1%n",
                minimumAcceptedDt, maximumAcceptedDt);
        System.out.printf("max relative energy error=%.9g, max relative angular-momentum error=%.9g%n",
                maximumRelativeEnergyError, maximumRelativeAngularMomentumError);
        System.out.println("Cost proxy: each trial uses 3 Velocity-Verlet steps (6 acceleration evaluations).");
    }
}
