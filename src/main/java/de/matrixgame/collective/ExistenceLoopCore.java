package de.matrixgame.collective;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/**
 * A small, evidence-aware decision and diagnostic core inspired by the Matrixgame
 * "Loop der Existenz". It compares proposed alternatives; it does not simulate
 * consciousness, infer a person's wishes, or execute real-world actions.
 *
 * All outcome dimensions and diagnostic signals are normalized model values in
 * [0, 1]. Physical quantities with SI units belong in their domain-specific engines.
 * Uncertainty margins are conservative model bounds, not statistical confidence
 * intervals unless an upstream model has calibrated them as such.
 *
 * Compatible with Java 11 and free of external dependencies.
 */
public final class ExistenceLoopCore {
    private ExistenceLoopCore() { }

    /** Independent objectives; none is a universal measure of human worth. */
    public enum Dimension {
        WELLBEING,
        AUTONOMY,
        RELATIONSHIPS,
        LEARNING,
        RESOURCE_RESILIENCE,
        ECOLOGICAL_REGENERATION,
        EVIDENCE_QUALITY
    }

    /** Failure indicators for the inverted, diagnostic pass. */
    public enum FailureMode {
        PREDICTION_ERROR,
        CONSTRAINT_VIOLATION,
        EVIDENCE_GAP,
        CAPACITY_BOTTLENECK,
        STAGNATION
    }

    /** Immutable normalized vector with one value for every objective dimension. */
    public static final class OutcomeVector {
        private final EnumMap<Dimension, Double> values;

        public OutcomeVector(Map<Dimension, Double> values) {
            Objects.requireNonNull(values, "values");
            this.values = new EnumMap<Dimension, Double>(Dimension.class);
            for (Dimension dimension : Dimension.values()) {
                Double value = values.get(dimension);
                if (value == null) {
                    throw new IllegalArgumentException("Missing value for " + dimension);
                }
                checkUnit(value.doubleValue(), dimension.name());
                this.values.put(dimension, value);
            }
            if (values.size() != Dimension.values().length) {
                throw new IllegalArgumentException("Unexpected outcome dimensions");
            }
        }

        public static OutcomeVector of(double wellbeing, double autonomy,
                double relationships, double learning, double resourceResilience,
                double ecologicalRegeneration, double evidenceQuality) {
            EnumMap<Dimension, Double> map = new EnumMap<Dimension, Double>(Dimension.class);
            map.put(Dimension.WELLBEING, wellbeing);
            map.put(Dimension.AUTONOMY, autonomy);
            map.put(Dimension.RELATIONSHIPS, relationships);
            map.put(Dimension.LEARNING, learning);
            map.put(Dimension.RESOURCE_RESILIENCE, resourceResilience);
            map.put(Dimension.ECOLOGICAL_REGENERATION, ecologicalRegeneration);
            map.put(Dimension.EVIDENCE_QUALITY, evidenceQuality);
            return new OutcomeVector(map);
        }

        public double get(Dimension dimension) {
            return values.get(Objects.requireNonNull(dimension, "dimension"));
        }

        public double mean() {
            double sum = 0.0;
            for (double value : values.values()) {
                sum += value;
            }
            return sum / Dimension.values().length;
        }

        /** Conservative lower bound: max(0, expected - uncertainty margin). */
        public OutcomeVector lowerBound(OutcomeVector uncertainty) {
            Objects.requireNonNull(uncertainty, "uncertainty");
            EnumMap<Dimension, Double> result = new EnumMap<Dimension, Double>(Dimension.class);
            for (Dimension dimension : Dimension.values()) {
                result.put(dimension, Math.max(0.0,
                        get(dimension) - uncertainty.get(dimension)));
            }
            return new OutcomeVector(result);
        }
    }

    /** Explicit scenario-specific weights. No default or universal weights exist. */
    public static final class ObjectiveWeights {
        private final EnumMap<Dimension, Double> values;

        public ObjectiveWeights(Map<Dimension, Double> values) {
            Objects.requireNonNull(values, "values");
            this.values = new EnumMap<Dimension, Double>(Dimension.class);
            double sum = 0.0;
            for (Dimension dimension : Dimension.values()) {
                Double weight = values.get(dimension);
                if (weight == null || !Double.isFinite(weight.doubleValue())
                        || weight.doubleValue() < 0.0) {
                    throw new IllegalArgumentException("Invalid or missing weight for " + dimension);
                }
                this.values.put(dimension, weight);
                sum += weight.doubleValue();
            }
            if (values.size() != Dimension.values().length || Math.abs(sum - 1.0) > 1.0e-9) {
                throw new IllegalArgumentException("Weights must cover all dimensions and sum to 1");
            }
        }

