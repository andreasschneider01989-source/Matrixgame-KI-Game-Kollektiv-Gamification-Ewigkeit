package matrixgame.planning;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.OptionalDouble;
import java.util.Set;

/**
 * Small, dependency-free planning model for testable user stories.
 * Forecasts describe completion within the story timebox, not the truth of a claim.
 */
public final class ProjectPlanner {
    private static final int CALIBRATION_TREND_MINIMUM = 10;

    private ProjectPlanner() {}

    public enum WorkflowModel {
        WATERFALL,
        V_MODEL,
        ITERATIVE;

        /** The named phases make the chosen process visible; they do not enforce a full methodology. */
        public List<String> stages() {
            return switch (this) {
                case WATERFALL -> List.of("requirements", "design", "implementation", "verification", "validation", "release");
                case V_MODEL -> List.of("requirements", "acceptance-test design", "system design", "implementation",
                        "unit verification", "integration verification", "system verification", "acceptance validation");
                case ITERATIVE -> List.of("plan", "build", "test", "review", "adapt");
            };
        }
    }

    public enum StoryStatus { BACKLOG, READY, IN_PROGRESS, BLOCKED, DONE, DROPPED }
    public enum TestStatus { NOT_RUN, PASSED, FAILED }

    /** A causal substep with an explicit input, operation, output, effort estimate, and prerequisites. */
    public record CausalStep(
            String id,
            String input,
            String operation,
            String output,
            int estimatedMinutes,
            List<String> dependsOn) {
        public CausalStep {
            id = required(id, "step id");
            input = required(input, "step input");
            operation = required(operation, "step operation");
            output = required(output, "step output");
            if (estimatedMinutes < 1) throw new IllegalArgumentException("step estimate must be at least one minute");
            dependsOn = List.copyOf(Objects.requireNonNull(dependsOn, "dependsOn"));
            if (new HashSet<>(dependsOn).size() != dependsOn.size()) {
                throw new IllegalArgumentException("step prerequisites must be unique");
            }
        }
    }

    /** One observable acceptance check linked to a causal step. */
    public record AcceptanceTest(
            String id,
            String causalStepId,
            String instruction,
            String expectedResult,
            TestStatus status,
            String evidence,
            Instant testedAt) {
        public AcceptanceTest {
            id = required(id, "test id");
            causalStepId = required(causalStepId, "test causalStepId");
            instruction = required(instruction, "test instruction");
            expectedResult = required(expectedResult, "test expected result");
            status = Objects.requireNonNull(status, "test status");
            evidence = evidence == null ? "" : evidence.trim();
            if (status != TestStatus.NOT_RUN && (evidence.isBlank() || testedAt == null)) {
                throw new IllegalArgumentException("a run test needs evidence and a timestamp");
            }
            if (status == TestStatus.NOT_RUN && testedAt != null) {
                throw new IllegalArgumentException("an unrun test cannot have a test timestamp");
            }
        }

        public AcceptanceTest record(TestStatus result, String evidence, Instant at) {
            if (result == TestStatus.NOT_RUN) throw new IllegalArgumentException("record a passed or failed test");
            return new AcceptanceTest(id, causalStepId, instruction, expectedResult, result, evidence, at);
        }
    }

    /** A dated forecast snapshot. Updates append a new snapshot so revisions stay auditable. */
    public record ForecastSnapshot(Instant recordedAt, double probability, String basis) {
        public ForecastSnapshot {
            recordedAt = Objects.requireNonNull(recordedAt, "recordedAt");
            requireProbability(probability);
            basis = required(basis, "forecast basis");
        }
    }

