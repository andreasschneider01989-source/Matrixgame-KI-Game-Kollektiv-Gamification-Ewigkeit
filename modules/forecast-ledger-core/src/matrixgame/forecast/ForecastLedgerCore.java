package matrixgame.forecast;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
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

/** Engine-neutral, dependency-free temporal forecast contracts. Java 17+. */
public final class ForecastLedgerCore {
    private ForecastLedgerCore() { }

    public enum Missingness { OBSERVED, MISSING, SUPPRESSED }

    /** Source publication time is optional; provider availability and local ingestion remain distinct. */
    public record ObservationEnvelope(
            String id, String datasetId, String sourceId, Instant eventTime, Instant sourcePublishedAt,
            Instant providerAvailableAt, Instant ingestedAt, Double value, String unit,
            Missingness missingness, String revision) {
        public ObservationEnvelope {
            requireText(id, "id");
            requireText(datasetId, "datasetId");
            requireText(sourceId, "sourceId");
            Objects.requireNonNull(eventTime, "eventTime");
            Objects.requireNonNull(providerAvailableAt, "providerAvailableAt");
            Objects.requireNonNull(ingestedAt, "ingestedAt");
            requireText(unit, "unit");
            Objects.requireNonNull(missingness, "missingness");
            revision = revision == null || revision.isBlank() ? "0" : revision.trim();
            if (missingness == Missingness.OBSERVED) {
                if (value == null || !Double.isFinite(value)) {
                    throw new IllegalArgumentException("OBSERVED values must be finite and non-null");
                }
            } else if (value != null) {
                throw new IllegalArgumentException("MISSING/SUPPRESSED observations must not carry a numeric value");
            }
        }

        /** A datum is usable only after both provider availability and local ingestion. */
        public Instant usableAt() {
            return providerAvailableAt.isAfter(ingestedAt) ? providerAvailableAt : ingestedAt;
        }
    }

    /** Immutable point-in-time view of records actually usable at the cutoff. */
    public record TemporalSnapshot(Instant cutoff, List<ObservationEnvelope> observations, String sha256) {
        public TemporalSnapshot {
            Objects.requireNonNull(cutoff, "cutoff");
            List<ObservationEnvelope> sorted = new ArrayList<>(Objects.requireNonNull(observations, "observations"));
            sorted.sort(Comparator.comparing(ObservationEnvelope::eventTime).thenComparing(ObservationEnvelope::id));
            observations = List.copyOf(sorted);
            requireSha256(sha256, "sha256");
            Set<String> ids = new HashSet<>();
            for (ObservationEnvelope observation : observations) {
                Objects.requireNonNull(observation, "observation");
                if (observation.usableAt().isAfter(cutoff)) {
                    throw new IllegalArgumentException("Snapshot contains post-cutoff observation: " + observation.id());
                }
                if (!ids.add(observation.id())) {
                    throw new IllegalArgumentException("Duplicate observation ID: " + observation.id());
                }
            }
            String expectedHash = hash(snapshotCanonical(cutoff, observations));
            if (!expectedHash.equals(sha256)) {
                throw new IllegalArgumentException("Snapshot hash does not match canonical observations");
            }
        }
    }

    /** Canonical run identity. Parameters are sorted and copied before hashing. */
    public record RunManifest(
            String runId, String modelId, String modelVersion, String codeVersion,
            String datasetSnapshotSha256, long seed, Map<String, String> parameters, Instant createdAt) {
        public RunManifest {
            requireSha256(runId, "runId");
            requireText(modelId, "modelId");
            requireText(modelVersion, "modelVersion");
            requireText(codeVersion, "codeVersion");
            requireSha256(datasetSnapshotSha256, "datasetSnapshotSha256");
            Objects.requireNonNull(parameters, "parameters");
            TreeMap<String, String> copy = new TreeMap<>();
            for (Map.Entry<String, String> entry : parameters.entrySet()) {
                requireText(entry.getKey(), "parameter key");
                requireText(entry.getValue(), "parameter value");
                copy.put(entry.getKey(), entry.getValue());
            }
            parameters = Collections.unmodifiableMap(copy);
            Objects.requireNonNull(createdAt, "createdAt");
        }
    }

