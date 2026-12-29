package matrixgame.learning.quest;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/** Immutable, typed facts supplied by a game-specific adapter. */
public record GameSnapshot(long turnIndex, long elapsedMillis, Map<String, Object> facts) {
    public GameSnapshot {
        if (turnIndex < 0) throw new IllegalArgumentException("turnIndex must be non-negative");
        if (elapsedMillis < 0) throw new IllegalArgumentException("elapsedMillis must be non-negative");
        Objects.requireNonNull(facts, "facts");
        Map<String, Object> copy = new HashMap<>();
        facts.forEach((key, value) -> {
            if (key == null || key.isBlank()) throw new IllegalArgumentException("Fact keys must not be blank");
            validateValue(value);
            copy.put(key, value);
        });
        facts = Map.copyOf(copy);
    }

    public GameSnapshot withElapsedMillis(long value) {
        return new GameSnapshot(turnIndex, value, facts);
    }

    public GameSnapshot withTurnAndElapsed(long newTurnIndex, long newElapsedMillis) {
        return new GameSnapshot(newTurnIndex, newElapsedMillis, facts);
    }

    public double number(String key) {
        Object value = facts.get(key);
        if (!(value instanceof Number number)) throw new IllegalArgumentException("Fact is not numeric: " + key);
        return number.doubleValue();
    }

    private static void validateValue(Object value) {
        if (!(value instanceof Boolean || value instanceof Number || value instanceof String)) {
            throw new IllegalArgumentException("Game facts must be Boolean, Number or String values");
        }
        if (value instanceof Number number && !Double.isFinite(number.doubleValue())) {
            throw new IllegalArgumentException("Game facts must not contain NaN or infinity");
        }
    }
}