    /**
     * A user story plus its causal steps, acceptance tests, estimate, and forecast history.
     * The forecast target is: "will the story pass all acceptance tests within its timebox?"
     */
    public record UserStory(
            String id,
            String persona,
            String need,
            String benefit,
            int valuePoints,
            int timeboxMinutes,
            int actualMinutes,
            double probability,
            WorkflowModel workflow,
            StoryStatus status,
            List<CausalStep> causalSteps,
            List<AcceptanceTest> acceptanceTests,
            List<ForecastSnapshot> forecastHistory,
            Boolean metTimebox) {
        public UserStory {
            id = required(id, "story id");
            persona = required(persona, "story persona");
            need = required(need, "story need");
            benefit = required(benefit, "story benefit");
            if (valuePoints < 0) throw new IllegalArgumentException("value points cannot be negative");
            if (timeboxMinutes < 1) throw new IllegalArgumentException("timebox must be at least one minute");
            if (actualMinutes < 0) throw new IllegalArgumentException("actual minutes cannot be negative");
            requireProbability(probability);
            workflow = Objects.requireNonNull(workflow, "workflow");
            status = Objects.requireNonNull(status, "status");
            causalSteps = List.copyOf(Objects.requireNonNull(causalSteps, "causalSteps"));
            acceptanceTests = List.copyOf(Objects.requireNonNull(acceptanceTests, "acceptanceTests"));
            forecastHistory = List.copyOf(Objects.requireNonNull(forecastHistory, "forecastHistory"));
            if (causalSteps.isEmpty()) throw new IllegalArgumentException("a story needs at least one causal step");
            if (acceptanceTests.isEmpty()) throw new IllegalArgumentException("a story needs at least one acceptance test");
            if (forecastHistory.isEmpty()) throw new IllegalArgumentException("a story needs an initial forecast");
            validateStepGraph(causalSteps, acceptanceTests);
            ForecastSnapshot last = forecastHistory.get(forecastHistory.size() - 1);
            if (Double.compare(last.probability(), probability) != 0) {
                throw new IllegalArgumentException("current probability must equal the latest forecast");
            }
            for (int i = 1; i < forecastHistory.size(); i++) {
                if (!forecastHistory.get(i).recordedAt().isAfter(forecastHistory.get(i - 1).recordedAt())) {
                    throw new IllegalArgumentException("forecast history timestamps must increase");
                }
            }
            if (status == StoryStatus.DONE) {
                if (metTimebox == null || acceptanceTests.stream().anyMatch(t -> t.status() != TestStatus.PASSED)) {
                    throw new IllegalArgumentException("a completed story needs a timebox outcome and passed tests");
                }
            } else if (metTimebox != null || actualMinutes != 0) {
                throw new IllegalArgumentException("only a completed story can have actual time or a resolved outcome");
            }
        }

        public static UserStory create(
                String id,
                String persona,
                String need,
                String benefit,
                int valuePoints,
                int timeboxMinutes,
                double initialProbability,
                WorkflowModel workflow,
                List<CausalStep> causalSteps,
                List<AcceptanceTest> acceptanceTests,
                Instant forecastAt,
                String forecastBasis) {
            ForecastSnapshot initial = new ForecastSnapshot(forecastAt, initialProbability, forecastBasis);
            return new UserStory(id, persona, need, benefit, valuePoints, timeboxMinutes, 0,
                    initialProbability, workflow, StoryStatus.BACKLOG, causalSteps, acceptanceTests,
                    List.of(initial), null);
        }

        public UserStory ready() {
            if (status != StoryStatus.BACKLOG && status != StoryStatus.BLOCKED) {
                throw new IllegalStateException("only backlog or blocked stories can become ready");
            }
            return copy(0, probability, StoryStatus.READY, acceptanceTests, forecastHistory, null);
        }

        public UserStory start() {
            if (status != StoryStatus.READY) throw new IllegalStateException("only a ready story can start");
            return copy(0, probability, StoryStatus.IN_PROGRESS, acceptanceTests, forecastHistory, null);
        }

        public UserStory block() {
            if (status == StoryStatus.DONE || status == StoryStatus.DROPPED) {
                throw new IllegalStateException("a resolved story cannot be blocked");
            }
            return copy(0, probability, StoryStatus.BLOCKED, acceptanceTests, forecastHistory, null);
        }

        public UserStory reviseForecast(double newProbability, String basis, Instant at) {
            if (status == StoryStatus.DONE || status == StoryStatus.DROPPED) {
                throw new IllegalStateException("a resolved story cannot receive another forecast");
            }
            ForecastSnapshot previous = forecastHistory.get(forecastHistory.size() - 1);
            if (!Objects.requireNonNull(at, "at").isAfter(previous.recordedAt())) {
                throw new IllegalArgumentException("forecast timestamps must increase");
            }
            ForecastSnapshot revision = new ForecastSnapshot(at, newProbability, basis);
            List<ForecastSnapshot> updated = new ArrayList<>(forecastHistory);
            updated.add(revision);
            return copy(actualMinutes, newProbability, status, acceptanceTests, updated, metTimebox);
        }

        public UserStory recordTest(String testId, TestStatus result, String evidence, Instant at) {
            if (status == StoryStatus.DONE || status == StoryStatus.DROPPED) {
                throw new IllegalStateException("a resolved story cannot change its acceptance tests");
            }
            List<AcceptanceTest> updated = new ArrayList<>(acceptanceTests);
            boolean found = false;
            for (int i = 0; i < updated.size(); i++) {
                AcceptanceTest test = updated.get(i);
                if (test.id().equals(testId)) {
                    updated.set(i, test.record(result, evidence, at));
                    found = true;
                    break;
                }
            }
            if (!found) throw new IllegalArgumentException("unknown acceptance test: " + testId);
            return copy(actualMinutes, probability, status, updated, forecastHistory, metTimebox);
        }

        public UserStory complete(int minutesActuallySpent) {
            if (status != StoryStatus.IN_PROGRESS) throw new IllegalStateException("only an in-progress story can complete");
            if (minutesActuallySpent < 0) throw new IllegalArgumentException("actual minutes cannot be negative");
            if (acceptanceTests.stream().anyMatch(t -> t.status() != TestStatus.PASSED)) {
                throw new IllegalStateException("all acceptance tests must pass before completion");
            }
            boolean withinTimebox = minutesActuallySpent <= timeboxMinutes;
            return copy(minutesActuallySpent, probability, StoryStatus.DONE, acceptanceTests, forecastHistory, withinTimebox);
        }

        public int plannedMinutes() {
            int total = 0;
            for (CausalStep step : causalSteps) total = Math.addExact(total, step.estimatedMinutes());
            return total;
        }

        public boolean planFitsTimebox() { return plannedMinutes() <= timeboxMinutes; }

        public OptionalDouble brierScore() {
            if (metTimebox == null) return OptionalDouble.empty();
            double outcome = metTimebox ? 1.0 : 0.0;
            return OptionalDouble.of(forecastHistory.stream()
                    .mapToDouble(f -> square(f.probability() - outcome)).average().orElseThrow());
        }

        private UserStory copy(int actual, double p, StoryStatus newStatus, List<AcceptanceTest> tests,
                List<ForecastSnapshot> forecasts, Boolean outcome) {
            return new UserStory(id, persona, need, benefit, valuePoints, timeboxMinutes, actual, p, workflow,
                    newStatus, causalSteps, tests, forecasts, outcome);
        }
    }

