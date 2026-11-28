package mindmaze.ui;

import java.awt.Color;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.Shape;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import mindmaze.core.GameConfig;
import mindmaze.core.GameRenderer;
import mindmaze.learning.CodingChallenge.Language;

/**
 * A small multi-line code editor drawn with Java2D: typing, Enter (auto-indent), Backspace, arrows,
 * mouse click to place the cursor, scrolling, line numbers and syntax coloring.
 */
public class CodeEditor {

    private static final int LINE_HEIGHT = 11;
    private static final int GUTTER = 20;
    private static final int MAX_LINES = 250;
    private static final int MAX_COLUMNS = 160;

    private final int x, y, width, height;
    private final List<StringBuilder> lines = new ArrayList<>();
    private Language language = Language.JAVA;
    private int cursorLine;
    private int cursorColumn;
    private int scrollTop;
    private boolean readOnly;
    private double blink;

    public CodeEditor(int x, int y, int width, int height) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        setText("");
    }

    public void setLanguage(Language language) { this.language = language; }
    public void setReadOnly(boolean readOnly) { this.readOnly = readOnly; }

    public void setText(String text) {
        lines.clear();
        for (String line : text.split("\n", -1)) {
            lines.add(new StringBuilder(line.replace("\t", "    ")));
        }
        cursorLine = 0;
        cursorColumn = 0;
        scrollTop = 0;
    }

    public String getText() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < lines.size(); i++) {
            sb.append(i == 0 ? "" : "\n").append(lines.get(i));
        }
        return sb.toString();
    }

    private int visibleLines() { return (height - 6) / LINE_HEIGHT; }

    public void update(double dt) { blink += dt; }

    // ------------------------------------------------------------------ input

    /** Typed characters, including Backspace ('\b'), Enter ('\n') and Tab ('\t'). */
    public void keyTyped(char c) {
        if (readOnly) {
            return;
        }
        StringBuilder line = lines.get(cursorLine);
        if (c == '\b') {
            if (cursorColumn > 0) {
                line.deleteCharAt(--cursorColumn);
            } else if (cursorLine > 0) {
                StringBuilder previous = lines.get(cursorLine - 1);
                cursorColumn = previous.length();
                previous.append(line);
                lines.remove(cursorLine--);
            }
        } else if (c == 127) {
            if (cursorColumn < line.length()) {
                line.deleteCharAt(cursorColumn);
            } else if (cursorLine + 1 < lines.size()) {
                line.append(lines.remove(cursorLine + 1));
            }
        } else if (c == '\n' || c == '\r') {
            if (lines.size() < MAX_LINES) {
                String indent = leadingSpaces(line.toString());
                boolean opens = line.substring(0, cursorColumn).trim().endsWith("{");
                String rest = line.substring(cursorColumn);
                line.setLength(cursorColumn);
                String newIndent = opens ? indent + "    " : indent;
                lines.add(cursorLine + 1, new StringBuilder(newIndent + rest));
                cursorLine++;
                cursorColumn = newIndent.length();
            }
        } else if (c == '\t') {
            insert("    ");
        } else if (c >= 32 && c != 127) {
            if (c == '}' && line.substring(0, cursorColumn).trim().isEmpty() && cursorColumn >= 4) {
                line.delete(cursorColumn - 4, cursorColumn);             // closing brace steps back one indent
                cursorColumn -= 4;
            }
            insert(String.valueOf(c));
        }
        ensureCursorVisible();
        blink = 0;
    }

    private void insert(String text) {
        StringBuilder line = lines.get(cursorLine);
        if (line.length() + text.length() <= MAX_COLUMNS) {
            line.insert(cursorColumn, text);
            cursorColumn += text.length();
        }
    }

    private static String leadingSpaces(String s) {
        int n = 0;
        while (n < s.length() && s.charAt(n) == ' ') {
            n++;
        }
        return s.substring(0, n);
    }

    /** Arrow keys, Home, End, Page Up / Down. */
    public void keyPressed(int keyCode) {
        switch (keyCode) {
            case KeyEvent.VK_LEFT:
                if (cursorColumn > 0) {
                    cursorColumn--;
                } else if (cursorLine > 0) {
                    cursorLine--;
                    cursorColumn = lines.get(cursorLine).length();
                }
                break;
            case KeyEvent.VK_RIGHT:
                if (cursorColumn < lines.get(cursorLine).length()) {
                    cursorColumn++;
                } else if (cursorLine + 1 < lines.size()) {
                    cursorLine++;
                    cursorColumn = 0;
                }
                break;
            case KeyEvent.VK_UP:
                cursorLine = Math.max(0, cursorLine - 1);
                break;
            case KeyEvent.VK_DOWN:
                cursorLine = Math.min(lines.size() - 1, cursorLine + 1);
                break;
            case KeyEvent.VK_HOME:
                cursorColumn = 0;
                break;
            case KeyEvent.VK_END:
                cursorColumn = lines.get(cursorLine).length();
                break;
            case KeyEvent.VK_PAGE_UP:
                cursorLine = Math.max(0, cursorLine - visibleLines());
                break;
            case KeyEvent.VK_PAGE_DOWN:
                cursorLine = Math.min(lines.size() - 1, cursorLine + visibleLines());
                break;
            default:
                return;
        }
        cursorColumn = Math.min(cursorColumn, lines.get(cursorLine).length());
        ensureCursorVisible();
        blink = 0;
    }

    public boolean contains(int mx, int my) {
        return mx >= x && mx < x + width && my >= y && my < y + height;
    }

    public void mousePressed(int mx, int my, FontMetrics fm) {
        if (!contains(mx, my)) {
            return;
        }
        cursorLine = Math.max(0, Math.min(lines.size() - 1, scrollTop + (my - y - 3) / LINE_HEIGHT));
        String text = lines.get(cursorLine).toString();
        int col = 0;
        while (col < text.length() && x + GUTTER + 3 + fm.stringWidth(text.substring(0, col + 1)) - fm.stringWidth(text.substring(col, col + 1)) / 2 < mx) {
            col++;
        }
        cursorColumn = col;
        blink = 0;
    }

    public void mouseWheel(int rotation) {
        scrollTop = Math.max(0, Math.min(Math.max(0, lines.size() - visibleLines()), scrollTop + rotation * 3));
    }

    private void ensureCursorVisible() {
        if (cursorLine < scrollTop) {
            scrollTop = cursorLine;
        } else if (cursorLine >= scrollTop + visibleLines()) {
            scrollTop = cursorLine - visibleLines() + 1;
        }
    }

    // ------------------------------------------------------------------ drawing

    public void draw(Graphics2D g) {
        GameRenderer.drawPanel(g, x, y, width, height, new Color(0x0F0B22), readOnly ? GameConfig.GOLD : GameConfig.LAVENDER);
        g.setColor(new Color(0x1B1538));
        g.fillRect(x + 2, y + 2, GUTTER - 2, height - 4);
        FontMetrics fm = g.getFontMetrics(GameConfig.FONT_SMALL);
        Shape oldClip = g.getClip();
        g.clipRect(x + 2, y + 2, width - 4, height - 4);

        boolean inBlock = false;
        for (int i = 0; i < scrollTop && i < lines.size(); i++) {         // find out if we start inside a /* comment */
            inBlock = CodeHighlighter.drawLine(null, lines.get(i).toString(), 0, 0, language, inBlock);
        }
        int rows = Math.min(visibleLines(), lines.size() - scrollTop);
        for (int row = 0; row < rows; row++) {
            int index = scrollTop + row;
            int baseline = y + 12 + row * LINE_HEIGHT;
            if (index == cursorLine && !readOnly) {
                g.setColor(new Color(255, 255, 255, 18));
                g.fillRect(x + GUTTER, baseline - 9, width - GUTTER - 2, LINE_HEIGHT);
            }
            g.setFont(GameConfig.FONT_SMALL);
            g.setColor(new Color(0x6A6585));
            String number = String.valueOf(index + 1);
            g.drawString(number, x + GUTTER - 4 - fm.stringWidth(number), baseline);
            inBlock = CodeHighlighter.drawLine(g, lines.get(index).toString(), x + GUTTER + 3, baseline, language, inBlock);
        }
        if (!readOnly && (int) (blink * 2) % 2 == 0 && cursorLine >= scrollTop && cursorLine < scrollTop + visibleLines()) {
            int cx = x + GUTTER + 3 + fm.stringWidth(lines.get(cursorLine).substring(0, cursorColumn));
            int cy = y + 4 + (cursorLine - scrollTop) * LINE_HEIGHT;
            g.setColor(GameConfig.GOLD);
            g.fillRect(cx, cy, 1, LINE_HEIGHT - 1);
        }
        g.setClip(oldClip);
        if (lines.size() > visibleLines()) {                               // scroll bar
            int barHeight = Math.max(10, (height - 6) * visibleLines() / lines.size());
            int barY = y + 3 + (int) ((height - 6 - barHeight) * (scrollTop / (double) (lines.size() - visibleLines())));
            g.setColor(new Color(0x3A3358));
            g.fillRect(x + width - 5, y + 3, 3, height - 6);
            g.setColor(GameConfig.LAVENDER);
            g.fillRect(x + width - 5, barY, 3, barHeight);
        }
    }

    /** Colors code the way a real editor does (keywords, text, comments, numbers). */
    public static final class CodeHighlighter {

        private static final Color PLAIN = new Color(0xE8E4F8);
        private static final Color KEYWORD = new Color(0xFF8AD8);
        private static final Color STRING = new Color(0x8EE88A);
        private static final Color COMMENT = new Color(0x7C8AA8);
        private static final Color NUMBER = new Color(0xFFB05E);
        private static final Color TYPE = new Color(0x7CD8FF);

        private static final Set<String> JAVA = words("public private protected class static void int double float long char boolean byte short "
                + "if else switch case default for while do break continue return new final import package extends implements interface abstract "
                + "this super true false null try catch finally throw throws");
        private static final Set<String> PYTHON = words("def class if elif else for while in range return import from as try except finally "
                + "with pass break continue True False None and or not is lambda print input");
        private static final Set<String> CPP = words("int double float long char bool void if else switch case default for while do break continue return "
                + "class struct public private protected new delete const static using namespace include true false nullptr auto template");

        private CodeHighlighter() { }

        private static Set<String> words(String text) { return new HashSet<>(Arrays.asList(text.split(" "))); }

        private static Set<String> keywordsFor(Language language) {
            switch (language) {
                case PYTHON: return PYTHON;
                case CPP: return CPP;
                case JAVA: return JAVA;
                default: return new HashSet<>();
            }
        }

        /**
         * Draws one line of code starting at (x, baseline) and returns whether a /* block comment *&#47; is still open
         * at the end of the line. Pass g = null to only compute that state without drawing.
         */
        public static boolean drawLine(Graphics2D g, String line, int x, int baseline, Language language, boolean inBlockComment) {
            FontMetrics fm = g == null ? null : g.getFontMetrics(GameConfig.FONT_SMALL);
            Set<String> keywords = keywordsFor(language);
            int i = 0;
            int cx = x;
            boolean block = inBlockComment;
            while (i < line.length()) {
                int start = i;
                Color color = PLAIN;
                char c = line.charAt(i);
                if (block) {
                    int end = line.indexOf("*/", i);
                    i = end < 0 ? line.length() : end + 2;
                    block = end < 0;
                    color = COMMENT;
                } else if (language != Language.HTML_CSS && line.startsWith("/*", i)) {
                    block = true;
                    i += 2;
                    int end = line.indexOf("*/", i);
                    if (end >= 0) {
                        block = false;
                        i = end + 2;
                    } else {
                        i = line.length();
                    }
                    color = COMMENT;
                } else if ((language != Language.PYTHON && line.startsWith("//", i)) || (language == Language.PYTHON && c == '#')) {
                    i = line.length();
                    color = COMMENT;
                } else if (c == '"' || c == '\'') {
                    i++;
                    while (i < line.length() && line.charAt(i) != c) {
                        i += line.charAt(i) == '\\' ? 2 : 1;
                    }
                    i = Math.min(line.length(), i + 1);
                    color = STRING;
                } else if (language == Language.HTML_CSS && c == '<') {
                    int end = line.indexOf('>', i);
                    i = end < 0 ? line.length() : end + 1;
                    color = KEYWORD;
                } else if (Character.isDigit(c)) {
                    while (i < line.length() && (Character.isDigit(line.charAt(i)) || line.charAt(i) == '.')) {
                        i++;
                    }
                    color = NUMBER;
                } else if (Character.isLetter(c) || c == '_') {
                    while (i < line.length() && (Character.isLetterOrDigit(line.charAt(i)) || line.charAt(i) == '_')) {
                        i++;
                    }
                    String word = line.substring(start, i);
                    if (keywords.contains(word)) {
                        color = KEYWORD;
                    } else if (Character.isUpperCase(word.charAt(0))) {
                        color = TYPE;               // class names start with a capital letter
                    } else {
                        color = PLAIN;
                    }
                } else {
                    i++;
                }
                if (g != null) {
                    String token = line.substring(start, Math.max(i, start + 1));
                    g.setFont(GameConfig.FONT_SMALL);
                    g.setColor(color);
                    g.drawString(token, cx, baseline);
                    cx += fm.stringWidth(token);
                }
            }
            return block;
        }
    }
}
