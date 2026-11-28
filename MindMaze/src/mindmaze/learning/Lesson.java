package mindmaze.learning;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

// BEGINNER FRIENDLY LESSON
public class Lesson {

    private final String title;
    private final List<LessonPage> pages;

    public Lesson(String title, LessonPage... pages) {
        this.title = title;
        this.pages = Arrays.asList(pages);
    }

    public String getTitle() { return title; }
    public List<LessonPage> getPages() { return Collections.unmodifiableList(pages); }
    public int getPageCount() { return pages.size(); }

    public record LessonPage(String title, String text, String code) {

        public LessonPage(String title, String text) { this(title, text, ""); }

        public boolean hasCode() { return code != null && !code.isEmpty(); }
    }
}
