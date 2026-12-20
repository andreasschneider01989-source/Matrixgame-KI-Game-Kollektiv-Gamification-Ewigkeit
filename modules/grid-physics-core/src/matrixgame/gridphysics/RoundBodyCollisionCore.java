package matrixgame.gridphysics;

import java.util.Objects;
import java.util.Optional;

/**
 * Dependency-free reference mechanics for circular 2D disks and spherical 3D bodies.
 *
 * This is a frictionless, non-rotating, instantaneous normal-impulse model.
 * It is not a Hertz contact solver, finite-element model, or calibrated material model.
 */
public final class RoundBodyCollisionCore {
    private static final double ZERO_EPSILON = 1.0e-12;

    private RoundBodyCollisionCore() { }

    public enum Dimension {
        CIRCLE_2D(2), SPHERE_3D(3);

        private final int axes;
        Dimension(int axes) { this.axes = axes; }
        public int axes() { return axes; }
    }

    public record Vec3(double x, double y, double z) {
        public Vec3 {
            requireFinite(x, "x");
            requireFinite(y, "y");
            requireFinite(z, "z");
        }
        public Vec3 add(Vec3 other) {
            Objects.requireNonNull(other, "other");
            return new Vec3(x + other.x, y + other.y, z + other.z);
        }
        public Vec3 subtract(Vec3 other) {
            Objects.requireNonNull(other, "other");
            return new Vec3(x - other.x, y - other.y, z - other.z);
        }
        public Vec3 scale(double factor) {
            requireFinite(factor, "factor");
            return new Vec3(x * factor, y * factor, z * factor);
        }
        public double dot(Vec3 other) {
            Objects.requireNonNull(other, "other");
            return x * other.x + y * other.y + z * other.z;
        }
        public double length() { return Math.sqrt(dot(this)); }
    }

    /**
     * Material parameters for the game/teaching model.
     *
     * restitution is dimensionless. heatFraction and deformationFraction partition
     * the normal translational energy dissipated by an inelastic impact. The remaining
     * fraction is retained as an explicit unallocated energy ledger entry.
     * damagePerJoule is a gameplay conversion, not a physical material law.
     */
    public record Material(
            String id,
            double restitution,
            double heatFraction,
            double deformationFraction,
            double specificHeatCapacityJPerKgKelvin,
            double damageThresholdJoules,
            double damagePerJoule) {
        public Material {
            if (id == null || id.isBlank()) throw new IllegalArgumentException("material id must not be blank");
            requireRange(restitution, 0.0, 1.0, "restitution");
            requireRange(heatFraction, 0.0, 1.0, "heatFraction");
            requireRange(deformationFraction, 0.0, 1.0, "deformationFraction");
            if (heatFraction + deformationFraction > 1.0 + ZERO_EPSILON) {
                throw new IllegalArgumentException("heatFraction + deformationFraction must be <= 1");
            }
            requirePositive(specificHeatCapacityJPerKgKelvin, "specificHeatCapacityJPerKgKelvin");
            requireNonNegative(damageThresholdJoules, "damageThresholdJoules");
            requireNonNegative(damagePerJoule, "damagePerJoule");
        }
    }

