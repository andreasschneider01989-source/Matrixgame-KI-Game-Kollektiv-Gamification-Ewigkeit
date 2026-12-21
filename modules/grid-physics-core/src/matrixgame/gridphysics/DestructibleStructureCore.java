package matrixgame.gridphysics;

import java.util.Objects;

/**
 * Destructible structures and construction sites for Matrixgame.
 *
 * This module deliberately does not calculate collisions. It accepts damage
 * already calculated by a weapon or by RoundBodyCollisionCore and applies it to
 * a finite-health structure. Construction sites are Structures from their first
 * material deposit, so they are targetable before completion.
 *
 * The model uses game/teaching units unless a caller explicitly supplies joules.
 */
public final class DestructibleStructureCore {
    private static final double EPS = 1.0e-10;

    private DestructibleStructureCore() { }

    public enum StructureKind {
        HQ(3.2), BARRACKS(1.45), TOWER(1.30), STORAGE(1.20), FARM(0.90),
        GREENHOUSE(1.00), RESEARCH_LAB(1.10), WORKSHOP(1.15), RELAY(0.85),
        OUTPOST(1.00), WONDER(2.40);

        private final double healthMultiplier;
        StructureKind(double healthMultiplier) { this.healthMultiplier = healthMultiplier; }
        public double healthMultiplier() { return healthMultiplier; }
    }

    public enum MaterialClass {
        EARTH(0.65, 1.45), TIMBER(0.85, 1.15), STONE(1.25, 0.90),
        METAL(1.75, 0.72), CRYSTAL_COMPOSITE(1.35, 0.82);

        private final double strengthMultiplier;
        private final double impactResistance;
        MaterialClass(double strengthMultiplier, double impactResistance) {
            this.strengthMultiplier = strengthMultiplier;
            this.impactResistance = impactResistance;
        }
        public double strengthMultiplier() { return strengthMultiplier; }
        public double impactResistance() { return impactResistance; }
    }

    /** Immutable world-space coordinate. */
    public record Vec3(double x, double y, double z) {
        public Vec3 {
            requireFinite(x, "x");
            requireFinite(y, "y");
            requireFinite(z, "z");
        }
    }

    /**
     * Immutable structure state. A construction site uses the same type as a
     * completed building; constructionProgress is between 0 and 1. A site with
     * deposited material has finite health and can be damaged or destroyed.
     *
     * Mass is partitioned into exactly one of activeMassKg, rubbleMassKg or
     * recoveredMassKg. Destruction and salvage only transfer between accounts.
     */
    public record Structure(
            long id,
            int team,
            StructureKind kind,
            MaterialClass material,
            Vec3 position,
            double targetMassKg,
            double activeMassKg,
            double rubbleMassKg,
            double recoveredMassKg,
            double constructionProgress,
            double health,
            double maxHealth,
            boolean destroyed) {
        public Structure {
            if (id < 0) throw new IllegalArgumentException("id must be >= 0");
            Objects.requireNonNull(kind, "kind");
            Objects.requireNonNull(material, "material");
            Objects.requireNonNull(position, "position");
            requireFiniteNonNegative(targetMassKg, "targetMassKg");
            requireFiniteNonNegative(activeMassKg, "activeMassKg");
            requireFiniteNonNegative(rubbleMassKg, "rubbleMassKg");
            requireFiniteNonNegative(recoveredMassKg, "recoveredMassKg");
            requireRange(constructionProgress, 0.0, 1.0, "constructionProgress");
            requireFiniteNonNegative(health, "health");
            requireFiniteNonNegative(maxHealth, "maxHealth");
            double accountedMass = activeMassKg + rubbleMassKg + recoveredMassKg;
            double massTolerance = 1.0e-9 * Math.max(1.0, targetMassKg);
            if (Math.abs(accountedMass - targetMassKg) > massTolerance) {
                throw new IllegalArgumentException("active + rubble + recovered mass must equal targetMassKg");
            }
            if (targetMassKg > EPS && maxHealth <= EPS) {
                throw new IllegalArgumentException("non-empty structure must have positive maxHealth");
            }
            if (health > maxHealth + 1e-8) throw new IllegalArgumentException("health exceeds maxHealth");
            if (destroyed && (health > EPS || activeMassKg > EPS)) {
                throw new IllegalArgumentException("destroyed structure cannot retain health or active mass");
            }
        }

        public boolean operational() {
            return !destroyed && constructionProgress >= 1.0 - EPS && health > EPS;
        }

        public boolean targetable() {
            return !destroyed && activeMassKg > EPS && health > EPS;
        }

        public boolean underConstruction() {
            return !destroyed && constructionProgress < 1.0 - EPS;
        }

        public double accountedMassKg() {
            return activeMassKg + rubbleMassKg + recoveredMassKg;
        }
    }

