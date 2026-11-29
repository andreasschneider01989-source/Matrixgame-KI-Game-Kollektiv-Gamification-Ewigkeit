package matrixgame.personalquest;

import java.util.List;
import java.util.Map;

import matrixgame.personalquest.PersonalFutureQuest.Capacity;
import matrixgame.personalquest.PersonalFutureQuest.Category;
import matrixgame.personalquest.PersonalFutureQuest.DailyState;
import matrixgame.personalquest.PersonalFutureQuest.Dimension;
import matrixgame.personalquest.PersonalFutureQuest.Evidence;
import matrixgame.personalquest.PersonalFutureQuest.EvidenceSource;
import matrixgame.personalquest.PersonalFutureQuest.Mode;
import matrixgame.personalquest.PersonalFutureQuest.Outcome;
import matrixgame.personalquest.PersonalFutureQuest.OutcomeStatus;
import matrixgame.personalquest.PersonalFutureQuest.Quest;
import matrixgame.personalquest.PersonalFutureQuest.QuestGenerator;

/** Synthetic, dependency-free tests. No personal records are used. */
public final class PersonalFutureQuestSelfTest {
    private PersonalFutureQuestSelfTest() { }

    public static void main(String[] args) {
        testNoSuggestionsWhenNotRequested();
        testRegenerationMode();
        testCapacityAwareStandardMode();
        testExplorationMode();
        testSelfReportsDoNotOverrideHumanChoice();
        testDataValidation();
        testOutcomeAndEvidenceContracts();
        System.out.println("Personal Future Quest self-tests: 7 passed.");
    }

    private static void testNoSuggestionsWhenNotRequested() {
        DailyState state = new DailyState(Mode.STANDARD, Capacity.HIGH, false, Map.of());
        check(QuestGenerator.generate(state).isEmpty(), "user can request no suggestions");
    }

    private static void testRegenerationMode() {
        DailyState state = new DailyState(Mode.REGENERATION, Capacity.HIGH, true, Map.of());
        List<Quest> quests = QuestGenerator.generate(state);
        check(quests.size() == 1, "regeneration stays intentionally small");
        check(quests.get(0).category() == Category.STABILIZE, "regeneration offers stabilization");
        check(quests.get(0).reversible(), "suggestions are reversible");
    }

    private static void testCapacityAwareStandardMode() {
        List<Quest> low = QuestGenerator.generate(
                new DailyState(Mode.STANDARD, Capacity.LOW, true, Map.of()));
        List<Quest> medium = QuestGenerator.generate(
                new DailyState(Mode.STANDARD, Capacity.MEDIUM, true, Map.of()));
        List<Quest> high = QuestGenerator.generate(
                new DailyState(Mode.STANDARD, Capacity.HIGH, true, Map.of()));
        check(low.size() == 1 && low.get(0).effort() == 1,
                "low capacity receives only the smallest step");
        check(medium.size() == 3 - 1, "medium capacity receives two bounded options");
        check(high.size() == 3, "high capacity receives at most three options");
    }

    private static void testExplorationMode() {
        List<Quest> quests = QuestGenerator.generate(
                new DailyState(Mode.EXPLORATION, Capacity.MEDIUM, true, Map.of()));
        check(quests.size() == 3, "exploration offers bounded experiment and supporting options");
        check(quests.get(0).category() == Category.CREATE, "exploration begins with a reversible experiment");
    }

    private static void testSelfReportsDoNotOverrideHumanChoice() {
        DailyState state = new DailyState(Mode.EXPLORATION, Capacity.LOW, true,
                Map.of(Dimension.WELLBEING, 0, Dimension.COMPETENCE, 10));
        List<Quest> quests = QuestGenerator.generate(state);
        check(quests.size() == 2, "capacity limit filters effort without inferring mode from self-reports");
        check(quests.stream().noneMatch(q -> q.effort() > 1), "low capacity caps effort at one");
    }

    private static void testDataValidation() {
        expectFailure(() -> new DailyState(Mode.STANDARD, Capacity.LOW, true,
                Map.of(Dimension.WELLBEING, 11)), "self-report range is validated");
        expectFailure(() -> new Quest(" ", Category.CREATE, "title", "action", 1, true),
                "quest id must not be blank");
        expectFailure(() -> new Evidence("e1", EvidenceSource.SYNTHETIC, "fixture", 1.2),
                "evidence confidence is bounded");
    }

    private static void testOutcomeAndEvidenceContracts() {
        Outcome outcome = new Outcome("stabilize-001", OutcomeStatus.RESTED, true);
        Evidence evidence = new Evidence("synthetic-1", EvidenceSource.SYNTHETIC,
                "Synthetic fixture only", 0.5);
        check(outcome.status() == OutcomeStatus.RESTED, "rest is a valid outcome");
        check(evidence.source() == EvidenceSource.SYNTHETIC, "evidence provenance is explicit");
    }

    private static void expectFailure(Runnable action, String message) {
        boolean failed = false;
        try { action.run(); } catch (IllegalArgumentException expected) { failed = true; }
        check(failed, message);
    }

    private static void check(boolean ok, String message) {
        if (!ok) throw new AssertionError(message);
    }
}
