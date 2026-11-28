package mindmaze.ui;

import java.awt.Color;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import mindmaze.core.AbstractScreen;
import mindmaze.core.BossArt;
import mindmaze.core.GameConfig;
import mindmaze.core.GameRenderer;
import mindmaze.core.GameState;
import mindmaze.core.ScreenManager;
import mindmaze.core.ScreenManager.ScreenId;
import mindmaze.core.SoundManager;
import mindmaze.entity.Enemy;
import mindmaze.entity.Enemy.BossEnemy;
import mindmaze.entity.Player;
import mindmaze.learning.BossBattle;
import mindmaze.learning.BossBattle.BossType;
import mindmaze.learning.CodingChallenge;
import mindmaze.learning.ContentLibrary;
import mindmaze.learning.LearningTrack;
import mindmaze.learning.LearningTrack.Level;
import mindmaze.learning.QuestManager;
import mindmaze.learning.TrackType;
import mindmaze.progress.ProgressManager.BossOutcome;

/**
 * The boss battle: the boss taunts you (INTRO), you write the solution in the code editor (FIGHT),
 * the score decides what happens (RESOLVE animation) and the result window shows the 4-criteria score (RESULT).
 * A score of 70% or more defeats the boss. Failing costs no XP - you can retry as often as you like.
 */
public class BossBattleScreen extends AbstractScreen {

    private enum Phase { NO_ACCESS, INTRO, FIGHT, RESOLVE, RESULT }

    private final DialoguePanel dialogue = new DialoguePanel();
    private final CodingChallengePanel codingPanel;
    private final PixelButton leaveButton;
    private final ConfirmDialog confirmFlee;
    private final List<double[]> particles = new ArrayList<>();       // {x, y, vx, vy, life, colorIndex}
    private final Random random = new Random();

    private BossBattle battle;
    private Enemy boss;
    private TrackType track;
    private int level;
    private Phase phase = Phase.NO_ACCESS;
    private String accessMessage = "";
    private double time;
    private double phaseTime;
    private boolean won;
    private int score;
    private double bossHpShown = 100;
    private boolean flash;
    private double shake;
    private boolean particlesSpawned;
    private String resolveMessage = "";
    private boolean leaveRequested;
    private FontMetrics editorMetrics;
    private int mouseX = -1;
    private int mouseY = -1;

    public BossBattleScreen(ScreenManager screens, GameState state) {
        super(screens, state);
        codingPanel = new CodingChallengePanel(this::onSubmitted, () -> leaveRequested = true);
        leaveButton = new PixelButton("BACK TO WORLD", 140, 190, 200, 24, () -> leaveRequested = true).accent(GameConfig.GREEN);
        confirmFlee = new ConfirmDialog("Flee from the battle?\nYou lose nothing - the boss will wait for you.", () -> leaveRequested = true, () -> { });
    }

    @Override
    public void onEnter() {
        leaveRequested = false;
        Level info = state.getActiveBossLevel();
        track = state.getCurrentTrack();
        confirmFlee.hide();
        if (info == null || track == null) {
            leaveRequested = true;
            return;
        }
        level = info.getNumber();
        battle = ContentLibrary.getBoss(track, level);
        QuestManager qm = state.getQuestManager();
        if (battle == null) {
            phase = Phase.NO_ACCESS;
            accessMessage = info.getBossName() + "'s battle has not been written yet. It arrives in a later content batch.";
            return;
        }
        if (!qm.isLevelUnlocked(track, level) || !qm.areLevelQuestsComplete(track, level)) {
            phase = Phase.NO_ACCESS;
            accessMessage = "The gate is sealed. Finish all 5 quests of this level first.";
            return;
        }
        BossType type = battle.getBoss();
        boss = new BossEnemy(type, level);
        bossHpShown = 100;
        won = false;
        codingPanel.setInfoOffset(66);
        codingPanel.setCompactInfo(true);
        codingPanel.setAutoShowResult(false);
        codingPanel.start(battle.getChallenge());
        phase = Phase.INTRO;
        dialogue.open(boss.getName(), battle.getIntroLines(), () -> phase = Phase.FIGHT);
    }

