package mindmaze.ui;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import mindmaze.core.AbstractScreen;
import mindmaze.core.GameConfig;
import mindmaze.core.GameRenderer;
import mindmaze.core.GameState;
import mindmaze.core.ScreenManager;
import mindmaze.core.ScreenManager.ScreenId;
import mindmaze.core.SoundManager;
import mindmaze.entity.GameEntity;
import mindmaze.entity.Interactable;
import mindmaze.entity.NPC;
import mindmaze.entity.Player;
import mindmaze.learning.LearningTrack;
import mindmaze.learning.LearningTrack.Level;
import mindmaze.learning.LearningTrack.Quest;
import mindmaze.learning.TrackType;
import mindmaze.world.BossGate;
import mindmaze.world.Camera;
import mindmaze.world.WorldContext;
import mindmaze.world.WorldData;

/**
 * SCREEN 6: exploring a kingdom. The same screen class shows all four kingdoms - the chosen LearningTrack
 * builds the map (POLYMORPHISM). It also draws the HUD: mini-map, pause, quest and roadmap buttons.
 * It implements WorldContext, the small set of requests that NPCs and gates may make.
 */
public class WorldScreen extends AbstractScreen implements WorldContext {

    private static final double SPEED = 80;               // pixels per second

    private final SkyBackground sky = SkyBackground.day();
    private final DialoguePanel dialogue = new DialoguePanel();
    private final PauseMenu pauseMenu;
    private final QuestPanel questPanel = new QuestPanel();
    private final RoadmapPanel roadmapPanel = new RoadmapPanel();
    private final HudIconButton pauseButton = new HudIconButton(HudIconButton.Icon.PAUSE, 452, 6);
    private final HudIconButton questButton = new HudIconButton(HudIconButton.Icon.QUEST, 452, 32);
    private final HudIconButton roadmapButton = new HudIconButton(HudIconButton.Icon.ROADMAP, 452, 58);

    private LearningTrack track;
    private TrackType builtTrack;
    private Player builtFor;
    private WorldData world;
    private Camera camera;
    private MiniMap miniMap;

    private boolean questOpen;
    private boolean roadmapOpen;
    private boolean leaveRequested;
    private double time;
    private Interactable nearest;
    private String bannerText = "";
    private double bannerTime;
    private int lastZone = -1;

    public WorldScreen(ScreenManager screens, GameState state) {
        super(screens, state);
        pauseMenu = new PauseMenu(screens,
                () -> {
                    state.save();
                    screens.switchTo(ScreenId.TRACK_SELECT);
                },
                () -> {
                    state.save();
                    screens.switchTo(ScreenId.MAIN_MENU);
                });
    }

    // ------------------------------------------------------------------ WorldContext

    @Override public GameState getState() { return state; }

    @Override
    public void showDialogue(String speaker, List<String> pages, Runnable onFinish) {
        dialogue.open(speaker, pages, onFinish);
    }

    @Override
    public void startQuest(Quest quest) {
        state.setActiveQuest(quest);
        screens.switchTo(ScreenId.LESSON);
    }

    @Override
    public void startBossBattle(TrackType type, Level level) {
        state.setActiveBossLevel(level);
        screens.switchTo(ScreenId.BOSS_BATTLE);
    }

    @Override
    public void exitWorld() {
        state.save();
        SoundManager.getInstance().play(SoundManager.Sfx.PORTAL);
        screens.switchTo(ScreenId.TRACK_SELECT, Color.WHITE);
    }

    // ------------------------------------------------------------------ lifecycle

    @Override
    public void onEnter() {
        Player player = state.getPlayer();
        TrackType type = state.getCurrentTrack();
        if (player == null || type == null) {
            leaveRequested = true;
            return;
        }
        leaveRequested = false;
        if (world == null || builtTrack != type || builtFor != player) {   // build the map only when needed (not after Settings)
            buildWorld(type, player);
        }
        world.refreshGates(state.getTrackProgress(type));                  // gates may have opened since last visit
        miniMap.repaintAll();
        pauseMenu.close();
        questOpen = false;
        roadmapOpen = false;
        state.save();
    }

