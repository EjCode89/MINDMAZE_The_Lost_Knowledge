package mindmaze.ui;

import java.awt.Color;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.util.List;
import mindmaze.core.GameConfig;
import mindmaze.core.GameRenderer;
import mindmaze.core.GameState;
import mindmaze.learning.LearningTrack;
import mindmaze.learning.LearningTrack.Level;
import mindmaze.learning.LearningTrack.Quest;
import mindmaze.learning.QuestManager;
import mindmaze.learning.TrackType;
import mindmaze.progress.TrackProgress;

/** The quest window: title, description, objective, learning goal, reward and what is already done. */
public class QuestPanel {

    private static final int X = 60;
    private static final int Y = 28;
    private static final int W = 360;
    private static final int H = 212;

    public void draw(Graphics2D g, GameState state, TrackType type) {
        LearningTrack track = LearningTrack.forType(type);
        QuestManager qm = state.getQuestManager();
        TrackProgress progress = state.getTrackProgress(type);
        GameRenderer.drawPanel(g, X, Y, W, H, GameConfig.NIGHT, type.getPrimary());
        GameRenderer.drawText(g, "ACTIVE QUEST", X + 12, Y + 18, GameConfig.FONT_BODY, GameConfig.GOLD);
        GameRenderer.drawTextRight(g, "Q: close", X + W - 10, Y + 18, GameConfig.FONT_SMALL, GameConfig.LAVENDER);
        FontMetrics fm = g.getFontMetrics(GameConfig.FONT_SMALL);
        int y = Y + 36;

        Quest quest = qm.getCurrentQuest(type);
        if (quest == null) {
            String message = "No quest is waiting right now.";
            for (int level = 1; level <= TrackProgress.LEVELS; level++) {
                if (qm.isBossAvailable(type, level)) {
                    message = "All quests of " + track.getLevel(level).getName() + " are done! Defeat "
                            + track.getLevel(level).getBossName() + " at the boss gate.";
                    break;
                }
            }
            if (progress.getStatus() == TrackProgress.Status.COMPLETE) {
                message = "You mastered this kingdom! Reward: " + track.getFinalReward() + ".";
            }
            for (String line : GameRenderer.wrapText(fm, message, W - 24)) {
                GameRenderer.drawText(g, line, X + 12, y, GameConfig.FONT_SMALL, GameConfig.CREAM);
                y += 12;
            }
            return;
        }

        Level level = track.getLevel(quest.getLevelNumber());
        GameRenderer.drawText(g, quest.getTitle(), X + 12, y + 4, GameConfig.FONT_HEADING, GameConfig.CREAM);
        y += 18;
        GameRenderer.drawText(g, "Level " + level.getNumber() + ": " + level.getName() + "  -  quest "
                + quest.getNumberInLevel() + "/5", X + 12, y, GameConfig.FONT_SMALL, type.getPrimary());
        y += 8;
        y = section(g, fm, y, "DESCRIPTION", track.getQuestGiverName(level.getNumber()) + " needs your help to master "
                + quest.getConcept() + ".");
        y = section(g, fm, y, "OBJECTIVE", qm.getObjectiveText(type, quest));
        y = section(g, fm, y, "LEARNING OBJECTIVE", quest.getLearningObjective());
        y = section(g, fm, y, "REWARD", quest.getRewardText());

        // completion status: four check boxes
        y += 6;
        GameRenderer.drawText(g, "STATUS", X + 12, y + 10, GameConfig.FONT_SMALL, GameConfig.GOLD);
        int bx = X + 60;
        for (TrackProgress.Activity a : TrackProgress.Activity.values()) {
            boolean done = progress.isActivityDone(quest.getIndex(), a);
            g.setColor(GameConfig.INK);
            g.fillRect(bx, y + 2, 10, 10);
            g.setColor(done ? GameConfig.GREEN : new Color(0x4A4566));
            g.fillRect(bx + 1, y + 3, 8, 8);
            String label = a.name().substring(0, 1) + a.name().substring(1).toLowerCase();
            GameRenderer.drawText(g, label, bx + 14, y + 10, GameConfig.FONT_SMALL, done ? GameConfig.GREEN : GameConfig.CREAM);
            bx += 14 + fm.stringWidth(label) + 12;
        }
    }

    /** Draws a gold heading and wrapped text below it. Returns the next y position. */
    private int section(Graphics2D g, FontMetrics fm, int y, String heading, String text) {
        y += 12;
        GameRenderer.drawText(g, heading, X + 12, y, GameConfig.FONT_SMALL, GameConfig.GOLD);
        List<String> lines = GameRenderer.wrapText(fm, text, W - 24);
        for (String line : lines) {
            y += 11;
            GameRenderer.drawText(g, line, X + 12, y, GameConfig.FONT_SMALL, GameConfig.CREAM);
        }
        return y;
    }
}
