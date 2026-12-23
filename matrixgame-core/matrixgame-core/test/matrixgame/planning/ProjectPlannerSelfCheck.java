package matrixgame.planning;

import static matrixgame.planning.ProjectPlanner.*;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

/** Dependency-free checks for the project planning and forecast model. */
public final class ProjectPlannerSelfCheck {
    private static int passed;

    private ProjectPlannerSelfCheck() {}

    public static void main(String[] args) {
        UserStory first = story("first", 8, 60, 60, 0.50).ready();
        UserStory second = story("second", 6, 60, 60, 0.80).ready();
        UserStory backlog = story("backlog", 100, 60, 60, 0.99);

        check("story stores an input-operation-output chain", first.causalSteps().getFirst().input().equals("specification")
                && first.causalSteps().getFirst().operation().equals("implement")
                && first.causalSteps().getFirst().output().equals("working change"));
        check("V-model places test design before implementation",
                WorkflowModel.V_MODEL.stages().indexOf("acceptance-test design")
                        < WorkflowModel.V_MODEL.stages().indexOf("implementation"));
        check("iterative workflow exposes review and adaptation",
                WorkflowModel.ITERATIVE.stages().containsAll(List.of("review", "adapt")));
        check("waterfall exposes sequential delivery phases",
                WorkflowModel.WATERFALL.stages().getFirst().equals("requirements")
                        && WorkflowModel.WATERFALL.stages().getLast().equals("release"));
        check("ready stories are ranked by expected value per effort", rankReadyStories(List.of(first, second, backlog))
                .getFirst().story().id().equals("second"));
        check("recommendation score is visible and reproducible",
                Math.abs(rankReadyStories(List.of(second)).getFirst().expectedValuePointsPerHour() - 4.8) < 1e-9);
        check("backlog stories are not recommended yet", rankReadyStories(List.of(backlog)).isEmpty());
        check("blocked stories can return to ready after an unblock", first.block().ready().status() == StoryStatus.READY);
        check("causal work estimate is compared with the story timebox",
                !story("over-budget", 3, 60, 90, 0.5).planFitsTimebox());
        expect("probability above one is rejected", IllegalArgumentException.class,
                () -> story("bad-p", 1, 60, 60, 1.01));
        expect("NaN probability is rejected", IllegalArgumentException.class,
                () -> story("nan-p", 1, 60, 60, Double.NaN));
        expect("each causal step needs an acceptance test", IllegalArgumentException.class,
                () -> UserStory.create("untested", "contributor", "do work", "get value", 1, 30, 0.5,
                        WorkflowModel.ITERATIVE, List.of(step("s1", List.of())), List.of(),
                        T0, "initial estimate"));
        expect("causal dependency cycles are rejected", IllegalArgumentException.class,
                ProjectPlannerSelfCheck::cyclicStory);

        UserStory revisable = story("revise", 5, 90, 60, 0.55)
                .reviseForecast(0.70, "one dependency completed", T1);
        check("forecast updates append a dated snapshot", revisable.forecastHistory().size() == 2
                && revisable.probability() == 0.70);
        expect("forecast timestamps must increase", IllegalArgumentException.class,
                () -> revisable.reviseForecast(0.75, "same timestamp", T1));

        UserStory inProgress = story("complete", 5, 60, 60, 0.80).ready().start();
        expect("story cannot complete before its test passes", IllegalStateException.class,
                () -> inProgress.complete(45));
        UserStory doneOnTime = inProgress.recordTest("test-complete", TestStatus.PASSED,
                "command returned exit code 0", T1).complete(45);
        check("passing acceptance test allows completion", doneOnTime.status() == StoryStatus.DONE);
        check("completion records whether it met the timebox", Boolean.TRUE.equals(doneOnTime.metTimebox()));
        check("Brier score is calculated after resolution", Math.abs(doneOnTime.brierScore().orElseThrow() - 0.04) < 1e-9);
        expect("resolved story cannot receive a new forecast", IllegalStateException.class,
                () -> doneOnTime.reviseForecast(0.9, "late change", T2));

        UserStory late = story("late", 4, 60, 60, 0.80).ready().start()
                .recordTest("test-late", TestStatus.PASSED, "test passed after the timebox", T1).complete(75);
        Optional<CalibrationSummary> summary = calibrationSummary(List.of(doneOnTime, late));
        check("late completion resolves the timebox forecast as false", Boolean.FALSE.equals(late.metTimebox()));
        check("calibration summary reports the observed completion rate", summary.isPresent()
                && Math.abs(summary.orElseThrow().completionWithinTimeboxRate() - 0.5) < 1e-9);
        check("small forecast samples are not called calibrated", summary.isPresent()
                && !summary.orElseThrow().enoughForTrend());
        check("unresolved forecasts have no calibration summary", calibrationSummary(List.of(first)).isEmpty());

        System.out.println(passed + " ProjectPlanner checks passed.");
    }

    private static UserStory story(String id, int value, int timebox, int estimate, double probability) {
        return UserStory.create(id, "open-source contributor", "finish a testable change",
                "reviewers can reproduce the result", value, timebox, probability, WorkflowModel.V_MODEL,
                List.of(step("step-" + id, estimate, List.of())),
                List.of(new AcceptanceTest("test-" + id, "step-" + id,
                        "run the acceptance check", "the expected output is visible",
                        TestStatus.NOT_RUN, "", null)), T0, "synthetic starting forecast");
    }

    private static CausalStep step(String id, List<String> dependsOn) {
        return step(id, 60, dependsOn);
    }

    private static CausalStep step(String id, int estimate, List<String> dependsOn) {
        return new CausalStep(id, "specification", "implement", "working change", estimate, dependsOn);
    }

    private static UserStory cyclicStory() {
        CausalStep a = new CausalStep("a", "input a", "operation a", "output a", 15, List.of("b"));
        CausalStep b = new CausalStep("b", "input b", "operation b", "output b", 15, List.of("a"));
        List<AcceptanceTest> tests = List.of(
                new AcceptanceTest("test-a", "a", "run a", "a passes", TestStatus.NOT_RUN, "", null),
                new AcceptanceTest("test-b", "b", "run b", "b passes", TestStatus.NOT_RUN, "", null));
        return UserStory.create("cycle", "contributor", "finish work", "gain a result", 1, 60, 0.5,
                WorkflowModel.ITERATIVE, List.of(a, b), tests, T0, "synthetic forecast");
    }

    private static void check(String name, boolean condition) {
        if (!condition) throw new AssertionError("FAIL " + name);
        passed++;
        System.out.println("PASS " + name);
    }

    private static void expect(String name, Class<? extends Throwable> type, Runnable action) {
        try {
            action.run();
        } catch (Throwable ex) {
            if (type.isInstance(ex)) {
                passed++;
                System.out.println("PASS " + name);
                return;
            }
            throw new AssertionError("FAIL " + name + ": wrong exception " + ex, ex);
        }
        throw new AssertionError("FAIL " + name + ": expected " + type.getSimpleName());
    }

    private static final Instant T0 = Instant.parse("2026-12-23T00:00:00Z");
    private static final Instant T1 = Instant.parse("2026-12-23T01:00:00Z");
    private static final Instant T2 = Instant.parse("2026-12-23T02:00:00Z");
}
