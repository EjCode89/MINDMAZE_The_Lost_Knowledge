package mindmaze.learning;

import mindmaze.core.GameState;
import mindmaze.learning.LearningTrack.Quest;
import mindmaze.progress.TrackProgress;

// MANAGES QUESTS
public class QuestManager {

    public enum Status { COMPLETED, CURRENT, UNLOCKED, LOCKED }

    private final GameState state;

    public QuestManager(GameState state) { this.state = state; }

    private TrackProgress progress(TrackType track) { return state.getTrackProgress(track); }

    public boolean isLevelUnlocked(TrackType track, int level) { return progress(track).isLevelUnlocked(level); }

    public int countCompletedQuests(TrackType track, int level) {
        int count = 0;
        for (Quest quest : LearningTrack.forType(track).getLevel(level).getQuests()) {
            if (progress(track).isQuestCompleted(quest.getIndex())) {
                count++;
            }
        }
        return count;
    }

    public boolean areLevelQuestsComplete(TrackType track, int level) {
        return countCompletedQuests(track, level) == TrackProgress.QUESTS_PER_LEVEL;
    }

    public boolean isBossDefeated(TrackType track, int level) { return progress(track).isBossDefeated(level); }

    public boolean isBossAvailable(TrackType track, int level) {
        return isLevelUnlocked(track, level) && areLevelQuestsComplete(track, level) && !isBossDefeated(track, level);
    }

    public Quest getFirstIncompleteQuest(TrackType track, int level) {
        for (Quest quest : LearningTrack.forType(track).getLevel(level).getQuests()) {
            if (!progress(track).isQuestCompleted(quest.getIndex())) {
                return quest;
            }
        }
        return null;
    }

    public Quest getCurrentQuest(TrackType track) {
        for (int level = 1; level <= TrackProgress.LEVELS; level++) {
            if (!isLevelUnlocked(track, level)) {
                break;
            }
            Quest quest = getFirstIncompleteQuest(track, level);
            if (quest != null) {
                return quest;
            }
        }
        return null;
    }

    public Status getStatus(TrackType track, Quest quest) {
        if (progress(track).isQuestCompleted(quest.getIndex())) {
            return Status.COMPLETED;
        }
        if (!isLevelUnlocked(track, quest.getLevelNumber())) {
            return Status.LOCKED;
        }
        Quest current = getCurrentQuest(track);
        return (current != null && current.getIndex() == quest.getIndex()) ? Status.CURRENT : Status.UNLOCKED;
    }

    public String getObjectiveText(TrackType track, Quest quest) {
        LearningTrack lt = LearningTrack.forType(track);
        TrackProgress questProgress = progress(track);
        int i = quest.getIndex();
        if (questProgress.isQuestCompleted(i)) {
            return "Quest complete! Continue with the next quest.";
        }
        if (!questProgress.isActivityDone(i, TrackProgress.Activity.LESSON)) {
            return "Talk to " + lt.getQuestGiverName(quest.getLevelNumber()) + " and study the lesson.";
        }
        if (!questProgress.isActivityDone(i, TrackProgress.Activity.CHECKPOINT)) {
            return "Pass the knowledge checkpoint.";
        }
        if (!questProgress.isActivityDone(i, TrackProgress.Activity.QUIZ)) {
            return "Pass the quiz.";
        }
        return "Solve the coding challenge.";
    }
}
