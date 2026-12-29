package matrixgame.learning.quest;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.Instant;

/** Append-only local high-score history; no network upload and no personal data beyond a chosen nickname. */
public final class HighScoreStore {
    private HighScoreStore() { }

    public static Path defaultPath() {
        return Path.of(System.getProperty("user.home"), ".matrixgame", "condition-quest-highscores.jsonl");
    }

    public static void append(Path file, String nickname, String gameId, int score, long elapsedMillis) throws IOException {
        if (nickname == null || nickname.isBlank()) throw new IllegalArgumentException("Nickname must not be blank");
        if (gameId == null || gameId.isBlank()) throw new IllegalArgumentException("gameId must not be blank");
        if (elapsedMillis < 0) throw new IllegalArgumentException("elapsedMillis must be non-negative");
        Path parent = file.toAbsolutePath().getParent();
        if (parent != null) Files.createDirectories(parent);
        String line = "{\"timestamp\":\"" + Instant.now() + "\",\"nickname\":\"" + escape(nickname)
                + "\",\"gameId\":\"" + escape(gameId) + "\",\"score\":" + score
                + ",\"elapsedMillis\":" + elapsedMillis + "}" + System.lineSeparator();
        Files.writeString(file, line, StandardCharsets.UTF_8, StandardOpenOption.CREATE, StandardOpenOption.APPEND);
    }

    private static String escape(String text) {
        return text.replace("\\", "\\\\").replace("\"", "\\\"")
                .replace("\r", "\\r").replace("\n", "\\n").replace("\t", "\\t");
    }
}
