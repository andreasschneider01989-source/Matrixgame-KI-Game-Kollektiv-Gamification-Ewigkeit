/**
 * Headless-Tests für MatrixGameDemo V2 (ohne Fenster ausfuehrbar).
 * Start: java -Djava.awt.headless=true -cp out SimTest
 */
public class SimTest {
    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) {
        testTicksAndIntegration();
        testProjectionRoundtrip();
        testCombatAndScoring();
        System.out.println("PASSED: " + passed + ", FAILED: " + failed);
        if (failed > 0) {
            System.exit(1);
        }
    }

    private static void testTicksAndIntegration() {
        GamePanel panel = new GamePanel(false);
        for (int i = 0; i < 100; i++) {
            panel.tick();
        }
        check("100 Ticks gezählt", panel.simulationTicks == 100);
        check("Universe-Zeit = 10s", Math.abs(panel.universeTime - 10.0) < 0.001);

        boolean finite = true;
        for (Unit u : panel.units) {
            if (!Double.isFinite(u.position.x) || !Double.isFinite(u.position.y) || !Double.isFinite(u.position.z)
                    || !Double.isFinite(u.velocity.x) || !Double.isFinite(u.velocity.y) || !Double.isFinite(u.velocity.z)
                    || u.mass <= 0) {
                finite = false;
            }
        }
        check("Alle Physik-Werte endlich (x,y,z,vx,vy,vz,Masse)", finite);
    }

    private static void testProjectionRoundtrip() {
        GamePanel panel = new GamePanel(false);
        panel.zoom = 2.0;
        panel.cameraX = 10;
        panel.cameraY = -5;
        boolean ok = true;
        Vector3D[] samples = {
            new Vector3D(0, 0, 0),
            new Vector3D(33.3, -21.7, 0),
            new Vector3D(-100, 50, 0)
        };
        for (Vector3D w : samples) {
            java.awt.Point p = panel.worldToScreen(w);
            Vector3D back = panel.screenToWorld(p.x, p.y);
            // Toleranz wegen Ganzzahl-Rundung der Screen-Koordinaten
            if (Math.abs(back.x - w.x) > 1.0 || Math.abs(back.y - w.y) > 1.0) {
                ok = false;
            }
        }
        check("Projection/Rückprojektion (z=0) konsistent", ok);
    }

    private static void testCombatAndScoring() {
        GamePanel panel = new GamePanel(false);
        panel.units.clear();

        Unit a = panel.addWarrior();
        a.team = 0;
        a.position = new Vector3D(0, 0, 0);
        a.movable = false;

        Unit b = panel.addWarrior();
        b.team = 1;
        b.position = new Vector3D(12.5, 0, 0); // in Reichweite 13, ausserhalb Kollision 12
        b.movable = false;

        a.target = b;
        a.decisionAlgorithm = "TACTICAL_FOCUS";
        b.target = a;
        b.decisionAlgorithm = "TACTICAL_FOCUS";

        for (int i = 0; i < 2000 && a.isAlive() && b.isAlive(); i++) {
            panel.tick();
        }

        check("Kampf beendet mit einem Todesfall", !a.isAlive() || !b.isAlive());
        check("Kill einem Team zugerechnet", panel.teamKills[0] + panel.teamKills[1] >= 1);
        check("Todes-Ereignis protokolliert",
                panel.events.stream().anyMatch(e -> e.contains("Gefallen")));
        check("Tote Einheiten aus der Welt entfernt",
                panel.units.stream().allMatch(Unit::isAlive));
    }

    private static void check(String name, boolean cond) {
        if (cond) {
            passed++;
            System.out.println("PASS " + name);
        } else {
            failed++;
            System.out.println("FAIL " + name);
        }
    }
}
