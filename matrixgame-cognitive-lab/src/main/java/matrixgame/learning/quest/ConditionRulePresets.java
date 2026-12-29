package matrixgame.learning.quest;

import java.util.List;

/** Small reusable rule presets for domains other than puzzles, such as a physics simulation. */
public final class ConditionRulePresets {
    private ConditionRulePresets() { }

    /**
     * Penalizes absolute residuals above explicit tolerances. Residual facts must be calculated
     * by the domain adapter in compatible units; this preset does not validate physical laws.
     */
    public static List<ConditionRule> physicsConservation(double massTolerance, double energyTolerance) {
        if (!Double.isFinite(massTolerance) || massTolerance < 0.0
                || !Double.isFinite(energyTolerance) || energyTolerance < 0.0) {
            throw new IllegalArgumentException("Tolerances must be finite and non-negative");
        }
        return List.of(
                ConditionRule.edge("mass_conservation", "Mass residual exceeds tolerance",
                        Condition.gt("physics.massResidualAbs", massTolerance), -50, 1,
                        ConditionRule.Severity.CRITICAL, true),
                ConditionRule.edge("energy_conservation", "Energy residual exceeds tolerance",
                        Condition.gt("physics.energyResidualAbs", energyTolerance), -40, 1,
                        ConditionRule.Severity.CRITICAL, true)
        );
    }
}
