package mindmaze.ui;

import java.awt.Color;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.Shape;
import java.awt.event.KeyEvent;
import java.util.List;
import mindmaze.core.AbstractScreen;
import mindmaze.core.GameConfig;
import mindmaze.core.GameRenderer;
import mindmaze.core.GameState;
import mindmaze.core.ScreenManager;
import mindmaze.core.ScreenManager.ScreenId;
import mindmaze.core.SoundManager;
import mindmaze.learning.CodingChallenge;
import mindmaze.learning.CodingChallenge.Language;
import mindmaze.learning.ContentLibrary;
import mindmaze.learning.ContentLibrary.QuestContent;
import mindmaze.learning.LearningTrack;
import mindmaze.learning.LearningTrack.Quest;
import mindmaze.learning.Lesson.LessonPage;
import mindmaze.learning.Quiz;
import mindmaze.progress.ProgressManager;
import mindmaze.progress.TrackProgress;
import mindmaze.progress.TrackProgress.Activity;
import mindmaze.ui.CodeEditor.CodeHighlighter;

/**
 * The whole quest experience in one screen: LESSON -> KNOWLEDGE CHECKPOINT -> QUIZ -> CODING CHALLENGE -> COMPLETE.
 * The four tabs at the top let the student review the lesson or retry an activity at any time.
 * Failing never blocks progress, and XP is only paid the first time (see ProgressManager).
 */
public class LessonScreen extends AbstractScreen {

    private enum Phase { NO_CONTENT, LESSON, CHECKPOINT, CHECKPOINT_RESULT, QUIZ, QUIZ_RESULT, CODING, COMPLETE }

    private static final String[] TAB_NAMES = {"LESSON", "CHECK", "QUIZ", "CODE"};

    private final SkyBackground sky = SkyBackground.twilight();
    private final QuizPanel quizPanel = new QuizPanel();
    private final CodingChallengePanel codingPanel;
    private final Rectangle[] tabs = new Rectangle[4];
    private final PixelButton backButton;
    private final PixelButton nextButton;
    private final PixelButton primaryButton;
    private final PixelButton secondaryButton;
    private final PixelButton worldButton;
    private final ConfirmDialog confirmLeave;

    private Quest quest;
    private QuestContent content;
    private Phase phase = Phase.NO_CONTENT;
    private int page;
    private double scroll;
    private int mouseX = -1;
    private int mouseY = -1;
    private boolean leaveRequested;
    private boolean lastPassed;
    private String resultLine = "";
    private String rewardLine = "";

    public LessonScreen(ScreenManager screens, GameState state) {
        super(screens, state);
        for (int i = 0; i < tabs.length; i++) {
            tabs[i] = new Rectangle(232 + i * 60, 4, 58, 18);
        }
        codingPanel = new CodingChallengePanel(this::onCodingSubmitted, () -> startPhase(Phase.COMPLETE));
        backButton = new PixelButton("< BACK", 10, 242, 90, 20, this::previousPage).accent(GameConfig.RED);
        nextButton = new PixelButton("NEXT >", 320, 242, 150, 20, this::nextPage).accent(GameConfig.GREEN);
        primaryButton = new PixelButton("", 140, 168, 200, 24, () -> { }).accent(GameConfig.GREEN);
        secondaryButton = new PixelButton("", 140, 198, 200, 22, () -> { }).accent(GameConfig.ORANGE);
        worldButton = new PixelButton("RETURN TO WORLD", 140, 228, 200, 24, this::leave).accent(GameConfig.GREEN);
        confirmLeave = new ConfirmDialog("Leave this quest?\nCode you wrote and have not submitted will be lost.", this::leave, () -> { });
    }

    private ProgressManager progressManager() { return state.getProgressManager(); }

    private TrackProgress progress() { return state.getTrackProgress(quest.getTrack()); }

    private Language language() { return Language.forTrack(quest.getTrack()); }

    // ------------------------------------------------------------------ lifecycle