    public record DamageReport(
            Structure before,
            Structure after,
            double requestedDamage,
            double appliedDamage,
            double overkill,
            boolean destroyedNow) { }

    public record SalvageReport(
            Structure before,
            Structure after,
            double recoveredMassKg,
            double remainingRubbleMassKg) { }

    public record MatterLedger(
            double initialMassKg,
            double activeStructureMassKg,
            double rubbleMassKg,
            double recoveredMassKg) {
        public MatterLedger {
            requireFiniteNonNegative(initialMassKg, "initialMassKg");
            requireFiniteNonNegative(activeStructureMassKg, "activeStructureMassKg");
            requireFiniteNonNegative(rubbleMassKg, "rubbleMassKg");
            requireFiniteNonNegative(recoveredMassKg, "recoveredMassKg");
        }
        public double currentMassKg() {
            return activeStructureMassKg + rubbleMassKg + recoveredMassKg;
        }
        public double driftKg() { return currentMassKg() - initialMassKg; }
    }

    /**
     * Create a paid-for construction site. All supplied material is already
     * physically present at the site; progress controls structural strength,
     * not whether the material exists. No construction material is created.
     */
    public static Structure createConstructionSite(
            long id, int team, StructureKind kind, MaterialClass material,
            Vec3 position, double depositedMaterialMassKg, double initialProgress) {
        requireFinitePositive(depositedMaterialMassKg, "depositedMaterialMassKg");
        requireRange(initialProgress, 0.01, 1.0, "initialProgress");
        double maxHealth = maxHealth(kind, material, depositedMaterialMassKg);
        double stageFactor = stageStrength(initialProgress);
        return new Structure(id, team, kind, material, position,
                depositedMaterialMassKg, depositedMaterialMassKg, 0.0, 0.0,
                initialProgress, maxHealth * stageFactor, maxHealth, false);
    }

    /** Create an already completed structure from an explicit material mass. */
    public static Structure createCompletedBuilding(
            long id, int team, StructureKind kind, MaterialClass material,
            Vec3 position, double structuralMassKg) {
        requireFinitePositive(structuralMassKg, "structuralMassKg");
        double maxHealth = maxHealth(kind, material, structuralMassKg);
        return new Structure(id, team, kind, material, position,
                structuralMassKg, structuralMassKg, 0.0, 0.0,
                1.0, maxHealth, maxHealth, false);
    }

    /**
     * Advance construction after a builder has spent one work increment.
     * This is not a free heal: it raises the supported structural strength up
     * to the mass-based maximum already deposited at the site.
     */
    public static Structure advanceConstruction(Structure site, double progressIncrement) {
        Objects.requireNonNull(site, "site");
        requireFinitePositive(progressIncrement, "progressIncrement");
        if (site.destroyed()) return site;
        double nextProgress = Math.min(1.0, site.constructionProgress() + progressIncrement);
        double nextHealth = Math.max(site.health(), site.maxHealth() * stageStrength(nextProgress));
        return new Structure(site.id(), site.team(), site.kind(), site.material(), site.position(),
                site.targetMassKg(), site.activeMassKg(), site.rubbleMassKg(), site.recoveredMassKg(),
                nextProgress, Math.min(site.maxHealth(), nextHealth), site.maxHealth(), false);
    }

    /** Apply explicit game-weapon damage points. */
    public static DamageReport applyWeaponDamage(Structure structure, double damagePoints) {
        Objects.requireNonNull(structure, "structure");
        requireFiniteNonNegative(damagePoints, "damagePoints");
        return applyDamagePoints(structure, damagePoints);
    }

