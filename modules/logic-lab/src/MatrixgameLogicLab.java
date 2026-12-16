import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import java.util.Scanner;

/**
 * Matrixgame Logic Lab - an additive companion to the user's existing Java games.
 * Java 17+; no external dependencies.
 *
 * Modes:
 * 1. Guided sequential assignment trace.
 * 2. Boolean comparison quiz based on a transparent variable state.
 * 3. Floating-point and NaN micro-lesson.
 *
 * The class does not replace or modify any existing project.
 */
public final class MatrixgameLogicLab {
    private static final String[] NAMES = {"a", "b", "c", "d", "e", "f"};
    private static final String[] OPS = {"<", "<=", ">", ">=", "==", "!="};
    private static final Random RANDOM = new Random();

    private MatrixgameLogicLab() { }

    private static final class State {
        private final Map<String, Double> values = new LinkedHashMap<>();

        void put(String name, double value) {
            values.put(name, value);
        }

        double get(String name) {
            Double value = values.get(name);
            if (value == null) {
                throw new IllegalArgumentException("Unbekannte Variable: " + name);
            }
            return value;
        }

        void print() {
            System.out.println("\nAktueller Variablenzustand:");
            for (Map.Entry<String, Double> entry : values.entrySet()) {
                System.out.printf(Locale.ROOT, "  %s = %.12f%n", entry.getKey(), entry.getValue());
            }
        }
    }

    private static final class Question {
        final String leftName;
        final String operator;
        final String rightName;
        final boolean answer;

        Question(String leftName, String operator, String rightName, State state) {
            this.leftName = leftName;
            this.operator = operator;
            this.rightName = rightName;
            this.answer = evaluate(state.get(leftName), operator, state.get(rightName));
        }

        String prompt() {
            return leftName + " " + operator + " " + rightName;
        }
    }

    /** Exact Java primitive-double comparison semantics, including NaN. */
    public static boolean evaluate(double left, String operator, double right) {
        return switch (operator) {
            case "<" -> left < right;
            case "<=" -> left <= right;
            case ">" -> left > right;
            case ">=" -> left >= right;
            case "==" -> left == right;
            case "!=" -> left != right;
            default -> throw new IllegalArgumentException("Unbekannter Vergleichsoperator: " + operator);
        };
    }

    /** An example trace with deliberate aliases and a zero value. */
    public static State createTeachingState() {
        State state = new State();
        state.put("a", 0.24);
        state.put("b", 0.58);
        state.put("c", 0.64);
        state.put("d", 0.58);
        state.put("e", 0.10);
        state.put("f", 0.24);
        return state;
    }

    private static void showGuidedTrace() {
        System.out.println("\nGUIDED TRACE — Zuweisungen werden nacheinander ausgeführt");
        State state = new State();
        state.put("a", 0.24);
        state.put("b", 0.58);
        state.put("c", 0.64);
        state.put("d", 0.58);
        state.put("e", 0.10);
        state.put("f", 0.24);
        System.out.println("Startzustand:");
        state.print();

        String[] statements = {
            "d = b", "f = a", "b = d + 0.10", "c = b", "e = d - d"
        };
        System.out.println("\nAuszuführende Zeilen:");
        for (String line : statements) System.out.println("  " + line);

        // The operations below mirror the displayed sequence, one after another.
        state.put("d", state.get("b"));
        System.out.println("\nNach d = b:");
        state.print();
        state.put("f", state.get("a"));
        System.out.println("\nNach f = a:");
        state.print();
        state.put("b", state.get("d") + 0.10);
        System.out.println("\nNach b = d + 0.10:");
        state.print();
        state.put("c", state.get("b"));
        System.out.println("\nNach c = b:");
        state.print();
        state.put("e", state.get("d") - state.get("d"));
        System.out.println("\nNach e = d - d:");
        state.print();

        System.out.println("\nBeobachtung: d ist eine Kopie von b und f eine Kopie von a; c ist eine Kopie des neuen b.");
        System.out.println("Eine Zuweisung speichert den berechneten Wert. Spätere Änderungen an b ändern c nicht rückwirkend.");
    }

    private static State createRandomState() {
        // Values are generated in hundredths for easier mental comparison.
        // Aliases are deliberate: the game must train equality, not just order.
        State state = new State();
        double a = randomHundredths();
        double b = randomHundredths();
        double c = randomHundredths();
        state.put("a", a);
        state.put("b", b);
        state.put("c", c);
        state.put("d", b);                 // alias of b
        state.put("e", Math.max(0.0, b - 0.20));
        state.put("f", a);                 // alias of a
        return state;
    }

    private static double randomHundredths() {
        return (10 + RANDOM.nextInt(81)) / 100.0;
    }

