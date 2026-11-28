package mindmaze.core;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.image.BufferedImage;
import javax.swing.JPanel;
import javax.swing.Timer;
import mindmaze.core.ScreenManager.DisplayController;

//DRAWING SURFACE AND GAME LOOP
public class GamePanel extends JPanel {

    private final BufferedImage canvas =
            new BufferedImage(GameConfig.WIDTH, GameConfig.HEIGHT, BufferedImage.TYPE_INT_ARGB);
    private final ScreenManager screens;
    private final InputHandler input;
    private final Timer timer;
    private long lastNanos;
    private double scale = 1;
    private int offsetX;
    private int offsetY;

    public GamePanel(GameState state, DisplayController display) {
        setPreferredSize(new Dimension(GameConfig.WIDTH * 2, GameConfig.HEIGHT * 2));
        setBackground(Color.BLACK);
        setFocusable(true);
        setFocusTraversalKeysEnabled(false);              

        screens = new ScreenManager(state, display);
        input = new InputHandler(screens, this);
        screens.setInput(input);
        addKeyListener(input);
        addMouseListener(input);
        addMouseMotionListener(input);
        addMouseWheelListener(input);
        addFocusListener(new FocusAdapter() {
            @Override
            public void focusLost(FocusEvent e) { input.clear(); }
        });

        timer = new Timer(GameConfig.FRAME_DELAY_MS, e -> tick());
    }

    public void start() {
        screens.applySettings();
        lastNanos = System.nanoTime();
        timer.start();
    }

    private void tick() {
        long now = System.nanoTime();
        double dt = Math.min(0.05, (now - lastNanos) / 1_000_000_000.0);   
        lastNanos = now;
        screens.update(dt);
        repaint();
    }

    // WINDOW TO CANVAS COORDINATE CONVERSION
    private void updateTransform() {
        scale = Math.min(getWidth() / (double) GameConfig.WIDTH, getHeight() / (double) GameConfig.HEIGHT);
        offsetX = (int) ((getWidth() - GameConfig.WIDTH * scale) / 2);
        offsetY = (int) ((getHeight() - GameConfig.HEIGHT * scale) / 2);
    }

    public int toCanvasX(int windowX) {
        updateTransform();
        return (int) Math.floor((windowX - offsetX) / scale);
    }

    public int toCanvasY(int windowY) {
        updateTransform();
        return (int) Math.floor((windowY - offsetY) / scale);
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D cg = canvas.createGraphics();
        GameRenderer.applyPixelHints(cg);
        cg.setColor(Color.BLACK);
        cg.fillRect(0, 0, GameConfig.WIDTH, GameConfig.HEIGHT);
        screens.render(cg);
        cg.dispose();

        updateTransform();
        Graphics2D g = (Graphics2D) graphics;
        GameRenderer.applyPixelHints(g);             
        g.drawImage(canvas, offsetX, offsetY, (int) (GameConfig.WIDTH * scale), (int) (GameConfig.HEIGHT * scale), null);
    }
}
