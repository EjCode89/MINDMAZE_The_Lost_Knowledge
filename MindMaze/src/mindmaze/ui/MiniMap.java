package mindmaze.ui;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import mindmaze.core.GameConfig;
import mindmaze.core.GameRenderer;
import mindmaze.entity.NPC;
import mindmaze.entity.Player;
import mindmaze.world.BossGate;
import mindmaze.world.WorldData;
import mindmaze.world.WorldMap;
import mindmaze.world.WorldMap.TileType;

/**
 * The mini-map in the upper-left corner. It shows a small window around the player.
 * Only places the player has already walked near are shown ("discovered"), like fog of war.
 */
public class MiniMap {

    private static final int SCALE = 2;                // pixels per tile on the mini-map
    private static final int VIEW_W = 100;
    private static final int VIEW_H = 64;

    private final WorldMap map;
    private final BufferedImage image;
    private final boolean[][] discovered;

    public MiniMap(WorldMap map) {
        this.map = map;
        this.image = new BufferedImage(map.getCols() * SCALE, map.getRows() * SCALE, BufferedImage.TYPE_INT_ARGB);
        this.discovered = new boolean[map.getRows()][map.getCols()];
    }

    public boolean isDiscovered(int col, int row) {
        return row >= 0 && col >= 0 && row < map.getRows() && col < map.getCols() && discovered[row][col];
    }

    /** Marks all tiles inside a circle around (col, row) as discovered. */
    public void reveal(int col, int row, int radius) {
        for (int r = row - radius; r <= row + radius; r++) {
            for (int c = col - radius; c <= col + radius; c++) {
                if (r >= 0 && c >= 0 && r < map.getRows() && c < map.getCols() && !discovered[r][c]
                        && (c - col) * (c - col) + (r - row) * (r - row) <= radius * radius) {
                    discovered[r][c] = true;
                    paint(c, r);
                }
            }
        }
    }

    /** Repaints every discovered tile (needed after a gate opens). */
    public void repaintAll() {
        for (int r = 0; r < map.getRows(); r++) {
            for (int c = 0; c < map.getCols(); c++) {
                if (discovered[r][c]) {
                    paint(c, r);
                }
            }
        }
    }

    private void paint(int col, int row) {
        TileType type = map.getTile(col, row);
        int argb = 0;                                                  // transparent for open sky
        if (type != TileType.VOID) {
            Color base = type.getColor1();
            Color shown = type.isSolid() ? GameRenderer.lerp(base, Color.BLACK, 0.35) : GameRenderer.lerp(base, Color.WHITE, 0.45);
            argb = shown.getRGB();
        }
        for (int dy = 0; dy < SCALE; dy++) {
            for (int dx = 0; dx < SCALE; dx++) {
                image.setRGB(col * SCALE + dx, row * SCALE + dy, argb);
            }
        }
    }

    public void draw(Graphics2D g, int x, int y, Player player, WorldData world, double time) {
        GameRenderer.drawPanel(g, x, y, VIEW_W + 8, VIEW_H + 8, GameConfig.INK, GameConfig.LAVENDER);
        int vx = x + 4;
        int vy = y + 4;
        int centerX = (int) (player.getX() / GameConfig.TILE) * SCALE;
        int centerY = (int) (player.getY() / GameConfig.TILE) * SCALE;
        int scrollX = Math.max(0, Math.min(image.getWidth() - VIEW_W, centerX - VIEW_W / 2));
        int scrollY = Math.max(0, Math.min(image.getHeight() - VIEW_H, centerY - VIEW_H / 2));

        java.awt.Shape oldClip = g.getClip();
        g.setClip(vx, vy, VIEW_W, VIEW_H);
        g.setColor(new Color(0x0A0818));
        g.fillRect(vx, vy, VIEW_W, VIEW_H);
        g.drawImage(image, vx - scrollX, vy - scrollY, null);

        for (NPC npc : world.getNpcs()) {                              // NPC markers
            int c = (int) (npc.getX() / GameConfig.TILE);
            int r = (int) (npc.getY() / GameConfig.TILE);
            if (isDiscovered(c, r)) {
                g.setColor(npc.getMarker().isEmpty() ? GameConfig.GRAY : npc.getMarkerColor());
                g.fillRect(vx - scrollX + c * SCALE - 1, vy - scrollY + r * SCALE - 1, 4, 4);
            }
        }
        for (BossGate gate : world.getBossGates()) {                   // boss doors
            if (isDiscovered(gate.getCol(), gate.getRow())) {
                g.setColor(new Color(0xFF4D5E));
                g.fillRect(vx - scrollX + gate.getCol() * SCALE - 1, vy - scrollY + gate.getRow() * SCALE - 1, 4, 4);
            }
        }
        if (world.getExitPortal() != null) {
            int c = (int) (world.getSpawnX() / GameConfig.TILE) - 3;
            int r = (int) (world.getSpawnY() / GameConfig.TILE) + 1;
            if (isDiscovered(c, r)) {
                g.setColor(new Color(0xB070FF));
                g.fillRect(vx - scrollX + c * SCALE - 1, vy - scrollY + r * SCALE - 1, 4, 4);
            }
        }
        if ((int) (time * 3) % 2 == 0) {                               // blinking player dot
            g.setColor(Color.WHITE);
            g.fillRect(vx - scrollX + centerX - 1, vy - scrollY + centerY - 1, 4, 4);
        }
        g.setColor(GameConfig.INK);
        g.drawRect(vx - scrollX + centerX - 2, vy - scrollY + centerY - 2, 5, 5);
        g.setClip(oldClip);
    }
}