    // ------------------------------------------------------------------ battle logic

    /** Called when the student submits code. The score decides everything. */
    private void onSubmitted(CodingChallenge.Result result) {
        score = result.getScore();
        won = result.isPassed();
        Player player = state.getPlayer();
        BossOutcome outcome = state.getProgressManager().completeBoss(track, level, score);   // saves the best score; rewards only on the first win
        if (won) {
            player.heal(player.getMaxHealth());
            resolveMessage = "Critical hit! Your solution scored " + score + "% - " + boss.getName() + " is defeated!";
            codingPanel.setResultFooter(outcome.newlyDefeated() ? compactRewards(outcome.rewardLines())
                    : "Practice victory! Rewards are only given the first time.");
        } else {
            int damage = boss.calculateDamage(score);
            player.takeDamage(damage);
            if (player.getHealth() == 0) {
                player.heal(1);                                           // the hero can never be lost for good
            }
            resolveMessage = boss.getAttackText() + "  You lose " + damage + " HP.";
            codingPanel.setResultFooter("Boss HP left: " + (100 - score) + ". No XP is lost - fix your code and try again!");
        }
        phase = Phase.RESOLVE;
        phaseTime = 0;
        flash = false;
        shake = 0;
        particlesSpawned = false;
        particles.clear();
        SoundManager.getInstance().play(won ? SoundManager.Sfx.LEVEL_UP : SoundManager.Sfx.ERROR);
    }

    @Override
    public void update(double dt) {
        time += dt;
        if (leaveRequested) {
            leaveRequested = false;
            screens.switchTo(ScreenId.WORLD);
            return;
        }
        dialogue.update(dt);
        confirmFlee.update(dt);
        leaveButton.setHovered(leaveButton.contains(mouseX, mouseY));
        leaveButton.update(dt);
        if (battle == null) {
            return;
        }
        codingPanel.update(dt);
        if (phase == Phase.RESOLVE) {
            phaseTime += dt;
            if (won) {
                flash = phaseTime < 1.2 && (int) (phaseTime * 14) % 2 == 0;
                bossHpShown = Math.max(0, 100 - phaseTime / 1.4 * 100);
                if (phaseTime > 1.3 && !particlesSpawned) {
                    spawnParticles();
                }
                if (phaseTime > 3.0) {
                    phase = Phase.RESULT;
                    codingPanel.showResult();
                }
            } else {
                shake = phaseTime < 0.9 ? Math.sin(phaseTime * 60) * 4 * (1 - phaseTime / 0.9) : 0;
                bossHpShown = 100 - Math.min(1, phaseTime / 1.0) * score;
                if (phaseTime > 2.6) {
                    phase = Phase.RESULT;
                    codingPanel.showResult();
                }
            }
        } else if (phase == Phase.RESULT && !codingPanel.isResultOpen() && !won) {
            boss.restoreHealth();                                         // a new attempt: the boss is at full health again
            bossHpShown = 100;
            phase = Phase.FIGHT;
        }
        for (double[] p : particles) {
            p[0] += p[2] * dt;
            p[1] += p[3] * dt;
            p[3] += 120 * dt;
            p[4] -= dt;
        }
        particles.removeIf(p -> p[4] <= 0);
    }

    private void spawnParticles() {
        particlesSpawned = true;
        for (int i = 0; i < 60; i++) {
            double angle = random.nextDouble() * Math.PI * 2;
            double speed = 30 + random.nextDouble() * 90;
            particles.add(new double[] {240, 120, Math.cos(angle) * speed, Math.sin(angle) * speed - 40, 0.8 + random.nextDouble(), random.nextInt(3)});
        }
    }

