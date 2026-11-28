package mindmaze.ui;

import java.awt.Color;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import mindmaze.core.GameConfig;
import mindmaze.core.GameRenderer;
import mindmaze.core.SoundManager;
import mindmaze.learning.CodingChallenge.Language;
import mindmaze.learning.QuizQuestion;
import mindmaze.learning.QuizQuestion.ArrangeQuestion;
import mindmaze.learning.QuizQuestion.ChoiceQuestion;
import mindmaze.learning.QuizQuestion.FillBlankQuestion;
import mindmaze.ui.CodeEditor.CodeHighlighter;

/**
 * Shows one question at a time and handles all five question types (multiple choice, true/false,
 * identify the error, fill in the blank, arrange the code). After each answer it gives feedback and an explanation.
 * The panel never decides rewards - it only reports the score; the LessonScreen does the rest.
 */
public class QuizPanel {

    private enum Phase { ANSWERING, FEEDBACK }

    private static final int X = 10;
    private static final int Y = 30;
    private static final int W = 460;
    private static final int H = 232;

    private String title = "";
    private List<QuizQuestion> questions = Collections.emptyList();
    private Language language = Language.JAVA;
    private int index;
    private int correct;
    private int errorsSolved;
    private boolean finished;
    private Phase phase = Phase.ANSWERING;

    private int selected = -1;
    private final StringBuilder typed = new StringBuilder();
    private final List<Integer> arranged = new ArrayList<>();
    private boolean lastCorrect;
    private String givenAnswerText = "";
    private final List<Rectangle> optionRects = new ArrayList<>();
    private int mouseX = -1;
    private int mouseY = -1;
    private double time;

    private final PixelButton submitButton = new PixelButton("SUBMIT", 362, 238, 100, 22, this::submit).accent(GameConfig.GREEN);
    private final PixelButton nextButton = new PixelButton("NEXT >", 362, 238, 100, 22, this::next).accent(GameConfig.ORANGE);
    private final PixelButton resetButton = new PixelButton("RESET", 362, 210, 100, 20, () -> arranged.clear()).accent(GameConfig.RED);

    public void setLanguage(Language language) { this.language = language; }

    public void start(String title, List<QuizQuestion> questions) {
        this.title = title;
        this.questions = questions;
        index = 0;
        correct = 0;
        errorsSolved = 0;
        finished = false;
        resetInput();
    }

    private void resetInput() {
        phase = Phase.ANSWERING;
        selected = -1;
        typed.setLength(0);
        arranged.clear();
    }

    public boolean isFinished() { return finished; }
    public int getCorrectCount() { return correct; }
    public int getTotal() { return questions.size(); }
    public int getErrorsSolved() { return errorsSolved; }

    private QuizQuestion current() { return questions.get(index); }

    private boolean canSubmit() {
        QuizQuestion q = current();
        if (q instanceof FillBlankQuestion) {
            return typed.length() > 0;
        }
        if (q instanceof ArrangeQuestion) {
            return arranged.size() == ((ArrangeQuestion) q).getShuffledLines().size();
        }
        return selected >= 0;
    }

    private void submit() {
        if (phase != Phase.ANSWERING || !canSubmit()) {
            return;
        }
        QuizQuestion q = current();
        String answer;
        if (q instanceof FillBlankQuestion) {
            answer = typed.toString();
            givenAnswerText = answer;
        } else if (q instanceof ArrangeQuestion) {
            StringBuilder ids = new StringBuilder();
            StringBuilder text = new StringBuilder();
            List<String> lines = ((ArrangeQuestion) q).getShuffledLines();
            for (int i = 0; i < arranged.size(); i++) {
                ids.append(i == 0 ? "" : ",").append(arranged.get(i));
                text.append(i == 0 ? "" : "  ").append(lines.get(arranged.get(i)).trim());
            }
            answer = ids.toString();
            givenAnswerText = text.toString();
        } else {
            answer = String.valueOf(selected);
            givenAnswerText = ((ChoiceQuestion) q).getOptions().get(selected);
        }
        lastCorrect = q.check(answer);
        if (lastCorrect) {
            correct++;
            if (q.getType() == QuizQuestion.Type.IDENTIFY_ERROR) {
                errorsSolved++;
            }
        }
        SoundManager.getInstance().play(lastCorrect ? SoundManager.Sfx.CONFIRM : SoundManager.Sfx.ERROR);
        phase = Phase.FEEDBACK;
    }

    private void next() {
        if (phase != Phase.FEEDBACK) {
            return;
        }
        index++;
        if (index >= questions.size()) {
            finished = true;
        } else {
            resetInput();
        }
    }

    // ------------------------------------------------------------------ input

