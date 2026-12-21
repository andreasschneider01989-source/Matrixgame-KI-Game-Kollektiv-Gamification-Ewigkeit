package matrixgame.combat;

import matrixgame.combat.BattleDoctrineCore.BattleContext;
import matrixgame.combat.BattleDoctrineCore.Doctrine;
import matrixgame.combat.BattleDoctrineCore.ForceSnapshot;
import matrixgame.combat.BattleDoctrineCore.Plan;
import matrixgame.combat.BattleDoctrineCore.Projectile;
import matrixgame.combat.BattleDoctrineCore.ProjectileMassLedger;
import matrixgame.combat.BattleDoctrineCore.SiegeWeaponProfile;
import matrixgame.combat.BattleDoctrineCore.TowerProfile;
import matrixgame.combat.BattleDoctrineCore.Vec2;

/** Deterministic reference tests. No third-party test dependency is required. */
public final class BattleDoctrineSelfTest {
    private static int assertions;
    private BattleDoctrineSelfTest() { }

    public static void main(String[] args) {
        testTowerBaselineAndMeleeStalemate();
        testDoctrines();
        testForwardOutposts();
        testResearchAndProjectiles();
        testMassLedger();
        testLaserInterception();
        System.out.println("PASS: " + assertions + " assertions in 6 test groups.");
    }

    private static void testTowerBaselineAndMeleeStalemate() {
        TowerProfile tower = BattleDoctrineCore.currentTowerProfile(36.0);
        check(close(tower.range(), 148.0), "current tower range baseline");
        check(close(tower.damagePerTick(), 1.26), "current tower DPS baseline");
        int approach = BattleDoctrineCore.ticksToMeleeRange(148.0, 28.0, 1.6);
        check(approach > 60, "melee approach takes longer than initial tower survival window");
        double survival = BattleDoctrineCore.survivalTicks(72.0, 1.26, 0.05);
        check(survival < approach, "single soldier is likely lost before reaching tower");
        check(!BattleDoctrineCore.meleeCanDestroyTowerBeforeDeath(148.0, 28.0, 1.6,
                72.0, 0.05, 1.26, 68.0, 0.9), "unsupported melee assault is infeasible");
    }

    private static void testDoctrines() {
        ForceSnapshot ownNoSiege = new ForceSnapshot(150, 8, 4, 0, 0);
        ForceSnapshot enemy = new ForceSnapshot(100, 8, 4, 0, 0);
        Plan noResearch = BattleDoctrineCore.chooseDoctrine(new BattleContext(
                ownNoSiege, enemy, 3, 0, true, 0));
        check(noResearch.doctrine() == Doctrine.RESEARCH_SIEGE,
                "tower barrier triggers siege research rather than melee order");
        check(noResearch.soldiersScreenSiege(), "front screen is preserved while researching");

        Plan produce = BattleDoctrineCore.chooseDoctrine(new BattleContext(
                ownNoSiege, enemy, 3, 0, true, 1));
        check(produce.doctrine() == Doctrine.BUILD_SIEGE_FORCE && produce.produceSiegeUnits(),
                "researched siege role is produced before assault");

        ForceSnapshot underScreened = new ForceSnapshot(150, 2, 4, 2, 0);
        Plan hold = BattleDoctrineCore.chooseDoctrine(new BattleContext(
                underScreened, enemy, 3, 0, true, 1));
        check(hold.doctrine() == Doctrine.HOLD_FRONT,
                "siege advances only with sufficient soldier screen");

        ForceSnapshot screened = new ForceSnapshot(150, 6, 4, 2, 0);
        Plan siege = BattleDoctrineCore.chooseDoctrine(new BattleContext(
                screened, enemy, 3, 0, true, 1));
        check(siege.doctrine() == Doctrine.SIEGE_TOWERS,
                "balanced force advances as screened siege formation");

        Plan defend = BattleDoctrineCore.chooseDoctrine(new BattleContext(
                screened, enemy, 3, 2, true, 2));
        check(defend.doctrine() == Doctrine.DEFEND_HOME,
                "home threat takes priority over offensive siege");
    }

    private static void testForwardOutposts() {
        Vec2 p = BattleDoctrineCore.forwardOutpostPosition(
                new Vec2(0, 0), new Vec2(1000, 0), 0.5, 120);
        check(close(p.x(), 500), "forward outpost is between home and enemy");
        check(close(p.y(), 120), "outpost line supports lateral turret rows");
        boolean rejected = false;
        try {
            BattleDoctrineCore.forwardOutpostPosition(new Vec2(0, 0), new Vec2(0, 0), 0.5, 0);
        } catch (IllegalArgumentException expected) { rejected = true; }
        check(rejected, "degenerate front axis is rejected");
    }

    private static void testResearchAndProjectiles() {
        SiegeWeaponProfile t0 = BattleDoctrineCore.siegeWeaponProfile(0);
        SiegeWeaponProfile t3 = BattleDoctrineCore.siegeWeaponProfile(3);
        check(t0.maximumRange() > 148.0, "baseline siege range exceeds baseline tower range");
        check(t3.maximumRange() > t0.maximumRange(), "research increases finite weapon range");
        check(t3.muzzleSpeed() > t0.muzzleSpeed(), "research increases projectile speed");
        check(t3.kineticEnergy() > t0.kineticEnergy(), "kinetic energy follows 1/2 m v^2");

        Projectile projectile = new Projectile(0, new Vec2(0, 0), new Vec2(150, 0), t0);
        int ticks = 0;
        while (projectile.active() && ticks < 100) {
            projectile.advanceOneTick();
            ticks++;
        }
        check(ticks > 0 && ticks < t0.maxFlightTicks(), "projectile reaches a target during finite flight");
        check(close(projectile.position().x(), 150), "projectile follows finite straight-line trajectory");
        check(close(projectile.kineticEnergy(), t0.kineticEnergy()), "projectile carries its calculated kinetic energy");
    }

    private static void testMassLedger() {
        ProjectileMassLedger ledger = new ProjectileMassLedger(10.0);
        ledger.launch(1.5);
        check(close(ledger.stockMass(), 8.5), "launch transfers ammo out of storage");
        check(close(ledger.inFlightMass(), 1.5), "launched projectile mass is in flight");
        ledger.resolveInFlight(1.5);
        check(close(ledger.debrisMass(), 1.5), "impact or interception transfers projectile to debris");
        double recovered = ledger.recoverDebris(0.5);
        check(close(recovered, 0.5), "debris recovery returns a finite requested fraction");
        check(Math.abs(ledger.drift()) < 1e-9, "ammunition mass is conserved across all states");
    }

    private static void testLaserInterception() {
        double cost = BattleDoctrineCore.laserInterceptionEnergyCost(0.75, 6.0, 0.5);
        check(close(cost, 27.0), "laser interception has finite energy cost");
        check(BattleDoctrineCore.canInterceptBeforeImpact(100, 100, 3,
                30, 0.75, 6.0, 0.5), "fast beam intercepts in time with sufficient energy");
        check(!BattleDoctrineCore.canInterceptBeforeImpact(100, 10, 3,
                30, 0.75, 6.0, 0.5), "slow interceptor cannot reach before impact");
        check(!BattleDoctrineCore.canInterceptBeforeImpact(100, 100, 3,
                20, 0.75, 6.0, 0.5), "insufficient energy prevents interception");
    }

    private static boolean close(double a, double b) { return Math.abs(a - b) < 1e-9; }
    private static void check(boolean condition, String label) {
        assertions++;
        if (!condition) throw new AssertionError("FAIL: " + label);
    }
}
