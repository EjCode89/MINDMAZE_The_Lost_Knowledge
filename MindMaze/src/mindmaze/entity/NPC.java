package mindmaze.entity;

import java.awt.Color;
import java.awt.Graphics2D;
import java.util.ArrayList;
import java.util.List;
import mindmaze.core.AssetManager;
import mindmaze.core.GameConfig;
import mindmaze.core.GameRenderer;
import mindmaze.learning.LearningTrack;
import mindmaze.learning.LearningTrack.Level;
import mindmaze.learning.LearningTrack.Quest;
import mindmaze.learning.QuestManager;
import mindmaze.learning.TrackType;
import mindmaze.world.WorldContext;

// NPC BASE CLASS
public abstract class NPC extends GameEntity implements Interactable {

    private final NpcStyle style;
    protected final WorldContext context;
    private double time;

    // CONSTRUCTOR
    protected NPC(String name, int col, int row, NpcStyle style, WorldContext context) {
        super(name, col * GameConfig.TILE + 8, row * GameConfig.TILE + 14, 10, 6);
        this.style = style;
        this.context = context;
    }

    // ABSTRACT METHODS
    public abstract void talk(Player player);

    // NOTIFICATION MARKER (!) ABOVE NPCS
    public String getMarker() { return ""; }

    public Color getMarkerColor() { return GameConfig.GOLD; }

    @Override
    public String getPrompt() { return "Press E to talk to " + getName(); }

    @Override
    public boolean isNear(GameEntity actor) { return actor.distanceTo(getX(), getY()) < 28; }

    @Override
    public void interact(GameEntity actor) {
        faceToward(actor);
        if (actor instanceof Player) {
            talk((Player) actor);
        }
    }

    public void faceToward(GameEntity other) {
        double dx = other.getX() - getX();
        double dy = other.getY() - getY();
        if (Math.abs(dx) > Math.abs(dy)) {
            setFacing(dx < 0 ? Direction.LEFT : Direction.RIGHT);
        } else {
            setFacing(dy < 0 ? Direction.UP : Direction.DOWN);
        }
    }

    @Override
    public void update(double dt) { time += dt; }

    @Override
    public void draw(Graphics2D g, int cameraX, int cameraY) {
        int feetX = (int) getX() - cameraX;
        int feetY = (int) getY() - cameraY;
        g.setColor(new Color(0, 0, 0, 70));
        g.fillOval(feetX - 6, feetY - 4, 12, 5);
        int breathe = (int) (Math.sin(time * 3) * 0.6 + 0.5);            // tiny idle bounce
        g.drawImage(AssetManager.getInstance().getCharacterFrame(style, getFacing(), 0),
                feetX - AssetManager.SPRITE_W / 2, feetY - AssetManager.SPRITE_H + 3 - breathe, null);
        String marker = getMarker();
        if (!marker.isEmpty()) {
            int bob = (int) (Math.abs(Math.sin(time * 4)) * 3);
            GameRenderer.drawTextCentered(g, marker, feetX, feetY - AssetManager.SPRITE_H - 2 - bob,
                    GameConfig.FONT_HEADING, getMarkerColor());
        }
    }

    // NPC STYLES
    public enum NpcStyle implements SpriteLook {

        ELDER(0xDDDDE8, 0xF2C29B, 0x6B4FA8, 0x4D3880, 0x3A2A22, 0xFFD45E, 0, false, -1),
        WIZARD(0xCCCCDD, 0xE6B48C, 0x3D5FD0, 0x2A3C8C, 0x2A2A40, 0xFFD45E, 0, false, 0x2A3C8C),
        RANGER(0x6B3F22, 0xD9A273, 0x3F8F4A, 0x5A4630, 0x3A2A22, 0xB5651D, 0, false, 0x5A4630),
        KNIGHT(0x1B1B2B, 0xF2C29B, 0x9D98B0, 0x6A6780, 0x3A3A52, 0xE0485A, 0, false, 0x8D8AA0),
        MINER(0x3A2A22, 0xD9A273, 0xE8A62C, 0x3A3A52, 0x3A2A22, 0xFFFFFF, 0, false, 0xFFD45E),
        DRUID(0x3FA86A, 0xF6CFAE, 0x2F7D46, 0x6B4226, 0x3A2A22, 0xF5D94A, 2, true, -1),
        SCRIBE(0xA1342F, 0xF6CFAE, 0xB5651D, 0x4A2F22, 0x3A2A22, 0xFFF0A0, 3, true, -1),
        ROBOT(0x8D98B2, 0xB9C4D8, 0x25F2FF, 0x2A3140, 0x3C4458, 0xFF3DF0, 0, false, 0x6A7490);

        private final Color hair, skin, top, bottom, shoe, accent;
        private final int hairStyle;
        private final boolean girl;
        private final Color hat;

