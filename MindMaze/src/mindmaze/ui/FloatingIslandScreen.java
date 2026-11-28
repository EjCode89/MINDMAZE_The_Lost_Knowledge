package mindmaze.ui;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.event.KeyEvent;
import java.util.Arrays;
import java.util.Random;
import mindmaze.core.AbstractScreen;
import mindmaze.core.GameConfig;
import mindmaze.core.GameRenderer;
import mindmaze.core.GameState;
import mindmaze.core.ScreenManager;
import mindmaze.core.ScreenManager.ScreenId;
import mindmaze.core.SoundManager;
import mindmaze.entity.Player;
import mindmaze.world.Portal;
import mindmaze.world.WorldMap;
import mindmaze.world.WorldMap.TileType;

/** SCREEN 4: the small floating island where the hero starts. Walk (WASD / arrows) and press E at the portal. */
public class FloatingIslandScreen extends AbstractScreen {

    private static final int COLS = 22;
    private static final int ROWS = 12;
    private static final int ORIGIN_X = (GameConfig.WIDTH - COLS * GameConfig.TILE) / 2;
    private static final int ORIGIN_Y = 22;
    private static final double SPEED = 70;               // pixels per second

    private final SkyBackground sky = SkyBackground.day();
    private final WorldMap map = new WorldMap(COLS, ROWS);
    private final Portal portal;
    private final DialoguePanel dialogue = new DialoguePanel();
    private final ConfirmDialog confirmExit;
    private double time;

    public FloatingIslandScreen(ScreenManager screens, GameState state) {
        super(screens, state);
        buildIsland();
        portal = new Portal(15 * GameConfig.TILE + 8, 2 * GameConfig.TILE + 8, "Portal", this::enterPortal);
        confirmExit = new ConfirmDialog("Return to the main menu?\nYour progress is saved.", () -> {
            state.save();
            screens.switchTo(ScreenId.MAIN_MENU);
        }, () -> { });
    }

    /** Builds the island: an ellipse of grass, a stone path, trees, rocks, a pond, flowers and the portal pedestal. */
    private void buildIsland() {
        map.fillEllipse(TileType.GRASS);
        Random rnd = new Random(42);
        for (int r = 0; r < ROWS; r++) {
            for (int c = 0; c < COLS; c++) {
                if (map.getTile(c, r) == TileType.GRASS && rnd.nextInt(3) == 0) {
                    map.setTile(c, r, TileType.GRASS_ALT);
                }
            }
        }
        for (int i = 0; i < 22; i++) {                                    // flowers
            map.decorate(rnd.nextInt(COLS), rnd.nextInt(ROWS), rnd.nextBoolean() ? TileType.FLOWER : TileType.FLOWER_YELLOW);
        }
        for (int c = 4; c <= 15; c++) {                                   // path along the bottom...
            map.setTile(c, 8, TileType.STONE);
        }
        for (int r = 3; r <= 8; r++) {                                    // ...then up to the portal
            map.setTile(15, r, TileType.STONE);
        }
        map.setTile(15, 2, TileType.PEDESTAL);
        int[][] trees = {{3, 4}, {4, 3}, {2, 6}, {18, 5}, {19, 7}, {17, 9}, {12, 9}, {6, 2}, {13, 2}};
        for (int[] t : trees) {
            map.decorate(t[0], t[1], TileType.TREE);
        }
        int[][] rocks = {{12, 5}, {6, 6}, {18, 9}, {9, 9}};
        for (int[] r : rocks) {
            map.decorate(r[0], r[1], TileType.ROCK);
        }
        for (int c = 7; c <= 9; c++) {                                    // pond
            for (int r = 4; r <= 5; r++) {
                map.decorate(c, r, TileType.WATER);
            }
        }
    }

    @Override
    public void onEnter() {
        Player player = state.getPlayer();
        if (player == null) {
            screens.switchTo(ScreenId.MAIN_MENU);
            return;
        }
        player.setPosition(4 * GameConfig.TILE + 8, 8 * GameConfig.TILE + 14);
        state.save();
        if (!state.hasVisitedPortal()) {
            dialogue.open("Sage Byte", Arrays.asList(
                    "Welcome, " + player.getName() + "! You stand on the last floating island of the Lost Knowledge.",
                    "Four kingdoms of code wait beyond the glowing portal: Java, Python, C++ and the Frontend Realm.",
                    "Walk to the portal with WASD or the arrow keys, then press E. Your journey begins there!"), null);
        }
    }