    private void buildWorld(TrackType type, Player player) {
        track = LearningTrack.forType(type);
        world = track.createWorld(this);
        camera = new Camera(world.getMap().getPixelWidth(), world.getMap().getPixelHeight());
        miniMap = new MiniMap(world.getMap());
        player.setPosition(world.getSpawnX(), world.getSpawnY());
        camera.snapTo(player.getX(), player.getY());
        builtTrack = type;
        builtFor = player;
        lastZone = -1;
        dialogue.open(track.getGuideNpcName(), track.getWelcomePages(player.getName()), null);
    }

    private boolean isBlocked() {
        return dialogue.isActive() || pauseMenu.isOpen() || questOpen || roadmapOpen;
    }

    @Override
    public void update(double dt) {
        if (leaveRequested) {
            leaveRequested = false;
            screens.switchTo(ScreenId.TRACK_SELECT);
            return;
        }
        if (world == null) {
            return;
        }
        time += dt;
        dialogue.update(dt);
        pauseMenu.update(dt);
        roadmapPanel.update(dt);
        pauseButton.update(dt);
        questButton.update(dt);
        roadmapButton.update(dt);
        questButton.setActive(questOpen);
        roadmapButton.setActive(roadmapOpen);

        Player player = state.getPlayer();
        double dx = 0;
        double dy = 0;
        if (!isBlocked()) {                                               // the world is frozen while a menu or dialogue is open
            var input = screens.getInput();
            if (input.isLeft()) dx -= 1;
            if (input.isRight()) dx += 1;
            if (input.isUp()) dy -= 1;
            if (input.isDownKey()) dy += 1;
            double length = Math.hypot(dx, dy);
            if (length > 0) {
                dx = dx / length * SPEED * dt;
                dy = dy / length * SPEED * dt;
            }
        }
        player.tryMove(dx, dy, world.getMap());
        player.update(dt);
        for (NPC npc : world.getNpcs()) {
            npc.update(dt);
        }
        camera.follow(player.getX(), player.getY() - 8, dt);
        int col = (int) (player.getX() / GameConfig.TILE);
        int row = (int) ((player.getY() - 2) / GameConfig.TILE);
        miniMap.reveal(col, row, 6);
        updateZoneBanner(col, row);
        if (bannerTime > 0) {
            bannerTime -= dt;
        }
        nearest = null;
        for (Interactable i : world.getInteractables()) {
            if (i.isNear(player)) {
                nearest = i;
                break;
            }
        }
    }

    private void updateZoneBanner(int col, int row) {
        int zone = -1;
        List<int[]> zones = world.getZones();
        for (int i = 0; i < zones.size(); i++) {
            if (Math.abs(col - zones.get(i)[0]) <= 6 && Math.abs(row - zones.get(i)[1]) <= 4) {
                zone = i;
            }
        }
        if (zone != lastZone && zone >= 0) {
            Level level = track.getLevel(zone + 1);
            bannerText = "LEVEL " + level.getNumber() + " - " + level.getName();
            bannerTime = 3.0;
        }
        lastZone = zone;
    }

    // ------------------------------------------------------------------ input

    @Override
    public void keyPressed(int keyCode) {
        if (world == null) {
            return;
        }
        if (pauseMenu.isOpen()) {
            pauseMenu.keyPressed(keyCode);
            return;
        }
        if (dialogue.isActive()) {
            if (keyCode == KeyEvent.VK_E || keyCode == KeyEvent.VK_ENTER || keyCode == KeyEvent.VK_SPACE) {
                dialogue.advance();
            }
            return;
        }
        switch (keyCode) {
            case KeyEvent.VK_ESCAPE:
                if (questOpen || roadmapOpen) {
                    questOpen = false;
                    roadmapOpen = false;
                } else {
                    pauseMenu.open();
                }
                break;
            case KeyEvent.VK_Q:
                toggleQuest();
                break;
            case KeyEvent.VK_R:
                toggleRoadmap();
                break;
            case KeyEvent.VK_I:
                screens.switchTo(ScreenId.INVENTORY);
                break;
            case KeyEvent.VK_E:
                if (!isBlocked() && nearest != null) {
                    nearest.interact(state.getPlayer());
                }
                break;
            default:
                if (roadmapOpen) {
                    roadmapPanel.keyPressed(keyCode);
                }
                break;
        }
    }