    /**
     * Convert already-accounted impact deformation energy into game health
     * damage. This is a declared game mapping, not a universal material law.
     */
    public static DamageReport applyImpactDamage(
            Structure structure, double deformationEnergyJ,
            double fractureThresholdJ, double damagePerJoule) {
        Objects.requireNonNull(structure, "structure");
        requireFiniteNonNegative(deformationEnergyJ, "deformationEnergyJ");
        requireFiniteNonNegative(fractureThresholdJ, "fractureThresholdJ");
        requireFiniteNonNegative(damagePerJoule, "damagePerJoule");
        double availableEnergy = Math.max(0.0, deformationEnergyJ - fractureThresholdJ);
        double points = availableEnergy * damagePerJoule / structure.material().impactResistance();
        if (!Double.isFinite(points)) points = Double.MAX_VALUE;
        return applyDamagePoints(structure, points);
    }

    private static DamageReport applyDamagePoints(Structure before, double requestedDamage) {
        if (!before.targetable() || requestedDamage <= 0.0) {
            return new DamageReport(before, before, requestedDamage, 0.0, requestedDamage, false);
        }
        double applied = Math.min(before.health(), requestedDamage);
        double remaining = Math.max(0.0, before.health() - applied);
        double overkill = Math.max(0.0, requestedDamage - applied);
        boolean destroyedNow = remaining <= EPS;
        Structure after;
        if (destroyedNow) {
            // Structure -> rubble is a state transfer. Matter remains in the world.
            after = new Structure(before.id(), before.team(), before.kind(), before.material(), before.position(),
                    before.targetMassKg(), 0.0, before.activeMassKg() + before.rubbleMassKg(),
                    before.recoveredMassKg(), before.constructionProgress(), 0.0,
                    before.maxHealth(), true);
        } else {
            after = new Structure(before.id(), before.team(), before.kind(), before.material(), before.position(),
                    before.targetMassKg(), before.activeMassKg(), before.rubbleMassKg(), before.recoveredMassKg(),
                    before.constructionProgress(), remaining, before.maxHealth(), false);
        }
        return new DamageReport(before, after, requestedDamage, applied, overkill, destroyedNow);
    }

    /** Recover a fraction of rubble mass into the team's material inventory. */
    public static SalvageReport salvageRubble(Structure ruin, double requestedRecoveryFraction) {
        Objects.requireNonNull(ruin, "ruin");
        requireRange(requestedRecoveryFraction, 0.0, 1.0, "requestedRecoveryFraction");
        if (!ruin.destroyed() || ruin.rubbleMassKg() <= EPS) {
            return new SalvageReport(ruin, ruin, 0.0, ruin.rubbleMassKg());
        }
        double recovered = ruin.rubbleMassKg() * requestedRecoveryFraction;
        double remaining = ruin.rubbleMassKg() - recovered;
        Structure after = new Structure(ruin.id(), ruin.team(), ruin.kind(), ruin.material(), ruin.position(),
                ruin.targetMassKg(), 0.0, remaining, ruin.recoveredMassKg() + recovered,
                ruin.constructionProgress(), 0.0, ruin.maxHealth(), true);
        return new SalvageReport(ruin, after, recovered, remaining);
    }

    public static MatterLedger ledger(Structure structure) {
        Objects.requireNonNull(structure, "structure");
        return new MatterLedger(structure.targetMassKg(), structure.activeMassKg(),
                structure.rubbleMassKg(), structure.recoveredMassKg());
    }

    private static double maxHealth(StructureKind kind, MaterialClass material, double massKg) {
        // 12 HP/kg is a transparent game parameter, not a measured physical constant.
        return massKg * 12.0 * kind.healthMultiplier() * material.strengthMultiplier();
    }

    private static double stageStrength(double progress) {
        // An early construction site is fragile but never invulnerable.
        return 0.08 + 0.92 * progress * progress;
    }

    private static void requireFinite(double value, String name) {
        if (!Double.isFinite(value)) throw new IllegalArgumentException(name + " must be finite");
    }
    private static void requireFinitePositive(double value, String name) {
        requireFinite(value, name);
        if (value <= 0.0) throw new IllegalArgumentException(name + " must be > 0");
    }
    private static void requireFiniteNonNegative(double value, String name) {
        requireFinite(value, name);
        if (value < 0.0) throw new IllegalArgumentException(name + " must be >= 0");
    }
    private static void requireRange(double value, double min, double max, String name) {
        requireFinite(value, name);
        if (value < min || value > max) throw new IllegalArgumentException(name + " must be in [" + min + ", " + max + "]");
    }
}
