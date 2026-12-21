package matrixgame.gridphysics;

import matrixgame.gridphysics.DestructibleStructureCore.DamageReport;
import matrixgame.gridphysics.DestructibleStructureCore.MaterialClass;
import matrixgame.gridphysics.DestructibleStructureCore.MatterLedger;
import matrixgame.gridphysics.DestructibleStructureCore.SalvageReport;
import matrixgame.gridphysics.DestructibleStructureCore.Structure;
import matrixgame.gridphysics.DestructibleStructureCore.StructureKind;
import matrixgame.gridphysics.DestructibleStructureCore.Vec3;

/** Dependency-free deterministic checks for finite-health buildings and vulnerable sites. */
public final class DestructibleStructureSelfTest {
    private static int assertions;

    private DestructibleStructureSelfTest() { }

    public static void main(String[] args) {
        testAllStructureKindsHaveFiniteHealth();
        testConstructionSitesAreTargetableBeforeCompletion();
        testConstructionProgressReinforcesWithoutCreatingMass();
        testWeaponDamageIsBoundedByHealth();
        testUnderConstructionBuildingCanBeDestroyed();
        testDestroyedBuildingBecomesRubble();
        testEveryBuildingKindCanBeDestroyed();
        testRubbleSalvagePreservesMatter();
        testImpactEnergyMappingIsSeparateAndBounded();
        testDestroyedObjectCannotBeDamagedAgain();
        testInvalidInputsAreRejected();
        System.out.println(assertions + " assertions passed across 11 destructive-structure test groups.");
    }

    private static Structure site(StructureKind kind, double progress) {
        return DestructibleStructureCore.createConstructionSite(41, 2, kind,
                MaterialClass.STONE, new Vec3(12, -4, 2), 80.0, progress);
    }

    private static void testAllStructureKindsHaveFiniteHealth() {
        for (StructureKind kind : StructureKind.values()) {
            Structure s = DestructibleStructureCore.createCompletedBuilding(1, 0, kind,
                    MaterialClass.METAL, new Vec3(0, 0, 0), 50.0);
            check(Double.isFinite(s.maxHealth()) && s.maxHealth() > 0.0 && s.health() == s.maxHealth(),
                    kind + " receives finite positive health");
        }
    }

    private static void testConstructionSitesAreTargetableBeforeCompletion() {
        Structure s = site(StructureKind.BARRACKS, 0.05);
        check(s.underConstruction(), "low-progress construction site is marked incomplete");
        check(s.targetable(), "construction site is targetable from first deposited material");
        check(!s.operational(), "incomplete construction site is not operational");
        check(s.health() > 0.0 && s.health() < s.maxHealth(), "early construction site has finite partial health");
    }

    private static void testConstructionProgressReinforcesWithoutCreatingMass() {
        Structure before = site(StructureKind.TOWER, 0.10);
        MatterLedger ledgerBefore = DestructibleStructureCore.ledger(before);
        Structure after = DestructibleStructureCore.advanceConstruction(before, 0.25);
        MatterLedger ledgerAfter = DestructibleStructureCore.ledger(after);
        check(after.constructionProgress() > before.constructionProgress(), "construction progress increases");
        check(after.health() >= before.health(), "completed work increases supported integrity");
        check(close(ledgerBefore.currentMassKg(), ledgerAfter.currentMassKg()), "construction work creates no matter");
        Structure complete = DestructibleStructureCore.advanceConstruction(after, 1.0);
        check(complete.operational(), "completed structure becomes operational");
    }

    private static void testWeaponDamageIsBoundedByHealth() {
        Structure before = DestructibleStructureCore.createCompletedBuilding(2, 1,
                StructureKind.FARM, MaterialClass.TIMBER, new Vec3(0, 0, 0), 20.0);
        DamageReport report = DestructibleStructureCore.applyWeaponDamage(before, before.health() * 0.25);
        check(close(report.appliedDamage(), before.health() * 0.25), "weapon damage is applied at requested amount");
        check(close(report.after().health(), before.health() * 0.75), "remaining HP is reduced exactly");
        check(!report.destroyedNow() && report.after().targetable(), "partially damaged building remains targetable");
        check(close(report.after().accountedMassKg(), before.accountedMassKg()), "damage does not delete structural matter");
    }

    private static void testUnderConstructionBuildingCanBeDestroyed() {
        Structure before = site(StructureKind.RESEARCH_LAB, 0.02);
        DamageReport report = DestructibleStructureCore.applyWeaponDamage(before, 1.0e9);
        check(report.destroyedNow(), "unfinished research lab can be destroyed");
        check(report.after().destroyed(), "construction object enters destroyed state");
        check(!report.after().targetable() && !report.after().operational(), "destroyed construction site cannot act or be targeted again");
    }

    private static void testDestroyedBuildingBecomesRubble() {
        Structure before = DestructibleStructureCore.createCompletedBuilding(3, 0,
                StructureKind.HQ, MaterialClass.STONE, new Vec3(10, 0, 0), 500.0);
        MatterLedger initial = DestructibleStructureCore.ledger(before);
        DamageReport report = DestructibleStructureCore.applyWeaponDamage(before, before.health() + 10.0);
        MatterLedger after = DestructibleStructureCore.ledger(report.after());
        check(report.destroyedNow(), "HQ can be destroyed after finite damage");
        check(close(after.activeStructureMassKg(), 0.0), "destroyed HQ leaves no active structure mass");
        check(close(after.rubbleMassKg(), 500.0), "destroyed HQ mass remains as rubble");
        check(close(initial.currentMassKg(), after.currentMassKg()), "destruction preserves total matter");
        check(Math.abs(after.driftKg()) < 1e-9, "destruction ledger drift is zero");
    }

