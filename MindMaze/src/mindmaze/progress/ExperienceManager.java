package mindmaze.progress;

// LEVELING FORMULA OF THE GAME
public final class ExperienceManager {

    public static final int MAX_LEVEL = 99;

    private ExperienceManager() { }

    public static int xpForNextLevel(int currentLevel) {
        int nextLevel = currentLevel + 1;
        return 100 + 50 * (nextLevel - 1);
    }

    public static double progress(int xpInLevel, int currentLevel) {
        return Math.min(1.0, xpInLevel / (double) xpForNextLevel(currentLevel));
    }
    
    public enum XpReward {
        LESSON(20), CHECKPOINT(15), QUIZ(30),
        CODING_EASY(40), CODING_MEDIUM(70), CODING_HARD(100),
        BOSS(200), LEVEL_COMPLETE(150);

        private final int xp;

        XpReward(int xp) { this.xp = xp; }

        public int getXp() { return xp; }
    }
}
