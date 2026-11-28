package mindmaze.ui;

import java.awt.Graphics2D;
import java.awt.event.KeyEvent;
import mindmaze.core.AbstractScreen;
import mindmaze.core.GameConfig;
import mindmaze.core.GameRenderer;
import mindmaze.core.GameState;
import mindmaze.core.GameState.NotificationListener;
import mindmaze.core.ScreenManager;
import mindmaze.progress.Settings;
import mindmaze.ui.PixelButton.ButtonGroup;

/** Settings: sound on/off, volume, fullscreen, restore defaults. Every change is applied and saved immediately. */
public class SettingsScreen extends AbstractScreen {

    private final SkyBackground sky = SkyBackground.twilight();
    private final ButtonGroup buttons = new ButtonGroup();
    private final PixelButton soundButton;
    private final PixelButton volumeButton;
    private final PixelButton fullscreenButton;

    public SettingsScreen(ScreenManager screens, GameState state) {
        super(screens, state);
        int x = 130;
        int y = 80;
        soundButton = new PixelButton("", x, y, 220, 24, this::toggleSound).accent(GameConfig.GREEN);
        volumeButton = new PixelButton("", x, y + 30, 220, 24, this::cycleVolume).accent(GameConfig.ORANGE);
        fullscreenButton = new PixelButton("", x, y + 60, 220, 24, this::toggleFullscreen).accent(GameConfig.LAVENDER);
        buttons.add(soundButton);
        buttons.add(volumeButton);
        buttons.add(fullscreenButton);
        buttons.add(new PixelButton("RESTORE DEFAULTS", x, y + 90, 220, 24, this::restoreDefaults).accent(GameConfig.GOLD));
        buttons.add(new PixelButton("BACK", x, y + 120, 220, 24, screens::goBack).accent(GameConfig.RED));
        refreshLabels();
    }

    private void refreshLabels() {
        Settings s = state.getSettings();
        soundButton.setLabel("SOUND EFFECTS: " + (s.isSoundEnabled() ? "ON" : "OFF"));
        volumeButton.setLabel("VOLUME: " + s.getVolume() + "%");
        fullscreenButton.setLabel("FULLSCREEN: " + (s.isFullscreen() ? "ON" : "OFF"));
    }

    private void applyAndSave() {
        screens.applySettings();
        state.saveSettings();
        refreshLabels();
    }

    private void toggleSound() {
        state.getSettings().setSoundEnabled(!state.getSettings().isSoundEnabled());
        applyAndSave();
    }

    private void cycleVolume() {
        int next = (state.getSettings().getVolume() / 25 + 1) * 25;     // 0, 25, 50, 75, 100, then back to 0
        state.getSettings().setVolume(next > 100 ? 0 : next);
        applyAndSave();
    }

    private void toggleFullscreen() {
        state.getSettings().setFullscreen(!state.getSettings().isFullscreen());
        applyAndSave();
    }

    private void restoreDefaults() {
        state.getSettings().restoreDefaults();
        applyAndSave();
        state.notifyPlayer(NotificationListener.Kind.SUCCESS, "Settings restored", "Default settings are active.");
    }

    @Override
    public void onEnter() { refreshLabels(); }

    @Override
    public void update(double dt) {
        buttons.update(dt);
    }

    @Override
    public void keyPressed(int keyCode) {
        if (keyCode == KeyEvent.VK_ESCAPE) {
            screens.goBack();
        } else {
            buttons.keyPressed(keyCode);
        }
    }

    @Override
    public void mouseMoved(int x, int y) { buttons.mouseMoved(x, y); }

    @Override
    public void mousePressed(int x, int y) { buttons.mousePressed(x, y); }

    @Override
    public void render(Graphics2D g) {
        sky.draw(g);
        GameRenderer.drawPanel(g, 110, 40, 260, 200, GameConfig.NIGHT, GameConfig.LAVENDER);
        GameRenderer.drawTextCentered(g, "SETTINGS", 240, 64, GameConfig.FONT_HEADING, GameConfig.GOLD);
        buttons.draw(g);
        GameRenderer.drawTextCentered(g, "F11 also toggles fullscreen", 240, 235, GameConfig.FONT_SMALL, GameConfig.LAVENDER);
    }
}
