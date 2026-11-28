package mindmaze.core;

import java.awt.Dimension;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import javax.swing.JFrame;
import mindmaze.core.ScreenManager.DisplayController;

// APPLICATION WINDOW
public class GameWindow extends JFrame implements DisplayController {

    private final GameState state = new GameState();
    private final GamePanel panel;
    private boolean fullscreen;

    public GameWindow() {
        super("Mind Maze: The Lost Knowledge");
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) { exitGame(); }
        });
        panel = new GamePanel(state, this);
        add(panel);
        pack();
        setMinimumSize(new Dimension(GameConfig.WIDTH, GameConfig.HEIGHT + 30));
        setLocationRelativeTo(null);
    }

    public void start() {
        setVisible(true);
        panel.requestFocusInWindow();
        panel.start();
    }

    @Override
    public void setFullscreen(boolean wantFullscreen) {
        if (wantFullscreen == fullscreen) {
            return;
        }
        fullscreen = wantFullscreen;
        dispose();                              
        setUndecorated(wantFullscreen);
        if (wantFullscreen) {
            setExtendedState(JFrame.MAXIMIZED_BOTH);
        } else {
            setExtendedState(JFrame.NORMAL);
            pack();
            setLocationRelativeTo(null);
        }
        setVisible(true);
        panel.requestFocusInWindow();
    }

    @Override
    public boolean isFullscreen() { return fullscreen; }

    @Override
    public void exitGame() {
        state.saveIfActive();
        dispose();
        System.exit(0);
    }
}
