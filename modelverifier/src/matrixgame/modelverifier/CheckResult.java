package matrixgame.modelverifier;

import java.util.Objects;

/**
 * Ergebnis einer Prüfung. Zwei grundverschiedene Arten:
 * SPEC_CHECK = Implementierung gegen Spezifikation (Softwaretest),
 * MODEL_CHECK = wissenschaftliche Hypothese gegen Daten/Invarianzen.
 * Kernsatz (Claude-Erkenntnis, Q95): Ein bestandener SPEC_CHECK beweist
 * NICHT das Modell. Er kann die MODEL-Evidenzklasse nie erhöhen.
 */
public record CheckResult(String name, Kind kind, boolean passed, EvidenceClass level, String note) {

    public enum Kind { SPEC_CHECK, MODEL_CHECK }

    public CheckResult {
        Objects.requireNonNull(name, "name");
        Objects.requireNonNull(kind, "kind");
        Objects.requireNonNull(level, "level");
        Objects.requireNonNull(note, "note");
        if (name.isBlank()) {
            throw new IllegalArgumentException("name must not be blank");
        }
        if (kind == Kind.SPEC_CHECK && level == EvidenceClass.FACT) {
            throw new IllegalArgumentException(
                "SPEC_CHECK darf nie FACT liefern (Claude-Regel): Tests verifizieren die Implementierung, nicht das Modell");
        }
        if (kind == Kind.MODEL_CHECK && (level == EvidenceClass.FACT || level == EvidenceClass.FICTION)) {
            throw new IllegalArgumentException(
                "MODEL_CHECK kann hoechstens MODEL sein; FACT benoetigt externe Daten, FICTION gehoert in die Spielwelt");
        }
    }

    public static CheckResult spec(String name, boolean passed, String note) {
        return new CheckResult(name, Kind.SPEC_CHECK, passed, EvidenceClass.MODEL, note);
    }

    public static CheckResult model(String name, boolean passed, String note) {
        return new CheckResult(name, Kind.MODEL_CHECK, passed, EvidenceClass.HYPOTHESIS, note);
    }

    public static CheckResult factFromExternalData(String name, boolean passed, String note) {
        return new CheckResult(name, Kind.MODEL_CHECK, passed, EvidenceClass.FACT, note);
    }
}
