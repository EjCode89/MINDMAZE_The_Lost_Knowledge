package mindmaze.world;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import mindmaze.entity.Interactable;
import mindmaze.entity.NPC;
import mindmaze.progress.TrackProgress;
import mindmaze.world.WorldMap.TileType;

public class WorldData {

    private final WorldMap map;
    private final List<NPC> npcs = new ArrayList<>();
    private final List<BossGate> bossGates = new ArrayList<>();
    private final List<LevelGate> levelGates = new ArrayList<>();
    private final List<int[]> zones = new ArrayList<>();     
    private Portal exitPortal;
    private double spawnX;
    private double spawnY;

    public WorldData(WorldMap map) { this.map = map; }

    public WorldMap getMap() { return map; }
    public List<NPC> getNpcs() { return Collections.unmodifiableList(npcs); }
    public List<BossGate> getBossGates() { return Collections.unmodifiableList(bossGates); }
    public List<int[]> getZones() { return Collections.unmodifiableList(zones); }
    public Portal getExitPortal() { return exitPortal; }
    public double getSpawnX() { return spawnX; }
    public double getSpawnY() { return spawnY; }

    public void addNpc(NPC npc) { npcs.add(npc); }
    public void addBossGate(BossGate gate) { bossGates.add(gate); }
    public void addLevelGate(LevelGate gate) { levelGates.add(gate); }
    public void addZone(int col, int row) { zones.add(new int[] {col, row}); }
    public void setExitPortal(Portal portal) { this.exitPortal = portal; }

    public void setSpawn(int col, int row) {
        spawnX = col * 16 + 8;
        spawnY = row * 16 + 14;
    }

    /** Everything the player can press E on. */
    public List<Interactable> getInteractables() {
        List<Interactable> all = new ArrayList<>(npcs);
        all.addAll(bossGates);
        if (exitPortal != null) {
            all.add(exitPortal);
        }
        return all;
    }

    public void refreshGates(TrackProgress progress) {
        for (LevelGate gate : levelGates) {
            gate.apply(map, progress.isLevelUnlocked(gate.getLevel()));
        }
    }

    public static class LevelGate {

        private final int level;               
        private final int col, row, width, height;
        private final TileType closedTile;
        private final TileType openTile;

        public LevelGate(int level, int col, int row, int width, int height, TileType closedTile, TileType openTile) {
            this.level = level;
            this.col = col;
            this.row = row;
            this.width = width;
            this.height = height;
            this.closedTile = closedTile;
            this.openTile = openTile;
        }

        public int getLevel() { return level; }

        public void apply(WorldMap map, boolean open) {
            for (int r = row; r < row + height; r++) {
                for (int c = col; c < col + width; c++) {
                    map.setTile(c, r, open ? openTile : closedTile);
                }
            }
        }
    }
}
