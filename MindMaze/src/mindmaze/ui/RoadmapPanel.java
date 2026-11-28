package mindmaze.ui;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Shape;
import java.awt.event.KeyEvent;
import mindmaze.core.GameConfig;
import mindmaze.core.GameRenderer;
import mindmaze.core.GameState;
import mindmaze.learning.LearningTrack;
import mindmaze.learning.LearningTrack.Level;
import mindmaze.learning.LearningTrack.Quest;
import mindmaze.learning.QuestManager;
import mindmaze.learning.TrackType;

/**
 * The world roadmap: a scrollable flowchart of the whole track.
 * Each level is one row of 5 quest nodes + a boss node; the rows zig-zag (snake) and are joined by lines.
 * Colors come from the player's real progress.
 */
public class RoadmapPanel {

    private static final int X = 30;
    private static final int Y = 24;
    private static final int W = 420;
    private static final int H = 222;
    private static final int VIEW_X = 38;
    private static final int VIEW_Y = 50;
    private static final int VIEW_W = 404;
    private static final int VIEW_H = 176;
    private static final int ROW_H = 56;
    private static final int SLOT_W = 64;
    private static final int NODE = 22;

    private static final Color DONE = new Color(0x58C764);
    private static final Color CURRENT = new Color(0xFFD45E);
    private static final Color OPEN = new Color(0x4A8FE0);
    private static final Color LOCKED = new Color(0x55526B);
    private static final Color BOSS_READY = new Color(0xFF4D5E);

    private double scroll;
    private int mouseX = -1;
    private int mouseY = -1;
    private double time;

    public void update(double dt) { time += dt; }

    /** Opens the map scrolled so the current level is visible. */
    public void onOpen(GameState state, TrackType type) {
        Quest current = state.getQuestManager().getCurrentQuest(type);
        int row = current == null ? 0 : current.getLevelNumber() - 1;
        scroll = Math.max(0, Math.min(maxScroll(), row * ROW_H - 40));
    }

    private double maxScroll() { return Math.max(0, 5 * ROW_H + 8 - VIEW_H); }

    public void scrollBy(double amount) { scroll = Math.max(0, Math.min(maxScroll(), scroll + amount)); }

    public void keyPressed(int keyCode) {
        if (keyCode == KeyEvent.VK_UP || keyCode == KeyEvent.VK_W) {
            scrollBy(-24);
        } else if (keyCode == KeyEvent.VK_DOWN || keyCode == KeyEvent.VK_S) {
            scrollBy(24);
        }
    }

    public void mouseMoved(int x, int y) {
        mouseX = x;
        mouseY = y;
    }

    private int slotX(int slot) { return VIEW_X + 34 + slot * SLOT_W; }

    private int rowCenterY(int row) { return VIEW_Y + row * ROW_H + 34 - (int) scroll; }

    /** Horizontal slot (0-5) of a quest node. Even levels run left to right, odd levels right to left. */
    private int questSlot(int level, int questInLevel) { return level % 2 == 0 ? questInLevel : 5 - questInLevel; }

    private int bossSlot(int level) { return level % 2 == 0 ? 5 : 0; }

    public void draw(Graphics2D g, GameState state, TrackType type) {
        LearningTrack track = LearningTrack.forType(type);
        QuestManager qm = state.getQuestManager();
        GameRenderer.drawPanel(g, X, Y, W, H, GameConfig.NIGHT, type.getPrimary());
        GameRenderer.drawText(g, type.getDisplayName() + " ROADMAP", X + 12, Y + 18, GameConfig.FONT_BODY, GameConfig.GOLD);
        GameRenderer.drawTextRight(g, "R: close   Wheel / arrows: scroll", X + W - 10, Y + 18, GameConfig.FONT_SMALL, GameConfig.LAVENDER);

        Shape oldClip = g.getClip();
        g.setClip(VIEW_X, VIEW_Y, VIEW_W, VIEW_H);
        g.setColor(new Color(0x1B1538));
        g.fillRect(VIEW_X, VIEW_Y, VIEW_W, VIEW_H);
        String tooltip = null;
        int tipX = 0;
        int tipY = 0;

        for (int level = 0; level < 5; level++) {                       // lines first, so nodes are drawn on top
            int cy = rowCenterY(level);
            Level info = track.getLevel(level + 1);
            for (int q = 0; q < 5; q++) {
                int from = q == 0 ? -1 : questSlot(level, q - 1);
                if (from >= 0) {
                    boolean done = state.getQuestManager().getStatus(type, info.getQuests().get(q - 1)) == QuestManager.Status.COMPLETED;
                    line(g, slotX(from), cy, slotX(questSlot(level, q)), cy, done);
                }
            }
            line(g, slotX(questSlot(level, 4)), cy, slotX(bossSlot(level)), cy, qm.areLevelQuestsComplete(type, level + 1));
            if (level < 4) {
                line(g, slotX(bossSlot(level)), cy, slotX(bossSlot(level)), rowCenterY(level + 1), qm.isBossDefeated(type, level + 1));
            }
        }

        for (int level = 0; level < 5; level++) {
            int cy = rowCenterY(level);
            Level info = track.getLevel(level + 1);
            GameRenderer.drawText(g, "LEVEL " + info.getNumber() + ": " + info.getName(), VIEW_X + 6, cy - 19,
                    GameConfig.FONT_SMALL, qm.isLevelUnlocked(type, level + 1) ? GameConfig.CREAM : new Color(0x7A778F));
            for (int q = 0; q < 5; q++) {
                Quest quest = info.getQuests().get(q);
                QuestManager.Status status = qm.getStatus(type, quest);
                int cx = slotX(questSlot(level, q));
                drawNode(g, cx, cy, String.valueOf(quest.getQuestNumber()), status, false);
                if (hit(cx, cy)) {
                    tooltip = quest.getTitle() + "  [" + status.name() + "]";
                    tipX = cx;
                    tipY = cy;
                }
            }
            int bx = slotX(bossSlot(level));
            QuestManager.Status bossStatus = qm.isBossDefeated(type, level + 1) ? QuestManager.Status.COMPLETED
                    : qm.isBossAvailable(type, level + 1) ? QuestManager.Status.CURRENT : QuestManager.Status.LOCKED;
            drawNode(g, bx, cy, "B", bossStatus, true);
            if (hit(bx, cy)) {
                tooltip = info.getBossName() + "  [" + (bossStatus == QuestManager.Status.COMPLETED ? "DEFEATED"
                        : bossStatus == QuestManager.Status.CURRENT ? "READY" : "LOCKED") + "]";
                tipX = bx;
                tipY = cy;
            }
        }
        if (tooltip != null) {
            int w = g.getFontMetrics(GameConfig.FONT_SMALL).stringWidth(tooltip) + 12;
            int tx = Math.max(VIEW_X + 2, Math.min(VIEW_X + VIEW_W - w - 2, tipX - w / 2));
            int ty = Math.max(VIEW_Y + 2, tipY - 34);
            GameRenderer.drawPanel(g, tx, ty, w, 16, GameConfig.INK, GameConfig.GOLD);
            GameRenderer.drawText(g, tooltip, tx + 6, ty + 11, GameConfig.FONT_SMALL, GameConfig.CREAM);
        }
        g.setClip(oldClip);

        // scrollbar
        if (maxScroll() > 0) {
            int barH = (int) (VIEW_H * VIEW_H / (VIEW_H + maxScroll()));
            int barY = VIEW_Y + (int) ((VIEW_H - barH) * scroll / maxScroll());
            g.setColor(new Color(0x3A3358));
            g.fillRect(VIEW_X + VIEW_W + 1, VIEW_Y, 3, VIEW_H);
            g.setColor(GameConfig.LAVENDER);
            g.fillRect(VIEW_X + VIEW_W + 1, barY, 3, barH);
        }
        drawLegend(g);
    }

