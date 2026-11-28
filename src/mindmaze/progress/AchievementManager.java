package mindmaze.progress;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Properties;
import java.util.function.Consumer;

// LIST OF ACHIEVMENTS 
public class AchievementManager implements Saveable {

    public static final String FIRST_ADVENTURE = "first_adventure";
    public static final String FIRST_QUEST = "first_quest";
    public static final String FIRST_LEVEL_UP = "first_level_up";
    public static final String JAVA_BEGINNER = "java_beginner";
    public static final String PYTHON_EXPLORER = "python_explorer";
    public static final String CPP_APPRENTICE = "cpp_apprentice";
    public static final String HTML_INITIATE = "html_initiate";
    public static final String LOOP_MASTER = "loop_master";
    public static final String VARIABLE_COLLECTOR = "variable_collector";
    public static final String DEBUGGING_EXPERT = "debugging_expert";
    public static final String BOSS_SLAYER = "boss_slayer";
    public static final String FOUR_CHAMPION = "four_champion";

    private final List<Achievement> achievements = new ArrayList<>();
    private Consumer<Achievement> unlockListener;

    public AchievementManager() {
        add(FIRST_ADVENTURE, "First Adventure", "Start your journey.");
        add(FIRST_QUEST, "First Quest Completed", "Complete your first quest.");
        add(FIRST_LEVEL_UP, "First Level Up", "Reach player level 2.");
        add(JAVA_BEGINNER, "Java Beginner", "Finish Level 1 in Java Kingdom.");
        add(PYTHON_EXPLORER, "Python Explorer", "Finish Level 1 in Python Isles.");
        add(CPP_APPRENTICE, "C++ Apprentice", "Finish Level 1 in C++ Wildlands.");
        add(HTML_INITIATE, "HTML Initiate", "Finish Level 1 in Frontend Realm.");
        add(LOOP_MASTER, "Loop Master", "Complete any loop quest.");
        add(VARIABLE_COLLECTOR, "Variable Collector", "Complete a variables quest.");
        add(DEBUGGING_EXPERT, "Debugging Expert", "Solve 5 identify-the-error tasks.");
        add(BOSS_SLAYER, "Boss Slayer", "Defeat your first boss.");
        add(FOUR_CHAMPION, "Four Kingdom Champion", "Win the final boss in all 4 tracks.");
    }

    private void add(String id, String title, String description) {
        achievements.add(new Achievement(id, title, description));
    }

    public void setUnlockListener(Consumer<Achievement> listener) { this.unlockListener = listener; }

    public List<Achievement> getAll() { return Collections.unmodifiableList(achievements); }

    // UNLOCKS AN ACHIEVEMENT
    public boolean unlock(String id) {
        for (Achievement a : achievements) {
            if (a.getId().equals(id)) {
                if (a.isUnlocked()) {
                    return false;
                }
                a.unlock();
                if (unlockListener != null) {
                    unlockListener.accept(a);
                }
                return true;
            }
        }
        return false;
    }

    public int getUnlockedCount() {
        int count = 0;
        for (Achievement a : achievements) {
            if (a.isUnlocked()) {
                count++;
            }
        }
        return count;
    }

    public void reset() {
        for (Achievement a : achievements) {
            a.lock();
        }
    }

    @Override
    public void writeTo(Properties data) {
        StringBuilder ids = new StringBuilder();
        for (Achievement a : achievements) {
            if (a.isUnlocked()) {
                if (ids.length() > 0) {
                    ids.append(',');
                }
                ids.append(a.getId());
            }
        }
        data.setProperty("achievements.unlocked", ids.toString());
    }

    @Override
    public void readFrom(Properties data) {
        reset();
        String saved = data.getProperty("achievements.unlocked", "");
        for (String id : saved.split(",")) {
            for (Achievement a : achievements) {
                if (a.getId().equals(id.trim())) {
                    a.unlock(); 
                }
            }
        }
    }

    public static class Achievement {

        private final String id;
        private final String title;
        private final String description;
        private boolean unlocked;

        public Achievement(String id, String title, String description) {
            this.id = id;
            this.title = title;
            this.description = description;
        }

        public String getId() { return id; }
        public String getTitle() { return title; }
        public String getDescription() { return description; }
        public boolean isUnlocked() { return unlocked; }

        void unlock() { unlocked = true; }
        void lock() { unlocked = false; }
    }
}
