package mindmaze.world;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import mindmaze.world.WorldMap.TileType;

public class WorldBuilder {

    public static final int COLS = 64;
    public static final int ROWS = 44;

    private final WorldMap map = new WorldMap(COLS, ROWS);
    private final List<int[]> reserved = new ArrayList<>();

    public WorldBuilder(TileType base) { rect(0, 0, COLS, ROWS, base); }

    public WorldMap getMap() { return map; }

    public WorldBuilder rect(int col, int row, int width, int height, TileType type) {
        for (int r = row; r < row + height; r++) {
            for (int c = col; c < col + width; c++) {
                map.setTile(c, r, type);
            }
        }
        return this;
    }

    public WorldBuilder ellipse(int centerCol, int centerRow, int radiusCol, int radiusRow, TileType type) {
        for (int r = centerRow - radiusRow; r <= centerRow + radiusRow; r++) {
            for (int c = centerCol - radiusCol; c <= centerCol + radiusCol; c++) {
                double dx = (c - centerCol) / (double) radiusCol;
                double dy = (r - centerRow) / (double) radiusRow;
                if (dx * dx + dy * dy <= 1.0) {
                    map.setTile(c, r, type);
                }
            }
        }
        return this;
    }

    public WorldBuilder road(TileType type, int width, int... points) {
        int half = width / 2;
        for (int i = 0; i + 3 < points.length; i += 2) {
            int c1 = points[i], r1 = points[i + 1], c2 = points[i + 2], r2 = points[i + 3];
            rect(Math.min(c1, c2) - half, r1 - half, Math.abs(c2 - c1) + width, width, type);     
            rect(c2 - half, Math.min(r1, r2) - half, width, Math.abs(r2 - r1) + width, type);     
        }
        return this;
    }

    public WorldBuilder reserve(int col, int row, int width, int height) {
        reserved.add(new int[] {col, row, width, height});
        return this;
    }

    private boolean isReserved(int col, int row) {
        for (int[] r : reserved) {
            if (col >= r[0] && col < r[0] + r[2] && row >= r[1] && row < r[1] + r[3]) {
                return true;
            }
        }
        return false;
    }

    public WorldBuilder scatter(int col, int row, int width, int height, TileType decor, int count, long seed, TileType... floors) {
        Random rnd = new Random(seed);
        int placed = 0;
        for (int attempt = 0; attempt < count * 20 && placed < count; attempt++) {
            int c = col + rnd.nextInt(width);
            int r = row + rnd.nextInt(height);
            TileType current = map.getTile(c, r);
            boolean allowed = false;
            for (TileType floor : floors) {
                allowed = allowed || current == floor;
            }
            if (allowed && !isReserved(c, r)) {
                map.setTile(c, r, decor);
                placed++;
            }
        }
        return this;
    }

    public WorldBuilder building(int col, int row, int width, int height, int roofRows, TileType roof, TileType wall, TileType door) {
        for (int r = 0; r < height; r++) {
            rect(col, row + r, width, 1, r < roofRows ? roof : wall);
        }
        map.setTile(col + width / 2, row + height - 1, door);
        return this;
    }
}
