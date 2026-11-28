package mindmaze.core;

import java.awt.Graphics2D;

/**
 * ABSTRACTION + INHERITANCE: every full-window screen 
 * POLYMORPHISM: ScreenManager only holds AbstractScreen references
 */

public abstract class AbstractScreen {

    protected final ScreenManager screens;
    protected final GameState state;

    protected AbstractScreen(ScreenManager screens, GameState state) {
        this.screens = screens;
        this.state = state;
    }

    public void onEnter() { }                     
    public void onExit() { }                      
    public void update(double dt) { }               
    public abstract void render(Graphics2D g);
    public void keyPressed(int keyCode) { }
    public void keyTyped(char c) { }
    public void mouseMoved(int x, int y) { }
    public void mousePressed(int x, int y) { }
    public void mouseWheel(int rotation) { }
}
