package matrixgame.forecast;

import static matrixgame.forecast.ForecastLedgerCore.Missingness;
import static matrixgame.forecast.ForecastLedgerCore.ObservationEnvelope;
import static matrixgame.forecast.ForecastLedgerCore.TemporalSnapshot;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.TreeMap;

/**
 * Deterministic rolling-origin evaluator for daily aggregate series.
 * Every origin uses point-in-time training and outcome snapshots. Missing or ambiguous
 * daily values fail explicitly rather than being silently imputed.
 */
public final class RollingOriginBacktestRunner {
    public static final String LAST_WEEK = "last_week";
    public static final String ROLLING_28_DAY_MEAN = "rolling_28_day_mean";
    private static final String MODEL_VERSION = "0.1";
    private static final String TRAINING_POLICY = "available-utc-days-before-target-start";

    private RollingOriginBacktestRunner() { }

    /** One historical forecast origin. */
    public record Origin(String id, Instant dataCutoff, Instant issuedAt, Instant evaluationCutoff) {
        public Origin {
            requireText(id, "id");
            Objects.requireNonNull(dataCutoff, "dataCutoff");
            Objects.requireNonNull(issuedAt, "issuedAt");
            Objects.requireNonNull(evaluationCutoff, "evaluationCutoff");
            if (dataCutoff.isAfter(issuedAt)) {
                throw new IllegalArgumentException("dataCutoff must not be after issuedAt");
            }
        }
    }

    /** One scored baseline forecast at one origin. */
    public record Result(
            String originId, String baselineId, Instant targetStart, Instant targetEnd,
            String trainingSnapshotSha256, String outcomeSnapshotSha256,
            double pointForecast, double actualValue,
            ForecastLedgerCore.ForecastRecord forecast,
            ForecastLedgerCore.EvaluationRecord evaluation) {
        public Result {
            requireText(originId, "originId");
            requireText(baselineId, "baselineId");
            Objects.requireNonNull(targetStart, "targetStart");
            Objects.requireNonNull(targetEnd, "targetEnd");
            requireSha256(trainingSnapshotSha256, "trainingSnapshotSha256");
            requireSha256(outcomeSnapshotSha256, "outcomeSnapshotSha256");
            requireFinite(pointForecast, "pointForecast");
            requireFinite(actualValue, "actualValue");
            Objects.requireNonNull(forecast, "forecast");
            Objects.requireNonNull(evaluation, "evaluation");
            if (!forecast.baselineId().equals(baselineId)
                    || !forecast.targetStart().equals(targetStart)
                    || !forecast.targetEnd().equals(targetEnd)
                    || !forecast.datasetSnapshotSha256().equals(trainingSnapshotSha256)
                    || !evaluation.forecastId().equals(forecast.forecastId())
                    || !evaluation.outcomeSnapshotSha256().equals(outcomeSnapshotSha256)) {
                throw new IllegalArgumentException("Result fields do not match their forecast/evaluation records");
            }
        }
    }

    /** Immutable output ordered by origin time and baseline identifier. */
    public record Report(int horizonDays, List<Result> results,
            Map<String, ForecastLedgerCore.ScoreSummary> scores) {
        public Report {
            if (horizonDays < 1) throw new IllegalArgumentException("horizonDays must be >= 1");
            results = List.copyOf(new ArrayList<>(Objects.requireNonNull(results, "results")));
            TreeMap<String, ForecastLedgerCore.ScoreSummary> copy =
                    new TreeMap<>(Objects.requireNonNull(scores, "scores"));
            if (copy.isEmpty()) throw new IllegalArgumentException("scores must not be empty");
            scores = Collections.unmodifiableMap(copy);
        }
    }

    /**
     * Run both baselines at each chronological origin.
     * naiveScale is optional; supply it only when one common MASE denominator is justified.
     */
    public static Report run(List<ObservationEnvelope> observations, List<Origin> origins,
            int horizonDays, Double naiveScale, String codeVersion) {
        Objects.requireNonNull(observations, "observations");
        Objects.requireNonNull(origins, "origins");
        requireText(codeVersion, "codeVersion");
        if (horizonDays < 1) throw new IllegalArgumentException("horizonDays must be >= 1");
        if (origins.isEmpty()) throw new IllegalArgumentException("origins must not be empty");
        if (naiveScale != null && (!Double.isFinite(naiveScale) || naiveScale <= 0.0)) {
            throw new IllegalArgumentException("naiveScale must be finite and > 0 when supplied");
        }

        List<Origin> ordered = new ArrayList<>(origins);
        ordered.sort(Comparator.comparing(Origin::issuedAt).thenComparing(Origin::id));
        Set<String> ids = new HashSet<>();
        for (Origin origin : ordered) {
            Objects.requireNonNull(origin, "origin");
            if (!ids.add(origin.id())) throw new IllegalArgumentException("Duplicate origin ID: " + origin.id());
        }

        List<Result> results = new ArrayList<>();
        Map<String, List<ForecastLedgerCore.ScoredPair>> scored = new TreeMap<>();
        scored.put(LAST_WEEK, new ArrayList<>());
        scored.put(ROLLING_28_DAY_MEAN, new ArrayList<>());

        for (Origin origin : ordered) {
            Instant targetStart = nextUtcMidnight(origin.issuedAt());
            Instant targetEnd = targetStart.plusSeconds(horizonDays * 86_400L);
            if (origin.evaluationCutoff().isBefore(targetEnd)) {
                throw new IllegalArgumentException("Evaluation cutoff precedes target end for origin " + origin.id());
            }

            TemporalSnapshot available =
                    ForecastLedgerCore.snapshotAt(origin.dataCutoff(), observations);
            List<ObservationEnvelope> historical = available.observations().stream()
                    .filter(item -> item.eventTime().isBefore(targetStart)).toList();
            TemporalSnapshot training =
                    ForecastLedgerCore.snapshotAt(origin.dataCutoff(), historical);
            String unit = requireSingleObservedUnit(training.observations(), origin.id());

            TemporalSnapshot outcomes =
                    ForecastLedgerCore.snapshotAt(origin.evaluationCutoff(), observations);
            double actual = aggregateDailyOutcome(outcomes, targetStart, targetEnd, horizonDays, unit, origin.id());

            issueBaseline(results, scored, origin, targetStart, targetEnd, horizonDays, training, outcomes,
                    actual, LAST_WEEK,
                    ForecastLedgerCore.lastWeekBaseline(training, targetStart, horizonDays), codeVersion);
            issueBaseline(results, scored, origin, targetStart, targetEnd, horizonDays, training, outcomes,
                    actual, ROLLING_28_DAY_MEAN,
                    ForecastLedgerCore.rollingFourWeekMeanBaseline(training, targetStart, horizonDays), codeVersion);
        }

        Map<String, ForecastLedgerCore.ScoreSummary> summaries = new TreeMap<>();
        for (Map.Entry<String, List<ForecastLedgerCore.ScoredPair>> entry : scored.entrySet()) {
            summaries.put(entry.getKey(), ForecastLedgerCore.summarize(entry.getValue(), naiveScale));
        }
        return new Report(horizonDays, results, summaries);
    }

