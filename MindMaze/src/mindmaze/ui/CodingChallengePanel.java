package mindmaze.ui;

import java.awt.Color;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.Shape;
import java.util.List;
import java.util.function.Consumer;
import mindmaze.core.GameConfig;
import mindmaze.core.GameRenderer;
import mindmaze.core.SoundManager;
import mindmaze.learning.CodingChallenge;
import mindmaze.learning.CodingChallenge.Category;

/**
 * The coding challenge interface: problem description, instructions, expected output, a code editor,
 * Submit / Hint / Reset / Example buttons and a results window with the score breakdown.
 * It always tells the student that the code is checked with SIMPLIFIED validation (it is not compiled).
 */
public class CodingChallengePanel {

    private final CodeEditor editor = new CodeEditor(166, 28, 308, 150);
    private final PixelButton submitButton = new PixelButton("SUBMIT (F5)", 166, 182, 94, 22, this::submit).accent(GameConfig.GREEN);
    private final PixelButton hintButton = new PixelButton("HINT", 264, 182, 64, 22, this::showHint).accent(GameConfig.GOLD);
    private final PixelButton resetButton = new PixelButton("RESET", 332, 182, 64, 22, this::resetCode).accent(GameConfig.RED);
    private final PixelButton exampleButton = new PixelButton("EXAMPLE", 400, 182, 74, 22, this::toggleExample).accent(GameConfig.LAVENDER);
    private final PixelButton resultButton = new PixelButton("", 336, 236, 106, 20, this::resultButtonPressed).accent(GameConfig.GREEN);

    private final Consumer<CodingChallenge.Result> onSubmit;
    private final Runnable onContinue;

    private CodingChallenge challenge;
    private CodingChallenge.Result lastResult;
    private boolean autoShowResult = true;
    private boolean resultOpen;
    private boolean showingExample;
    private String savedCode = "";
    private String resultFooter = "";
    private int hintsShown;
    private String message = "";
    private int infoOffset;
    private boolean compactInfo;
    private int mouseX = -1;
    private int mouseY = -1;
    private int infoScroll;          // how far the task text on the left is scrolled (mouse wheel over it)
    private int infoScrollMax;       // the most it can be scrolled (0 when everything fits)

    /**
     * @param onSubmit   called with the result every time the student submits (the screen awards XP there)
     * @param onContinue called when the student presses CONTINUE after a passing result
     */
    public CodingChallengePanel(Consumer<CodingChallenge.Result> onSubmit, Runnable onContinue) {
        this.onSubmit = onSubmit;
        this.onContinue = onContinue;
    }

    public void start(CodingChallenge challenge) {
        this.challenge = challenge;
        infoScroll = 0;
        editor.setLanguage(challenge.getLanguage());
        editor.setReadOnly(false);
        editor.setText(challenge.getStarterCode());
        lastResult = null;
        resultOpen = false;
        showingExample = false;
        hintsShown = 0;
        message = "Write your solution in the editor, then press SUBMIT (or F5).";
        exampleButton.setLabel("EXAMPLE");
        hintButton.setLabel("HINT 0/" + challenge.getHints().size());
    }

    /** Pushes the information column down (the boss screen draws the boss above it). */
    public void setInfoOffset(int pixels) { this.infoOffset = pixels; }

    /** Compact mode hides the long description so the task and expected output fit under the boss picture. */
    public void setCompactInfo(boolean compact) { this.compactInfo = compact; }

    /** When false, the result window is NOT opened automatically - the boss screen plays an animation first. */
    public void setAutoShowResult(boolean autoShow) { this.autoShowResult = autoShow; }

    public void setResultFooter(String text) { this.resultFooter = text; }

    public boolean isResultOpen() { return resultOpen; }

    public CodingChallenge.Result getLastResult() { return lastResult; }

    public void showResult() { resultOpen = lastResult != null; }

    public void closeResult() { resultOpen = false; }

    public String getCode() { return showingExample ? savedCode : editor.getText(); }

    // ------------------------------------------------------------------ actions

