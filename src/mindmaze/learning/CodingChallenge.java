package mindmaze.learning;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;
import mindmaze.progress.ExperienceManager.XpReward;

// CODING CHALLENGE (QUEST / LESSON)
public class CodingChallenge {

    public static final int PASS_SCORE = 70;

    // CATEGORIES OF RULES (SYNTAX, CONCEPT, OUTPUT, COMPLETENESS)
    public enum Category {
        SYNTAX("Correct syntax", 20), CONCEPT("Programming concepts", 30), OUTPUT("Correct output", 30), COMPLETENESS("Completeness", 20);

        private final String label;
        private final int weight;

        Category(String label, int weight) {
            this.label = label;
            this.weight = weight;
        }

        public String getLabel() { return label; }
        public int getWeight() { return weight; }
    }

    public static class Rule {
        private enum Kind { CODE, RAW, FORBIDDEN, OUTPUT_CONTAINS, OUTPUT_EXACT, OUTPUT_REGEX }

        private final Category category;
        private final Kind kind;
        private final String label;
        private final String hint;
        private final String text;
        private final Pattern pattern;

        private Rule(Category category, Kind kind, String label, String text, String hint) {
            this.category = category;
            this.kind = kind;
            this.label = label;
            this.text = text;
            this.hint = hint;
            this.pattern = (kind == Kind.OUTPUT_CONTAINS || kind == Kind.OUTPUT_EXACT) ? null : Pattern.compile(text, Pattern.DOTALL);
        }

        /** The code (without comments) must match the pattern. */
        public static Rule code(Category category, String label, String regex, String hint) {
            return new Rule(category, Kind.CODE, label, regex, hint);
        }

        /** The original text (comments included) must match the pattern - used for rules about comments. */
        public static Rule raw(Category category, String label, String regex, String hint) {
            return new Rule(category, Kind.RAW, label, regex, hint);
        }

        /** The code must NOT match the pattern. */
        public static Rule forbid(Category category, String label, String regex, String hint) {
            return new Rule(category, Kind.FORBIDDEN, label, regex, hint);
        }

        /** The predicted output must contain this text (capital letters ignored). */
        public static Rule outputContains(String label, String text, String hint) {
            return new Rule(Category.OUTPUT, Kind.OUTPUT_CONTAINS, label, text, hint);
        }

        /** The predicted output must contain this text exactly (capital letters count). */
        public static Rule outputExact(String label, String text, String hint) {
            return new Rule(Category.OUTPUT, Kind.OUTPUT_EXACT, label, text, hint);
        }

        public static Rule outputRegex(String label, String regex, String hint) {
            return new Rule(Category.OUTPUT, Kind.OUTPUT_REGEX, label, regex, hint);
        }

        public Category getCategory() { return category; }
        public String getLabel() { return label; }
        public String getHint() { return hint; }

        boolean passes(String stripped, String raw, String output) {
            switch (kind) {
                case CODE: return pattern.matcher(stripped).find();
                case RAW: return pattern.matcher(raw).find();
                case FORBIDDEN: return !pattern.matcher(stripped).find();
                case OUTPUT_CONTAINS: return output.toLowerCase().contains(text.toLowerCase());
                case OUTPUT_EXACT: return output.contains(text);
                default: return pattern.matcher(output).find();
            }
        }
    }

    public record RuleResult(Rule rule, boolean passed) { }

    // RESULT PANEL NEEDS
    public static class Result {
        private final int score;
        private final boolean passed;
        private final Map<Category, Integer> categoryPercent;
        private final List<RuleResult> ruleResults;
        private final List<String> syntaxProblems;
        private final String predictedOutput;

        Result(int score, boolean passed, Map<Category, Integer> categoryPercent, List<RuleResult> ruleResults,
               List<String> syntaxProblems, String predictedOutput) {
            this.score = score;
            this.passed = passed;
            this.categoryPercent = categoryPercent;
            this.ruleResults = ruleResults;
            this.syntaxProblems = syntaxProblems;
            this.predictedOutput = predictedOutput;
        }

        public int getScore() { return score; }
        public boolean isPassed() { return passed; }
        public int getCategoryPercent(Category c) { return categoryPercent.get(c); }
        public List<RuleResult> getRuleResults() { return Collections.unmodifiableList(ruleResults); }
        public List<String> getSyntaxProblems() { return Collections.unmodifiableList(syntaxProblems); }
        public String getPredictedOutput() { return predictedOutput; }
    }

    private final Language language;
    private final String title;
    private final String description;
    private final String instructions;
    private final String starterCode;
    private final String exampleCode;
    private final String expectedOutput;
    private final XpReward difficulty;
    private final List<String> hints;
    private final List<Rule> rules;
    private final String referenceSolution;

    public CodingChallenge(Language language, String title, String description, String instructions, String starterCode,
                           String exampleCode, String expectedOutput, XpReward difficulty, List<String> hints,
                           List<Rule> rules, String referenceSolution) {
        this.language = language;
        this.title = title;
        this.description = description;
        this.instructions = instructions;
        this.starterCode = starterCode;
        this.exampleCode = exampleCode;
        this.expectedOutput = expectedOutput;
        this.difficulty = difficulty;
        this.hints = hints;
        this.rules = rules;
        this.referenceSolution = referenceSolution;
    }

    public Language getLanguage() { return language; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public String getInstructions() { return instructions; }
    public String getStarterCode() { return starterCode; }
    public String getExampleCode() { return exampleCode; }
    public String getExpectedOutput() { return expectedOutput; }
    public XpReward getDifficulty() { return difficulty; }
    public List<String> getHints() { return Collections.unmodifiableList(hints); }
    public List<Rule> getRules() { return Collections.unmodifiableList(rules); }

    // AUTOMATIC TEST TO PROVE CORRECT ANSWER
    public String getReferenceSolution() { return referenceSolution; }

    // CHECKS STUDENT'S CODE AND GIVES SCORE
    public Result evaluate(String code) {
        String stripped = SyntaxChecker.stripComments(code);
        String output = language == Language.JAVA ? JavaOutputSimulator.simulate(stripped) : "";
        List<String> problems = code.isBlank() ? new ArrayList<>() : SyntaxChecker.check(language, stripped);

        Map<Category, Integer> percent = new EnumMap<>(Category.class);
        List<RuleResult> results = new ArrayList<>();
        double total = 0;
        for (Category c : Category.values()) {
            int passedCount = 0;
            int ruleCount = 0;
            for (Rule r : rules) {
                if (r.getCategory() == c) {
                    boolean ok = !code.isBlank() && r.passes(stripped, code, output);
                    results.add(new RuleResult(r, ok));
                    ruleCount++;
                    passedCount += ok ? 1 : 0;
                }
            }
            double ratio = ruleCount == 0 ? 1.0 : passedCount / (double) ruleCount;
            if (c == Category.SYNTAX && !problems.isEmpty()) {
                ratio *= 0.5;                                  
            }
            if (code.isBlank()) {
                ratio = 0;
            }
            percent.put(c, (int) Math.round(ratio * 100));
            total += ratio * c.getWeight();
        }
        int score = (int) Math.round(total);
        return new Result(score, score >= PASS_SCORE, percent, results, problems, output);
    }

    public static List<String> hints(String... hints) { return Arrays.asList(hints); }

    // LANGUAGE A QUEST TEACHES
    public enum Language {
        JAVA, PYTHON, CPP, HTML_CSS;

        public static Language forTrack(TrackType track) {
            switch (track) {
                case JAVA: return JAVA;
                case PYTHON: return PYTHON;
                case CPP: return CPP;
                default: return HTML_CSS;
            }
        }
    }
}