    public record Recommendation(UserStory story, double expectedValuePointsPerHour,
            boolean plannedEffortFitsTimebox, String rationale) {}

    public record CalibrationSummary(int resolvedStories, double completionWithinTimeboxRate,
            double meanStoryBrierScore, boolean enoughForTrend) {}

    /** Rank ready stories by value × forecast probability per estimated effort hour. */
    public static List<Recommendation> rankReadyStories(Collection<UserStory> stories) {
        Objects.requireNonNull(stories, "stories");
        List<Recommendation> ranked = new ArrayList<>();
        for (UserStory story : stories) {
            if (story.status() != StoryStatus.READY) continue;
            double effortHours = story.plannedMinutes() / 60.0;
            double score = story.valuePoints() * story.probability() / effortHours;
            boolean fits = story.planFitsTimebox();
            String reason = String.format(java.util.Locale.ROOT,
                    "%.2f value points/hour = %d points * %.2f probability / %.2f estimated hours; timebox fit: %s",
                    score, story.valuePoints(), story.probability(), effortHours, fits);
            ranked.add(new Recommendation(story, score, fits, reason));
        }
        ranked.sort(Comparator.comparingDouble(Recommendation::expectedValuePointsPerHour).reversed()
                .thenComparing(r -> r.story().id()));
        return List.copyOf(ranked);
    }

