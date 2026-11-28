package mindmaze.learning;

import java.awt.Color;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import mindmaze.entity.NPC.GuideNPC;
import mindmaze.entity.NPC.HintNPC;
import mindmaze.entity.NPC.NpcStyle;
import mindmaze.entity.NPC.QuestGiverNPC;
import mindmaze.progress.ExperienceManager.XpReward;
import mindmaze.world.BossGate;
import mindmaze.world.Portal;
import mindmaze.world.WorldBuilder;
import mindmaze.world.WorldContext;
import mindmaze.world.WorldData;
import mindmaze.world.WorldMap.TileType;

// BASE CLASS FOR THE JAVA LEARNING TRACK
public abstract class LearningTrack {

    private static final Map<TrackType, LearningTrack> CACHE = new EnumMap<>(TrackType.class);

    private final TrackType type;
    private final List<Level> levels = new ArrayList<>();
    private final String[] questGiverNames;

    // QUESTDATA ENTRIES
    protected LearningTrack(TrackType type, String[] levelNames, String[] bossNames, String[] challenges,
                            String[] questData, String[] questGiverNames) {
        this.type = type;
        this.questGiverNames = questGiverNames;
        for (int l = 0; l < 5; l++) {
            List<Quest> quests = new ArrayList<>();
            for (int q = 0; q < 5; q++) {
                int index = l * 5 + q;
                String[] parts = questData[index].split("\\|");
                quests.add(new Quest(type, index, parts[0], parts[1]));
            }
            levels.add(new Level(l + 1, levelNames[l], bossNames[l], challenges[l], quests));
        }
    }

    public static LearningTrack forType(TrackType type) {
    if (type != TrackType.JAVA) {
        throw new IllegalArgumentException("Unsupported learning track: " + type);
    }

    return CACHE.computeIfAbsent(type, t -> new JavaTrack());
}

    public TrackType getType() { return type; }
    public List<Level> getLevels() { return Collections.unmodifiableList(levels); }
    public Level getLevel(int number) { return levels.get(number - 1); }
    public Quest getQuest(int index) { return levels.get(index / 5).getQuests().get(index % 5); }
    public String getQuestGiverName(int level) { return questGiverNames[level - 1]; }

    // EACH KINGDOM DECISION

    /** Builds the whole map of the kingdom: terrain, NPCs, boss gates and level gates. */
    public abstract WorldData createWorld(WorldContext context);

    public abstract Color getBackgroundColor();

    /** True if the world is made of floating islands over an open sky. */
    public abstract boolean hasSky();

    public abstract List<String> getWelcomePages(String playerName);

    /** Short programming tips given by the hint NPC. */
    public abstract String[] getTips();

    public abstract String getHintNpcName();

    public abstract String getGuideNpcName();

    public abstract NpcStyle getHintStyle();

    /** Title, armor and badge for finishing the whole track. */
    public abstract String getFinalReward();

    // ----- shared helper used by every createWorld() -----

    /**
     * Adds everything that belongs to one level zone: the quest giver, the boss door (a small building
     * above the plaza) and the boss gate that can be interacted with.
     * (zoneCol, zoneRow) is the plaza center; doorRow is the row of the boss door tile.
     */
    protected void addZone(WorldData data, WorldBuilder builder, WorldContext context, int level,
                           int zoneCol, int zoneRow, NpcStyle giverStyle, int structureHeight, int doorRow,
                           TileType roof, TileType wall, TileType door) {
        builder.reserve(zoneCol - 3, zoneRow - 3, 8, 3);               // keep this strip free of decorations
        builder.building(zoneCol + 2, doorRow - structureHeight + 1, 3, structureHeight, structureHeight / 2, roof, wall, door);
        data.addZone(zoneCol, zoneRow);
        data.addNpc(new QuestGiverNPC(questGiverNames[level - 1], giverStyle, zoneCol - 2, zoneRow - 2, context, this, level));
        data.addBossGate(new BossGate(context, this, level, zoneCol + 3, doorRow));
    }

    /** The start plaza: the exit portal, the guide NPC and the spawn point. (c, r) is the plaza center. */
    protected void addEntrance(WorldData data, WorldBuilder builder, WorldContext context, int c, int r, NpcStyle guideStyle) {
        builder.rect(c - 3, r + 1, 1, 1, TileType.PEDESTAL).reserve(c - 3, r + 1, 1, 1);
        data.setExitPortal(new Portal((c - 3) * 16 + 8, (r + 1) * 16 + 8, "Kingdom Select portal", context::exitWorld));
        data.addNpc(new GuideNPC(getGuideNpcName(), guideStyle, c + 1, r - 2, context));
        data.setSpawn(c, r);
    }

    protected void addHintNpc(WorldData data, WorldContext context, int col, int row) {
        data.addNpc(new HintNPC(getHintNpcName(), getHintStyle(), col, row, context, type, getTips()));
    }

    /** One of the five levels of a track: five quests and a boss. */
    public static class Level {

        private final int number;
        private final String name;
        private final String bossName;
        private final String challenge;
        private final List<Quest> quests;

        public Level(int number, String name, String bossName, String challenge, List<Quest> quests) {
            this.number = number;
            this.name = name;
            this.bossName = bossName;
            this.challenge = challenge;
            this.quests = quests;
        }

        public int getNumber() { return number; }
        public String getName() { return name; }
        public String getBossName() { return bossName; }
        public String getChallenge() { return challenge; }
        public List<Quest> getQuests() { return Collections.unmodifiableList(quests); }
    }

    /**
     * One quest of a track (a track has 25). The lesson, quiz and coding content
     * is attached in the learning batches; this class holds what the world, quest panel and roadmap need.
     */
    public static class Quest {

        private final TrackType track;
        private final int index;        
        private final String title;
        private final String concept;
        private final XpReward codingReward;

        public Quest(TrackType track, int index, String title, String concept) {
            this.track = track;
            this.index = index;
            this.title = title;
            this.concept = concept;
            this.codingReward = pickCodingDifficulty(index);
        }

        /** Early quests have easy challenges, later ones get harder. */
        private static XpReward pickCodingDifficulty(int index) {
            int level = index / 5 + 1;
            int position = index % 5;
            if (level == 1 || position < 2) {
                return XpReward.CODING_EASY;
            }
            if (level <= 3 || position < 3) {
                return XpReward.CODING_MEDIUM;
            }
            return XpReward.CODING_HARD;
        }

        public TrackType getTrack() { return track; }
        public int getIndex() { return index; }
        public int getQuestNumber() { return index + 1; }
        public int getLevelNumber() { return index / 5 + 1; }
        public int getNumberInLevel() { return index % 5 + 1; }
        public String getTitle() { return title; }
        public String getConcept() { return concept; }
        public XpReward getCodingReward() { return codingReward; }

        public String getLearningObjective() { return "Learn: " + concept + "."; }

        // XP FOR FINISHING QUESTS
        public int getTotalXp() {
            return XpReward.LESSON.getXp() + XpReward.CHECKPOINT.getXp() + XpReward.QUIZ.getXp() + codingReward.getXp();
        }

        public String getRewardText() {
            return "+" + getTotalXp() + " XP (lesson " + XpReward.LESSON.getXp() + ", checkpoint " + XpReward.CHECKPOINT.getXp()
                    + ", quiz " + XpReward.QUIZ.getXp() + ", coding " + codingReward.getXp() + ")";
        }
    }
}
