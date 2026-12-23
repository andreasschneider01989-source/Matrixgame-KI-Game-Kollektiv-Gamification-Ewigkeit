package matrixgame.planning;

import static matrixgame.planning.ProjectPlanner.*;

import java.time.Instant;
import java.util.List;

/** Console walkthrough using synthetic stories only. */
public final class ProjectPlannerDemo {
    private ProjectPlannerDemo() {}

    public static void main(String[] args) {
        UserStory plannerCheck = story("synthetic-planner-check", "open-source contributor",
                "add a small testable change", "reviewers can reproduce whether it worked",
                8, 90, 0.70, 45, WorkflowModel.V_MODEL);
        UserStory guide = story("synthetic-guide-update", "open-source contributor",
                "clarify a setup guide", "new contributors can run the project",
                5, 120, 0.80, 90, WorkflowModel.ITERATIVE);

        System.out.println("ProjectPlanner - synthetic walkthrough (no personal data)");
        printStory(plannerCheck);
        printStory(guide);
        System.out.println("\nRecommended ready-quest order:");
        for (Recommendation recommendation : rankReadyStories(List.of(plannerCheck.ready(), guide.ready()))) {
            System.out.println("- " + recommendation.story().id() + ": " + recommendation.rationale());
        }
        System.out.println("\nForecasts remain estimates until acceptance tests are run and outcomes recorded.");
    }

    private static void printStory(UserStory story) {
        System.out.printf("\n%s - As %s, I need %s so that %s.%n", story.id(), story.persona(), story.need(), story.benefit());
        System.out.printf("Process: %s %s%n", story.workflow(), story.workflow().stages());
        System.out.printf("Timebox: %d min; planned effort: %d min; forecast within timebox: %.0f%%; plan fits: %s%n",
                story.timeboxMinutes(), story.plannedMinutes(), story.probability() * 100.0, story.planFitsTimebox());
        for (CausalStep step : story.causalSteps()) {
            System.out.printf("  IO: %s -> %s -> %s (%d min)%n", step.input(), step.operation(), step.output(), step.estimatedMinutes());
        }
        for (AcceptanceTest test : story.acceptanceTests()) {
            System.out.printf("  Test: %s; expected: %s; status: %s%n", test.instruction(), test.expectedResult(), test.status());
        }
    }

    private static UserStory story(String id, String persona, String need, String benefit,
            int valuePoints, int timebox, double probability, int estimate, WorkflowModel workflow) {
        CausalStep step = new CausalStep("step-" + id, "story and acceptance test", "implement and compile",
                "observable test result", estimate, List.of());
        AcceptanceTest test = new AcceptanceTest("test-" + id, step.id(), "run the planned test",
                "the expected result is visible", TestStatus.NOT_RUN, "", null);
        return UserStory.create(id, persona, need, benefit, valuePoints, timebox, probability, workflow,
                List.of(step), List.of(test), Instant.parse("2026-12-23T00:00:00Z"), "synthetic demo estimate");
    }
}
