package mindmaze.progress;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.Properties;
import mindmaze.core.GameState;

// SAVE AND LOADS GAME
public class SaveManager {

    public enum LoadResult { OK, NO_SAVE, CORRUPTED }

    private static final String SALT = "MindMaze-v1";

    private final Path folder = Paths.get("saves");
    private final Path saveFile = folder.resolve("mindmaze-save.properties");
    private final Path brokenFile = folder.resolve("mindmaze-save.corrupted.properties");
    private final Path settingsFile = folder.resolve("settings.properties");
    private String lastError = "";

    public String getLastError() { return lastError; }

    public boolean hasSave() { return Files.exists(saveFile); }

    // GAME SAVE
    // WRITES WHOLE GAME
    public boolean save(GameState state) {
        Properties data = new Properties();
        data.setProperty("save.version", "1");
        state.writeTo(data);
        data.setProperty("save.checksum", checksum(data));
        try {
            Files.createDirectories(folder);
            Path temp = folder.resolve("save.tmp");              
            try (OutputStream out = Files.newOutputStream(temp)) {
                data.store(out, "Mind Maze save file - editing it will corrupt it");
            }
            Files.move(temp, saveFile, StandardCopyOption.REPLACE_EXISTING); 
            return true;
        } catch (IOException e) {
            lastError = e.getMessage();
            return false;
        }
    }

    // LOADS GAME TO CURRENT STATE
    public LoadResult load(GameState state) {
        if (!hasSave()) {
            return LoadResult.NO_SAVE;
        }
        try {
            Properties data = readVerified(saveFile);
            state.readFrom(data);
            return LoadResult.OK;
        } catch (IOException | IllegalArgumentException e) {
            lastError = e.getMessage();
            moveBrokenSaveAside();
            return LoadResult.CORRUPTED;
        }
    }

    public Optional<SaveSummary> peek() {
        if (!hasSave()) {
            return Optional.empty();
        }
        try {
            Properties data = readVerified(saveFile);
            return Optional.of(new SaveSummary(
                    Saveable.readString(data, "player.name"),
                    Saveable.readInt(data, "player.level", 1, ExperienceManager.MAX_LEVEL),
                    Saveable.readString(data, "player.character")));
        } catch (IOException | IllegalArgumentException e) {
            return Optional.empty();
        }
    }

    private Properties readVerified(Path file) throws IOException {
        Properties data = new Properties();
        try (InputStream in = Files.newInputStream(file)) {
            data.load(in);
        }
        String stored = data.getProperty("save.checksum");
        data.remove("save.checksum");
        if (stored == null || !stored.equals(checksum(data))) {
            throw new IllegalArgumentException("The save file failed its integrity check.");
        }
        return data;
    }

    private void moveBrokenSaveAside() {
        try {
            Files.move(saveFile, brokenFile, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException ignored) {
        }
    }

    public Path getBrokenFile() { return brokenFile; }

    private String checksum(Properties data) {
        List<String> keys = new ArrayList<>(data.stringPropertyNames());
        Collections.sort(keys);
        StringBuilder sb = new StringBuilder(SALT);
        for (String key : keys) {
            sb.append('|').append(key).append('=').append(data.getProperty(key));
        }
        return Integer.toHexString(sb.toString().hashCode());
    }

    // SETTINGS

    public void saveSettings(Settings settings) {
        Properties data = new Properties();
        settings.writeTo(data);
        try {
            Files.createDirectories(folder);
            try (OutputStream out = Files.newOutputStream(settingsFile)) {
                data.store(out, "Mind Maze settings");
            }
        } catch (IOException e) {
            lastError = e.getMessage();
        }
    }

    public void loadSettings(Settings settings) {
        if (!Files.exists(settingsFile)) {
            return;
        }
        Properties data = new Properties();
        try (InputStream in = Files.newInputStream(settingsFile)) {
            data.load(in);
            settings.readFrom(data);
        } catch (IOException | IllegalArgumentException e) {
            settings.restoreDefaults();
        }
    }

    public record SaveSummary(String playerName, int level, String characterName) { }
}
