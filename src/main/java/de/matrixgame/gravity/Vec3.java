package de.matrixgame.gravity;

/** Immutable three-dimensional vector. Components use the simulation's declared length unit. */
public final class Vec3 {
    public static final Vec3 ZERO = new Vec3(0.0, 0.0, 0.0);

    private final double x;
    private final double y;
    private final double z;

    public Vec3(double x, double y, double z) {
        requireFinite(x, "x");
        requireFinite(y, "y");
        requireFinite(z, "z");
        this.x = x;
        this.y = y;
        this.z = z;
    }

    public double x() { return x; }
    public double y() { return y; }
    public double z() { return z; }

    public Vec3 add(Vec3 other) {
        return new Vec3(x + other.x, y + other.y, z + other.z);
    }

    public Vec3 subtract(Vec3 other) {
        return new Vec3(x - other.x, y - other.y, z - other.z);
    }

    public Vec3 scale(double factor) {
        requireFinite(factor, "factor");
        return new Vec3(x * factor, y * factor, z * factor);
    }

    public double dot(Vec3 other) {
        return x * other.x + y * other.y + z * other.z;
    }

    public Vec3 cross(Vec3 other) {
        return new Vec3(
                y * other.z - z * other.y,
                z * other.x - x * other.z,
                x * other.y - y * other.x);
    }

    public double normSquared() { return dot(this); }
    public double norm() { return Math.sqrt(normSquared()); }

    public boolean approximatelyEquals(Vec3 other, double tolerance) {
        return subtract(other).norm() <= tolerance;
    }

    private static void requireFinite(double value, String name) {
        if (!Double.isFinite(value)) {
            throw new IllegalArgumentException(name + " must be finite");
        }
    }

    @Override
    public String toString() {
        return "Vec3(" + x + ", " + y + ", " + z + ")";
    }
}