    public void update(double dt) {
        time += dt;
        submitButton.setHovered(submitButton.contains(mouseX, mouseY) && canSubmitSafe());
        nextButton.setHovered(nextButton.contains(mouseX, mouseY));
        resetButton.setHovered(resetButton.contains(mouseX, mouseY));
        submitButton.setEnabled(canSubmitSafe());
        submitButton.update(dt);
        nextButton.update(dt);
        resetButton.update(dt);
    }

    private boolean canSubmitSafe() { return !questions.isEmpty() && !finished && canSubmit(); }

    public void keyPressed(int keyCode) {
        if (finished || questions.isEmpty()) {
            return;
        }
        if (keyCode == KeyEvent.VK_ENTER) {
            if (phase == Phase.ANSWERING) {
                submit();
            } else {
                next();
            }
        } else if (phase == Phase.ANSWERING && keyCode >= KeyEvent.VK_1 && keyCode <= KeyEvent.VK_9) {
            pick(keyCode - KeyEvent.VK_1);
        }
    }

    public void keyTyped(char c) {
        if (finished || questions.isEmpty() || phase != Phase.ANSWERING || !(current() instanceof FillBlankQuestion)) {
            return;
        }
        if (c == '\b') {
            if (typed.length() > 0) {
                typed.deleteCharAt(typed.length() - 1);
            }
        } else if (c >= 32 && c != 127 && typed.length() < 30) {
            typed.append(c);
        }
    }

    private void pick(int optionIndex) {
        QuizQuestion q = current();
        if (q instanceof ArrangeQuestion) {
            if (optionIndex < ((ArrangeQuestion) q).getShuffledLines().size()) {
                Integer boxed = optionIndex;
                if (arranged.contains(boxed)) {
                    arranged.remove(boxed);
                } else {
                    arranged.add(optionIndex);
                }
            }
        } else if (q instanceof ChoiceQuestion && optionIndex < ((ChoiceQuestion) q).getOptions().size()) {
            selected = optionIndex;
        }
    }

    public void mouseMoved(int x, int y) {
        mouseX = x;
        mouseY = y;
    }

    public void mousePressed(int x, int y) {
        if (finished || questions.isEmpty()) {
            return;
        }
        if (phase == Phase.ANSWERING) {
            for (int i = 0; i < optionRects.size(); i++) {
                if (optionRects.get(i).contains(x, y)) {
                    SoundManager.getInstance().play(SoundManager.Sfx.CLICK);
                    pick(i);
                    return;
                }
            }
            if (submitButton.contains(x, y) && canSubmit()) {
                submitButton.activate();
            } else if (current() instanceof ArrangeQuestion && resetButton.contains(x, y)) {
                resetButton.activate();
            }
        } else if (nextButton.contains(x, y)) {
            nextButton.activate();
        }
    }

    // ------------------------------------------------------------------ drawing

    public void draw(Graphics2D g) {
        if (questions.isEmpty() || finished) {
            return;
        }
        QuizQuestion q = current();
        GameRenderer.drawPanel(g, X, Y, W, H);
        GameRenderer.drawText(g, title.toUpperCase(), X + 10, Y + 16, GameConfig.FONT_BODY, GameConfig.GOLD);
        GameRenderer.drawTextRight(g, "Question " + (index + 1) + "/" + questions.size() + "   Correct: " + correct,
                X + W - 10, Y + 16, GameConfig.FONT_SMALL, GameConfig.LAVENDER);

        FontMetrics body = g.getFontMetrics(GameConfig.FONT_BODY);
        String[] parts = q.getPrompt().split("\n", 2);
        int y = Y + 36;
        for (String line : GameRenderer.wrapText(body, parts[0], W - 24)) {
            GameRenderer.drawText(g, line, X + 10, y, GameConfig.FONT_BODY, GameConfig.CREAM);
            y += 14;
        }
        if (parts.length > 1) {                                                // code in the prompt gets its own box
            String[] code = parts[1].split("\n");
            int boxHeight = code.length * 11 + 6;
            GameRenderer.drawPanel(g, X + 10, y - 4, W - 20, boxHeight, new Color(0x0F0B22), GameConfig.PURPLE);
            boolean inBlock = false;
            for (int i = 0; i < code.length; i++) {
                inBlock = CodeHighlighter.drawLine(g, code[i], X + 16, y + 6 + i * 11, language, inBlock);
            }
            y += boxHeight + 2;
        }
        int top = y + 2;

        optionRects.clear();
        if (phase == Phase.ANSWERING) {
            drawAnswerArea(g, q, top);
            if (q instanceof ArrangeQuestion) {
                resetButton.draw(g);
            }
            submitButton.draw(g);
            GameRenderer.drawText(g, hintFor(q), X + 10, Y + H - 6, GameConfig.FONT_SMALL, GameConfig.LAVENDER);
        } else {
            drawFeedback(g, q, top);
            nextButton.setLabel(index + 1 == questions.size() ? "FINISH" : "NEXT >");
            nextButton.draw(g);
        }
    }