    /** A forecast is immutable after issue; corrections must create a new record/version. */
    public record ForecastRecord(
            String forecastId, String targetId, Instant issuedAt, Instant dataCutoff,
            Instant targetStart, Instant targetEnd, String baselineId, double pointForecast,
            Double lowerBound, Double upperBound, RunManifest runManifest, String datasetSnapshotSha256) {
        public ForecastRecord {
            requireSha256(forecastId, "forecastId");
            requireText(targetId, "targetId");
            Objects.requireNonNull(issuedAt, "issuedAt");
            Objects.requireNonNull(dataCutoff, "dataCutoff");
            Objects.requireNonNull(targetStart, "targetStart");
            Objects.requireNonNull(targetEnd, "targetEnd");
            requireText(baselineId, "baselineId");
            requireFinite(pointForecast, "pointForecast");
            if (lowerBound != null) requireFinite(lowerBound, "lowerBound");
            if (upperBound != null) requireFinite(upperBound, "upperBound");
            if ((lowerBound == null) != (upperBound == null)) {
                throw new IllegalArgumentException("Prediction interval requires both lowerBound and upperBound");
            }
            if (lowerBound != null && lowerBound > upperBound) {
                throw new IllegalArgumentException("lowerBound must not exceed upperBound");
            }
            Objects.requireNonNull(runManifest, "runManifest");
            requireSha256(datasetSnapshotSha256, "datasetSnapshotSha256");
            if (dataCutoff.isAfter(issuedAt)) throw new IllegalArgumentException("dataCutoff must not be after issuedAt");
            if (!targetStart.isAfter(issuedAt) || !targetEnd.isAfter(targetStart)) {
                throw new IllegalArgumentException("Target window must start after issue time and end after start");
            }
            if (runManifest.createdAt().isAfter(issuedAt)) {
                throw new IllegalArgumentException("RunManifest cannot be created after the forecast is issued");
            }
            if (!datasetSnapshotSha256.equals(runManifest.datasetSnapshotSha256())) {
                throw new IllegalArgumentException("Forecast and RunManifest dataset hashes differ");
            }
        }
    }

    /** Scores a forecast only after the outcome window has closed. */
    public record EvaluationRecord(
            String evaluationId, String forecastId, Instant scoredAt, double actualValue, double forecastValue,
            double absoluteError, double squaredError, Boolean insidePredictionInterval, String outcomeSnapshotSha256) {
        public EvaluationRecord {
            requireSha256(evaluationId, "evaluationId");
            requireSha256(forecastId, "forecastId");
            Objects.requireNonNull(scoredAt, "scoredAt");
            requireFinite(actualValue, "actualValue");
            requireFinite(forecastValue, "forecastValue");
            requireNonNegative(absoluteError, "absoluteError");
            requireNonNegative(squaredError, "squaredError");
            double expectedError = Math.abs(forecastValue - actualValue);
            if (!closeEnough(absoluteError, expectedError) || !closeEnough(squaredError, expectedError * expectedError)) {
                throw new IllegalArgumentException("Evaluation metrics do not match forecast and actual values");
            }
            requireSha256(outcomeSnapshotSha256, "outcomeSnapshotSha256");
        }
    }

    public record ScoreSummary(double mae, double rmse, Double mase, int sampleCount) {
        public ScoreSummary {
            requireNonNegative(mae, "mae");
            requireNonNegative(rmse, "rmse");
            if (mase != null) requireNonNegative(mase, "mase");
            if (sampleCount < 1) throw new IllegalArgumentException("sampleCount must be >= 1");
        }
    }

    public record ScoredPair(double forecast, double actual) {
        public ScoredPair {
            requireFinite(forecast, "forecast");
            requireFinite(actual, "actual");
        }
    }

    /** Filters by provider availability AND ingestion time, not merely by event date. */
    public static TemporalSnapshot snapshotAt(Instant cutoff, List<ObservationEnvelope> allObservations) {
        Objects.requireNonNull(cutoff, "cutoff");
        Objects.requireNonNull(allObservations, "allObservations");
        List<ObservationEnvelope> usable = new ArrayList<>();
        for (ObservationEnvelope observation : allObservations) {
            Objects.requireNonNull(observation, "observation");
            if (!observation.usableAt().isAfter(cutoff)) usable.add(observation);
        }
        usable.sort(Comparator.comparing(ObservationEnvelope::eventTime).thenComparing(ObservationEnvelope::id));
        Set<String> ids = new HashSet<>();
        for (ObservationEnvelope observation : usable) {
            if (!ids.add(observation.id())) {
                throw new IllegalArgumentException("Duplicate observation ID in snapshot: " + observation.id());
            }
        }
        return new TemporalSnapshot(cutoff, usable, hash(snapshotCanonical(cutoff, usable)));
    }