        public static ObjectiveWeights of(double wellbeing, double autonomy,
                double relationships, double learning, double resourceResilience,
                double ecologicalRegeneration, double evidenceQuality) {
            EnumMap<Dimension, Double> map = new EnumMap<Dimension, Double>(Dimension.class);
            map.put(Dimension.WELLBEING, wellbeing);
            map.put(Dimension.AUTONOMY, autonomy);
            map.put(Dimension.RELATIONSHIPS, relationships);
            map.put(Dimension.LEARNING, learning);
            map.put(Dimension.RESOURCE_RESILIENCE, resourceResilience);
            map.put(Dimension.ECOLOGICAL_REGENERATION, ecologicalRegeneration);
            map.put(Dimension.EVIDENCE_QUALITY, evidenceQuality);
            return new ObjectiveWeights(map);
        }

        private double weightedSum(OutcomeVector vector) {
            double sum = 0.0;
            for (Dimension dimension : Dimension.values()) {
                sum += values.get(dimension) * vector.get(dimension);
            }
            return sum;
        }
    }

    /** A proposed option, never an instruction to perform it. */
    public static final class Alternative {
        private final String id;
        private final OutcomeVector expected;
        private final OutcomeVector uncertainty;
        private final double risk;
        private final boolean consentRequired;
        private final boolean consentConfirmed;
        private final boolean irreversible;
        private final boolean humanReviewApproved;

        public Alternative(String id, OutcomeVector expected, OutcomeVector uncertainty,
                double risk, boolean consentRequired, boolean consentConfirmed,
                boolean irreversible, boolean humanReviewApproved) {
            if (id == null || id.trim().isEmpty()) {
                throw new IllegalArgumentException("Alternative id must not be blank");
            }
            this.id = id;
            this.expected = Objects.requireNonNull(expected, "expected");
            this.uncertainty = Objects.requireNonNull(uncertainty, "uncertainty");
            checkUnit(risk, "risk");
            this.risk = risk;
            this.consentRequired = consentRequired;
            this.consentConfirmed = consentConfirmed;
            this.irreversible = irreversible;
            this.humanReviewApproved = humanReviewApproved;
        }

        public String getId() { return id; }
    }

    /** Hard limits plus optional scenario-specific trade-off weights. */
    public static final class DecisionPolicy {
        private final double maximumRisk;
        private final double riskPenalty;
        private final double uncertaintyPenalty;
        private final ObjectiveWeights weights;
        private final EnumMap<Dimension, Double> minimumLowerBounds;

        public DecisionPolicy(double maximumRisk, double riskPenalty,
                double uncertaintyPenalty, ObjectiveWeights weights,
                Map<Dimension, Double> minimumLowerBounds) {
            checkUnit(maximumRisk, "maximumRisk");
            checkUnit(riskPenalty, "riskPenalty");
            checkUnit(uncertaintyPenalty, "uncertaintyPenalty");
            this.maximumRisk = maximumRisk;
            this.riskPenalty = riskPenalty;
            this.uncertaintyPenalty = uncertaintyPenalty;
            this.weights = weights;
            this.minimumLowerBounds = new EnumMap<Dimension, Double>(Dimension.class);
            if (minimumLowerBounds != null) {
                for (Map.Entry<Dimension, Double> entry : minimumLowerBounds.entrySet()) {
                    Objects.requireNonNull(entry.getKey(), "minimum dimension");
                    if (entry.getValue() == null) {
                        throw new IllegalArgumentException("Minimum lower bound must not be null");
                    }
                    checkUnit(entry.getValue().doubleValue(), "minimumLowerBound");
                    this.minimumLowerBounds.put(entry.getKey(), entry.getValue());
                }
            }
        }
    }

    public static final class AlternativeEvaluation {
        private final String id;
        private final boolean feasible;
        private final List<String> rejectionReasons;
        private final OutcomeVector conservativeOutcome;
        private final Double scenarioScore;

        private AlternativeEvaluation(String id, boolean feasible, List<String> reasons,
                OutcomeVector conservativeOutcome, Double scenarioScore) {
            this.id = id;
            this.feasible = feasible;
            this.rejectionReasons = Collections.unmodifiableList(new ArrayList<String>(reasons));
            this.conservativeOutcome = conservativeOutcome;
            this.scenarioScore = scenarioScore;
        }

        public String getId() { return id; }
        public boolean isFeasible() { return feasible; }
        public List<String> getRejectionReasons() { return rejectionReasons; }
        public OutcomeVector getConservativeOutcome() { return conservativeOutcome; }
        /** Null when the caller supplied no explicit scenario weights. */
        public Double getScenarioScore() { return scenarioScore; }
    }