    private String hintFor(QuizQuestion q) {
        if (q instanceof FillBlankQuestion) {
            return "Type the missing word, then press ENTER.";
        }
        if (q instanceof ArrangeQuestion) {
            return "Click the lines in the right order (1-9 keys also work).";
        }
        return "Click an answer or press its number, then ENTER.";
    }

    private void drawAnswerArea(Graphics2D g, QuizQuestion q, int top) {
        if (q instanceof ChoiceQuestion) {
            List<String> options = ((ChoiceQuestion) q).getOptions();
            for (int i = 0; i < options.size(); i++) {
                Rectangle r = new Rectangle(X + 10, top + i * 23, 340, 20);
                optionRects.add(r);
                boolean on = (i == selected);
                boolean hover = r.contains(mouseX, mouseY);
                Color fillColor = new Color(0x2B1F4E);
                if (on) {
                    fillColor = new Color(0x5B3FA0);
                } else if (hover) {
                    fillColor = new Color(0x3A2C66);
                }
                GameRenderer.drawPanel(g, r.x, r.y, r.width, r.height, fillColor, on ? GameConfig.GOLD : GameConfig.PURPLE);
                String label = (i + 1) + ")  " + options.get(i);
                GameRenderer.drawText(g, GameRenderer.fit(g.getFontMetrics(GameConfig.FONT_BODY), label, r.width - 14),
                        r.x + 7, r.y + 14, GameConfig.FONT_BODY, on ? GameConfig.GOLD : GameConfig.CREAM);
            }
        } else if (q instanceof FillBlankQuestion) {
            GameRenderer.drawPanel(g, X + 10, top + 4, 340, 24, GameConfig.INK, GameConfig.GOLD);
            String shown = typed + ((int) (time * 2) % 2 == 0 ? "_" : "");
            GameRenderer.drawText(g, shown, X + 18, top + 20, GameConfig.FONT_BODY, GameConfig.CREAM);
        } else if (q instanceof ArrangeQuestion) {
            List<String> lines = ((ArrangeQuestion) q).getShuffledLines();
            for (int i = 0; i < lines.size(); i++) {
                Rectangle r = new Rectangle(X + 10, top + i * 17, 340, 15);
                optionRects.add(r);
                int order = arranged.indexOf(i);
                boolean chosen = order >= 0;
                GameRenderer.drawPanel(g, r.x, r.y, r.width, r.height, chosen ? new Color(0x4A2F7A) : new Color(0x2B1F4E),
                        chosen ? GameConfig.GOLD : GameConfig.PURPLE);
                CodeHighlighter.drawLine(g, GameRenderer.fit(g.getFontMetrics(GameConfig.FONT_SMALL), lines.get(i), 290), r.x + 26, r.y + 11, language, false);
                GameRenderer.drawText(g, chosen ? String.valueOf(order + 1) : String.valueOf(i + 1), r.x + 8, r.y + 11,
                        GameConfig.FONT_SMALL, chosen ? GameConfig.GOLD : GameConfig.GRAY);
            }
        }
    }

    private void drawFeedback(Graphics2D g, QuizQuestion q, int top) {
        int y = top + 8;
        GameRenderer.drawText(g, lastCorrect ? "CORRECT!" : "NOT QUITE...", X + 10, y + 6, GameConfig.FONT_HEADING,
                lastCorrect ? GameConfig.GREEN : GameConfig.RED);
        y += 20;
        FontMetrics small = g.getFontMetrics(GameConfig.FONT_SMALL);
        if (!lastCorrect) {
            for (String line : GameRenderer.wrapText(small, "Your answer: " + givenAnswerText, 340)) {
                GameRenderer.drawText(g, line, X + 10, y + 4, GameConfig.FONT_SMALL, new Color(0xFF9AA8));
                y += 11;
            }
            for (String line : GameRenderer.wrapText(small, "Correct answer: " + q.getCorrectAnswerText(), 340)) {
                GameRenderer.drawText(g, line, X + 10, y + 4, GameConfig.FONT_SMALL, GameConfig.GREEN);
                y += 11;
            }
            y += 3;
        }
        for (String line : GameRenderer.wrapText(small, q.getExplanation(), 340)) {
            GameRenderer.drawText(g, line, X + 10, y + 6, GameConfig.FONT_SMALL, GameConfig.CREAM);
            y += 11;
        }
    }
}
