package matrixgame.personalquest;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Objects;
import java.util.Properties;

import matrixgame.personalquest.PersonalFutureQuest.Category;
import matrixgame.personalquest.PersonalFutureQuest.Outcome;
import matrixgame.personalquest.PersonalFutureQuest.OutcomeStatus;

/** Explicit-path, offline-only storage for coarse outcome counts. */
public final class QuestLearningStore {
    private static final String FORMAT_VERSION = "1";
    private QuestLearningStore() { }

    public record LearningSnapshot(int completed, int partial, int deferred, int declined, int rested) {
        public LearningSnapshot {
            if (completed < 0 || partial < 0 || deferred < 0 || declined < 0 || rested < 0)
                throw new IllegalArgumentException("Outcome counters cannot be negative.");
        }
        public LearningSnapshot record(Outcome outcome) {
            Objects.requireNonNull(outcome, "outcome");
            if (!outcome.userConfirmed()) {
                throw new IllegalArgumentException("Only a user-confirmed outcome can update learning counts.");
            }
            return switch (outcome.status()) {
                case COMPLETED -> new LearningSnapshot(completed + 1, partial, deferred, declined, rested);
                case PARTIAL -> new LearningSnapshot(completed, partial + 1, deferred, declined, rested);
                case DEFERRED -> new LearningSnapshot(completed, partial, deferred + 1, declined, rested);
                case DECLINED -> new LearningSnapshot(completed, partial, deferred, declined + 1, rested);
                case RESTED -> new LearningSnapshot(completed, partial, deferred, declined, rested + 1);
            };
        }
        public int total() { return completed + partial + deferred + declined + rested; }
    }

    /** Generic contribution card; it contains no outcome or user-specific measurement. */
    public record PublicShareCard(String templateId, Category category, String title, String suggestedAction) {
        public PublicShareCard {
            requireText(templateId, "templateId");
            Objects.requireNonNull(category, "category");
            requireText(title, "title");
            requireText(suggestedAction, "suggestedAction");
        }
        public String toMarkdown() {
            return "### " + title + "\n\n"
                    + "- Template: `" + templateId + "`\n"
                    + "- Category: " + category + "\n"
                    + "- Suggested action: " + suggestedAction + "\n"
                    + "- Status: reusable community template; no personal outcome included\n";
        }
    }

    public static LearningSnapshot load(Path explicitFile) throws IOException {
        Objects.requireNonNull(explicitFile, "explicitFile");
        if (!Files.exists(explicitFile)) return new LearningSnapshot(0, 0, 0, 0, 0);
        Properties p = new Properties();
        try (InputStream in = Files.newInputStream(explicitFile)) { p.load(in); }
        if (!FORMAT_VERSION.equals(p.getProperty("format.version")))
            throw new IOException("Unsupported Personal Future Quest store version.");
        try {
            return new LearningSnapshot(readCount(p, "outcome.completed"),
                    readCount(p, "outcome.partial"), readCount(p, "outcome.deferred"),
                    readCount(p, "outcome.declined"), readCount(p, "outcome.rested"));
        } catch (IllegalArgumentException ex) {
            throw new IOException("Invalid Personal Future Quest store.", ex);
        }
    }

    /** Writes atomically where supported; never creates a parent directory implicitly. */
    public static void save(Path explicitFile, LearningSnapshot snapshot) throws IOException {
        Objects.requireNonNull(explicitFile, "explicitFile");
        Objects.requireNonNull(snapshot, "snapshot");
        Path absolute = explicitFile.toAbsolutePath().normalize();
        Path parent = absolute.getParent();
        if (parent == null || !Files.isDirectory(parent))
            throw new IOException("Choose an existing directory for the private store.");

        Properties p = new Properties();
        p.setProperty("format.version", FORMAT_VERSION);
        p.setProperty("outcome.completed", Integer.toString(snapshot.completed()));
        p.setProperty("outcome.partial", Integer.toString(snapshot.partial()));
        p.setProperty("outcome.deferred", Integer.toString(snapshot.deferred()));
        p.setProperty("outcome.declined", Integer.toString(snapshot.declined()));
        p.setProperty("outcome.rested", Integer.toString(snapshot.rested()));

        Path temporary = Files.createTempFile(parent, ".pquest-", ".tmp");
        try {
            try (OutputStream out = Files.newOutputStream(temporary)) {
                p.store(out, "Private Personal Future Quest aggregate counts; keep this file local");
            }
            try {
                Files.move(temporary, absolute, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            } catch (AtomicMoveNotSupportedException ex) {
                Files.move(temporary, absolute, StandardCopyOption.REPLACE_EXISTING);
            }
        } finally {
            Files.deleteIfExists(temporary);
        }
    }

    private static int readCount(Properties p, String key) {
        int count = Integer.parseInt(p.getProperty(key, "0"));
        if (count < 0) throw new IllegalArgumentException("Negative counter: " + key);
        return count;
    }
    private static void requireText(String value, String name) {
        if (value == null || value.isBlank()) throw new IllegalArgumentException(name + " must not be blank.");
    }
}
