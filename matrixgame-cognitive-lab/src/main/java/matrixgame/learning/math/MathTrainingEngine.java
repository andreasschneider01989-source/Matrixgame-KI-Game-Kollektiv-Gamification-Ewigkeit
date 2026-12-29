package matrixgame.learning.math;

import java.util.ArrayDeque;
import java.util.EnumMap;
import java.util.Map;
import java.util.Objects;
import java.util.Random;

/**
 * Deterministic task generation, answer grading and non-punitive adaptation
 * for the Matrixgame mathematics workshop.
 */
public final class MathTrainingEngine {
    public enum Skill {
        MENTAL_DIVISION("Kopfrechnen und Division"),
        FRACTIONS("Brüche und Dezimalzahlen"),
        NUMBER_BASES("Zahlensysteme"),
        PAGE_ADDRESSING("Seitennummern und Adressbits"),
        MEMORY_CAPACITY("Virtueller und physischer Speicher"),
        POWERS_ROOTS("Potenzen und Wurzeln"),
        GCD_LCM("ggT und kgV"),
        KINEMATICS("Geschwindigkeit und Ortsänderung"),
        DISK_CAPACITY("Datenträgerkapazität");

        private final String label;
        Skill(String label) { this.label = label; }
        public String label() { return label; }
        @Override public String toString() { return label; }
    }

    public record Task(
            String id,
            Skill skill,
            String prompt,
            String expectedAnswer,
            boolean numericAnswer,
            double expectedNumeric,
            double tolerance,
            String hint,
            String explanation) {
        public Task {
            if (id == null || id.isBlank()) throw new IllegalArgumentException("Task id must not be blank.");
            Objects.requireNonNull(skill, "skill");
            if (prompt == null || prompt.isBlank()) throw new IllegalArgumentException("Prompt must not be blank.");
            if (expectedAnswer == null || expectedAnswer.isBlank()) throw new IllegalArgumentException("Expected answer must not be blank.");
            if (numericAnswer && !Double.isFinite(expectedNumeric)) throw new IllegalArgumentException("Expected numeric answer must be finite.");
            if (!Double.isFinite(tolerance) || tolerance < 0) throw new IllegalArgumentException("Tolerance must be finite and non-negative.");
            if (hint == null || explanation == null) throw new IllegalArgumentException("Hint and explanation must be present.");
        }
    }

    public record Grade(boolean correct, String expectedAnswer, String explanation) { }

    private MathTrainingEngine() { }

    /** Same seed, skill and difficulty always produce the same task. */
    public static Task createTask(Skill skill, long seed, int difficulty) {
        Objects.requireNonNull(skill, "skill");
        if (difficulty < 1 || difficulty > 5) throw new IllegalArgumentException("Difficulty must be from 1 to 5.");
        Random random = new Random(seed);
        return switch (skill) {
            case MENTAL_DIVISION -> division(random, difficulty, seed);
            case FRACTIONS -> fraction(random, difficulty, seed);
            case NUMBER_BASES -> baseConversion(random, difficulty, seed);
            case PAGE_ADDRESSING -> pageBits(random, difficulty, seed);
            case MEMORY_CAPACITY -> memoryBytes(random, difficulty, seed);
            case POWERS_ROOTS -> powersAndRoots(random, difficulty, seed);
            case GCD_LCM -> gcdOrLcm(random, difficulty, seed);
            case KINEMATICS -> kinematics(random, difficulty, seed);
            case DISK_CAPACITY -> diskCapacity(random, difficulty, seed);
        };
    }

    private static Task division(Random random, int difficulty, long seed) {
        int[] divisors = difficulty < 2 ? new int[]{2}
                : difficulty < 4 ? new int[]{2, 4, 5}
                : new int[]{2, 3, 4, 5, 8, 10};
        int divisor = divisors[random.nextInt(divisors.length)];
        int quotient = 40 + random.nextInt(120 * difficulty);
        int dividend = quotient * divisor;
        return numeric("division-" + seed, Skill.MENTAL_DIVISION,
                "Berechne: " + dividend + " ÷ " + divisor + " = ?",
                quotient, 0,
                "Teile beide Ziffern beziehungsweise Stellenwerte durch " + divisor + ".",
                dividend + " ÷ " + divisor + " = " + quotient + ". Bei Division durch 2 kannst du Hunderter, Zehner und Einer getrennt halbieren.");
    }

