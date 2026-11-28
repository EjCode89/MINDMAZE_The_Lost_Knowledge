package mindmaze.ui;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.event.KeyEvent;
import mindmaze.core.GameConfig;
import mindmaze.core.GameRenderer;
import mindmaze.core.ScreenManager;
import mindmaze.core.ScreenManager.ScreenId;
import mindmaze.ui.PixelButton.ButtonGroup;

/** The pause menu. While it is open the WorldScreen stops updating the world, so the game is really paused. */
public class PauseMenu {

    private final ButtonGroup buttons = new ButtonGroup();
    private boolean open;

    public PauseMenu(ScreenManager screens, Runnable onExitWorld, Runnable onMainMenu) {
        int x = (GameConfig.WIDTH - 160) / 2;
        int y = 66;
        buttons.add(new PixelButton("CONTINUE", x, y, 160, 24, this::close).accent(GameConfig.GREEN));
        buttons.add(new PixelButton("INVENTORY", x, y + 28, 160, 24, () -> screens.switchTo(ScreenId.INVENTORY)).accent(GameConfig.ORANGE));
        buttons.add(new PixelButton("SETTINGS", x, y + 56, 160, 24, () -> screens.switchTo(ScreenId.SETTINGS)).accent(GameConfig.LAVENDER));
        buttons.add(new PixelButton("ACHIEVEMENTS", x, y + 84, 160, 24, () -> screens.switchTo(ScreenId.ACHIEVEMENTS)).accent(GameConfig.GOLD));
        buttons.add(new PixelButton("EXIT WORLD", x, y + 112, 160, 24, onExitWorld).accent(GameConfig.ORANGE));
        buttons.add(new PixelButton("MAIN MENU", x, y + 140, 160, 24, onMainMenu).accent(GameConfig.RED));
    }

    public boolean isOpen() { return open; }

    public void open() {
        open = true;
        buttons.select(0);
    }

    public void close() { open = false; }

    public void update(double dt) { buttons.update(dt); }

    public void keyPressed(int keyCode) {
        if (keyCode == KeyEvent.VK_ESCAPE) {
            close();
        } else {
            buttons.keyPressed(keyCode);
        }
    }

    public void mouseMoved(int x, int y) { buttons.mouseMoved(x, y); }

    public void mousePressed(int x, int y) { buttons.mousePressed(x, y); }

    public void draw(Graphics2D g) {
        g.setColor(new Color(0, 0, 0, 150));
        g.fillRect(0, 0, GameConfig.WIDTH, GameConfig.HEIGHT);
        GameRenderer.drawPanel(g, 150, 28, 180, 210, GameConfig.NIGHT, GameConfig.LAVENDER);
        GameRenderer.drawTextCentered(g, "PAUSED", 240, 52, GameConfig.FONT_HEADING, GameConfig.GOLD);
        buttons.draw(g);
    }
}
