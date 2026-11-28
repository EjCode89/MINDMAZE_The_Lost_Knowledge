package mindmaze.progress;

import java.util.ArrayList;
import java.util.List;
import mindmaze.core.GameState;
import mindmaze.core.GameState.NotificationListener;
import mindmaze.learning.LearningTrack;
import mindmaze.learning.LearningTrack.Quest;
import mindmaze.learning.TrackType;
import mindmaze.progress.ExperienceManager.XpReward;

// PROGRESSION RULES
public class ProgressManager {

    private static final int[] LOOP_QUESTS = {13, 14};    
    private static final int VARIABLE_QUEST = 5;          

    private final GameState state;

    public ProgressManager(GameState state) { this.state = state; }

    public int completeActivity(Quest quest, TrackProgress.Activity activity) {
        TrackProgress progress = state.getTrackProgress(quest.getTrack());
        if (!progress.completeActivity(quest.getIndex(), activity)) {
            return 0;
        }
        XpReward reward;
        String label;
        switch (activity) {
            case LESSON: reward = XpReward.LESSON; label = "Lesson complete"; break;
            case CHECKPOINT: reward = XpReward.CHECKPOINT; label = "Checkpoint passed"; break;
            case QUIZ: reward = XpReward.QUIZ; label = "Quiz passed"; break;
            default: reward = quest.getCodingReward(); label = "Coding challenge solved"; break;
        }
        state.awardXp(reward.getXp(), label);
        if (progress.isQuestCompleted(quest.getIndex())) {
            onQuestCompleted(quest);
        }
        state.save();
        return reward.getXp();
    }

    // REMEMBERS BEST PERCENTAGE
    public void recordAssessmentScore(Quest quest, TrackProgress.Activity activity, int percent) {
        state.getTrackProgress(quest.getTrack()).recordScore(quest.getIndex(), activity, percent);
    }

    // COUNTS SOLVED QUESTION
    public void recordErrorFound() {
        state.addErrorFound();
        if (state.getErrorsFound() >= 5) {
            state.getAchievements().unlock(AchievementManager.DEBUGGING_EXPERT);
        }
    }

    private void onQuestCompleted(Quest quest) {
        TrackType track = quest.getTrack();
        state.getAchievements().unlock(AchievementManager.FIRST_QUEST);
        state.getInventory().add(ItemCatalog.healthPotion());
        state.notifyPlayer(NotificationListener.Kind.SUCCESS, "Quest complete!", quest.getTitle() + "  (+1 Health Potion)");

        for (int loop : LOOP_QUESTS) {
            if (quest.getIndex() == loop) {
                state.getAchievements().unlock(AchievementManager.LOOP_MASTER);
            }
        }

        if (quest.getIndex() == VARIABLE_QUEST) {
            state.getAchievements().unlock(AchievementManager.VARIABLE_COLLECTOR);
        }
        int level = quest.getLevelNumber();
        if (state.getQuestManager().areLevelQuestsComplete(track, level)) {
            state.getInventory().add(ItemCatalog.levelScroll(track, level));
            state.notifyPlayer(NotificationListener.Kind.SUCCESS, "All quests of level " + level + " done!",
                    "The boss gate is ready. Good luck!");
        }
    }

    public BossOutcome completeBoss(TrackType track, int level, int score) {
        TrackProgress progress = state.getTrackProgress(track);
        boolean first = progress.recordBossResult(level, score);
        List<String> lines = new ArrayList<>();
        if (!first) {
            state.save();
            return new BossOutcome(false, 0, lines);
        }
        LearningTrack lt = LearningTrack.forType(track);
        int xp = 0;
        state.awardXp(XpReward.BOSS.getXp(), "Boss defeated: " + lt.getLevel(level).getBossName());
        xp += XpReward.BOSS.getXp();
        lines.add("+" + XpReward.BOSS.getXp() + " XP for defeating the boss");
        if (progress.isLevelComplete(level)) {
            state.awardXp(XpReward.LEVEL_COMPLETE.getXp(), "Level " + level + " complete!");
            xp += XpReward.LEVEL_COMPLETE.getXp();
            lines.add("+" + XpReward.LEVEL_COMPLETE.getXp() + " XP level bonus");
        }
        Item drop = ItemCatalog.bossReward(track, level);
        state.getInventory().add(drop);
        lines.add("Item: " + drop.getName());

        AchievementManager achievements = state.getAchievements();
        achievements.unlock(AchievementManager.BOSS_SLAYER);
        if (level == 1) {
            achievements.unlock(firstLevelAchievement(track));
        }
        if (level < 5) {
            lines.add("Level " + (level + 1) + " is now unlocked!");
        } else {
            state.getInventory().add(ItemCatalog.title(track));
            state.getInventory().add(ItemCatalog.badge(track));
            lines.add("Title: " + ItemCatalog.title(track).getName());
            lines.add("Badge: " + ItemCatalog.badge(track).getName());
        }
        state.notifyPlayer(NotificationListener.Kind.SUCCESS, "Boss defeated!", lt.getLevel(level).getBossName() + " has fallen.");
        state.save();
        return new BossOutcome(true, xp, lines);
    }

    private static String firstLevelAchievement(TrackType track) {
        return AchievementManager.JAVA_BEGINNER;
    }

    public record BossOutcome(boolean newlyDefeated, int xpAwarded, List<String> rewardLines) { }
}