    private static Task fraction(Random random, int difficulty, long seed) {
        int numerator = 2 + random.nextInt(8 + 2 * difficulty);
        int denominator = 2 + random.nextInt(5 + difficulty);
        while (gcd(numerator, denominator) != 1) numerator++;
        double value = (double) numerator / denominator;
        String display = String.format(java.util.Locale.ROOT, "%.6f", value);
        return numeric("fraction-" + seed, Skill.FRACTIONS,
                "Schreibe " + numerator + "/" + denominator + " als Dezimalzahl (bis zu 4 Nachkommastellen; periodische Werte sind erlaubt).",
                value, 0.00005,
                "Teile den Zähler durch den Nenner. Du darfst auch den exakten Bruch eingeben.",
                "Exakt bleibt der Wert " + numerator + "/" + denominator + "; als Dezimalzahl ist er ungefähr " + display + ". Eine periodische Dezimalzahl wird nicht endlich.");
    }

    private static Task baseConversion(Random random, int difficulty, long seed) {
        int value = 10 + random.nextInt(64 * difficulty);
        int[] bases = {2, 8, 9, 10, 16};
        int targetBase = bases[random.nextInt(bases.length)];
        String expected = Integer.toString(value, targetBase).toUpperCase(java.util.Locale.ROOT);
        return text("base-" + seed, Skill.NUMBER_BASES,
                "Wandle " + value + " (Basis 10) in Basis " + targetBase + " um.",
                expected,
                "Teile wiederholt durch die Zielbasis und lies die Reste von unten nach oben.",
                value + " in Basis " + targetBase + " ist " + expected + ". Kontrolliere das Ergebnis durch Rückumwandlung in Basis 10.");
    }

    private static Task pageBits(Random random, int difficulty, long seed) {
        int pages = 2 + random.nextInt(31 * difficulty);
        int bits = requiredAddressBits(pages);
        return numeric("page-bits-" + seed, Skill.PAGE_ADDRESSING,
                "Ein System besitzt " + pages + " virtuelle Seiten. Wie viele Bits braucht man mindestens für die Seitennummer?",
                bits, 0,
                "Gesucht ist die kleinste ganze Zahl b mit 2^b ≥ " + pages + ".",
                "Benötigt werden ceil(log₂(" + pages + ")) = " + bits + " Bits. " + bits + " Bits können " + (1L << bits) + " verschiedene Seiten kennzeichnen.");
    }

    private static Task memoryBytes(Random random, int difficulty, long seed) {
        int pages = 1 + random.nextInt(12 * difficulty);
        int offsetBits = 1 + random.nextInt(4 + difficulty);
        long bytes = virtualMemoryBytes(pages, offsetBits);
        return numeric("memory-bytes-" + seed, Skill.MEMORY_CAPACITY,
                "Byteadressierung: " + pages + " Seiten und " + offsetBits + " Bit Seitenoffset. Wie groß ist der Speicher in Byte?",
                bytes, 0,
                "Eine Seite enthält 2^(Offset-Bits) Byte. Multipliziere diese Seitengröße mit der Seitenanzahl.",
                "Seitengröße = 2^" + offsetBits + " = " + (1L << offsetBits) + " Byte. Gesamt = " + pages + " × " + (1L << offsetBits) + " = " + bytes + " Byte.");
    }

    private static Task powersAndRoots(Random random, int difficulty, long seed) {
        if (random.nextBoolean()) {
            int root = 2 + random.nextInt(4 + difficulty);
            int exponent = random.nextBoolean() ? 2 : 3;
            long value = 1;
            for (int i = 0; i < exponent; i++) value *= root;
            return numeric("root-" + seed, Skill.POWERS_ROOTS,
                    "Berechne die " + (exponent == 2 ? "Quadratwurzel" : "Kubikwurzel") + " aus " + value + ".",
                    root, 0,
                    "Suche die Zahl, die mit sich selbst " + exponent + "-mal multipliziert " + value + " ergibt.",
                    root + "^" + exponent + " = " + value + "; daher ist die gesuchte Wurzel " + root + ".");
        }
        int base = 2 + random.nextInt(3);
        int exponent = random.nextInt(9) - 3;
        double value = Math.pow(base, exponent);
        return numeric("power-" + seed, Skill.POWERS_ROOTS,
                "Berechne " + base + "^" + exponent + ".",
                value, 1.0e-9,
                "Bei negativem Exponenten gilt a^(-n) = 1/(a^n).",
                base + "^" + exponent + " = " + format(value) + ". Ein negativer Exponent bildet den Kehrwert der entsprechenden positiven Potenz.");
    }