    /** Summarize resolved, comparable stories. Ten cases are only a rough trend threshold, not proof of calibration. */
    public static Optional<CalibrationSummary> calibrationSummary(Collection<UserStory> stories) {
        Objects.requireNonNull(stories, "stories");
        List<UserStory> resolved = stories.stream().filter(s -> s.metTimebox() != null).toList();
        if (resolved.isEmpty()) return Optional.empty();
        double successRate = resolved.stream().filter(s -> Boolean.TRUE.equals(s.metTimebox())).count() / (double) resolved.size();
        double meanBrier = resolved.stream().mapToDouble(s -> s.brierScore().orElseThrow()).average().orElseThrow();
        return Optional.of(new CalibrationSummary(resolved.size(), successRate, meanBrier,
                resolved.size() >= CALIBRATION_TREND_MINIMUM));
    }

    private static void validateStepGraph(List<CausalStep> steps, List<AcceptanceTest> tests) {
        Map<String, CausalStep> byId = new HashMap<>();
        for (CausalStep step : steps) {
            if (byId.put(step.id(), step) != null) throw new IllegalArgumentException("duplicate causal step id: " + step.id());
        }
        for (CausalStep step : steps) {
            for (String dependency : step.dependsOn()) {
                if (!byId.containsKey(dependency)) throw new IllegalArgumentException("unknown prerequisite: " + dependency);
                if (dependency.equals(step.id())) throw new IllegalArgumentException("a causal step cannot depend on itself");
            }
        }
        Set<String> coveredSteps = new HashSet<>();
        Set<String> testIds = new HashSet<>();
        for (AcceptanceTest test : tests) {
            if (!byId.containsKey(test.causalStepId())) throw new IllegalArgumentException("test references unknown step: " + test.causalStepId());
            if (!testIds.add(test.id())) throw new IllegalArgumentException("duplicate acceptance test id: " + test.id());
            coveredSteps.add(test.causalStepId());
        }
        for (CausalStep step : steps) {
            if (!coveredSteps.contains(step.id())) throw new IllegalArgumentException("causal step needs an acceptance test: " + step.id());
        }
        Set<String> visiting = new HashSet<>();
        Set<String> visited = new HashSet<>();
        for (CausalStep step : steps) visit(step.id(), byId, visiting, visited);
    }

    private static void visit(String id, Map<String, CausalStep> byId, Set<String> visiting, Set<String> visited) {
        if (visited.contains(id)) return;
        if (!visiting.add(id)) throw new IllegalArgumentException("causal step dependencies contain a cycle at " + id);
        for (String dependency : byId.get(id).dependsOn()) visit(dependency, byId, visiting, visited);
        visiting.remove(id);
        visited.add(id);
    }

    private static String required(String value, String field) {
        if (value == null || value.isBlank()) throw new IllegalArgumentException(field + " is required");
        return value.trim();
    }

    private static void requireProbability(double probability) {
        if (!Double.isFinite(probability) || probability < 0.0 || probability > 1.0) {
            throw new IllegalArgumentException("probability must be finite and in [0,1]");
        }
    }

    private static double square(double value) { return value * value; }
}
