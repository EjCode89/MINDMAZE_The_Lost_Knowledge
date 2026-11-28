package mindmaze.world;

import java.util.List;
import mindmaze.core.GameState;
import mindmaze.learning.LearningTrack.Level;
import mindmaze.learning.LearningTrack.Quest;
import mindmaze.learning.TrackType;

public interface WorldContext {
    GameState getState();
    void showDialogue(String speaker, List<String> pages, Runnable onFinish);
    void startQuest(Quest quest);
    void startBossBattle(TrackType track, Level level);
    void exitWorld();
}