    /**
     * A homogeneous round body. Density and mass must agree with the selected geometry.
     * CIRCLE_2D uses areal density (kg/m^2); SPHERE_3D uses volumetric density (kg/m^3).
     */
    public record Body(
            String id,
            Dimension dimension,
            Vec3 positionMeters,
            Vec3 velocityMetersPerSecond,
            double radiusMeters,
            double massKg,
            double density,
            Material material,
            boolean movable,
            double health,
            double maxHealth) {
        public Body {
            if (id == null || id.isBlank()) throw new IllegalArgumentException("body id must not be blank");
            Objects.requireNonNull(dimension, "dimension");
            Objects.requireNonNull(positionMeters, "positionMeters");
            Objects.requireNonNull(velocityMetersPerSecond, "velocityMetersPerSecond");
            Objects.requireNonNull(material, "material");
            requirePositive(radiusMeters, "radiusMeters");
            requirePositive(massKg, "massKg");
            requirePositive(density, "density");
            requirePositive(maxHealth, "maxHealth");
            requireRange(health, 0.0, maxHealth, "health");
            if (dimension == Dimension.CIRCLE_2D
                    && (Math.abs(positionMeters.z()) > ZERO_EPSILON
                    || Math.abs(velocityMetersPerSecond.z()) > ZERO_EPSILON)) {
                throw new IllegalArgumentException("2D circles must have z=0 and vz=0");
            }
            double geometricMeasure = measure(dimension, radiusMeters);
            double expectedMass = density * geometricMeasure;
            requirePositive(expectedMass, "density-times-geometric-measure");
            double massScale = Math.max(expectedMass, massKg);
            double tolerance = Math.max(1.0e-9 * massScale,
                    8.0 * Math.max(Math.ulp(expectedMass), Math.ulp(massKg)));
            if (Math.abs(expectedMass - massKg) > tolerance) {
                throw new IllegalArgumentException("mass and density are inconsistent with radius and dimension");
            }
        }

        public static Body disk(
                String id, double x, double y, double vx, double vy,
                double radiusMeters, double arealDensityKgPerSquareMeter,
                Material material, boolean movable, double health, double maxHealth) {
            double mass = arealDensityKgPerSquareMeter * measure(Dimension.CIRCLE_2D, radiusMeters);
            return new Body(id, Dimension.CIRCLE_2D,
                    new Vec3(x, y, 0.0), new Vec3(vx, vy, 0.0),
                    radiusMeters, mass, arealDensityKgPerSquareMeter,
                    material, movable, health, maxHealth);
        }

        public static Body sphere(
                String id, double x, double y, double z,
                double vx, double vy, double vz,
                double radiusMeters, double densityKgPerCubicMeter,
                Material material, boolean movable, double health, double maxHealth) {
            double mass = densityKgPerCubicMeter * measure(Dimension.SPHERE_3D, radiusMeters);
            return new Body(id, Dimension.SPHERE_3D,
                    new Vec3(x, y, z), new Vec3(vx, vy, vz),
                    radiusMeters, mass, densityKgPerCubicMeter,
                    material, movable, health, maxHealth);
        }

        public String densityUnit() {
            return dimension == Dimension.CIRCLE_2D ? "kg/m^2" : "kg/m^3";
        }

        private Body withState(Vec3 nextPosition, Vec3 nextVelocity, double nextHealth) {
            return new Body(id, dimension, nextPosition, nextVelocity, radiusMeters,
                    massKg, density, material, movable,
                    clamp(nextHealth, 0.0, maxHealth), maxHealth);
        }
    }

    public record CollisionSettings(double positionCorrectionPercent, double penetrationSlopMeters) {
        public CollisionSettings {
            requireRange(positionCorrectionPercent, 0.0, 1.0, "positionCorrectionPercent");
            requireNonNegative(penetrationSlopMeters, "penetrationSlopMeters");
        }
        public static CollisionSettings gameDefault() {
            return new CollisionSettings(0.8, 1.0e-6);
        }
    }

    public record CollisionOutcome(
            Body bodyA,
            Body bodyB,
            Vec3 normalAtoB,
            double penetrationMeters,
            double effectiveRestitution,
            double closingSpeedMetersPerSecond,
            double normalImpulseNewtonSeconds,
            double incomingNormalEnergyJoules,
            double outgoingNormalEnergyJoules,
            double dissipatedNormalEnergyJoules,
            double heatEnergyJoules,
            double deformationEnergyJoules,
            double unallocatedDissipationJoules,
            double equilibriumTemperatureRiseKelvin,
            double damageA,
            double damageB) { }