    // ------------------------------------------------------------------ input

    @Override
    public void keyPressed(int keyCode) {
        if (confirmFlee.isVisible()) {
            confirmFlee.keyPressed(keyCode);
            return;
        }
        switch (phase) {
            case NO_ACCESS:
                if (keyCode == KeyEvent.VK_ENTER || keyCode == KeyEvent.VK_ESCAPE) {
                    leaveRequested = true;
                }
                break;
            case INTRO:
                if (keyCode == KeyEvent.VK_E || keyCode == KeyEvent.VK_ENTER || keyCode == KeyEvent.VK_SPACE) {
                    dialogue.advance();
                } else if (keyCode == KeyEvent.VK_ESCAPE) {
                    confirmFlee.show();
                }
                break;
            case FIGHT:
                if (keyCode == KeyEvent.VK_ESCAPE) {
                    confirmFlee.show();
                } else {
                    codingPanel.keyPressed(keyCode);
                }
                break;
            case RESULT:
                if (keyCode == KeyEvent.VK_ESCAPE && !won) {
                    codingPanel.closeResult();
                }
                break;
            default:
                break;
        }
    }

    @Override
    public void keyTyped(char c) {
        if (phase == Phase.FIGHT && !confirmFlee.isVisible()) {
            codingPanel.keyTyped(c);
        }
    }

    @Override
    public void mouseMoved(int x, int y) {
        mouseX = x;
        mouseY = y;
        confirmFlee.mouseMoved(x, y);
        codingPanel.mouseMoved(x, y);
    }

    @Override
    public void mousePressed(int x, int y) {
        if (confirmFlee.isVisible()) {
            confirmFlee.mousePressed(x, y);
            return;
        }
        switch (phase) {
            case NO_ACCESS:
                if (leaveButton.contains(x, y)) {
                    leaveButton.activate();
                }
                break;
            case INTRO:
                dialogue.advance();
                break;
            case FIGHT:
            case RESULT:
                codingPanel.mousePressed(x, y, editorMetrics);
                break;
            default:
                break;
        }
    }

    @Override
    public void mouseWheel(int rotation) {
        if (phase == Phase.FIGHT) {
            codingPanel.mouseWheel(rotation);
        }
    }

    // ------------------------------------------------------------------ drawing

    @Override
    public void render(Graphics2D g) {
        editorMetrics = g.getFontMetrics(GameConfig.FONT_SMALL);
        Color theme = track == null ? GameConfig.NIGHT : LearningTrack.forType(track).getType().getDark();
        g.setColor(GameRenderer.lerp(theme, Color.BLACK, 0.45));
        g.fillRect(0, 0, GameConfig.WIDTH, GameConfig.HEIGHT);
        for (int x = 0; x < GameConfig.WIDTH; x += 24) {                    // faint arena pillars
            g.setColor(new Color(255, 255, 255, 10));
            g.fillRect(x, 0, 2, GameConfig.HEIGHT);
        }
        if (phase == Phase.NO_ACCESS || battle == null) {
            drawNoAccess(g);
            return;
        }
        drawHeader(g);
        if (phase == Phase.FIGHT || phase == Phase.RESULT) {
            GameRenderer.drawPanel(g, 6, 28, 156, 62, GameConfig.INK, GameConfig.PURPLE);
            BossArt.draw(g, battle.getBoss(), 84, 86, 1, time, false);
            codingPanel.draw(g);
        } else {
            drawArena(g);
        }
        if (phase == Phase.INTRO) {
            dialogue.draw(g);
        }
        if (confirmFlee.isVisible()) {
            confirmFlee.draw(g);
        }
    }