    @Override
    public void onEnter() {
        quest = state.getActiveQuest();
        leaveRequested = quest == null;
        if (quest == null) {
            return;
        }
        content = ContentLibrary.getQuest(quest.getTrack(), quest.getIndex());
        confirmLeave.hide();
        if (content == null) {
            phase = Phase.NO_CONTENT;
            return;
        }
        quizPanel.setLanguage(language());
        if (!progress().isActivityDone(quest.getIndex(), Activity.LESSON)) {
            startPhase(Phase.LESSON);
        } else if (!progress().isActivityDone(quest.getIndex(), Activity.CHECKPOINT)) {
            startPhase(Phase.CHECKPOINT);
        } else if (!progress().isActivityDone(quest.getIndex(), Activity.QUIZ)) {
            startPhase(Phase.QUIZ);
        } else if (!progress().isActivityDone(quest.getIndex(), Activity.CODING)) {
            startPhase(Phase.CODING);
        } else {
            startPhase(Phase.COMPLETE);
        }
    }

    private void leave() { leaveRequested = true; }

    private void startPhase(Phase next) {
        phase = next;
        switch (next) {
            case LESSON:
                page = 0;
                scroll = 0;
                break;
            case CHECKPOINT:
                quizPanel.start("Knowledge Checkpoint", content.getCheckpoint().getQuestions());
                break;
            case QUIZ:
                quizPanel.start("Quest Quiz", content.getQuiz().getQuestions());
                break;
            case CODING:
                codingPanel.setInfoOffset(0);
                codingPanel.setCompactInfo(false);
                codingPanel.setAutoShowResult(true);
                codingPanel.start(content.getChallenge());
                break;
            default:
                break;
        }
    }

    // ------------------------------------------------------------------ lesson flow

    private void previousPage() {
        if (page > 0) {
            page--;
            scroll = 0;
        }
    }

    private void nextPage() {
        if (page + 1 < content.getLesson().getPageCount()) {
            page++;
            scroll = 0;
            return;
        }
        int xp = progressManager().completeActivity(quest, Activity.LESSON);        // 20 XP the first time
        screens.showMessage(mindmaze.core.GameState.NotificationListener.Kind.INFO, "Lesson finished",
                xp > 0 ? "+" + xp + " XP - now test what you learned!" : "Replay - no extra XP.");
        startPhase(Phase.CHECKPOINT);
    }

    /** Called when the student answered the last question of a checkpoint or quiz. */
    private void finishQuiz(boolean isCheckpoint) {
        Quiz quiz = isCheckpoint ? content.getCheckpoint() : content.getQuiz();
        int correct = quizPanel.getCorrectCount();
        int percent = quiz.percent(correct);
        Activity activity = isCheckpoint ? Activity.CHECKPOINT : Activity.QUIZ;
        progressManager().recordAssessmentScore(quest, activity, percent);
        lastPassed = quiz.isPassing(correct);
        resultLine = correct + " of " + quiz.getQuestions().size() + " correct  (" + percent + "%)";
        rewardLine = "";
        if (lastPassed) {
            int xp = progressManager().completeActivity(quest, activity);
            if (xp > 0) {
                for (int i = 0; i < quizPanel.getErrorsSolved(); i++) {
                    progressManager().recordErrorFound();                       // for the Debugging Expert achievement
                }
                rewardLine = "+" + xp + " XP";
            } else {
                rewardLine = "Replay - no extra XP";
            }
        } else {
            rewardLine = "You need " + Quiz.PASS_PERCENT + "% to pass. Review the lesson or try again!";
        }
        phase = isCheckpoint ? Phase.CHECKPOINT_RESULT : Phase.QUIZ_RESULT;
        SoundManager.getInstance().play(lastPassed ? SoundManager.Sfx.CONFIRM : SoundManager.Sfx.ERROR);
    }

    /** Called by the coding panel every time the student submits. */
    private void onCodingSubmitted(CodingChallenge.Result result) {
        if (!result.isPassed()) {
            return;
        }
        int xp = progressManager().completeActivity(quest, Activity.CODING);
        codingPanel.setResultFooter(xp > 0 ? "Challenge solved! +" + xp + " XP" : "Replay - no extra XP (already solved)");
    }

    // ------------------------------------------------------------------ update & input

