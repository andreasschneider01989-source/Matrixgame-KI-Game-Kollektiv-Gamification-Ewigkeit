package rhgr;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

/**
 * Isolated, deterministic defense-tower rules prototype for Matrixgame.
 *
 * This class deliberately does not mutate Matrixgame's canonical GameWorld.
 * It validates the tower's core targeting/cooldown/team/damage rules before
 * a later adapter integrates those rules into the main tick resolver.
 */
public final class DefenseTowerPrototype {
    private DefenseTowerPrototype() { }

    public record Config(int buildCost, double maxHp, int range,
                         double damage, int cooldownTicks) {
        public Config {
            if (buildCost < 0 || !Double.isFinite(maxHp) || maxHp <= 0
                    || range < 1 || !Double.isFinite(damage) || damage <= 0
                    || cooldownTicks < 1) {
                throw new IllegalArgumentException("Invalid tower configuration");
            }
        }
    }

    public static final Config DEFAULT = new Config(12, 100.0, 5, 12.0, 2);

    public static final class Target {
        private final String id;
        private final int team;
        private final int x;
        private final int y;
        private double hp;
        private boolean alive = true;

        public Target(String id, int team, int x, int y, double hp) {
            this.id = Objects.requireNonNull(id, "id");
            if (id.isBlank() || !Double.isFinite(hp) || hp <= 0)
                throw new IllegalArgumentException("Invalid target");
            this.team = team;
            this.x = x;
            this.y = y;
            this.hp = hp;
        }

        public String id() { return id; }
        public int team() { return team; }
        public int x() { return x; }
        public int y() { return y; }
        public double hp() { return hp; }
        public boolean alive() { return alive; }

        private void receiveDamage(double amount) {
            if (!alive) return;
            hp = Math.max(0.0, hp - amount);
            if (hp == 0.0) alive = false;
        }
    }

    public record ShotEvent(int tick, String towerId, String targetId,
                            double damage, double targetHpAfter, boolean targetDestroyed) { }

    public static final class Tower {
        private final String id;
        private final int team;
        private final int x;
        private final int y;
        private final Config config;
        private double hp;
        private int nextFireTick;
        private boolean alive = true;

        public Tower(String id, int team, int x, int y, Config config) {
            this.id = Objects.requireNonNull(id, "id");
            if (id.isBlank()) throw new IllegalArgumentException("Tower id is blank");
            this.team = team;
            this.x = x;
            this.y = y;
            this.config = Objects.requireNonNull(config, "config");
            this.hp = config.maxHp();
        }

        public static boolean canBuild(int availableResources, Config config) {
            return availableResources >= Objects.requireNonNull(config).buildCost();
        }

        public ShotEvent tick(int tick, List<Target> targets) {
            Objects.requireNonNull(targets, "targets");
            if (tick < 0) throw new IllegalArgumentException("Tick must be non-negative");
            if (!alive || tick < nextFireTick) return null;

            Target target = targets.stream()
                    .filter(Objects::nonNull)
                    .filter(Target::alive)
                    .filter(t -> t.team() != team)
                    .filter(t -> distance(t.x(), t.y()) <= config.range())
                    .min(Comparator.comparingInt((Target t) -> distance(t.x(), t.y()))
                            .thenComparing(Target::id))
                    .orElse(null);
            if (target == null) return null;

            target.receiveDamage(config.damage());
            nextFireTick = tick + config.cooldownTicks();
            return new ShotEvent(tick, id, target.id(), config.damage(),
                    target.hp(), !target.alive());
        }

        public void receiveDamage(double amount) {
            if (!Double.isFinite(amount) || amount < 0)
                throw new IllegalArgumentException("Damage must be finite and non-negative");
            if (!alive) return;
            hp = Math.max(0.0, hp - amount);
            if (hp == 0.0) alive = false;
        }

        private int distance(int tx, int ty) {
            return Math.abs(tx - x) + Math.abs(ty - y);
        }

        public String id() { return id; }
        public int team() { return team; }
        public double hp() { return hp; }
        public boolean alive() { return alive; }
        public int nextFireTick() { return nextFireTick; }
    }

    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }

    public static int runSelfTests() {
        int passed = 0;
        Config cfg = DEFAULT;
        Tower tower = new Tower("tower-A", 1, 10, 10, cfg);

        check(Tower.canBuild(12, cfg), "Exact build resources should be sufficient"); passed++;
        check(!Tower.canBuild(11, cfg), "Insufficient resources should block construction"); passed++;

        Target friendly = new Target("friendly", 1, 11, 10, 50);
        Target far = new Target("far", 2, 30, 30, 50);
        check(tower.tick(0, List.of(friendly, far)) == null,
                "No valid enemy in range: no shot"); passed++;
        check(friendly.hp() == 50, "Friendly target must remain unharmed"); passed++;

        Target enemyFarther = new Target("enemy-Z", 2, 13, 10, 50);
        Target enemyNearest = new Target("enemy-A", 2, 11, 10, 50);
        ShotEvent first = tower.tick(1, List.of(enemyFarther, enemyNearest, friendly));
        check(first != null && first.targetId().equals("enemy-A"),
                "Nearest valid enemy should be selected"); passed++;
        check(enemyNearest.hp() == 38, "Shot should apply configured damage"); passed++;

        check(tower.tick(2, List.of(enemyNearest, enemyFarther)) == null,
                "Cooldown should prevent an early second shot"); passed++;
        ShotEvent second = tower.tick(3, List.of(enemyNearest, enemyFarther));
        check(second != null && second.targetId().equals("enemy-A"),
                "Tower should fire when cooldown expires"); passed++;

        Target outside = new Target("outside", 2, 16, 10, 50);
        Tower edgeTower = new Tower("edge", 1, 10, 10, cfg);
        check(edgeTower.tick(0, List.of(outside)) == null,
                "Target outside Manhattan range must not be attacked"); passed++;

        Target fragile = new Target("fragile", 2, 11, 10, 5);
        ShotEvent kill = edgeTower.tick(1, List.of(fragile));
        check(kill != null && kill.targetDestroyed() && !fragile.alive(),
                "Lethal hit must mark target destroyed"); passed++;

        Tower destroyed = new Tower("destroyed", 1, 10, 10, cfg);
        destroyed.receiveDamage(1000);
        Target survivor = new Target("survivor", 2, 11, 10, 50);
        check(destroyed.tick(1, List.of(survivor)) == null && survivor.hp() == 50,
                "Destroyed tower must not fire"); passed++;

        Target tieB = new Target("B", 2, 11, 10, 50);
        Target tieA = new Target("A", 2, 11, 10, 50);
        Tower tieTower = new Tower("tie", 1, 10, 10, cfg);
        ShotEvent tie = tieTower.tick(0, List.of(tieB, tieA));
        check(tie != null && tie.targetId().equals("A"),
                "Equal-distance target tie must resolve by stable id"); passed++;

        System.out.println("DefenseTowerPrototype: " + passed + " checks passed.");
        return passed;
    }

    public static void main(String[] args) {
        if (args.length == 1 && "--self-test".equals(args[0])) {
            runSelfTests();
            return;
        }
        System.out.println("Defense Tower rules prototype. Run with --self-test.");
    }
}
