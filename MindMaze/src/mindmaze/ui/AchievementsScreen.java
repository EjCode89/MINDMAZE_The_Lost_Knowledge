package mindmaze.ui;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.event.KeyEvent;
import java.util.List;
import mindmaze.core.AbstractScreen;
import mindmaze.core.GameConfig;
import mindmaze.core.GameRenderer;
import mindmaze.core.GameState;
import mindmaze.core.ScreenManager;
import mindmaze.progress.AchievementManager.Achievement;

/** Shows all 12 achievements, locked ones greyed out. */
public class AchievementsScreen extends AbstractScreen {

    private final SkyBackground sky = SkyBackground.twilight();
    private final PixelButton back;

    public AchievementsScreen(ScreenManager screens, GameState state) {
        super(screens, state);
        back = new PixelButton("BACK", 10, 246, 70, 20, screens::goBack).accent(GameConfig.RED);
    }

    @Override
    public void update(double dt) {
        back.setHovered(true);
        back.update(dt);
    }

    @Override
    public void keyPressed(int keyCode) {
        if (keyCode == KeyEvent.VK_ESCAPE || keyCode == KeyEvent.VK_ENTER) {
            screens.goBack();
        }
    }

    @Override
    public void mousePressed(int x, int y) {
        if (back.contains(x, y)) {
            back.activate();
        }
    }

    @Override
    public void render(Graphics2D g) {
        sky.draw(g);
        List<Achievement> list = state.getAchievements().getAll();
        GameRenderer.drawOutlinedTextCentered(g, "ACHIEVEMENTS  " + state.getAchievements().getUnlockedCount() + "/" + list.size(),
                240, 28, GameConfig.FONT_HEADING, GameConfig.GOLD, GameConfig.INK);
        for (int i = 0; i < list.size(); i++) {
            Achievement a = list.get(i);
            int x = 10 + (i % 2) * 234;
            int y = 44 + (i / 2) * 33;
            boolean open = a.isUnlocked();
            GameRenderer.drawPanel(g, x, y, 226, 30, open ? new Color(0x4A2F7A) : new Color(0x26213D),
                    open ? GameConfig.GOLD : new Color(0x4A4566));
            drawTrophy(g, x + 8, y + 7, open);
            GameRenderer.drawText(g, a.getTitle(), x + 30, y + 14, GameConfig.FONT_BODY,
                    open ? GameConfig.GOLD : new Color(0x8D8AA0));
            GameRenderer.drawText(g, a.getDescription(), x + 30, y + 25, GameConfig.FONT_SMALL,
                    open ? GameConfig.CREAM : new Color(0x6A6585));
        }
        back.draw(g);
        GameRenderer.drawText(g, "ESC: back", 90, 260, GameConfig.FONT_SMALL, GameConfig.LAVENDER);
    }

    /** A tiny pixel trophy (gold when unlocked, a grey padlock when locked). */
    private void drawTrophy(Graphics2D g, int x, int y, boolean open) {
        if (open) {
            g.setColor(GameConfig.GOLD);
            g.fillRect(x + 2, y, 8, 6);
            g.fillRect(x, y + 1, 2, 3);
            g.fillRect(x + 10, y + 1, 2, 3);
            g.fillRect(x + 5, y + 6, 2, 3);
            g.fillRect(x + 3, y + 9, 6, 2);
            g.setColor(Color.WHITE);
            g.fillRect(x + 3, y + 1, 1, 3);
        } else {
            g.setColor(new Color(0x6A6585));
            g.fillRect(x + 2, y + 4, 8, 7);
            g.fillRect(x + 3, y, 6, 2);
            g.fillRect(x + 3, y + 1, 1, 4);
            g.fillRect(x + 8, y + 1, 1, 4);
            g.setColor(new Color(0x26213D));
            g.fillRect(x + 5, y + 6, 2, 3);
        }
    }
}
