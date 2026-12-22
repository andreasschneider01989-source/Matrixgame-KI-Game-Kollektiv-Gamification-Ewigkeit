package matrixgame.learning;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.Instant;

/** Evidence-aware comparison of a model prediction with an observed output. */
public final class ExperimentRecord {
    public enum Verdict { MATCH, DEVIATION }
    public enum EvidenceLevel { MODEL, HYPOTHESIS, FACT }
    private final String id, input, operation, assumptions;
    private final double predicted, observed, tolerance;
    private final EvidenceLevel evidenceLevel;
    private final Instant timestamp;

    public ExperimentRecord(String id, String input, String operation, double predicted,
                            double observed, double tolerance, String assumptions, EvidenceLevel level) {
        if (id == null || id.isBlank()) throw new IllegalArgumentException("id is required");
        if (!Double.isFinite(predicted) || !Double.isFinite(observed)
                || !Double.isFinite(tolerance) || tolerance < 0)
            throw new IllegalArgumentException("Values must be finite and tolerance non-negative");
        this.id = id; this.input = input == null ? "" : input; this.operation = operation == null ? "" : operation;
        this.predicted = predicted; this.observed = observed; this.tolerance = tolerance;
        this.assumptions = assumptions == null ? "" : assumptions;
        this.evidenceLevel = level == null ? EvidenceLevel.HYPOTHESIS : level;
        this.timestamp = Instant.now();
    }
    public double residual() { return observed - predicted; }
    public Verdict verdict() { return Math.abs(residual()) <= tolerance ? Verdict.MATCH : Verdict.DEVIATION; }
    public EvidenceLevel evidenceLevel() { return evidenceLevel; }

    /** One JSON object per line, suitable for append-only experiment ledgers. */
    public String toJsonLine() {
        return "{"
            + "\"id\":\"" + escape(id) + "\","
            + "\"timestamp\":\"" + timestamp + "\","
            + "\"input\":\"" + escape(input) + "\","
            + "\"operation\":\"" + escape(operation) + "\","
            + "\"predicted\":" + predicted + ","
            + "\"observed\":" + observed + ","
            + "\"residual\":" + residual() + ","
            + "\"tolerance\":" + tolerance + ","
            + "\"verdict\":\"" + verdict() + "\","
            + "\"evidence_level\":\"" + evidenceLevel + "\","
            + "\"assumptions\":\"" + escape(assumptions) + "\"}";
    }
    public void appendTo(Path path) throws IOException {
        Path parent = path.toAbsolutePath().getParent();
        if (parent != null) Files.createDirectories(parent);
        Files.writeString(path, toJsonLine() + System.lineSeparator(), StandardCharsets.UTF_8,
                StandardOpenOption.CREATE, StandardOpenOption.WRITE, StandardOpenOption.APPEND);
    }
    private static String escape(String text) {
        return text.replace("\\", "\\\\").replace("\"", "\\\"")
                .replace("\n", "\\n").replace("\r", "\\r").replace("\t", "\\t");
    }
}
