package mindmaze.core;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import mindmaze.entity.GameEntity.Direction;
import mindmaze.entity.GameEntity.SpriteLook;
import mindmaze.entity.NPC.NpcStyle;
import mindmaze.entity.Player.CharacterType;
import mindmaze.learning.TrackType;
import mindmaze.world.WorldMap.TileType;

// CREATES PIXEL ART OF THE GAME
public final class AssetManager {

    public static final int SPRITE_W = 18;
    public static final int SPRITE_H = 26;
    private static final int OUTLINE = 0xFF14102A;
    private static final AssetManager INSTANCE = new AssetManager();

    private final Map<String, BufferedImage> characterCache = new HashMap<>();
    private final Map<TileType, BufferedImage> tileCache = new EnumMap<>(TileType.class);

    private AssetManager() { }

    public static AssetManager getInstance() { return INSTANCE; }

    // LOADING
    public void preloadCharacters() {
        for (CharacterType type : CharacterType.values()) {
            for (Direction direction : Direction.values()) {
                for (int frame = 0; frame < 3; frame++) {
                    getCharacterFrame(type, direction, frame);
                }
            }
        }
    }

    public void preloadNpcs() {
        for (NpcStyle style : NpcStyle.values()) {
            for (Direction direction : Direction.values()) {
                getCharacterFrame(style, direction, 0);
            }
        }
    }

    public void preloadTiles() {
        for (TileType type : TileType.values()) {
            getTile(type);
        }
    }

    // CHARACTERS

    /** frame 0 = standing, 1 = left foot up, 2 = right foot up. */
    public BufferedImage getCharacterFrame(SpriteLook type, Direction direction, int frame) {
        String key = type.getSpriteId() + direction.name() + frame;
        return characterCache.computeIfAbsent(key, k -> buildCharacter(type, direction, frame));
    }

    public void drawCharacter(Graphics2D g, SpriteLook type, Direction direction, int frame, int x, int y, int scale) {
        g.drawImage(getCharacterFrame(type, direction, frame), x, y, SPRITE_W * scale, SPRITE_H * scale, null);
    }

