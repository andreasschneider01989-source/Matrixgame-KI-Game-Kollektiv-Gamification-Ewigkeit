package matrixgame.forecast;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import matrixgame.forecast.ForecastLedgerCore.EvaluationRecord;
import matrixgame.forecast.ForecastLedgerCore.ForecastRecord;
import matrixgame.forecast.ForecastLedgerCore.Missingness;
import matrixgame.forecast.ForecastLedgerCore.ObservationEnvelope;
import matrixgame.forecast.ForecastLedgerCore.RunManifest;
import matrixgame.forecast.ForecastLedgerCore.ScoredPair;
import matrixgame.forecast.ForecastLedgerCore.ScoreSummary;
import matrixgame.forecast.ForecastLedgerCore.TemporalSnapshot;

/** Dependency-free deterministic test harness for Java 17+. */
public final class ForecastLedgerSelfTest {
    private static int assertions;
    private static final Instant CUTOFF = Instant.parse("2026-02-02T23:00:00Z");
    private static final Instant ISSUED = Instant.parse("2026-02-02T23:15:00Z");
    private static final Instant TARGET_START = Instant.parse("2026-02-03T00:00:00Z");
    private static final Instant TARGET_END = Instant.parse("2026-02-10T00:00:00Z");

    private ForecastLedgerSelfTest() { }

    public static void main(String[] args) {
        testTemporalAvailabilityAndCutoff();
        testSnapshotImmutabilityAndHash();
        testDuplicateAndInvalidObservations();
        testBaselines();
        testDeterministicManifestAndForecast();
        testForecastValidationAndFreeze();
        testEvaluationGateAndMetrics();
        System.out.println(assertions + " assertions passed across 7 test groups.");
    }

    private static void testTemporalAvailabilityAndCutoff() {
        List<ObservationEnvelope> input = history();
        ObservationEnvelope lateProvider = observation("late-provider", "2026-01-20T00:00:00Z",
                "2026-02-03T05:00:00Z", "2026-02-03T05:10:00Z", 999.0, Missingness.OBSERVED);
        ObservationEnvelope lateIngest = observation("late-ingest", "2026-01-21T00:00:00Z",
                "2026-02-02T20:00:00Z", "2026-02-03T04:00:00Z", 888.0, Missingness.OBSERVED);
        ObservationEnvelope atCutoff = observation("at-cutoff", "2026-02-02T00:00:00Z",
                "2026-02-02T23:00:00Z", "2026-02-02T23:00:00Z", 7.0, Missingness.OBSERVED);
        input.add(lateProvider);
        input.add(lateIngest);
        input.add(atCutoff);
        TemporalSnapshot snapshot = ForecastLedgerCore.snapshotAt(CUTOFF, input);
        check(hasId(snapshot, "at-cutoff"), "record available exactly at cutoff is included");
        check(!hasId(snapshot, "late-provider"), "provider-late record is excluded even when event time is old");
        check(!hasId(snapshot, "late-ingest"), "locally late ingestion is excluded even when provider time is early");
        check(snapshot.observations().stream().allMatch(o -> !o.usableAt().isAfter(CUTOFF)),
                "every snapshot item was usable at cutoff");
    }

    private static void testSnapshotImmutabilityAndHash() {
        List<ObservationEnvelope> input = history();
        TemporalSnapshot first = ForecastLedgerCore.snapshotAt(CUTOFF, input);
        String originalHash = first.sha256();
        input.clear();
        check(first.observations().size() == 29, "snapshot owns an immutable copy of input list");
        expectUnsupported(() -> first.observations().clear(), "snapshot observations cannot be mutated");
        TemporalSnapshot second = ForecastLedgerCore.snapshotAt(CUTOFF, history());
        check(originalHash.equals(second.sha256()), "identical ordered source data produces stable snapshot hash");
        check(originalHash.matches("[0-9a-f]{64}"), "snapshot hash is SHA-256");
        expectIllegal(() -> new TemporalSnapshot(CUTOFF, first.observations(), ForecastLedgerCore.hash("forged")),
                "snapshot constructor rejects a hash not matching its observations");
    }