    private void enterPortal() {
        state.markPortalVisited();
        state.save();
        SoundManager.getInstance().play(SoundManager.Sfx.PORTAL);
        screens.switchTo(ScreenId.TRACK_SELECT, Color.WHITE);
    }

    @Override
    public void update(double dt) {
        time += dt;
        dialogue.update(dt);
        confirmExit.update(dt);
        Player player = state.getPlayer();
        if (player == null) {
            return;
        }
        double dx = 0;
        double dy = 0;
        if (!dialogue.isActive() && !confirmExit.isVisible()) {
            var input = screens.getInput();
            if (input.isLeft()) dx -= 1;
            if (input.isRight()) dx += 1;
            if (input.isUp()) dy -= 1;
            if (input.isDownKey()) dy += 1;
            double length = Math.hypot(dx, dy);
            if (length > 0) {                                           // same speed in diagonals
                dx = dx / length * SPEED * dt;
                dy = dy / length * SPEED * dt;
            }
        }
        player.tryMove(dx, dy, map);
        player.update(dt);
    }

    @Override
    public void keyPressed(int keyCode) {
        if (confirmExit.isVisible()) {
            confirmExit.keyPressed(keyCode);
            return;
        }
        if (dialogue.isActive()) {
            if (keyCode == KeyEvent.VK_E || keyCode == KeyEvent.VK_ENTER || keyCode == KeyEvent.VK_SPACE) {
                dialogue.advance();
            }
            return;
        }
        if (keyCode == KeyEvent.VK_ESCAPE) {
            confirmExit.show();
        } else if (keyCode == KeyEvent.VK_E && state.hasPlayer() && portal.isNear(state.getPlayer())) {
            portal.interact(state.getPlayer());
        }
    }

    @Override
    public void mouseMoved(int x, int y) {
        if (confirmExit.isVisible()) {
            confirmExit.mouseMoved(x, y);
        }
    }

    @Override
    public void mousePressed(int x, int y) {
        if (confirmExit.isVisible()) {
            confirmExit.mousePressed(x, y);
        } else if (dialogue.isActive()) {
            dialogue.advance();
        }
    }

    @Override
    public void render(Graphics2D g) {
        Player player = state.getPlayer();
        sky.draw(g);
        SkyBackground.drawMiniIsland(g, 38, 70, 34, 0);
        SkyBackground.drawMiniIsland(g, 446, 190, 40, 1);

        map.drawUnderside(g, ORIGIN_X, ORIGIN_Y);
        map.draw(g, ORIGIN_X, ORIGIN_Y);
        portal.draw(g, ORIGIN_X, ORIGIN_Y, time);
        if (player != null) {
            player.draw(g, -ORIGIN_X, -ORIGIN_Y);
        }

        drawHud(g, player);
        if (player != null && !dialogue.isActive() && portal.isNear(player)) {
            GameRenderer.drawPanel(g, 150, 244, 180, 20, GameConfig.NIGHT, GameConfig.GOLD);
            GameRenderer.drawTextCentered(g, portal.getPrompt(), 240, 258, GameConfig.FONT_SMALL, GameConfig.GOLD);
        }
        dialogue.draw(g);
        if (confirmExit.isVisible()) {
            confirmExit.draw(g);
        }
    }

    private void drawHud(Graphics2D g, Player player) {
        if (player == null) {
            return;
        }
        GameRenderer.drawPanel(g, 6, 6, 124, 42, GameConfig.NIGHT, GameConfig.LAVENDER);
        GameRenderer.drawText(g, player.getName(), 14, 21, GameConfig.FONT_BODY, GameConfig.CREAM);
        GameRenderer.drawTextRight(g, "Lv " + player.getLevel(), 124, 21, GameConfig.FONT_BODY, GameConfig.GOLD);
        GameRenderer.drawBar(g, 14, 28, 108, 7, player.getXpProgress(), GameConfig.ORANGE);
        GameRenderer.drawText(g, "XP " + player.getXp() + "/" + player.getXpToNextLevel(), 14, 44, GameConfig.FONT_SMALL, GameConfig.LAVENDER);
        if (!dialogue.isActive()) {
            GameRenderer.drawText(g, "WASD/Arrows: move   E: interact   ESC: menu", 6, GameConfig.HEIGHT - 4,
                    GameConfig.FONT_SMALL, GameConfig.CREAM);
        }
    }
}