    @Override
    public void update(double dt) {
        if (leaveRequested) {
            leaveRequested = false;
            screens.switchTo(ScreenId.WORLD);
            return;
        }
        confirmLeave.update(dt);
        if (quest == null) {
            return;
        }
        for (PixelButton b : new PixelButton[] {backButton, nextButton, primaryButton, secondaryButton, worldButton}) {
            b.setHovered(b.contains(mouseX, mouseY));
            b.update(dt);
        }
        if (phase == Phase.CHECKPOINT || phase == Phase.QUIZ) {
            quizPanel.update(dt);
            if (quizPanel.isFinished()) {
                finishQuiz(phase == Phase.CHECKPOINT);
            }
        } else if (phase == Phase.CODING) {
            codingPanel.update(dt);
        }
    }

    private boolean tabEnabled(int i) {
        if (content == null) {
            return false;
        }
        switch (i) {
            case 0: return true;
            case 1: return progress().isActivityDone(quest.getIndex(), Activity.LESSON);
            case 2: return progress().isActivityDone(quest.getIndex(), Activity.CHECKPOINT);
            default: return progress().isActivityDone(quest.getIndex(), Activity.QUIZ);
        }
    }

    private int activeTab() {
        switch (phase) {
            case LESSON: return 0;
            case CHECKPOINT: case CHECKPOINT_RESULT: return 1;
            case QUIZ: case QUIZ_RESULT: return 2;
            case CODING: return 3;
            default: return -1;
        }
    }

    private void openTab(int i) {
        switch (i) {
            case 0: startPhase(Phase.LESSON); break;
            case 1: startPhase(Phase.CHECKPOINT); break;
            case 2: startPhase(Phase.QUIZ); break;
            default: startPhase(Phase.CODING); break;
        }
    }

    private boolean hasUnsavedCode() {
        return phase == Phase.CODING && !codingPanel.getCode().equals(content.getChallenge().getStarterCode());
    }

    @Override
    public void keyPressed(int keyCode) {
        if (quest == null) {
            return;
        }
        if (confirmLeave.isVisible()) {
            confirmLeave.keyPressed(keyCode);
            return;
        }
        if (keyCode == KeyEvent.VK_ESCAPE) {
            if (phase == Phase.CODING && codingPanel.isResultOpen()) {
                codingPanel.closeResult();
            } else if (hasUnsavedCode()) {
                confirmLeave.show();
            } else {
                leave();
            }
            return;
        }
        switch (phase) {
            case LESSON:
                if (keyCode == KeyEvent.VK_RIGHT || keyCode == KeyEvent.VK_ENTER) {
                    nextPage();
                } else if (keyCode == KeyEvent.VK_LEFT) {
                    previousPage();
                } else if (keyCode == KeyEvent.VK_DOWN) {
                    scroll += 16;
                } else if (keyCode == KeyEvent.VK_UP) {
                    scroll = Math.max(0, scroll - 16);
                }
                break;
            case CHECKPOINT:
            case QUIZ:
                quizPanel.keyPressed(keyCode);
                break;
            case CODING:
                codingPanel.keyPressed(keyCode);
                break;
            case CHECKPOINT_RESULT:
            case QUIZ_RESULT:
                if (keyCode == KeyEvent.VK_ENTER) {
                    resultPrimaryAction();
                }
                break;
            case NO_CONTENT:
            case COMPLETE:
                if (keyCode == KeyEvent.VK_ENTER) {
                    leave();
                }
                break;
            default:
                break;
        }
    }

    @Override
    public void keyTyped(char c) {
        if (quest == null || confirmLeave.isVisible()) {
            return;
        }
        if (phase == Phase.CHECKPOINT || phase == Phase.QUIZ) {
            quizPanel.keyTyped(c);
        } else if (phase == Phase.CODING) {
            codingPanel.keyTyped(c);
        }
    }

    @Override
    public void mouseMoved(int x, int y) {
        mouseX = x;
        mouseY = y;
        confirmLeave.mouseMoved(x, y);
        quizPanel.mouseMoved(x, y);
        codingPanel.mouseMoved(x, y);
    }

    @Override
    public void mouseWheel(int rotation) {
        if (phase == Phase.LESSON) {
            scroll = Math.max(0, scroll + rotation * 16);
        } else if (phase == Phase.CODING) {
            codingPanel.mouseWheel(rotation);
        }
    }