    private static void testDuplicateAndInvalidObservations() {
        List<ObservationEnvelope> duplicate = history();
        duplicate.add(duplicate.get(0));
        expectIllegal(() -> ForecastLedgerCore.snapshotAt(CUTOFF, duplicate), "duplicate observation IDs are rejected");
        expectIllegal(() -> new ObservationEnvelope("bad", "d", "s", CUTOFF, null, CUTOFF, CUTOFF,
                null, "count", Missingness.OBSERVED, "0"), "observed null value is rejected");
        expectIllegal(() -> new ObservationEnvelope("bad2", "d", "s", CUTOFF, null, CUTOFF, CUTOFF,
                2.0, "count", Missingness.MISSING, "0"), "missing value cannot carry a numeric value");
    }

    private static void testBaselines() {
        TemporalSnapshot snapshot = ForecastLedgerCore.snapshotAt(CUTOFF, history());
        double lastWeek = ForecastLedgerCore.lastWeekBaseline(snapshot, TARGET_START, 7);
        double rolling = ForecastLedgerCore.rollingFourWeekMeanBaseline(snapshot, TARGET_START, 7);
        check(close(lastWeek, 182.0), "last-week baseline sums the seven matching prior days");
        check(close(rolling, 7.0 * 15.5), "rolling four-week baseline scales the 28-day mean to seven days");
        check(ForecastLedgerCore.lastWeekBaseline(snapshot, TARGET_START, 7) == lastWeek,
                "baseline calculation is deterministic");
    }

    private static void testDeterministicManifestAndForecast() {
        TemporalSnapshot snapshot = ForecastLedgerCore.snapshotAt(CUTOFF, history());
        Map<String, String> firstParams = new HashMap<>();
        firstParams.put("horizonDays", "7");
        firstParams.put("timezone", "UTC");
        Map<String, String> secondParams = new HashMap<>();
        secondParams.put("timezone", "UTC");
        secondParams.put("horizonDays", "7");
        RunManifest first = ForecastLedgerCore.createRunManifest("baseline.last-week", "0.1", "abc123",
                snapshot.sha256(), 42L, firstParams, ISSUED);
        RunManifest second = ForecastLedgerCore.createRunManifest("baseline.last-week", "0.1", "abc123",
                snapshot.sha256(), 42L, secondParams, ISSUED);
        check(first.runId().equals(second.runId()), "parameter insertion order does not change run identity");
        RunManifest differentSeed = ForecastLedgerCore.createRunManifest("baseline.last-week", "0.1", "abc123",
                snapshot.sha256(), 43L, firstParams, ISSUED);
        check(!first.runId().equals(differentSeed.runId()), "different seed changes run identity");
        double point = ForecastLedgerCore.lastWeekBaseline(snapshot, TARGET_START, 7);
        ForecastRecord forecast = ForecastLedgerCore.issueForecast("gdelt.synthetic.next7d", ISSUED,
                TARGET_START, TARGET_END, "last_week", point, point - 10.0, point + 10.0, first, snapshot);
        check(forecast.datasetSnapshotSha256().equals(snapshot.sha256()), "forecast is bound to the exact data snapshot");
        check(forecast.forecastId().equals(ForecastLedgerCore.issueForecast("gdelt.synthetic.next7d", ISSUED,
                TARGET_START, TARGET_END, "last_week", point, point - 10.0, point + 10.0, second, snapshot).forecastId()),
                "same manifest and forecast inputs produce same forecast ID");
    }

    private static void testForecastValidationAndFreeze() {
        TemporalSnapshot snapshot = ForecastLedgerCore.snapshotAt(CUTOFF, history());
        RunManifest manifest = ForecastLedgerCore.createRunManifest("baseline", "0.1", "abc123",
                snapshot.sha256(), 7L, Map.of("horizon", "7"), ISSUED);
        expectIllegal(() -> ForecastLedgerCore.issueForecast("x", CUTOFF.minusSeconds(1), TARGET_START,
                TARGET_END, "baseline", 10, null, null, manifest, snapshot), "forecast cannot be issued before data cutoff");
        expectIllegal(() -> ForecastLedgerCore.issueForecast("x", ISSUED, TARGET_START, TARGET_END,
                "baseline", 10, 12.0, 8.0, manifest, snapshot), "inverted prediction interval is rejected");
        expectIllegal(() -> ForecastLedgerCore.issueForecast("x", ISSUED, ISSUED, TARGET_END,
                "baseline", 10, null, null, manifest, snapshot), "target cannot begin before forecast issue");
        ForecastRecord forecast = ForecastLedgerCore.issueForecast("x", ISSUED, TARGET_START, TARGET_END,
                "baseline", 100.0, 80.0, 120.0, manifest, snapshot);
        check(forecast.pointForecast() == 100.0, "forecast record retains its issued value");
        expectUnsupported(() -> forecast.runManifest().parameters().put("horizon", "99"),
                "manifest parameters cannot be mutated after issue");
    }