    private void submit() {
        if (showingExample) {
            toggleExample();
        }
        lastResult = challenge.evaluate(editor.getText());
        SoundManager.getInstance().play(lastResult.isPassed() ? SoundManager.Sfx.CONFIRM : SoundManager.Sfx.ERROR);
        resultFooter = "";
        onSubmit.accept(lastResult);
        if (autoShowResult) {
            resultOpen = true;
        }
    }

    private void showHint() {
        List<String> hints = challenge.getHints();
        if (hints.isEmpty()) {
            return;
        }
        hintsShown = Math.min(hints.size(), hintsShown + 1);
        message = "Hint " + hintsShown + "/" + hints.size() + ": " + hints.get(hintsShown - 1);
        hintButton.setLabel("HINT " + hintsShown + "/" + hints.size());
    }

    private void resetCode() {
        if (showingExample) {
            toggleExample();
        }
        editor.setText(challenge.getStarterCode());
        message = "The editor was reset to the starting code.";
    }

    private void toggleExample() {
        if (!showingExample) {
            savedCode = editor.getText();
            editor.setText(challenge.getExampleCode());
            editor.setReadOnly(true);
            showingExample = true;
            exampleButton.setLabel("MY CODE");
            message = "This is an EXAMPLE of a similar program (read-only). Press MY CODE to go back.";
        } else {
            editor.setText(savedCode);
            editor.setReadOnly(false);
            showingExample = false;
            exampleButton.setLabel("EXAMPLE");
            message = "Back to your code.";
        }
    }

    private void resultButtonPressed() {
        resultOpen = false;
        if (lastResult != null && lastResult.isPassed()) {
            onContinue.run();
        }
    }

    // ------------------------------------------------------------------ input

    public void update(double dt) {
        editor.update(dt);
        for (PixelButton b : new PixelButton[] {submitButton, hintButton, resetButton, exampleButton, resultButton}) {
            b.setHovered(b.contains(mouseX, mouseY));
            b.update(dt);
        }
    }

    public void keyPressed(int keyCode) {
        if (resultOpen) {
            return;
        }
        if (keyCode == java.awt.event.KeyEvent.VK_F5) {                     // keyboard shortcut for SUBMIT
            submit();
        } else {
            editor.keyPressed(keyCode);
        }
    }

    public void keyTyped(char c) {
        if (!resultOpen) {
            editor.keyTyped(c);
        }
    }

    public void mouseMoved(int x, int y) {
        mouseX = x;
        mouseY = y;
    }

    public void mousePressed(int x, int y, FontMetrics editorMetrics) {
        if (resultOpen) {
            if (resultButton.contains(x, y)) {
                resultButton.activate();
            }
            return;
        }
        if (editor.contains(x, y)) {
            editor.mousePressed(x, y, editorMetrics);
        }
        for (PixelButton b : new PixelButton[] {submitButton, hintButton, resetButton, exampleButton}) {
            if (b.contains(x, y)) {
                b.activate();
                return;
            }
        }
    }

    public void mouseWheel(int rotation) {
        if (resultOpen) {
            return;
        }
        if (mouseX >= 0 && mouseX < 164) {                                  // the wheel scrolls the task text when the mouse is over it
            infoScroll = Math.max(0, Math.min(infoScrollMax, infoScroll + rotation * 16));
        } else {
            editor.mouseWheel(rotation);
        }
    }

    // ------------------------------------------------------------------ drawing

    public void draw(Graphics2D g) {
        if (challenge == null) {
            return;
        }
        drawInfoColumn(g);
        editor.draw(g);
        submitButton.draw(g);
        hintButton.draw(g);
        resetButton.draw(g);
        exampleButton.draw(g);
        GameRenderer.drawPanel(g, 166, 208, 308, 54, GameConfig.NIGHT, GameConfig.PURPLE);
        FontMetrics small = g.getFontMetrics(GameConfig.FONT_SMALL);
        int y = 220;
        List<String> lines = GameRenderer.wrapText(small, message, 292);
        for (int i = 0; i < Math.min(3, lines.size()); i++) {
            GameRenderer.drawText(g, lines.get(i), 174, y, GameConfig.FONT_SMALL, GameConfig.CREAM);
            y += 11;
        }
        GameRenderer.drawText(g, "Simplified check - your code is not compiled or run.", 174, 258, GameConfig.FONT_SMALL, GameConfig.GRAY);
        if (resultOpen && lastResult != null) {
            drawResult(g);
        }
    }

