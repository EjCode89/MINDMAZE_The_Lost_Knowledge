package mindmaze.core;

import javax.swing.SwingUtilities;

// STARTS THE GAME
public class Main {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new GameWindow().start());
    }
}
