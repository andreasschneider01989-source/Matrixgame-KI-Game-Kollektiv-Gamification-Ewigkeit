package matrixgame.boulderdash;

import java.lang.management.ManagementFactory;
import java.util.Arrays;
import java.util.Locale;

/**
 * Fixed-seed, dependency-free benchmark for the deterministic BoulderDash model.
 *
 * Usage: java ... BoulderDashSimulationBenchmark [warmupTicks] [measuredTicks] [runs]
 * Timings are observations, not CI pass/fail thresholds.
 */
public final class BoulderDashSimulationBenchmark {
    private static final long SEED = 840001L;
    private static final MatrixgameBoulderDash.GameConfig CONFIG =
            new MatrixgameBoulderDash.GameConfig(28, 18, SEED, 0.70, 34, 13, 5, 130, false);

    private BoulderDashSimulationBenchmark() { }

    public static void main(String[] args) {
        int warmupTicks = argument(args, 0, 5_000);
        int measuredTicks = argument(args, 1, 20_000);
        int runs = argument(args, 2, 5);
        if (warmupTicks < 0 || measuredTicks < 1 || runs < 2)
            throw new IllegalArgumentException("Expected warmup >= 0, measured ticks >= 1, runs >= 2.");

        long[] nanosPerTick = new long[runs];
        long[] bytesPerTick = new long[runs];
        long expectedFingerprint = Long.MIN_VALUE;
        long expectedRebuilds = 1L + warmupTicks + measuredTicks;

        System.out.println("BoulderDash Q84.1 fixed-seed benchmark");
        System.out.printf(Locale.ROOT,
                "seed=%d width=%d height=%d warmup=%d measuredTicks=%d runs=%d%n",
                SEED, CONFIG.width, CONFIG.height, warmupTicks, measuredTicks, runs);

        for (int run = 0; run < runs; run++) {
            MatrixgameBoulderDash.GameModel model = new MatrixgameBoulderDash.GameModel(CONFIG);
            for (int i = 0; i < warmupTicks; i++) model.performWait();

            long threadId = Thread.currentThread().getId();
            long allocatedBefore = allocatedBytes(threadId);
            long start = System.nanoTime();
            for (int i = 0; i < measuredTicks; i++) model.performWait();
            long elapsed = System.nanoTime() - start;
            long allocatedAfter = allocatedBytes(threadId);

            if (model.entityRebuildCount != expectedRebuilds)
                throw new AssertionError("Unexpected entity rebuild count: "
                        + model.entityRebuildCount + " expected " + expectedRebuilds);

            long fingerprint = fingerprint(model);
            if (expectedFingerprint == Long.MIN_VALUE) expectedFingerprint = fingerprint;
            else if (fingerprint != expectedFingerprint)
                throw new AssertionError("Fixed-seed runs diverged: " + fingerprint
                        + " != " + expectedFingerprint);

            nanosPerTick[run] = elapsed / measuredTicks;
            bytesPerTick[run] = allocatedBefore >= 0 && allocatedAfter >= allocatedBefore
                    ? (allocatedAfter - allocatedBefore) / measuredTicks : -1;
            System.out.printf(Locale.ROOT,
                    "run=%d nsPerTick=%d allocatedBytesPerTick=%d entityRebuilds=%d fingerprint=%d%n",
                    run + 1, nanosPerTick[run], bytesPerTick[run],
                    model.entityRebuildCount, fingerprint);
        }

        System.out.printf(Locale.ROOT,
                "medianNsPerTick=%d medianAllocatedBytesPerTick=%d%n",
                median(nanosPerTick), medianAvailable(bytesPerTick));
        System.out.println("determinism=PASS entityRebuildAccounting=PASS");
    }

    private static int argument(String[] args, int index, int fallback) {
        return args.length > index ? Integer.parseInt(args[index]) : fallback;
    }

    private static long allocatedBytes(long threadId) {
        java.lang.management.ThreadMXBean bean = ManagementFactory.getThreadMXBean();
        if (bean instanceof com.sun.management.ThreadMXBean allocationBean
                && allocationBean.isThreadAllocatedMemorySupported()) {
            if (!allocationBean.isThreadAllocatedMemoryEnabled()) {
                try { allocationBean.setThreadAllocatedMemoryEnabled(true); }
                catch (SecurityException ignored) { return -1; }
            }
            return allocationBean.getThreadAllocatedBytes(threadId);
        }
        return -1;
    }

    private static long fingerprint(MatrixgameBoulderDash.GameModel model) {
        long hash = 0xcbf29ce484222325L;
        for (MatrixgameBoulderDash.Tile[] row : model.map) {
            for (MatrixgameBoulderDash.Tile tile : row) {
                hash ^= tile.ordinal();
                hash *= 0x100000001b3L;
            }
        }
        hash ^= Double.doubleToLongBits(model.player.x); hash *= 0x100000001b3L;
        hash ^= Double.doubleToLongBits(model.player.y); hash *= 0x100000001b3L;
        hash ^= model.ticks; hash *= 0x100000001b3L;
        hash ^= model.score; hash *= 0x100000001b3L;
        hash ^= model.entityRebuildCount;
        return hash;
    }

    private static long median(long[] values) {
        long[] sorted = values.clone();
        Arrays.sort(sorted);
        int middle = sorted.length / 2;
        return sorted.length % 2 == 1 ? sorted[middle]
                : sorted[middle - 1] + (sorted[middle] - sorted[middle - 1]) / 2;
    }

    private static long medianAvailable(long[] values) {
        long[] available = Arrays.stream(values).filter(value -> value >= 0).toArray();
        return available.length == 0 ? -1 : median(available);
    }
}
