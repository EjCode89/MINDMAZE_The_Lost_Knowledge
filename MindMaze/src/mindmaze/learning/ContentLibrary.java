package mindmaze.learning;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import mindmaze.learning.CodingChallenge.Category;
import mindmaze.learning.CodingChallenge.Rule;
import mindmaze.learning.QuizQuestion.ArrangeQuestion;
import mindmaze.learning.QuizQuestion.ChoiceQuestion;
import mindmaze.learning.QuizQuestion.FillBlankQuestion;

// LIBRARY OF ALL LESSONS, QUIZZES, CHALLENGES
public final class ContentLibrary {

    private static final Map<String, QuestContent> QUESTS = new HashMap<>();
    private static final Map<String, BossBattle> BOSSES = new HashMap<>();

    static {
        JavaLevel1Content.register();
        JavaLevel2Content.register();
        JavaLevel3Content.register();
        JavaLevel4Content.register();
        JavaLevel5Content.register();
    }

    private ContentLibrary() { }

    static void putQuest(TrackType track, int questIndex, QuestContent content) {
        QUESTS.put(track.name() + ":" + questIndex, content);
    }

    static void putBoss(BossBattle battle) {
        BOSSES.put(battle.getTrack().name() + ":" + battle.getLevel(), battle);
    }

    public static QuestContent getQuest(TrackType track, int questIndex) {
        return QUESTS.get(track.name() + ":" + questIndex);
    }

    public static BossBattle getBoss(TrackType track, int level) {
        return BOSSES.get(track.name() + ":" + level);
    }

    // CHECK CURRICULUM
    public static boolean isCurriculumComplete(TrackType track) {
        for (int q = 0; q < 25; q++) {
            if (getQuest(track, q) == null) {
                return false;
            }
        }
        for (int level = 1; level <= 5; level++) {
            if (getBoss(track, level) == null) {
                return false;
            }
        }
        return true;
    }

    public static int countQuests() { return QUESTS.size(); }

    public static int countBosses() { return BOSSES.size(); }

    public static class QuestContent {

        private final Lesson lesson;
        private final Quiz checkpoint;
        private final Quiz quiz;
        private final CodingChallenge challenge;

        public QuestContent(Lesson lesson, Quiz checkpoint, Quiz quiz, CodingChallenge challenge) {
            this.lesson = lesson;
            this.checkpoint = checkpoint;
            this.quiz = quiz;
            this.challenge = challenge;
        }

        public Lesson getLesson() { return lesson; }
        public Quiz getCheckpoint() { return checkpoint; }
        public Quiz getQuiz() { return quiz; }
        public CodingChallenge getChallenge() { return challenge; }
    }

    public static final class ContentKit {

        static final String CLASS_RULE = "class\\s+\\w+\\s*\\{";
        static final String MAIN_RULE = "public\\s+static\\s+void\\s+main\\s*\\(\\s*String\\s*\\[\\s*\\]\\s*\\w+\\s*\\)";
        static final String CLASS_HINT = "Start with: public class Main {";
        static final String MAIN_HINT = "Inside the class write: public static void main(String[] args) {";

        private ContentKit() { }


        static String lines(String... parts) { return String.join("\n", parts); }


        static String mainProgram(String... statements) {
            List<String> all = new ArrayList<>();
            all.add("public class Main {");
            all.add("    public static void main(String[] args) {");
            for (String s : statements) {
                all.add(s.isEmpty() ? "" : "        " + s);
            }
            all.add("    }");
            all.add("}");
            return String.join("\n", all);
        }

        static String program(String... lines) { return String.join("\n", lines); }

        // RULES THAT MUST SATISFY
        static List<Rule> basics(Rule... more) {
            List<Rule> list = new ArrayList<>();
            list.add(Rule.code(Category.SYNTAX, "Has a class", CLASS_RULE, CLASS_HINT));
            list.add(Rule.code(Category.SYNTAX, "Has the main method", MAIN_RULE, MAIN_HINT));
            list.add(Rule.forbid(Category.SYNTAX, "Correct capital letters", "\\bsystem\\.out", "Write System with a capital S."));
            list.addAll(Arrays.asList(more));
            return list;
        }

        static Rule syntax(String label, String regex, String hint) { return Rule.code(Category.SYNTAX, label, regex, hint); }

        static Rule concept(String label, String regex, String hint) { return Rule.code(Category.CONCEPT, label, regex, hint); }

        static Rule complete(String label, String regex, String hint) { return Rule.code(Category.COMPLETENESS, label, regex, hint); }

        static Rule forbid(Category category, String label, String regex, String hint) { return Rule.forbid(category, label, regex, hint); }

        static Rule outputLine(String text) { return Rule.outputExact("Prints: " + text, text, "The output must contain exactly: " + text); }

        static Rule outputLine(String label, String text, String hint) { return Rule.outputExact(label, text, hint); }

        static Rule outputRegex(String label, String regex, String hint) { return Rule.outputRegex(label, regex, hint); }

        // QUIZ SHORTCUTS

        /** Multiple choice: write the CORRECT answer first, then the wrong ones (the game mixes them). */
        static QuizQuestion mc(String prompt, String explanation, String correct, String... wrong) {
            String[] all = new String[wrong.length + 1];
            all[0] = correct;
            System.arraycopy(wrong, 0, all, 1, wrong.length);
            return ChoiceQuestion.multipleChoice(prompt, 0, explanation, all);
        }

        static QuizQuestion tf(String statement, boolean isTrue, String explanation) {
            return ChoiceQuestion.trueFalse(statement, isTrue, explanation);
        }

        /** Identify the error: the prompt holds the buggy code; write the CORRECT explanation first. */
        static QuizQuestion err(String prompt, String explanation, String correct, String... wrong) {
            String[] all = new String[wrong.length + 1];
            all[0] = correct;
            System.arraycopy(wrong, 0, all, 1, wrong.length);
            return ChoiceQuestion.identifyError(prompt, 0, explanation, all);
        }

        static QuizQuestion fill(String prompt, String explanation, String... accepted) {
            return new FillBlankQuestion(prompt, explanation, accepted);
        }

        static QuizQuestion arrange(String prompt, String explanation, String... linesInOrder) {
            return new ArrangeQuestion(prompt, explanation, linesInOrder);
        }

        static Quiz checkpoint(QuizQuestion... questions) { return new Quiz("Knowledge Checkpoint", questions); }

        static Quiz quiz(QuizQuestion... questions) { return new Quiz("Quest Quiz", questions); }
    }
}
