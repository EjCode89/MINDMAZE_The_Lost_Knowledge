package mindmaze.ui;

import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.util.ArrayList;
import java.util.List;
import mindmaze.core.GameConfig;
import mindmaze.core.GameRenderer;

/** The RPG dialogue box with a typewriter effect. It is reused for every NPC conversation. */
public class DialoguePanel {

    private static final double CHARS_PER_SECOND = 55;
    private static final int X = 20;
    private static final int Y = 190;
    private static final int W = GameConfig.WIDTH - 40;
    private static final int H = 70;

    private final List<String> pages = new ArrayList<>();
    private String speaker = "";
    private int pageIndex;
    private double shownChars;
    private boolean active;
    private Runnable onFinish;

    public boolean isActive() { return active; }

    /** Starts a conversation. onFinish (may be null) runs after the last page is closed. */
    public void open(String speaker, List<String> newPages, Runnable onFinish) {
        this.speaker = speaker;
        this.pages.clear();
        for (String page : newPages) {                       // long pages are split so they always fit in the box
            StringBuilder chunk = new StringBuilder();
            for (String word : page.split(" ")) {
                if (chunk.length() + word.length() > 150 && chunk.length() > 0) {
                    this.pages.add(chunk.toString());
                    chunk = new StringBuilder();
                }
                chunk.append(chunk.length() == 0 ? "" : " ").append(word);
            }
            this.pages.add(chunk.toString());
        }
        this.pageIndex = 0;
        this.shownChars = 0;
        this.onFinish = onFinish;
        this.active = !pages.isEmpty();
    }

    public void update(double dt) {
        if (active) {
            shownChars += dt * CHARS_PER_SECOND;
        }
    }

    /** First press = show the whole page. Next press = go to the next page (or close). */
    public void advance() {
        if (!active) {
            return;
        }
        String page = pages.get(pageIndex);
        if (shownChars < page.length()) {
            shownChars = page.length();
        } else if (pageIndex + 1 < pages.size()) {
            pageIndex++;
            shownChars = 0;
        } else {
            active = false;
            if (onFinish != null) {
                onFinish.run();
            }
        }
    }

    public void draw(Graphics2D g) {
        if (!active) {
            return;
        }
        GameRenderer.drawPanel(g, X, Y, W, H, GameConfig.NIGHT, GameConfig.GOLD);
        GameRenderer.drawPanel(g, X + 8, Y - 10, speaker.length() * 8 + 16, 16, GameConfig.PURPLE, GameConfig.GOLD);
        GameRenderer.drawText(g, speaker, X + 16, Y + 2, GameConfig.FONT_BODY, GameConfig.GOLD);

        String page = pages.get(pageIndex);
        String visibleText = page.substring(0, Math.min(page.length(), (int) shownChars));
        FontMetrics fm = g.getFontMetrics(GameConfig.FONT_BODY);
        int ty = Y + 22;
        for (String line : GameRenderer.wrapText(fm, visibleText, W - 28)) {
            GameRenderer.drawText(g, line, X + 12, ty, GameConfig.FONT_BODY, GameConfig.CREAM);
            ty += 14;
        }
        if (shownChars >= page.length() && (int) (System.nanoTime() / 400_000_000L) % 2 == 0) {
            GameRenderer.drawText(g, "E / ENTER >", X + W - 78, Y + H - 8, GameConfig.FONT_SMALL, GameConfig.GOLD);
        }
    }
}
