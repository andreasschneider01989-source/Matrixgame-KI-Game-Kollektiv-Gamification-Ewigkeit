package matrixgame.gridphysics;

import java.util.List;
import java.util.Optional;

import matrixgame.gridphysics.GridPhysicsCore.AttackOutcome;
import matrixgame.gridphysics.GridPhysicsCore.AttackProfile;
import matrixgame.gridphysics.GridPhysicsCore.Body;
import matrixgame.gridphysics.GridPhysicsCore.CollisionOutcome;
import matrixgame.gridphysics.GridPhysicsCore.CollisionSettings;
import matrixgame.gridphysics.GridPhysicsCore.Combatant;
import matrixgame.gridphysics.GridPhysicsCore.GridCell;
import matrixgame.gridphysics.GridPhysicsCore.ScreenPoint;
import matrixgame.gridphysics.GridPhysicsCore.SpatialMode;
import matrixgame.gridphysics.GridPhysicsCore.Vec3;
import matrixgame.gridphysics.GridPhysicsCore.Zoom2D;

/** No-dependency deterministic test harness for Java 17+. */
public final class GridPhysicsSelfTest {
    private static int assertions;

    private GridPhysicsSelfTest() { }

    public static void main(String[] args) {
        testQuadtreeSubdivision();
        testOctreeSubdivision();
        testDensityAndProjection();
        testZoomAnchorAndPan();
        testCollisionImpulseAndDamage();
        testNoCollisionAndDimensionGuard();
        testStaticCollision();
        testCombatRangeCooldownAndTeams();
        testMovementSpeed();
        testValidation();
        System.out.println(assertions + " assertions passed across 10 test groups.");
    }

    private static void testQuadtreeSubdivision() {
        GridCell root = new GridCell(SpatialMode.PLANAR_2D, 0, 0, 0, 0, 8.0, 64.0);
        List<GridCell> children = root.subdivide();
        check(children.size() == 4, "2D subdivision creates four children");
        check(children.stream().mapToDouble(GridCell::massKg).sum() == 64.0, "2D mass conserved");
        check(children.stream().allMatch(c -> c.level() == 1 && c.sideLengthMeters() == 4.0),
                "2D children halve side length");
        check(children.get(3).ix() == 1 && children.get(3).iy() == 1, "2D child coordinates are deterministic");
    }

    private static void testOctreeSubdivision() {
        GridCell root = new GridCell(SpatialMode.VOLUME_3D, 0, 0, 0, 0, 4.0, 64.0);
        List<GridCell> children = root.subdivide();
        check(children.size() == 8, "3D subdivision creates eight children");
        check(children.stream().mapToDouble(GridCell::massKg).sum() == 64.0, "3D mass conserved");
        check(children.stream().allMatch(c -> c.sideLengthMeters() == 2.0 && c.massKg() == 8.0),
                "3D child dimensions and masses are correct");
        check(children.stream().map(GridCell::iz).distinct().count() == 2, "3D subdivision has two depth layers");
    }

    private static void testDensityAndProjection() {
        GridCell planar = new GridCell(SpatialMode.PLANAR_2D, 0, 0, 0, 0, 2.0, 12.0);
        check(close(planar.arealDensityKgPerSquareMeter(), 3.0), "2D areal density is kg/m^2");
        check(close(planar.projected3dDensityKgPerCubicMeter(3.0), 1.0), "2D projection needs explicit thickness");
        GridCell spatial = new GridCell(SpatialMode.VOLUME_3D, 0, 0, 0, 0, 2.0, 64.0);
        check(close(spatial.densityKgPerCubicMeter(), 8.0), "3D volumetric density is kg/m^3");
        List<GridCell> planarChildren = planar.subdivide();
        check(planarChildren.stream().allMatch(c -> close(c.arealDensityKgPerSquareMeter(), 3.0)),
                "Quadtree split preserves areal density");
        check(spatial.subdivide().stream().allMatch(c -> close(c.densityKgPerCubicMeter(), 8.0)),
                "Octree split preserves volumetric density");
    }

    private static void testZoomAnchorAndPan() {
        Zoom2D camera = new Zoom2D(10.0, 100.0, 50.0);
        ScreenPoint before = camera.screenToWorld(240.0, 170.0);
        Zoom2D zoomed = camera.zoomAt(4.0, 240.0, 170.0);
        ScreenPoint after = zoomed.screenToWorld(240.0, 170.0);
        check(close(before.x(), after.x()) && close(before.y(), after.y()), "cursor-anchored zoom preserves world point");
        Zoom2D panned = zoomed.pan(25.0, -10.0);
        ScreenPoint shifted = panned.worldToScreen(after.x(), after.y());
        check(close(shifted.x(), 265.0) && close(shifted.y(), 160.0), "pan changes only screen offset");
    }

