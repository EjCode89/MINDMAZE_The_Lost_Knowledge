package mindmaze.entity;

import java.awt.Color;
import java.awt.Graphics2D;
import java.util.Properties;
import mindmaze.core.AssetManager;
import mindmaze.core.GameConfig;
import mindmaze.progress.ExperienceManager;
import mindmaze.progress.Saveable;
import mindmaze.world.WorldMap;

// THE PLAYER CHARACTER
public class Player extends GameEntity implements Saveable {

    private static final int[] WALK_CYCLE = {0, 1, 0, 2};

    private CharacterType characterType;
    private int level = 1;
    private int xp;            
    private int totalXp;       
    private int maxHealth = 100;
    private int health = 100;
    private int attack = 10;
    private int defense = 5;

    private double animationTime;
    private boolean moving;

    public Player(String name, CharacterType characterType) {
        super(validateName(name), 0, 0, 10, 6);
        if (characterType == null) {
            throw new IllegalArgumentException("A character design is required.");
        }
        this.characterType = characterType;
    }

    // VALIDATE PLAYER NAME
    public static String validateName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Please enter a name for your hero.");
        }
        String clean = name.trim();
        if (clean.length() > GameConfig.MAX_NAME_LENGTH) {
            throw new IllegalArgumentException("The name can have at most " + GameConfig.MAX_NAME_LENGTH + " characters.");
        }
        return clean;
    }

    // GETTERS
    public CharacterType getCharacterType() { return characterType; }
    public int getLevel() { return level; }
    public int getXp() { return xp; }
    public int getTotalXp() { return totalXp; }
    public int getXpToNextLevel() { return ExperienceManager.xpForNextLevel(level); }
    public double getXpProgress() { return ExperienceManager.progress(xp, level); }
    public int getMaxHealth() { return maxHealth; }
    public int getHealth() { return health; }
    public int getAttack() { return attack; }
    public int getDefense() { return defense; }

    // XP AND LEVELING
    public int addXp(int amount) {
        if (amount <= 0) {
            return 0;
        }
        totalXp += amount;
        xp += amount;
        int levelsGained = 0;
        while (level < ExperienceManager.MAX_LEVEL && xp >= getXpToNextLevel()) {
            xp -= getXpToNextLevel();
            level++;
            levelsGained++;
            // LEVEL UP REWARDS
            maxHealth += 10;
            attack += 2;
            defense += 1;
            health = maxHealth;
        }
        return levelsGained;
    }

    public void heal(int amount) { health = Math.min(maxHealth, health + Math.max(0, amount)); }

    public void takeDamage(int amount) { health = Math.max(0, health - Math.max(0, amount)); }

    // MOVEMENT 
    public boolean tryMove(double dx, double dy, WorldMap map) {
        if (dx == 0 && dy == 0) {
            moving = false;
            return false;
        }
        if (Math.abs(dx) > Math.abs(dy)) {
            setFacing(dx < 0 ? Direction.LEFT : Direction.RIGHT);
        } else {
            setFacing(dy < 0 ? Direction.UP : Direction.DOWN);
        }
        boolean moved = false;
        if (!map.collides(footprintAt(getX() + dx, getY()))) {
            setPosition(getX() + dx, getY());
            moved = true;
        }
        if (!map.collides(footprintAt(getX(), getY() + dy))) {
            setPosition(getX(), getY() + dy);
            moved = true;
        }
        moving = moved;
        return moved;
    }

    @Override
    public void update(double dt) {
        if (moving) {
            animationTime += dt;
        } else {
            animationTime = 0;
        }
    }

    @Override
    public void draw(Graphics2D g, int cameraX, int cameraY) {
        int frame = moving ? WALK_CYCLE[(int) (animationTime * 8) % WALK_CYCLE.length] : 0;
        int feetX = (int) Math.round(getX()) - cameraX;
        int feetY = (int) Math.round(getY()) - cameraY;
        g.setColor(new Color(0, 0, 0, 70));                       // soft shadow under the feet
        g.fillOval(feetX - 6, feetY - 4, 12, 5);
        g.drawImage(AssetManager.getInstance().getCharacterFrame(characterType, getFacing(), frame),
                feetX - AssetManager.SPRITE_W / 2, feetY - AssetManager.SPRITE_H + 3, null);
    }

    // SAVING AND LOADING
    @Override
    public void writeTo(Properties data) {
        data.setProperty("player.name", getName());
        data.setProperty("player.character", characterType.name());
        data.setProperty("player.level", String.valueOf(level));
        data.setProperty("player.xp", String.valueOf(xp));
        data.setProperty("player.totalXp", String.valueOf(totalXp));
        data.setProperty("player.maxHealth", String.valueOf(maxHealth));
        data.setProperty("player.health", String.valueOf(health));
        data.setProperty("player.attack", String.valueOf(attack));
        data.setProperty("player.defense", String.valueOf(defense));
    }

    @Override
    public void readFrom(Properties data) {
        String loadedName = validateName(Saveable.readString(data, "player.name"));
        CharacterType loadedType;
        try {
            loadedType = CharacterType.valueOf(Saveable.readString(data, "player.character"));
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Unknown character design in save file.");
        }
        int loadedLevel = Saveable.readInt(data, "player.level", 1, ExperienceManager.MAX_LEVEL);
        int loadedXp = Saveable.readInt(data, "player.xp", 0, Integer.MAX_VALUE);
        if (loadedLevel < ExperienceManager.MAX_LEVEL && loadedXp >= ExperienceManager.xpForNextLevel(loadedLevel)) {
            throw new IllegalArgumentException("XP does not match the level.");
        }
        int loadedMax = Saveable.readInt(data, "player.maxHealth", 1, 99999);

        setName(loadedName);
        characterType = loadedType;
        level = loadedLevel;
        xp = loadedXp;
        totalXp = Saveable.readInt(data, "player.totalXp", 0, Integer.MAX_VALUE);
        maxHealth = loadedMax;
        health = Saveable.readInt(data, "player.health", 0, loadedMax);
        attack = Saveable.readInt(data, "player.attack", 1, 99999);
        defense = Saveable.readInt(data, "player.defense", 0, 99999);
    }

    // CHARACTER DESIGNS (BOYS AND GIRLS)
    public enum CharacterType implements SpriteLook {

        BOY_A("Boy", "Design A", false, 0,
                0x6B3F22, 0xF2C29B, 0x3D7DE0, 0x2E3A66, 0x3A2A22, 0xFFD45E),
        BOY_B("Boy", "Design B", false, 1,
                0x1B1B2B, 0xD9A273, 0xE8662C, 0x3A3A52, 0xE8E8F0, 0xFF3D4D),
        GIRL_A("Girl", "Design A", true, 2,
                0xA1342F, 0xF6CFAE, 0xF06FB0, 0x8A3F8F, 0x5A2A3A, 0xFFF0A0),
        GIRL_B("Girl", "Design B", true, 3,
                0xF3D35C, 0xE6B48C, 0x2FB59A, 0x2B5F7A, 0x2A2A40, 0xFF6B8B);

        private final String gender;
        private final String design;
        private final boolean girl;
        private final int hairStyle;
        private final Color hair, skin, top, bottom, shoe, accent;

        CharacterType(String gender, String design, boolean girl, int hairStyle,
                      int hair, int skin, int top, int bottom, int shoe, int accent) {
            this.gender = gender;
            this.design = design;
            this.girl = girl;
            this.hairStyle = hairStyle;
            this.hair = new Color(hair);
            this.skin = new Color(skin);
            this.top = new Color(top);
            this.bottom = new Color(bottom);
            this.shoe = new Color(shoe);
            this.accent = new Color(accent);
        }

        @Override public String getSpriteId() { return name(); }
        @Override public Color getHat() { return null; }

        public String getGender() { return gender; }
        public String getDesign() { return design; }
        public String getDisplayName() { return gender + " - " + design; }
        @Override public boolean isGirl() { return girl; }
        @Override public int getHairStyle() { return hairStyle; }
        @Override public Color getHair() { return hair; }
        @Override public Color getSkin() { return skin; }
        @Override public Color getTop() { return top; }
        @Override public Color getBottom() { return bottom; }
        @Override public Color getShoe() { return shoe; }
        @Override public Color getAccent() { return accent; }
    }
}
