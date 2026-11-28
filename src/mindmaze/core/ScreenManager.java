package mindmaze.core;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import mindmaze.core.GameState.NotificationListener;
import mindmaze.ui.AchievementsScreen;
import mindmaze.ui.BossBattleScreen;
import mindmaze.ui.CharacterSelectionScreen;
import mindmaze.ui.FloatingIslandScreen;
import mindmaze.ui.InventoryScreen;
import mindmaze.ui.LessonScreen;
import mindmaze.ui.LoadingScreen;
import mindmaze.ui.MainMenuScreen;
import mindmaze.ui.SettingsScreen;
import mindmaze.ui.TrackSelectionScreen;
import mindmaze.ui.WorldScreen;

// MANAGES THE GAME'S SCREENS AND TRANSITIONS
public class ScreenManager implements NotificationListener {

    private final Map<ScreenId, AbstractScreen> screens = new EnumMap<>(ScreenId.class);
    private final GameState state;
    private final DisplayController display;
    private final ToastManager toasts = new ToastManager();
    private InputHandler input;

    private ScreenId currentId = ScreenId.LOADING;
    private ScreenId previousId = ScreenId.MAIN_MENU;
    private ScreenId pendingId;
    private double fade;                 
    private int fadeDirection;         
    private Color fadeColor = GameConfig.INK;
    private static final double FADE_SPEED = 10;   

    public ScreenManager(GameState state, DisplayController display) {
        this.state = state;
        this.display = display;
        state.setNotificationListener(this);
        screens.put(ScreenId.LOADING, new LoadingScreen(this, state));
        screens.put(ScreenId.MAIN_MENU, new MainMenuScreen(this, state));
        screens.put(ScreenId.CHARACTER_SELECT, new CharacterSelectionScreen(this, state));
        screens.put(ScreenId.FLOATING_ISLAND, new FloatingIslandScreen(this, state));
        screens.put(ScreenId.TRACK_SELECT, new TrackSelectionScreen(this, state));
        screens.put(ScreenId.WORLD, new WorldScreen(this, state));
        screens.put(ScreenId.LESSON, new LessonScreen(this, state));
        screens.put(ScreenId.BOSS_BATTLE, new BossBattleScreen(this, state));
        screens.put(ScreenId.INVENTORY, new InventoryScreen(this, state));
        screens.put(ScreenId.SETTINGS, new SettingsScreen(this, state));
        screens.put(ScreenId.ACHIEVEMENTS, new AchievementsScreen(this, state));
        screens.get(currentId).onEnter();
    }

    public void setInput(InputHandler input) { this.input = input; }
    public InputHandler getInput() { return input; }
    public boolean hasScreen(ScreenId id) { return screens.containsKey(id); }

    public void switchTo(ScreenId id) { switchTo(id, GameConfig.INK); }

    public void switchTo(ScreenId id, Color color) {
        if (!screens.containsKey(id) || fadeDirection != 0) {
            return;
        }
        pendingId = id;
        fadeColor = color;
        fadeDirection = 1;
    }

    // RETURNS TO PREVIOUS SCREEN
    public void goBack() { switchTo(previousId); }

    // ACCESSORS
    public ScreenId getCurrentId() { return currentId; }

    public void showMessage(NotificationListener.Kind kind, String title, String detail) { onNotify(kind, title, detail); }

    @Override
    public void onNotify(Kind kind, String title, String detail) { toasts.push(kind, title, detail); }

    // APPLIES SETTINGS (SOUND, FULLSCREEN)
    public void applySettings() {
        SoundManager.getInstance().configure(state.getSettings().isSoundEnabled(), state.getSettings().getVolume());
        display.setFullscreen(state.getSettings().isFullscreen());
    }

    public void quitGame() { display.exitGame(); }

    // FRAME LOOP
    public void update(double dt) {
        toasts.update(dt);
        if (fadeDirection == 1) {
            fade += dt * FADE_SPEED;
            if (fade >= 1) {
                fade = 1;
                screens.get(currentId).onExit();
                previousId = currentId;
                currentId = pendingId;
                screens.get(currentId).onEnter();
                fadeDirection = -1;
            }
        } else if (fadeDirection == -1) {
            fade -= dt * FADE_SPEED;
            if (fade <= 0) {
                fade = 0;
                fadeDirection = 0;
            }
        }
        screens.get(currentId).update(dt);
    }