    /** Detects and resolves one disk-disk or sphere-sphere impact. */
    public static Optional<CollisionOutcome> collide(Body a, Body b, CollisionSettings settings) {
        Objects.requireNonNull(a, "a");
        Objects.requireNonNull(b, "b");
        Objects.requireNonNull(settings, "settings");
        if (a.id().equals(b.id())) throw new IllegalArgumentException("a body cannot collide with itself");
        if (a.dimension() != b.dimension()) throw new IllegalArgumentException("2D and 3D bodies cannot collide implicitly");

        Vec3 delta = b.positionMeters().subtract(a.positionMeters());
        if (a.dimension() == Dimension.CIRCLE_2D) delta = new Vec3(delta.x(), delta.y(), 0.0);
        double centerDistance = delta.length();
        double penetration = a.radiusMeters() + b.radiusMeters() - centerDistance;
        if (penetration < 0.0) return Optional.empty();

        Vec3 relativeVelocity = b.velocityMetersPerSecond().subtract(a.velocityMetersPerSecond());
        if (a.dimension() == Dimension.CIRCLE_2D) {
            relativeVelocity = new Vec3(relativeVelocity.x(), relativeVelocity.y(), 0.0);
        }
        Vec3 normal;
        if (centerDistance > ZERO_EPSILON) {
            normal = delta.scale(1.0 / centerDistance);
        } else {
            double relativeSpeed = relativeVelocity.length();
            normal = relativeSpeed > ZERO_EPSILON
                    ? relativeVelocity.scale(-1.0 / relativeSpeed)
                    : new Vec3(1.0, 0.0, 0.0);
        }

        double normalRelativeSpeed = relativeVelocity.dot(normal);
        double closingSpeed = Math.max(0.0, -normalRelativeSpeed);
        double inverseMassA = a.movable() ? 1.0 / a.massKg() : 0.0;
        double inverseMassB = b.movable() ? 1.0 / b.massKg() : 0.0;
        double inverseMassSum = inverseMassA + inverseMassB;
        double reducedEffectiveMass = inverseMassSum > 0.0 ? 1.0 / inverseMassSum : 0.0;

        double restitution = Math.min(a.material().restitution(), b.material().restitution());
        double impulse = 0.0;
        Vec3 nextVelocityA = a.velocityMetersPerSecond();
        Vec3 nextVelocityB = b.velocityMetersPerSecond();
        if (closingSpeed > 0.0 && inverseMassSum > 0.0) {
            impulse = (1.0 + restitution) * closingSpeed / inverseMassSum;
            nextVelocityA = nextVelocityA.subtract(normal.scale(impulse * inverseMassA));
            nextVelocityB = nextVelocityB.add(normal.scale(impulse * inverseMassB));
        }

        double incomingEnergy = 0.5 * reducedEffectiveMass * closingSpeed * closingSpeed;
        double dissipatedEnergy = incomingEnergy * (1.0 - restitution * restitution);
        double outgoingEnergy = incomingEnergy - dissipatedEnergy;
        double heatFraction = (a.material().heatFraction() + b.material().heatFraction()) / 2.0;
        double deformationFraction = (a.material().deformationFraction() + b.material().deformationFraction()) / 2.0;
        double heatEnergy = dissipatedEnergy * heatFraction;
        double deformationEnergy = dissipatedEnergy * deformationFraction;
        double unallocatedEnergy = Math.max(0.0, dissipatedEnergy - heatEnergy - deformationEnergy);
        double combinedHeatCapacity = a.massKg() * a.material().specificHeatCapacityJPerKgKelvin()
                + b.massKg() * b.material().specificHeatCapacityJPerKgKelvin();
        double temperatureRise = combinedHeatCapacity > 0.0 ? heatEnergy / combinedHeatCapacity : 0.0;

        double damageA = damageFrom(deformationEnergy / 2.0, a.material());
        double damageB = damageFrom(deformationEnergy / 2.0, b.material());

        Vec3 nextPositionA = a.positionMeters();
        Vec3 nextPositionB = b.positionMeters();
        if (penetration > 0.0 && inverseMassSum > 0.0) {
            double correctionMagnitude = Math.max(penetration - settings.penetrationSlopMeters(), 0.0)
                    * settings.positionCorrectionPercent() / inverseMassSum;
            Vec3 correction = normal.scale(correctionMagnitude);
            if (a.movable()) nextPositionA = nextPositionA.subtract(correction.scale(inverseMassA));
            if (b.movable()) nextPositionB = nextPositionB.add(correction.scale(inverseMassB));
        }

        Body nextA = a.withState(nextPositionA, nextVelocityA, a.health() - damageA);
        Body nextB = b.withState(nextPositionB, nextVelocityB, b.health() - damageB);
        return Optional.of(new CollisionOutcome(nextA, nextB, normal, penetration, restitution,
                closingSpeed, impulse, incomingEnergy, outgoingEnergy, dissipatedEnergy,
                heatEnergy, deformationEnergy, unallocatedEnergy, temperatureRise, damageA, damageB));
    }

    public static double measure(Dimension dimension, double radiusMeters) {
        Objects.requireNonNull(dimension, "dimension");
        requirePositive(radiusMeters, "radiusMeters");
        double measure = dimension == Dimension.CIRCLE_2D
                ? Math.PI * radiusMeters * radiusMeters
                : (4.0 / 3.0) * Math.PI * radiusMeters * radiusMeters * radiusMeters;
        requirePositive(measure, "geometricMeasure");
        return measure;
    }

    private static double damageFrom(double allocatedDeformationEnergy, Material material) {
        return Math.max(0.0, allocatedDeformationEnergy - material.damageThresholdJoules())
                * material.damagePerJoule();
    }

    private static void requireFinite(double value, String name) {
        if (!Double.isFinite(value)) throw new IllegalArgumentException(name + " must be finite");
    }
    private static void requirePositive(double value, String name) {
        requireFinite(value, name);
        if (value <= 0.0) throw new IllegalArgumentException(name + " must be > 0");
    }
    private static void requireNonNegative(double value, String name) {
        requireFinite(value, name);
        if (value < 0.0) throw new IllegalArgumentException(name + " must be >= 0");
    }
    private static void requireRange(double value, double minimum, double maximum, String name) {
        requireFinite(value, name);
        if (value < minimum || value > maximum) {
            throw new IllegalArgumentException(name + " must be in [" + minimum + ", " + maximum + "]");
        }
    }
    private static double clamp(double value, double minimum, double maximum) {
        return Math.max(minimum, Math.min(maximum, value));
    }
}
