package de.matrixgame.gravity;

import java.util.ArrayList;
import java.util.List;

/**
 * Analytic Newtonian two-body reference for an elliptic Kepler orbit.
 *
 * The relative orbit is described in its orbital plane with the pericentre
 * on +X and prograde motion toward +Y. The returned two bodies are placed
 * about the barycentre so total momentum is zero.
 *
 * All quantities use caller-declared coherent units. This is a Newtonian
 * analytic reference, not a relativistic ephemeris model.
 */
public final class KeplerOrbit {
    private static final double TWO_PI = 2.0 * Math.PI;
    private static final double SOLVER_TOLERANCE = 2.0e-14;
    private static final int MAX_ITERATIONS = 100;

    private final double gravitationalConstant;
    private final double mass1;
    private final double mass2;
    private final double semiMajorAxis;
    private final double eccentricity;
    private final double meanAnomalyAtEpoch;
    private final double totalMass;
    private final double meanMotion;

    public KeplerOrbit(double gravitationalConstant,
                       double mass1,
                       double mass2,
                       double semiMajorAxis,
                       double eccentricity,
                       double meanAnomalyAtEpoch) {
        requirePositiveFinite(gravitationalConstant, "gravitationalConstant");
        requirePositiveFinite(mass1, "mass1");
        requirePositiveFinite(mass2, "mass2");
        requirePositiveFinite(semiMajorAxis, "semiMajorAxis");
        if (!Double.isFinite(eccentricity) || eccentricity < 0.0 || eccentricity >= 1.0) {
            throw new IllegalArgumentException("elliptic eccentricity must satisfy 0 <= e < 1");
        }
        if (!Double.isFinite(meanAnomalyAtEpoch)) {
            throw new IllegalArgumentException("meanAnomalyAtEpoch must be finite");
        }

        this.gravitationalConstant = gravitationalConstant;
        this.mass1 = mass1;
        this.mass2 = mass2;
        this.semiMajorAxis = semiMajorAxis;
        this.eccentricity = eccentricity;
        this.meanAnomalyAtEpoch = meanAnomalyAtEpoch;
        this.totalMass = mass1 + mass2;
        if (!Double.isFinite(totalMass)) {
            throw new IllegalArgumentException("combined mass overflowed");
        }
        double mu = gravitationalConstant * totalMass;
        this.meanMotion = Math.sqrt(mu / (semiMajorAxis * semiMajorAxis * semiMajorAxis));
        if (!Double.isFinite(meanMotion) || meanMotion <= 0.0) {
            throw new IllegalArgumentException("orbital mean motion is outside the finite double range");
        }
    }

    /** Return the analytic barycentric state at elapsed time from the epoch. */
    public GravityState stateAt(double elapsedTime) {
        if (!Double.isFinite(elapsedTime)) {
            throw new IllegalArgumentException("elapsedTime must be finite");
        }

        double meanAnomaly = meanAnomalyAtEpoch + meanMotion * elapsedTime;
        if (!Double.isFinite(meanAnomaly)) {
            throw new IllegalArgumentException("mean anomaly overflowed; use a local elapsed-time epoch");
        }
        double eccentricAnomaly = solveEccentricAnomaly(meanAnomaly, eccentricity);
        double cosE = Math.cos(eccentricAnomaly);
        double sinE = Math.sin(eccentricAnomaly);
        double oneMinusECosE = 1.0 - eccentricity * cosE;
        double minorFactor = Math.sqrt(1.0 - eccentricity * eccentricity);

        double relativeX = semiMajorAxis * (cosE - eccentricity);
        double relativeY = semiMajorAxis * minorFactor * sinE;
        double eccentricRate = meanMotion / oneMinusECosE;
        double relativeVx = -semiMajorAxis * sinE * eccentricRate;
        double relativeVy = semiMajorAxis * minorFactor * cosE * eccentricRate;

        double fraction1 = mass1 / totalMass;
        double fraction2 = mass2 / totalMass;
        Vec3 relativePosition = new Vec3(relativeX, relativeY, 0.0);
        Vec3 relativeVelocity = new Vec3(relativeVx, relativeVy, 0.0);

        List<MassPoint> bodies = new ArrayList<MassPoint>(2);
        bodies.add(new MassPoint("mass-a", mass1,
                relativePosition.scale(-fraction2),
                relativeVelocity.scale(-fraction2)));
        bodies.add(new MassPoint("mass-b", mass2,
                relativePosition.scale(fraction1),
                relativeVelocity.scale(fraction1)));
        return new GravityState(elapsedTime, bodies);
    }

    /**
     * Solve M = E - e sin(E) for the elliptic eccentric anomaly.
     *
     * A safeguarded Newton iteration is used: every Newton candidate remains
     * inside a monotonic [-pi, pi] bracket; otherwise a bisection step is used.
     */
    public static double solveEccentricAnomaly(double meanAnomaly, double eccentricity) {
        if (!Double.isFinite(meanAnomaly)) {
            throw new IllegalArgumentException("meanAnomaly must be finite");
        }
        if (!Double.isFinite(eccentricity) || eccentricity < 0.0 || eccentricity >= 1.0) {
            throw new IllegalArgumentException("elliptic eccentricity must satisfy 0 <= e < 1");
        }

        double mean = Math.IEEEremainder(meanAnomaly, TWO_PI);
        if (eccentricity == 0.0) {
            return mean;
        }
        if (mean == 0.0) {
            return 0.0;
        }

        double low = -Math.PI;
        double high = Math.PI;
        double estimate = eccentricity < 0.8
                ? mean
                : Math.copySign(Math.PI, mean);

        for (int iteration = 0; iteration < MAX_ITERATIONS; iteration++) {
            double residual = estimate - eccentricity * Math.sin(estimate) - mean;
            if (Math.abs(residual) <= SOLVER_TOLERANCE) {
                return estimate;
            }

            if (residual > 0.0) {
                high = estimate;
            } else {
                low = estimate;
            }

            double derivative = 1.0 - eccentricity * Math.cos(estimate);
            double candidate = estimate - residual / derivative;
            if (!Double.isFinite(candidate) || candidate <= low || candidate >= high) {
                candidate = 0.5 * (low + high);
            }
            estimate = candidate;
        }

        double residual = estimate - eccentricity * Math.sin(estimate) - mean;
        if (Math.abs(residual) > 1.0e-12) {
            throw new ArithmeticException("Kepler solver did not converge; residual=" + residual);
        }
        return estimate;
    }

    public double gravitationalConstant() { return gravitationalConstant; }
    public double mass1() { return mass1; }
    public double mass2() { return mass2; }
    public double semiMajorAxis() { return semiMajorAxis; }
    public double eccentricity() { return eccentricity; }
    public double meanMotion() { return meanMotion; }

    public double orbitalPeriod() {
        return TWO_PI / meanMotion;
    }

    public double periapsisDistance() {
        return semiMajorAxis * (1.0 - eccentricity);
    }

    public double apoapsisDistance() {
        return semiMajorAxis * (1.0 + eccentricity);
    }

    private static void requirePositiveFinite(double value, String name) {
        if (!Double.isFinite(value) || value <= 0.0) {
            throw new IllegalArgumentException(name + " must be finite and positive");
        }
    }
}
