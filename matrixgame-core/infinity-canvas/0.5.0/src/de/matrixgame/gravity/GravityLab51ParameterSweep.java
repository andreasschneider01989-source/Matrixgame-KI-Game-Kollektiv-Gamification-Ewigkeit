package de.matrixgame.gravity;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Deterministic MODEL parameter and convergence sweep for the 51-core / six-satellite scenario.
 *
 * The reference is a finer fixed-step run of the same model, not an exact solution or empirical data.
 */
public final class GravityLab51ParameterSweep {
    private static final GravityConfig GRAVITY =
            new GravityConfig(GravityLab51Scenario.G_MODEL, 0.0);
    private static final int REFERENCE_STEPS = 4000;
    private static final int[] FIXED_STEP_COUNTS = {200, 400, 800};
    private static final double[] SATELLITE_MASSES = {
            GravityLab51Scenario.RESIDUAL_PER_SATELLITE, 1.0
    };
    private static final double[] RADII = {2.8, 4.0};
    private static final double[] SPEED_FACTORS = {0.8, 1.0, Math.sqrt(2.0), 1.6};
    private static final double[] ADAPTIVE_TOLERANCES = {1e-6, 1e-8};

    private GravityLab51ParameterSweep() { }

    public static void main(String[] args) throws IOException {
        Path output = args.length > 0
                ? Paths.get(args[0])
                : Paths.get("gravity-51-parameter-sweep.csv");
        List<String> rows = new ArrayList<String>();
        rows.add("satellite_mass_me, satellite_to_core_ratio, orbit_radius_model, speed_ratio_v_over_vcirc, "
                + "solver, setting, reference_steps, completed_time_model, endpoint_position_rms_over_R, "
                + "endpoint_velocity_rms_over_vcirc, endpoint_position_max_over_R, energy_change_over_abs_K0_plus_abs_U0, "
                + "linear_momentum_over_M_vcirc, relative_angular_momentum_drift, reference_sampled_min_radius_over_R, "
                + "reference_sampled_max_radius_over_R, reference_sampled_min_pair_distance_over_R, accepted_steps, rejected_attempts, "
                + "force_evaluations_estimate");

        int scenarios = 0;
        for (double satelliteMass : SATELLITE_MASSES) {
            for (double radius : RADII) {
                for (double speedFactor : SPEED_FACTORS) {
                    scenarios++;
                    double circularSpeed = Math.sqrt(
                            GravityLab51Scenario.G_MODEL
                                    * GravityLab51Scenario.CORE_MASS_ELECTRON_UNITS / radius);
                    double nominalPeriod = 2.0 * Math.PI * radius / circularSpeed;
                    GravityState initial = GravityLab51Scenario.create(
                            satelliteMass, radius, speedFactor);
                    RunResult reference = runFixed(initial, nominalPeriod, REFERENCE_STEPS);

                    for (int steps : FIXED_STEP_COUNTS) {
                        RunResult candidate = runFixed(initial, nominalPeriod, steps);
                        rows.add(toCsv(satelliteMass, radius, speedFactor, "FIXED_VERLET",
                                "steps_per_nominal_period=" + steps, reference, candidate,
                                nominalPeriod, circularSpeed));
                    }

                    for (double tolerance : ADAPTIVE_TOLERANCES) {
                        RunResult candidate = runAdaptive(initial, nominalPeriod,
                                radius, circularSpeed, tolerance);
                        rows.add(toCsv(satelliteMass, radius, speedFactor, "ADAPTIVE_STEP_DOUBLING",
                                "relative_tolerance=" + tolerance, reference, candidate,
                                nominalPeriod, circularSpeed));
                    }
                }
            }
        }

        Files.createDirectories(output.toAbsolutePath().getParent());
        Files.write(output, rows, StandardCharsets.UTF_8);
        System.out.println("Gravity Lab parameter sweep: MODEL only");
        System.out.println("scenarios=" + scenarios + ", result_rows=" + (rows.size() - 1)
                + ", reference_steps_per_scenario=" + REFERENCE_STEPS);
        System.out.println("Output: " + output.toAbsolutePath());
        System.out.println("CSV_BEGIN");
        for (int i = 0; i < rows.size(); i++) System.out.println(rows.get(i));
        System.out.println("CSV_END");
        System.out.println("Reference: same seven-body Newtonian model at fixed dt=T/" + REFERENCE_STEPS
                + "; not an exact solution and not empirical data.");
        System.out.println("Velocity ratio sqrt(2) is only the isolated central-monopole escape reference.");
    }

    private static RunResult runFixed(GravityState initial, double duration, int steps) {
        double dt = duration / steps;
        GravityState state = initial;
        Tracker tracker = new Tracker(state);
        for (int i = 0; i < steps; i++) {
            state = GravityEngine.step(state, GRAVITY, dt);
            tracker.observe(state);
        }
        return new RunResult(state, tracker, steps, 0, 2L * steps);
    }

    private static RunResult runAdaptive(GravityState initial, double duration,
                                          double radius, double circularSpeed,
                                          double tolerance) {
        AdaptiveGravityIntegrator.Options options =
                new AdaptiveGravityIntegrator.Options(
                        tolerance * radius, tolerance,
                        tolerance * circularSpeed, tolerance,
                        duration * 1e-10, duration / 20.0,
                        0.85, 0.2, 2.0, 50);

        GravityState state = initial;
        Tracker tracker = new Tracker(state);
        double proposedDt = duration / 20.0;
        int accepted = 0;
        int rejected = 0;
        long forceEvaluations = 0L;
        int guard = 0;
        while (state.time() < duration - duration * 1e-12) {
            if (++guard > 250000) {
                throw new IllegalStateException("adaptive parameter run exceeded step guard");
            }
            double remaining = duration - state.time();
            double attemptDt = Math.min(proposedDt, remaining);
            AdaptiveGravityIntegrator.StepResult step =
                    GravityLabStepper.advance(state, GRAVITY, attemptDt, options, 0.035);
            state = step.state();
            proposedDt = step.nextSuggestedDt();
            accepted++;
            rejected += step.rejectedAttempts();
            forceEvaluations += 6L * step.attempts();
            tracker.observe(state);
        }
        return new RunResult(state, tracker, accepted, rejected, forceEvaluations);
    }

