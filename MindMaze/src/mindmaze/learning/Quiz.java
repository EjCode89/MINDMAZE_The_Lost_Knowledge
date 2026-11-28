package mindmaze.learning;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

// SET OF QUESTIONS WITH PASSING PERCENTAGE
public class Quiz {

    public static final int PASS_PERCENT = 60;

    private final String title;
    private final List<QuizQuestion> questions;

    public Quiz(String title, QuizQuestion... questions) {
        this.title = title;
        this.questions = Arrays.asList(questions);
    }

    public String getTitle() { return title; }
    public List<QuizQuestion> getQuestions() { return Collections.unmodifiableList(questions); }

    public int percent(int correct) { return correct * 100 / questions.size(); }

    public boolean isPassing(int correct) { return percent(correct) >= PASS_PERCENT; }
}
