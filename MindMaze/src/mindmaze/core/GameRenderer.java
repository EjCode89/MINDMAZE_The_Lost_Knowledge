package mindmaze.core;

import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.util.ArrayList;
import java.util.List;

//DRAWING HELPERS
public final class GameRenderer {

    private GameRenderer() { }


    public static void applyPixelHints(Graphics2D g) {
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_OFF);
        g.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_OFF);
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
        g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
    }

    // COLORS
    public static Color lerp(Color a, Color b, double t) {
        t = Math.max(0, Math.min(1, t));
        return new Color((int) (a.getRed() + (b.getRed() - a.getRed()) * t),
                (int) (a.getGreen() + (b.getGreen() - a.getGreen()) * t),
                (int) (a.getBlue() + (b.getBlue() - a.getBlue()) * t));
    }

    public static Color withAlpha(Color c, int alpha) {
        return new Color(c.getRed(), c.getGreen(), c.getBlue(), Math.max(0, Math.min(255, alpha)));
    }

    // TEXT

    public static void drawText(Graphics2D g, String text, int x, int y, Font font, Color color) {
        g.setFont(font);
        g.setColor(new Color(0, 0, 0, 150));
        g.drawString(text, x + 1, y + 1);
        g.setColor(color);
        g.drawString(text, x, y);
    }

    public static void drawTextCentered(Graphics2D g, String text, int centerX, int y, Font font, Color color) {
        int w = g.getFontMetrics(font).stringWidth(text);
        drawText(g, text, centerX - w / 2, y, font, color);
    }

    public static void drawTextRight(Graphics2D g, String text, int rightX, int y, Font font, Color color) {
        int w = g.getFontMetrics(font).stringWidth(text);
        drawText(g, text, rightX - w, y, font, color);
    }

    // BIG TITLE TEXT
    public static void drawOutlinedTextCentered(Graphics2D g, String text, int centerX, int y,
                                                Font font, Color fill, Color outline) {
        g.setFont(font);
        int x = centerX - g.getFontMetrics(font).stringWidth(text) / 2;
        g.setColor(outline);
        for (int dx = -2; dx <= 2; dx++) {
            for (int dy = -2; dy <= 2; dy++) {
                if (dx != 0 || dy != 0) {
                    g.drawString(text, x + dx, y + dy);
                }
            }
        }
        g.setColor(fill);
        g.drawString(text, x, y);
    }

    // CUTS TEXT TO FIT
    public static String fit(FontMetrics fm, String text, int maxWidth) {
        if (fm.stringWidth(text) <= maxWidth) {
            return text;
        }
        String cut = text;
        while (cut.length() > 1 && fm.stringWidth(cut + "...") > maxWidth) {
            cut = cut.substring(0, cut.length() - 1);
        }
        return cut + "...";
    }

    // SPLITS LONG TEXT
    public static List<String> wrapText(FontMetrics fm, String text, int maxWidth) {
        List<String> lines = new ArrayList<>();
        for (String paragraph : text.split("\n")) {
            StringBuilder line = new StringBuilder();
            for (String word : paragraph.split(" ")) {
                String test = line.length() == 0 ? word : line + " " + word;
                if (fm.stringWidth(test) > maxWidth && line.length() > 0) {
                    lines.add(line.toString());
                    line = new StringBuilder(word);
                } else {
                    line = new StringBuilder(test);
                }
            }
            lines.add(line.toString());
        }
        return lines;
    }

    // PANEL, BUTTONS, BARS
    public static void drawPanel(Graphics2D g, int x, int y, int w, int h) {
        drawPanel(g, x, y, w, h, GameConfig.NIGHT, GameConfig.LAVENDER);
    }

    // PIXEL ART PANEL
    public static void drawPanel(Graphics2D g, int x, int y, int w, int h, Color fill, Color border) {
        g.setColor(GameConfig.INK);
        g.fillRect(x + 1, y, w - 2, h);
        g.fillRect(x, y + 1, w, h - 2);
        g.setColor(border);
        g.fillRect(x + 1, y + 1, w - 2, h - 2);
        g.setColor(fill);
        g.fillRect(x + 2, y + 2, w - 4, h - 4);
        g.setColor(lerp(fill, Color.WHITE, 0.15));
        g.fillRect(x + 2, y + 2, w - 4, 1);
    }

    public static void drawParchment(Graphics2D g, int x, int y, int w, int h) {
        g.setColor(GameConfig.INK);
        g.fillRect(x - 1, y - 1, w + 2, h + 2);
        g.setColor(new Color(0xD8C08A));
        g.fillRect(x, y, w, h);
        g.setColor(new Color(0xF3E2B3));
        g.fillRect(x + 3, y, w - 6, h);
        g.setColor(new Color(0xE9D49A));
        for (int i = 8; i < h; i += 14) {
            g.fillRect(x + 6, y + i, w - 12, 1);
        }
    }

    public static void drawButton(Graphics2D g, Rectangle r, String label, double glow, boolean enabled, Color accent) {
        Color fill = enabled ? lerp(GameConfig.NIGHT, accent, 0.30 + 0.35 * glow) : new Color(0x33304A);
        Color border = enabled ? lerp(accent, GameConfig.GOLD, glow) : new Color(0x55526B);
        drawPanel(g, r.x, r.y, r.width, r.height, fill, border);
        Color textColor = enabled ? lerp(GameConfig.CREAM, GameConfig.GOLD, glow) : new Color(0x7A778F);
        FontMetrics fm = g.getFontMetrics(GameConfig.FONT_BODY);
        int baseline = r.y + (r.height - fm.getHeight()) / 2 + fm.getAscent();
        drawTextCentered(g, label, r.x + r.width / 2 + (int) (glow * 3), baseline, GameConfig.FONT_BODY, textColor);
        if (glow > 0.05 && enabled) {                                 
            drawText(g, ">", r.x + 6 + (int) (glow * 3), baseline, GameConfig.FONT_BODY, GameConfig.GOLD);
        }
    }

    // SEGMENTED PROGRESS BAR
    public static void drawBar(Graphics2D g, int x, int y, int w, int h, double fraction, Color fill) {
        g.setColor(GameConfig.INK);
        g.fillRect(x - 1, y - 1, w + 2, h + 2);
        g.setColor(new Color(0x3A3358));
        g.fillRect(x, y, w, h);
        int filled = (int) Math.round(w * Math.max(0, Math.min(1, fraction)));
        g.setColor(fill);
        g.fillRect(x, y, filled, h);
        g.setColor(lerp(fill, Color.WHITE, 0.35));
        g.fillRect(x, y, filled, Math.max(1, h / 3));
    }
}
