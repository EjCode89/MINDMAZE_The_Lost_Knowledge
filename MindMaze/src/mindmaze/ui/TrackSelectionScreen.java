package mindmaze.ui;

import java.awt.Color;
import java.awt.FontMetrics;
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
import mindmaze.learning.TrackType;
import mindmaze.progress.TrackProgress;

/** SCREEN 5: a floating magic scroll listing the four programming tracks with icon, progress and status. */
public class TrackSelectionScreen extends AbstractScreen {

    private static final Color BROWN = new Color(0x5A3A1E);
    private static final int ROW_X = 44;
    private static final int ROW_Y = 44;
    private static final int ROW_W = 392;
    private static final int ROW_H = 44;
    private static final int ROW_STEP = 48;

    private final SkyBackground sky = SkyBackground.twilight();
    private final TrackType[] tracks = TrackType.values();
    private final Rectangle[] rows = new Rectangle[tracks.length];
    private int selected;
    private double time;
    private TrackType comingSoon;                       // the track whose "coming soon" message is open (null = none)
    private final PixelButton backButton = new PixelButton("BACK TO TRACKS", 170, 190, 140, 24, this::closeComingSoon)
            .accent(GameConfig.ORANGE);

    public TrackSelectionScreen(ScreenManager screens, GameState state) {
        super(screens, state);
        for (int i = 0; i < rows.length; i++) {
            rows[i] = new Rectangle(ROW_X, ROW_Y + i * ROW_STEP, ROW_W, ROW_H);
        }
    }

    @Override
    public void onEnter() {
        comingSoon = null;
        selected = state.getCurrentTrack() == null ? 0 : state.getCurrentTrack().ordinal();
        if (!tracks[selected].isPlayable()) {
            selected = 0;                                   // start on the Java Kingdom, the track that can be played
        }
    }

    private void closeComingSoon() {
        comingSoon = null;
        SoundManager.getInstance().play(SoundManager.Sfx.CLICK);
    }

    private void choose(TrackType track) {
        if (!track.isPlayable()) {                          // Python, C++ and Frontend: show the message, change nothing
            comingSoon = track;
            SoundManager.getInstance().play(SoundManager.Sfx.CLICK);
            return;
        }
        state.setCurrentTrack(track);
        state.save();
        SoundManager.getInstance().play(SoundManager.Sfx.CONFIRM);
        if (screens.hasScreen(ScreenId.WORLD)) {
            screens.switchTo(ScreenId.WORLD);
        } else {
            screens.showMessage(NotificationListener.Kind.INFO, track.getDisplayName() + " chosen!",
                    "World map arrives in the next batch.");
        }
    }

    @Override
    public void update(double dt) {
        time += dt;
        backButton.update(dt);
    }

    @Override
    public void keyPressed(int keyCode) {
        if (comingSoon != null) {                           // the message is open: ENTER / ESC / SPACE closes it
            if (keyCode == KeyEvent.VK_ENTER || keyCode == KeyEvent.VK_ESCAPE || keyCode == KeyEvent.VK_SPACE
                    || keyCode == KeyEvent.VK_E || keyCode == KeyEvent.VK_BACK_SPACE) {
                closeComingSoon();
            }
            return;
        }
        switch (keyCode) {
            case KeyEvent.VK_UP:
            case KeyEvent.VK_W:
                selected = Math.floorMod(selected - 1, tracks.length);
                break;
            case KeyEvent.VK_DOWN:
            case KeyEvent.VK_S:
                selected = Math.floorMod(selected + 1, tracks.length);
                break;
            case KeyEvent.VK_ENTER:
            case KeyEvent.VK_E:
            case KeyEvent.VK_SPACE:
                choose(tracks[selected]);
                break;
            case KeyEvent.VK_ESCAPE:
                screens.switchTo(ScreenId.FLOATING_ISLAND);
                break;
            default:
                break;
        }
    }

    @Override
    public void mouseMoved(int x, int y) {
        if (comingSoon != null) {
            backButton.setHovered(backButton.contains(x, y));
            return;
        }
        for (int i = 0; i < rows.length; i++) {
            if (rows[i].contains(x, y)) {
                selected = i;
            }
        }
    }

    @Override
    public void mousePressed(int x, int y) {
        if (comingSoon != null) {
            if (backButton.contains(x, y)) {
                backButton.activate();
            }
            return;
        }
        for (int i = 0; i < rows.length; i++) {
            if (rows[i].contains(x, y)) {
                selected = i;
                choose(tracks[i]);
            }
        }
    }

    /** Text without the dark shadow (the shadow looks dirty on parchment). */
    private void ink(Graphics2D g, String text, int x, int y, java.awt.Font font, Color color) {
        g.setFont(font);
        g.setColor(color);
        g.drawString(text, x, y);
    }

