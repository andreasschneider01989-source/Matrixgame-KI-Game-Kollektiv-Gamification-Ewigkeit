import java.util.Locale;

/**
 * Equation-to-Truth Bridge: curated derivations and numerical consistency checks.
 * This is an educational verifier, not a general symbolic theorem prover.
 */
public final class EquationTruthBridge {
    private static final double REL_TOL = 1e-10;

    private EquationTruthBridge() { }

    private record Dimension(int mass, int length, int time) {
        Dimension multiply(Dimension other) {
            return new Dimension(mass + other.mass, length + other.length, time + other.time);
        }
        Dimension power(int exponent) {
            return new Dimension(mass * exponent, length * exponent, time * exponent);
        }
        @Override public String toString() {
            return "kg^" + mass + " m^" + length + " s^" + time;
        }
    }

    private static final Dimension MASS = new Dimension(1, 0, 0);
    private static final Dimension LENGTH = new Dimension(0, 1, 0);
    private static final Dimension TIME = new Dimension(0, 0, 1);
    private static final Dimension ACCELERATION = LENGTH.multiply(TIME.power(-2));
    private static final Dimension VELOCITY = LENGTH.multiply(TIME.power(-1));
    private static final Dimension FORCE = MASS.multiply(ACCELERATION);
    private static final Dimension ENERGY = MASS.multiply(LENGTH.power(2)).multiply(TIME.power(-2));

    private static int checks;
    private static int passed;

    private static void checkClose(String label, double actual, double expected) {
        checks++;
        double tolerance = REL_TOL * Math.max(1.0, Math.max(Math.abs(actual), Math.abs(expected)));
        boolean ok = Double.isFinite(actual) && Double.isFinite(expected)
                && Math.abs(actual - expected) <= tolerance;
        if (ok) passed++;
        System.out.printf(Locale.ROOT, "[%s] %s | Ist: %.12g | Soll: %.12g | Abweichung: %.3g%n",
                ok ? "TRUE " : "FALSE", label, actual, expected, Math.abs(actual - expected));
    }

    private static void checkDimension(String label, Dimension left, Dimension right) {
        checks++;
        boolean ok = left.equals(right);
        if (ok) passed++;
        System.out.println("[" + (ok ? "TRUE " : "FALSE") + "] Dimension " + label
                + " | links: " + left + " | rechts: " + right);
    }

    private static void requireDomain(String label, boolean condition) {
        checks++;
        if (condition) passed++;
        System.out.println("[" + (condition ? "VALID" : "INVALID") + "] Voraussetzungen: " + label);
    }

    private static void verifyNewton() {
        System.out.println("\n1) NEWTON: F = m * a");
        System.out.println("Umstellen nach a: F = m*a -> F/m = a  (m != 0)");
        System.out.println("Umstellen nach m: F = m*a -> F/a = m  (a != 0)");
        double mass = 2.0;
        double acceleration = 3.0;
        double force = mass * acceleration;
        checkClose("F = m*a", force, 6.0);
        checkClose("a = F/m", force / mass, acceleration);
        checkClose("m = F/a", force / acceleration, mass);
        checkDimension("Kraft = Masse * Beschleunigung", FORCE, MASS.multiply(ACCELERATION));
        requireDomain("m > 0 kg (physikalische Masse)", mass > 0.0);
        requireDomain("Klassisches Modell: Inertialsystem und konstante Masse", true);
    }

    private static void verifyUniformMotion() {
        System.out.println("\n2) GLEICHFOERMIGE BEWEGUNG: s = v * t");
        System.out.println("Umstellen nach v: v = s/t (t != 0)");
        System.out.println("Umstellen nach t: t = s/v (v != 0)");
        double velocity = 4.0;
        double time = 3.0;
        double distance = velocity * time;
        checkClose("s = v*t", distance, 12.0);
        checkClose("v = s/t", distance / time, velocity);
        checkClose("t = s/v", distance / velocity, time);
        checkDimension("Weg = Geschwindigkeit * Zeit", LENGTH, VELOCITY.multiply(TIME));
        requireDomain("konstante Geschwindigkeit im betrachteten Zeitintervall", true);
        requireDomain("t != 0 fuer v = s/t", time != 0.0);
        requireDomain("v != 0 fuer t = s/v", velocity != 0.0);
    }

    private static void verifyKineticEnergy() {
        System.out.println("\n3) KINETISCHE ENERGIE: E = 1/2 * m * v^2");
        System.out.println("Umstellen nach v: v = sqrt(2*E/m) (m > 0, E >= 0)");
        System.out.println("Umstellen nach m: m = 2*E/v^2 (v != 0)");
        double mass = 2.0;
        double velocity = 3.0;
        double energy = 0.5 * mass * velocity * velocity;
        checkClose("E = 1/2*m*v^2", energy, 9.0);
        checkClose("v = sqrt(2*E/m)", Math.sqrt(2.0 * energy / mass), velocity);
        checkClose("m = 2*E/v^2", 2.0 * energy / (velocity * velocity), mass);
        checkDimension("Energie = Masse * Geschwindigkeit^2", ENERGY, MASS.multiply(VELOCITY.power(2)));
        requireDomain("m > 0 kg", mass > 0.0);
        requireDomain("E >= 0 J fuer reelle Wurzel", energy >= 0.0);
        requireDomain("v != 0 fuer m = 2E/v^2", velocity != 0.0);
    }

    private static void verifyPythagoras() {
        System.out.println("\n4) PYTHAGORAS: c^2 = a^2 + b^2");
        System.out.println("Umstellen nach c: c = sqrt(a^2 + b^2) (Laengen a,b >= 0)");
        double a = 3.0;
        double b = 4.0;
        double c = Math.sqrt(a * a + b * b);
        checkClose("c = sqrt(a^2+b^2)", c, 5.0);
        checkClose("c^2 = a^2+b^2", c * c, a * a + b * b);
        checkDimension("alle Seitenquadrate", LENGTH.power(2), LENGTH.power(2));
        requireDomain("rechtwinkliges Dreieck; a,b sind Seitenlaengen", a >= 0.0 && b >= 0.0);
    }

    private static void explainTruthLevels() {
        System.out.println("\nWAS BEDEUTET TRUE HIER?");
        System.out.println("1. Algebraisch: Die Umformung folgt aus aequivalenten Rechenschritten und den genannten Bedingungen.");
        System.out.println("2. Numerisch: Beispielwerte werden eingesetzt; die Abweichung wird gegen eine Toleranz geprueft.");
        System.out.println("3. Dimensional: Beide Seiten muessen dieselbe physikalische Dimension besitzen.");
        System.out.println("4. Physikalisch: Das Modell gilt nur unter den jeweils genannten Voraussetzungen.");
        System.out.println("Einige numerische Beispiele sind kein allgemeiner mathematischer Beweis.");
    }

    public static void main(String[] args) {
        checks = 0;
        passed = 0;
        System.out.println("MATRIXGAME - EQUATION-TO-TRUTH BRIDGE");
        System.out.println("Herleiten -> Umstellen -> Einsetzen -> Dimension pruefen -> Gueltigkeit bewerten");
        verifyNewton();
        verifyUniformMotion();
        verifyKineticEnergy();
        verifyPythagoras();
        explainTruthLevels();
        System.out.println("\nERGEBNIS: " + passed + "/" + checks + " Pruefungen bestanden.");
        if (passed != checks) throw new IllegalStateException("Mindestens eine Pruefung ist fehlgeschlagen.");
    }
}
