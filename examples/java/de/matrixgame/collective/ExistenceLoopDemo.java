package de.matrixgame.collective;

import java.util.Arrays;
import java.util.Collections;

/** Small runnable demonstration; values are illustrative model inputs, not personal data. */
public final class ExistenceLoopDemo {
    private ExistenceLoopDemo() { }

    public static void main(String[] args) {
        ExistenceLoopCore.OutcomeVector stabilize = ExistenceLoopCore.OutcomeVector.of(
                0.90, 0.85, 0.55, 0.50, 0.70, 0.75, 0.80);
        ExistenceLoopCore.OutcomeVector explore = ExistenceLoopCore.OutcomeVector.of(
                0.65, 0.80, 0.60, 0.95, 0.55, 0.60, 0.75);
        ExistenceLoopCore.OutcomeVector uncertainty = ExistenceLoopCore.OutcomeVector.of(
                0.05, 0.05, 0.05, 0.08, 0.08, 0.08, 0.08);

        ExistenceLoopCore.Alternative a = new ExistenceLoopCore.Alternative(
                "stabilize", stabilize, uncertainty, 0.10, false, false, false, false);
        ExistenceLoopCore.Alternative b = new ExistenceLoopCore.Alternative(
                "explore", explore, uncertainty, 0.20, false, false, false, false);
        ExistenceLoopCore.DecisionPolicy policy = new ExistenceLoopCore.DecisionPolicy(
                0.40, 0.20, 0.20,
                ExistenceLoopCore.ObjectiveWeights.of(0.35, 0.20, 0.10, 0.10, 0.10, 0.05, 0.10),
                Collections.<ExistenceLoopCore.Dimension, Double>emptyMap());
        ExistenceLoopCore.CycleReport report = ExistenceLoopCore.evaluateCycle(
                1L, 1.0, Arrays.asList(a, b), policy,
                new ExistenceLoopCore.FailureSignals(0.15, 0.0, 0.25, 0.10, 0.05), 0.50);

        System.out.println("Pareto frontier: " + report.getDecision().getParetoFrontierIds());
        System.out.println("Scenario recommendation: "
                + report.getDecision().getRecommendedAlternativeId());
        System.out.println("Status: " + report.getDecision().getRecommendationStatus());
        System.out.println("Diagnostic quests: " + report.getFindings().size());
    }
}