    public static final class DecisionReport {
        private final List<AlternativeEvaluation> evaluations;
        private final List<String> paretoFrontierIds;
        private final String recommendedAlternativeId;
        private final String recommendationStatus;

        private DecisionReport(List<AlternativeEvaluation> evaluations,
                List<String> frontier, String recommendedId, String status) {
            this.evaluations = Collections.unmodifiableList(new ArrayList<AlternativeEvaluation>(evaluations));
            this.paretoFrontierIds = Collections.unmodifiableList(new ArrayList<String>(frontier));
            this.recommendedAlternativeId = recommendedId;
            this.recommendationStatus = status;
        }

        public List<AlternativeEvaluation> getEvaluations() { return evaluations; }
        public List<String> getParetoFrontierIds() { return paretoFrontierIds; }
        public String getRecommendedAlternativeId() { return recommendedAlternativeId; }
        public String getRecommendationStatus() { return recommendationStatus; }
    }

    /** Dimensionless diagnostic inputs. They describe model defects, not people. */
    public static final class FailureSignals {
        private final EnumMap<FailureMode, Double> values;

        public FailureSignals(double predictionError, double constraintViolation,
                double evidenceGap, double capacityBottleneck, double stagnation) {
            values = new EnumMap<FailureMode, Double>(FailureMode.class);
            values.put(FailureMode.PREDICTION_ERROR, checked(predictionError, "predictionError"));
            values.put(FailureMode.CONSTRAINT_VIOLATION, checked(constraintViolation, "constraintViolation"));
            values.put(FailureMode.EVIDENCE_GAP, checked(evidenceGap, "evidenceGap"));
            values.put(FailureMode.CAPACITY_BOTTLENECK, checked(capacityBottleneck, "capacityBottleneck"));
            values.put(FailureMode.STAGNATION, checked(stagnation, "stagnation"));
        }

        private static Double checked(double value, String name) {
            checkUnit(value, name);
            return value;
        }
    }

    public static final class FailureFinding {
        private final FailureMode mode;
        private final double severity;
        private final String suggestedQuest;

        private FailureFinding(FailureMode mode, double severity) {
            this.mode = mode;
            this.severity = severity;
            this.suggestedQuest = "RESOLVE_" + mode.name();
        }

        public FailureMode getMode() { return mode; }
        public double getSeverity() { return severity; }
        public String getSuggestedQuest() { return suggestedQuest; }
    }

    public static final class CycleReport {
        private final long tick;
        private final double deltaTimeSeconds;
        private final DecisionReport decision;
        private final List<FailureFinding> findings;

        private CycleReport(long tick, double deltaTimeSeconds,
                DecisionReport decision, List<FailureFinding> findings) {
            this.tick = tick;
            this.deltaTimeSeconds = deltaTimeSeconds;
            this.decision = decision;
            this.findings = Collections.unmodifiableList(new ArrayList<FailureFinding>(findings));
        }

        public long getTick() { return tick; }
        public double getDeltaTimeSeconds() { return deltaTimeSeconds; }
        public DecisionReport getDecision() { return decision; }
        public List<FailureFinding> getFindings() { return findings; }
    }

    /**
     * Runs one analytical loop pass. The caller supplies model predictions;
     * this method does not advance physics or execute an action.
     */
    public static CycleReport evaluateCycle(long tick, double deltaTimeSeconds,
            List<Alternative> alternatives, DecisionPolicy policy,
            FailureSignals failureSignals, double diagnosticThreshold) {
        if (tick < 0) {
            throw new IllegalArgumentException("tick must be >= 0");
        }
        if (!Double.isFinite(deltaTimeSeconds) || deltaTimeSeconds <= 0.0) {
            throw new IllegalArgumentException("deltaTimeSeconds must be finite and > 0");
        }
        checkUnit(diagnosticThreshold, "diagnosticThreshold");
        DecisionReport decision = evaluateAlternatives(alternatives, policy);
        List<FailureFinding> findings = diagnose(failureSignals, diagnosticThreshold);
        return new CycleReport(tick, deltaTimeSeconds, decision, findings);
    }

