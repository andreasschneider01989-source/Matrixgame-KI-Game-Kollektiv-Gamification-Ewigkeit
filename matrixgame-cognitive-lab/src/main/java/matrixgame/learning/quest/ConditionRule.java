package matrixgame.learning.quest;

import java.util.Objects;

/** Weighted scoring rule. A rule fires on a rising edge or an increase of a named counter. */
public record ConditionRule(
        String id,
        String description,
        Condition condition,
        TriggerMode triggerMode,
        String counterFactKey,
        int pointsPerTrigger,
        int maxTriggers,
        Severity severity,
        boolean fundamental) {

    public enum TriggerMode { RISING_EDGE, COUNT_INCREASE }
    public enum Severity { INFO, MINOR, MAJOR, CRITICAL }

    public ConditionRule {
        if (id == null || id.isBlank()) throw new IllegalArgumentException("Rule id must not be blank");
        if (description == null || description.isBlank()) throw new IllegalArgumentException("Description must not be blank");
        Objects.requireNonNull(condition, "condition");
        Objects.requireNonNull(triggerMode, "triggerMode");
        Objects.requireNonNull(severity, "severity");
        if (pointsPerTrigger == 0) throw new IllegalArgumentException("A rule must award or subtract non-zero points");
        if (maxTriggers < 1) throw new IllegalArgumentException("maxTriggers must be positive");
        if (triggerMode == TriggerMode.COUNT_INCREASE && (counterFactKey == null || counterFactKey.isBlank())) {
            throw new IllegalArgumentException("COUNT_INCREASE requires counterFactKey");
        }
        if (triggerMode == TriggerMode.RISING_EDGE && counterFactKey != null) {
            throw new IllegalArgumentException("RISING_EDGE must not specify counterFactKey");
        }
    }

    public static ConditionRule edge(String id, String description, Condition condition,
                                     int points, int maxTriggers, Severity severity, boolean fundamental) {
        return new ConditionRule(id, description, condition, TriggerMode.RISING_EDGE, null,
                points, maxTriggers, severity, fundamental);
    }

    public static ConditionRule countIncrease(String id, String description, Condition condition,
                                              String counterFactKey, int points, int maxTriggers,
                                              Severity severity, boolean fundamental) {
        return new ConditionRule(id, description, condition, TriggerMode.COUNT_INCREASE,
                counterFactKey, points, maxTriggers, severity, fundamental);
    }
}
