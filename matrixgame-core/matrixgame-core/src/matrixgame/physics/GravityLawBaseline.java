package matrixgame.physics;

/** Conditional radial-flux baseline; it is not an empirical test of spatial dimension. */
public final class GravityLawBaseline {
    private GravityLawBaseline() {}

    /**
     * Relative radial field at radius multiplier lambda, assuming conserved flux,
     * spherical symmetry, and Euclidean spatial dimension d: I(lambda r)/I(r)=lambda^(1-d).
     */
    public static double radialFluxRelativeIntensity(int spatialDimensions, double radiusMultiplier) {
        if (spatialDimensions < 2) throw new IllegalArgumentException("spatialDimensions must be at least 2");
        if (!Double.isFinite(radiusMultiplier) || radiusMultiplier <= 0.0) {
            throw new IllegalArgumentException("radiusMultiplier must be finite and positive");
        }
        return Math.pow(radiusMultiplier, 1 - spatialDimensions);
    }

    /** Number of equal cubic cells when each axis is split into the given number of parts. */
    public static long cubeCellCount(int subdivisionsPerAxis) {
        if (subdivisionsPerAxis < 1) throw new IllegalArgumentException("subdivisionsPerAxis must be positive");
        long parts = subdivisionsPerAxis;
        return Math.multiplyExact(Math.multiplyExact(parts, parts), parts);
    }
}
