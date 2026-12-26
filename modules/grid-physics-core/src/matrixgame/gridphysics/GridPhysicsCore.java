package matrixgame.gridphysics;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Small, deterministic geometry and mechanics foundation for Matrixgame.
 * It is deliberately independent of the existing simulator and Canvas.
 */
public final class GridPhysicsCore {
    private static final double MIN_ZOOM = 1.0e-9;
    private static final double MAX_ZOOM = 1.0e9;

    private GridPhysicsCore() { }

    public enum SpatialMode {
        PLANAR_2D(2, 4), VOLUME_3D(3, 8);

        private final int axes;
        private final int children;

        SpatialMode(int axes, int children) {
            this.axes = axes;
            this.children = children;
        }

        public int axes() { return axes; }
        public int childrenPerSubdivision() { return children; }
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

        public double distanceTo(Vec3 other, SpatialMode mode) {
            Vec3 delta = subtract(Objects.requireNonNull(other, "other"));
            double squared = delta.x * delta.x + delta.y * delta.y;
            if (Objects.requireNonNull(mode, "mode") == SpatialMode.VOLUME_3D) {
                squared += delta.z * delta.z;
            }
            return Math.sqrt(squared);
        }
    }

    /**
     * A recursive grid cell. ix/iy/iz are integer coordinates at this level.
     * Splitting preserves uniform areal or volumetric density.
     */
    public record GridCell(
            SpatialMode mode, int level, long ix, long iy, long iz,
            double sideLengthMeters, double massKg) {
        public GridCell {
            Objects.requireNonNull(mode, "mode");
            if (level < 0) throw new IllegalArgumentException("level must be >= 0");
            requirePositive(sideLengthMeters, "sideLengthMeters");
            requireNonNegative(massKg, "massKg");
            if (mode == SpatialMode.PLANAR_2D && iz != 0) {
                throw new IllegalArgumentException("PLANAR_2D cells must use iz=0");
            }
        }

        public double areaSquareMeters() {
            return sideLengthMeters * sideLengthMeters;
        }

        public double volumeCubicMeters() {
            if (mode != SpatialMode.VOLUME_3D) {
                throw new IllegalStateException("A planar cell has area, not volume");
            }
            return areaSquareMeters() * sideLengthMeters;
        }

        /** Surface density for a genuinely two-dimensional model: kg/m^2. */
        public double arealDensityKgPerSquareMeter() {
            if (mode != SpatialMode.PLANAR_2D) {
                throw new IllegalStateException("A 3D cell uses volumetric density");
            }
            return massKg / areaSquareMeters();
        }

        /** Volumetric density for a 3D model: kg/m^3. */
        public double densityKgPerCubicMeter() {
            return massKg / volumeCubicMeters();
        }

        /**
         * Density when a 2D cell is merely a top-down slice of a 3D body.
         * The caller must provide the represented physical thickness.
         */
        public double projected3dDensityKgPerCubicMeter(double thicknessMeters) {
            if (mode != SpatialMode.PLANAR_2D) {
                throw new IllegalStateException("Use densityKgPerCubicMeter for 3D cells");
            }
            requirePositive(thicknessMeters, "thicknessMeters");
            return massKg / (areaSquareMeters() * thicknessMeters);
        }

        public List<GridCell> subdivide() {
            double childSide = sideLengthMeters / 2.0;
            if (childSide == 0.0) {
                throw new ArithmeticException("Cell is too small to subdivide further");
            }
            double childMass = massKg / mode.childrenPerSubdivision();
            List<GridCell> children = new ArrayList<>(mode.childrenPerSubdivision());
            int zCount = mode == SpatialMode.VOLUME_3D ? 2 : 1;
            for (int dz = 0; dz < zCount; dz++) {
                for (int dy = 0; dy < 2; dy++) {
                    for (int dx = 0; dx < 2; dx++) {
                        children.add(new GridCell(mode, level + 1,
                                Math.addExact(Math.multiplyExact(ix, 2L), dx),
                                Math.addExact(Math.multiplyExact(iy, 2L), dy),
                                mode == SpatialMode.VOLUME_3D
                                        ? Math.addExact(Math.multiplyExact(iz, 2L), dz) : 0L,
                                childSide, childMass));
                    }
                }
            }
            return List.copyOf(children);
        }
    }

    public record ScreenPoint(double x, double y) {
        public ScreenPoint {
            requireFinite(x, "x");
            requireFinite(y, "y");
        }
    }

