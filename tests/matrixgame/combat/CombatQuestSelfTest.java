package matrixgame.combat;

import java.util.List;

import matrixgame.combat.CombatQuestCore.Metric;
import matrixgame.combat.CombatQuestCore.Progress;
import matrixgame.combat.CombatQuestCore.QuestDefinition;

/** Deterministic tests for the combat learning progression. */
public final class CombatQuestSelfTest {
    private static int assertions;
    private CombatQuestSelfTest() { }

    public static void main(String[] args) {
        testDefinitionsAndInitialUnlock();
        testSequentialObjectivesAndIdempotence();
        testBranchingCountermeasureQuest();
        testProgressionLevelAndHints();
        testInvalidMetrics();
        System.out.println("PASS: " + assertions + " assertions in 5 quest test groups.");
    }

    private static void testDefinitionsAndInitialUnlock() {
        Progress p = new Progress();
        check(CombatQuestCore.definitions().size() == 7, "seven quests are defined");
        check(p.unlockedQuests().size() == 1, "only the observation quest starts unlocked");
        check("observe-tower-line".equals(p.currentQuest().id()), "observation is the first quest");
        check(p.evaluate().isEmpty(), "no quest completes without evidence");
    }

    private static void testSequentialObjectivesAndIdempotence() {
        Progress p = new Progress();
        p.addMetric(Metric.TOWER_LINE_INSPECTIONS, 1);
        List<QuestDefinition> first = p.evaluate();
        check(first.size() == 1 && first.get(0).id().equals("observe-tower-line"),
                "tower inspection completes the first quest");
        check(p.currentQuest().id().equals("secure-supply"), "supply quest unlocks next");
        p.addMetric(Metric.RESOURCE_MASS_DELIVERED, 39);
        check(p.evaluate().isEmpty(), "39 ME does not meet the 40 ME threshold");
        p.addMetric(Metric.RESOURCE_MASS_DELIVERED, 1);
        check(p.evaluate().size() == 1, "the final delivered ME completes the supply quest");
        p.addMetric(Metric.FRONTIER_OUTPOSTS_BUILT, 1);
        check(p.evaluate().get(0).id().equals("forward-outpost"),
                "building a forward outpost completes its mission");
        p.addMetric(Metric.SCREENED_TICKS, 80);
        check(p.evaluate().get(0).id().equals("screen-the-builders"),
                "80 screened ticks completes the protection mission");
        check(p.evaluate().isEmpty(), "re-evaluation never rewards the same quest twice");
    }

    private static void testBranchingCountermeasureQuest() {
        Progress p = new Progress();
        p.addMetric(Metric.PROJECTILES_INTERCEPTED, 1);
        p.addMetric(Metric.TOWER_LINE_INSPECTIONS, 1);
        p.addMetric(Metric.RESOURCE_MASS_DELIVERED, 40);
        p.addMetric(Metric.FRONTIER_OUTPOSTS_BUILT, 1);
        p.addMetric(Metric.SCREENED_TICKS, 80);
        p.setMetricAtLeast(Metric.SIEGE_RESEARCH_LEVEL, 1);
        List<QuestDefinition> unlocked = p.evaluate();
        check(p.isCompleted("research-siege"), "research completes after the screen objective");
        check(p.isCompleted("intercept-projectile"),
                "countermeasure branch completes when interception happened before unlock");
        check(!p.isCompleted("break-tower-line"), "tower breakthrough remains a separate objective");
        check(unlocked.stream().anyMatch(q -> q.id().equals("intercept-projectile")),
                "evaluation reports newly completed countermeasure quest");
        p.addMetric(Metric.ENEMY_TOWERS_DESTROYED, 1);
        check(p.evaluate().stream().anyMatch(q -> q.id().equals("break-tower-line")),
                "destroying a tower completes the breakthrough objective");
    }

    private static void testProgressionLevelAndHints() {
        Progress p = new Progress();
        check(p.currentHint().contains("Front verstehen"), "initial hint explains the observation task");
        p.addMetric(Metric.TOWER_LINE_INSPECTIONS, 1);
        p.addMetric(Metric.RESOURCE_MASS_DELIVERED, 40);
        p.addMetric(Metric.FRONTIER_OUTPOSTS_BUILT, 1);
        p.addMetric(Metric.SCREENED_TICKS, 80);
        p.setMetricAtLeast(Metric.SIEGE_RESEARCH_LEVEL, 1);
        p.addMetric(Metric.ENEMY_TOWERS_DESTROYED, 1);
        p.addMetric(Metric.PROJECTILES_INTERCEPTED, 1);
        p.evaluate();
        check(p.completedQuestIds().size() == 7, "all seven missions can be completed");
        check(p.totalXp() == 325, "quest rewards sum to 325 XP");
        check(p.level() == 3, "100 XP per current level advances to level 3");
        check(p.xp() == 25, "remaining XP is retained after level-ups");
        check(p.currentQuest() == null, "completed quest chain has no active objective");
        check(p.currentHint().contains("abgeschlossen"), "completion hint invites further experimentation");
    }

    private static void testInvalidMetrics() {
        Progress p = new Progress();
        boolean negative = false;
        try { p.addMetric(Metric.SCREENED_TICKS, -1); }
        catch (IllegalArgumentException expected) { negative = true; }
        check(negative, "negative cumulative metrics are rejected");
        boolean infinite = false;
        try { p.setMetricAtLeast(Metric.SIEGE_RESEARCH_LEVEL, Double.POSITIVE_INFINITY); }
        catch (IllegalArgumentException expected) { infinite = true; }
        check(infinite, "non-finite progression metrics are rejected");
    }

    private static void check(boolean condition, String label) {
        assertions++;
        if (!condition) throw new AssertionError("FAIL: " + label);
    }
}
