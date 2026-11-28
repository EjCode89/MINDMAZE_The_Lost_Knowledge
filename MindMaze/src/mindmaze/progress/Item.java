package mindmaze.progress;

import java.awt.Color;

// KIND OF ITEM
public class Item {

    private final String id;
    private final String name;
    private final ItemType type;
    private final String description;
    private final int power;      

    public Item(String id, String name, ItemType type, String description, int power) {
        this.id = id;
        this.name = name;
        this.type = type;
        this.description = description;
        this.power = power;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public ItemType getType() { return type; }
    public String getDescription() { return description; }
    public int getPower() { return power; }

    // ITEM'S CATEGORY
    public enum ItemType {
        WEAPON("Weapons", 0xE0485A), ARMOR("Armor", 0x4A8FE0), POTION("Potions", 0x58C764),
        SCROLL("Scrolls", 0xFFD45E), COLLECTIBLE("Badges", 0xB070FF), TITLE("Titles", 0xFF9B3D);

        private final String label;
        private final Color color;

        ItemType(String label, int color) {
            this.label = label;
            this.color = new Color(color);
        }

        public String getLabel() { return label; }
        public Color getColor() { return color; }
    }
}
