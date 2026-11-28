package mindmaze.learning;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * ABSTRACTION: the parent of all question types. Every question can check an answer and describe the
 * correct answer, but HOW it checks is decided by each subclass (POLYMORPHISM).
 * Answers are passed around as plain text so the quiz screen can treat all questions the same way.
 */
public abstract class QuizQuestion {

    public enum Type { MULTIPLE_CHOICE, TRUE_FALSE, FILL_BLANK, IDENTIFY_ERROR, ARRANGE_CODE }

    private final Type type;
    private final String prompt;
    private final String explanation;

    protected QuizQuestion(Type type, String prompt, String explanation) {
        this.type = type;
        this.prompt = prompt;
        this.explanation = explanation;
    }

    public Type getType() { return type; }
    public String getPrompt() { return prompt; }
    public String getExplanation() { return explanation; }

    // TRUE IF ANSWER IS CORRECT
    public abstract boolean check(String answer);

    // CORRECT ANSWER IN WORDS
    public abstract String getCorrectAnswerText();

    public static class ChoiceQuestion extends QuizQuestion {

        private final List<String> options;
        private final int correctIndex;

        private ChoiceQuestion(Type type, String prompt, String explanation, int correctIndex, String... options) {
            super(type, prompt, explanation);
            List<Integer> order = new ArrayList<>();
            for (int i = 0; i < options.length; i++) {
                order.add(i);
            }
            if (type != Type.TRUE_FALSE) {
                Collections.shuffle(order, new Random(prompt.hashCode() * 31L + options.length));
            }
            String[] mixed = new String[options.length];
            int newCorrect = 0;
            for (int i = 0; i < order.size(); i++) {
                mixed[i] = options[order.get(i)];
                if (order.get(i) == correctIndex) {
                    newCorrect = i;
                }
            }
            this.options = Arrays.asList(mixed);
            this.correctIndex = newCorrect;
        }

        // POSITION OF CORRECT ANSWER
        public static ChoiceQuestion multipleChoice(String prompt, int correctIndex, String explanation, String... options) {
            return new ChoiceQuestion(Type.MULTIPLE_CHOICE, prompt, explanation, correctIndex, options);
        }

        public static ChoiceQuestion trueFalse(String statement, boolean isTrue, String explanation) {
            return new ChoiceQuestion(Type.TRUE_FALSE, statement, explanation, isTrue ? 0 : 1, "True", "False");
        }

        public static ChoiceQuestion identifyError(String prompt, int correctIndex, String explanation, String... options) {
            return new ChoiceQuestion(Type.IDENTIFY_ERROR, prompt, explanation, correctIndex, options);
        }

        public List<String> getOptions() { return Collections.unmodifiableList(options); }

        @Override
        public boolean check(String answer) {
            try {
                return Integer.parseInt(answer.trim()) == correctIndex;
            } catch (NumberFormatException e) {
                return false;
            }
        }

        @Override
        public String getCorrectAnswerText() { return options.get(correctIndex); }
    }

    public static class FillBlankQuestion extends QuizQuestion {

        private final List<String> accepted;

        public FillBlankQuestion(String prompt, String explanation, String... acceptedAnswers) {
            super(Type.FILL_BLANK, prompt, explanation);
            this.accepted = Arrays.asList(acceptedAnswers);
        }

        @Override
        public boolean check(String answer) {
            String cleaned = answer.trim();
            for (String a : accepted) {
                if (a.equals(cleaned)) {
                    return true;
                }
            }
            return false;
        }

        @Override
        public String getCorrectAnswerText() { return accepted.get(0); }
    }

    public static class ArrangeQuestion extends QuizQuestion {

        private final List<String> correctOrder;
        private final List<String> shuffled;

        public ArrangeQuestion(String prompt, String explanation, String... linesInCorrectOrder) {
            super(Type.ARRANGE_CODE, prompt, explanation);
            this.correctOrder = Arrays.asList(linesInCorrectOrder);
            List<String> copy = new ArrayList<>(correctOrder);
            Random rnd = new Random(prompt.hashCode());               // same shuffle every time for the same question
            do {
                Collections.shuffle(copy, rnd);
            } while (copy.equals(correctOrder) && copy.size() > 1);
            this.shuffled = copy;
        }

        public List<String> getCorrectOrder() { return Collections.unmodifiableList(correctOrder); }

        public List<String> getShuffledLines() { return Collections.unmodifiableList(shuffled); }

        @Override
        public boolean check(String answer) {
            String[] parts = answer.split(",");
            if (parts.length != correctOrder.size()) {
                return false;
            }
            for (int i = 0; i < parts.length; i++) {
                try {
                    if (!shuffled.get(Integer.parseInt(parts[i].trim())).equals(correctOrder.get(i))) {
                        return false;
                    }
                } catch (NumberFormatException | IndexOutOfBoundsException e) {
                    return false;
                }
            }
            return true;
        }

        @Override
        public String getCorrectAnswerText() {
            StringBuilder sb = new StringBuilder();
            for (String line : correctOrder) {
                sb.append(sb.length() == 0 ? "" : "  /  ").append(line.trim());
            }
            return sb.toString();
        }
    }
}
