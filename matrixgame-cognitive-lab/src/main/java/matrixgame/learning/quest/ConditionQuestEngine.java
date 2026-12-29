package matrixgame.learning.quest;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/**
 * Generic deterministic score engine. Game adapters provide facts; this class knows no Sudoku,
 * physics, economy or combat rules. Undo restores the previous score ledger exactly.
 */
public final class ConditionQuestEngine {
    public record ScoreEvent(long turnIndex, String ruleId, String description, int triggerCount,
                             int pointsDelta, ConditionRule.Severity severity, boolean fundamental) { }
    public record StepResult(int score, List<ScoreEvent> newEvents, int totalEvents) {
        public StepResult { newEvents = List.copyOf(newEvents); }
    }
    private record Frame(GameSnapshot snapshot, int score, Map<String, Integer> activations,
                         Map<String, Boolean> conditionTruth, List<ScoreEvent> ledger) {
        private Frame {
            activations = Map.copyOf(activations);
            conditionTruth = Map.copyOf(conditionTruth);
            ledger = List.copyOf(ledger);
        }
    }

    private final List<ConditionRule> rules;
    private final List<Frame> history = new ArrayList<>();

    public ConditionQuestEngine(List<ConditionRule> rules, GameSnapshot initialSnapshot) {
        Objects.requireNonNull(rules, "rules");
        Objects.requireNonNull(initialSnapshot, "initialSnapshot");
        Set<String> ids = new HashSet<>();
        for (ConditionRule rule : rules) {
            if (!ids.add(rule.id())) throw new IllegalArgumentException("Duplicate rule id: " + rule.id());
        }
        this.rules = List.copyOf(rules);
        Map<String, Boolean> truth = evaluateAll(initialSnapshot);
        history.add(new Frame(initialSnapshot, 0, Map.of(), truth, List.of()));
    }

    public StepResult apply(GameSnapshot nextSnapshot) {
        Objects.requireNonNull(nextSnapshot, "nextSnapshot");
        Frame previous = current();
        if (nextSnapshot.turnIndex() <= previous.snapshot().turnIndex()) {
            throw new IllegalArgumentException("turnIndex must increase for each accepted action");
        }
        if (nextSnapshot.elapsedMillis() < previous.snapshot().elapsedMillis()) {
            throw new IllegalArgumentException("elapsed time must not move backwards");
        }
        Map<String, Boolean> nextTruth = evaluateAll(nextSnapshot);
        Map<String, Integer> activations = new HashMap<>(previous.activations());
        List<ScoreEvent> ledger = new ArrayList<>(previous.ledger());
        List<ScoreEvent> newEvents = new ArrayList<>();
        int score = previous.score();

        for (ConditionRule rule : rules) {
            int priorActivations = activations.getOrDefault(rule.id(), 0);
            int remaining = Math.max(0, rule.maxTriggers() - priorActivations);
            if (remaining == 0 || !nextTruth.get(rule.id())) continue;
            int triggers = 0;
            if (rule.triggerMode() == ConditionRule.TriggerMode.RISING_EDGE) {
                boolean wasTrue = previous.conditionTruth().getOrDefault(rule.id(), false);
                if (!wasTrue) triggers = 1;
            } else {
                double before = numericCounter(previous.snapshot(), rule.counterFactKey());
                double after = numericCounter(nextSnapshot, rule.counterFactKey());
                double increase = after - before;
                if (increase > 0.0) {
                    long rounded = Math.round(increase);
                    if (Math.abs(increase - rounded) > 1.0e-9) {
                        throw new IllegalArgumentException("COUNT_INCREASE counter must change by whole numbers: " + rule.counterFactKey());
                    }
                    triggers = (int) Math.min((long) remaining, rounded);
                }
            }
            triggers = Math.min(triggers, remaining);
            if (triggers == 0) continue;
            int pointsDelta = Math.multiplyExact(rule.pointsPerTrigger(), triggers);
            score = Math.addExact(score, pointsDelta);
            activations.put(rule.id(), priorActivations + triggers);
            ScoreEvent event = new ScoreEvent(nextSnapshot.turnIndex(), rule.id(), rule.description(),
                    triggers, pointsDelta, rule.severity(), rule.fundamental());
            ledger.add(event);
            newEvents.add(event);
        }

        history.add(new Frame(nextSnapshot, score, activations, nextTruth, ledger));
        return new StepResult(score, newEvents, ledger.size());
    }

    /** Update elapsed time without changing the game state or causing score events. */
    public void advanceTime(long elapsedMillis) {
        if (elapsedMillis < current().snapshot().elapsedMillis()) {
            throw new IllegalArgumentException("elapsed time must be monotonic");
        }
        Frame frame = current();
        GameSnapshot updated = frame.snapshot().withElapsedMillis(elapsedMillis);
        history.set(history.size() - 1, new Frame(updated, frame.score(), frame.activations(),
                frame.conditionTruth(), frame.ledger()));
    }

    /** Undo the last action. The clock stays at its current elapsed time. */
    public boolean undoLast() {
        if (history.size() <= 1) return false;
        long latestElapsed = current().snapshot().elapsedMillis();
        history.remove(history.size() - 1);
        Frame restored = current();
        GameSnapshot timedSnapshot = restored.snapshot().withElapsedMillis(latestElapsed);
        history.set(history.size() - 1, new Frame(timedSnapshot, restored.score(), restored.activations(),
                restored.conditionTruth(), restored.ledger()));
        return true;
    }

    public int score() { return current().score(); }
    public GameSnapshot currentSnapshot() { return current().snapshot(); }
    public List<ScoreEvent> ledger() { return current().ledger(); }
    public Map<String, Integer> activationCounts() { return current().activations(); }
    public List<ConditionRule> rules() { return rules; }
    public int actionCount() { return history.size() - 1; }

    private Frame current() { return history.get(history.size() - 1); }

    private Map<String, Boolean> evaluateAll(GameSnapshot snapshot) {
        Map<String, Boolean> result = new HashMap<>();
        for (ConditionRule rule : rules) result.put(rule.id(), rule.condition().matches(snapshot));
        return Map.copyOf(result);
    }

    private static double numericCounter(GameSnapshot snapshot, String key) {
        Object value = snapshot.facts().get(key);
        if (value == null) return 0.0;
        if (!(value instanceof Number number)) throw new IllegalArgumentException("Counter fact is not numeric: " + key);
        double count = number.doubleValue();
        if (count < 0.0 || Math.abs(count - Math.rint(count)) > 1.0e-9) {
            throw new IllegalArgumentException("Counter fact must be a non-negative integer: " + key);
        }
        return count;
    }
}