    static double normalizedEnergyChange(GravityDiagnostics.Summary initial,
                                          GravityDiagnostics.Summary end) {
        // Normalize by |K0|+|U0|, not |E0|, which becomes ill-conditioned near zero total energy.
        double energyScale = Math.max(
                Math.abs(initial.kineticEnergy()) + Math.abs(initial.potentialEnergy()), 1e-30);
        return (end.totalEnergy() - initial.totalEnergy()) / energyScale;
    }

    private static String toCsv(double satelliteMass, double radius, double speedFactor,
                                String solver, String setting, RunResult reference,
                                RunResult candidate, double duration, double circularSpeed) {
        double rmsPosition = 0.0;
        double rmsVelocity = 0.0;
        double maximumPosition = 0.0;
        int count = reference.state.bodies().size();
        for (int i = 0; i < count; i++) {
            Vec3 positionDifference = candidate.state.bodies().get(i).position()
                    .subtract(reference.state.bodies().get(i).position());
            Vec3 velocityDifference = candidate.state.bodies().get(i).velocity()
                    .subtract(reference.state.bodies().get(i).velocity());
            double positionError = positionDifference.norm();
            rmsPosition += positionError * positionError;
            rmsVelocity += velocityDifference.normSquared();
            maximumPosition = Math.max(maximumPosition, positionError);
        }
        rmsPosition = Math.sqrt(rmsPosition / count) / radius;
        rmsVelocity = Math.sqrt(rmsVelocity / count) / circularSpeed;
        maximumPosition /= radius;

        GravityDiagnostics.Summary initialDiagnostics =
                GravityDiagnostics.measure(reference.tracker.initialState, GRAVITY);
        GravityDiagnostics.Summary endDiagnostics =
                GravityDiagnostics.measure(candidate.state, GRAVITY);
        double relativeEnergyDrift = normalizedEnergyChange(initialDiagnostics, endDiagnostics);
        double momentumScale = Math.max(
                initialDiagnostics.totalMass() * circularSpeed, 1e-30);
        double momentumDrift =
                endDiagnostics.linearMomentum().subtract(initialDiagnostics.linearMomentum()).norm()
                        / momentumScale;
        double initialAngular = Math.max(initialDiagnostics.angularMomentum().norm(), 1e-30);
        double angularDrift =
                endDiagnostics.angularMomentum().subtract(initialDiagnostics.angularMomentum()).norm()
                        / initialAngular;

        // Use the common finer reference trajectory for sampled excursion diagnostics,
        // so their sampling density does not depend on the candidate solver.
        double minimumRadius = reference.tracker.minimumSatelliteRadius / radius;
        double maximumRadius = reference.tracker.maximumSatelliteRadius / radius;
        double minimumPair = reference.tracker.minimumPairDistance / radius;

        return String.format(Locale.ROOT,
                "%.12g, %.12g, %.12g, %.12g, %s, %s, %d, %.12g, %.12g, %.12g, %.12g, %.12g, "
                        + "%.12g, %.12g, %.12g, %.12g, %.12g, %d, %d, %d",
                satelliteMass,
                satelliteMass / GravityLab51Scenario.CORE_MASS_ELECTRON_UNITS,
                radius, speedFactor, solver, setting, REFERENCE_STEPS, candidate.state.time(),
                rmsPosition, rmsVelocity, maximumPosition, relativeEnergyDrift,
                momentumDrift, angularDrift, minimumRadius, maximumRadius,
                minimumPair, candidate.acceptedSteps, candidate.rejectedAttempts,
                candidate.forceEvaluations);
    }

    private static final class Tracker {
        final GravityState initialState;
        double minimumSatelliteRadius = Double.POSITIVE_INFINITY;
        double maximumSatelliteRadius = 0.0;
        double minimumPairDistance = Double.POSITIVE_INFINITY;

        Tracker(GravityState initial) {
            initialState = initial;
            observe(initial);
        }

        void observe(GravityState state) {
            Vec3 centre = state.bodies().get(0).position();
            for (int i = 1; i < state.bodies().size(); i++) {
                double radius = state.bodies().get(i).position().subtract(centre).norm();
                minimumSatelliteRadius = Math.min(minimumSatelliteRadius, radius);
                maximumSatelliteRadius = Math.max(maximumSatelliteRadius, radius);
            }
            for (int i = 0; i < state.bodies().size(); i++) {
                for (int j = i + 1; j < state.bodies().size(); j++) {
                    double distance = state.bodies().get(i).position()
                            .subtract(state.bodies().get(j).position()).norm();
                    minimumPairDistance = Math.min(minimumPairDistance, distance);
                }
            }
        }
    }

    private static final class RunResult {
        final GravityState state;
        final Tracker tracker;
        final int acceptedSteps;
        final int rejectedAttempts;
        final long forceEvaluations;

        RunResult(GravityState state, Tracker tracker, int acceptedSteps,
                  int rejectedAttempts, long forceEvaluations) {
            this.state = state;
            this.tracker = tracker;
            this.acceptedSteps = acceptedSteps;
            this.rejectedAttempts = rejectedAttempts;
            this.forceEvaluations = forceEvaluations;
        }
    }
}