    /** Presentation-only camera transform; zoom never changes world coordinates. */
    public record Zoom2D(double pixelsPerMeter, double offsetX, double offsetY) {
        public Zoom2D {
            requirePositive(pixelsPerMeter, "pixelsPerMeter");
            requireFinite(offsetX, "offsetX");
            requireFinite(offsetY, "offsetY");
            if (pixelsPerMeter < MIN_ZOOM || pixelsPerMeter > MAX_ZOOM) {
                throw new IllegalArgumentException("pixelsPerMeter outside supported zoom range");
            }
        }

        public ScreenPoint worldToScreen(double worldX, double worldY) {
            return new ScreenPoint(worldX * pixelsPerMeter + offsetX,
                    worldY * pixelsPerMeter + offsetY);
        }

        public ScreenPoint screenToWorld(double screenX, double screenY) {
            return new ScreenPoint((screenX - offsetX) / pixelsPerMeter,
                    (screenY - offsetY) / pixelsPerMeter);
        }

        /** Zoom around the cursor so the world point beneath it stays fixed. */
        public Zoom2D zoomAt(double factor, double screenX, double screenY) {
            requirePositive(factor, "factor");
            ScreenPoint anchor = screenToWorld(screenX, screenY);
            double nextScale = clamp(pixelsPerMeter * factor, MIN_ZOOM, MAX_ZOOM);
            return new Zoom2D(nextScale,
                    screenX - anchor.x() * nextScale,
                    screenY - anchor.y() * nextScale);
        }

        public Zoom2D pan(double deltaScreenX, double deltaScreenY) {
            requireFinite(deltaScreenX, "deltaScreenX");
            requireFinite(deltaScreenY, "deltaScreenY");
            return new Zoom2D(pixelsPerMeter, offsetX + deltaScreenX, offsetY + deltaScreenY);
        }
    }

    /** Axis-aligned body used by the first deterministic collision solver. */
    public record Body(
            String id, SpatialMode mode, Vec3 positionMeters, Vec3 halfExtentsMeters,
            Vec3 velocityMetersPerSecond, double massKg, double restitution,
            boolean movable, double health, double maxHealth) {
        public Body {
            if (id == null || id.isBlank()) throw new IllegalArgumentException("id must not be blank");
            Objects.requireNonNull(mode, "mode");
            Objects.requireNonNull(positionMeters, "positionMeters");
            Objects.requireNonNull(halfExtentsMeters, "halfExtentsMeters");
            Objects.requireNonNull(velocityMetersPerSecond, "velocityMetersPerSecond");
            requirePositive(massKg, "massKg");
            requireRange(restitution, 0.0, 1.0, "restitution");
            requirePositive(maxHealth, "maxHealth");
            requireRange(health, 0.0, maxHealth, "health");
            if (halfExtentsMeters.x() <= 0 || halfExtentsMeters.y() <= 0
                    || (mode == SpatialMode.VOLUME_3D && halfExtentsMeters.z() <= 0)) {
                throw new IllegalArgumentException("Active half-extents must be positive");
            }
        }

        private Body withState(Vec3 nextPosition, Vec3 nextVelocity, double nextHealth) {
            return new Body(id, mode, nextPosition, halfExtentsMeters, nextVelocity,
                    massKg, restitution, movable, clamp(nextHealth, 0.0, maxHealth), maxHealth);
        }
    }

    public record CollisionSettings(
            double damagePerJoule, double impactDamageFraction,
            double positionCorrectionPercent, double penetrationSlopMeters) {
        public CollisionSettings {
            requireNonNegative(damagePerJoule, "damagePerJoule");
            requireRange(impactDamageFraction, 0.0, 1.0, "impactDamageFraction");
            requireRange(positionCorrectionPercent, 0.0, 1.0, "positionCorrectionPercent");
            requireNonNegative(penetrationSlopMeters, "penetrationSlopMeters");
        }

        public static CollisionSettings gameDefault() {
            return new CollisionSettings(1.0, 0.25, 0.8, 1.0e-6);
        }
    }

    public record CollisionOutcome(
            Body bodyA, Body bodyB, Vec3 normalAtoB, double penetrationMeters,
            double impactEnergyJoules, double impulseNewtonSeconds,
            double damageA, double damageB) { }

