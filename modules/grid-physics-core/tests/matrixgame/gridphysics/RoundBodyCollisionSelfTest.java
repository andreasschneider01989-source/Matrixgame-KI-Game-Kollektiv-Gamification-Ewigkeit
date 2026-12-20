package matrixgame.gridphysics;

import java.util.Optional;

import matrixgame.gridphysics.RoundBodyCollisionCore.Body;
import matrixgame.gridphysics.RoundBodyCollisionCore.CollisionOutcome;
import matrixgame.gridphysics.RoundBodyCollisionCore.CollisionSettings;
import matrixgame.gridphysics.RoundBodyCollisionCore.Dimension;
import matrixgame.gridphysics.RoundBodyCollisionCore.Material;

/** Dependency-free deterministic checks for circle/sphere collisions and energy accounting. */
public final class RoundBodyCollisionSelfTest {
    private static int assertions;

    private RoundBodyCollisionSelfTest() { }

    public static void main(String[] args) {
        testGeometryAndDensity();
        testNoCollisionAndModeGuard();
        testElasticDiskCollision();
        testOffAxisMomentumAndTangentialVelocity();
        testMassRatioCollision();
        testInelasticSphereEnergyLedger();
        testStaticBoundary();
        testOverlapWithoutApproach();
        testCoincidentCenters();
        testMaterialValidation();
        testMassDensityConsistency();
        System.out.println(assertions + " assertions passed across 11 round-body test groups.");
    }

    private static Material elastic(String id) {
        return new Material(id, 1.0, 0.0, 0.0, 500.0, 0.0, 0.0);
    }

    private static Material gameMaterial(String id, double restitution) {
        return new Material(id, restitution, 0.6, 0.3, 500.0, 0.0, 0.05);
    }

    private static void testGeometryAndDensity() {
        Material m = elastic("ideal");
        Body disk = Body.disk("disk", -1, 0, 1, 0, 0.5, 1000.0, m, true, 100, 100);
        Body sphere = Body.sphere("sphere", 1, 2, 3, 0, 0, 0, 0.5, 1000.0, m, true, 100, 100);
        check(close(disk.massKg(), Math.PI * 0.25 * 1000.0), "disk mass uses areal density and pi*r^2");
        check(close(sphere.massKg(), (4.0 / 3.0) * Math.PI * 0.125 * 1000.0), "sphere mass uses volumetric density and 4/3*pi*r^3");
        check(disk.densityUnit().equals("kg/m^2"), "2D disk explicitly uses kg/m^2");
        check(sphere.densityUnit().equals("kg/m^3"), "3D sphere explicitly uses kg/m^3");
    }

    private static void testNoCollisionAndModeGuard() {
        Material m = elastic("ideal");
        Body a = Body.disk("a", 0, 0, 0, 0, 0.5, 10, m, true, 10, 10);
        Body far = Body.disk("far", 2, 0, 0, 0, 0.5, 10, m, true, 10, 10);
        check(RoundBodyCollisionCore.collide(a, far, CollisionSettings.gameDefault()).isEmpty(), "separated disks do not collide");
        Body ball = Body.sphere("ball", 0, 0, 0, 0, 0, 0, 0.5, 10, m, true, 10, 10);
        expectIllegal(() -> RoundBodyCollisionCore.collide(a, ball, CollisionSettings.gameDefault()), "2D/3D mixing is rejected");
    }

    private static void testElasticDiskCollision() {
        Material m = elastic("perfect-elastic");
        Body a = Body.disk("a", -0.4, 0, 2, 0, 0.5, 10, m, true, 100, 100);
        Body b = Body.disk("b", 0.4, 0, -2, 0, 0.5, 10, m, true, 100, 100);
        CollisionOutcome out = RoundBodyCollisionCore.collide(a, b, new CollisionSettings(1.0, 0.0)).orElseThrow();
        check(close(out.bodyA().velocityMetersPerSecond().x(), -2.0), "equal disks exchange normal velocities elastically");
        check(close(out.bodyB().velocityMetersPerSecond().x(), 2.0), "second disk receives equal-opposite impulse");
        check(close(out.dissipatedNormalEnergyJoules(), 0.0), "perfectly elastic collision dissipates no normal energy");
        check(close(out.incomingNormalEnergyJoules(), out.outgoingNormalEnergyJoules()), "normal energy ledger closes for e=1");
        check(close(out.bodyA().massKg(), a.massKg()), "collision preserves mass");
    }