    private void resultPrimaryAction() {
        boolean isCheckpoint = phase == Phase.CHECKPOINT_RESULT;
        if (lastPassed) {
            startPhase(isCheckpoint ? Phase.QUIZ : Phase.CODING);
        } else {
            startPhase(isCheckpoint ? Phase.CHECKPOINT : Phase.QUIZ);          // retry
        }
    }

    @Override
    public void mousePressed(int x, int y) {
        if (quest == null) {
            return;
        }
        if (confirmLeave.isVisible()) {
            confirmLeave.mousePressed(x, y);
            return;
        }
        if (phase != Phase.NO_CONTENT) {
            for (int i = 0; i < tabs.length; i++) {
                if (tabs[i].contains(x, y) && tabEnabled(i) && activeTab() != i) {
                    SoundManager.getInstance().play(SoundManager.Sfx.CLICK);
                    openTab(i);
                    return;
                }
            }
        }
        switch (phase) {
            case LESSON:
                if (backButton.contains(x, y)) {
                    backButton.activate();
                } else if (nextButton.contains(x, y)) {
                    nextButton.activate();
                }
                break;
            case CHECKPOINT:
            case QUIZ:
                quizPanel.mousePressed(x, y);
                break;
            case CODING:
                codingPanel.mousePressed(x, y, screensFontMetrics());
                break;
            case CHECKPOINT_RESULT:
            case QUIZ_RESULT:
                if (primaryButton.contains(x, y)) {
                    SoundManager.getInstance().play(SoundManager.Sfx.CLICK);
                    resultPrimaryAction();
                } else if (secondaryButton.contains(x, y)) {
                    SoundManager.getInstance().play(SoundManager.Sfx.CLICK);
                    startPhase(Phase.LESSON);
                }
                break;
            case NO_CONTENT:
            case COMPLETE:
                if (worldButton.contains(x, y)) {
                    worldButton.activate();
                }
                break;
            default:
                break;
        }
    }

    private FontMetrics fontMetricsCache;

    /** The code editor needs font metrics to turn a mouse click into a cursor column. */
    private FontMetrics screensFontMetrics() { return fontMetricsCache; }

    // ------------------------------------------------------------------ drawing

    @Override
    public void render(Graphics2D g) {
        fontMetricsCache = g.getFontMetrics(GameConfig.FONT_SMALL);
        sky.draw(g);
        g.setColor(new Color(0, 0, 0, 120));
        g.fillRect(0, 0, GameConfig.WIDTH, GameConfig.HEIGHT);
        if (quest == null) {
            return;
        }
        drawHeader(g);
        switch (phase) {
            case NO_CONTENT: drawNoContent(g); break;
            case LESSON: drawLesson(g); break;
            case CHECKPOINT:
            case QUIZ: quizPanel.draw(g); break;
            case CHECKPOINT_RESULT:
            case QUIZ_RESULT: drawQuizResult(g); break;
            case CODING: codingPanel.draw(g); break;
            default: drawComplete(g); break;
        }
        if (confirmLeave.isVisible()) {
            confirmLeave.draw(g);
        }
    }

    private void drawHeader(Graphics2D g) {
        FontMetrics fm = g.getFontMetrics(GameConfig.FONT_BODY);
        String title = "QUEST " + quest.getQuestNumber() + ": " + quest.getTitle();
        GameRenderer.drawText(g, GameRenderer.fit(fm, title, 218), 8, 17, GameConfig.FONT_BODY, quest.getTrack().getPrimary());
        int active = activeTab();
        for (int i = 0; i < tabs.length; i++) {
            boolean enabled = tabEnabled(i);
            boolean done = content != null && i < 4 && progress().isActivityDone(quest.getIndex(), Activity.values()[i]);
            Color borderColor;
            Color fillColor;
            if (i == active) {
                borderColor = GameConfig.GOLD;
                fillColor = new Color(0x5B3FA0);
            } else if (enabled) {
                borderColor = GameConfig.LAVENDER;
                fillColor = GameConfig.NIGHT;
            } else {
                borderColor = new Color(0x45406B);
                fillColor = new Color(0x26213D);
            }
            Color textColor;
            if (done) {
                textColor = GameConfig.GREEN;
            } else if (enabled) {
                textColor = GameConfig.CREAM;
            } else {
                textColor = new Color(0x6A6585);
            }
            GameRenderer.drawPanel(g, tabs[i].x, tabs[i].y, tabs[i].width, tabs[i].height, fillColor, borderColor);
            GameRenderer.drawTextCentered(g, (done ? "v " : "") + TAB_NAMES[i], tabs[i].x + tabs[i].width / 2, tabs[i].y + 13,
                    GameConfig.FONT_SMALL, textColor);
        }
    }

