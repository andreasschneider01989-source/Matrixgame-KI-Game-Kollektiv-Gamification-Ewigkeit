package de.matrixgame.physics;

/**
 * Cubic Hermite dense-output interpolation between two accepted physics states.
 *
 * The interpolator is for rendering and observation at intermediate times.
 * It does not advance the physical simulation or create additional solver steps.
 */
public final class OrbitHermiteInterpolator {
    private OrbitHermiteInterpolator() { }

    public static final class StateSample {
        private final SplitVector3D positionM;
        private final Vector3D velocityMPerS;

        private StateSample(SplitVector3D positionM, Vector3D velocityMPerS) {
            this.positionM = positionM;
            this.velocityMPerS = velocityMPerS;
        }

        public SplitVector3D getPositionM() { return positionM; }
        public Vector3D getVelocityMPerS() { return velocityMPerS.clone(); }
    }

    /**
     * Interpolate within [startTime, endTime].
     *
     * Positions are evaluated in a local displacement form around startPosition,
     * so a large global coordinate does not erase the smaller endpoint delta.
     */
    public static StateSample interpolate(
            SimulationTime startTime,
            SimulationTime endTime,
            SplitVector3D startPositionM,
            Vector3D startVelocityMPerS,
            SplitVector3D endPositionM,
            Vector3D endVelocityMPerS,
            SimulationTime sampleTime) {

        if (startTime == null || endTime == null || sampleTime == null
                || startPositionM == null || endPositionM == null
                || startVelocityMPerS == null || endVelocityMPerS == null) {
            throw new IllegalArgumentException("all endpoint states and times are required");
        }
        if (!startVelocityMPerS.isFinite() || !endVelocityMPerS.isFinite()) {
            throw new IllegalArgumentException("endpoint velocities must be finite");
        }
        if (endTime.compareTo(startTime) <= 0) {
            throw new IllegalArgumentException("endTime must be later than startTime");
        }
        if (sampleTime.compareTo(startTime) < 0 || sampleTime.compareTo(endTime) > 0) {
            throw new IllegalArgumentException("sampleTime must lie inside the endpoint interval");
        }

        double duration = endTime.secondsSince(startTime);
        double elapsed = sampleTime.secondsSince(startTime);
        if (!(duration > 0.0) || !Double.isFinite(duration)) {
            throw new IllegalArgumentException("endpoint interval must have a finite positive duration");
        }
        double u = Math.max(0.0, Math.min(1.0, elapsed / duration));
        double u2 = u * u;
        double u3 = u2 * u;

        double h01 = -2.0 * u3 + 3.0 * u2;
        double h10 = u3 - 2.0 * u2 + u;
        double h11 = u3 - u2;

        Vector3D displacement = endPositionM.subtract(startPositionM);
        SplitVector3D position = startPositionM
            .add(displacement.scale(h01))
            .add(startVelocityMPerS.scale(duration * h10))
            .add(endVelocityMPerS.scale(duration * h11));

        double dh01 = -6.0 * u2 + 6.0 * u;
        double dh10 = 3.0 * u2 - 4.0 * u + 1.0;
        double dh11 = 3.0 * u2 - 2.0 * u;
        Vector3D velocity = displacement.scale(dh01 / duration)
            .add(startVelocityMPerS.scale(dh10))
            .add(endVelocityMPerS.scale(dh11));

        return new StateSample(position, velocity);
    }
}
