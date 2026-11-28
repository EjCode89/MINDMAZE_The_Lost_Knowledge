package mindmaze.ui;

import java.awt.Color;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.event.KeyEvent;
import java.util.List;
import mindmaze.core.GameConfig;
import mindmaze.core.GameRenderer;
import mindmaze.ui.PixelButton.ButtonGroup;

/** A Yes / No pop-up. While it is visible, the screen below should send all input to it. */
public class ConfirmDialog {

    private static final int W = 270;
    private static final int H = 96;

    private final String message;
    private final ButtonGroup buttons = new ButtonGroup();
    private boolean visible;

    public ConfirmDialog(String message, Runnable onYes, Runnable onNo) {
        this.message = message;
        int x = (GameConfig.WIDTH - W) / 2;
        int y = (GameConfig.HEIGHT - H) / 2;
        buttons.add(new PixelButton("YES", x + 30, y + H - 32, 90, 22, () -> {
            visible = false;
            onYes.run();
        }).accent(GameConfig.GREEN));
        buttons.add(new PixelButton("NO", x + W - 120, y + H - 32, 90, 22, () -> {
            visible = false;
            onNo.run();
        }).accent(GameConfig.RED));
    }

    public boolean isVisible() { return visible; }

    /** Opens the dialog with "NO" pre-selected, so an accidental Enter never destroys progress. */
    public void show() {
        visible = true;
        buttons.select(1);
    }

    public void hide() { visible = false; }

    public void update(double dt) { buttons.update(dt); }

    public void mouseMoved(int x, int y) { buttons.mouseMoved(x, y); }

    public void mousePressed(int x, int y) { buttons.mousePressed(x, y); }

    public void keyPressed(int keyCode) {
        if (keyCode == KeyEvent.VK_ESCAPE) {
            buttons.get(1).activate();
        } else if (keyCode == KeyEvent.VK_Y) {
            buttons.get(0).activate();
        } else if (keyCode == KeyEvent.VK_N) {
            buttons.get(1).activate();
        } else {
            buttons.keyPressed(keyCode);
        }
    }

    public void draw(Graphics2D g) {
        g.setColor(new Color(0, 0, 0, 150));
        g.fillRect(0, 0, GameConfig.WIDTH, GameConfig.HEIGHT);
        int x = (GameConfig.WIDTH - W) / 2;
        int y = (GameConfig.HEIGHT - H) / 2;
        GameRenderer.drawPanel(g, x, y, W, H, GameConfig.NIGHT, GameConfig.GOLD);
        FontMetrics fm = g.getFontMetrics(GameConfig.FONT_BODY);
        List<String> lines = GameRenderer.wrapText(fm, message, W - 24);
        int ty = y + 20;
        for (String line : lines) {
            GameRenderer.drawTextCentered(g, line, x + W / 2, ty, GameConfig.FONT_BODY, GameConfig.CREAM);
            ty += 14;
        }
        buttons.draw(g);
    }
}