    private void drawNoContent(Graphics2D g) {
        GameRenderer.drawPanel(g, 60, 60, 360, 140, GameConfig.NIGHT, GameConfig.GOLD);
        GameRenderer.drawTextCentered(g, quest.getTitle(), 240, 86, GameConfig.FONT_HEADING, GameConfig.GOLD);
        FontMetrics fm = g.getFontMetrics(GameConfig.FONT_BODY);
        int y = 110;
        String text = "The scribes are still writing this lesson! Its lesson, quiz and coding challenge arrive in a later content batch. "
                + "Java Kingdom Level 1 is fully playable now.";
        for (String line : GameRenderer.wrapText(fm, text, 330)) {
            GameRenderer.drawTextCentered(g, line, 240, y, GameConfig.FONT_BODY, GameConfig.CREAM);
            y += 14;
        }
        worldButton.draw(g);
    }

    private void drawLesson(Graphics2D g) {
        List<LessonPage> pages = content.getLesson().getPages();
        LessonPage p = pages.get(page);
        GameRenderer.drawPanel(g, 10, 28, 460, 208);
        GameRenderer.drawText(g, p.title(), 20, 48, GameConfig.FONT_HEADING, GameConfig.GOLD);
        GameRenderer.drawTextRight(g, "Page " + (page + 1) + "/" + pages.size(), 460, 46, GameConfig.FONT_SMALL, GameConfig.LAVENDER);

        Shape oldClip = g.getClip();
        g.clipRect(14, 54, 452, 178);
        FontMetrics body = g.getFontMetrics(GameConfig.FONT_BODY);
        List<String> lines = GameRenderer.wrapText(body, p.text(), 436);
        int codeLines = p.hasCode() ? p.code().split("\n").length : 0;
        int contentHeight = lines.size() * 14 + (p.hasCode() ? codeLines * 11 + 16 : 0);
        scroll = Math.min(scroll, Math.max(0, contentHeight - 170));
        int y = 68 - (int) scroll;
        for (String line : lines) {
            GameRenderer.drawText(g, line, 20, y, GameConfig.FONT_BODY, GameConfig.CREAM);
            y += 14;
        }
        if (p.hasCode()) {
            y += 2;
            String[] code = p.code().split("\n");
            GameRenderer.drawPanel(g, 20, y - 6, 440, codeLines * 11 + 10, new Color(0x0F0B22), GameConfig.PURPLE);
            boolean inBlock = false;
            for (int i = 0; i < code.length; i++) {
                inBlock = CodeHighlighter.drawLine(g, code[i], 28, y + 6 + i * 11, language(), inBlock);
            }
        }
        g.setClip(oldClip);
        if (contentHeight > 170) {
            GameRenderer.drawTextRight(g, "UP/DOWN or mouse wheel: scroll", 462, 232, GameConfig.FONT_SMALL, GameConfig.GRAY);
        }

        boolean last = page + 1 == pages.size();
        nextButton.setLabel(last ? "START CHECKPOINT >" : "NEXT >");
        backButton.setEnabled(page > 0);
        backButton.draw(g);
        nextButton.draw(g);
        for (int i = 0; i < pages.size(); i++) {                                 // page dots
            g.setColor(i == page ? GameConfig.GOLD : new Color(0x6A6585));
            g.fillRect(240 - pages.size() * 6 + i * 12, 249, 6, 6);
        }
    }

