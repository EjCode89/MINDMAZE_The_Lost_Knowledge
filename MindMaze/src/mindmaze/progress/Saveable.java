package mindmaze.progress;

import java.util.Properties;

/**
 * ABSTRACTION: anything that can be written to / read from the save file implements this interface.
 * The save file is a simple key=value text file (java.util.Properties).
 * The static helper methods validate values so a damaged save file is detected instead of crashing the game.
 */
public interface Saveable {

    void writeTo(Properties data);
    void readFrom(Properties data);

    static String readString(Properties data, String key) {
        String value = data.getProperty(key);
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Missing save value: " + key);
        }
        return value.trim();
    }

    static int readInt(Properties data, String key, int min, int max) {
        String text = readString(data, key);
        try {
            int value = Integer.parseInt(text);
            if (value < min || value > max) {
                throw new IllegalArgumentException("Value out of range for " + key + ": " + value);
            }
            return value;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Not a number for " + key + ": " + text);
        }
    }

    static boolean readBoolean(Properties data, String key, boolean fallback) {
        String value = data.getProperty(key);
        return value == null ? fallback : Boolean.parseBoolean(value.trim());
    }
}