    public void render(Graphics2D g) {
        screens.get(currentId).render(g);
        toasts.draw(g);
        if (fade > 0) {
            g.setColor(GameRenderer.withAlpha(fadeColor, (int) (fade * 255)));
            g.fillRect(0, 0, GameConfig.WIDTH, GameConfig.HEIGHT);
        }
    }

    // INPUT HANDLING
    public void keyPressed(int keyCode) {
        if (keyCode == KeyEvent.VK_F11) {
            state.getSettings().setFullscreen(!display.isFullscreen());
            state.saveSettings();
            applySettings();
            return;
        }
        if (fadeDirection != 1) {
            screens.get(currentId).keyPressed(keyCode);
        }
    }

    public void keyTyped(char c) {
        if (fadeDirection != 1) {
            screens.get(currentId).keyTyped(c);
        }
    }

    public void mouseMoved(int x, int y) {
        if (fadeDirection != 1) {
            screens.get(currentId).mouseMoved(x, y);
        }
    }

    public void mousePressed(int x, int y) {
        if (fadeDirection != 1) {
            screens.get(currentId).mousePressed(x, y);
        }
    }

    public void mouseWheel(int rotation) {
        if (fadeDirection != 1) {
            screens.get(currentId).mouseWheel(rotation);
        }
    }

    // TOAST NOTIFICATIONS
    private static class ToastManager {

        private static final double LIFETIME = 3.4;
        private static final int WIDTH = 250;
        private static final int HEIGHT = 32;
        private static final int MAX_VISIBLE = 3;

        private static class Toast {
            final String title;
            final String detail;
            final Color color;
            double age;

            Toast(String title, String detail, Color color) {
                this.title = title;
                this.detail = detail;
                this.color = color;
            }
        }

        private final List<Toast> toasts = new ArrayList<>();

        public void push(NotificationListener.Kind kind, String title, String detail) {
            Color color;
            switch (kind) {
                case ACHIEVEMENT: color = GameConfig.GOLD; break;
                case LEVEL_UP: color = GameConfig.ORANGE; break;
                case SUCCESS: color = GameConfig.GREEN; break;
                case ERROR: color = GameConfig.RED; break;
                default: color = GameConfig.LAVENDER; break;
            }
            toasts.add(new Toast(title, detail == null ? "" : detail, color));
        }

        public void update(double dt) {
            for (int i = toasts.size() - 1; i >= 0; i--) {
                toasts.get(i).age += dt;
                if (toasts.get(i).age > LIFETIME) {
                    toasts.remove(i);
                }
            }
        }

        public void draw(Graphics2D g) {
            int shown = Math.min(MAX_VISIBLE, toasts.size());
            for (int i = 0; i < shown; i++) {
                Toast t = toasts.get(i);
                double slideIn = Math.min(1, t.age / 0.25);
                double slideOut = Math.min(1, (LIFETIME - t.age) / 0.3);
                double slide = Math.min(slideIn, slideOut);
                int x = (GameConfig.WIDTH - WIDTH) / 2;
                int y = 6 + i * (HEIGHT + 4) - (int) ((1 - slide) * (HEIGHT + 10));
                GameRenderer.drawPanel(g, x, y, WIDTH, HEIGHT, GameConfig.NIGHT, t.color);
                GameRenderer.drawText(g, t.title, x + 8, y + 14, GameConfig.FONT_BODY, t.color);
                String detail = GameRenderer.fit(g.getFontMetrics(GameConfig.FONT_SMALL), t.detail, WIDTH - 16);
                GameRenderer.drawText(g, detail, x + 8, y + 26, GameConfig.FONT_SMALL, GameConfig.CREAM);
            }
        }
    }

    // SCREEN IDENTIFIERS AND DISPLAY CONTROLLER
    public enum ScreenId {
        LOADING, MAIN_MENU, CHARACTER_SELECT, FLOATING_ISLAND, TRACK_SELECT, SETTINGS, ACHIEVEMENTS, WORLD, LESSON, BOSS_BATTLE, INVENTORY
    }

    // INTERFACE FOR THE REAL WINDOW
    public interface DisplayController {
        void setFullscreen(boolean fullscreen);
        boolean isFullscreen();
        void exitGame();
    }
}
