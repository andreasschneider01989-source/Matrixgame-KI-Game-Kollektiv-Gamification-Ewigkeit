package matrixgame.forecast;

import static matrixgame.forecast.ForecastLedgerCore.Missingness;
import static matrixgame.forecast.ForecastLedgerCore.ObservationEnvelope;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

/** Deterministic contract tests for the rolling-origin backtest runner. */
public final class RollingOriginBacktestSelfTest {
    private static int assertions;
    private RollingOriginBacktestSelfTest() { }

    public static void main(String[] args) {
        testTwoOriginsAndBaselineScores();
        testLateDataDoesNotLeakIntoTraining();
        testIncompleteOutcomeFailsClosed();
        testDuplicateOriginsAndInvalidWindowsFail();
        System.out.println(assertions + " assertions passed across 4 backtest test groups.");
    }

    private static void testTwoOriginsAndBaselineScores() {
        List<ObservationEnvelope> data = syntheticSeries();
        List<RollingOriginBacktestRunner.Origin> origins = List.of(
                origin("origin-1", "2026-01-30T12:00:00Z", "2026-02-02T00:00:00Z"),
                origin("origin-2", "2026-02-01T12:00:00Z", "2026-02-04T00:00:00Z"));
        RollingOriginBacktestRunner.Report report = RollingOriginBacktestRunner.run(
                data, origins, 2, null, "synthetic-test-code-v1");
        check(report.results().size() == 4, "two origins produce two baseline results each");
        check(report.scores().size() == 2, "one score summary per baseline");
        check(report.scores().get(RollingOriginBacktestRunner.LAST_WEEK).sampleCount() == 2,
                "last-week summary counts both origins");
        check(report.scores().get(RollingOriginBacktestRunner.ROLLING_28_DAY_MEAN).sampleCount() == 2,
                "rolling-mean summary counts both origins");
        check(report.results().get(0).originId().equals("origin-1"), "results are chronological");
        check(report.results().get(0).baselineId().equals(RollingOriginBacktestRunner.LAST_WEEK),
                "baseline order is deterministic");
        check(report.results().get(0).targetStart().equals(Instant.parse("2026-01-31T00:00:00Z")),
                "target starts at next UTC midnight");
        check(report.results().get(0).forecast().issuedAt().equals(Instant.parse("2026-01-30T12:00:00Z")),
                "forecast keeps historical issue time");
        check(report.results().get(0).evaluation().scoredAt().equals(Instant.parse("2026-02-02T00:00:00Z")),
                "evaluation uses declared post-horizon cutoff");
    }

    private static void testLateDataDoesNotLeakIntoTraining() {
        List<ObservationEnvelope> data = syntheticSeries();
        data.add(new ObservationEnvelope("late-historical", "daily-synthetic-v1", "synthetic-source",
                Instant.parse("2026-01-02T00:00:00Z"), null,
                Instant.parse("2026-02-03T08:00:00Z"), Instant.parse("2026-02-03T08:05:00Z"),
                999_999.0, "count", Missingness.OBSERVED, "late-revision"));
        data.add(new ObservationEnvelope("future-known", "daily-synthetic-v1", "synthetic-source",
                Instant.parse("2026-02-10T00:00:00Z"), null,
                Instant.parse("2026-01-30T08:00:00Z"), Instant.parse("2026-01-30T08:05:00Z"),
                777_777.0, "count", Missingness.OBSERVED, "scheduled"));

        RollingOriginBacktestRunner.Report report = RollingOriginBacktestRunner.run(data,
                List.of(origin("origin-1", "2026-01-30T12:00:00Z", "2026-02-02T00:00:00Z")),
                2, null, "synthetic-test-code-v1");
        List<ObservationEnvelope> expected = data.stream()
                .filter(item -> !item.usableAt().isAfter(Instant.parse("2026-01-30T12:00:00Z")))
                .filter(item -> item.eventTime().isBefore(Instant.parse("2026-01-31T00:00:00Z")))
                .toList();
        String expectedHash = ForecastLedgerCore.snapshotAt(
                Instant.parse("2026-01-30T12:00:00Z"), expected).sha256();
        check(report.results().stream().allMatch(item -> item.trainingSnapshotSha256().equals(expectedHash)),
                "late records and future-dated observations are excluded from training");
        check(report.results().stream().noneMatch(item -> item.trainingSnapshotSha256()
                .equals(ForecastLedgerCore.snapshotAt(Instant.parse("2026-01-30T12:00:00Z"), data).sha256())),
                "training snapshot differs from the unfiltered as-of snapshot");
    }

    private static void testIncompleteOutcomeFailsClosed() {
        List<ObservationEnvelope> data = syntheticSeries();
        data.removeIf(item -> item.id().equals("daily-2026-02-01"));
        expectIllegal(() -> RollingOriginBacktestRunner.run(data,
                List.of(origin("origin-1", "2026-01-30T12:00:00Z", "2026-02-02T00:00:00Z")),
                2, null, "synthetic-test-code-v1"), "missing target day is rejected, not imputed");
    }

    private static void testDuplicateOriginsAndInvalidWindowsFail() {
        List<ObservationEnvelope> data = syntheticSeries();
        RollingOriginBacktestRunner.Origin first =
                origin("same-id", "2026-01-30T12:00:00Z", "2026-02-02T00:00:00Z");
        RollingOriginBacktestRunner.Origin second =
                origin("same-id", "2026-02-01T12:00:00Z", "2026-02-04T00:00:00Z");
        expectIllegal(() -> RollingOriginBacktestRunner.run(data, List.of(first, second),
                2, null, "synthetic-test-code-v1"), "duplicate origin IDs are rejected");
        expectIllegal(() -> RollingOriginBacktestRunner.run(data,
                List.of(origin("too-early", "2026-01-30T12:00:00Z", "2026-02-01T23:59:59Z")),
                2, null, "synthetic-test-code-v1"), "evaluation before target closure is rejected");
    }

    private static List<ObservationEnvelope> syntheticSeries() {
        List<ObservationEnvelope> values = new ArrayList<>();
        Instant firstDay = Instant.parse("2026-01-01T00:00:00Z");
        for (int day = 0; day <= 33; day++) {
            Instant eventTime = firstDay.plus(day, ChronoUnit.DAYS);
            Instant available = eventTime.plus(1, ChronoUnit.HOURS);
            String id = "daily-" + eventTime.toString().substring(0, 10);
            values.add(new ObservationEnvelope(id, "daily-synthetic-v1", "synthetic-source",
                    eventTime, available.minusSeconds(60), available, available.plusSeconds(60),
                    (double) (day + 1), "count", Missingness.OBSERVED, "0"));
        }
        return values;
    }

    private static RollingOriginBacktestRunner.Origin origin(String id, String issuedAt, String evaluationAt) {
        Instant issue = Instant.parse(issuedAt);
        return new RollingOriginBacktestRunner.Origin(id, issue, issue, Instant.parse(evaluationAt));
    }

    private static void check(boolean condition, String message) {
        assertions++;
        if (!condition) throw new AssertionError(message);
    }

    private static void expectIllegal(Runnable action, String message) {
        assertions++;
        try { action.run(); } catch (IllegalArgumentException expected) { return; }
        throw new AssertionError(message);
    }
}
