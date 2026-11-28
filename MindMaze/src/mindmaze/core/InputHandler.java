package mindmaze.core;

import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseWheelEvent;
import java.util.HashSet;
import java.util.Set;
import javax.swing.SwingUtilities;

//COLLECTS KEYBOARD AND MOUSE INPUTS
public class InputHandler extends MouseAdapter implements KeyListener {

    private final ScreenManager screens;
    private final GamePanel panel;
    private final Set<Integer> keysDown = new HashSet<>();

    public InputHandler(ScreenManager screens, GamePanel panel) {
        this.screens = screens;
        this.panel = panel;
    }

    public boolean isDown(int keyCode) { return keysDown.contains(keyCode); }

    public boolean isLeft() { return isDown(KeyEvent.VK_A) || isDown(KeyEvent.VK_LEFT); }
    public boolean isRight() { return isDown(KeyEvent.VK_D) || isDown(KeyEvent.VK_RIGHT); }
    public boolean isUp() { return isDown(KeyEvent.VK_W) || isDown(KeyEvent.VK_UP); }
    public boolean isDownKey() { return isDown(KeyEvent.VK_S) || isDown(KeyEvent.VK_DOWN); }

    public void clear() { keysDown.clear(); }

    private static boolean isRepeatable(int code) {
        return code == KeyEvent.VK_LEFT || code == KeyEvent.VK_RIGHT || code == KeyEvent.VK_UP || code == KeyEvent.VK_DOWN
                || code == KeyEvent.VK_PAGE_UP || code == KeyEvent.VK_PAGE_DOWN;
    }

    @Override
    public void keyPressed(KeyEvent e) {
        boolean firstPress = keysDown.add(e.getKeyCode());
        if (firstPress || isRepeatable(e.getKeyCode())) {      
            screens.keyPressed(e.getKeyCode());
        }
    }

    @Override
    public void keyReleased(KeyEvent e) { keysDown.remove(e.getKeyCode()); }

    @Override
    public void keyTyped(KeyEvent e) { screens.keyTyped(e.getKeyChar()); }

    @Override
    public void mouseMoved(MouseEvent e) {
        screens.mouseMoved(panel.toCanvasX(e.getX()), panel.toCanvasY(e.getY()));
    }

    @Override
    public void mouseDragged(MouseEvent e) { mouseMoved(e); }

    @Override
    public void mousePressed(MouseEvent e) {
        if (SwingUtilities.isLeftMouseButton(e)) {
            screens.mousePressed(panel.toCanvasX(e.getX()), panel.toCanvasY(e.getY()));
        }
    }

    @Override
    public void mouseWheelMoved(MouseWheelEvent e) { screens.mouseWheel(e.getWheelRotation()); }
}