    private void drawInfoColumn(Graphics2D g) {
        int top = 28 + infoOffset;
        GameRenderer.drawPanel(g, 6, top, 156, 234 - infoOffset, GameConfig.NIGHT, GameConfig.LAVENDER);
        Shape oldClip = g.getClip();
        g.clipRect(8, top + 2, 152, 230 - infoOffset);
        FontMetrics small = g.getFontMetrics(GameConfig.FONT_SMALL);
        g.translate(0, -infoScroll);
        int y = top + 14;
        for (String line : GameRenderer.wrapText(g.getFontMetrics(GameConfig.FONT_BODY), challenge.getTitle(), 140)) {
            GameRenderer.drawText(g, line, 12, y, GameConfig.FONT_BODY, GameConfig.GOLD);
            y += 13;
        }
        y += 2;
        if (!compactInfo) {
            for (String line : GameRenderer.wrapText(small, challenge.getDescription(), 142)) {
                GameRenderer.drawText(g, line, 12, y, GameConfig.FONT_SMALL, GameConfig.CREAM);
                y += 11;
            }
        }
        y += 4;
        GameRenderer.drawText(g, "TASK", 12, y, GameConfig.FONT_SMALL, GameConfig.GOLD);
        y += 11;
        for (String line : GameRenderer.wrapText(small, challenge.getInstructions(), 142)) {
            GameRenderer.drawText(g, line, 12, y, GameConfig.FONT_SMALL, GameConfig.CREAM);
            y += 11;
        }
        y += 4;
        GameRenderer.drawText(g, "EXPECTED OUTPUT", 12, y, GameConfig.FONT_SMALL, GameConfig.GOLD);
        y += 4;
        String[] expected = challenge.getExpectedOutput().split("\n");
        GameRenderer.drawPanel(g, 10, y, 144, expected.length * 11 + 6, new Color(0x0F0B22), GameConfig.PURPLE);
        for (int i = 0; i < expected.length; i++) {
            GameRenderer.drawText(g, GameRenderer.fit(small, expected[i], 134), 14, y + 11 + i * 11, GameConfig.FONT_SMALL, new Color(0x8EE88A));
        }
        y += expected.length * 11 + 14;
        String reward = compactInfo ? "Boss reward: " + (mindmaze.progress.ExperienceManager.XpReward.BOSS.getXp() + mindmaze.progress.ExperienceManager.XpReward.LEVEL_COMPLETE.getXp()) + " XP"
                : "Reward: " + challenge.getDifficulty().getXp() + " XP";
        GameRenderer.drawText(g, reward, 12, y, GameConfig.FONT_SMALL, GameConfig.ORANGE);
        g.translate(0, infoScroll);
        infoScrollMax = Math.max(0, y + 18 - (top + 234 - infoOffset - 4));
        infoScroll = Math.min(infoScroll, infoScrollMax);
        if (infoScrollMax > 0) {                                            // tell the student there is more text
            String more = infoScroll < infoScrollMax ? "wheel: more v" : "wheel: up ^";
            g.setColor(GameConfig.NIGHT);
            g.fillRect(10, top + 220 - infoOffset, 148, 11);
            GameRenderer.drawText(g, more, 84, top + 229 - infoOffset, GameConfig.FONT_SMALL, GameConfig.GOLD);
        }
        g.setClip(oldClip);
    }

