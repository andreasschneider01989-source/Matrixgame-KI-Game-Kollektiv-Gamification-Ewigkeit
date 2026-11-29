package matrixgame.personalquest;

import java.nio.file.Files;
import java.nio.file.Path;
import matrixgame.personalquest.PersonalFutureQuest.Category;
import matrixgame.personalquest.PersonalFutureQuest.Outcome;
import matrixgame.personalquest.PersonalFutureQuest.OutcomeStatus;
import matrixgame.personalquest.QuestLearningStore.LearningSnapshot;
import matrixgame.personalquest.QuestLearningStore.PublicShareCard;

/** Synthetic tests only; all temporary data is deleted after the test. */
public final class QuestLearningStoreSelfTest {
    private QuestLearningStoreSelfTest() { }
    public static void main(String[] args) throws Exception {
        testOutcomeAggregation();
        testExplicitLocalPersistence();
        testMissingDirectoryIsNotCreated();
        testPublicCardContainsOnlyTemplateData();
        System.out.println("Personal Future Quest P1 self-tests: 4 passed.");
    }
    private static void testOutcomeAggregation() {
        LearningSnapshot s = new LearningSnapshot(0, 0, 0, 0, 0)
                .record(new Outcome("q1", OutcomeStatus.COMPLETED, true))
                .record(new Outcome("q2", OutcomeStatus.RESTED, true))
                .record(new Outcome("q3", OutcomeStatus.DEFERRED, true));
        check(s.completed() == 1 && s.rested() == 1 && s.deferred() == 1 && s.total() == 3,
                "outcomes aggregate into bounded categories");
        boolean rejected = false;
        try {
            s.record(new Outcome("q4", OutcomeStatus.COMPLETED, false));
        } catch (IllegalArgumentException expected) { rejected = true; }
        check(rejected, "unconfirmed outcomes cannot update the learning store");
    }
    private static void testExplicitLocalPersistence() throws Exception {
        Path dir = Files.createTempDirectory("pquest-p1-test-");
        Path file = dir.resolve("private-test.properties");
        try {
            LearningSnapshot expected = new LearningSnapshot(2, 1, 3, 4, 5);
            QuestLearningStore.save(file, expected);
            check(Files.isRegularFile(file), "explicit save creates selected file");
            check(QuestLearningStore.load(file).equals(expected), "saved aggregate reloads exactly");
            String raw = Files.readString(file);
            check(!raw.contains("email") && !raw.contains("journal") && !raw.contains("name="),
                    "storage has no identity or journal fields");
        } finally {
            Files.deleteIfExists(file);
            Files.deleteIfExists(dir);
        }
    }
    private static void testMissingDirectoryIsNotCreated() throws Exception {
        Path parent = Files.createTempDirectory("pquest-p1-missing-");
        Path missing = parent.resolve("not-created");
        try {
            boolean failed = false;
            try {
                QuestLearningStore.save(missing.resolve("private.properties"),
                        new LearningSnapshot(0, 0, 0, 0, 0));
            } catch (java.io.IOException expected) { failed = true; }
            check(failed && !Files.exists(missing), "store refuses to create unselected directory");
        } finally { Files.deleteIfExists(parent); }
    }
    private static void testPublicCardContainsOnlyTemplateData() {
        PublicShareCard card = new PublicShareCard("template-001", Category.CONNECT,
                "Compare perspectives", "Ask one trusted source for another perspective.");
        String md = card.toMarkdown();
        check(md.contains("template-001") && md.contains("CONNECT"), "card includes reusable template data");
        check(md.contains("no personal outcome included"), "card explicitly excludes personal outcomes");
        check(!md.contains("userId") && !md.contains("journal"), "card excludes identity and journal fields");
    }
    private static void check(boolean ok, String message) {
        if (!ok) throw new AssertionError(message);
    }
}