    /** Deterministic manifest factory; parameter insertion order does not change run identity. */
    public static RunManifest createRunManifest(
            String modelId, String modelVersion, String codeVersion, String datasetSnapshotSha256,
            long seed, Map<String, String> parameters, Instant createdAt) {
        requireText(modelId, "modelId");
        requireText(modelVersion, "modelVersion");
        requireText(codeVersion, "codeVersion");
        requireSha256(datasetSnapshotSha256, "datasetSnapshotSha256");
        Objects.requireNonNull(parameters, "parameters");
        TreeMap<String, String> sorted = new TreeMap<>(parameters);
        StringBuilder canonical = new StringBuilder();
        append(canonical, modelId);
        append(canonical, modelVersion);
        append(canonical, codeVersion);
        append(canonical, datasetSnapshotSha256);
        append(canonical, Long.toString(seed));
        for (Map.Entry<String, String> entry : sorted.entrySet()) {
            append(canonical, entry.getKey());
            append(canonical, entry.getValue());
        }
        return new RunManifest(hash(canonical.toString()), modelId, modelVersion, codeVersion,
                datasetSnapshotSha256, seed, sorted, createdAt);
    }

    /** Deterministic forecast factory bound to one exact temporal snapshot and run manifest. */
    public static ForecastRecord issueForecast(
            String targetId, Instant issuedAt, Instant targetStart, Instant targetEnd, String baselineId,
            double pointForecast, Double lowerBound, Double upperBound, RunManifest manifest, TemporalSnapshot snapshot) {
        Objects.requireNonNull(manifest, "manifest");
        Objects.requireNonNull(snapshot, "snapshot");
        if (!manifest.datasetSnapshotSha256().equals(snapshot.sha256())) {
            throw new IllegalArgumentException("RunManifest does not refer to supplied snapshot");
        }
        String canonical = String.join("|", targetId, issuedAt.toString(), snapshot.cutoff().toString(),
                targetStart.toString(), targetEnd.toString(), baselineId, canonicalDouble(pointForecast),
                lowerBound == null ? "" : canonicalDouble(lowerBound),
                upperBound == null ? "" : canonicalDouble(upperBound), manifest.runId());
        return new ForecastRecord(hash(canonical), targetId, issuedAt, snapshot.cutoff(), targetStart,
                targetEnd, baselineId, pointForecast, lowerBound, upperBound, manifest, snapshot.sha256());
    }

    /** Last-week baseline for daily, UTC-aligned observations; sums corresponding prior-week days. */
    public static double lastWeekBaseline(TemporalSnapshot snapshot, Instant targetStart, int horizonDays) {
        if (horizonDays < 1) throw new IllegalArgumentException("horizonDays must be >= 1");
        Map<LocalDate, Double> daily = dailyObservedValues(snapshot, targetStart);
        LocalDate start = utcDate(targetStart);
        double total = 0.0;
        for (int day = 0; day < horizonDays; day++) total += requireDailyValue(daily, start.plusDays(day).minusDays(7));
        return total;
    }

    /** Mean of the last 28 complete UTC days scaled to the target horizon. */
    public static double rollingFourWeekMeanBaseline(TemporalSnapshot snapshot, Instant targetStart, int horizonDays) {
        if (horizonDays < 1) throw new IllegalArgumentException("horizonDays must be >= 1");
        Map<LocalDate, Double> daily = dailyObservedValues(snapshot, targetStart);
        LocalDate start = utcDate(targetStart);
        double total = 0.0;
        for (int day = 1; day <= 28; day++) total += requireDailyValue(daily, start.minusDays(day));
        return (total / 28.0) * horizonDays;
    }

    /** Score one aggregate forecast after the target period ends. */
    public static EvaluationRecord evaluate(
            ForecastRecord forecast, Instant scoredAt, double actualValue, String outcomeSnapshotSha256) {
        Objects.requireNonNull(forecast, "forecast");
        Objects.requireNonNull(scoredAt, "scoredAt");
        if (scoredAt.isBefore(forecast.targetEnd())) {
            throw new IllegalArgumentException("Cannot score before target window has closed");
        }
        requireFinite(actualValue, "actualValue");
        double error = Math.abs(forecast.pointForecast() - actualValue);
        Boolean inside = forecast.lowerBound() == null ? null
                : actualValue >= forecast.lowerBound() && actualValue <= forecast.upperBound();
        String id = hash(forecast.forecastId() + "|" + scoredAt + "|" + canonicalDouble(actualValue)
                + "|" + outcomeSnapshotSha256);
        return new EvaluationRecord(id, forecast.forecastId(), scoredAt, actualValue, forecast.pointForecast(),
                error, error * error, inside, outcomeSnapshotSha256);
    }