    private void toggleQuest() {
        questOpen = !questOpen;
        roadmapOpen = false;
    }

    private void toggleRoadmap() {
        roadmapOpen = !roadmapOpen;
        questOpen = false;
        if (roadmapOpen) {
            roadmapPanel.onOpen(state, builtTrack);
        }
    }

    @Override
    public void mouseMoved(int x, int y) {
        pauseButton.setHovered(pauseButton.contains(x, y));
        questButton.setHovered(questButton.contains(x, y));
        roadmapButton.setHovered(roadmapButton.contains(x, y));
        roadmapPanel.mouseMoved(x, y);
        if (pauseMenu.isOpen()) {
            pauseMenu.mouseMoved(x, y);
        }
    }

    @Override
    public void mousePressed(int x, int y) {
        if (world == null) {
            return;
        }
        if (pauseMenu.isOpen()) {
            pauseMenu.mousePressed(x, y);
        } else if (dialogue.isActive()) {
            dialogue.advance();
        } else if (pauseButton.contains(x, y)) {
            SoundManager.getInstance().play(SoundManager.Sfx.CLICK);
            questOpen = false;
            roadmapOpen = false;
            pauseMenu.open();
        } else if (questButton.contains(x, y)) {
            SoundManager.getInstance().play(SoundManager.Sfx.CLICK);
            toggleQuest();
        } else if (roadmapButton.contains(x, y)) {
            SoundManager.getInstance().play(SoundManager.Sfx.CLICK);
            toggleRoadmap();
        }
    }

    @Override
    public void mouseWheel(int rotation) {
        if (roadmapOpen) {
            roadmapPanel.scrollBy(rotation * 24);
        }
    }

    // ------------------------------------------------------------------ drawing

    @Override
    public void render(Graphics2D g) {
        if (world == null) {
            g.setColor(GameConfig.INK);
            g.fillRect(0, 0, GameConfig.WIDTH, GameConfig.HEIGHT);
            return;
        }
        g.setColor(track.getBackgroundColor());
        g.fillRect(0, 0, GameConfig.WIDTH, GameConfig.HEIGHT);
        if (track.hasSky()) {
            sky.draw(g);
        }
        int cx = camera.getX();
        int cy = camera.getY();
        world.getMap().draw(g, -cx, -cy);
        for (BossGate gate : world.getBossGates()) {
            gate.drawMarker(g, cx, cy, time);
        }
        if (world.getExitPortal() != null) {
            world.getExitPortal().draw(g, -cx, -cy, time);
        }
        List<GameEntity> entities = new ArrayList<>(world.getNpcs());       // draw back-to-front so characters overlap correctly
        entities.add(state.getPlayer());
        entities.sort(Comparator.comparingDouble(GameEntity::getY));
        for (GameEntity e : entities) {
            e.draw(g, cx, cy);
        }
        drawHud(g);
    }

