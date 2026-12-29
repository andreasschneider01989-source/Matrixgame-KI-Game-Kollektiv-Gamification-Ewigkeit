package matrixgame.learning.math;

/** Dependency-free regression tests for adaptive math training and unit-safe examples. */
public final class MathTrainingSelfTest {
    private static int checks;
    private MathTrainingSelfTest() { }

    public static void main(String[] args) {
        testDivisionAndFractionFeedback();
        testBaseConversion();
        testAddressingAndMemory();
        testDiskCapacityModel();
        testSignedKinematics();
        testDeterministicTaskGeneration();
        testAdaptiveNonPunitiveProgress();
        testInvalidInputs();
        System.out.println("MathTrainingSelfTest: PASS — " + checks + " assertions across 8 test groups.");
    }

    private static void testDivisionAndFractionFeedback() {
        MathTrainingEngine.Task division = new MathTrainingEngine.Task(
                "review-division", MathTrainingEngine.Skill.MENTAL_DIVISION,
                "778 ÷ 2 = ?", "389", true, 389, 0,
                "Halbiere Hunderter, Zehner und Einer getrennt.",
                "778 ÷ 2 = 389.");
        check(MathTrainingEngine.grade(division, "389").correct(), "778/2 should accept 389");
        check(!MathTrainingEngine.grade(division, "384").correct(), "778/2 should reject 384 and explain the correct result");

        MathTrainingEngine.Task fraction = new MathTrainingEngine.Task(
                "review-fraction", MathTrainingEngine.Skill.FRACTIONS,
                "7/6 als Dezimalzahl", "1,166667", true, 7.0 / 6.0, 0.00005,
                "Teile 7 durch 6 oder gib den exakten Bruch ein.",
                "7/6 = 1,1666…");
        check(MathTrainingEngine.grade(fraction, "7/6").correct(), "Exact fraction form should be accepted");
        check(MathTrainingEngine.grade(fraction, "1,1667").correct(), "Rounded decimal form should be accepted");
        check(!MathTrainingEngine.grade(fraction, "1.15").correct(), "1.15 must not be accepted as 7/6");
    }

    private static void testBaseConversion() {
        MathTrainingEngine.Task task = new MathTrainingEngine.Task(
                "review-base", MathTrainingEngine.Skill.NUMBER_BASES,
                "38 (Basis 10) in Basis 9", "42", false, 0, 0,
                "Wiederholte Division durch 9.", "38₁₀ = 42₉.");
        check(MathTrainingEngine.grade(task, "42").correct(), "38 base 10 should convert to 42 base 9");
        check(MathTrainingEngine.grade(task, "42 ").correct(), "Whitespace should not change a text answer");
        check(!MathTrainingEngine.grade(task, "43").correct(), "Incorrect base conversion should be rejected");
    }

    private static void testAddressingAndMemory() {
        check(MathTrainingEngine.requiredAddressBits(1) == 0, "One page needs zero index bits");
        check(MathTrainingEngine.requiredAddressBits(9) == 4, "Nine pages need four bits");
        check(MathTrainingEngine.requiredAddressBits(79) == 7, "79 pages need seven bits");
        check(MathTrainingEngine.requiredAddressBits(147) == 8, "147 pages need eight bits");
        check(MathTrainingEngine.virtualMemoryBytes(16, 5) == 512, "16 pages × 32 bytes = 512 bytes");
        check(MathTrainingEngine.virtualMemoryBytes(2, 3) == 16, "2 pages × 8 bytes = 16 bytes");
    }

    private static void testDiskCapacityModel() {
        check(MathTrainingEngine.diskCapacityBytes(1, 1, 2, 2) == 8,
                "One platter, two surfaces, one cylinder, two sectors and two bytes = 8 bytes");
        check(MathTrainingEngine.diskCapacityBytes(1, 2, 3, 2) == 24,
                "One platter, two surfaces, two cylinders, three sectors and two bytes = 24 bytes");
    }

    private static void testSignedKinematics() {
        MathTrainingEngine.Task task = new MathTrainingEngine.Task(
                "review-motion", MathTrainingEngine.Skill.KINEMATICS,
                "Gerichtete Ortsänderung bei v=-4 m/s und t=5 s", "-20", true, -20, 0,
                "Δx = v × t.", "Δx = -4 × 5 = -20 m; die Weglänge ist 20 m.");
        check(MathTrainingEngine.grade(task, "-20").correct(), "Signed displacement should preserve a negative direction");
        check(!MathTrainingEngine.grade(task, "20").correct(), "Signed displacement must not be confused with path length");
    }

    private static void testDeterministicTaskGeneration() {
        for (MathTrainingEngine.Skill skill : MathTrainingEngine.Skill.values()) {
            MathTrainingEngine.Task first = MathTrainingEngine.createTask(skill, 31989L, 3);
            MathTrainingEngine.Task second = MathTrainingEngine.createTask(skill, 31989L, 3);
            check(first.equals(second), "Same seed must reproduce " + skill + " task");
            check(MathTrainingEngine.grade(first, first.expectedAnswer()).correct(),
                    "A task's own canonical answer must pass for " + skill);
        }
    }

    private static void testAdaptiveNonPunitiveProgress() {
        MathTrainingEngine.AdaptiveProgress progress = new MathTrainingEngine.AdaptiveProgress();
        MathTrainingEngine.Skill skill = MathTrainingEngine.Skill.MENTAL_DIVISION;
        for (int i = 0; i < 4; i++) progress.record(skill, true);
        check(progress.difficulty(skill) == 2, "Four recent correct answers should gently raise difficulty");
        check(progress.xp() == 8, "Each correct answer should award two XP");
        progress.record(skill, false);
        check(progress.xp() == 8, "An incorrect answer must not remove earned XP");
        check(progress.totalAttempts() == 5 && progress.totalCorrect() == 4,
                "Attempt and correct counters should remain transparent");
        progress.record(MathTrainingEngine.Skill.FRACTIONS, false);
        progress.record(MathTrainingEngine.Skill.FRACTIONS, false);
        check(progress.recommendedSkill() == MathTrainingEngine.Skill.FRACTIONS,
                "Recommendation should target the lowest-accuracy skill after enough evidence");
    }

    private static void testInvalidInputs() {
        expectThrows(() -> MathTrainingEngine.requiredAddressBits(0), "page count");
        expectThrows(() -> MathTrainingEngine.virtualMemoryBytes(2, 31), "offset bits");
        expectThrows(() -> MathTrainingEngine.createTask(MathTrainingEngine.Skill.FRACTIONS, 1, 6), "difficulty");
        MathTrainingEngine.Task task = new MathTrainingEngine.Task(
                "numeric", MathTrainingEngine.Skill.MENTAL_DIVISION, "2 + 2", "4", true, 4, 0,
                "Add the values.", "2 + 2 = 4.");
        check(!MathTrainingEngine.grade(task, "NaN").correct(), "NaN must not be accepted");
        check(!MathTrainingEngine.grade(task, "").correct(), "Blank answer must be treated as unanswered");
    }

    private static void expectThrows(Runnable operation, String label) {
        boolean threw = false;
        try { operation.run(); } catch (IllegalArgumentException ex) { threw = true; }
        check(threw, label + " should be validated");
    }

    private static void check(boolean condition, String label) {
        checks++;
        if (!condition) throw new AssertionError(label);
    }
}
