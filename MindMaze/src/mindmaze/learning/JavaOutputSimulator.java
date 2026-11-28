package mindmaze.learning;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

// PREDICTS SIMPLE JAVA PROGRAM PRINTS
public final class JavaOutputSimulator {

    private static final Pattern PRINT_START = Pattern.compile("System\\.out\\.(println|print)\\s*\\(");

    private JavaOutputSimulator() { }

    public static String simulate(String code) {
        String predicted = JavaMiniInterpreter.run(code);
        if (predicted != null) {
            return predicted;
        }
        return simulateSimple(code);
    }

    // ORIGINAL SIMPLE READER
    private static String simulateSimple(String code) {
        StringBuilder out = new StringBuilder();
        Matcher m = PRINT_START.matcher(code);
        int position = 0;
        while (m.find(position)) {
            boolean newLine = m.group(1).equals("println");
            int i = m.end();
            int depth = 1;
            boolean inString = false;
            StringBuilder argument = new StringBuilder();
            while (i < code.length() && depth > 0) {
                char c = code.charAt(i);
                if (inString) {
                    argument.append(c);
                    if (c == '\\' && i + 1 < code.length()) {
                        argument.append(code.charAt(++i));
                    } else if (c == '"') {
                        inString = false;
                    }
                } else if (c == '"') {
                    inString = true;
                    argument.append(c);
                } else if (c == '(') {
                    depth++;
                    argument.append(c);
                } else if (c == ')') {
                    depth--;
                    if (depth > 0) {
                        argument.append(c);
                    }
                } else {
                    argument.append(c);
                }
                i++;
            }
            if (depth != 0) {
                break;                                 
            }
            out.append(evaluate(argument.toString().trim()));
            if (newLine) {
                out.append('\n');
            }
            position = i;
        }
        return out.toString();
    }

    private static String evaluate(String expression) {
        if (expression.isEmpty()) {
            return "";
        }
        List<String> parts = splitOnPlus(expression);
        boolean anyText = false;
        for (String p : parts) {
            anyText = anyText || p.trim().startsWith("\"");
        }
        if (!anyText && parts.size() > 1) {              
            long sum = 0;
            for (String p : parts) {
                try {
                    sum += Long.parseLong(p.trim());
                } catch (NumberFormatException e) {
                    return "<?>";
                }
            }
            return String.valueOf(sum);
        }
        StringBuilder result = new StringBuilder();
        for (String p : parts) {
            result.append(operandText(p.trim()));
        }
        return result.toString();
    }

    private static String operandText(String operand) {
        if (operand.length() >= 2 && operand.startsWith("\"") && operand.endsWith("\"")) {
            return unescape(operand.substring(1, operand.length() - 1));
        }
        if (operand.length() >= 3 && operand.startsWith("'") && operand.endsWith("'")) {
            return unescape(operand.substring(1, operand.length() - 1));
        }
        if (operand.matches("-?\\d+(\\.\\d+)?") || operand.equals("true") || operand.equals("false")) {
            return operand;
        }
        return "<?>";
    }

    private static List<String> splitOnPlus(String expression) {
        List<String> parts = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean inString = false;
        for (int i = 0; i < expression.length(); i++) {
            char c = expression.charAt(i);
            if (inString) {
                current.append(c);
                if (c == '\\' && i + 1 < expression.length()) {
                    current.append(expression.charAt(++i));
                } else if (c == '"') {
                    inString = false;
                }
            } else if (c == '"') {
                inString = true;
                current.append(c);
            } else if (c == '+') {
                parts.add(current.toString());
                current = new StringBuilder();
            } else {
                current.append(c);
            }
        }
        parts.add(current.toString());
        return parts;
    }

    private static String unescape(String text) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (c == '\\' && i + 1 < text.length()) {
                char n = text.charAt(++i);
                if (n == 'n') {
                    sb.append('\n');
                } else if (n == 't') {
                    sb.append('\t');
                } else {
                    sb.append(n);
                }
            } else {
                sb.append(c);
            }
        }
        return sb.toString();
    }
}
