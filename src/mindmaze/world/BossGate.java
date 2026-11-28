package mindmaze.world;

import java.awt.Color;
import java.awt.Graphics2D;
import java.util.ArrayList;
import java.util.List;
import mindmaze.core.GameConfig;
import mindmaze.core.GameRenderer;
import mindmaze.entity.GameEntity;
import mindmaze.entity.Interactable;
import mindmaze.learning.LearningTrack;
import mindmaze.learning.LearningTrack.Level;
import mindmaze.learning.QuestManager;
import mindmaze.learning.TrackType;

// DOOR TO LEVEL'S BOSS
public class BossGate implements Interactable {

    private final WorldContext context;
    private final LearningTrack track;
    private final int level;
    private final int col;
    private final int row;

    public BossGate(WorldContext context, LearningTrack track, int level, int col, int row) {
        this.context = context;
        this.track = track;
        this.level = level;
        this.col = col;
        this.row = row;
    }

    public int getCol() { return col; }
    public int getRow() { return row; }
    public int getLevel() { return level; }
    private double centerX() { return col * GameConfig.TILE + 8; }
    private double centerY() { return row * GameConfig.TILE + 8; }

    @Override
    public String getPrompt() { return "Press E: " + track.getLevel(level).getBossName() + "'s gate"; }

    @Override
    public boolean isNear(GameEntity actor) { return actor.distanceTo(centerX(), centerY()) < 28; }

    @Override
    public void interact(GameEntity actor) {
        QuestManager qm = context.getState().getQuestManager();
        TrackType type = track.getType();
        Level info = track.getLevel(level);
        String boss = info.getBossName();
        List<String> pages = new ArrayList<>();
        Runnable after = null;
        if (!qm.isLevelUnlocked(type, level)) {
            pages.add("The gate is sealed by ancient magic. Defeat the boss of level " + (level - 1) + " first.");
        } else if (!qm.areLevelQuestsComplete(type, level)) {
            pages.add("Behind this gate waits " + boss + ". The door is sealed until you finish all 5 quests of this level.");
            pages.add("Quests finished: " + qm.countCompletedQuests(type, level) + " / 5. Ask the quest giver for the next one!");
        } else {
            pages.add(qm.isBossDefeated(type, level)
                    ? "You already defeated " + boss + ". Want to practice again? No XP is lost."
                    : "The gate opens... " + boss + " blocks your way!");
            pages.add("Boss challenge: " + info.getChallenge());
            after = () -> context.startBossBattle(type, info);
        }
        context.showDialogue("Boss Gate", pages, after);
    }

    public void drawMarker(Graphics2D g, int cameraX, int cameraY, double time) {
        QuestManager qm = context.getState().getQuestManager();
        if (qm.isBossAvailable(track.getType(), level)) {
            int x = (int) centerX() - cameraX;
            int y = (int) centerY() - cameraY - 14 - (int) (Math.abs(Math.sin(time * 4)) * 3);
            GameRenderer.drawTextCentered(g, "!", x, y, GameConfig.FONT_HEADING, new Color(0xFF4D5E));
        }
    }
}
