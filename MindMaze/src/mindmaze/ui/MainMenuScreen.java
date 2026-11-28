package mindmaze.ui;

import java.awt.Graphics2D;
import mindmaze.core.AbstractScreen;
import mindmaze.core.GameConfig;
import mindmaze.core.GameRenderer;
import mindmaze.core.GameState;
import mindmaze.core.GameState.NotificationListener;
import mindmaze.core.ScreenManager;
import mindmaze.core.ScreenManager.ScreenId;
import mindmaze.progress.SaveManager;
import mindmaze.progress.SaveManager.SaveSummary;
import mindmaze.ui.PixelButton.ButtonGroup;

/** SCREEN 2: main menu with Start, Continue, Achievements, Settings and Exit. */
public class MainMenuScreen extends AbstractScreen {

    private final SkyBackground sky = SkyBackground.day();
    private final ButtonGroup buttons = new ButtonGroup();
    private final PixelButton continueButton;
    private final ConfirmDialog confirmNewGame;

    public MainMenuScreen(ScreenManager screens, GameState state) {
        super(screens, state);
        confirmNewGame = new ConfirmDialog(
                "You already have saved progress.\nStarting a new game will OVERWRITE it. Continue?",
                () -> screens.switchTo(ScreenId.CHARACTER_SELECT), () -> { });

        int x = (GameConfig.WIDTH - 170) / 2;
        int y = 104;
        buttons.add(new PixelButton("START NEW GAME", x, y, 170, 24, this::startNewGame).accent(GameConfig.ORANGE));
        continueButton = new PixelButton("CONTINUE / LOAD", x, y + 29, 170, 24, this::continueGame).accent(GameConfig.GREEN);
        buttons.add(continueButton);
        buttons.add(new PixelButton("ACHIEVEMENTS", x, y + 58, 170, 24, () -> screens.switchTo(ScreenId.ACHIEVEMENTS)).accent(GameConfig.GOLD));
        buttons.add(new PixelButton("SETTINGS", x, y + 87, 170, 24, () -> screens.switchTo(ScreenId.SETTINGS)).accent(GameConfig.LAVENDER));
        buttons.add(new PixelButton("EXIT GAME", x, y + 116, 170, 24, screens::quitGame).accent(GameConfig.RED));
    }

    @Override
    public void onEnter() {
        state.refreshSaveInfo();
        continueButton.setEnabled(state.getSaveSummary().isPresent());
        if (state.getSaveSummary().isPresent()) {
            SaveSummary info = state.getSaveSummary().get();
            boolean fits = info.playerName().length() <= 10;
            continueButton.setLabel(fits ? "CONTINUE: " + info.playerName() + " Lv" + info.level() : "CONTINUE / LOAD");
        } else {
            continueButton.setLabel("CONTINUE / LOAD");
        }
        buttons.select(continueButton.isEnabled() ? 1 : 0);
    }

    private void startNewGame() {
        if (state.hasSaveFile()) {
            confirmNewGame.show();
        } else {
            screens.switchTo(ScreenId.CHARACTER_SELECT);
        }
    }

    private void continueGame() {
        SaveManager.LoadResult result = state.loadGame();
        switch (result) {
            case OK:
                state.notifyPlayer(NotificationListener.Kind.SUCCESS, "Welcome back, " + state.getPlayer().getName() + "!",
                        "Level " + state.getPlayer().getLevel() + " hero loaded.");
                screens.switchTo(state.hasVisitedPortal() ? ScreenId.TRACK_SELECT : ScreenId.FLOATING_ISLAND);
                break;
            case CORRUPTED:
                state.notifyPlayer(NotificationListener.Kind.ERROR, "Save file was damaged",
                        "It was moved to saves/*.corrupted. Start a new game.");
                continueButton.setEnabled(false);
                buttons.select(0);
                break;
            default:
                state.notifyPlayer(NotificationListener.Kind.ERROR, "No save found", "Start a new game first.");
                continueButton.setEnabled(false);
                break;
        }
    }

    @Override
    public void update(double dt) {
        buttons.update(dt);
        confirmNewGame.update(dt);
    }

    @Override
    public void keyPressed(int keyCode) {
        if (confirmNewGame.isVisible()) {
            confirmNewGame.keyPressed(keyCode);
        } else {
            buttons.keyPressed(keyCode);
        }
    }

    @Override
    public void mouseMoved(int x, int y) {
        if (confirmNewGame.isVisible()) {
            confirmNewGame.mouseMoved(x, y);
        } else {
            buttons.mouseMoved(x, y);
        }
    }

    @Override
    public void mousePressed(int x, int y) {
        if (confirmNewGame.isVisible()) {
            confirmNewGame.mousePressed(x, y);
        } else {
            buttons.mousePressed(x, y);
        }
    }

    @Override
    public void render(Graphics2D g) {
        sky.draw(g);
        SkyBackground.drawMiniIsland(g, 62, 150, 90, 1);
        SkyBackground.drawMiniIsland(g, 420, 130, 100, 2);
        SkyBackground.drawMiniIsland(g, 395, 225, 50, 3);

        GameRenderer.drawOutlinedTextCentered(g, GameConfig.GAME_TITLE, GameConfig.WIDTH / 2, 56,
                GameConfig.FONT_TITLE, GameConfig.GOLD, GameConfig.INK);
        GameRenderer.drawOutlinedTextCentered(g, GameConfig.GAME_SUBTITLE, GameConfig.WIDTH / 2, 78,
                GameConfig.FONT_HEADING, GameConfig.CREAM, GameConfig.INK);

        buttons.draw(g);

        GameRenderer.drawTextCentered(g, "UP/DOWN + ENTER or click   |   F11: fullscreen", GameConfig.WIDTH / 2,
                GameConfig.HEIGHT - 8, GameConfig.FONT_SMALL, GameConfig.INK);

        if (confirmNewGame.isVisible()) {
            confirmNewGame.draw(g);
        }
    }
}