    private static void testEvaluationGateAndMetrics() {
        TemporalSnapshot snapshot = ForecastLedgerCore.snapshotAt(CUTOFF, history());
        RunManifest manifest = ForecastLedgerCore.createRunManifest("baseline", "0.1", "abc123",
                snapshot.sha256(), 11L, Map.of("horizon", "7"), ISSUED);
        ForecastRecord forecast = ForecastLedgerCore.issueForecast("target", ISSUED, TARGET_START, TARGET_END,
                "last_week", 100.0, 90.0, 110.0, manifest, snapshot);
        expectIllegal(() -> ForecastLedgerCore.evaluate(forecast, TARGET_END.minusSeconds(1), 105.0,
                ForecastLedgerCore.hash("outcome")), "evaluation before target window close is rejected");
        EvaluationRecord evaluation = ForecastLedgerCore.evaluate(forecast, TARGET_END, 105.0,
                ForecastLedgerCore.hash("outcome-snapshot-v1"));
        check(close(evaluation.absoluteError(), 5.0), "absolute error is correct");
        check(close(evaluation.squaredError(), 25.0), "squared error is correct");
        check(Boolean.TRUE.equals(evaluation.insidePredictionInterval()), "interval coverage flag is correct");
        expectIllegal(() -> new EvaluationRecord(ForecastLedgerCore.hash("bad-evaluation"), forecast.forecastId(),
                TARGET_END, 105.0, 100.0, 999.0, 999.0, true, ForecastLedgerCore.hash("outcome")),
                "evaluation constructor rejects inconsistent error metrics");
        ScoreSummary scores = ForecastLedgerCore.summarize(List.of(
                new ScoredPair(10, 8), new ScoredPair(10, 12), new ScoredPair(10, 10)), 2.0);
        check(close(scores.mae(), 4.0 / 3.0), "MAE is correct");
        check(close(scores.rmse(), Math.sqrt(8.0 / 3.0)), "RMSE is correct");
        check(close(scores.mase(), 2.0 / 3.0), "MASE uses explicit naive scale");
        expectIllegal(() -> ForecastLedgerCore.summarize(List.of(), null), "empty score sample is rejected");
    }

    private static List<ObservationEnvelope> history() {
        List<ObservationEnvelope> values = new ArrayList<>();
        Instant firstDay = Instant.parse("2026-01-05T00:00:00Z");
        for (int day = 0; day < 29; day++) {
            Instant eventTime = firstDay.plus(day, ChronoUnit.DAYS);
            Instant available = eventTime.plus(1, ChronoUnit.HOURS);
            values.add(new ObservationEnvelope("daily-" + day, "synthetic-counts-v1", "synthetic-generator",
                    eventTime, available.minusSeconds(600), available, available.plusSeconds(60),
                    (double) (day + 1), "count", Missingness.OBSERVED, "0"));
        }
        return values;
    }

    private static ObservationEnvelope observation(String id, String eventTime, String providerAt,
            String ingestedAt, double value, Missingness missingness) {
        return new ObservationEnvelope(id, "synthetic-counts-v1", "synthetic-test",
                Instant.parse(eventTime), null, Instant.parse(providerAt), Instant.parse(ingestedAt),
                missingness == Missingness.OBSERVED ? value : null, "count", missingness, "0");
    }

    private static boolean hasId(TemporalSnapshot snapshot, String id) {
        return snapshot.observations().stream().anyMatch(value -> value.id().equals(id));
    }
    private static boolean close(double actual, double expected) { return Math.abs(actual - expected) < 1e-9; }
    private static void check(boolean condition, String message) {
        assertions++;
        if (!condition) throw new AssertionError(message);
    }
    private static void expectIllegal(Runnable action, String message) {
        assertions++;
        try { action.run(); } catch (IllegalArgumentException expected) { return; }
        throw new AssertionError(message);
    }
    private static void expectUnsupported(Runnable action, String message) {
        assertions++;
        try { action.run(); } catch (UnsupportedOperationException expected) { return; }
        throw new AssertionError(message);
    }
}
