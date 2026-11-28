package mindmaze.core;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.geom.AffineTransform;
import mindmaze.learning.BossBattle.BossType;

// DRAWS BOSSES
public final class BossArt {

    private static final Font GLYPH_FONT = new Font(Font.MONOSPACED, Font.BOLD, 7);

    private BossArt() { }

    private static void r(Graphics2D g, int x, int y, int w, int h, Color c) {
        g.setColor(c);
        g.fillRect(x, y, w, h);
    }

    /** scale = screen pixels per art pixel. flash = true draws the boss white (when it is hit). */
    public static void draw(Graphics2D g, BossType t, int centerX, int baseY, int scale, double time, boolean flash) {
        AffineTransform old = g.getTransform();
        int bob = (int) Math.round(Math.sin(time * 2.2) * 1.5);
        g.translate(centerX, baseY + bob * scale);
        g.scale(scale, scale);

        Color body = flash ? GameRenderer.lerp(t.getBody(), Color.WHITE, 0.75) : t.getBody();
        Color dark = flash ? GameRenderer.lerp(t.getDark(), Color.WHITE, 0.75) : t.getDark();
        Color light = flash ? GameRenderer.lerp(t.getLight(), Color.WHITE, 0.75) : t.getLight();
        Color accent = t.getAccent();
        r(g, -18, -3, 36, 5, new Color(0, 0, 0, 70));                       // shadow

        switch (t.getTemplate()) {
            case GOLEM: golem(g, t, body, dark, light, accent); break;
            case SLIME: slime(g, t, body, dark, light, accent); break;
            case DRAGON: dragon(g, body, dark, light, accent, false); break;
            case HYDRA: dragon(g, body, dark, light, accent, true); break;
            case KNIGHT: knight(g, body, dark, light, accent); break;
            case TREANT: treant(g, body, dark, light, accent); break;
            case BEAST: beast(g, t, body, dark, light, accent); break;
            default: overlord(g, t, body, dark, light, accent, time); break;
        }
        g.setTransform(old);
    }

    private static void glyph(Graphics2D g, String text, int centerX, int baselineY, Color color) {
        g.setFont(GLYPH_FONT);
        int w = g.getFontMetrics().stringWidth(text);
        g.setColor(color);
        g.drawString(text, centerX - w / 2, baselineY);
    }

    private static void golem(Graphics2D g, BossType t, Color body, Color dark, Color light, Color accent) {
        r(g, -11, -9, 9, 9, dark);
        r(g, 2, -9, 9, 9, dark);
        r(g, -15, -31, 30, 23, body);
        r(g, -15, -31, 30, 3, light);
        r(g, -15, -10, 30, 2, dark);
        r(g, -22, -29, 7, 19, body);
        r(g, 15, -29, 7, 19, body);
        r(g, -23, -12, 9, 8, dark);
        r(g, 14, -12, 9, 8, dark);
        r(g, -9, -42, 18, 12, body);
        r(g, -9, -42, 18, 2, light);
        r(g, -6, -38, 4, 3, accent);
        r(g, 2, -38, 4, 3, accent);
        r(g, -7, -25, 14, 10, dark);
        glyph(g, t.getGlyph(), 0, -17, accent);
        r(g, -12, -27, 1, 5, dark);
        r(g, 10, -21, 1, 6, dark);
    }

    private static void slime(Graphics2D g, BossType t, Color body, Color dark, Color light, Color accent) {
        g.setColor(dark);
        g.fillOval(-20, -28, 40, 30);
        g.setColor(body);
        g.fillOval(-19, -29, 38, 29);
        g.setColor(light);
        g.fillOval(-13, -25, 11, 7);
        r(g, -9, -21, 5, 6, Color.WHITE);
        r(g, 4, -21, 5, 6, Color.WHITE);
        r(g, -7, -19, 2, 3, dark);
        r(g, 6, -19, 2, 3, dark);
        r(g, -5, -9, 10, 2, dark);
        glyph(g, t.getGlyph(), 0, -3, accent);
        Color gold = new Color(0xFFD45E);
        r(g, -8, -35, 16, 6, gold);
        r(g, -8, -39, 3, 4, gold);
        r(g, -1, -40, 3, 5, gold);
        r(g, 5, -39, 3, 4, gold);
        r(g, -1, -33, 3, 2, new Color(0xE0485A));
    }

    private static void dragon(Graphics2D g, Color body, Color dark, Color light, Color accent, boolean hydra) {
        r(g, -30, -9, 14, 4, body);
        r(g, -34, -12, 6, 4, body);
        g.setColor(body);
        g.fillOval(-18, -26, 34, 24);
        g.setColor(light);
        g.fillOval(-12, -19, 22, 12);
        r(g, -12, -6, 6, 6, dark);
        r(g, 4, -6, 6, 6, dark);
        g.setColor(dark);
        g.fillPolygon(new int[] {-8, -22, -28, -14}, new int[] {-24, -44, -30, -18}, 4);
        if (!hydra) {
            r(g, 10, -36, 8, 16, body);
            r(g, 12, -42, 14, 10, body);
            r(g, 24, -39, 6, 5, body);
            r(g, 14, -46, 2, 5, light);
            r(g, 19, -46, 2, 5, light);
            r(g, 18, -40, 3, 3, accent);
            r(g, 30, -38, 5, 3, accent);
        } else {
            for (int i = 0; i < 3; i++) {                            
                int nx = -12 + i * 12;
                int rise = (i % 2) * 5;
                r(g, nx, -46 + rise, 5, 24 - rise, body);
                r(g, nx - 3, -52 + rise, 11, 8, body);
                r(g, nx + 3, -50 + rise, 2, 2, accent);
                r(g, nx + 8, -48 + rise, 3, 2, accent);
            }
        }
    }

