package de.matrixgame.collective;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Dependency-free deterministic tests; run with java -ea after javac. */
public final class ExistenceLoopSelfTest {
    private ExistenceLoopSelfTest() { }

    public static void main(String[] args) {
        testParetoAndNoImplicitUniversalRanking();
        testExplicitScenarioWeightsCanChooseDifferentOptions();
        testConsentRiskAndReviewAreHardGates();
        testMinimumOutcomeFloorIsEnforced();
        testInversionCreatesDiagnosticsNotHarmfulActions();
        testCycleValidatesTimeAndIsDeterministic();
        testInvalidInputIsRejected();
        System.out.println("ExistenceLoopSelfTest: 7 test groups passed.");
    }

    private static void testParetoAndNoImplicitUniversalRanking() {
        ExistenceLoopCore.Alternative stabilize = alternative("stabilize",
                vector(0.90, 0.85, 0.55, 0.50, 0.70, 0.75, 0.80),
                vector(0.05, 0.05, 0.05, 0.05, 0.05, 0.05, 0.05),
                0.10, false, false, false, false);
        ExistenceLoopCore.Alternative explore = alternative("explore",
                vector(0.65, 0.80, 0.60, 0.95, 0.55, 0.60, 0.75),
                vector(0.05, 0.05, 0.05, 0.10, 0.10, 0.10, 0.10),
                0.20, false, false, false, false);
        ExistenceLoopCore.DecisionPolicy policy = policy(null, 0.50,
                Collections.<ExistenceLoopCore.Dimension, Double>emptyMap());
        ExistenceLoopCore.DecisionReport report = ExistenceLoopCore.evaluateAlternatives(
                list(stabilize, explore), policy);
        check(report.getRecommendedAlternativeId() == null, "No hidden default winner");
        check(report.getParetoFrontierIds().size() == 2, "Trade-offs remain Pareto-optimal");
        check(report.getRecommendationStatus().startsWith("PARETO_ONLY"), "Pareto-only status");
    }

    private static void testExplicitScenarioWeightsCanChooseDifferentOptions() {
        ExistenceLoopCore.Alternative stabilize = alternative("stabilize",
                vector(0.90, 0.85, 0.55, 0.50, 0.70, 0.75, 0.80), zeros(),
                0.10, false, false, false, false);
        ExistenceLoopCore.Alternative explore = alternative("explore",
                vector(0.65, 0.80, 0.60, 0.95, 0.55, 0.60, 0.75), zeros(),
                0.10, false, false, false, false);
        ExistenceLoopCore.DecisionReport wellbeing = ExistenceLoopCore.evaluateAlternatives(
                list(stabilize, explore), policy(weights(0.50, 0.20, 0.05, 0.05, 0.05, 0.05, 0.10), 0.50,
                        Collections.<ExistenceLoopCore.Dimension, Double>emptyMap()));
        ExistenceLoopCore.DecisionReport learning = ExistenceLoopCore.evaluateAlternatives(
                list(stabilize, explore), policy(weights(0.05, 0.05, 0.05, 0.55, 0.05, 0.05, 0.20), 0.50,
                        Collections.<ExistenceLoopCore.Dimension, Double>emptyMap()));
        check("stabilize".equals(wellbeing.getRecommendedAlternativeId()), "Wellbeing weights select stabilization");
        check("explore".equals(learning.getRecommendedAlternativeId()), "Learning weights select exploration");
    }

    private static void testConsentRiskAndReviewAreHardGates() {
        ExistenceLoopCore.Alternative noConsent = alternative("no-consent",
                vector(1, 1, 1, 1, 1, 1, 1), zeros(), 0.10,
                true, false, false, false);
        ExistenceLoopCore.Alternative tooRisky = alternative("too-risky",
                vector(1, 1, 1, 1, 1, 1, 1), zeros(), 0.90,
                false, false, false, false);
        ExistenceLoopCore.Alternative irreversible = alternative("irreversible",
                vector(1, 1, 1, 1, 1, 1, 1), zeros(), 0.10,
                false, false, true, false);
        ExistenceLoopCore.DecisionReport report = ExistenceLoopCore.evaluateAlternatives(
                list(noConsent, tooRisky, irreversible), policy(weights(1,0,0,0,0,0,0), 0.40,
                        Collections.<ExistenceLoopCore.Dimension, Double>emptyMap()));
        check(!evaluation(report, "no-consent").isFeasible(), "Consent gate");
        check(!evaluation(report, "too-risky").isFeasible(), "Risk gate");
        check(!evaluation(report, "irreversible").isFeasible(), "Human review gate");
        check(report.getRecommendedAlternativeId() == null, "No option passes hard gates");
    }

    private static void testMinimumOutcomeFloorIsEnforced() {
        ExistenceLoopCore.Alternative fragile = alternative("fragile",
                vector(0.9, 0.9, 0.9, 0.9, 0.9, 0.9, 0.9),
                vector(0.0, 0.6, 0, 0, 0, 0, 0), 0.1,
                false, false, false, false);
        java.util.EnumMap<ExistenceLoopCore.Dimension, Double> floors =
                new java.util.EnumMap<ExistenceLoopCore.Dimension, Double>(ExistenceLoopCore.Dimension.class);
        floors.put(ExistenceLoopCore.Dimension.AUTONOMY, 0.5);
        ExistenceLoopCore.DecisionReport report = ExistenceLoopCore.evaluateAlternatives(
                list(fragile), policy(weights(1,0,0,0,0,0,0), 0.5, floors));
        check(!evaluation(report, "fragile").isFeasible(), "Conservative autonomy floor");
    }