    private static List<Question> makeQuestions(State state, int count) {
        List<Question> questions = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            String left = NAMES[RANDOM.nextInt(NAMES.length)];
            String right = NAMES[RANDOM.nextInt(NAMES.length)];
            String op = OPS[RANDOM.nextInt(OPS.length)];
            questions.add(new Question(left, op, right, state));
        }
        return questions;
    }

    private static void runBooleanQuiz(Scanner scanner) {
        State state = createRandomState();
        state.print();
        System.out.println("\nRegel: Lies zuerst beide Werte ab, dann wende den Operator an.");
        System.out.println("Antwort: 1 = true, 0 = false. Es gibt 15 Aufgaben.");

        List<Question> questions = makeQuestions(state, 15);
        int correct = 0;
        int streak = 0;
        int maxStreak = 0;
        long start = System.nanoTime();

        for (int i = 0; i < questions.size(); i++) {
            Question question = questions.get(i);
            System.out.println("\nAufgabe " + (i + 1) + "/" + questions.size() + ": " + question.prompt());
            System.out.print("Deine Antwort (1/0): ");
            String input = scanner.nextLine().trim();
            boolean valid = "1".equals(input) || "0".equals(input);
            boolean given = "1".equals(input);
            if (valid && given == question.answer) {
                correct++;
                streak++;
                maxStreak = Math.max(maxStreak, streak);
                System.out.println("Korrekt!  +10 XP" + (streak >= 3 ? " | Serie: " + streak : ""));
            } else {
                streak = 0;
                System.out.println((valid ? "Nicht korrekt." : "Keine gültige 1/0-Antwort.")
                        + " Richtig wäre: " + (question.answer ? "1 (true)" : "0 (false)"));
            }
        }

        long elapsedMillis = (System.nanoTime() - start) / 1_000_000L;
        int accuracy = (int) Math.round(correct * 100.0 / questions.size());
        int xp = correct * 10 + Math.max(0, maxStreak - 2) * 2;
        System.out.println("\nRUNDENBERICHT");
        System.out.println("Richtig: " + correct + "/" + questions.size() + " (" + accuracy + " %)");
        System.out.println("Zeit: " + String.format(Locale.ROOT, "%.1f", elapsedMillis / 1000.0) + " s");
        System.out.println("Längste Serie: " + maxStreak);
        System.out.println("XP: " + xp + " (10 pro richtiger Antwort, kleiner Serienbonus)");
        System.out.println("Hinweis: Genauigkeit und Zeit werden getrennt ausgewiesen.");
    }

    private static void showDoubleLesson() {
        System.out.println("\nDOUBLE-LESSON: GLEICHHEIT, RUNDEFFEKT UND NaN");
        System.out.println("1) double speichert binäre Gleitkommazahlen; viele Dezimalbrüche sind nicht exakt darstellbar.");
        System.out.println("2) == prüft die exakte primitive Gleichheit, nicht eine mathematische Toleranz.");
        System.out.println("3) Für Mess-/Näherungswerte ist oft ein Toleranzvergleich sinnvoll:");
        System.out.println("   Math.abs(x - y) < 1e-9");
        System.out.println("4) Kopien wie d = b haben denselben gespeicherten Wert, bis eine Variable neu zugewiesen wird.");
        System.out.println("5) NaN ist speziell: NaN == NaN ist false; NaN != NaN ist true; alle Ordnungsvergleiche sind false.");
        System.out.println("6) Division durch 0.0 kann Infinity oder NaN erzeugen. Das muss im Generator geprüft werden.");
        double nan = Double.NaN;
        System.out.println("\nJava-Kontrollbeispiele:");
        System.out.println("NaN == NaN  -> " + (nan == nan));
        System.out.println("NaN != NaN  -> " + (nan != nan));
        System.out.println("NaN < 1.0    -> " + (nan < 1.0));
        System.out.println("NaN >= 1.0   -> " + (nan >= 1.0));
    }

    private static void runSelfTests() {
        check(evaluate(2.0, "<", 3.0), "less-than");
        check(evaluate(3.0, ">=", 3.0), "greater-or-equal");
        check(evaluate(3.0, "==", 3.0), "equality");
        check(evaluate(3.0, "!=", 4.0), "inequality");
        check(!evaluate(3.0, "<", 3.0), "strict comparison");
        check(!evaluate(Double.NaN, "==", Double.NaN), "NaN equality");
        check(evaluate(Double.NaN, "!=", Double.NaN), "NaN inequality");
        check(!evaluate(Double.NaN, "<", 1.0), "NaN ordering");
        State state = createTeachingState();
        check(state.get("b") == state.get("d"), "alias b/d");
        check(state.get("a") == state.get("f"), "alias a/f");
        System.out.println("Alle 10 Selbsttests bestanden.");
    }

    private static void check(boolean condition, String label) {
        if (!condition) throw new IllegalStateException("Test fehlgeschlagen: " + label);
    }

    private static void printMenu() {
        System.out.println("\nMATRIXGAME LOGIC LAB");
        System.out.println("1 Geführte Variablen-Spur");
        System.out.println("2 Boolean-Quiz (15 Aufgaben)");
        System.out.println("3 double / == / NaN verstehen");
        System.out.println("4 Aktuellen Beispielzustand anzeigen");
        System.out.println("0 Beenden");
        System.out.print("Auswahl: ");
    }

    public static void main(String[] args) {
        if (args.length > 0 && "--self-test".equals(args[0])) {
            runSelfTests();
            return;
        }
        try (Scanner scanner = new Scanner(System.in)) {
            System.out.println("Willkommen im Matrixgame Logic Lab!");
            boolean running = true;
            while (running) {
                printMenu();
                String choice = scanner.nextLine().trim();
                switch (choice) {
                    case "1" -> showGuidedTrace();
                    case "2" -> runBooleanQuiz(scanner);
                    case "3" -> showDoubleLesson();
                    case "4" -> createTeachingState().print();
                    case "0" -> running = false;
                    default -> System.out.println("Bitte 0, 1, 2, 3 oder 4 eingeben.");
                }
            }
            System.out.println("Session beendet. Nächster Schritt: Aussagen-Spiel mit genau einer wahren Option.");
        } catch (IllegalArgumentException ex) {
            System.err.println("Eingabefehler: " + ex.getMessage());
        }
    }
}