    private static void testEveryBuildingKindCanBeDestroyed() {
        long id = 100;
        for (StructureKind kind : StructureKind.values()) {
            Structure building = DestructibleStructureCore.createCompletedBuilding(id++, 0,
                    kind, MaterialClass.METAL, new Vec3(id, 0, 0), 25.0 + id);
            MatterLedger before = DestructibleStructureCore.ledger(building);
            DamageReport destroyed = DestructibleStructureCore.applyWeaponDamage(building,
                    building.maxHealth() + 1.0);
            MatterLedger after = DestructibleStructureCore.ledger(destroyed.after());
            check(destroyed.destroyedNow(), kind + " can be destroyed by finite accumulated damage");
            check(close(before.currentMassKg(), after.currentMassKg()), kind + " destruction preserves mass");
            check(close(after.rubbleMassKg(), building.activeMassKg()), kind + " becomes recoverable rubble");
        }
    }

    private static void testRubbleSalvagePreservesMatter() {
        Structure complete = DestructibleStructureCore.createCompletedBuilding(4, 0,
                StructureKind.BARRACKS, MaterialClass.METAL, new Vec3(-2, 3, 0), 120.0);
        Structure ruin = DestructibleStructureCore.applyWeaponDamage(complete, complete.health() + 1).after();
        SalvageReport salvage = DestructibleStructureCore.salvageRubble(ruin, 0.65);
        MatterLedger ledger = DestructibleStructureCore.ledger(salvage.after());
        check(close(salvage.recoveredMassKg(), 78.0), "65 percent salvage returns corresponding material mass");
        check(close(salvage.remainingRubbleMassKg(), 42.0), "unrecovered mass remains as rubble");
        check(close(ledger.currentMassKg(), 120.0), "salvage preserves total matter");
    }

    private static void testImpactEnergyMappingIsSeparateAndBounded() {
        Structure before = DestructibleStructureCore.createCompletedBuilding(5, 1,
                StructureKind.TOWER, MaterialClass.STONE, new Vec3(1, 1, 1), 40.0);
        DamageReport belowThreshold = DestructibleStructureCore.applyImpactDamage(before, 9.0, 10.0, 2.0);
        check(close(belowThreshold.appliedDamage(), 0.0), "impact below fracture threshold causes no structure damage");
        DamageReport aboveThreshold = DestructibleStructureCore.applyImpactDamage(before, 30.0, 10.0, 2.0);
        check(aboveThreshold.appliedDamage() > 0.0, "deformation energy above threshold maps to health damage");
        check(aboveThreshold.appliedDamage() <= before.health(), "impact damage cannot remove more health than exists");
    }

    private static void testDestroyedObjectCannotBeDamagedAgain() {
        Structure ruin = DestructibleStructureCore.applyWeaponDamage(site(StructureKind.OUTPOST, 0.2), 1e9).after();
        DamageReport second = DestructibleStructureCore.applyWeaponDamage(ruin, 1000.0);
        check(close(second.appliedDamage(), 0.0), "ruin cannot take active HP damage again");
        check(close(second.after().rubbleMassKg(), ruin.rubbleMassKg()), "ruin mass remains unchanged on repeated damage");
    }

    private static void testInvalidInputsAreRejected() {
        expectIllegal(() -> DestructibleStructureCore.createConstructionSite(1, 0,
                StructureKind.FARM, MaterialClass.TIMBER, new Vec3(0, 0, 0), 0.0, 0.1));
        expectIllegal(() -> DestructibleStructureCore.createConstructionSite(1, 0,
                StructureKind.FARM, MaterialClass.TIMBER, new Vec3(0, 0, 0), 10.0, 1.2));
        Structure site = site(StructureKind.WORKSHOP, 0.1);
        SalvageReport activeSite = DestructibleStructureCore.salvageRubble(site, 0.5);
        check(close(activeSite.recoveredMassKg(), 0.0) && activeSite.after() == site,
                "active construction site cannot be salvaged");
        expectIllegal(() -> DestructibleStructureCore.salvageRubble(site, 1.2));
        expectIllegal(() -> DestructibleStructureCore.applyWeaponDamage(site, Double.NaN));
        expectIllegal(() -> new Structure(9, 0, StructureKind.FARM, MaterialClass.TIMBER,
                new Vec3(0, 0, 0), 10.0, 9.0, 0.0, 0.0, 1.0, 10.0, 10.0, false));
    }

    private static void check(boolean condition, String message) {
        assertions++;
        if (!condition) throw new AssertionError("FAIL: " + message);
        System.out.println("PASS: " + message);
    }

    private static boolean close(double a, double b) {
        return Math.abs(a - b) <= 1e-8 * Math.max(1.0, Math.max(Math.abs(a), Math.abs(b)));
    }

    private static void expectIllegal(Runnable action) {
        boolean thrown = false;
        try { action.run(); } catch (IllegalArgumentException expected) { thrown = true; }
        check(thrown, "invalid model input is rejected");
    }
}