    @Override
    public void render(Graphics2D g) {
        sky.draw(g);

        GameRenderer.drawParchment(g, 30, 18, 420, 224);
        g.setColor(GameConfig.INK);                                     // rolled ends of the scroll
        g.fillRect(20, 8, 440, 16);
        g.fillRect(20, 238, 440, 18);
        g.setColor(new Color(0xB8895A));
        g.fillRect(21, 9, 438, 14);
        g.fillRect(21, 239, 438, 16);
        g.setColor(new Color(0xD9AE7C));
        g.fillRect(21, 10, 438, 3);
        g.fillRect(21, 240, 438, 3);
        GameRenderer.drawTextCentered(g, "~ CHOOSE YOUR KINGDOM ~", 240, 37, GameConfig.FONT_BODY, BROWN);
        GameRenderer.drawTextCentered(g, "UP/DOWN + ENTER or click      ESC: back to island", 240, 251,
                GameConfig.FONT_SMALL, GameConfig.INK);

        FontMetrics small = g.getFontMetrics(GameConfig.FONT_SMALL);
        for (int i = 0; i < tracks.length; i++) {
            TrackType t = tracks[i];
            TrackProgress progress = state.getTrackProgress(t);
            Rectangle r = rows[i];
            boolean hot = (i == selected);

            g.setColor(hot ? GameRenderer.lerp(new Color(0xF3E2B3), t.getPrimary(), 0.35) : new Color(0xEBD79F));
            g.fillRect(r.x, r.y, r.width, r.height);
            g.setColor(hot ? t.getDark() : new Color(0xBFA26A));
            g.drawRect(r.x, r.y, r.width - 1, r.height - 1);
            if (hot) {
                g.drawRect(r.x + 1, r.y + 1, r.width - 3, r.height - 3);
            }

            // icon
            g.setColor(t.getDark());
            g.fillRect(r.x + 6, r.y + 4, 36, 36);
            AssetManager.getInstance().drawTrackIcon(g, t, r.x + 8, r.y + 6, 2);
            if (hot) {
                ink(g, ">", r.x + 46 + (int) (Math.abs(Math.sin(time * 6)) * 3), r.y + 19, GameConfig.FONT_BODY, t.getDark());
            }

            // texts
            ink(g, t.getDisplayName(), r.x + 58, r.y + 15, GameConfig.FONT_BODY, t.getDark());
            ink(g, t.getSubtitle(), r.x + 58, r.y + 27, GameConfig.FONT_SMALL, new Color(0x7A5A34));
            ink(g, GameRenderer.fit(small, t.getDescription(), 240), r.x + 58, r.y + 39, GameConfig.FONT_SMALL, BROWN);

            // status, bar, counts (right column)
            if (!t.isPlayable()) {                                      // future learning track: no progress to show
                ink(g, "COMING SOON", r.x + 310, r.y + 14, GameConfig.FONT_SMALL, new Color(0x7A3FA0));
                ink(g, "Future learning", r.x + 310, r.y + 27, GameConfig.FONT_SMALL, BROWN);
                ink(g, "track", r.x + 310, r.y + 38, GameConfig.FONT_SMALL, BROWN);
                continue;
            }
            TrackProgress.Status status = progress.getStatus();
            String statusText = status == TrackProgress.Status.NEW ? "UNLOCKED"
                    : status == TrackProgress.Status.IN_PROGRESS ? "IN PROGRESS" : "COMPLETE";
            Color statusColor = status == TrackProgress.Status.COMPLETE ? new Color(0x2F7D46)
                    : status == TrackProgress.Status.IN_PROGRESS ? new Color(0xB5651D) : new Color(0x4A6FA5);
            ink(g, statusText, r.x + 310, r.y + 14, GameConfig.FONT_SMALL, statusColor);
            GameRenderer.drawBar(g, r.x + 310, r.y + 19, 76, 7, progress.getMasteryPercent() / 100.0, t.getPrimary());
            ink(g, progress.getCompletedQuestCount() + "/" + TrackProgress.TOTAL_QUESTS + " quests "
                    + progress.getMasteryPercent() + "%", r.x + 310, r.y + 38, GameConfig.FONT_SMALL, BROWN);
        }
        if (comingSoon != null) {
            drawComingSoon(g, comingSoon);
        }
    }

    /** The message shown when the student picks a track whose lessons are not written yet. */
    private void drawComingSoon(Graphics2D g, TrackType t) {
        g.setColor(new Color(0, 0, 0, 170));
        g.fillRect(0, 0, GameConfig.WIDTH, GameConfig.HEIGHT);
        GameRenderer.drawPanel(g, 70, 50, 340, 176, GameConfig.NIGHT, t.getPrimary());
        g.setColor(t.getDark());
        g.fillRect(222, 60, 36, 36);
        AssetManager.getInstance().drawTrackIcon(g, t, 224, 62, 2);
        GameRenderer.drawTextCentered(g, t.getDisplayName(), 240, 112, GameConfig.FONT_BODY, t.getPrimary());
        GameRenderer.drawTextCentered(g, "~ COMING SOON ~", 240, 128, GameConfig.FONT_BODY, GameConfig.GOLD);
        FontMetrics small = g.getFontMetrics(GameConfig.FONT_SMALL);
        int y = 146;
        for (String line : GameRenderer.wrapText(small,
                "This kingdom's knowledge is still being restored. Stay tuned for its future adventures!", 300)) {
            GameRenderer.drawTextCentered(g, line, 240, y, GameConfig.FONT_SMALL, GameConfig.CREAM);
            y += 12;
        }
        backButton.draw(g);
    }
}
