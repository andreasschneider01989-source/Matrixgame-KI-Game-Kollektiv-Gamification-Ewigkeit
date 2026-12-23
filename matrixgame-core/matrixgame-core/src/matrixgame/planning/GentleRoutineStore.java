package matrixgame.planning;

import static matrixgame.planning.GentleRoutine.*;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.Objects;
import java.util.Properties;

/** Local-only storage for routine data. It has no network or cloud code. */
public final class GentleRoutineStore {
    private static final String VERSION = "1";

    private GentleRoutineStore() {}

    public static Path defaultPath() {
        return Path.of(System.getProperty("user.home"), ".matrixgame", "gentle-routines.properties");
    }

    public static List<Task> load(Path path) throws IOException {
        Objects.requireNonNull(path, "path");
        if (!Files.exists(path)) return List.of();
        Properties properties = new Properties();
        try (BufferedReader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            properties.load(reader);
        }
        if (!VERSION.equals(properties.getProperty("version"))) {
            throw new IOException("unsupported routine file version");
        }
        int count = parseInt(properties, "task.count");
        if (count < 0 || count > 10_000) throw new IOException("invalid task count");
        List<Task> tasks = new ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            String prefix = "task." + i + ".";
            int forecastCount = parseInt(properties, prefix + "forecast.count");
            if (forecastCount < 0 || forecastCount > 10_000) throw new IOException("invalid forecast count");
            List<ForecastSnapshot> forecasts = new ArrayList<>(forecastCount);
            for (int j = 0; j < forecastCount; j++) {
                String forecastPrefix = prefix + "forecast." + j + ".";
                forecasts.add(new ForecastSnapshot(
                        Instant.parse(required(properties, forecastPrefix + "at")),
                        Double.parseDouble(required(properties, forecastPrefix + "probability")),
                        decode(required(properties, forecastPrefix + "basis"))));
            }
            String actualText = properties.getProperty(prefix + "actual", "");
            Integer actual = actualText.isBlank() ? null : Integer.valueOf(actualText);
            try {
                tasks.add(new Task(decode(required(properties, prefix + "id")),
                        decode(required(properties, prefix + "title")),
                        decode(properties.getProperty(prefix + "context", "")),
                        decode(required(properties, prefix + "doneMeans")),
                        Category.valueOf(required(properties, prefix + "category")),
                        parseInt(properties, prefix + "timebox"),
                        Status.valueOf(required(properties, prefix + "status")),
                        forecasts, actual));
            } catch (IllegalArgumentException ex) {
                throw new IOException("invalid task record " + i, ex);
            }
        }
        return List.copyOf(tasks);
    }

    public static void save(Path path, List<Task> tasks) throws IOException {
        Objects.requireNonNull(path, "path");
        Objects.requireNonNull(tasks, "tasks");
        Properties properties = new Properties();
        properties.setProperty("version", VERSION);
        properties.setProperty("task.count", Integer.toString(tasks.size()));
        for (int i = 0; i < tasks.size(); i++) {
            Task task = tasks.get(i);
            String prefix = "task." + i + ".";
            properties.setProperty(prefix + "id", encode(task.id()));
            properties.setProperty(prefix + "title", encode(task.title()));
            properties.setProperty(prefix + "context", encode(task.context()));
            properties.setProperty(prefix + "doneMeans", encode(task.doneMeans()));
            properties.setProperty(prefix + "category", task.category().name());
            properties.setProperty(prefix + "timebox", Integer.toString(task.timeboxMinutes()));
            properties.setProperty(prefix + "status", task.status().name());
            properties.setProperty(prefix + "actual", task.actualMinutes() == null ? "" : task.actualMinutes().toString());
            properties.setProperty(prefix + "forecast.count", Integer.toString(task.forecasts().size()));
            for (int j = 0; j < task.forecasts().size(); j++) {
                ForecastSnapshot forecast = task.forecasts().get(j);
                String forecastPrefix = prefix + "forecast." + j + ".";
                properties.setProperty(forecastPrefix + "at", forecast.recordedAt().toString());
                properties.setProperty(forecastPrefix + "probability", Double.toString(forecast.probability()));
                properties.setProperty(forecastPrefix + "basis", encode(forecast.basis()));
            }
        }
        Path absolute = path.toAbsolutePath();
        Path parent = absolute.getParent();
        Files.createDirectories(parent);
        Path temporary = Files.createTempFile(parent, "gentle-routines-", ".tmp");
        try {
            try (BufferedWriter writer = Files.newBufferedWriter(temporary, StandardCharsets.UTF_8)) {
                properties.store(writer, "Private local routine data. Not uploaded by the app.");
            }
            try {
                Files.move(temporary, absolute, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException ex) {
                Files.move(temporary, absolute, StandardCopyOption.REPLACE_EXISTING);
            }
        } finally {
            Files.deleteIfExists(temporary);
        }
    }

    private static String encode(String text) {
        return Base64.getUrlEncoder().withoutPadding().encodeToString(text.getBytes(StandardCharsets.UTF_8));
    }

    private static String decode(String encoded) {
        return new String(Base64.getUrlDecoder().decode(encoded), StandardCharsets.UTF_8);
    }

    private static String required(Properties properties, String key) throws IOException {
        String value = properties.getProperty(key);
        if (value == null || value.isBlank()) throw new IOException("missing property: " + key);
        return value;
    }

    private static int parseInt(Properties properties, String key) throws IOException {
        try {
            return Integer.parseInt(required(properties, key));
        } catch (NumberFormatException ex) {
            throw new IOException("invalid integer property: " + key, ex);
        }
    }
}