    private boolean hit(int cx, int cy) {
        return mouseX >= VIEW_X && mouseX < VIEW_X + VIEW_W && mouseY >= VIEW_Y && mouseY < VIEW_Y + VIEW_H
                && Math.abs(mouseX - cx) <= NODE / 2 && Math.abs(mouseY - cy) <= NODE / 2;
    }

    private void line(Graphics2D g, int x1, int y1, int x2, int y2, boolean done) {
        g.setColor(done ? DONE : new Color(0x45406B));
        g.fillRect(Math.min(x1, x2) - 1, Math.min(y1, y2) - 1, Math.abs(x2 - x1) + 3, Math.abs(y2 - y1) + 3);
    }

    private void drawNode(Graphics2D g, int cx, int cy, String label, QuestManager.Status status, boolean boss) {
        Color color;
        switch (status) {
            case COMPLETED: color = DONE; break;
            case CURRENT: color = boss ? BOSS_READY : CURRENT; break;
            case UNLOCKED: color = OPEN; break;
            default: color = boss ? new Color(0x6A3A48) : LOCKED; break;
        }
        int half = NODE / 2;
        if (status == QuestManager.Status.CURRENT) {                    // pulsing ring on the current step
            int pulse = 2 + (int) (Math.abs(Math.sin(time * 4)) * 3);
            g.setColor(GameRenderer.withAlpha(color, 120));
            if (boss) {
                g.fillRect(cx - half - pulse, cy - half - pulse, NODE + pulse * 2, NODE + pulse * 2);
            } else {
                g.fillOval(cx - half - pulse, cy - half - pulse, NODE + pulse * 2, NODE + pulse * 2);
            }
        }
        g.setColor(GameConfig.INK);
        if (boss) {
            g.fillRect(cx - half - 2, cy - half - 2, NODE + 4, NODE + 4);
            g.setColor(color);
            g.fillRect(cx - half, cy - half, NODE, NODE);
        } else {
            g.fillOval(cx - half - 1, cy - half - 1, NODE + 2, NODE + 2);
            g.setColor(color);
            g.fillOval(cx - half + 1, cy - half + 1, NODE - 2, NODE - 2);
        }
        boolean light = status != QuestManager.Status.LOCKED;
        GameRenderer.drawTextCentered(g, status == QuestManager.Status.COMPLETED ? "v" : label, cx, cy + 4,
                GameConfig.FONT_SMALL, light ? GameConfig.INK : new Color(0xA09DB8));
        if (status == QuestManager.Status.COMPLETED) {
            g.setColor(Color.WHITE);
            g.fillRect(cx - 2, cy + 5, 4, 1);
        }
    }

    private void drawLegend(Graphics2D g) {
        String[] names = {"Done", "Current", "Open", "Locked", "Boss"};
        Color[] colors = {DONE, CURRENT, OPEN, LOCKED, BOSS_READY};
        int x = X + 12;
        for (int i = 0; i < names.length; i++) {
            g.setColor(colors[i]);
            g.fillRect(x, Y + H - 14, 8, 8);
            GameRenderer.drawText(g, names[i], x + 11, Y + H - 7, GameConfig.FONT_SMALL, GameConfig.CREAM);
            x += 20 + g.getFontMetrics(GameConfig.FONT_SMALL).stringWidth(names[i]) + 10;
        }
    }
}