    private static void testInversionCreatesDiagnosticsNotHarmfulActions() {
        ExistenceLoopCore.FailureSignals signals = new ExistenceLoopCore.FailureSignals(
                0.80, 0.10, 0.70, 0.20, 0.60);
        List<ExistenceLoopCore.FailureFinding> findings = ExistenceLoopCore.diagnose(signals, 0.50);
        check(findings.size() == 3, "Three signals above threshold");
        check(findings.get(0).getMode() == ExistenceLoopCore.FailureMode.PREDICTION_ERROR,
                "Highest diagnostic severity first");
        check(findings.get(0).getSuggestedQuest().equals("RESOLVE_PREDICTION_ERROR"),
                "Failure creates a resolution quest");
    }

    private static void testCycleValidatesTimeAndIsDeterministic() {
        ExistenceLoopCore.Alternative option = alternative("one", vector(.8,.8,.8,.8,.8,.8,.8), zeros(),
                .1, false, false, false, false);
        ExistenceLoopCore.CycleReport first = ExistenceLoopCore.evaluateCycle(5, 1.0,
                list(option), policy(weights(1,0,0,0,0,0,0), .5,
                        Collections.<ExistenceLoopCore.Dimension, Double>emptyMap()),
                new ExistenceLoopCore.FailureSignals(0,0,0,0,0), .5);
        ExistenceLoopCore.CycleReport second = ExistenceLoopCore.evaluateCycle(5, 1.0,
                list(option), policy(weights(1,0,0,0,0,0,0), .5,
                        Collections.<ExistenceLoopCore.Dimension, Double>emptyMap()),
                new ExistenceLoopCore.FailureSignals(0,0,0,0,0), .5);
        check(first.getDecision().getRecommendedAlternativeId().equals(
                second.getDecision().getRecommendedAlternativeId()), "Deterministic recommendation");
        check(first.getFindings().isEmpty(), "No false diagnostic findings");
        check(first.getTick() == 5 && first.getDeltaTimeSeconds() == 1.0, "Clock metadata preserved");
    }

    private static void testInvalidInputIsRejected() {
        expectIllegalArgument(new Runnable() {
            @Override public void run() {
                ExistenceLoopCore.evaluateCycle(0, 0, Collections.<ExistenceLoopCore.Alternative>emptyList(),
                        policy(null, .5, Collections.<ExistenceLoopCore.Dimension, Double>emptyMap()),
                        new ExistenceLoopCore.FailureSignals(0,0,0,0,0), .5);
            }
        }, "Non-positive time step rejected");
        expectIllegalArgument(new Runnable() {
            @Override public void run() { vector(1.1,0,0,0,0,0,0); }
        }, "Out-of-range objective value rejected");
    }

    private static ExistenceLoopCore.AlternativeEvaluation evaluation(
            ExistenceLoopCore.DecisionReport report, String id) {
        for (ExistenceLoopCore.AlternativeEvaluation item : report.getEvaluations()) {
            if (item.getId().equals(id)) return item;
        }
        throw new AssertionError("Missing evaluation " + id);
    }

    private static ExistenceLoopCore.Alternative alternative(String id,
            ExistenceLoopCore.OutcomeVector expected, ExistenceLoopCore.OutcomeVector uncertainty,
            double risk, boolean consentRequired, boolean consentConfirmed,
            boolean irreversible, boolean reviewed) {
        return new ExistenceLoopCore.Alternative(id, expected, uncertainty, risk,
                consentRequired, consentConfirmed, irreversible, reviewed);
    }

    private static ExistenceLoopCore.OutcomeVector vector(double w, double a, double r,
            double l, double resources, double ecology, double evidence) {
        return ExistenceLoopCore.OutcomeVector.of(w, a, r, l, resources, ecology, evidence);
    }

    private static ExistenceLoopCore.OutcomeVector zeros() {
        return vector(0,0,0,0,0,0,0);
    }

    private static ExistenceLoopCore.ObjectiveWeights weights(double w, double a, double r,
            double l, double resources, double ecology, double evidence) {
        return ExistenceLoopCore.ObjectiveWeights.of(w,a,r,l,resources,ecology,evidence);
    }

    private static ExistenceLoopCore.DecisionPolicy policy(ExistenceLoopCore.ObjectiveWeights weights,
            double maxRisk, java.util.Map<ExistenceLoopCore.Dimension, Double> floors) {
        return new ExistenceLoopCore.DecisionPolicy(maxRisk, 0.20, 0.20, weights, floors);
    }

    private static List<ExistenceLoopCore.Alternative> list(ExistenceLoopCore.Alternative... values) {
        List<ExistenceLoopCore.Alternative> result = new ArrayList<ExistenceLoopCore.Alternative>();
        Collections.addAll(result, values);
        return result;
    }

    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }

    private static void expectIllegalArgument(Runnable action, String message) {
        try {
            action.run();
            throw new AssertionError(message);
        } catch (IllegalArgumentException expected) {
            // Expected validation path.
        }
    }
}
