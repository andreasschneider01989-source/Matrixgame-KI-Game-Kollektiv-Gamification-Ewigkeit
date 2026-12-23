package matrixgame.planning;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.OptionalDouble;

/** Small, user-controlled routines with no streaks, penalties, or background notifications. */
public final class GentleRoutine {
    private GentleRoutine() {}

    public enum Category {
        WORK("Arbeit"), ADMIN("Organisation"), MOVEMENT("Bewegung"),
        SOCIAL("Kontakt"), LEARNING("Lernen / Spiel"), SELF_CARE("Alltag"),
        REST("Pause / Erholung"), OTHER("Sonstiges");

        private final String label;
        Category(String label) { this.label = label; }
        public String label() { return label; }
        @Override public String toString() { return label; }
    }

    public enum Status {
        READY("Offen"), ACTIVE("Begonnen"), DONE("Erledigt"), SKIPPED("Für jetzt übersprungen");
        private final String label;
        Status(String label) { this.label = label; }
        public String label() { return label; }
        @Override public String toString() { return label; }
    }

    public record ForecastSnapshot(Instant recordedAt, double probability, String basis) {
        public ForecastSnapshot {
            Objects.requireNonNull(recordedAt, "recordedAt");
            if (!Double.isFinite(probability) || probability < 0.0 || probability > 1.0) {
                throw new IllegalArgumentException("probability must be finite and in [0, 1]");
            }
            basis = required(basis, "forecast basis");
        }
    }

    /** A task stores context, the chosen small action, and a visible finish condition. */
    public record Task(
            String id,
            String title,
            String context,
            String doneMeans,
            Category category,
            int timeboxMinutes,
            Status status,
            List<ForecastSnapshot> forecasts,
            Integer actualMinutes) {
        public Task {
            id = required(id, "id");
            title = required(title, "title");
            context = context == null ? "" : context.strip();
            doneMeans = required(doneMeans, "doneMeans");
            Objects.requireNonNull(category, "category");
            Objects.requireNonNull(status, "status");
            if (timeboxMinutes < 1 || timeboxMinutes > 1440) {
                throw new IllegalArgumentException("timebox must be from 1 to 1440 minutes");
            }
            forecasts = List.copyOf(Objects.requireNonNull(forecasts, "forecasts"));
            for (int i = 1; i < forecasts.size(); i++) {
                if (!forecasts.get(i).recordedAt().isAfter(forecasts.get(i - 1).recordedAt())) {
                    throw new IllegalArgumentException("forecast timestamps must increase");
                }
            }
            if (status == Status.DONE) {
                if (actualMinutes == null || actualMinutes < 0) {
                    throw new IllegalArgumentException("a completed task needs non-negative actual minutes");
                }
            } else if (actualMinutes != null) {
                throw new IllegalArgumentException("only a completed task can have actual minutes");
            }
        }

        public static Task create(String id, String title, String context, String doneMeans,
                Category category, int timeboxMinutes, Double initialProbability,
                String forecastBasis, Instant recordedAt) {
            List<ForecastSnapshot> history = initialProbability == null
                    ? List.of()
                    : List.of(new ForecastSnapshot(recordedAt, initialProbability, forecastBasis));
            return new Task(id, title, context, doneMeans, category, timeboxMinutes,
                    Status.READY, history, null);
        }

        public OptionalDouble probability() {
            return forecasts.isEmpty()
                    ? OptionalDouble.empty()
                    : OptionalDouble.of(forecasts.get(forecasts.size() - 1).probability());
        }

        public Task reviseForecast(double newProbability, String basis, Instant recordedAt) {
            if (status == Status.DONE) throw new IllegalStateException("completed tasks are resolved");
            if (!forecasts.isEmpty() && !recordedAt.isAfter(forecasts.get(forecasts.size() - 1).recordedAt())) {
                throw new IllegalArgumentException("forecast timestamps must increase");
            }
            List<ForecastSnapshot> updated = new ArrayList<>(forecasts);
            updated.add(new ForecastSnapshot(recordedAt, newProbability, basis));
            return copy(status, updated, null);
        }

        public Task start() {
            if (status != Status.READY) throw new IllegalStateException("only an open task can start");
            return copy(Status.ACTIVE, forecasts, null);
        }

        /** Pausing simply returns the task to the open list and records no failure. */
        public Task pause() {
            if (status != Status.ACTIVE) throw new IllegalStateException("only a started task can pause");
            return copy(Status.READY, forecasts, null);
        }

        /** Skipping is a user choice and does not resolve or score a forecast. */
        public Task skipForNow() {
            if (status != Status.READY && status != Status.ACTIVE) {
                throw new IllegalStateException("only an open task can be skipped");
            }
            return copy(Status.SKIPPED, forecasts, null);
        }

        public Task bringBack() {
            if (status != Status.SKIPPED) throw new IllegalStateException("only a skipped task can return");
            return copy(Status.READY, forecasts, null);
        }

        public Task complete(int minutesActuallySpent) {
            if (status != Status.READY && status != Status.ACTIVE) {
                throw new IllegalStateException("only an open task can be completed");
            }
            if (minutesActuallySpent < 0) throw new IllegalArgumentException("actual minutes cannot be negative");
            return copy(Status.DONE, forecasts, minutesActuallySpent);
        }

        public OptionalDouble brierScore() {
            if (status != Status.DONE || forecasts.isEmpty()) return OptionalDouble.empty();
            double outcome = actualMinutes <= timeboxMinutes ? 1.0 : 0.0;
            return OptionalDouble.of(forecasts.stream()
                    .mapToDouble(f -> square(f.probability() - outcome)).average().orElseThrow());
        }

        public boolean completedWithinTimebox() {
            return status == Status.DONE && actualMinutes <= timeboxMinutes;
        }

        private Task copy(Status nextStatus, List<ForecastSnapshot> nextForecasts, Integer actual) {
            return new Task(id, title, context, doneMeans, category, timeboxMinutes,
                    nextStatus, nextForecasts, actual);
        }
    }