    private static Task gcdOrLcm(Random random, int difficulty, long seed) {
        int a = 12 + random.nextInt(25 * difficulty);
        int b = 12 + random.nextInt(25 * difficulty);
        boolean askGcd = random.nextBoolean();
        int answer = askGcd ? gcd(a, b) : Math.multiplyExact(a / gcd(a, b), b);
        return numeric((askGcd ? "gcd-" : "lcm-") + seed, Skill.GCD_LCM,
                (askGcd ? "Bestimme den größten gemeinsamen Teiler (ggT)" : "Bestimme das kleinste gemeinsame Vielfache (kgV)")
                        + " von " + a + " und " + b + ".",
                answer, 0,
                askGcd ? "Nutze den euklidischen Algorithmus oder prüfe gemeinsame Teiler."
                        : "Nutze kgV(a,b) = a × b / ggT(a,b).",
                (askGcd ? "ggT" : "kgV") + "(" + a + ", " + b + ") = " + answer + ".");
    }

    private static Task kinematics(Random random, int difficulty, long seed) {
        int velocity = random.nextInt(19 * difficulty + 1) - 9 * difficulty;
        if (velocity == 0) velocity = -4;
        int seconds = 1 + random.nextInt(5 + difficulty);
        int displacement = velocity * seconds;
        return numeric("kinematics-" + seed, Skill.KINEMATICS,
                "Berechne die gerichtete Ortsänderung Δx: v = " + velocity + " m/s, t = " + seconds + " s. Ergebnis in Metern.",
                displacement, 0,
                "Verwende Δx = v × t. Das Vorzeichen zeigt die Richtung an.",
                "Δx = " + velocity + " m/s × " + seconds + " s = " + displacement
                        + " m. Eine negative Ortsänderung bedeutet Bewegung entgegen der positiven Koordinatenrichtung; die zurückgelegte Weglänge wäre der Betrag.");
    }

    private static Task diskCapacity(Random random, int difficulty, long seed) {
        int platters = 1 + random.nextInt(Math.min(3, difficulty));
        int cylinders = 1 + random.nextInt(2 + difficulty);
        int sectors = 2 + random.nextInt(3 + difficulty);
        int bytesPerSector = new int[]{128, 256, 512}[random.nextInt(3)];
        long bytes = diskCapacityBytes(platters, cylinders, sectors, bytesPerSector);
        return numeric("disk-capacity-" + seed, Skill.DISK_CAPACITY,
                "Vereinfachtes Festplattenmodell: " + platters + " Platten, " + cylinders
                        + " Zylinder, " + sectors + " Sektoren pro Spur und " + bytesPerSector
                        + " Byte pro Sektor. Wie groß ist die Kapazität in Byte?",
                bytes, 0,
                "Im Modell hat jede Platte zwei nutzbare Oberflächen/Köpfe. Multipliziere Köpfe × Zylinder × Sektoren × Byte.",
                "Kapazität = " + platters + " × 2 Oberflächen × " + cylinders + " × " + sectors
                        + " × " + bytesPerSector + " = " + bytes + " Byte. Reale Laufwerke können zusätzliche Geometrie- und Verwaltungsdetails besitzen.");
    }

    private static Task numeric(String id, Skill skill, String prompt, double expected,
                                double tolerance, String hint, String explanation) {
        return new Task(id, skill, prompt, format(expected), true, expected, tolerance, hint, explanation);
    }

    private static Task text(String id, Skill skill, String prompt, String expected,
                             String hint, String explanation) {
        return new Task(id, skill, prompt, expected, false, 0, 0, hint, explanation);
    }

    public static Grade grade(Task task, String submitted) {
        Objects.requireNonNull(task, "task");
        if (submitted == null || submitted.isBlank()) {
            return new Grade(false, task.expectedAnswer(), task.explanation());
        }
        boolean correct;
        if (task.numericAnswer()) {
            Double parsed = parseNumber(submitted);
            correct = parsed != null && Math.abs(parsed - task.expectedNumeric()) <= task.tolerance();
        } else {
            correct = normalize(submitted).equalsIgnoreCase(normalize(task.expectedAnswer()));
        }
        return new Grade(correct, task.expectedAnswer(), task.explanation());
    }

    private static Double parseNumber(String text) {
        String value = text.trim().replace(" ", "").replace(',', '.');
        try {
            int slash = value.indexOf('/');
            if (slash >= 0) {
                if (slash != value.lastIndexOf('/')) return null;
                double numerator = Double.parseDouble(value.substring(0, slash));
                double denominator = Double.parseDouble(value.substring(slash + 1));
                if (!Double.isFinite(numerator) || !Double.isFinite(denominator) || denominator == 0) return null;
                return numerator / denominator;
            }
            double number = Double.parseDouble(value);
            return Double.isFinite(number) ? number : null;
        } catch (NumberFormatException ex) {
            return null;
        }
    }