    public static ScoreSummary summarize(List<ScoredPair> pairs, Double naiveScale) {
        Objects.requireNonNull(pairs, "pairs");
        if (pairs.isEmpty()) throw new IllegalArgumentException("pairs must not be empty");
        if (naiveScale != null) requirePositive(naiveScale, "naiveScale");
        double absTotal = 0.0;
        double squareTotal = 0.0;
        for (ScoredPair pair : pairs) {
            double error = pair.forecast() - pair.actual();
            absTotal += Math.abs(error);
            squareTotal += error * error;
        }
        double mae = absTotal / pairs.size();
        double rmse = Math.sqrt(squareTotal / pairs.size());
        Double mase = naiveScale == null ? null : mae / naiveScale;
        return new ScoreSummary(mae, rmse, mase, pairs.size());
    }

    /** Stable SHA-256 of a sequence of values using length-prefix delimiters. */
    public static String hash(String value) {
        Objects.requireNonNull(value, "value");
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(value.getBytes(StandardCharsets.UTF_8));
            StringBuilder result = new StringBuilder(digest.length * 2);
            for (byte item : digest) result.append(String.format("%02x", item));
            return result.toString();
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException("SHA-256 is required by the Java runtime", exception);
        }
    }

    private static Map<LocalDate, Double> dailyObservedValues(TemporalSnapshot snapshot, Instant targetStart) {
        Objects.requireNonNull(snapshot, "snapshot");
        Objects.requireNonNull(targetStart, "targetStart");
        Map<LocalDate, Double> daily = new HashMap<>();
        String expectedUnit = null;
        for (ObservationEnvelope observation : snapshot.observations()) {
            if (observation.missingness() != Missingness.OBSERVED || !observation.eventTime().isBefore(targetStart)) continue;
            LocalDate day = utcDate(observation.eventTime());
            if (!observation.eventTime().equals(day.atStartOfDay().toInstant(ZoneOffset.UTC))) {
                throw new IllegalArgumentException("Daily baseline requires UTC-midnight eventTime: " + observation.id());
            }
            if (expectedUnit == null) expectedUnit = observation.unit();
            else if (!expectedUnit.equals(observation.unit())) throw new IllegalArgumentException("Mixed units in daily series");
            if (daily.putIfAbsent(day, observation.value()) != null) {
                throw new IllegalArgumentException("More than one observed value for UTC day " + day);
            }
        }
        return daily;
    }

    private static double requireDailyValue(Map<LocalDate, Double> values, LocalDate day) {
        Double value = values.get(day);
        if (value == null) throw new IllegalArgumentException("Missing complete daily observation for " + day);
        return value;
    }

    private static String snapshotCanonical(Instant cutoff, List<ObservationEnvelope> observations) {
        StringBuilder canonical = new StringBuilder();
        append(canonical, cutoff.toString());
        for (ObservationEnvelope observation : observations) {
            append(canonical, observation.id());
            append(canonical, observation.datasetId());
            append(canonical, observation.sourceId());
            append(canonical, observation.eventTime().toString());
            append(canonical, observation.sourcePublishedAt() == null ? "" : observation.sourcePublishedAt().toString());
            append(canonical, observation.providerAvailableAt().toString());
            append(canonical, observation.ingestedAt().toString());
            append(canonical, observation.value() == null ? "" : canonicalDouble(observation.value()));
            append(canonical, observation.unit());
            append(canonical, observation.missingness().name());
            append(canonical, observation.revision());
        }
        return canonical.toString();
    }

    private static void append(StringBuilder target, String value) {
        target.append(value.length()).append(':').append(value).append(';');
    }

    private static boolean closeEnough(double actual, double expected) {
        double tolerance = Math.max(1.0e-12, Math.abs(expected) * 1.0e-9);
        return Math.abs(actual - expected) <= tolerance;
    }

    private static String canonicalDouble(double value) {
        if (!Double.isFinite(value)) throw new IllegalArgumentException("Non-finite number cannot be hashed");
        if (value == 0.0) return "0";
        return BigDecimal.valueOf(value).stripTrailingZeros().toPlainString();
    }

    private static LocalDate utcDate(Instant instant) { return instant.atZone(ZoneOffset.UTC).toLocalDate(); }
    private static void requireText(String value, String name) {
        if (value == null || value.isBlank()) throw new IllegalArgumentException(name + " must not be blank");
    }
    private static void requireFinite(double value, String name) {
        if (!Double.isFinite(value)) throw new IllegalArgumentException(name + " must be finite");
    }
    private static void requireNonNegative(double value, String name) {
        requireFinite(value, name);
        if (value < 0.0) throw new IllegalArgumentException(name + " must be >= 0");
    }
    private static void requirePositive(double value, String name) {
        requireFinite(value, name);
        if (value <= 0.0) throw new IllegalArgumentException(name + " must be > 0");
    }
    private static void requireSha256(String value, String name) {
        requireText(value, name);
        if (!value.matches("[0-9a-f]{64}")) throw new IllegalArgumentException(name + " must be a lowercase SHA-256 hex digest");
    }
}
