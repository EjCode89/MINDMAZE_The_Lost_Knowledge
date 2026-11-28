package mindmaze.progress;

import java.util.Properties;

// PLAYER SETTINGS
public class Settings implements Saveable {

    private boolean soundEnabled = true;
    private int volume = 70;          // 0 - 100
    private boolean fullscreen = false;

    public boolean isSoundEnabled() { return soundEnabled; }
    public void setSoundEnabled(boolean soundEnabled) { this.soundEnabled = soundEnabled; }

    public int getVolume() { return volume; }

    public void setVolume(int volume) { this.volume = Math.max(0, Math.min(100, volume)); }

    public boolean isFullscreen() { return fullscreen; }
    public void setFullscreen(boolean fullscreen) { this.fullscreen = fullscreen; }

    public void restoreDefaults() {
        soundEnabled = true;
        volume = 70;
        fullscreen = false;
    }

    @Override
    public void writeTo(Properties data) {
        data.setProperty("settings.sound", String.valueOf(soundEnabled));
        data.setProperty("settings.volume", String.valueOf(volume));
        data.setProperty("settings.fullscreen", String.valueOf(fullscreen));
    }

    @Override
    public void readFrom(Properties data) {
        soundEnabled = Saveable.readBoolean(data, "settings.sound", true);
        fullscreen = Saveable.readBoolean(data, "settings.fullscreen", false);
        try {
            setVolume(Saveable.readInt(data, "settings.volume", 0, 100));
        } catch (IllegalArgumentException e) {
            volume = 70;
        }
    }
}