    public record Summary(int openTasks, int activeTasks, int completedTasks, int skippedTasks,
            int resolvedForecastTasks, double completionRate, OptionalDouble meanBrierScore,
            boolean enoughForCalibrationTrend) {}

    public static Summary summarize(Collection<Task> tasks) {
        Objects.requireNonNull(tasks, "tasks");
        int open = 0, active = 0, completed = 0, skipped = 0, resolved = 0, onTimeWithForecast = 0;
        List<Double> scores = new ArrayList<>();
        for (Task task : tasks) {
            switch (task.status()) {
                case READY -> open++;
                case ACTIVE -> active++;
                case DONE -> {
                    completed++;
                    if (task.brierScore().isPresent()) {
                        resolved++;
                        if (task.completedWithinTimebox()) onTimeWithForecast++;
                        for (ForecastSnapshot forecast : task.forecasts()) {
                            double outcome = task.completedWithinTimebox() ? 1.0 : 0.0;
                            scores.add(square(forecast.probability() - outcome));
                        }
                    }
                }
                case SKIPPED -> skipped++;
            }
        }
        OptionalDouble mean = scores.isEmpty()
                ? OptionalDouble.empty()
                : OptionalDouble.of(scores.stream().mapToDouble(Double::doubleValue).average().orElseThrow());
        return new Summary(open, active, completed, skipped, resolved,
                resolved == 0 ? 0.0 : onTimeWithForecast / (double) resolved,
                mean, resolved >= 10);
    }

    /** Suggestions never start work; the user can override the shortest open task. */
    public static OptionalDouble shortestOpenTimebox(Collection<Task> tasks) {
        return tasks.stream().filter(t -> t.status() == Status.READY)
                .min(Comparator.comparingInt(Task::timeboxMinutes))
                .map(t -> OptionalDouble.of(t.timeboxMinutes())).orElseGet(OptionalDouble::empty);
    }

    private static double square(double value) { return value * value; }

    private static String required(String value, String field) {
        if (value == null || value.isBlank()) throw new IllegalArgumentException(field + " must not be blank");
        return value.strip();
    }
}