    private static String normalize(String value) {
        return value.trim().replaceAll("\\s+", "").replace("_", "").toUpperCase(java.util.Locale.ROOT);
    }

    public static int requiredAddressBits(int pageCount) {
        if (pageCount < 1) throw new IllegalArgumentException("Page count must be at least one.");
        return pageCount <= 1 ? 0 : Integer.SIZE - Integer.numberOfLeadingZeros(pageCount - 1);
    }

    public static long virtualMemoryBytes(int pageCount, int offsetBits) {
        if (pageCount < 1) throw new IllegalArgumentException("Page count must be at least one.");
        if (offsetBits < 0 || offsetBits > 30) throw new IllegalArgumentException("Offset bits must be from 0 to 30.");
        return Math.multiplyExact((long) pageCount, 1L << offsetBits);
    }

    /** Classic CHS-style teaching model: two usable surfaces per platter. */
    public static long diskCapacityBytes(int platters, int cylinders, int sectorsPerTrack, int bytesPerSector) {
        if (platters < 1 || cylinders < 1 || sectorsPerTrack < 1 || bytesPerSector < 1)
            throw new IllegalArgumentException("Disk geometry values must all be positive.");
        return Math.multiplyExact(Math.multiplyExact(Math.multiplyExact(Math.multiplyExact((long) platters, 2L),
                cylinders), sectorsPerTrack), bytesPerSector);
    }

    public static int gcd(int a, int b) {
        a = Math.abs(a);
        b = Math.abs(b);
        while (b != 0) {
            int remainder = a % b;
            a = b;
            b = remainder;
        }
        return a;
    }

    private static String format(double value) {
        if (value == Math.rint(value) && Math.abs(value) <= Long.MAX_VALUE) return Long.toString((long) value);
        return java.math.BigDecimal.valueOf(value).stripTrailingZeros().toPlainString().replace('.', ',');
    }

    public static final class AdaptiveProgress {
        private static final int WINDOW = 5;
        private final Map<Skill, SkillState> states = new EnumMap<>(Skill.class);
        private int totalAttempts;
        private int totalCorrect;
        private int xp;

        public AdaptiveProgress() {
            for (Skill skill : Skill.values()) states.put(skill, new SkillState());
        }

        public void record(Skill skill, boolean correct) {
            SkillState state = states.get(Objects.requireNonNull(skill, "skill"));
            state.attempts++;
            if (correct) {
                state.correct++;
                totalCorrect++;
                xp += 2;
            }
            totalAttempts++;
            state.recent.addLast(correct);
            if (state.recent.size() > WINDOW) state.recent.removeFirst();
            if (state.recent.size() >= 4) {
                long recentCorrect = state.recent.stream().filter(Boolean::booleanValue).count();
                double recentAccuracy = (double) recentCorrect / state.recent.size();
                if (recentAccuracy >= 0.8 && state.difficulty < 5) {
                    state.difficulty++;
                    state.recent.clear();
                } else if (recentAccuracy <= 0.4 && state.difficulty > 1) {
                    state.difficulty--;
                    state.recent.clear();
                }
            }
        }

        public int difficulty(Skill skill) { return states.get(Objects.requireNonNull(skill, "skill")).difficulty; }
        public int attempts(Skill skill) { return states.get(Objects.requireNonNull(skill, "skill")).attempts; }
        public int correct(Skill skill) { return states.get(Objects.requireNonNull(skill, "skill")).correct; }
        public int totalAttempts() { return totalAttempts; }
        public int totalCorrect() { return totalCorrect; }
        public int xp() { return xp; }
        public double accuracy() { return totalAttempts == 0 ? 0.0 : (double) totalCorrect / totalAttempts; }

        /** Recommends the least accurate skill with at least two attempts; otherwise mental division. */
        public Skill recommendedSkill() {
            Skill selected = Skill.MENTAL_DIVISION;
            double lowestAccuracy = Double.POSITIVE_INFINITY;
            for (Skill skill : Skill.values()) {
                SkillState state = states.get(skill);
                if (state.attempts >= 2) {
                    double accuracy = (double) state.correct / state.attempts;
                    if (accuracy < lowestAccuracy) {
                        lowestAccuracy = accuracy;
                        selected = skill;
                    }
                }
            }
            return selected;
        }

        private static final class SkillState {
            private int attempts;
            private int correct;
            private int difficulty = 1;
            private final ArrayDeque<Boolean> recent = new ArrayDeque<>();
        }
    }
}
