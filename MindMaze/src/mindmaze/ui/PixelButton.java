package mindmaze.ui;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.List;
import mindmaze.core.GameConfig;
import mindmaze.core.GameRenderer;
import mindmaze.core.SoundManager;

/** A clickable pixel-art button with a hover glow animation. The action is a Runnable (code to run on click). */
public class PixelButton {

    private final Rectangle bounds;
    private String label;
    private final Runnable action;
    private boolean enabled = true;
    private boolean hovered;
    private double glow;
    private Color accent = GameConfig.PURPLE;

    public PixelButton(String label, int x, int y, int width, int height, Runnable action) {
        this.label = label;
        this.bounds = new Rectangle(x, y, width, height);
        this.action = action;
    }

    public PixelButton accent(Color accent) {
        this.accent = accent;
        return this;
    }

    public String getLabel() { return label; }
    public void setLabel(String label) { this.label = label; }
    public boolean isEnabled() { return enabled; }
    public void setEnabled(boolean enabled) { this.enabled = enabled; }
    public void setHovered(boolean hovered) { this.hovered = hovered; }
    public boolean contains(int x, int y) { return bounds.contains(x, y); }

    public void update(double dt) {
        glow = hovered && enabled ? Math.min(1, glow + dt * 8) : Math.max(0, glow - dt * 8);
    }

    /** Plays the click sound and runs the action (only if the button is enabled). */
    public void activate() {
        if (enabled) {
            SoundManager.getInstance().play(SoundManager.Sfx.CLICK);
            action.run();
        }
    }

    public void draw(Graphics2D g) {
        GameRenderer.drawButton(g, bounds, label, glow, enabled, accent);
    }

    /** A list of buttons that can be used with BOTH the mouse and the keyboard (arrows/W/S + Enter). */
    public static class ButtonGroup {

        private final List<PixelButton> buttons = new ArrayList<>();
        private int selected;

        public void add(PixelButton button) { buttons.add(button); }

        public PixelButton get(int index) { return buttons.get(index); }

        public void update(double dt) {
            for (int i = 0; i < buttons.size(); i++) {
                buttons.get(i).setHovered(i == selected);
                buttons.get(i).update(dt);
            }
        }

        public void mouseMoved(int x, int y) {
            for (int i = 0; i < buttons.size(); i++) {
                if (buttons.get(i).isEnabled() && buttons.get(i).contains(x, y)) {
                    selected = i;
                }
            }
        }

        public boolean mousePressed(int x, int y) {
            for (PixelButton button : buttons) {
                if (button.isEnabled() && button.contains(x, y)) {
                    button.activate();
                    return true;
                }
            }
            return false;
        }

        public boolean keyPressed(int keyCode) {
            switch (keyCode) {
                case KeyEvent.VK_UP:
                case KeyEvent.VK_W:
                case KeyEvent.VK_LEFT:
                case KeyEvent.VK_A:
                    move(-1);
                    return true;
                case KeyEvent.VK_DOWN:
                case KeyEvent.VK_S:
                case KeyEvent.VK_RIGHT:
                case KeyEvent.VK_D:
                    move(1);
                    return true;
                case KeyEvent.VK_ENTER:
                case KeyEvent.VK_SPACE:
                    buttons.get(selected).activate();
                    return true;
                default:
                    return false;
            }
        }

        /** Moves the selection, skipping disabled buttons. */
        private void move(int step) {
            for (int tries = 0; tries < buttons.size(); tries++) {
                selected = Math.floorMod(selected + step, buttons.size());
                if (buttons.get(selected).isEnabled()) {
                    return;
                }
            }
        }

        public void select(int index) { selected = Math.max(0, Math.min(buttons.size() - 1, index)); }

        public void draw(Graphics2D g) {
            for (PixelButton button : buttons) {
                button.draw(g);
            }
        }
    }
}
