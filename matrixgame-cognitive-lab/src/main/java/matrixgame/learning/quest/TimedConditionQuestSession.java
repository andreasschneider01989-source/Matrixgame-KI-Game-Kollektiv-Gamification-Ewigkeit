package matrixgame.learning.quest;

import java.util.List;
import java.util.Objects;

/** Time-boxed wrapper around the generic score engine. The clock never rewinds on Undo. */
public final class TimedConditionQuestSession {
    public enum Status { RUNNING, TIME_UP, COMPLETED }

    private final long durationMillis;
    private final ConditionQuestEngine engine;
    private long elapsedMillis;
    private Status status = Status.RUNNING;

    public TimedConditionQuestSession(List<ConditionRule> rules, GameSnapshot initial, long durationMillis) {
        if (durationMillis <= 0) throw new IllegalArgumentException("durationMillis must be positive");
        Objects.requireNonNull(initial, "initial");
        if (initial.elapsedMillis() != 0) throw new IllegalArgumentException("A new session must start at elapsed time zero");
        this.durationMillis = durationMillis;
        this.engine = new ConditionQuestEngine(rules, initial);
    }

    public void advanceClock(long newElapsedMillis) {
        if (newElapsedMillis < elapsedMillis) throw new IllegalArgumentException("Clock must be monotonic");
        elapsedMillis = Math.min(newElapsedMillis, durationMillis);
        engine.advanceTime(elapsedMillis);
        if (newElapsedMillis >= durationMillis && status == Status.RUNNING) status = Status.TIME_UP;
    }

    public boolean apply(GameSnapshot snapshot) {
        Objects.requireNonNull(snapshot, "snapshot");
        if (status != Status.RUNNING || elapsedMillis >= durationMillis) return false;
        engine.apply(snapshot.withElapsedMillis(elapsedMillis));
        return true;
    }

    public boolean undoLast() { return status == Status.RUNNING && engine.undoLast(); }
    public void complete() { if (status == Status.RUNNING) status = Status.COMPLETED; }
    public int score() { return engine.score(); }
    public long elapsedMillis() { return elapsedMillis; }
    public long remainingMillis() { return Math.max(0L, durationMillis - elapsedMillis); }
    public long durationMillis() { return durationMillis; }
    public Status status() { return status; }
    public List<ConditionQuestEngine.ScoreEvent> ledger() { return engine.ledger(); }
    public ConditionQuestEngine engine() { return engine; }
}