        NpcStyle(int hair, int skin, int top, int bottom, int shoe, int accent, int hairStyle, boolean girl, int hat) {
            this.hair = new Color(hair);
            this.skin = new Color(skin);
            this.top = new Color(top);
            this.bottom = new Color(bottom);
            this.shoe = new Color(shoe);
            this.accent = new Color(accent);
            this.hairStyle = hairStyle;
            this.girl = girl;
            this.hat = hat < 0 ? null : new Color(hat);
        }

        @Override public String getSpriteId() { return "NPC_" + name(); }
        @Override public Color getHair() { return hair; }
        @Override public Color getSkin() { return skin; }
        @Override public Color getTop() { return top; }
        @Override public Color getBottom() { return bottom; }
        @Override public Color getShoe() { return shoe; }
        @Override public Color getAccent() { return accent; }
        @Override public int getHairStyle() { return hairStyle; }
        @Override public boolean isGirl() { return girl; }
        @Override public Color getHat() { return hat; }
    }

    // GUIDE NPC CLASS
    public static class GuideNPC extends NPC {

        public GuideNPC(String name, NpcStyle style, int col, int row, WorldContext context) {
            super(name, col, row, style, context);
        }

        @Override
        public void talk(Player player) {
            List<String> pages = new ArrayList<>();
            pages.add("Hello, " + player.getName() + "! Each kingdom has 5 levels. Talk to the NPC with a golden ! to get a quest.");
            pages.add("Every quest has a lesson, a checkpoint, a quiz and a coding challenge. Finish all 5 quests, then beat the level boss.");
            pages.add("Open the Quest button (Q) to see your goal and the Roadmap button (R) to see the whole path. Gates open when you defeat a boss.");
            pages.add("The pause button (ESC) saves your place. Good luck, hero!");
            context.showDialogue(getName(), pages, null);
        }
    }

    // HELPER NPC CLASS (GIVES TIPS AND REMINDERS)
    public static class HintNPC extends NPC {

        private final TrackType track;
        private final String[] tips;
        private int nextTip;

        public HintNPC(String name, NpcStyle style, int col, int row, WorldContext context, TrackType track, String[] tips) {
            super(name, col, row, style, context);
            this.track = track;
            this.tips = tips;
        }

        @Override
        public String getMarker() { return "?"; }

        @Override
        public Color getMarkerColor() { return GameConfig.LAVENDER; }

        @Override
        public void talk(Player player) {
            List<String> pages = new ArrayList<>();
            pages.add("Psst, " + player.getName() + "! Coding tip: " + tips[nextTip]);
            nextTip = (nextTip + 1) % tips.length;           // next time, a different tip
            Quest current = context.getState().getQuestManager().getCurrentQuest(track);
            if (current != null) {
                pages.add("Your current quest is \"" + current.getTitle() + "\". Re-read the lesson if a question is tricky!");
            }
            context.showDialogue(getName(), pages, null);
        }
    }

    // QUEST-GIVING NPC CLASS (GIVES QUESTS)
    public static class QuestGiverNPC extends NPC {

        private final LearningTrack track;
        private final int level;

        public QuestGiverNPC(String name, NpcStyle style, int col, int row, WorldContext context, LearningTrack track, int level) {
            super(name, col, row, style, context);
            this.track = track;
            this.level = level;
        }

        private QuestManager quests() { return context.getState().getQuestManager(); }

        @Override
        public String getMarker() {
            TrackType type = track.getType();
            if (quests().isLevelUnlocked(type, level) && quests().getFirstIncompleteQuest(type, level) != null) {
                return "!";
            }
            return "";
        }

        @Override
        public Color getMarkerColor() { return GameConfig.GOLD; }

        @Override
        public void talk(Player player) {
            TrackType type = track.getType();
            Level info = track.getLevel(level);
            List<String> pages = new ArrayList<>();
            Runnable after = null;

            if (!quests().isLevelUnlocked(type, level)) {
                pages.add("Greetings, " + player.getName() + ". I am " + getName() + " of " + info.getName() + ".");
                pages.add("This land is still sealed. Defeat the boss of level " + (level - 1) + " and come back!");
            } else {
                Quest quest = quests().getFirstIncompleteQuest(type, level);
                if (quest == null) {
                    pages.add("Magnificent, " + player.getName() + "! You finished every quest of " + info.getName() + ".");
                    pages.add(quests().isBossDefeated(type, level)
                            ? info.getBossName() + " has fallen. The road ahead is open!"
                            : "Now face " + info.getBossName() + " at the boss gate. Use everything you learned!");
                } else {
                    pages.add("Welcome, " + player.getName() + "! I am " + getName() + ". Today you will master: " + quest.getTitle() + ".");
                    pages.add(quest.getLearningObjective());
                    pages.add("Quest " + quest.getNumberInLevel() + " of 5 in " + info.getName() + ". Reward: " + quest.getTotalXp() + " XP.");
                    final Quest chosen = quest;
                    after = () -> context.startQuest(chosen);
                }
            }
            context.showDialogue(getName(), pages, after);
        }
    }
}
