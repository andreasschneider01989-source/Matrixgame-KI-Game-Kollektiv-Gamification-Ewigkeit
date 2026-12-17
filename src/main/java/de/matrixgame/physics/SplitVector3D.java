package de.matrixgame.physics;

/**
 * Three-dimensional coordinate represented by a high and low double per axis.
 *
 * This is useful when a large world origin and a small local displacement
 * must coexist. It does not create information absent from the input values;
 * construct local offsets separately instead of first adding them to a huge
 * ordinary double.
 */
public final class SplitVector3D {
    private final double xHigh, xLow;
    private final double yHigh, yLow;
    private final double zHigh, zLow;

    private SplitVector3D(double xHigh, double xLow,
                          double yHigh, double yLow,
                          double zHigh, double zLow) {
        this.xHigh = xHigh;
        this.xLow = xLow;
        this.yHigh = yHigh;
        this.yLow = yLow;
        this.zHigh = zHigh;
        this.zLow = zLow;
    }

    public static SplitVector3D of(double x, double y, double z) {
        if (!Double.isFinite(x) || !Double.isFinite(y) || !Double.isFinite(z)) {
            throw new IllegalArgumentException("coordinates must be finite");
        }
        return new SplitVector3D(x, 0.0, y, 0.0, z, 0.0);
    }

    public static SplitVector3D of(Vector3D vector) {
        if (vector == null || !vector.isFinite()) throw new IllegalArgumentException("finite vector is required");
        return of(vector.getX(), vector.getY(), vector.getZ());
    }

    public SplitVector3D add(Vector3D displacement) {
        if (displacement == null || !displacement.isFinite()) {
            throw new IllegalArgumentException("finite displacement is required");
        }
        DoubleDouble x = add(xHigh, xLow, displacement.getX(), 0.0);
        DoubleDouble y = add(yHigh, yLow, displacement.getY(), 0.0);
        DoubleDouble z = add(zHigh, zLow, displacement.getZ(), 0.0);
        return new SplitVector3D(x.high, x.low, y.high, y.low, z.high, z.low);
    }

    public SplitVector3D add(SplitVector3D other) {
        if (other == null) throw new IllegalArgumentException("other vector is required");
        DoubleDouble x = add(xHigh, xLow, other.xHigh, other.xLow);
        DoubleDouble y = add(yHigh, yLow, other.yHigh, other.yLow);
        DoubleDouble z = add(zHigh, zLow, other.zHigh, other.zLow);
        return new SplitVector3D(x.high, x.low, y.high, y.low, z.high, z.low);
    }

    /** Return this minus other without first rounding the large absolute coordinates. */
    public Vector3D subtract(SplitVector3D other) {
        if (other == null) throw new IllegalArgumentException("other vector is required");
        DoubleDouble x = add(xHigh, xLow, -other.xHigh, -other.xLow);
        DoubleDouble y = add(yHigh, yLow, -other.yHigh, -other.yLow);
        DoubleDouble z = add(zHigh, zLow, -other.zHigh, -other.zLow);
        return new Vector3D(x.high + x.low, y.high + y.low, z.high + z.low);
    }

    /** Scale with a fused multiply-add residual to retain the low component. */
    public SplitVector3D scale(double factor) {
        if (!Double.isFinite(factor)) throw new IllegalArgumentException("factor must be finite");
        DoubleDouble x = multiply(xHigh, xLow, factor);
        DoubleDouble y = multiply(yHigh, yLow, factor);
        DoubleDouble z = multiply(zHigh, zLow, factor);
        return new SplitVector3D(x.high, x.low, y.high, y.low, z.high, z.low);
    }

    public double distanceTo(SplitVector3D other) {
        return subtract(other).length();
    }

    /** Cross product with a Vector3D, retaining product residuals until the final components. */
    public Vector3D cross(Vector3D other) {
        if (other == null || !other.isFinite()) throw new IllegalArgumentException("finite vector is required");
        DoubleDouble yz1 = multiply(yHigh, yLow, other.getZ());
        DoubleDouble yz2 = multiply(zHigh, zLow, other.getY());
        DoubleDouble zx1 = multiply(zHigh, zLow, other.getX());
        DoubleDouble zx2 = multiply(xHigh, xLow, other.getZ());
        DoubleDouble xy1 = multiply(xHigh, xLow, other.getY());
        DoubleDouble xy2 = multiply(yHigh, yLow, other.getX());
        DoubleDouble cx = add(yz1.high, yz1.low, -yz2.high, -yz2.low);
        DoubleDouble cy = add(zx1.high, zx1.low, -zx2.high, -zx2.low);
        DoubleDouble cz = add(xy1.high, xy1.low, -xy2.high, -xy2.low);
        return new Vector3D(cx.high + cx.low, cy.high + cy.low, cz.high + cz.low);
    }

    /**
     * Lossy convenience conversion. Prefer subtract() for local physics
     * differences and keep the split representation for world positions.
     */
    public Vector3D toVector3D() {
        return new Vector3D(xHigh + xLow, yHigh + yLow, zHigh + zLow);
    }

    public double getXHigh() { return xHigh; }
    public double getXLow() { return xLow; }
    public double getYHigh() { return yHigh; }
    public double getYLow() { return yLow; }
    public double getZHigh() { return zHigh; }
    public double getZLow() { return zLow; }

    private static DoubleDouble add(double aHigh, double aLow, double bHigh, double bLow) {
        double sum = aHigh + bHigh;
        double virtualB = sum - aHigh;
        double error = (aHigh - (sum - virtualB)) + (bHigh - virtualB);
        error += aLow + bLow;
        double high = sum + error;
        double low = error - (high - sum);
        return new DoubleDouble(high, low);
    }

    private static DoubleDouble multiply(double highPart, double lowPart, double factor) {
        double product = highPart * factor;
        double error = Math.fma(highPart, factor, -product) + lowPart * factor;
        double high = product + error;
        double low = error - (high - product);
        return new DoubleDouble(high, low);
    }

    private static final class DoubleDouble {
        final double high;
        final double low;
        DoubleDouble(double high, double low) {
            this.high = high;
            this.low = low;
        }
    }
}