    private void drawHud(Graphics2D g) {
        Player player = state.getPlayer();
        miniMap.draw(g, 4, 4, player, world, time);
        pauseButton.draw(g);
        questButton.draw(g);
        roadmapButton.draw(g);

        // player card (bottom-left)
        GameRenderer.drawPanel(g, 4, 232, 128, 34, GameConfig.NIGHT, GameConfig.LAVENDER);
        GameRenderer.drawText(g, player.getName(), 10, 245, GameConfig.FONT_SMALL, GameConfig.CREAM);
        GameRenderer.drawTextRight(g, "Lv " + player.getLevel(), 126, 245, GameConfig.FONT_SMALL, GameConfig.GOLD);
        GameRenderer.drawBar(g, 10, 249, 116, 4, player.getHealth() / (double) player.getMaxHealth(), GameConfig.GREEN);
        GameRenderer.drawBar(g, 10, 256, 116, 4, player.getXpProgress(), GameConfig.ORANGE);

        if (bannerTime > 0) {
            GameRenderer.drawOutlinedTextCentered(g, bannerText, GameConfig.WIDTH / 2, 94, GameConfig.FONT_BODY,
                    GameConfig.CREAM, GameConfig.INK);
        }
        if (nearest != null && !isBlocked()) {
            String prompt = nearest.getPrompt();
            int w = g.getFontMetrics(GameConfig.FONT_SMALL).stringWidth(prompt) + 24;
            GameRenderer.drawPanel(g, (GameConfig.WIDTH - w) / 2, 242, w, 20, GameConfig.NIGHT, GameConfig.GOLD);
            GameRenderer.drawTextCentered(g, prompt, GameConfig.WIDTH / 2, 255, GameConfig.FONT_SMALL, GameConfig.GOLD);
        }
        dialogue.draw(g);
        if (questOpen) {
            questPanel.draw(g, state, builtTrack);
        }
        if (roadmapOpen) {
            roadmapPanel.draw(g, state, builtTrack);
        }
        if (pauseMenu.isOpen()) {
            pauseMenu.draw(g);
        }
    }

    // ------------------------------------------------------------------ HUD icon button (small helper used only by WorldScreen)

    /** A small square HUD button with a pixel icon (pause, quest scroll, roadmap). */
    private static class HudIconButton {

        public enum Icon { PAUSE, QUEST, ROADMAP }

        private final Rectangle bounds;
        private final Icon icon;
        private boolean hovered;
        private boolean active;
        private double glow;

        public HudIconButton(Icon icon, int x, int y) {
            this.icon = icon;
            this.bounds = new Rectangle(x, y, 22, 22);
        }

        public boolean contains(int x, int y) { return bounds.contains(x, y); }
        public void setHovered(boolean hovered) { this.hovered = hovered; }
        public void setActive(boolean active) { this.active = active; }

        public void update(double dt) {
            glow = hovered ? Math.min(1, glow + dt * 8) : Math.max(0, glow - dt * 8);
        }

        public void draw(Graphics2D g) {
            int x = bounds.x, y = bounds.y;
            GameRenderer.drawPanel(g, x, y, 22, 22, GameRenderer.lerp(GameConfig.NIGHT, GameConfig.PURPLE, glow),
                    active ? GameConfig.GOLD : GameRenderer.lerp(GameConfig.LAVENDER, GameConfig.GOLD, glow));
            switch (icon) {
                case PAUSE:
                    g.setColor(GameConfig.CREAM);
                    g.fillRect(x + 7, y + 6, 3, 10);
                    g.fillRect(x + 12, y + 6, 3, 10);
                    break;
                case QUEST:                                              // a little scroll
                    g.setColor(GameConfig.CREAM);
                    g.fillRect(x + 6, y + 4, 10, 14);
                    g.setColor(new Color(0xC9A86A));
                    g.fillRect(x + 5, y + 3, 12, 2);
                    g.fillRect(x + 5, y + 17, 12, 2);
                    g.setColor(new Color(0x7A5A34));
                    g.fillRect(x + 8, y + 8, 6, 1);
                    g.fillRect(x + 8, y + 11, 6, 1);
                    g.fillRect(x + 8, y + 14, 4, 1);
                    break;
                case ROADMAP:                                            // three connected nodes
                    g.setColor(GameConfig.LAVENDER);
                    g.fillRect(x + 7, y + 7, 8, 1);
                    g.fillRect(x + 10, y + 8, 1, 7);
                    g.setColor(GameConfig.GREEN);
                    g.fillRect(x + 4, y + 5, 5, 5);
                    g.setColor(GameConfig.GOLD);
                    g.fillRect(x + 13, y + 5, 5, 5);
                    g.setColor(GameConfig.RED);
                    g.fillRect(x + 8, y + 14, 6, 5);
                    break;
                default:
                    break;
            }
        }
    }
}