    private void drawQuizResult(Graphics2D g) {
        boolean checkpoint = phase == Phase.CHECKPOINT_RESULT;
        Color accent = lastPassed ? GameConfig.GREEN : GameConfig.RED;
        GameRenderer.drawPanel(g, 60, 36, 360, 224, GameConfig.NIGHT, accent);
        GameRenderer.drawTextCentered(g, checkpoint ? "KNOWLEDGE CHECKPOINT" : "QUEST QUIZ", 240, 60, GameConfig.FONT_BODY, GameConfig.GOLD);
        GameRenderer.drawTextCentered(g, lastPassed ? "PASSED!" : "NOT YET!", 240, 92, GameConfig.FONT_HEADING, accent);
        GameRenderer.drawTextCentered(g, resultLine, 240, 116, GameConfig.FONT_BODY, GameConfig.CREAM);
        FontMetrics fm = g.getFontMetrics(GameConfig.FONT_SMALL);
        int y = 138;
        for (String line : GameRenderer.wrapText(fm, rewardLine, 320)) {
            GameRenderer.drawTextCentered(g, line, 240, y, GameConfig.FONT_SMALL, lastPassed ? GameConfig.GOLD : GameConfig.ORANGE);
            y += 11;
        }
        GameRenderer.drawTextCentered(g, "Failing never blocks you - retry as often as you like.", 240, 160, GameConfig.FONT_SMALL, GameConfig.LAVENDER);
        primaryButton.setLabel(lastPassed ? (checkpoint ? "GO TO THE QUIZ >" : "CODING CHALLENGE >") : "TRY AGAIN");
        primaryButton.setEnabled(true);
        secondaryButton.setLabel("REVIEW THE LESSON");
        primaryButton.draw(g);
        secondaryButton.draw(g);
    }

    private void drawComplete(Graphics2D g) {
        boolean done = progress().isQuestCompleted(quest.getIndex());
        GameRenderer.drawPanel(g, 60, 34, 360, 226, GameConfig.NIGHT, done ? GameConfig.GOLD : GameConfig.LAVENDER);
        GameRenderer.drawTextCentered(g, done ? "QUEST COMPLETE!" : "QUEST PROGRESS", 240, 62, GameConfig.FONT_HEADING, GameConfig.GOLD);
        GameRenderer.drawTextCentered(g, quest.getTitle(), 240, 80, GameConfig.FONT_BODY, GameConfig.CREAM);
        int y = 102;
        Activity[] activities = Activity.values();
        String[] names = {"Lesson", "Knowledge checkpoint", "Quiz", "Coding challenge"};
        for (int i = 0; i < activities.length; i++) {
            boolean ok = progress().isActivityDone(quest.getIndex(), activities[i]);
            int best = progress().getBestScore(quest.getIndex(), activities[i]);
            String mark = "[ ]";
            Color markColor = GameConfig.GRAY;
            Color nameColor = GameConfig.GRAY;
            if (ok) {
                mark = "[x]";
                markColor = GameConfig.GREEN;
                nameColor = GameConfig.CREAM;
            }
            GameRenderer.drawText(g, mark, 100, y, GameConfig.FONT_BODY, markColor);
            GameRenderer.drawText(g, names[i], 130, y, GameConfig.FONT_BODY, nameColor);
            if (best > 0) {
                GameRenderer.drawTextRight(g, "best " + best + "%", 390, y, GameConfig.FONT_SMALL, GameConfig.LAVENDER);
            }
            y += 18;
        }
        if (done) {
            GameRenderer.drawTextCentered(g, "Quest reward earned: " + quest.getTotalXp() + " XP  +  1 Health Potion", 240, y + 8, GameConfig.FONT_SMALL, GameConfig.GOLD);
            if (state.getQuestManager().areLevelQuestsComplete(quest.getTrack(), quest.getLevelNumber())) {
                String boss = LearningTrack.forType(quest.getTrack()).getLevel(quest.getLevelNumber()).getBossName();
                GameRenderer.drawTextCentered(g, "All quests of this level done! " + boss + " awaits at the boss gate.", 240, y + 22,
                        GameConfig.FONT_SMALL, new Color(0xFF9AA8));
            }
        }
        GameRenderer.drawTextCentered(g, "Level " + state.getPlayer().getLevel() + "   XP " + state.getPlayer().getXp() + "/"
                + state.getPlayer().getXpToNextLevel(), 240, 208, GameConfig.FONT_SMALL, GameConfig.CREAM);
        GameRenderer.drawBar(g, 150, 212, 180, 7, state.getPlayer().getXpProgress(), GameConfig.ORANGE);
        worldButton.draw(g);
    }
}
