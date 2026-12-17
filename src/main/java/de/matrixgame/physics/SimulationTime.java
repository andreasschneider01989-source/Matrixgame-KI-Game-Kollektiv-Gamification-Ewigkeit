package de.matrixgame.physics;

/**
 * Split representation of elapsed simulation time.
 *
 * The integer part stores whole SI seconds; the fractional part is a
 * double-double expansion. This avoids adding a tiny timestep directly to
 * one huge absolute double timestamp.
 *
 * This is a numerical representation, not a physical claim that time is
 * discrete. Fractional resolution is still finite.
 */
public final class SimulationTime implements Comparable<SimulationTime> {
    private final long wholeSeconds;
    private final double fractionHigh;
    private final double fractionLow;

    public SimulationTime() {
        this(0L, 0.0);
    }

    public SimulationTime(long wholeSeconds, double fractionalSeconds) {
        if (!Double.isFinite(fractionalSeconds) || fractionalSeconds < 0.0 || fractionalSeconds >= 1.0) {
            throw new IllegalArgumentException("fractionalSeconds must be finite and in [0, 1)");
        }
        this.wholeSeconds = wholeSeconds;
        this.fractionHigh = fractionalSeconds;
        this.fractionLow = 0.0;
    }

    private SimulationTime(long wholeSeconds, double fractionHigh, double fractionLow) {
        this.wholeSeconds = wholeSeconds;
        this.fractionHigh = fractionHigh;
        this.fractionLow = fractionLow;
    }

    /**
     * Return a new time advanced by a positive finite duration in seconds.
     * The old value is immutable and remains unchanged.
     */
    public SimulationTime plusSeconds(double deltaSeconds) {
        if (!(deltaSeconds > 0.0) || !Double.isFinite(deltaSeconds)) {
            throw new IllegalArgumentException("deltaSeconds must be finite and > 0");
        }
        if (deltaSeconds >= 0x1.0p63) {
            throw new IllegalArgumentException("deltaSeconds exceeds the supported whole-second range");
        }

        double wholePartAsDouble = Math.floor(deltaSeconds);
        long wholePart = (long) wholePartAsDouble;
        double fractionalPart = deltaSeconds - wholePartAsDouble;

        DoubleDouble sum = add(fractionHigh, fractionLow, fractionalPart, 0.0);
        long nextWhole = Math.addExact(wholeSeconds, wholePart);

        // Compare the unevaluated high/low pair with exactly 1.0.
        DoubleDouble aboveOne = add(sum.high, sum.low, -1.0, 0.0);
        if (aboveOne.high > 0.0 || (aboveOne.high == 0.0 && aboveOne.low >= 0.0)) {
            nextWhole = Math.addExact(nextWhole, 1L);
            sum = aboveOne;
        }

        if (sum.high < 0.0 || (sum.high == 0.0 && sum.low < 0.0)) {
            throw new ArithmeticException("fractional time normalization underflow");
        }
        return new SimulationTime(nextWhole, sum.high, sum.low);
    }

    public long getWholeSeconds() {
        return wholeSeconds;
    }

    public double getFractionHigh() {
        return fractionHigh;
    }

    public double getFractionLow() {
        return fractionLow;
    }

    /**
     * Convenience conversion for display only. At large absolute times this
     * conversion necessarily rounds away some fractional detail.
     */
    public double toDoubleSeconds() {
        return (double) wholeSeconds + fractionHigh + fractionLow;
    }

    /**
     * Duration from an earlier time to this time. Best suited to nearby
     * timestamps; converting a very large duration to double loses low bits.
     */
    public double secondsSince(SimulationTime earlier) {
        if (earlier == null) throw new IllegalArgumentException("earlier time is required");
        long wholeDifference = Math.subtractExact(wholeSeconds, earlier.wholeSeconds);
        DoubleDouble fractionDifference = add(
            fractionHigh, fractionLow,
            -earlier.fractionHigh, -earlier.fractionLow
        );
        return (double) wholeDifference + fractionDifference.high + fractionDifference.low;
    }

    @Override
    public int compareTo(SimulationTime other) {
        if (other == null) throw new IllegalArgumentException("other time is required");
        int wholeComparison = Long.compare(wholeSeconds, other.wholeSeconds);
        if (wholeComparison != 0) return wholeComparison;
        DoubleDouble difference = add(
            fractionHigh, fractionLow,
            -other.fractionHigh, -other.fractionLow
        );
        if (difference.high < 0.0 || (difference.high == 0.0 && difference.low < 0.0)) return -1;
        if (difference.high > 0.0 || (difference.high == 0.0 && difference.low > 0.0)) return 1;
        return 0;
    }

    @Override
    public String toString() {
        return "SimulationTime{wholeSeconds=" + wholeSeconds
            + ", fractionHigh=" + fractionHigh
            + ", fractionLow=" + fractionLow + "}";
    }

    private static DoubleDouble add(double aHigh, double aLow, double bHigh, double bLow) {
        // Error-free TwoSum for the leading terms, followed by renormalization.
        double sum = aHigh + bHigh;
        double virtualB = sum - aHigh;
        double error = (aHigh - (sum - virtualB)) + (bHigh - virtualB);
        error += aLow + bLow;
        double high = sum + error;
        double low = error - (high - sum);
        return new DoubleDouble(high, low);
    }

    private static final class DoubleDouble {
        final double high;
        final double low;
        DoubleDouble(double high, double low) {
            this.high = high;
            this.low = low;
        }
    }
}
