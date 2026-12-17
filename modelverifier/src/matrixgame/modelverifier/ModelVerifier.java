package matrixgame.modelverifier;

import java.util.ArrayList;
import java.util.List;

/**
 * Sammelt Prüfergebnisse und trennt die Bilanzen strikt:
 * implementationScore = SPEC_CHECKs (Software-Qualitaet),
 * modelScore = MODEL_CHECKs (wissenschaftliche Beweiskraft).
 * Der Modell-Score kann durch Softwaretests niemals steigen (Q95/Claude-Regel).
 */
public final class ModelVerifier {

    private final List<CheckResult> results = new ArrayList<>();

    public void add(CheckResult result) {
        results.add(result);
    }

    public List<CheckResult> results() {
        return List.copyOf(results);
    }

    public long specPassed() {
        return results.stream().filter(r -> r.kind() == CheckResult.Kind.SPEC_CHECK && r.passed()).count();
    }

    public long specTotal() {
        return results.stream().filter(r -> r.kind() == CheckResult.Kind.SPEC_CHECK).count();
    }

    public long modelPassed() {
        return results.stream().filter(r -> r.kind() == CheckResult.Kind.MODEL_CHECK && r.passed()).count();
    }

    public long modelTotal() {
        return results.stream().filter(r -> r.kind() == CheckResult.Kind.MODEL_CHECK).count();
    }

    /** Höchste erreichte Evidenzklasse über ALLE bestandenen Prüfungen. */
    public EvidenceClass highestAchievedEvidence() {
        EvidenceClass best = EvidenceClass.OPEN;
        for (CheckResult r : results) {
            if (r.passed() && rank(r.level()) > rank(best)) {
                best = r.level();
            }
        }
        return best;
    }

    private static int rank(EvidenceClass level) {
        return switch (level) {
            case OPEN -> 0;
            case HYPOTHESIS, MODEL, FICTION -> 1;
            case FACT -> 2;
        };
    }

    public List<String> report() {
        List<String> lines = new ArrayList<>();
        for (CheckResult r : results) {
            lines.add((r.passed() ? "OK   " : "FAIL ") + "[" + r.kind() + "] " + r.level()
                    + " " + r.name() + " - " + r.note());
        }
        lines.add("Implementierung: " + specPassed() + "/" + specTotal()
                + " | Modell: " + modelPassed() + "/" + modelTotal()
                + " | hoechste Evidenz: " + highestAchievedEvidence());
        return lines;
    }
}
