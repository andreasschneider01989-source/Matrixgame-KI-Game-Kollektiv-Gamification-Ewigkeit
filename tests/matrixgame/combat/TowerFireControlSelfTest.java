package matrixgame.combat;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import matrixgame.combat.BattleDoctrineCore.Vec2;
import matrixgame.combat.TowerFireControlCore.Controller;
import matrixgame.combat.TowerFireControlCore.FireControlProfile;
import matrixgame.combat.TowerFireControlCore.Shot;
import matrixgame.combat.TowerFireControlCore.Target;
import matrixgame.combat.TowerFireControlCore.TargetKind;

/** Deterministic fire-control tests; no third-party dependency is required. */
public final class TowerFireControlSelfTest {
    private static int assertions;
    private TowerFireControlSelfTest() { }

    public static void main(String[] args) {
        testProfilePreservesSingleTargetAverageRate();
        testOneTargetAndFiniteCooldown();
        testAlliesDeadAndOutOfRangeAreIgnored();
        testPriorityAndDeterministicTieBreak();
        testRetargetAfterTargetIsDestroyed();
        testEmptyRangeDoesNotConsumeCooldown();
        testInvalidTickOrderIsRejected();
        System.out.println("PASS: " + assertions + " assertions in 7 test groups.");
    }

    private static void testProfilePreservesSingleTargetAverageRate() {
        FireControlProfile p = FireControlProfile.fromStructureMass(36.0, 8);
        check(close(p.range(), 148.0), "36 ME tower range remains 148");
        check(close(p.damagePerShot(), 10.08), "8-tick volley carries 8 ticks of legacy damage");
        check(close(p.averageDamagePerTickPerTarget(), 1.26),
                "single-target average damage rate is preserved");
        check(p.maxTargetsPerVolley() == 1, "default profile is capped at one target");
    }

    private static void testOneTargetAndFiniteCooldown() {
        FireControlProfile p = FireControlProfile.fromStructureMass(36.0, 8);
        Controller c = new Controller();
        List<Target> targets = List.of(
                target(1, 1, 30, 0, TargetKind.SOLDIER, 72, 72),
                target(2, 1, 40, 0, TargetKind.BUILDER, 45, 45),
                target(3, 1, 50, 0, TargetKind.SIEGE, 60, 60));
        Set<Integer> protectedTeams = Set.of(0);

        List<Shot> at0 = c.tick(0, 0, new Vec2(0, 0), p, targets, protectedTeams);
        check(at0.size() == 1, "tower fires at no more than one target per volley");
        check(at0.get(0).targetId() == 3, "tower focuses the siege threat");
        check(c.tick(1, 0, new Vec2(0, 0), p, targets, protectedTeams).isEmpty(),
                "tower respects cooldown on tick 1");
        check(c.tick(7, 0, new Vec2(0, 0), p, targets, protectedTeams).isEmpty(),
                "tower remains cooling down through tick 7");
        List<Shot> at8 = c.tick(8, 0, new Vec2(0, 0), p, targets, protectedTeams);
        check(at8.size() == 1 && at8.get(0).tick() == 8,
                "next volley is ready exactly after eight ticks");
        check(c.volleysFired() == 2, "volley counter records two volleys");
    }

    private static void testAlliesDeadAndOutOfRangeAreIgnored() {
        FireControlProfile p = FireControlProfile.fromStructureMass(36.0, 8);
        List<Target> targets = List.of(
                target(1, 0, 10, 0, TargetKind.SIEGE, 50, 50),
                target(2, 2, 10, 0, TargetKind.SIEGE, 50, 50),
                target(3, 1, 10, 0, TargetKind.SOLDIER, 0, 50),
                target(4, 1, 200, 0, TargetKind.SIEGE, 50, 50));
        List<Target> selected = TowerFireControlCore.selectTargets(
                0, new Vec2(0, 0), p, targets, Set.of(0, 2));
        check(selected.isEmpty(), "own team, allied team, destroyed and out-of-range targets are ignored");
        List<Target> ownNotListedAsProtected = TowerFireControlCore.selectTargets(
                0, new Vec2(0, 0), p,
                List.of(target(5, 0, 10, 0, TargetKind.SIEGE, 50, 50)), Set.of());
        check(ownNotListedAsProtected.isEmpty(), "tower never attacks its own team even if caller omits it from allies");
    }