    private static void testOffAxisMomentumAndTangentialVelocity() {
        Material m = elastic("ideal");
        Body a = Body.disk("a", -0.4, 0, 2, 1, 0.5, 10, m, true, 10, 10);
        Body b = Body.disk("b", 0.4, 0, -1, -0.5, 0.5, 10, m, true, 10, 10);
        double pxBefore = a.massKg() * a.velocityMetersPerSecond().x() + b.massKg() * b.velocityMetersPerSecond().x();
        double pyBefore = a.massKg() * a.velocityMetersPerSecond().y() + b.massKg() * b.velocityMetersPerSecond().y();
        CollisionOutcome out = RoundBodyCollisionCore.collide(a, b, new CollisionSettings(1.0, 0.0)).orElseThrow();
        double pxAfter = out.bodyA().massKg() * out.bodyA().velocityMetersPerSecond().x()
                + out.bodyB().massKg() * out.bodyB().velocityMetersPerSecond().x();
        double pyAfter = out.bodyA().massKg() * out.bodyA().velocityMetersPerSecond().y()
                + out.bodyB().massKg() * out.bodyB().velocityMetersPerSecond().y();
        check(close(pxBefore, pxAfter) && close(pyBefore, pyAfter), "isolated pair conserves linear momentum");
        check(close(out.bodyA().velocityMetersPerSecond().y(), 1.0), "frictionless disk collision leaves tangential velocity unchanged");
        check(close(out.bodyB().velocityMetersPerSecond().y(), -0.5), "second disk tangential velocity is unchanged");
    }

    private static void testMassRatioCollision() {
        Material plastic = new Material("plastic", 0.0, 0.5, 0.4, 1000.0, 0.0, 0.0);
        Body light = Body.disk("light", -0.4, 0, 1.5, 0, 0.5, 4.0 / Math.PI, plastic, true, 10, 10);
        Body heavy = Body.disk("heavy", 0.4, 0, 0, 0, 0.5, 8.0 / Math.PI, plastic, true, 10, 10);
        CollisionOutcome out = RoundBodyCollisionCore.collide(light, heavy, new CollisionSettings(1.0, 0.0)).orElseThrow();
        check(close(light.massKg(), 1.0) && close(heavy.massKg(), 2.0), "disk density produces chosen 1:2 mass ratio");
        check(close(out.bodyA().velocityMetersPerSecond().x(), 0.5)
                && close(out.bodyB().velocityMetersPerSecond().x(), 0.5), "perfectly plastic impact reaches center-of-mass velocity");
    }

    private static void testInelasticSphereEnergyLedger() {
        Material m = gameMaterial("soft-alloy-prototype", 0.5);
        Body a = Body.sphere("a", -0.4, 0, 0, 3, 0, 0, 0.5, 100, m, true, 100, 100);
        Body b = Body.sphere("b", 0.4, 0, 0, -1, 0, 0, 0.5, 100, m, true, 100, 100);
        CollisionOutcome out = RoundBodyCollisionCore.collide(a, b, new CollisionSettings(1.0, 0.0)).orElseThrow();
        check(out.effectiveRestitution() == 0.5, "pair restitution uses the conservative lower material value");
        check(close(out.dissipatedNormalEnergyJoules(), out.incomingNormalEnergyJoules() * 0.75), "dissipated normal energy equals (1-e^2) times incoming");
        check(close(out.heatEnergyJoules(), out.dissipatedNormalEnergyJoules() * 0.6), "heat ledger uses declared thermal fraction");
        check(close(out.deformationEnergyJoules(), out.dissipatedNormalEnergyJoules() * 0.3), "deformation ledger uses declared fraction");
        check(close(out.heatEnergyJoules() + out.deformationEnergyJoules() + out.unallocatedDissipationJoules(), out.dissipatedNormalEnergyJoules()), "energy partition closes exactly within tolerance");
        check(out.equilibriumTemperatureRiseKelvin() > 0.0, "lumped heat-capacity approximation produces positive temperature rise");
        check(out.damageA() >= 0.0 && out.damageB() >= 0.0, "game damage is non-negative");
        check(out.bodyA().health() <= a.health() && out.bodyB().health() <= b.health(), "game health cannot increase from impact damage");
    }