    /**
     * Detect and resolve one AABB collision. Returns empty when boxes do not overlap.
     * Damage is a configurable game abstraction based on relative impact energy;
     * it is not a universal law of material failure.
     */
    public static Optional<CollisionOutcome> collide(
            Body a, Body b, CollisionSettings settings) {
        Objects.requireNonNull(a, "a");
        Objects.requireNonNull(b, "b");
        Objects.requireNonNull(settings, "settings");
        if (a.id().equals(b.id())) throw new IllegalArgumentException("A body cannot collide with itself");
        if (a.mode() != b.mode()) throw new IllegalArgumentException("Body dimensions must match");

        double[] overlap = new double[3];
        double[] delta = new double[3];
        double[] relativeVelocity = new double[3];
        double[] halfA = {a.halfExtentsMeters().x(), a.halfExtentsMeters().y(), a.halfExtentsMeters().z()};
        double[] halfB = {b.halfExtentsMeters().x(), b.halfExtentsMeters().y(), b.halfExtentsMeters().z()};
        double[] posA = {a.positionMeters().x(), a.positionMeters().y(), a.positionMeters().z()};
        double[] posB = {b.positionMeters().x(), b.positionMeters().y(), b.positionMeters().z()};
        double[] velA = {a.velocityMetersPerSecond().x(), a.velocityMetersPerSecond().y(), a.velocityMetersPerSecond().z()};
        double[] velB = {b.velocityMetersPerSecond().x(), b.velocityMetersPerSecond().y(), b.velocityMetersPerSecond().z()};

        int axes = a.mode().axes();
        int minimumAxis = 0;
        for (int axis = 0; axis < axes; axis++) {
            delta[axis] = posB[axis] - posA[axis];
            relativeVelocity[axis] = velB[axis] - velA[axis];
            overlap[axis] = halfA[axis] + halfB[axis] - Math.abs(delta[axis]);
            if (overlap[axis] <= 0.0) return Optional.empty();
            if (overlap[axis] < overlap[minimumAxis]) minimumAxis = axis;
        }

        double[] normal = new double[3];
        double sign;
        if (delta[minimumAxis] > 0.0) sign = 1.0;
        else if (delta[minimumAxis] < 0.0) sign = -1.0;
        else sign = relativeVelocity[minimumAxis] > 0.0 ? -1.0 : 1.0;
        normal[minimumAxis] = sign;
        Vec3 contactNormal = new Vec3(normal[0], normal[1], normal[2]);
        double closingSpeed = Math.max(0.0,
                -(relativeVelocity[0] * normal[0]
                + relativeVelocity[1] * normal[1]
                + relativeVelocity[2] * normal[2]));

        double inverseMassA = a.movable() ? 1.0 / a.massKg() : 0.0;
        double inverseMassB = b.movable() ? 1.0 / b.massKg() : 0.0;
        double inverseMassSum = inverseMassA + inverseMassB;
        double impulse = 0.0;
        Vec3 velocityA = a.velocityMetersPerSecond();
        Vec3 velocityB = b.velocityMetersPerSecond();
        if (closingSpeed > 0.0 && inverseMassSum > 0.0) {
            double restitution = Math.min(a.restitution(), b.restitution());
            impulse = (1.0 + restitution) * closingSpeed / inverseMassSum;
            velocityA = velocityA.subtract(contactNormal.scale(impulse * inverseMassA));
            velocityB = velocityB.add(contactNormal.scale(impulse * inverseMassB));
        }

        double reducedMass = a.massKg() * b.massKg() / (a.massKg() + b.massKg());
        double impactEnergy = 0.5 * reducedMass * closingSpeed * closingSpeed;
        double totalDamage = impactEnergy * settings.impactDamageFraction() * settings.damagePerJoule();
        double damageA = totalDamage * b.massKg() / (a.massKg() + b.massKg());
        double damageB = totalDamage * a.massKg() / (a.massKg() + b.massKg());

        Vec3 positionA = a.positionMeters();
        Vec3 positionB = b.positionMeters();
        if (inverseMassSum > 0.0) {
            double correctionMagnitude = Math.max(overlap[minimumAxis] - settings.penetrationSlopMeters(), 0.0)
                    * settings.positionCorrectionPercent() / inverseMassSum;
            Vec3 correction = contactNormal.scale(correctionMagnitude);
            if (a.movable()) positionA = positionA.subtract(correction.scale(inverseMassA));
            if (b.movable()) positionB = positionB.add(correction.scale(inverseMassB));
        }

        Body nextA = a.withState(positionA, velocityA, a.health() - damageA);
        Body nextB = b.withState(positionB, velocityB, b.health() - damageB);
        return Optional.of(new CollisionOutcome(nextA, nextB, contactNormal,
                overlap[minimumAxis], impactEnergy, impulse, damageA, damageB));
    }

