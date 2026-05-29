package tetris.persistence;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Локальное хранилище рекорда в JSON-файле.
 */
public class HighScoreStorage {
    private static final Pattern HIGH_SCORE_PATTERN = Pattern.compile("\\\"highScore\\\"\\s*:\\s*(\\d+)");

    private final Path filePath;

    public HighScoreStorage() {
        this(Path.of(System.getProperty("user.home"), ".classic-tetris", "highscore.json"));
    }

    public HighScoreStorage(Path filePath) {
        this.filePath = filePath;
    }

    /**
     * Загружает рекорд. Если файла нет или он поврежден, возвращает 0.
     */
    public int loadHighScore() {
        if (!Files.exists(filePath)) {
            return 0;
        }
        try {
            String json = Files.readString(filePath, StandardCharsets.UTF_8);
            Matcher matcher = HIGH_SCORE_PATTERN.matcher(json);
            if (matcher.find()) {
                return Integer.parseInt(matcher.group(1));
            }
        } catch (IOException | NumberFormatException ignored) {
            // При ошибке чтения игра продолжает работу с нулевым рекордом.
        }
        return 0;
    }

    /**
     * Сохраняет новый рекорд в JSON-файле пользователя.
     */
    public void saveHighScore(int highScore) {
        try {
            Files.createDirectories(filePath.getParent());
            String updatedAt = LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME);
            String json = "{\n" +
                    "  \"highScore\": " + highScore + ",\n" +
                    "  \"updatedAt\": \"" + updatedAt + "\"\n" +
                    "}\n";
            Files.writeString(filePath, json, StandardCharsets.UTF_8);
        } catch (IOException ignored) {
            // Ошибка записи не должна останавливать игровой процесс.
        }
    }

    public Path getFilePath() {
        return filePath;
    }
}
