package mindmaze.ui;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.event.KeyEvent;
import mindmaze.core.AbstractScreen;
import mindmaze.core.AssetManager;
import mindmaze.core.GameConfig;
import mindmaze.core.GameRenderer;
import mindmaze.core.GameState;
import mindmaze.core.ScreenManager;
import mindmaze.core.ScreenManager.ScreenId;

/** SCREEN 1: animated title screen with a loading bar. The loading steps do real work (building sprites, checking saves). */
public class LoadingScreen extends AbstractScreen {

    private static final double DURATION = 3.6;
    private static final String[] MESSAGES = {
            "Painting pixel sprites...",
            "Growing floating islands...",
            "Summoning friendly NPCs...",
            "Checking your save data...",
            "Opening the magic portal..."
    };

    private final SkyBackground sky = SkyBackground.dusk();
    private double elapsed;
    private int stepsDone;
    private boolean finished;

    public LoadingScreen(ScreenManager screens, GameState state) {
        super(screens, state);
    }

    @Override
    public void onEnter() {
        elapsed = 0;
        stepsDone = 0;
        finished = false;
    }

    @Override
    public void update(double dt) {
        elapsed += dt;
        int stepsDue = Math.min(MESSAGES.length, (int) (elapsed / DURATION * MESSAGES.length));
        while (stepsDone < stepsDue) {
            runStep(stepsDone);
            stepsDone++;
        }
        if (!finished && elapsed >= DURATION) {
            finished = true;
            screens.switchTo(ScreenId.MAIN_MENU);
        }
    }

    private void runStep(int step) {
        switch (step) {
            case 0:
                AssetManager.getInstance().preloadCharacters();
                break;
            case 1:
                AssetManager.getInstance().preloadTiles();
                break;
            case 2:
                AssetManager.getInstance().preloadNpcs();
                break;
            case 3:
                state.refreshSaveInfo();
                break;
            default:
                break;                      // step 4 is just for the story :)
        }
    }

    @Override
    public void keyPressed(int keyCode) {
        if (keyCode == KeyEvent.VK_ENTER || keyCode == KeyEvent.VK_SPACE) {
            elapsed = DURATION;             // skip the wait
        }
    }

    @Override
    public void mousePressed(int x, int y) { elapsed = DURATION; }

    @Override
    public void render(Graphics2D g) {
        sky.draw(g);
        SkyBackground.drawMiniIsland(g, 70, 170, 96, 1);
        SkyBackground.drawMiniIsland(g, 410, 150, 110, 2);
        SkyBackground.drawMiniIsland(g, 425, 232, 50, 3);

        int titleY = 82;
        GameRenderer.drawOutlinedTextCentered(g, GameConfig.GAME_TITLE, GameConfig.WIDTH / 2, titleY,
                GameConfig.FONT_TITLE, GameConfig.GOLD, GameConfig.INK);
        GameRenderer.drawOutlinedTextCentered(g, GameConfig.GAME_SUBTITLE, GameConfig.WIDTH / 2, titleY + 24,
                GameConfig.FONT_HEADING, GameConfig.CREAM, GameConfig.INK);

        // progress bar made of little blocks
        double progress = Math.min(1, elapsed / DURATION);
        int barX = 110, barY = 196, barW = 260, barH = 14;
        GameRenderer.drawPanel(g, barX - 4, barY - 4, barW + 8, barH + 8, GameConfig.NIGHT, GameConfig.LAVENDER);
        int blocks = (int) (barW / 8 * progress);
        for (int i = 0; i < blocks; i++) {
            g.setColor(GameRenderer.lerp(new Color(0xFF9B3D), new Color(0xFFD45E), i / (double) (barW / 8)));
            g.fillRect(barX + i * 8, barY, 7, barH);
        }
        String message = MESSAGES[Math.min(MESSAGES.length - 1, (int) (progress * MESSAGES.length))];
        GameRenderer.drawTextCentered(g, message, GameConfig.WIDTH / 2, barY + 32, GameConfig.FONT_BODY, GameConfig.CREAM);
        GameRenderer.drawTextCentered(g, (int) (progress * 100) + "%", GameConfig.WIDTH / 2, barY + 11,
                GameConfig.FONT_SMALL, GameConfig.CREAM);
        GameRenderer.drawTextCentered(g, "Press ENTER to skip", GameConfig.WIDTH / 2, GameConfig.HEIGHT - 8,
                GameConfig.FONT_SMALL, GameConfig.LAVENDER);
    }
}
