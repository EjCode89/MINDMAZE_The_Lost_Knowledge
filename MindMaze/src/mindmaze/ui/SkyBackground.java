package mindmaze.ui;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.util.Random;
import mindmaze.core.GameConfig;
import mindmaze.core.GameRenderer;

/**
 * A fantasy sky with color bands, stars and clouds.
 * It is painted ONCE into an image when the object is created, and every frame the screen only copies
 * that image. Nothing moves, so the background is calm and costs almost no processing time.
 */
public class SkyBackground {

    private static final int[][] CLOUD_SHAPE = {{4, 6}, {2, 10}, {0, 14}, {1, 12}};   // {x offset, width} per row
    private static final int STAR_COUNT = 40;

    private final BufferedImage picture = new BufferedImage(GameConfig.WIDTH, GameConfig.HEIGHT, BufferedImage.TYPE_INT_RGB);

    public SkyBackground(Color top, Color bottom, Color cloudColor, boolean hasStars, int cloudCount, long seed) {
        Random random = new Random(seed);
        Graphics2D g = picture.createGraphics();
        paintColorBands(g, top, bottom);
        if (hasStars) {
            paintStars(g, random);
        }
        paintClouds(g, cloudColor, cloudCount, random);
        g.dispose();
    }

    public static SkyBackground day() {
        return new SkyBackground(new Color(0x4FA3F0), new Color(0xD3F0FF), Color.WHITE, false, 6, 1);
    }

    public static SkyBackground dusk() {
        return new SkyBackground(new Color(0x1B1445), new Color(0xF08FA8), new Color(0xFFD1E0), true, 5, 2);
    }

    public static SkyBackground twilight() {
        return new SkyBackground(new Color(0x2A1B6B), new Color(0xA070D8), new Color(0xE2D4FF), true, 5, 3);
    }

    /** Copies the finished sky onto the screen. */
    public void draw(Graphics2D g) {
        g.drawImage(picture, 0, 0, null);
    }

    /** Smooth color change from the top color to the bottom color, drawn in 6-pixel bands. */
    private void paintColorBands(Graphics2D g, Color top, Color bottom) {
        for (int y = 0; y < GameConfig.HEIGHT; y += 6) {
            g.setColor(GameRenderer.lerp(top, bottom, y / (double) GameConfig.HEIGHT));
            g.fillRect(0, y, GameConfig.WIDTH, 6);
        }
    }

    private void paintStars(Graphics2D g, Random random) {
        g.setColor(Color.WHITE);
        for (int i = 0; i < STAR_COUNT; i++) {
            int x = random.nextInt(GameConfig.WIDTH);
            int y = random.nextInt(GameConfig.HEIGHT * 2 / 3);
            g.fillRect(x, y, 1, 1);
        }
    }

    private void paintClouds(Graphics2D g, Color cloudColor, int cloudCount, Random random) {
        Color shadowColor = GameRenderer.lerp(cloudColor, new Color(0x9CB0E0), 0.35);
        for (int i = 0; i < cloudCount; i++) {
            int x = random.nextInt(GameConfig.WIDTH + 120) - 60;
            int y = 12 + random.nextInt(GameConfig.HEIGHT - 90);
            int pixelSize = 2 + random.nextInt(3);
            for (int row = 0; row < CLOUD_SHAPE.length; row++) {
                boolean bottomRow = row == CLOUD_SHAPE.length - 1;
                g.setColor(bottomRow ? shadowColor : cloudColor);
                g.fillRect(x + CLOUD_SHAPE[row][0] * pixelSize, y + row * pixelSize, CLOUD_SHAPE[row][1] * pixelSize, pixelSize);
            }
        }
    }

    /**
     * A small floating island decoration. feature: 0 = nothing, 1 = tree, 2 = castle, 3 = crystal.
     * (cx, top) is the middle of the grass surface.
     */
    public static void drawMiniIsland(Graphics2D g, int cx, int top, int width, int feature) {
        int left = cx - width / 2;
        int steps = width / 8;
        for (int i = 0; i < steps; i++) {                           // rocky underside
            int rowWidth = width - 2 - i * 8;
            g.setColor(i % 2 == 0 ? new Color(0x7A5236) : new Color(0x6A452D));
            g.fillRect(cx - rowWidth / 2, top + 7 + i * 4, rowWidth, 4);
        }
        g.setColor(new Color(0x8A5A3C));
        g.fillRect(left, top + 4, width, 3);
        g.setColor(new Color(0x58C764));
        g.fillRect(left, top, width, 4);
        g.setColor(new Color(0x7BDC7A));
        g.fillRect(left, top, width, 1);
        switch (feature) {
            case 1:
                g.setColor(new Color(0x6B4226));
                g.fillRect(cx - 1, top - 10, 3, 10);
                g.setColor(new Color(0x2F7D46));
                g.fillRect(cx - 5, top - 24, 10, 3);
                g.fillRect(cx - 8, top - 21, 16, 8);
                g.fillRect(cx - 6, top - 13, 12, 3);
                g.setColor(new Color(0x58C764));
                g.fillRect(cx - 5, top - 20, 4, 3);
                break;
            case 2:
                g.setColor(new Color(0x9D98B0));
                g.fillRect(cx - 10, top - 18, 20, 18);
                for (int k = 0; k < 5; k++) {
                    g.fillRect(cx - 10 + k * 4, top - 21, 2, 3);
                }
                g.setColor(new Color(0x4A2F22));
                g.fillRect(cx - 2, top - 8, 4, 8);
                g.setColor(new Color(0xFFD45E));
                g.fillRect(cx - 6, top - 13, 2, 3);
                g.fillRect(cx + 4, top - 13, 2, 3);
                g.setColor(new Color(0x6B4226));
                g.fillRect(cx, top - 30, 1, 9);
                g.setColor(new Color(0xE0485A));
                g.fillRect(cx + 1, top - 30, 5, 3);
                break;
            case 3:
                g.setColor(new Color(0x6FE3FF));
                g.fillRect(cx - 1, top - 16, 2, 2);
                g.fillRect(cx - 3, top - 14, 6, 4);
                g.fillRect(cx - 4, top - 10, 8, 6);
                g.fillRect(cx - 3, top - 4, 6, 4);
                g.setColor(Color.WHITE);
                g.fillRect(cx - 2, top - 12, 2, 3);
                break;
            default:
                break;
        }
    }
}