    private static void knight(Graphics2D g, Color body, Color dark, Color light, Color accent) {
        r(g, -8, -12, 6, 12, dark);
        r(g, 2, -12, 6, 12, dark);
        r(g, -10, -32, 20, 21, body);
        r(g, -10, -32, 20, 3, light);
        r(g, -10, -14, 20, 3, dark);
        r(g, -15, -30, 5, 15, body);
        r(g, 10, -30, 5, 15, body);
        r(g, -8, -44, 16, 13, body);
        r(g, -8, -44, 16, 2, light);
        r(g, -6, -40, 12, 3, dark);
        r(g, -4, -39, 3, 1, accent);
        r(g, 1, -39, 3, 1, accent);
        r(g, -2, -52, 4, 8, accent);
        r(g, -25, -32, 11, 17, dark);
        r(g, -24, -31, 9, 15, accent);
        r(g, 16, -48, 3, 30, light);
        r(g, 13, -21, 9, 3, dark);
    }

    private static void treant(Graphics2D g, Color body, Color dark, Color light, Color accent) {
        Color leaf = accent;
        Color leafDark = GameRenderer.lerp(accent, Color.BLACK, 0.4);
        r(g, -14, -4, 28, 4, dark);
        r(g, -10, -7, 6, 4, dark);
        r(g, -9, -36, 18, 34, body);
        r(g, -9, -36, 3, 34, light);
        r(g, -5, -30, 1, 10, dark);
        r(g, 3, -24, 1, 12, dark);
        r(g, -2, -12, 1, 8, dark);
        r(g, -22, -34, 14, 4, body);
        r(g, 8, -38, 14, 4, body);
        g.setColor(leafDark);
        g.fillOval(-30, -42, 16, 12);
        g.fillOval(14, -46, 16, 12);
        g.fillOval(-17, -56, 34, 22);
        g.setColor(leaf);
        g.fillOval(-26, -41, 9, 6);
        g.fillOval(18, -45, 9, 6);
        g.fillOval(-12, -54, 14, 9);
        r(g, -5, -28, 3, 3, light);
        r(g, 2, -28, 3, 3, light);
        r(g, -3, -20, 6, 2, dark);
    }

    private static void beast(Graphics2D g, BossType t, Color body, Color dark, Color light, Color accent) {
        r(g, -27, -24, 9, 3, body);
        r(g, -20, -26, 36, 17, body);
        r(g, -20, -26, 36, 3, light);
        for (int i = 0; i < 5; i++) {
            r(g, -16 + i * 7, -30, 3, 4, accent);
        }
        r(g, -18, -9, 7, 9, dark);
        r(g, -8, -9, 7, 9, dark);
        r(g, 4, -9, 7, 9, dark);
        r(g, 12, -9, 7, 9, dark);
        r(g, 14, -32, 15, 15, body);
        r(g, 26, -26, 5, 8, dark);
        r(g, 15, -38, 3, 7, light);
        r(g, 23, -38, 3, 7, light);
        r(g, 21, -28, 3, 3, accent);
        r(g, 26, -19, 5, 2, Color.WHITE);
        r(g, -10, -22, 14, 9, dark);
        glyph(g, t.getGlyph(), -3, -15, accent);
    }

    private static void overlord(Graphics2D g, BossType t, Color body, Color dark, Color light, Color accent, double time) {
        Color gold = new Color(0xFFD45E);
        g.setColor(body);
        g.fillPolygon(new int[] {-12, 12, 18, -18}, new int[] {-34, -34, 0, 0}, 4);
        r(g, -18, -3, 36, 3, dark);
        r(g, -1, -34, 2, 31, accent);
        r(g, -17, -36, 34, 6, dark);
        r(g, -7, -48, 14, 13, dark);
        r(g, -4, -43, 3, 3, accent);
        r(g, 1, -43, 3, 3, accent);
        r(g, -9, -53, 18, 5, gold);
        r(g, -9, -58, 3, 5, gold);
        r(g, -2, -60, 4, 7, gold);
        r(g, 6, -58, 3, 5, gold);
        r(g, -1, -52, 2, 2, accent);
        r(g, 20, -58, 3, 58, light);
        g.setColor(accent);
        g.fillOval(17, -66, 9, 9);
        g.setColor(Color.WHITE);
        g.fillRect(20, -63, 2, 2);
        glyph(g, t.getGlyph(), 0, -18, accent);
        for (int i = 0; i < 3; i++) {                                   
            double a = time * 1.6 + i * 2.1;
            int ox = (int) (Math.cos(a) * 26);
            int oy = -30 + (int) (Math.sin(a) * 8);
            r(g, ox - 1, oy - 1, 3, 3, GameRenderer.withAlpha(accent, 200));
        }
    }
}
