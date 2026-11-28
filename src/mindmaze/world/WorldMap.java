package mindmaze.world;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.geom.Rectangle2D;
import mindmaze.core.AssetManager;
import mindmaze.core.GameConfig;

// GRID TILES OF MAP
public class WorldMap {

    private final int cols;
    private final int rows;
    private final TileType[][] tiles;

    public WorldMap(int cols, int rows) {
        this.cols = cols;
        this.rows = rows;
        this.tiles = new TileType[rows][cols];
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                tiles[r][c] = TileType.VOID;
            }
        }
    }

    public int getCols() { return cols; }
    public int getRows() { return rows; }
    public int getPixelWidth() { return cols * GameConfig.TILE; }
    public int getPixelHeight() { return rows * GameConfig.TILE; }

    public TileType getTile(int col, int row) {
        if (col < 0 || row < 0 || col >= cols || row >= rows) {
            return TileType.VOID;
        }
        return tiles[row][col];
    }

    public void setTile(int col, int row, TileType type) {
        if (col >= 0 && row >= 0 && col < cols && row < rows) {
            tiles[row][col] = type;
        }
    }

    public boolean isSolidTile(int col, int row) { return getTile(col, row).isSolid(); }

    // COLLISION DETECTION
    public boolean collides(Rectangle2D area) {
        int tile = GameConfig.TILE;
        int firstCol = (int) Math.floor(area.getMinX() / tile);
        int lastCol = (int) Math.floor((area.getMaxX() - 0.01) / tile);
        int firstRow = (int) Math.floor(area.getMinY() / tile);
        int lastRow = (int) Math.floor((area.getMaxY() - 0.01) / tile);
        for (int row = firstRow; row <= lastRow; row++) {
            for (int col = firstCol; col <= lastCol; col++) {
                if (isSolidTile(col, row)) {
                    return true;
                }
            }
        }
        return false;
    }

    public void fillEllipse(TileType type) {
        double cx = (cols - 1) / 2.0, cy = (rows - 1) / 2.0;
        double rx = cols / 2.0, ry = rows / 2.0;
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                double dx = (c - cx) / rx, dy = (r - cy) / ry;
                if (dx * dx + dy * dy <= 1.0) {
                    tiles[r][c] = type;
                }
            }
        }
    }

    public void decorate(int col, int row, TileType type) {
        TileType current = getTile(col, row);
        if (current == TileType.GRASS || current == TileType.GRASS_ALT) {
            setTile(col, row, type);
        }
    }

    // DRAW ALL TILES
    public void draw(Graphics2D g, int originX, int originY) {
        AssetManager assets = AssetManager.getInstance();
        int tile = GameConfig.TILE;
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                TileType type = tiles[r][c];
                if (type == TileType.VOID) {
                    continue;
                }
                int px = originX + c * tile;
                int py = originY + r * tile;
                if (px < -tile || py < -tile || px > GameConfig.WIDTH || py > GameConfig.HEIGHT) {
                    continue;                                         
                }
                g.drawImage(assets.getTile(type), px, py, null);
                if (getTile(c, r + 1) == TileType.VOID) {          
                    g.setColor(new Color(0x8A5A3C));
                    g.fillRect(px, py + 13, tile, 3);
                    g.setColor(new Color(0x5E3B27));
                    g.fillRect(px, py + 15, tile, 1);
                }
            }
        }
    }

    public void drawUnderside(Graphics2D g, int originX, int originY) {
        int width = getPixelWidth();
        int tile = GameConfig.TILE;
        int[] bottom = new int[width];
        int minX = width, maxX = 0;
        for (int x = 0; x < width; x++) {
            int lowest = -1;
            for (int r = 0; r < rows; r++) {
                if (tiles[r][x / tile] != TileType.VOID) {
                    lowest = r;
                }
            }
            bottom[x] = lowest < 0 ? -1 : (lowest + 1) * tile;
            if (lowest >= 0) {
                minX = Math.min(minX, x);
                maxX = Math.max(maxX, x);
            }
        }
        double center = (minX + maxX) / 2.0;
        double half = (maxX - minX) / 2.0 + 1;
        Color c1 = new Color(0x8A5A3C), c2 = new Color(0x6D4530), c3 = new Color(0x4A2F22);
        for (int x = 0; x < width; x++) {
            if (bottom[x] < 0) {
                continue;
            }
            double t = Math.max(0, 1 - Math.abs(x - center) / half);
            int jitter = Math.floorMod((x / 4) * 53, 7) * 2;            // chunky 4px steps
            int depth = (int) (6 + 30 * Math.pow(t, 0.8)) + jitter;
            int top = originY + bottom[x];
            g.setColor(c1);
            g.fillRect(originX + x, top, 1, depth * 35 / 100);
            g.setColor(c2);
            g.fillRect(originX + x, top + depth * 35 / 100, 1, depth * 35 / 100);
            g.setColor(c3);
            g.fillRect(originX + x, top + depth * 70 / 100, 1, depth - depth * 70 / 100);
        }
    }

    public enum TileType {

        // SHARED TILES
        VOID(true, Style.CUSTOM, 0x000000, 0, 0),
        GRASS(false, Style.CUSTOM, 0x58C764, 0, 0),
        GRASS_ALT(false, Style.CUSTOM, 0x4FBA5C, 0, 0),
        FLOWER(false, Style.CUSTOM, 0x58C764, 0, 0),
        FLOWER_YELLOW(false, Style.CUSTOM, 0x4FBA5C, 0, 0),
        STONE(false, Style.CUSTOM, 0xB9B4C9, 0, 0),
        TREE(true, Style.CUSTOM, 0x2F7D46, 0, 0),
        ROCK(true, Style.CUSTOM, 0x8D8AA0, 0, 0),
        WATER(true, Style.CUSTOM, 0x3F8FE0, 0, 0),
        PEDESTAL(true, Style.CUSTOM, 0x9D98B0, 0, 0),

        // ----- JAVA KINGDOM -----
        PINE(true, Style.PINE, 0x1F5A36, 0x2F7D46, 0x14301F),
        PLAZA_SAND(false, Style.BRICK, 0xD6C9A0, 0xB5A67A, 0xE8DDBB),
        CASTLE_WALL(true, Style.BRICK, 0x7C7892, 0x5E5A74, 0x9A96AE),
        CASTLE_ROOF(true, Style.SHINGLE, 0x4A5FA8, 0x344580, 0x6B80C8),
        ROOF_RED(true, Style.SHINGLE, 0xB5452F, 0x8E3322, 0xD1654A),
        ROOF_PURPLE(true, Style.SHINGLE, 0x6B4FA8, 0x4D3880, 0x8B70C8),
        WALL_WOOD(true, Style.PLANK, 0xE8D5A3, 0xC4AE7A, 0xFFF0C8),
        DOOR_WOOD(true, Style.DOOR, 0x6B4226, 0x4A2F22, 0xFFD45E),
        BOSS_DOOR_JAVA(true, Style.ARCH, 0x2A1F3A, 0xE8892B, 0xFFD45E),
        GATE_IRON(true, Style.BARS, 0x5A6580, 0x2A3140, 0x8A98B8);

        public enum Style {
            CUSTOM, NOISE, BRICK, SHINGLE, PLANK, DOOR, ARCH, BARS, PINE, BIGTREE, SPROUT, MUSHROOM, VINES,
            BRIDGE, ROCKFACE, PLATE, LAVA, GEAR, CRYSTAL, WINDOWS, GRIDLINES, GLOWDOT, PILLAR
        }

        private final boolean solid;
        private final Style style;
        private final Color color1;
        private final Color color2;
        private final Color color3;

        TileType(boolean solid, Style style, int color1, int color2, int color3) {
            this.solid = solid;
            this.style = style;
            this.color1 = new Color(color1);
            this.color2 = new Color(color2);
            this.color3 = new Color(color3);
        }

        public boolean isSolid() { return solid; }
        public Style getStyle() { return style; }
        public Color getColor1() { return color1; }
        public Color getColor2() { return color2; }
        public Color getColor3() { return color3; }
    }
}
