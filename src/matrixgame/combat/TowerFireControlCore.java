package matrixgame.combat;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import matrixgame.combat.BattleDoctrineCore.Vec2;

/**
 * Reference fire-control model for finite, bounded tower targeting.
 *
 * The legacy Swing runtime owns HP mutation, energy debit, animation and
 * projectile rendering. Numeric values use Matrixgame units, not SI-calibrated
 * weapon data.
 */
public final class TowerFireControlCore {
    private TowerFireControlCore() { }

    public enum TargetKind {
        SIEGE(5.0), BUILDER(4.0), SOLDIER(3.0), SCOUT(2.0), ECONOMY(1.0);

        private final double priority;
        TargetKind(double priority) { this.priority = priority; }
        public double priority() { return priority; }
    }

    public record FireControlProfile(double range, int fireIntervalTicks,
            double damagePerShot, int maxTargetsPerVolley) {
        public FireControlProfile {
            requirePositive(range, "range");
            if (fireIntervalTicks < 1)
                throw new IllegalArgumentException("fireIntervalTicks must be >= 1");
            requirePositive(damagePerShot, "damagePerShot");
            if (maxTargetsPerVolley < 1 || maxTargetsPerVolley > 8)
                throw new IllegalArgumentException("maxTargetsPerVolley must be in [1, 8]");
        }

        /** Preserves the old tower's single-target average damage rate. */
        public static FireControlProfile fromStructureMass(double structureMass,
                int fireIntervalTicks) {
            BattleDoctrineCore.TowerProfile baseline =
                    BattleDoctrineCore.currentTowerProfile(structureMass);
            return new FireControlProfile(baseline.range(), fireIntervalTicks,
                    baseline.damagePerTick() * fireIntervalTicks, 1);
        }

        public double averageDamagePerTickPerTarget() {
            return damagePerShot / fireIntervalTicks;
        }
    }

    public record Target(int id, int team, Vec2 position, TargetKind kind,
            double health, double maxHealth) {
        public Target {
            if (id < 0) throw new IllegalArgumentException("id must be non-negative");
            if (team < 0) throw new IllegalArgumentException("team must be non-negative");
            if (position == null || kind == null)
                throw new IllegalArgumentException("position and kind are required");
            requireFiniteNonNegative(health, "health");
            requirePositive(maxHealth, "maxHealth");
            if (health > maxHealth)
                throw new IllegalArgumentException("health cannot exceed maxHealth");
        }

        public boolean alive() { return health > 0.0; }
        public double healthFraction() { return health / maxHealth; }
    }

    public record Shot(long tick, int towerTeam, int targetId, int targetTeam,
            double damage) {
        public Shot {
            if (tick < 0 || towerTeam < 0 || targetId < 0 || targetTeam < 0)
                throw new IllegalArgumentException("shot identifiers and tick must be non-negative");
            requirePositive(damage, "damage");
        }
    }

    private record Candidate(Target target, double distance, double score) { }

    /**
     * Returns deterministic targets in range.
     * protectedTeams should contain allies; the tower's own team is always excluded.
     */
    public static List<Target> selectTargets(int towerTeam, Vec2 towerPosition,
            FireControlProfile profile, List<Target> visibleTargets,
            Set<Integer> protectedTeams) {
        if (towerTeam < 0) throw new IllegalArgumentException("towerTeam must be non-negative");
        if (towerPosition == null || profile == null || visibleTargets == null
                || protectedTeams == null)
            throw new IllegalArgumentException("all targeting inputs are required");

        List<Candidate> candidates = new ArrayList<>();
        Set<Integer> seenTargetIds = new HashSet<>();
        for (Target target : visibleTargets) {
            if (target == null || !target.alive() || target.team() == towerTeam
                    || protectedTeams.contains(target.team())
                    || !seenTargetIds.add(target.id())) continue;
            double distance = towerPosition.distanceTo(target.position());
            if (distance > profile.range()) continue;
            // Threat class dominates modest distance differences. Wounded targets
            // receive a small focus-fire preference without making priority unstable.
            double score = target.kind().priority()
                    * (1.0 + 0.15 * (1.0 - target.healthFraction()))
                    / (1.0 + distance / profile.range());
            candidates.add(new Candidate(target, distance, score));
        }

        candidates.sort(Comparator
                .comparingDouble(Candidate::score).reversed()
                .thenComparingDouble(Candidate::distance)
                .thenComparingInt(c -> c.target().id()));

        int count = Math.min(profile.maxTargetsPerVolley(), candidates.size());
        List<Target> result = new ArrayList<>(count);
        for (int i = 0; i < count; i++) result.add(candidates.get(i).target());
        return List.copyOf(result);
    }

    /** Stateful controller: one volley at a time, then a finite cooldown. */
    public static final class Controller {
        private long nextReadyTick;
        private long lastProcessedTick = -1;
        private long volleysFired;

        public Controller() { nextReadyTick = 0; }

        public List<Shot> tick(long simulationTick, int towerTeam, Vec2 towerPosition,
                FireControlProfile profile, List<Target> visibleTargets,
                Set<Integer> protectedTeams) {
            if (simulationTick < 0)
                throw new IllegalArgumentException("simulationTick must be non-negative");
            if (lastProcessedTick >= 0 && simulationTick <= lastProcessedTick)
                throw new IllegalArgumentException("simulationTick must increase strictly");
            if (towerPosition == null || profile == null || visibleTargets == null
                    || protectedTeams == null)
                throw new IllegalArgumentException("all fire-control inputs are required");

            lastProcessedTick = simulationTick;
            if (simulationTick < nextReadyTick) return List.of();

            List<Target> selected = selectTargets(towerTeam, towerPosition,
                    profile, visibleTargets, protectedTeams);
            if (selected.isEmpty()) return List.of();

            List<Shot> shots = new ArrayList<>(selected.size());
            for (Target target : selected) {
                shots.add(new Shot(simulationTick, towerTeam, target.id(),
                        target.team(), profile.damagePerShot()));
            }
            if (simulationTick > Long.MAX_VALUE - profile.fireIntervalTicks())
                throw new IllegalStateException("simulation tick overflow");
            nextReadyTick = simulationTick + profile.fireIntervalTicks();
            volleysFired++;
            return List.copyOf(shots);
        }

        public long nextReadyTick() { return nextReadyTick; }
        public long lastProcessedTick() { return lastProcessedTick; }
        public long volleysFired() { return volleysFired; }

        public void reset() {
            nextReadyTick = 0;
            lastProcessedTick = -1;
            volleysFired = 0;
        }
    }

    private static void requirePositive(double value, String name) {
        if (!Double.isFinite(value) || value <= 0.0)
            throw new IllegalArgumentException(name + " must be finite and > 0");
    }

    private static void requireFiniteNonNegative(double value, String name) {
        if (!Double.isFinite(value) || value < 0.0)
            throw new IllegalArgumentException(name + " must be finite and >= 0");
    }
}
