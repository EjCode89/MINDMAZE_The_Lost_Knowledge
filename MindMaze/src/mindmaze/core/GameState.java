package mindmaze.core;

import java.util.EnumMap;
import java.util.Map;
import java.util.Optional;
import java.util.Properties;
import mindmaze.entity.Player;
import mindmaze.entity.Player.CharacterType;
import mindmaze.learning.LearningTrack.Level;
import mindmaze.learning.LearningTrack.Quest;
import mindmaze.learning.QuestManager;
import mindmaze.learning.TrackType;
import mindmaze.progress.AchievementManager;
import mindmaze.progress.Inventory;
import mindmaze.progress.ProgressManager;
import mindmaze.progress.SaveManager;
import mindmaze.progress.SaveManager.SaveSummary;
import mindmaze.progress.Saveable;
import mindmaze.progress.Settings;
import mindmaze.progress.TrackProgress;

//CURRENT GAME SESSION / STATE
public class GameState implements Saveable {

    private Player player;
    private TrackType currentTrack;
    private boolean portalVisited;
    private final Map<TrackType, TrackProgress> trackProgress = new EnumMap<>(TrackType.class);

    private final Settings settings = new Settings();
    private final AchievementManager achievements = new AchievementManager();
    private final SaveManager saveManager = new SaveManager();
    private final QuestManager questManager = new QuestManager(this);
    private final ProgressManager progressManager = new ProgressManager(this);
    private final Inventory inventory = new Inventory();
    private int errorsFound;             // solved "identify the error" questions
    private NotificationListener listener;
    private Quest activeQuest;          // set when a quest NPC sends the player to a lesson
    private Level activeBossLevel;       // set when the player opens a boss gate
    private SaveSummary saveSummary;

    public GameState() {
        resetProgress();
        saveManager.loadSettings(settings);
        achievements.setUnlockListener(a -> {
            notifyPlayer(NotificationListener.Kind.ACHIEVEMENT, "Achievement unlocked!", a.getTitle());
            SoundManager.getInstance().play(SoundManager.Sfx.ACHIEVEMENT);
        });
        refreshSaveInfo();
    }

    // SIMPLE ACCESS

    public Player getPlayer() { return player; }
    public boolean hasPlayer() { return player != null; }
    public Settings getSettings() { return settings; }
    public QuestManager getQuestManager() { return questManager; }
    public ProgressManager getProgressManager() { return progressManager; }
    public Inventory getInventory() { return inventory; }
    public int getErrorsFound() { return errorsFound; }
    public void addErrorFound() { errorsFound++; }
    public Quest getActiveQuest() { return activeQuest; }
    public void setActiveQuest(Quest quest) { this.activeQuest = quest; }
    public Level getActiveBossLevel() { return activeBossLevel; }
    public void setActiveBossLevel(Level level) { this.activeBossLevel = level; }
    public AchievementManager getAchievements() { return achievements; }
    public TrackType getCurrentTrack() { return currentTrack; }
    public void setCurrentTrack(TrackType track) { this.currentTrack = track; }
    public boolean hasVisitedPortal() { return portalVisited; }
    public void markPortalVisited() { this.portalVisited = true; }
    public TrackProgress getTrackProgress(TrackType track) { return trackProgress.get(track); }
    public void setNotificationListener(NotificationListener listener) { this.listener = listener; }

    public void notifyPlayer(NotificationListener.Kind kind, String title, String detail) {
        if (listener != null) {
            listener.onNotify(kind, title, detail);
        }
    }

    private void resetProgress() {
        player = null;
        currentTrack = null;
        portalVisited = false;
        for (TrackType type : TrackType.values()) {
            trackProgress.put(type, new TrackProgress(type));
        }
        achievements.reset();
        inventory.clear();
        errorsFound = 0;
    }

    // --------------- GAME FLOW ---------------------------------

    // STARTS NEW GAME
    public void startNewGame(String heroName, CharacterType type) {
        Player newPlayer = new Player(heroName, type);       // validates the name first
        resetProgress();
        player = newPlayer;
        achievements.unlock(AchievementManager.FIRST_ADVENTURE);
        save();
    }

    // AWARDS AND GIVES XP TO PLAYER
    public int awardXp(int amount, String reason) {
        if (player == null || amount <= 0) {
            return 0;
        }
        int gained = player.addXp(amount);
        notifyPlayer(NotificationListener.Kind.INFO, "+" + amount + " XP", reason);
        if (gained > 0) {
            notifyPlayer(NotificationListener.Kind.LEVEL_UP, "LEVEL UP!", "You reached level " + player.getLevel());
            SoundManager.getInstance().play(SoundManager.Sfx.LEVEL_UP);
            achievements.unlock(AchievementManager.FIRST_LEVEL_UP);
        }
        return gained;
    }

    // SAVING AND LOADING

    public boolean hasSaveFile() { return saveManager.hasSave(); }
    public void refreshSaveInfo() { saveSummary = saveManager.peek().orElse(null); }
    public Optional<SaveSummary> getSaveSummary() { return Optional.ofNullable(saveSummary); }

    public boolean save() {
        if (player == null) {
            return false;
        }
        boolean ok = saveManager.save(this);
        if (!ok) {
            notifyPlayer(NotificationListener.Kind.ERROR, "Could not save", saveManager.getLastError());
        }
        refreshSaveInfo();
        return ok;
    }

    public void saveIfActive() { save(); }

    public void saveSettings() { saveManager.saveSettings(settings); }

    public SaveManager.LoadResult loadGame() {
        SaveManager.LoadResult result = saveManager.load(this);
        refreshSaveInfo();
        return result;
    }

    @Override
    public void writeTo(Properties data) {
        data.setProperty("state.portalVisited", String.valueOf(portalVisited));
        data.setProperty("state.currentTrack", currentTrack == null ? "NONE" : currentTrack.name());
        player.writeTo(data);
        for (TrackProgress progress : trackProgress.values()) {
            progress.writeTo(data);
        }
        achievements.writeTo(data);
        inventory.writeTo(data);
        data.setProperty("stats.errorsFound", String.valueOf(errorsFound));
    }

    // READ AND VALIDATES DATA FROM SAVE FILE
    @Override
    public void readFrom(Properties data) {
        Player loadedPlayer = new Player("Hero", CharacterType.BOY_A);
        loadedPlayer.readFrom(data);
        Map<TrackType, TrackProgress> loadedTracks = new EnumMap<>(TrackType.class);
        for (TrackType type : TrackType.values()) {
            TrackProgress progress = new TrackProgress(type);
            progress.readFrom(data);
            loadedTracks.put(type, progress);
        }
        int loadedErrors;
        try {
            loadedErrors = Math.max(0, Integer.parseInt(data.getProperty("stats.errorsFound", "0").trim()));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Bad statistics value");
        }
        Inventory loadedInventory = new Inventory();
        loadedInventory.readFrom(data);                              

        player = loadedPlayer;
        trackProgress.putAll(loadedTracks);
        errorsFound = loadedErrors;
        inventory.clear();
        for (Inventory.Entry e : loadedInventory.getEntries(null)) {
            inventory.add(e.item(), e.count());
        }
        portalVisited = Saveable.readBoolean(data, "state.portalVisited", false);
        currentTrack = TrackType.fromSaveName(data.getProperty("state.currentTrack", "NONE"));
        achievements.readFrom(data);
    }

    public interface NotificationListener {

        enum Kind { INFO, SUCCESS, ACHIEVEMENT, LEVEL_UP, ERROR }

        void onNotify(Kind kind, String title, String detail);
    }
}