    public static DecisionReport evaluateAlternatives(List<Alternative> alternatives,
            DecisionPolicy policy) {
        Objects.requireNonNull(alternatives, "alternatives");
        Objects.requireNonNull(policy, "policy");
        Set<String> ids = new HashSet<String>();
        List<AlternativeEvaluation> evaluations = new ArrayList<AlternativeEvaluation>();
        List<AlternativeEvaluation> feasible = new ArrayList<AlternativeEvaluation>();

        for (Alternative alternative : alternatives) {
            Objects.requireNonNull(alternative, "alternative");
            if (!ids.add(alternative.id)) {
                throw new IllegalArgumentException("Alternative ids must be unique: " + alternative.id);
            }
            OutcomeVector lower = alternative.expected.lowerBound(alternative.uncertainty);
            List<String> reasons = new ArrayList<String>();
            if (alternative.risk > policy.maximumRisk) {
                reasons.add("RISK_LIMIT_EXCEEDED");
            }
            if (alternative.consentRequired && !alternative.consentConfirmed) {
                reasons.add("CONSENT_NOT_CONFIRMED");
            }
            if (alternative.irreversible && !alternative.humanReviewApproved) {
                reasons.add("HUMAN_REVIEW_REQUIRED");
            }
            for (Map.Entry<Dimension, Double> floor : policy.minimumLowerBounds.entrySet()) {
                if (lower.get(floor.getKey()) < floor.getValue().doubleValue()) {
                    reasons.add("MINIMUM_NOT_MET:" + floor.getKey().name());
                }
            }
            boolean allowed = reasons.isEmpty();
            Double score = null;
            if (allowed && policy.weights != null) {
                score = policy.weights.weightedSum(alternative.expected)
                        - policy.riskPenalty * alternative.risk
                        - policy.uncertaintyPenalty * alternative.uncertainty.mean();
            }
            AlternativeEvaluation evaluation = new AlternativeEvaluation(
                    alternative.id, allowed, reasons, lower, score);
            evaluations.add(evaluation);
            if (allowed) {
                feasible.add(evaluation);
            }
        }

        Collections.sort(evaluations, Comparator.comparing(AlternativeEvaluation::getId));
        List<String> frontier = paretoFrontierIds(feasible);
        String recommended = null;
        String status;
        if (policy.weights == null) {
            status = "PARETO_ONLY_EXPLICIT_WEIGHTS_REQUIRED_FOR_SINGLE_RECOMMENDATION";
        } else if (feasible.isEmpty()) {
            status = "NO_FEASIBLE_ALTERNATIVE_REVIEW_CONSTRAINTS";
        } else {
            AlternativeEvaluation best = null;
            for (AlternativeEvaluation candidate : feasible) {
                if (best == null || candidate.scenarioScore.doubleValue() > best.scenarioScore.doubleValue()
                        || (Double.compare(candidate.scenarioScore.doubleValue(),
                                best.scenarioScore.doubleValue()) == 0
                                && candidate.id.compareTo(best.id) < 0)) {
                    best = candidate;
                }
            }
            recommended = best.id;
            status = "SCENARIO_SPECIFIC_RECOMMENDATION_REQUIRES_HUMAN_DECISION";
        }
        return new DecisionReport(evaluations, frontier, recommended, status);
    }

    /**
     * Inverts the objective only for diagnosis: high failure signals create
     * review quests. The engine never tries to cause those failures.
     */
    public static List<FailureFinding> diagnose(FailureSignals signals, double threshold) {
        Objects.requireNonNull(signals, "signals");
        checkUnit(threshold, "threshold");
        List<FailureFinding> findings = new ArrayList<FailureFinding>();
        for (FailureMode mode : FailureMode.values()) {
            double severity = signals.values.get(mode).doubleValue();
            if (severity >= threshold) {
                findings.add(new FailureFinding(mode, severity));
            }
        }
        Collections.sort(findings, new Comparator<FailureFinding>() {
            @Override
            public int compare(FailureFinding left, FailureFinding right) {
                int bySeverity = Double.compare(right.severity, left.severity);
                return bySeverity != 0 ? bySeverity : left.mode.compareTo(right.mode);
            }
        });
        return findings;
    }

    private static List<String> paretoFrontierIds(List<AlternativeEvaluation> candidates) {
        List<String> result = new ArrayList<String>();
        for (int i = 0; i < candidates.size(); i++) {
            AlternativeEvaluation candidate = candidates.get(i);
            boolean dominated = false;
            for (int j = 0; j < candidates.size(); j++) {
                if (i == j) {
                    continue;
                }
                AlternativeEvaluation other = candidates.get(j);
                boolean noWorse = true;
                boolean strictlyBetter = false;
                for (Dimension dimension : Dimension.values()) {
                    double a = other.conservativeOutcome.get(dimension);
                    double b = candidate.conservativeOutcome.get(dimension);
                    if (a < b) {
                        noWorse = false;
                        break;
                    }
                    if (a > b) {
                        strictlyBetter = true;
                    }
                }
                if (noWorse && strictlyBetter) {
                    dominated = true;
                    break;
                }
            }
            if (!dominated) {
                result.add(candidate.id);
            }
        }
        Collections.sort(result);
        return result;
    }

    private static void checkUnit(double value, String name) {
        if (!Double.isFinite(value) || value < 0.0 || value > 1.0) {
            throw new IllegalArgumentException(name + " must be finite and in [0, 1]");
        }
    }
}
