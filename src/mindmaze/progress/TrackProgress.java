package mindmaze.progress;

import java.util.Properties;
import mindmaze.learning.TrackType;

public class TrackProgress implements Saveable {

    public static final int LEVELS = 5;
    public static final int QUESTS_PER_LEVEL = 5;
    public static final int TOTAL_QUESTS = LEVELS * QUESTS_PER_LEVEL;
    public static final int PASSING_SCORE = 70;

    // LEARNING ACTIVITIES OF A QUEST
    public enum Activity { LESSON, CHECKPOINT, QUIZ, CODING }

    public enum Status { NEW, IN_PROGRESS, COMPLETE }

    private final TrackType track;
    private final boolean[][] activityDone = new boolean[Activity.values().length][TOTAL_QUESTS];
    private final boolean[] bossDefeated = new boolean[LEVELS];
    private final int[] bossBestScore = new int[LEVELS];
    private final int[] checkpointBest = new int[TOTAL_QUESTS]; 
    private final int[] quizBest = new int[TOTAL_QUESTS];          

    public TrackProgress(TrackType track) { this.track = track; }

    public TrackType getTrack() { return track; }

    private static void checkQuest(int quest) {
        if (quest < 0 || quest >= TOTAL_QUESTS) {
            throw new IllegalArgumentException("Quest index must be 0-" + (TOTAL_QUESTS - 1));
        }
    }

    private static void checkLevel(int level) {
        if (level < 1 || level > LEVELS) {
            throw new IllegalArgumentException("Level must be 1-" + LEVELS);
        }
    }

    public boolean completeActivity(int quest, Activity activity) {
        checkQuest(quest);
        if (activityDone[activity.ordinal()][quest]) {
            return false;
        }
        activityDone[activity.ordinal()][quest] = true;
        return true;
    }

    public boolean isActivityDone(int quest, Activity activity) {
        checkQuest(quest);
        return activityDone[activity.ordinal()][quest];
    }

    public boolean isQuestCompleted(int quest) {
        for (Activity a : Activity.values()) {
            if (!isActivityDone(quest, a)) {
                return false;
            }
        }
        return true;
    }

    public int countActivity(Activity activity) {
        int count = 0;
        for (int q = 0; q < TOTAL_QUESTS; q++) {
            if (activityDone[activity.ordinal()][q]) {
                count++;
            }
        }
        return count;
    }

    public int getCompletedQuestCount() {
        int count = 0;
        for (int q = 0; q < TOTAL_QUESTS; q++) {
            if (isQuestCompleted(q)) {
                count++;
            }
        }
        return count;
    }

    // STORE BOSS SCORE
    public boolean recordBossResult(int level, int score) {
        checkLevel(level);
        int i = level - 1;
        bossBestScore[i] = Math.max(bossBestScore[i], Math.max(0, Math.min(100, score)));
        if (score >= PASSING_SCORE && !bossDefeated[i]) {
            bossDefeated[i] = true;
            return true;
        }
        return false;
    }

    public void recordScore(int quest, Activity activity, int percent) {
        checkQuest(quest);
        int value = Math.max(0, Math.min(100, percent));
        if (activity == Activity.CHECKPOINT) {
            checkpointBest[quest] = Math.max(checkpointBest[quest], value);
        } else if (activity == Activity.QUIZ) {
            quizBest[quest] = Math.max(quizBest[quest], value);
        }
    }

    public int getBestScore(int quest, Activity activity) {
        checkQuest(quest);
        if (activity == Activity.CHECKPOINT) {
            return checkpointBest[quest];
        }
        if (activity == Activity.QUIZ) {
            return quizBest[quest];
        }
        return 0;                               
    }

    public boolean isBossDefeated(int level) {
        checkLevel(level);
        return bossDefeated[level - 1];
    }

    public int getBossBestScore(int level) {
        checkLevel(level);
        return bossBestScore[level - 1];
    }

    public int getDefeatedBossCount() {
        int count = 0;
        for (boolean b : bossDefeated) {
            if (b) {
                count++;
            }
        }
        return count;
    }