    private void drawHeader(Graphics2D g) {
        Player player = state.getPlayer();
        GameRenderer.drawText(g, boss.getName(), 8, 11, GameConfig.FONT_SMALL, new Color(0xFF9AA8));
        GameRenderer.drawBar(g, 8, 15, 170, 7, bossHpShown / 100.0, new Color(0xE0485A));
        GameRenderer.drawText(g, "BOSS HP " + (int) Math.ceil(bossHpShown), 182, 22, GameConfig.FONT_SMALL, GameConfig.CREAM);
        GameRenderer.drawTextRight(g, player.getName() + "  HP " + player.getHealth() + "/" + player.getMaxHealth(), 472, 11,
                GameConfig.FONT_SMALL, GameConfig.CREAM);
        GameRenderer.drawBar(g, 330, 15, 142, 7, player.getHealth() / (double) player.getMaxHealth(), GameConfig.GREEN);
    }

    private void drawArena(Graphics2D g) {
        g.setColor(new Color(0, 0, 0, 90));
        g.fillRect(0, 176, GameConfig.WIDTH, 94);                             // floor
        g.setColor(new Color(255, 255, 255, 18));
        g.fillRect(0, 176, GameConfig.WIDTH, 1);
        BossType type = battle.getBoss();
        int scale = level == 5 ? 2 : 3;
        int dx = (int) shake;
        if (!(phase == Phase.RESOLVE && won && phaseTime > 1.3)) {            // the defeated boss disappears in sparkles
            BossArt.draw(g, type, 240 + dx, 176, scale, time, flash);
        }
        // the hero (small) stands in front of the boss
        Player player = state.getPlayer();
        g.drawImage(mindmaze.core.AssetManager.getInstance().getCharacterFrame(player.getCharacterType(),
                mindmaze.entity.GameEntity.Direction.UP, 0), 60, 176 - 40, 18 * 2, 26 * 2, null);
        for (double[] p : particles) {
            Color particleColor;
            if (p[5] == 0) {
                particleColor = GameConfig.GOLD;
            } else if (p[5] == 1) {
                particleColor = Color.WHITE;
            } else {
                particleColor = type.getAccent();
            }
            g.setColor(GameRenderer.withAlpha(particleColor, (int) Math.min(255, p[4] * 255)));
            g.fillRect((int) p[0], (int) p[1], 3, 3);
        }
        if (phase == Phase.RESOLVE && phaseTime > 0.4) {
            GameRenderer.drawPanel(g, 30, 196, 420, 40, GameConfig.NIGHT, won ? GameConfig.GREEN : GameConfig.RED);
            FontMetrics fm = g.getFontMetrics(GameConfig.FONT_BODY);
            int y = 212;
            for (String line : GameRenderer.wrapText(fm, resolveMessage, 400)) {
                GameRenderer.drawTextCentered(g, line, 240, y, GameConfig.FONT_BODY, won ? GameConfig.GREEN : new Color(0xFF9AA8));
                y += 14;
            }
        }
    }

    private void drawNoAccess(Graphics2D g) {
        GameRenderer.drawPanel(g, 60, 70, 360, 150, GameConfig.NIGHT, GameConfig.GOLD);
        GameRenderer.drawTextCentered(g, "BOSS GATE", 240, 96, GameConfig.FONT_HEADING, GameConfig.GOLD);
        FontMetrics fm = g.getFontMetrics(GameConfig.FONT_BODY);
        int y = 120;
        for (String line : GameRenderer.wrapText(fm, accessMessage, 330)) {
            GameRenderer.drawTextCentered(g, line, 240, y, GameConfig.FONT_BODY, GameConfig.CREAM);
            y += 14;
        }
        leaveButton.draw(g);
    }

    /** Joins the reward lines into one short footer so even the final boss (XP, item, title AND badge) fits in two lines. */
    private static String compactRewards(java.util.List<String> lines) {
        return String.join(" | ", lines)
                .replace(" XP for defeating the boss", " XP boss")
                .replace(" XP level bonus", " XP level")
                .replace("Java Kingdom Champion", "Java Champion")
                .replace("Kingdom Champion", "Champion");
    }
}
