package matrixgame.planning;

import static matrixgame.planning.GentleRoutine.*;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.List;

public final class GentleRoutineSelfCheck {
    private static int passed;

    private GentleRoutineSelfCheck() {}

    public static void main(String[] args) throws IOException {
        Task base = task("first", 10, 0.70);
        check("a small task starts open with its visible finish condition", base.status() == Status.READY
                && base.doneMeans().equals("one next action is written"));
        check("a pause returns a started task to the open list", base.start().pause().status() == Status.READY);
        Task skipped = base.skipForNow();
        check("skipping has no forecast outcome or penalty score", skipped.status() == Status.SKIPPED
                && skipped.brierScore().isEmpty());
        check("a skipped task can be brought back", skipped.bringBack().status() == Status.READY);
        check("an on-time completion scores the saved forecast", close(base.complete(8).brierScore().orElseThrow(), 0.09));
        Task late = task("late", 10, 0.70).complete(13);
        check("late completion remains completed and resolves the timebox forecast as missed",
                late.status() == Status.DONE && !late.completedWithinTimebox() && close(late.brierScore().orElseThrow(), 0.49));
        check("manual forecast revisions append without overwriting earlier estimates",
                base.reviseForecast(0.80, "new constraint", T1).forecasts().size() == 2);
        expect("probabilities outside the unit interval are rejected", IllegalArgumentException.class,
                () -> task("bad", 10, 1.01));
        expect("NaN probability is rejected", IllegalArgumentException.class,
                () -> new ForecastSnapshot(T0, Double.NaN, "basis"));
        expect("forecast timestamps must increase", IllegalArgumentException.class,
                () -> base.reviseForecast(0.6, "basis", T0));
        expect("visible finish condition is required", IllegalArgumentException.class,
                () -> Task.create("blank", "task", "", " ", Category.WORK, 5, null, "", T0));
        expect("timebox must be positive", IllegalArgumentException.class,
                () -> Task.create("zero", "task", "", "done", Category.WORK, 0, null, "", T0));
        Summary summary = summarize(List.of(base.complete(8), task("skip", 5, null).skipForNow()));
        check("summary reports only forecasted completed tasks; skip stays unscored",
                summary.resolvedForecastTasks() == 1 && summary.skippedTasks() == 1
                        && close(summary.completionRate(), 1.0));
        check("one resolved forecast is not called a calibration trend", !summary.enoughForCalibrationTrend());
        Task noForecast = task("none", 5, null).complete(4);
        check("forecast remains optional", noForecast.brierScore().isEmpty()
                && summarize(List.of(noForecast)).meanBrierScore().isEmpty());
        check("completion rate uses only tasks with resolved forecasts", close(
                summarize(List.of(task("forecasted", 5, 0.5).complete(4), noForecast)).completionRate(), 1.0));
        check("shortest-task suggestion does not start the task",
                shortestOpenTimebox(List.of(task("long", 20, null), task("short", 5, null))).orElseThrow() == 5
                        && task("still-open", 5, null).status() == Status.READY);
        persistenceRoundTrip();
        System.out.println(passed + " GentleRoutine checks passed.");
    }

    private static void persistenceRoundTrip() throws IOException {
        Path directory = Files.createTempDirectory("gentle-routine-check-");
        Path file = directory.resolve("private-routines.properties");
        try {
            Task task = new Task("unicode", "Eine kleine Aufgabe 🙂", "Kontext mit Umlaut ä",
                    "sichtbares Ergebnis", Category.LEARNING, 15, Status.READY,
                    List.of(new ForecastSnapshot(T0, 0.65, "freiwillige Schätzung")), null);
            GentleRoutineStore.save(file, List.of(task));
            List<Task> loaded = GentleRoutineStore.load(file);
            check("private local file round-trips text and forecast data", loaded.equals(List.of(task)));
        } finally {
            Files.deleteIfExists(file);
            Files.deleteIfExists(directory);
        }
    }

    private static Task task(String id, int minutes, Double probability) {
        return Task.create(id, "small step", "current context", "one next action is written",
                Category.WORK, minutes, probability, probability == null ? "" : "initial estimate", T0);
    }

    private static void check(String name, boolean condition) {
        if (!condition) throw new AssertionError("FAIL " + name);
        passed++;
        System.out.println("PASS " + name);
    }

    private static void expect(String name, Class<? extends Throwable> expected, Runnable action) {
        try {
            action.run();
        } catch (Throwable ex) {
            if (expected.isInstance(ex)) {
                passed++;
                System.out.println("PASS " + name);
                return;
            }
            throw new AssertionError("FAIL " + name + ": wrong exception " + ex, ex);
        }
        throw new AssertionError("FAIL " + name + ": expected " + expected.getSimpleName());
    }

    private static boolean close(double actual, double expected) { return Math.abs(actual - expected) < 1e-10; }
    private static final Instant T0 = Instant.parse("2026-12-23T00:00:00Z");
    private static final Instant T1 = Instant.parse("2026-12-23T01:00:00Z");
}