    public record AttackProfile(
            double rangeMeters, double damagePerHit,
            double attacksPerSecond, double maxMoveSpeedMetersPerSecond) {
        public AttackProfile {
            requireNonNegative(rangeMeters, "rangeMeters");
            requireNonNegative(damagePerHit, "damagePerHit");
            requirePositive(attacksPerSecond, "attacksPerSecond");
            requireNonNegative(maxMoveSpeedMetersPerSecond, "maxMoveSpeedMetersPerSecond");
        }
    }

    public record Combatant(
            String id, int team, SpatialMode mode, Vec3 positionMeters,
            double health, double maxHealth, AttackProfile profile,
            double nextAttackAtSeconds) {
        public Combatant {
            if (id == null || id.isBlank()) throw new IllegalArgumentException("id must not be blank");
            Objects.requireNonNull(mode, "mode");
            Objects.requireNonNull(positionMeters, "positionMeters");
            Objects.requireNonNull(profile, "profile");
            requirePositive(maxHealth, "maxHealth");
            requireRange(health, 0.0, maxHealth, "health");
            requireNonNegative(nextAttackAtSeconds, "nextAttackAtSeconds");
        }

        public boolean alive() { return health > 0.0; }

        private Combatant withHealthAndCooldown(double nextHealth, double nextAttackTime) {
            return new Combatant(id, team, mode, positionMeters,
                    clamp(nextHealth, 0.0, maxHealth), maxHealth, profile, nextAttackTime);
        }

        public Combatant moveToward(Vec3 target, double deltaSeconds) {
            Objects.requireNonNull(target, "target");
            requireNonNegative(deltaSeconds, "deltaSeconds");
            double distance = positionMeters.distanceTo(target, mode);
            double step = Math.min(distance, profile.maxMoveSpeedMetersPerSecond() * deltaSeconds);
            if (distance == 0.0 || step == 0.0) return this;
            Vec3 direction = target.subtract(positionMeters).scale(1.0 / distance);
            if (mode == SpatialMode.PLANAR_2D) direction = new Vec3(direction.x(), direction.y(), 0.0);
            return new Combatant(id, team, mode, positionMeters.add(direction.scale(step)),
                    health, maxHealth, profile, nextAttackAtSeconds);
        }
    }

    public record AttackOutcome(
            Combatant attackerAfter, Combatant targetAfter,
            boolean hit, double damageApplied, String reason) { }

    /** Resolve one in-range attack while enforcing team, life, range and cooldown rules. */
    public static AttackOutcome tryAttack(Combatant attacker, Combatant target, double nowSeconds) {
        Objects.requireNonNull(attacker, "attacker");
        Objects.requireNonNull(target, "target");
        requireNonNegative(nowSeconds, "nowSeconds");
        if (attacker.id().equals(target.id())) throw new IllegalArgumentException("A combatant cannot attack itself");
        if (attacker.mode() != target.mode()) throw new IllegalArgumentException("Combatant dimensions must match");
        if (!attacker.alive()) return new AttackOutcome(attacker, target, false, 0.0, "attacker-defeated");
        if (!target.alive()) return new AttackOutcome(attacker, target, false, 0.0, "target-defeated");
        if (attacker.team() == target.team()) return new AttackOutcome(attacker, target, false, 0.0, "same-team");
        if (nowSeconds + 1.0e-12 < attacker.nextAttackAtSeconds()) {
            return new AttackOutcome(attacker, target, false, 0.0, "cooldown");
        }
        double distance = attacker.positionMeters().distanceTo(target.positionMeters(), attacker.mode());
        if (distance > attacker.profile().rangeMeters()) {
            return new AttackOutcome(attacker, target, false, 0.0, "out-of-range");
        }
        double damage = Math.min(target.health(), attacker.profile().damagePerHit());
        double nextAttackTime = nowSeconds + 1.0 / attacker.profile().attacksPerSecond();
        Combatant nextAttacker = attacker.withHealthAndCooldown(attacker.health(), nextAttackTime);
        Combatant nextTarget = target.withHealthAndCooldown(target.health() - damage, target.nextAttackAtSeconds());
        return new AttackOutcome(nextAttacker, nextTarget, true, damage, "hit");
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