    private static void testStaticBoundary() {
        Material movingMat = elastic("moving");
        Material wallMat = gameMaterial("wall", 0.0);
        Body moving = Body.disk("moving", -0.4, 0, 3, 0, 0.5, 10, movingMat, true, 10, 10);
        Body wall = Body.disk("wall", 0.4, 0, 0, 0, 0.5, 1000, wallMat, false, 10, 10);
        CollisionOutcome out = RoundBodyCollisionCore.collide(moving, wall, CollisionSettings.gameDefault()).orElseThrow();
        check(close(out.bodyB().velocityMetersPerSecond().x(), 0.0), "static boundary velocity remains unchanged");
        check(out.bodyA().velocityMetersPerSecond().x() <= 0.0, "moving body is stopped/reversed by a plastic boundary");
        check(close(out.incomingNormalEnergyJoules(), 0.5 * moving.massKg() * 9.0), "static boundary uses moving body's effective mass");
    }

    private static void testOverlapWithoutApproach() {
        Material m = elastic("ideal");
        Body a = Body.disk("a", -0.4, 0, -1, 0, 0.5, 10, m, true, 10, 10);
        Body b = Body.disk("b", 0.4, 0, 1, 0, 0.5, 10, m, true, 10, 10);
        CollisionOutcome out = RoundBodyCollisionCore.collide(a, b, CollisionSettings.gameDefault()).orElseThrow();
        check(close(out.normalImpulseNewtonSeconds(), 0.0), "separating overlap receives no attractive impulse");
        check(close(out.incomingNormalEnergyJoules(), 0.0), "separating overlap does not invent impact energy");
    }

    private static void testCoincidentCenters() {
        Material m = elastic("ideal");
        Body a = Body.sphere("a", 0, 0, 0, 1, 0, 0, 0.5, 10, m, true, 10, 10);
        Body b = Body.sphere("b", 0, 0, 0, -1, 0, 0, 0.5, 10, m, true, 10, 10);
        CollisionOutcome out = RoundBodyCollisionCore.collide(a, b, CollisionSettings.gameDefault()).orElseThrow();
        check(Double.isFinite(out.normalAtoB().x()), "coincident centers get deterministic finite contact normal");
        check(out.penetrationMeters() > 0.0, "coincident spheres report full overlap depth");
    }

    private static void testMaterialValidation() {
        expectIllegal(() -> new Material("bad", 1.2, 0.5, 0.6, 500, 0, 1), "restitution and energy fractions are bounded");
        expectIllegal(() -> new Material("bad", 0.5, 0.8, 0.4, 500, 0, 1), "energy fractions cannot exceed total dissipated energy");
    }

    private static void testMassDensityConsistency() {
        Material m = elastic("ideal");
        expectIllegal(() -> new Body("bad", Dimension.CIRCLE_2D,
                new RoundBodyCollisionCore.Vec3(0, 0, 0), new RoundBodyCollisionCore.Vec3(0, 0, 0),
                1.0, 1.0, 999.0, m, true, 1.0, 1.0), "mass and density cannot contradict radius");
        expectIllegal(() -> new Body("tiny-bad", Dimension.CIRCLE_2D,
                new RoundBodyCollisionCore.Vec3(0, 0, 0), new RoundBodyCollisionCore.Vec3(0, 0, 0),
                1.0e-3, 1.0e-10, 1.0e-12, m, true, 1.0, 1.0),
                "relative mass/density tolerance also rejects tiny inconsistent bodies");
    }

    private static boolean close(double a, double b) { return Math.abs(a - b) <= 1.0e-9 * Math.max(1.0, Math.max(Math.abs(a), Math.abs(b))); }
    private static void check(boolean condition, String message) {
        assertions++;
        if (!condition) throw new AssertionError(message);
    }
    private static void expectIllegal(Runnable action, String message) {
        try { action.run(); throw new AssertionError(message); }
        catch (IllegalArgumentException expected) { assertions++; }
    }
}
