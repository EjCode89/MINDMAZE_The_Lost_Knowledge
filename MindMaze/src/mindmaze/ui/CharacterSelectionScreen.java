package mindmaze.ui;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.event.KeyEvent;
import mindmaze.core.AbstractScreen;
import mindmaze.core.AssetManager;
import mindmaze.core.GameConfig;
import mindmaze.core.GameRenderer;
import mindmaze.core.GameState;
import mindmaze.core.GameState.NotificationListener;
import mindmaze.core.ScreenManager;
import mindmaze.core.ScreenManager.ScreenId;
import mindmaze.core.SoundManager;
import mindmaze.entity.GameEntity.Direction;
import mindmaze.entity.Player.CharacterType;
import mindmaze.ui.PixelButton.ButtonGroup;

/** SCREEN 3: choose one of four heroes and type a name. */
public class CharacterSelectionScreen extends AbstractScreen {

    private static final Direction[] TURNAROUND = {Direction.DOWN, Direction.RIGHT, Direction.UP, Direction.LEFT};
    private static final int[] WALK = {0, 1, 0, 2};

    private final SkyBackground sky = SkyBackground.twilight();
    private final CharacterType[] types = CharacterType.values();
    private final Rectangle[] cards = new Rectangle[types.length];
    private final StringBuilder name = new StringBuilder();
    private final ButtonGroup buttons = new ButtonGroup();
    private int selected;
    private String error = "";
    private double time;

    public CharacterSelectionScreen(ScreenManager screens, GameState state) {
        super(screens, state);
        for (int i = 0; i < cards.length; i++) {
            cards[i] = new Rectangle(186 + (i % 2) * 140, 44 + (i / 2) * 84, 130, 76);
        }
        buttons.add(new PixelButton("BACK", 20, 228, 70, 22, () -> screens.switchTo(ScreenId.MAIN_MENU)).accent(GameConfig.RED));
        buttons.add(new PixelButton("START ADVENTURE", 336, 228, 130, 22, this::confirm).accent(GameConfig.GREEN));
    }

    @Override
    public void onEnter() {
        name.setLength(0);
        selected = 0;
        error = "";
        buttons.select(1);
    }

    /** Validates the name (input validation) and starts the new game. */
    private void confirm() {
        try {
            state.startNewGame(name.toString(), types[selected]);
            SoundManager.getInstance().play(SoundManager.Sfx.CONFIRM);
            state.notifyPlayer(NotificationListener.Kind.SUCCESS, "Welcome, " + state.getPlayer().getName() + "!",
                    "Your adventure begins...");
            screens.switchTo(ScreenId.FLOATING_ISLAND);
        } catch (IllegalArgumentException e) {
            error = e.getMessage();
            SoundManager.getInstance().play(SoundManager.Sfx.ERROR);
        }
    }

    @Override
    public void update(double dt) {
        time += dt;
        buttons.update(dt);
    }

    @Override
    public void keyPressed(int keyCode) {
        switch (keyCode) {
            case KeyEvent.VK_LEFT:
            case KeyEvent.VK_RIGHT:
                selected = selected ^ 1;                      // the other card in the same row
                break;
            case KeyEvent.VK_UP:
            case KeyEvent.VK_DOWN:
                selected = (selected + 2) % 4;
                break;
            case KeyEvent.VK_BACK_SPACE:
                if (name.length() > 0) {
                    name.deleteCharAt(name.length() - 1);
                }
                error = "";
                break;
            case KeyEvent.VK_ENTER:
                confirm();
                break;
            case KeyEvent.VK_ESCAPE:
                screens.switchTo(ScreenId.MAIN_MENU);
                break;
            default:
                break;
        }
    }

    @Override
    public void keyTyped(char c) {
        boolean allowed = Character.isLetterOrDigit(c) || c == ' ' || c == '_' || c == '-';
        if (allowed && name.length() < GameConfig.MAX_NAME_LENGTH) {
            name.append(c);
            error = "";
        }
    }

    @Override
    public void mouseMoved(int x, int y) { buttons.mouseMoved(x, y); }

    @Override
    public void mousePressed(int x, int y) {
        for (int i = 0; i < cards.length; i++) {
            if (cards[i].contains(x, y)) {
                selected = i;
                SoundManager.getInstance().play(SoundManager.Sfx.CLICK);
                return;
            }
        }
        buttons.mousePressed(x, y);
    }

    @Override
    public void render(Graphics2D g) {
        sky.draw(g);
        GameRenderer.drawOutlinedTextCentered(g, "CHOOSE YOUR HERO", GameConfig.WIDTH / 2, 28,
                GameConfig.FONT_HEADING, GameConfig.GOLD, GameConfig.INK);

        // ----- big preview on the left -----
        GameRenderer.drawPanel(g, 20, 40, 150, 178, GameConfig.NIGHT, GameConfig.LAVENDER);
        CharacterType chosen = types[selected];
        Direction facing = TURNAROUND[(int) (time / 1.2) % TURNAROUND.length];
        int frame = WALK[(int) (time * 6) % WALK.length];
        g.setColor(new Color(0, 0, 0, 80));
        g.fillOval(50, 176, 90, 14);
        AssetManager.getInstance().drawCharacter(g, chosen, facing, frame, 95 - AssetManager.SPRITE_W * 5 / 2, 50, 5);
        GameRenderer.drawTextCentered(g, chosen.getDisplayName().toUpperCase(), 95, 206, GameConfig.FONT_BODY, GameConfig.GOLD);

        // ----- the four cards -----
        for (int i = 0; i < types.length; i++) {
            Rectangle r = cards[i];
            boolean isSelected = (i == selected);
            GameRenderer.drawPanel(g, r.x, r.y, r.width, r.height,
                    isSelected ? new Color(0x4A2F7A) : GameConfig.NIGHT, isSelected ? GameConfig.GOLD : GameConfig.PURPLE);
            int bounce = isSelected ? (int) (Math.abs(Math.sin(time * 5)) * 3) : 0;
            AssetManager.getInstance().drawCharacter(g, types[i], Direction.DOWN, isSelected ? WALK[(int) (time * 6) % 4] : 0,
                    r.x + 10, r.y + 12 - bounce, 2);
            GameRenderer.drawText(g, types[i].getGender().toUpperCase(), r.x + 56, r.y + 30, GameConfig.FONT_BODY, GameConfig.CREAM);
            GameRenderer.drawText(g, types[i].getDesign(), r.x + 56, r.y + 44, GameConfig.FONT_SMALL, GameConfig.LAVENDER);
            if (isSelected) {
                GameRenderer.drawText(g, "SELECTED", r.x + 56, r.y + 60, GameConfig.FONT_SMALL, GameConfig.GOLD);
            }
        }

        // ----- name box -----
        GameRenderer.drawText(g, "HERO NAME", 186, 224, GameConfig.FONT_SMALL, GameConfig.CREAM);
        GameRenderer.drawPanel(g, 186, 228, 140, 22, GameConfig.INK, GameConfig.LAVENDER);
        String shown = name.toString() + ((int) (time * 2) % 2 == 0 ? "_" : "");
        GameRenderer.drawText(g, shown, 192, 243, GameConfig.FONT_BODY, GameConfig.CREAM);
        if (!error.isEmpty()) {
            GameRenderer.drawText(g, error, 186, 262, GameConfig.FONT_SMALL, GameConfig.RED);
        } else {
            GameRenderer.drawText(g, "Arrows: pick hero   Type your name   ENTER: start", 20, 262,
                    GameConfig.FONT_SMALL, GameConfig.CREAM);
        }
        buttons.draw(g);
    }
}