    public boolean isLevelUnlocked(int level) {
        checkLevel(level);
        return level == 1 || bossDefeated[level - 2];
    }

    public boolean isLevelComplete(int level) {
        checkLevel(level);
        int first = (level - 1) * QUESTS_PER_LEVEL;
        for (int q = first; q < first + QUESTS_PER_LEVEL; q++) {
            if (!isQuestCompleted(q)) {
                return false;
            }
        }
        return bossDefeated[level - 1];
    }

    public int getCompletedLevelCount() {
        int count = 0;
        for (int level = 1; level <= LEVELS; level++) {
            if (isLevelComplete(level)) {
                count++;
            }
        }
        return count;
    }

    public int getMasteryPercent() {
        return (getCompletedQuestCount() + getDefeatedBossCount()) * 100 / (TOTAL_QUESTS + LEVELS);
    }

    public Status getStatus() {
        if (bossDefeated[LEVELS - 1] && getCompletedLevelCount() == LEVELS) {
            return Status.COMPLETE;
        }
        boolean started = getDefeatedBossCount() > 0;
        for (Activity a : Activity.values()) {
            started = started || countActivity(a) > 0;
        }
        return started ? Status.IN_PROGRESS : Status.NEW;
    }

    // SAVING / LOADING

    private String key(String name) { return "track." + track.name() + "." + name; }

    @Override
    public void writeTo(Properties data) {
        for (Activity a : Activity.values()) {
            data.setProperty(key(a.name().toLowerCase()), toBits(activityDone[a.ordinal()]));
        }
        data.setProperty(key("boss"), toBits(bossDefeated));
        StringBuilder scores = new StringBuilder();
        for (int i = 0; i < LEVELS; i++) {
            scores.append(i == 0 ? "" : ",").append(bossBestScore[i]);
        }
        data.setProperty(key("bossScores"), scores.toString());
        data.setProperty(key("checkpointScores"), join(checkpointBest));
        data.setProperty(key("quizScores"), join(quizBest));
    }

    private static String join(int[] values) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < values.length; i++) {
            sb.append(i == 0 ? "" : ",").append(values[i]);
        }
        return sb.toString();
    }

    private static void readScores(String text, int[] target) {
        if (text == null || text.isBlank()) {
            return;
        }
        String[] parts = text.split(",");
        if (parts.length != target.length) {
            throw new IllegalArgumentException("Bad score list");
        }
        for (int i = 0; i < parts.length; i++) {
            try {
                target[i] = Math.max(0, Math.min(100, Integer.parseInt(parts[i].trim())));
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("Bad score value");
            }
        }
    }

    @Override
    public void readFrom(Properties data) {
        for (Activity a : Activity.values()) {
            fromBits(Saveable.readString(data, key(a.name().toLowerCase())), activityDone[a.ordinal()]);
        }
        fromBits(Saveable.readString(data, key("boss")), bossDefeated);
        String[] scores = Saveable.readString(data, key("bossScores")).split(",");
        if (scores.length != LEVELS) {
            throw new IllegalArgumentException("Bad boss score list");
        }
        for (int i = 0; i < LEVELS; i++) {
            try {
                bossBestScore[i] = Math.max(0, Math.min(100, Integer.parseInt(scores[i].trim())));
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("Bad boss score value");
            }
        }
        readScores(data.getProperty(key("checkpointScores")), checkpointBest);
        readScores(data.getProperty(key("quizScores")), quizBest);
    }

    private static String toBits(boolean[] flags) {
        StringBuilder sb = new StringBuilder();
        for (boolean f : flags) {
            sb.append(f ? '1' : '0');
        }
        return sb.toString();
    }

    private static void fromBits(String text, boolean[] target) {
        if (text.length() != target.length) {
            throw new IllegalArgumentException("Bad progress length");
        }
        for (int i = 0; i < target.length; i++) {
            char c = text.charAt(i);
            if (c != '0' && c != '1') {
                throw new IllegalArgumentException("Bad progress character");
            }
            target[i] = (c == '1');
        }
    }
}