    private void drawResult(Graphics2D g) {
        g.setColor(new Color(0, 0, 0, 170));
        g.fillRect(0, 0, GameConfig.WIDTH, GameConfig.HEIGHT);
        CodingChallenge.Result r = lastResult;
        Color accent = r.isPassed() ? GameConfig.GREEN : GameConfig.RED;
        GameRenderer.drawPanel(g, 30, 22, 420, 238, GameConfig.NIGHT, accent);
        GameRenderer.drawText(g, "SUBMISSION RESULT", 42, 40, GameConfig.FONT_BODY, GameConfig.GOLD);
        GameRenderer.drawText(g, r.getScore() + "%", 42, 66, GameConfig.FONT_HEADING, accent);
        GameRenderer.drawText(g, r.isPassed() ? "PASSED!" : "NOT YET - try again!", 92, 66, GameConfig.FONT_BODY, accent);

        int y = 78;
        for (Category c : Category.values()) {                                  // the 4 scoring criteria
            GameRenderer.drawText(g, c.getLabel() + " (" + c.getWeight() + "%)", 42, y + 8, GameConfig.FONT_SMALL, GameConfig.CREAM);
            GameRenderer.drawBar(g, 42, y + 11, 140, 5, r.getCategoryPercent(c) / 100.0, r.getCategoryPercent(c) >= 70 ? GameConfig.GREEN : GameConfig.ORANGE);
            GameRenderer.drawTextRight(g, r.getCategoryPercent(c) + "%", 192, y + 17, GameConfig.FONT_SMALL, GameConfig.LAVENDER);
            y += 25;
        }
        FontMetrics small = g.getFontMetrics(GameConfig.FONT_SMALL);
        GameRenderer.drawText(g, "Predicted output:", 42, y + 4, GameConfig.FONT_SMALL, GameConfig.GOLD);
        String[] out = r.getPredictedOutput().isEmpty() ? new String[] {"(nothing printed)"} : r.getPredictedOutput().split("\n");
        GameRenderer.drawPanel(g, 42, y + 8, 150, 38, new Color(0x0F0B22), GameConfig.PURPLE);
        for (int i = 0; i < Math.min(3, out.length); i++) {
            GameRenderer.drawText(g, GameRenderer.fit(small, out[i], 140), 46, y + 20 + i * 10, GameConfig.FONT_SMALL, new Color(0x8EE88A));
        }

        // checklist (right side)
        int ry = 50;
        GameRenderer.drawText(g, "CHECKLIST", 206, 40, GameConfig.FONT_SMALL, GameConfig.GOLD);
        for (CodingChallenge.RuleResult rr : r.getRuleResults()) {
            if (ry > 196) {
                break;
            }
            String mark = "[ ]";
            Color markColor = GameConfig.RED;
            Color labelColor = new Color(0xFF9AA8);
            if (rr.passed()) {
                mark = "[x]";
                markColor = GameConfig.GREEN;
                labelColor = GameConfig.CREAM;
            }
            GameRenderer.drawText(g, mark, 206, ry + 8, GameConfig.FONT_SMALL, markColor);
            GameRenderer.drawText(g, GameRenderer.fit(small, rr.rule().getLabel(), 215), 228, ry + 8, GameConfig.FONT_SMALL, labelColor);
            ry += 11;
        }
        // first feedback message
        String feedback = "";
        if (!r.getSyntaxProblems().isEmpty()) {
            feedback = "Syntax: " + r.getSyntaxProblems().get(0);
        } else {
            for (CodingChallenge.RuleResult rr : r.getRuleResults()) {
                if (!rr.passed()) {
                    feedback = "Tip: " + rr.rule().getHint();
                    break;
                }
            }
        }
        if (r.isPassed() && feedback.isEmpty()) {
            feedback = "Great work! Every check passed.";
        }
        y = Math.max(ry + 6, 150);
        for (String line : GameRenderer.wrapText(small, feedback, 225)) {
            if (y < 206) {
                GameRenderer.drawText(g, line, 206, y, GameConfig.FONT_SMALL, GameConfig.ORANGE);
                y += 11;
            }
        }
        GameRenderer.drawText(g, "Simplified validation - not a real compiler.", 42, 228, GameConfig.FONT_SMALL, GameConfig.GRAY);
        List<String> footerLines = GameRenderer.wrapText(small, resultFooter, 285);
        for (int i = 0; i < Math.min(2, footerLines.size()); i++) {
            GameRenderer.drawText(g, footerLines.get(i), 42, 241 + i * 11, GameConfig.FONT_SMALL, GameConfig.GOLD);
        }
        resultButton.setLabel(r.isPassed() ? "CONTINUE >" : "TRY AGAIN");
        resultButton.draw(g);
    }
}