    private static void issueBaseline(List<Result> results,
            Map<String, List<ForecastLedgerCore.ScoredPair>> scored,
            Origin origin, Instant start, Instant end, int horizonDays,
            TemporalSnapshot training, TemporalSnapshot outcomes, double actual,
            String baselineId, double pointForecast, String codeVersion) {
        Map<String, String> parameters = Map.of(
                "horizonDays", Integer.toString(horizonDays),
                "originId", origin.id(),
                "trainingPolicy", TRAINING_POLICY);
        ForecastLedgerCore.RunManifest manifest = ForecastLedgerCore.createRunManifest(
                "matrixgame.baseline." + baselineId, MODEL_VERSION, codeVersion,
                training.sha256(), 0L, parameters, origin.issuedAt());
        String targetId = "daily-series:" + origin.id() + ":" + start + ":" + horizonDays;
        ForecastLedgerCore.ForecastRecord forecast = ForecastLedgerCore.issueForecast(
                targetId, origin.issuedAt(), start, end, baselineId, pointForecast,
                null, null, manifest, training);
        ForecastLedgerCore.EvaluationRecord evaluation = ForecastLedgerCore.evaluate(
                forecast, origin.evaluationCutoff(), actual, outcomes.sha256());
        results.add(new Result(origin.id(), baselineId, start, end, training.sha256(), outcomes.sha256(),
                pointForecast, actual, forecast, evaluation));
        scored.get(baselineId).add(new ForecastLedgerCore.ScoredPair(pointForecast, actual));
    }

    private static double aggregateDailyOutcome(TemporalSnapshot outcomes, Instant start, Instant end,
            int horizonDays, String expectedUnit, String originId) {
        Map<LocalDate, Double> daily = new HashMap<>();
        for (ObservationEnvelope item : outcomes.observations()) {
            if (item.eventTime().isBefore(start) || !item.eventTime().isBefore(end)) continue;
            if (item.missingness() != Missingness.OBSERVED) continue;
            LocalDate day = item.eventTime().atZone(ZoneOffset.UTC).toLocalDate();
            if (!item.eventTime().equals(day.atStartOfDay().toInstant(ZoneOffset.UTC))) {
                throw new IllegalArgumentException("Expected UTC-midnight outcome for origin " + originId
                        + ", observation " + item.id());
            }
            if (!expectedUnit.equals(item.unit())) {
                throw new IllegalArgumentException("Outcome unit differs from training unit for origin " + originId);
            }
            if (daily.putIfAbsent(day, item.value()) != null) {
                throw new IllegalArgumentException("Multiple observed outcomes for " + day + " at origin " + originId);
            }
        }
        double total = 0.0;
        LocalDate first = start.atZone(ZoneOffset.UTC).toLocalDate();
        for (int day = 0; day < horizonDays; day++) {
            LocalDate date = first.plusDays(day);
            Double value = daily.get(date);
            if (value == null) {
                throw new IllegalArgumentException("Missing complete outcome for " + date + " at origin " + originId);
            }
            total += value;
        }
        return total;
    }

    private static String requireSingleObservedUnit(List<ObservationEnvelope> observations, String originId) {
        String unit = null;
        for (ObservationEnvelope item : observations) {
            if (item.missingness() != Missingness.OBSERVED) continue;
            if (unit == null) unit = item.unit();
            else if (!unit.equals(item.unit())) {
                throw new IllegalArgumentException("Mixed observed units in training data for origin " + originId);
            }
        }
        if (unit == null) throw new IllegalArgumentException("No observed training data for origin " + originId);
        return unit;
    }

    private static Instant nextUtcMidnight(Instant instant) {
        return instant.atZone(ZoneOffset.UTC).toLocalDate().plusDays(1)
                .atStartOfDay().toInstant(ZoneOffset.UTC);
    }

    private static void requireText(String value, String name) {
        if (value == null || value.isBlank()) throw new IllegalArgumentException(name + " must not be blank");
    }

    private static void requireFinite(double value, String name) {
        if (!Double.isFinite(value)) throw new IllegalArgumentException(name + " must be finite");
    }

    private static void requireSha256(String value, String name) {
        if (value == null || !value.matches("[0-9a-f]{64}")) {
            throw new IllegalArgumentException(name + " must be a lowercase SHA-256 hex string");
        }
    }
}
