package mindmaze.learning;

import java.util.ArrayList;
import java.util.List;
import mindmaze.learning.CodingChallenge.Language;

// SIMPLIFIES CODE CHECKING
public final class SyntaxChecker {

    private SyntaxChecker() { }

    public static List<String> check(Language language, String code) {
        List<String> problems = new ArrayList<>();
        if (language != Language.JAVA) {
            return problems;
        }
        int curly = 0, round = 0, square = 0;
        String[] lines = code.split("\n", -1);
        for (int n = 0; n < lines.length; n++) {
            String line = lines[n];
            boolean inString = false;
            for (int i = 0; i < line.length(); i++) {
                char c = line.charAt(i);
                if (inString) {
                    if (c == '\\') {
                        i++;
                    } else if (c == '"') {
                        inString = false;
                    }
                } else if (c == '"') {
                    inString = true;
                } else if (c == '{') {
                    curly++;
                } else if (c == '}') {
                    curly--;
                } else if (c == '(') {
                    round++;
                } else if (c == ')') {
                    round--;
                } else if (c == '[') {
                    square++;
                } else if (c == ']') {
                    square--;
                }
            }
            if (inString) {
                problems.add("Line " + (n + 1) + ": a text in quotes is not closed.");
            }
            String t = line.trim();
            boolean looksLikeStatement = t.startsWith("System.") || t.matches("(int|double|float|long|char|boolean|String)\\s+\\w+.*");
            boolean continues = t.endsWith("&&") || t.endsWith("||") || t.endsWith("?") || t.endsWith(":") || t.endsWith("=")
                || t.endsWith("-") || t.endsWith("*") || t.endsWith("/") || t.endsWith("%");
            boolean braceOnNextLine = t.endsWith(")") && nextLineStartsWithBrace(lines, n);      // int add(int a, int b)  newline  {
            if (looksLikeStatement && !continues && !braceOnNextLine && !t.endsWith(";") && !t.endsWith("{") && !t.endsWith(",")
                    && !t.endsWith("(") && !t.endsWith("+")) {
                problems.add("Line " + (n + 1) + ": this statement should end with a semicolon ;");
            }
        }
        if (curly != 0) {
            problems.add(curly > 0 ? "A curly bracket { is never closed with }." : "There is a } without a matching {.");
        }
        if (round != 0) {
            problems.add("The round brackets ( ) are not balanced.");
        }
        if (square != 0) {
            problems.add("The square brackets [ ] are not balanced.");
        }
        return problems;
    }

    /** True if the next non-empty line begins with an opening curly bracket (a method written with the brace on its own line). */
    private static boolean nextLineStartsWithBrace(String[] lines, int index) {
        for (int i = index + 1; i < lines.length; i++) {
            String t = lines[i].trim();
            if (!t.isEmpty()) {
                return t.startsWith("{");
            }
        }
        return false;
    }

    public static String stripComments(String code) {
        StringBuilder out = new StringBuilder();
        boolean inString = false;
        boolean inChar = false;
        int i = 0;
        while (i < code.length()) {
            char c = code.charAt(i);
            char next = i + 1 < code.length() ? code.charAt(i + 1) : '\0';
            if (inString || inChar) {
                out.append(c);
                if (c == '\\' && i + 1 < code.length()) {
                    out.append(code.charAt(++i));
                } else if (inString && c == '"') {
                    inString = false;
                } else if (inChar && c == '\'') {
                    inChar = false;
                }
                i++;
            } else if (c == '"') {
                inString = true;
                out.append(c);
                i++;
            } else if (c == '\'') {
                inChar = true;
                out.append(c);
                i++;
            } else if (c == '/' && next == '/') {
                while (i < code.length() && code.charAt(i) != '\n') {
                    out.append(' ');
                    i++;
                }
            } else if (c == '/' && next == '*') {
                i += 2;
                out.append("  ");
                while (i < code.length() && !(code.charAt(i) == '*' && i + 1 < code.length() && code.charAt(i + 1) == '/')) {
                    out.append(code.charAt(i) == '\n' ? '\n' : ' ');
                    i++;
                }
                if (i < code.length()) {
                    out.append("  ");
                    i += 2;
                }
            } else {
                out.append(c);
                i++;
            }
        }
        return out.toString();
    }
}
