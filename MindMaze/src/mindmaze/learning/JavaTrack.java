package mindmaze.learning;

import java.awt.Color;
import java.util.Arrays;
import java.util.List;
import mindmaze.entity.NPC.NpcStyle;
import mindmaze.world.WorldBuilder;
import mindmaze.world.WorldContext;
import mindmaze.world.WorldData;
import mindmaze.world.WorldData.LevelGate;
import mindmaze.world.WorldMap.TileType;

/** JAVA KINGDOM: a medieval realm of forests, villages, mountains and a castle. */
public class JavaTrack extends LearningTrack {

    private static final String[] QUESTS = {
        "The First Spell|Introduction to Java and programming", "The Magic Syntax|Java program structure and main()",
        "The Speaking Spell|System.out.println() and System.out.print()", "The Comment Scroll|Single-line and multi-line comments",
        "The First Trial|Compiling, running, and debugging",
        "The Storage Crystal|Variables and declaration", "The Elemental Types|int, double, char, boolean, String",
        "The Arithmetic Cave|Arithmetic operators", "The Comparison Temple|Comparison and logical operators",
        "The Transformation Shrine|Type casting and Scanner input",
        "The Path of Choices|if and else", "The Multiple Gates|else if and nested conditions",
        "The Switch Labyrinth|switch statements", "The Endless Bridge|for and while loops",
        "The Repeating Dungeon|do-while, break, and continue",
        "The Power of Methods|Methods and declarations", "The Return Crystal|Parameters and return values",
        "The Overload Tower|Method overloading", "The Array Dungeon|Arrays and indexing",
        "The Sorting Arena|Traversal, searching, and basic sorting",
        "The Blueprint Forge|Classes and objects", "The Constructor Hall|Constructors and initialization",
        "The Encapsulation Vault|Access modifiers, getters, and setters", "The Inheritance Kingdom|Inheritance and polymorphism",
        "The Final Spell|Abstraction and interfaces"
    };

    public JavaTrack() {
        super(TrackType.JAVA,
            new String[] {"The Awakening of Java", "The Variable Forest", "The Forest of Decisions", "The Method Mountains", "The Object-Oriented Citadel"},
            new String[] {"The Syntax Guardian", "The Data Golem", "The Logic Dragon", "The Array Behemoth", "The Overlord of Objects"},
            new String[] {
                "Display the player's name, character level, class, and welcome message using Java.",
                "Create a character status program that accepts the name, age, health, and level and displays the details.",
                "Create a turn-based battle where the player chooses an attack and the enemy loses health until one side wins.",
                "Build an inventory system using arrays and methods, allowing display, searching, and item-value calculations.",
                "Create a mini RPG system with a Character base class, Warrior, Mage, and Archer subclasses, constructors, encapsulation, different attacks, and battle simulation."},
            QUESTS,
            new String[] {"Elder Syntax", "Ranger Varo", "Sir Branch", "Mage Method", "Archmage Classa"});
    }

    @Override
    public WorldData createWorld(WorldContext context) {
        WorldBuilder b = new WorldBuilder(TileType.PINE);               // the whole kingdom starts as dense forest...
        WorldData data = new WorldData(b.getMap());
        int[][] zones = {{10, 36}, {30, 36}, {12, 22}, {34, 8}, {52, 28}};
        TileType[] floors = {TileType.GRASS, TileType.GRASS_ALT, TileType.GRASS, TileType.PLAZA_SAND, TileType.PLAZA_SAND};
        for (int i = 0; i < 5; i++) {                                    // ...then clearings and cobblestone roads are carved out
            b.rect(zones[i][0] - 4, zones[i][1] - 3, 9, 7, floors[i]);
        }
        b.road(TileType.STONE, 3, 10, 36, 30, 36, 30, 22, 12, 22, 12, 8, 34, 8, 52, 8, 52, 28);
        b.rect(19, 13, 7, 4, TileType.GRASS).road(TileType.STONE, 3, 22, 22, 22, 15);       // side clearing for the scribe

        NpcStyle[] styles = {NpcStyle.ELDER, NpcStyle.RANGER, NpcStyle.KNIGHT, NpcStyle.WIZARD, NpcStyle.WIZARD};
        for (int i = 0; i < 5; i++) {
            addZone(data, b, context, i + 1, zones[i][0], zones[i][1], styles[i], 4, zones[i][1] - 4,
                    TileType.CASTLE_ROOF, TileType.CASTLE_WALL, TileType.BOSS_DOOR_JAVA);
        }
        addEntrance(data, b, context, 10, 36, NpcStyle.SCRIBE);
        addHintNpc(data, context, 22, 14);

        // village houses and the magic library (purple roof) in the first plaza
        b.building(6, 38, 3, 2, 1, TileType.ROOF_RED, TileType.WALL_WOOD, TileType.DOOR_WOOD);
        b.building(12, 38, 3, 2, 1, TileType.ROOF_PURPLE, TileType.WALL_WOOD, TileType.DOOR_WOOD);
        b.rect(32, 38, 3, 2, TileType.WATER);                                                // pond in the Variable Forest

        // decorations
        b.scatter(6, 33, 9, 7, TileType.FLOWER, 10, 1, TileType.GRASS);
        b.scatter(26, 33, 9, 7, TileType.FLOWER_YELLOW, 14, 2, TileType.GRASS_ALT);
        b.scatter(26, 33, 9, 7, TileType.ROCK, 5, 3, TileType.GRASS_ALT);
        b.scatter(8, 19, 9, 7, TileType.ROCK, 4, 4, TileType.GRASS);
        b.scatter(30, 5, 9, 7, TileType.ROCK, 9, 5, TileType.PLAZA_SAND);
        b.scatter(48, 25, 9, 7, TileType.ROCK, 4, 6, TileType.PLAZA_SAND);

        data.addLevelGate(new LevelGate(2, 20, 35, 1, 3, TileType.GATE_IRON, TileType.STONE));
        data.addLevelGate(new LevelGate(3, 29, 29, 3, 1, TileType.GATE_IRON, TileType.STONE));
        data.addLevelGate(new LevelGate(4, 11, 15, 3, 1, TileType.GATE_IRON, TileType.STONE));
        data.addLevelGate(new LevelGate(5, 51, 18, 3, 1, TileType.GATE_IRON, TileType.STONE));
        return data;
    }

    @Override public Color getBackgroundColor() { return new Color(0x14301F); }
    @Override public boolean hasSky() { return false; }

    @Override
    public List<String> getWelcomePages(String playerName) {
        return Arrays.asList("Welcome to the Java Kingdom, " + playerName + "! Here, spells are written in Java and every program starts with main().",
                "Follow the cobblestone road. Talk to Elder Syntax in the village - he has your first quest!");
    }

    @Override
    public String[] getTips() {
        return new String[] {
            "Every Java statement ends with a semicolon ;",
            "Java is case-sensitive: System is not the same as system.",
            "Start counting at 0 - the first item of an array is index 0.",
            "Use meaningful variable names like playerHealth instead of x."};
    }

    @Override public String getHintNpcName() { return "Scribe Debug"; }
    @Override public String getGuideNpcName() { return "Guide Pip"; }
    @Override public NpcStyle getHintStyle() { return NpcStyle.SCRIBE; }
    @Override public String getFinalReward() { return "Java Apprentice title, exclusive armor, Java Kingdom Champion badge"; }
}