    private static void testCollisionImpulseAndDamage() {
        Body a = body("a", 0.0, 2.0, 100.0, true);
        Body b = body("b", 1.5, -2.0, 100.0, true);
        Optional<CollisionOutcome> maybe = GridPhysicsCore.collide(a, b,
                new CollisionSettings(1.0, 0.25, 0.8, 0.0));
        check(maybe.isPresent(), "overlapping AABBs collide");
        CollisionOutcome result = maybe.orElseThrow();
        check(close(result.impactEnergyJoules(), 8.0), "impact energy uses reduced mass and normal speed");
        check(close(result.bodyA().velocityMetersPerSecond().x(), 0.0)
                && close(result.bodyB().velocityMetersPerSecond().x(), 0.0), "equal masses exchange impulse symmetrically");
        check(close(result.damageA(), 1.0) && close(result.damageB(), 1.0), "impact damage is split deterministically");
        check(close(result.bodyA().health(), 99.0) && close(result.bodyB().health(), 99.0), "health decreases without merging units");
        check(result.bodyA().massKg() == a.massKg() && result.bodyB().massKg() == b.massKg(), "collision preserves mass");
    }

    private static void testNoCollisionAndDimensionGuard() {
        Body a = body("a", 0.0, 0.0, 10.0, true);
        Body far = body("far", 3.0, 0.0, 10.0, true);
        check(GridPhysicsCore.collide(a, far, CollisionSettings.gameDefault()).isEmpty(), "separated AABBs do not collide");
        Body threeD = new Body("3d", SpatialMode.VOLUME_3D, new Vec3(0, 0, 0),
                new Vec3(1, 1, 1), new Vec3(0, 0, 0), 1.0, 0.0, true, 10, 10);
        expectIllegal(() -> GridPhysicsCore.collide(a, threeD, CollisionSettings.gameDefault()),
                "2D and 3D bodies cannot collide implicitly");
    }

    private static void testStaticCollision() {
        Body moving = body("moving", 0.0, 3.0, 100.0, true);
        Body wall = new Body("wall", SpatialMode.PLANAR_2D, new Vec3(1.5, 0, 0),
                new Vec3(1, 1, 0), new Vec3(0, 0, 0), 100.0, 0.0, false, 100, 100);
        CollisionOutcome outcome = GridPhysicsCore.collide(moving, wall, CollisionSettings.gameDefault()).orElseThrow();
        check(outcome.bodyB().positionMeters().x() == wall.positionMeters().x(), "static body does not move");
        check(outcome.bodyA().velocityMetersPerSecond().x() == 0.0, "inelastic collision stops moving body");
    }

    private static void testCombatRangeCooldownAndTeams() {
        AttackProfile profile = new AttackProfile(2.0, 15.0, 2.0, 3.0);
        Combatant red = new Combatant("red", 1, SpatialMode.PLANAR_2D,
                new Vec3(0, 0, 0), 100, 100, profile, 0.0);
        Combatant blue = new Combatant("blue", 2, SpatialMode.PLANAR_2D,
                new Vec3(1.5, 0, 0), 20, 20, profile, 0.0);
        AttackOutcome hit = GridPhysicsCore.tryAttack(red, blue, 1.0);
        check(hit.hit() && hit.damageApplied() == 15.0, "enemy in range takes attack damage");
        check(hit.targetAfter().health() == 5.0, "combat target health updates");
        check(GridPhysicsCore.tryAttack(hit.attackerAfter(), hit.targetAfter(), 1.1).reason().equals("cooldown"),
                "attack cooldown is enforced");
        Combatant ally = new Combatant("ally", 1, SpatialMode.PLANAR_2D,
                new Vec3(1, 0, 0), 50, 50, profile, 0.0);
        check(GridPhysicsCore.tryAttack(red, ally, 1.0).reason().equals("same-team"), "same-team damage is blocked");
        Combatant distant = new Combatant("distant", 2, SpatialMode.PLANAR_2D,
                new Vec3(4, 0, 0), 50, 50, profile, 0.0);
        check(GridPhysicsCore.tryAttack(red, distant, 1.0).reason().equals("out-of-range"), "range is enforced");
    }

    private static void testMovementSpeed() {
        AttackProfile profile = new AttackProfile(1.0, 1.0, 1.0, 2.0);
        Combatant unit = new Combatant("unit", 1, SpatialMode.PLANAR_2D,
                new Vec3(0, 0, 0), 10, 10, profile, 0.0);
        Combatant moved = unit.moveToward(new Vec3(10, 0, 0), 1.5);
        check(close(moved.positionMeters().x(), 3.0), "movement is capped by speed times delta time");
    }

    private static void testValidation() {
        expectIllegal(() -> new GridCell(SpatialMode.PLANAR_2D, 0, 0, 0, 1, 1.0, 1.0),
                "planar cell rejects z index");
        expectIllegal(() -> new Zoom2D(0.0, 0.0, 0.0), "camera rejects zero zoom");
        expectIllegal(() -> new AttackProfile(1.0, 1.0, 0.0, 1.0), "attack rate must be positive");
    }

    private static Body body(String id, double x, double vx, double health, boolean movable) {
        return new Body(id, SpatialMode.PLANAR_2D, new Vec3(x, 0, 0),
                new Vec3(1, 1, 0), new Vec3(vx, 0, 0), 2.0, 0.0,
                movable, health, 100.0);
    }

    private static boolean close(double actual, double expected) {
        return Math.abs(actual - expected) < 1.0e-9;
    }

    private static void check(boolean condition, String message) {
        assertions++;
        if (!condition) throw new AssertionError(message);
    }

    private static void expectIllegal(Runnable action, String message) {
        assertions++;
        try {
            action.run();
        } catch (IllegalArgumentException expected) {
            return;
        }
        throw new AssertionError(message);
    }
}