    private static void testPriorityAndDeterministicTieBreak() {
        FireControlProfile p = FireControlProfile.fromStructureMass(36.0, 8);
        List<Target> targets = List.of(
                target(9, 1, 50, 0, TargetKind.SOLDIER, 72, 72),
                target(7, 1, 50, 0, TargetKind.SOLDIER, 72, 72),
                target(8, 1, 100, 0, TargetKind.BUILDER, 45, 45));
        List<Target> selected = TowerFireControlCore.selectTargets(
                0, new Vec2(0, 0), p, targets, Set.of(0));
        check(selected.size() == 1 && selected.get(0).id() == 8,
                "builder receives higher priority than a soldier at a shorter distance");

        List<Target> tied = TowerFireControlCore.selectTargets(
                0, new Vec2(0, 0), p,
                List.of(target(9, 1, 50, 0, TargetKind.SOLDIER, 72, 72),
                        target(7, 1, 50, 0, TargetKind.SOLDIER, 72, 72)), Set.of(0));
        check(tied.get(0).id() == 7, "equal scores resolve by stable ascending target ID");
    }

    private static void testRetargetAfterTargetIsDestroyed() {
        FireControlProfile p = FireControlProfile.fromStructureMass(36.0, 2);
        Controller c = new Controller();
        List<Target> targets = new ArrayList<>();
        targets.add(target(1, 1, 40, 0, TargetKind.SIEGE, 5, 5));
        targets.add(target(2, 1, 45, 0, TargetKind.SOLDIER, 72, 72));
        List<Shot> first = c.tick(0, 0, new Vec2(0, 0), p, targets, Set.of(0));
        check(first.get(0).targetId() == 1, "first volley selects the high-priority siege unit");
        targets.set(0, target(1, 1, 40, 0, TargetKind.SIEGE, 0, 5));
        check(c.tick(1, 0, new Vec2(0, 0), p, targets, Set.of(0)).isEmpty(),
                "cooldown prevents an early retarget shot");
        List<Shot> second = c.tick(2, 0, new Vec2(0, 0), p, targets, Set.of(0));
        check(second.size() == 1 && second.get(0).targetId() == 2,
                "controller selects the next valid target after the first is destroyed");
    }

    private static void testEmptyRangeDoesNotConsumeCooldown() {
        FireControlProfile p = FireControlProfile.fromStructureMass(36.0, 5);
        Controller c = new Controller();
        check(c.tick(0, 0, new Vec2(0, 0), p, List.of(), Set.of(0)).isEmpty(),
                "empty scan produces no shot");
        List<Shot> shot = c.tick(1, 0, new Vec2(0, 0), p,
                List.of(target(4, 1, 20, 0, TargetKind.SOLDIER, 72, 72)), Set.of(0));
        check(shot.size() == 1 && shot.get(0).tick() == 1,
                "new target can be engaged immediately when tower was idle");
    }

    private static void testInvalidTickOrderIsRejected() {
        FireControlProfile p = FireControlProfile.fromStructureMass(36.0, 4);
        Controller c = new Controller();
        c.tick(3, 0, new Vec2(0, 0), p,
                List.of(target(1, 1, 20, 0, TargetKind.SOLDIER, 72, 72)), Set.of(0));
        boolean rejected = false;
        try {
            c.tick(3, 0, new Vec2(0, 0), p,
                    List.of(target(1, 1, 20, 0, TargetKind.SOLDIER, 72, 72)), Set.of(0));
        } catch (IllegalArgumentException expected) { rejected = true; }
        check(rejected, "duplicate or decreasing simulation ticks are rejected");
    }

    private static Target target(int id, int team, double x, double y,
            TargetKind kind, double health, double maxHealth) {
        return new Target(id, team, new Vec2(x, y), kind, health, maxHealth);
    }

    private static boolean close(double a, double b) { return Math.abs(a - b) < 1e-9; }
    private static void check(boolean condition, String label) {
        assertions++;
        if (!condition) throw new AssertionError("FAIL: " + label);
    }
}