    private BufferedImage buildCharacter(SpriteLook t, Direction d, int frame) {
        if (d == Direction.RIGHT) {                   
            return mirror(buildCharacter(t, Direction.LEFT, frame));
        }
        BufferedImage raw = new BufferedImage(16, 24, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = raw.createGraphics();
        boolean side = (d == Direction.LEFT);
        boolean up = (d == Direction.UP);
        int liftL = frame == 1 ? 1 : 0;
        int liftR = frame == 2 ? 1 : 0;

        // LEGS AND SHOES
        g.setColor(t.getBottom());
        g.fillRect(5, 18, 3, 3 - liftL);
        g.fillRect(8, 18, 3, 3 - liftR);
        g.setColor(t.getShoe());
        g.fillRect(5, 21 - liftL, 3, 2);
        g.fillRect(8, 21 - liftR, 3, 2);

        // BODY
        int tx = side ? 5 : 4;
        int tw = side ? 6 : 8;
        g.setColor(t.getTop());
        g.fillRect(tx, 11, tw, 7);
        if (t.getHairStyle() == 2) {                      // GIRL A WEAR DRESS
            g.fillRect(tx - 1, 15, tw + 2, 4);
        }
        g.setColor(t.getAccent());
        g.fillRect(tx, 11, tw, 1);                        // COLLAR
        if (t.getHairStyle() == 1) {
            g.fillRect(tx + 1, 15, tw - 2, 1);            // HOODIE POCKET LINE
        }

        // ARMS
        if (!side) {
            g.setColor(t.getTop());
            g.fillRect(3, 11, 1, 3);
            g.fillRect(12, 11, 1, 3);
            g.setColor(t.getSkin());
            g.fillRect(3, 14, 1, 3);
            g.fillRect(12, 14, 1, 3);
        } else {
            int swing = 0;                                      // ARMS AND LEG SWING
            if (frame == 1) {
                swing = -1;
            } else if (frame == 2) {
                swing = 1;
            }
            g.setColor(t.getTop());
            g.fillRect(7, 11, 2, 3);
            g.setColor(t.getSkin());
            g.fillRect(7, 14 + swing, 2, 3);
        }

        // HEAD
        g.setColor(t.getSkin());
        g.fillRect(4, 3, 8, 8);

        // HAIR
        g.setColor(t.getHair());
        g.fillRect(4, 2, 8, 3);
        if (up) {
            g.fillRect(4, 2, 8, 8);
        } else if (side) {
            g.fillRect(8, 3, 4, 6);
        } else {
            g.fillRect(4, 5, 1, 2);
            g.fillRect(11, 5, 1, 2);
        }
        switch (t.getHairStyle()) {
            case 1:                                       // SPIKY HAIR
                g.fillRect(5, 1, 2, 1);
                g.fillRect(8, 0, 2, 2);
                g.fillRect(10, 1, 2, 1);
                break;
            case 2:                                       // LONG HAIR
                if (up) {
                    g.fillRect(3, 2, 10, 12);
                } else if (side) {
                    g.fillRect(8, 3, 5, 11);
                } else {
                    g.fillRect(3, 4, 2, 10);
                    g.fillRect(11, 4, 2, 10);
                }
                break;
            case 3:                                       // PIGTAILS
                g.setColor(t.getHair());
                if (side) {
                    g.fillRect(10, 5, 3, 6);
                    g.setColor(t.getAccent());
                    g.fillRect(10, 5, 3, 1);
                } else {
                    g.fillRect(2, 5, 2, 6);
                    g.fillRect(12, 5, 2, 6);
                    g.setColor(t.getAccent());
                    g.fillRect(2, 5, 2, 1);
                    g.fillRect(12, 5, 2, 1);
                    g.fillRect(6, 1, 4, 1);
                }
                break;
            default:
                break;
        }

        // HAT
        if (t.getHat() != null) {
            g.setColor(t.getHat());
            g.fillRect(3, 2, 10, 2);
            g.fillRect(5, 0, 6, 2);
            g.setColor(t.getAccent());
            g.fillRect(5, 2, 6, 1);
        }

        // FACE
        if (!up) {
            g.setColor(new Color(0x2A1A3A));
            if (side) {
                g.fillRect(5, 7, 1, 2);
            } else {
                g.fillRect(6, 7, 1, 2);
                g.fillRect(9, 7, 1, 2);
            }
            if (t.isGirl()) {
                g.setColor(new Color(0xFF9AA8));
                if (side) {
                    g.fillRect(5, 9, 1, 1);
                } else {
                    g.fillRect(5, 9, 1, 1);
                    g.fillRect(10, 9, 1, 1);
                }
            }
        }
        g.dispose();
        return withOutline(raw);
    }

    private BufferedImage withOutline(BufferedImage raw) {
        BufferedImage padded = new BufferedImage(SPRITE_W, SPRITE_H, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = padded.createGraphics();
        g.drawImage(raw, 1, 1, null);
        g.dispose();
        BufferedImage result = new BufferedImage(SPRITE_W, SPRITE_H, BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < SPRITE_H; y++) {
            for (int x = 0; x < SPRITE_W; x++) {
                int argb = padded.getRGB(x, y);
                if ((argb >>> 24) != 0) {
                    result.setRGB(x, y, argb);
                } else if (opaque(padded, x - 1, y) || opaque(padded, x + 1, y)
                        || opaque(padded, x, y - 1) || opaque(padded, x, y + 1)) {
                    result.setRGB(x, y, OUTLINE);
                }
            }
        }
        return result;
    }

    private boolean opaque(BufferedImage img, int x, int y) {
        return x >= 0 && y >= 0 && x < img.getWidth() && y < img.getHeight() && (img.getRGB(x, y) >>> 24) != 0;
    }

    private BufferedImage mirror(BufferedImage src) {
        BufferedImage out = new BufferedImage(src.getWidth(), src.getHeight(), BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = out.createGraphics();
        g.drawImage(src, src.getWidth(), 0, -src.getWidth(), src.getHeight(), null);
        g.dispose();
        return out;
    }

    // TILES

    public BufferedImage getTile(TileType type) {
        return tileCache.computeIfAbsent(type, this::buildTile);
    }

    private BufferedImage buildTile(TileType type) {
        BufferedImage img = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        Random rnd = new Random(1000 + type.ordinal());
        switch (type) {
            case GRASS:
                paintGrass(g, rnd, false);
                break;
            case GRASS_ALT:
                paintGrass(g, rnd, true);
                break;
            case FLOWER:
                paintGrass(g, rnd, false);
                paintFlower(g, 4, 5, 0xFF6B8B);
                paintFlower(g, 11, 10, 0xFFFFFF);
                break;
            case FLOWER_YELLOW:
                paintGrass(g, rnd, true);
                paintFlower(g, 10, 4, 0xFFD45E);
                paintFlower(g, 4, 11, 0xFFD45E);
                break;
            case STONE:
                paintStone(g);
                break;
            case TREE:
                paintGrass(g, rnd, false);
                paintTree(g);
                break;
            case ROCK:
                paintGrass(g, rnd, true);
                paintRock(g);
                break;
            case WATER:
                g.setColor(new Color(0x3F8FE0));
                g.fillRect(0, 0, 16, 16);
                g.setColor(new Color(0x7CC4FF));
                g.fillRect(2, 4, 5, 1);
                g.fillRect(8, 10, 5, 1);
                break;
            case PEDESTAL:
                paintStone(g);
                g.setColor(new Color(0x6A6780));
                g.fillRect(2, 2, 12, 12);
                g.setColor(new Color(0x9D98B0));
                g.fillRect(3, 3, 10, 10);
                g.setColor(new Color(0x7CC4FF));
                g.fillRect(6, 6, 4, 4);
                break;
            default:
                paintStyled(g, type, rnd);                // KINGDOM TILES
                break;
        }
        g.dispose();
        return img;
    }

// DRAWS DATA-DRIVEN TILES OF KINGDOM
    private void paintStyled(Graphics2D g, TileType t, Random rnd) {
        Color c1 = t.getColor1();
        Color c2 = t.getColor2();
        Color c3 = t.getColor3();
        switch (t.getStyle()) {
            case NOISE:
                paintNoise(g, c1, c2, c3, rnd);
                break;
            case BRICK:
                paintBrick(g, c1, c2, c3);
                break;
            case SHINGLE:
                paintShingle(g, c1, c2, c3);
                break;
            case PLANK:
                paintPlank(g, c1, c2, c3);
                break;
            case DOOR:
                paintDoor(g, c1, c2, c3);
                break;
            case ARCH:
                paintArch(g, c1, c2, c3);
                break;
            case BARS:
                paintBars(g, c1, c2, c3);
                break;
            case PINE:
                paintPine(g, c1, c2, c3);
                break;
            default:
                break;
        }
    }

    private void paintNoise(Graphics2D g, Color c1, Color c2, Color c3, Random rnd) {
        fill(g, c1);
        g.setColor(c2);
        for (int i = 0; i < 12; i++) g.fillRect(rnd.nextInt(14), rnd.nextInt(15), 2, 1);
        g.setColor(c3);
        for (int i = 0; i < 6; i++) g.fillRect(rnd.nextInt(16), rnd.nextInt(16), 1, 1);
    }

    private void paintBrick(Graphics2D g, Color c1, Color c2, Color c3) {
        fill(g, c1);
        g.setColor(c2);
        g.fillRect(0, 0, 16, 1);
        g.fillRect(0, 8, 16, 1);
        g.fillRect(7, 1, 1, 7);
        g.fillRect(3, 9, 1, 7);
        g.fillRect(11, 9, 1, 7);
        g.setColor(c3);
        g.fillRect(1, 2, 3, 1);
        g.fillRect(9, 10, 2, 1);
    }

    private void paintShingle(Graphics2D g, Color c1, Color c2, Color c3) {
        fill(g, c1);
        for (int y = 3; y < 16; y += 4) {
            g.setColor(c2);
            g.fillRect(0, y, 16, 1);
            for (int x = (y / 4 % 2) * 4; x < 16; x += 8) g.fillRect(x, y - 3, 1, 3);
        }
        g.setColor(c3);
        g.fillRect(0, 0, 16, 1);
    }

    private void paintPlank(Graphics2D g, Color c1, Color c2, Color c3) {
        fill(g, c1);
        g.setColor(c2);
        g.fillRect(0, 5, 16, 1);
        g.fillRect(0, 10, 16, 1);
        g.fillRect(0, 15, 16, 1);
        g.fillRect(4, 0, 1, 5);
        g.fillRect(11, 6, 1, 4);
        g.fillRect(6, 11, 1, 4);
        g.setColor(c3);
        g.fillRect(0, 0, 16, 1);
    }

    private void paintDoor(Graphics2D g, Color c1, Color c2, Color c3) {
        fill(g, c2);
        g.setColor(c1);
        g.fillRect(2, 2, 12, 14);
        g.fillRect(3, 1, 10, 1);
        g.setColor(c2);
        g.fillRect(8, 2, 1, 14);
        g.setColor(c3);
        g.fillRect(6, 9, 1, 2);
        g.fillRect(10, 9, 1, 2);
    }

    //BOSS GATE
    private void paintArch(Graphics2D g, Color c1, Color c2, Color c3) {
        fill(g, c1);
        g.setColor(new Color(0x6A6780));
        g.fillRect(0, 0, 3, 16);
        g.fillRect(13, 0, 3, 16);
        g.fillRect(0, 0, 16, 3);
        g.setColor(new Color(0x9D98B0));
        g.fillRect(0, 0, 1, 16);
        g.fillRect(0, 0, 16, 1);
        for (int y = 4; y < 16; y++) {
            g.setColor(GameRenderer.lerp(c1, c2, Math.max(0, (y - 5) / 10.0)));
            g.fillRect(3, y, 10, 1);
        }
        g.setColor(c2);
        g.fillRect(7, 0, 2, 3);
        g.setColor(c3);
        g.fillRect(1, 5, 1, 2);
        g.fillRect(14, 5, 1, 2);
        g.fillRect(6, 8, 4, 1);
    }

    //GATE: BARS OF COLOR1 OVER A DARK BACKGROUND
    private void paintBars(Graphics2D g, Color c1, Color c2, Color c3) {
        fill(g, c2);
        g.setColor(c1);
        for (int x = 1; x < 16; x += 4) g.fillRect(x, 0, 2, 16);
        g.fillRect(0, 3, 16, 2);
        g.fillRect(0, 11, 16, 2);
        g.setColor(c3);
        for (int x = 1; x < 16; x += 4) g.fillRect(x, 0, 1, 16);
    }

    // DARK FOREST TREE
    private void paintPine(Graphics2D g, Color c1, Color c2, Color c3) {
        fill(g, c3);
        g.setColor(c1);
        g.fillRect(7, 0, 2, 2);
        g.fillRect(5, 2, 6, 3);
        g.fillRect(3, 5, 10, 3);
        g.fillRect(1, 8, 14, 4);
        g.fillRect(7, 12, 2, 4);
        g.setColor(c2);
        g.fillRect(7, 2, 2, 1);
        g.fillRect(5, 5, 3, 1);
        g.fillRect(3, 9, 4, 1);
    }

    private void fill(Graphics2D g, Color c) {
        g.setColor(c);
        g.fillRect(0, 0, 16, 16);
    }

    private void paintGrass(Graphics2D g, Random rnd, boolean alt) {
        g.setColor(alt ? new Color(0x4FBA5C) : new Color(0x58C764));
        g.fillRect(0, 0, 16, 16);
        g.setColor(new Color(0x449F50));
        for (int i = 0; i < 10; i++) {
            g.fillRect(rnd.nextInt(15), rnd.nextInt(14), 1, 2);
        }
        g.setColor(new Color(0x7BDC7A));
        for (int i = 0; i < 6; i++) {
            g.fillRect(rnd.nextInt(16), rnd.nextInt(16), 1, 1);
        }
    }

    private void paintFlower(Graphics2D g, int x, int y, int petal) {
        g.setColor(new Color(petal));
        g.fillRect(x, y - 1, 1, 1);
        g.fillRect(x - 1, y, 1, 1);
        g.fillRect(x + 1, y, 1, 1);
        g.fillRect(x, y + 1, 1, 1);
        g.setColor(new Color(0xFFD45E));
        g.fillRect(x, y, 1, 1);
    }

    private void paintStone(Graphics2D g) {
        g.setColor(new Color(0xB9B4C9));
        g.fillRect(0, 0, 16, 16);
        g.setColor(new Color(0x9D98B0));
        g.fillRect(0, 0, 16, 1);
        g.fillRect(0, 8, 16, 1);
        g.fillRect(7, 1, 1, 7);
        g.fillRect(3, 9, 1, 7);
        g.fillRect(11, 9, 1, 7);
        g.setColor(new Color(0xD6D2E3));
        g.fillRect(1, 2, 3, 1);
        g.fillRect(9, 10, 2, 1);
    }

    private void paintTree(Graphics2D g) {
        g.setColor(new Color(0x3D8F3F));
        g.fillRect(4, 14, 8, 1);                          
        g.setColor(new Color(0x6B4226));
        g.fillRect(7, 10, 2, 5);
        g.setColor(new Color(0x2F7D46));
        g.fillRect(5, 1, 6, 1);
        g.fillRect(3, 2, 10, 2);
        g.fillRect(2, 4, 12, 5);
        g.fillRect(3, 9, 10, 2);
        g.setColor(new Color(0x58C764));
        g.fillRect(4, 3, 3, 2);
        g.fillRect(9, 5, 3, 2);
        g.setColor(new Color(0x7BDC7A));
        g.fillRect(4, 3, 2, 1);
        g.fillRect(9, 5, 2, 1);
    }

    private void paintRock(Graphics2D g) {
        g.setColor(new Color(0x3D8F3F));
        g.fillRect(2, 14, 12, 1);
        g.setColor(new Color(0x8D8AA0));
        g.fillRect(3, 7, 10, 7);
        g.fillRect(4, 6, 8, 1);
        g.setColor(new Color(0xC9C6D8));
        g.fillRect(5, 8, 3, 1);
        g.fillRect(5, 7, 2, 1);
        g.setColor(new Color(0x6A6780));
        g.fillRect(3, 13, 10, 1);
        g.fillRect(11, 8, 2, 5);
    }

    // PORTAL
    public void drawPortal(Graphics2D g, int cx, int cy, double time) {
        double pulse = 0.5 + 0.5 * Math.sin(time * 3);
        for (int i = 4; i >= 1; i--) {                             
            g.setColor(new Color(170, 130, 255, (int) (14 + 10 * pulse) * (5 - i) / 2));
            g.fillOval(cx - 16 - i * 3, cy - 24 - i * 3, 32 + i * 6, 48 + i * 6);
        }
        g.setColor(new Color(0x8D8AA0));                               
        g.fillOval(cx - 16, cy - 24, 32, 48);
        g.setColor(new Color(0x6A6780));
        g.drawOval(cx - 16, cy - 24, 32, 48);
        g.setColor(new Color(0x2A1F6E));
        g.fillOval(cx - 13, cy - 21, 26, 42);
        g.setColor(new Color(0x5B3FA0));
        g.fillOval(cx - 10, cy - 18, 20, 36);
        for (int k = 0; k < 14; k++) {                              
            double angle = time * 2.5 + k * 0.45;
            double radius = 2 + k * 0.9;
            int px = (int) (cx + Math.cos(angle) * radius * 0.7);
            int py = (int) (cy + Math.sin(angle) * radius * 1.4);
            g.setColor(GameRenderer.lerp(new Color(0x9BE7FF), new Color(0xFF9BE8), k / 14.0));
            g.fillRect(px, py, 2, 2);
        }
        g.setColor(new Color(255, 255, 255, (int) (120 + 100 * pulse)));
        g.fillRect(cx - 1, cy - 1, 2, 2);
    }

    // TRACK ICONS
    public void drawTrackIcon(Graphics2D g, TrackType track, int x, int y, int size) {
        switch (track) {
            case JAVA:                                                      // castle
                px(g, x, y, size, 1, 5, 4, 9, 0x9D98B0);
                px(g, x, y, size, 11, 5, 4, 9, 0x9D98B0);
                px(g, x, y, size, 5, 3, 6, 11, 0xB9B4C9);
                px(g, x, y, size, 1, 4, 1, 1, 0x9D98B0);
                px(g, x, y, size, 3, 4, 1, 1, 0x9D98B0);
                px(g, x, y, size, 11, 4, 1, 1, 0x9D98B0);
                px(g, x, y, size, 13, 4, 1, 1, 0x9D98B0);
                px(g, x, y, size, 5, 2, 1, 1, 0xB9B4C9);
                px(g, x, y, size, 7, 2, 1, 1, 0xB9B4C9);
                px(g, x, y, size, 9, 2, 1, 1, 0xB9B4C9);
                px(g, x, y, size, 8, 0, 1, 2, 0x6B4226);
                px(g, x, y, size, 9, 0, 3, 1, 0xE0485A);
                px(g, x, y, size, 7, 10, 2, 4, 0x5A2E12);
                px(g, x, y, size, 2, 7, 1, 2, 0xFFD45E);
                px(g, x, y, size, 12, 7, 1, 2, 0xFFD45E);
                px(g, x, y, size, 7, 5, 2, 2, 0xFFD45E);
                px(g, x, y, size, 14, 5, 1, 9, 0x7C7892);
                int[] slash = {9, 9, 8, 8, 7, 7};
                for (int i = 0; i < 6; i++) {
                    px(g, x, y, size, slash[i], 5 + i, 1, 1, 0xFFFFFF);
                }
                break;
            default:
                break;
        }
    }

    private void px(Graphics2D g, int x, int y, int size, int rx, int ry, int rw, int rh, int rgb) {
        g.setColor(new Color(rgb));
        g.fillRect(x + rx * size, y + ry * size, rw * size, rh * size);
    }
}
