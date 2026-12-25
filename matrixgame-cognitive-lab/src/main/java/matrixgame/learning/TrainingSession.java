package matrixgame.learning;

/** Session metrics; correctness is rewarded, while speed is measured but not rewarded. */
public final class TrainingSession {
    private final long startedNanos = System.nanoTime();
    private int attempts, correct, points;
    public void record(boolean isCorrect) { attempts++; if (isCorrect) { correct++; points += 10; } }
    public int attempts() { return attempts; }
    public int correct() { return correct; }
    public int points() { return points; }
    public long elapsedMillis() { return (System.nanoTime() - startedNanos) / 1_000_000L; }
    public double accuracy() { return attempts == 0 ? 0.0 : (double) correct / attempts; }
}
