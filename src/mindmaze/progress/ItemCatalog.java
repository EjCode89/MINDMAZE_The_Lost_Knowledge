package mindmaze.progress;

import mindmaze.learning.LearningTrack;
import mindmaze.learning.TrackType;
import mindmaze.progress.Item.ItemType;

// KNOWS EVERY ITEM OF THE GAME
public final class ItemCatalog {

    public static final int POTION_HEAL = 30;

    private static final String[][] BOSS_REWARDS = {
        {"Syntax Blade", "Data Golem Shield", "Dragon-Scale Armor", "Behemoth Hammer", "Apprentice Mage Armor"},
        {"Slime Wand", "Treant Bark Armor", "Hydra Fang Dagger", "Collector's Cloak", "Enchanted Forest Outfit"},
        {"Golem Wrench", "Titan Plate", "Knight's Loop Lance", "Guardian Shield", "Legendary Iron Hammer"},
        {"Markup Blade", "Beast Hide Jacket", "Slime King Scepter", "Dragon Layout Visor", "Cyber Costume"}
    };
    private static final boolean[][] IS_WEAPON = {
        {true, false, false, true, false}, {true, false, true, false, false},
        {true, false, true, false, true}, {true, false, true, false, false}
    };
    private static final String[] TITLES = {"Java Apprentice", "Python Explorer", "Iron Fortress", "Digital Architect"};
    private static final String[] BADGES = {"Java Kingdom Champion", "Python Kingdom Champion", "C++ Kingdom Champion", "Frontend Kingdom Champion"};

    private ItemCatalog() { }

    public static Item healthPotion() {
        return new Item("potion", "Health Potion", ItemType.POTION, "Restores " + POTION_HEAL + " health.", POTION_HEAL);
    }

    public static Item levelScroll(TrackType track, int level) {
        String levelName = LearningTrack.forType(track).getLevel(level).getName();
        return new Item("scroll:" + track.name() + ":" + level, "Scroll of " + levelName, ItemType.SCROLL,
                "Proof that you finished all quests of " + levelName + ".", 0);
    }

    public static Item bossReward(TrackType track, int level) {
        int t = track.ordinal();
        int l = level - 1;
        boolean weapon = IS_WEAPON[t][l];
        int bonus = weapon ? 3 + level * 2 : 2 + level * 2;
        return new Item("boss:" + track.name() + ":" + level, BOSS_REWARDS[t][l], weapon ? ItemType.WEAPON : ItemType.ARMOR,
                "Dropped by " + LearningTrack.forType(track).getLevel(level).getBossName() + ". +" + bonus + (weapon ? " attack." : " defense."), bonus);
    }

    public static Item badge(TrackType track) {
        return new Item("badge:" + track.name(), BADGES[track.ordinal()], ItemType.COLLECTIBLE,
                "A badge for mastering " + track.getDisplayName() + ".", 0);
    }

    public static Item title(TrackType track) {
        return new Item("title:" + track.name(), TITLES[track.ordinal()], ItemType.TITLE,
                "The title earned in " + track.getDisplayName() + ".", 0);
    }

    // REBUILDS ITEM BY ITS ID
    public static Item byId(String id) {
        try {
            String[] p = id.split(":");
            if (p.length == 1 && p[0].equals("potion")) {
                return healthPotion();
            }
            TrackType track = TrackType.fromSaveName(p.length > 1 ? p[1] : "");
            if (track == null) {
                return null;
            }
            switch (p[0]) {
                case "scroll": return levelScroll(track, checkLevel(Integer.parseInt(p[2])));
                case "boss": return bossReward(track, checkLevel(Integer.parseInt(p[2])));
                case "badge": return badge(track);
                case "title": return title(track);
                default: return null;
            }
        } catch (IllegalArgumentException | ArrayIndexOutOfBoundsException e) {
            return null;
        }
    }

    private static int checkLevel(int level) {
        if (level < 1 || level > 5) {
            throw new IllegalArgumentException("level");
        }
        return level;
    }
}
