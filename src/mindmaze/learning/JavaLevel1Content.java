package mindmaze.learning;

import java.util.Arrays;
import java.util.List;
import mindmaze.learning.BossBattle.BossType;
import mindmaze.learning.CodingChallenge.Category;
import mindmaze.learning.CodingChallenge.Language;
import mindmaze.learning.CodingChallenge.Rule;
import mindmaze.learning.ContentLibrary.QuestContent;
import mindmaze.learning.Lesson.LessonPage;
import mindmaze.learning.QuizQuestion.ArrangeQuestion;
import mindmaze.learning.QuizQuestion.ChoiceQuestion;
import mindmaze.learning.QuizQuestion.FillBlankQuestion;
import mindmaze.progress.ExperienceManager.XpReward;

/**
 * JAVA KINGDOM - Level 1: "The Awakening of Java".
 * Five quests (lesson + checkpoint + quiz + coding challenge each) and the boss "The Syntax Guardian".
 */
final class JavaLevel1Content {

    private static final String CLASS_RULE = "class\\s+\\w+\\s*\\{";
    private static final String MAIN_RULE = "public\\s+static\\s+void\\s+main\\s*\\(\\s*String\\s*\\[\\s*\\]\\s*\\w+\\s*\\)";
    private static final String CLASS_HINT = "Start with: public class Main {";
    private static final String MAIN_HINT = "Inside the class write: public static void main(String[] args) {";

    private JavaLevel1Content() { }

    private static String lines(String... parts) { return String.join("\n", parts); }

    static void register() {
        ContentLibrary.putQuest(TrackType.JAVA, 0, firstSpell());
        ContentLibrary.putQuest(TrackType.JAVA, 1, magicSyntax());
        ContentLibrary.putQuest(TrackType.JAVA, 2, speakingSpell());
        ContentLibrary.putQuest(TrackType.JAVA, 3, commentScroll());
        ContentLibrary.putQuest(TrackType.JAVA, 4, firstTrial());
        ContentLibrary.putBoss(syntaxGuardian());
    }

    // ------------------------------------------------------------------ Quest 1

    private static QuestContent firstSpell() {
        Lesson lesson = new Lesson("The First Spell",
            new LessonPage("What is programming?",
                "A program is a list of instructions that a computer follows, one step at a time. Computers cannot guess what you mean, "
                + "so the instructions must be exact. Programming is the skill of writing those instructions in a language the computer understands."),
            new LessonPage("Meet Java",
                "Java is one of the world's most popular programming languages. It is used for Android apps, games like Minecraft, websites and bank systems. "
                + "Java follows the rule \"write once, run anywhere\": your code becomes bytecode, and the Java Virtual Machine (JVM) runs that bytecode on any computer."),
            new LessonPage("Your first Java program",
                "Here is a complete Java program. When it runs, it shows a message on the screen.",
                lines("public class HelloWorld {",
                      "    public static void main(String[] args) {",
                      "        System.out.println(\"Hello, Java!\");",
                      "    }",
                      "}")),
            new LessonPage("How the example works",
                "class HelloWorld - every Java program lives inside a class.\n"
                + "main - the place where the program starts running.\n"
                + "System.out.println - prints text and moves to a new line.\n"
                + "\"Hello, Java!\" - the text to show, inside double quotes.\n"
                + "The semicolon ; - ends the statement, like a full stop."),
            new LessonPage("Remember",
                "A program = exact instructions. Java code is compiled to bytecode and run by the JVM. "
                + "System.out.println(\"...\"); shows text. In the next quests you will learn every part of this program in detail."));

        Quiz checkpoint = new Quiz("Knowledge Checkpoint",
            ChoiceQuestion.multipleChoice("What is a program?", 0,
                "A program is a list of exact instructions that a computer follows.",
                "A list of instructions a computer follows", "A type of computer screen", "A kind of keyboard", "A website address"),
            ChoiceQuestion.trueFalse("Java code is turned into bytecode that the Java Virtual Machine (JVM) runs.", true,
                "Java is compiled to bytecode, and the JVM runs it on any computer."),
            ChoiceQuestion.multipleChoice("Which statement prints text on the screen in Java?", 0,
                "System.out.println(\"...\"); is the Java way to print a line of text.",
                "System.out.println(\"Hi\");", "print \"Hi\"", "echo(\"Hi\")", "console.write Hi"),
            new FillBlankQuestion("Complete the code to print a line of text:\nSystem.out.____(\"Hello, Java!\");",
                "println prints the text and then moves to a new line.", "println"));

        Quiz quiz = new Quiz("Quest Quiz",
            ChoiceQuestion.multipleChoice("What does JVM stand for?", 0,
                "The Java Virtual Machine runs Java bytecode.",
                "Java Virtual Machine", "Java Visual Maker", "Just Very Mighty", "Java Video Monitor"),
            ChoiceQuestion.trueFalse("Java and JavaScript are the same language.", false,
                "They are different languages with similar names."),
            ChoiceQuestion.identifyError("What is wrong with this line?\nSystem.out.println(\"Hello\")", 0,
                "Java statements end with a semicolon ;",
                "It is missing the semicolon ;", "println must be written Println", "The quotes are not needed", "Nothing is wrong"),
            new ArrangeQuestion("Put the lines in the right order to build the program.",
                "A class comes first, then main inside it, then the statement. The braces close in reverse order.",
                "public class Hero {", "    public static void main(String[] args) {", "        System.out.println(\"Ready!\");", "    }", "}"),
            ChoiceQuestion.multipleChoice("Which of these can be built with Java?", 0,
                "Java is used for Android apps, games, websites and much more.",
                "Android apps and games", "Only text documents", "Only web page colors", "Nothing - it is only for learning"));

        CodingChallenge challenge = new CodingChallenge(Language.JAVA, "Say Hello",
            "Write your very first Java program.",
            "Inside main, print the text Hello, Java! using System.out.println.",
            lines("public class Main {", "    public static void main(String[] args) {", "        // Write your spell here", "", "    }", "}"),
            lines("public class Main {", "    public static void main(String[] args) {", "        System.out.println(\"Welcome to Java!\");", "    }", "}"),
            "Hello, Java!", XpReward.CODING_EASY,
            CodingChallenge.hints("Inside main, write one println statement.",
                "The text goes inside double quotes: System.out.println(\"...\");",
                "Do not forget the semicolon ; at the end of the line."),
            Arrays.asList(
                Rule.code(Category.SYNTAX, "Has a class", CLASS_RULE, CLASS_HINT),
                Rule.code(Category.SYNTAX, "Has the main method", MAIN_RULE, MAIN_HINT),
                Rule.code(Category.CONCEPT, "Uses System.out.println", "System\\.out\\.println\\s*\\(", "Use System.out.println(...) to print a line."),
                Rule.outputExact("Prints: Hello, Java!", "Hello, Java!", "The text must be exactly: Hello, Java!"),
                Rule.code(Category.COMPLETENESS, "Text in quotes and a semicolon", "println\\s*\\(\\s*\"[^\"]*\"\\s*\\)\\s*;", "Write println(\"text\"); with quotes and a semicolon.")),
            lines("public class Main {", "    public static void main(String[] args) {", "        System.out.println(\"Hello, Java!\");", "    }", "}"));
        return new QuestContent(lesson, checkpoint, quiz, challenge);
    }

    // ------------------------------------------------------------------ Quest 2

    private static QuestContent magicSyntax() {
        Lesson lesson = new Lesson("The Magic Syntax",
            new LessonPage("The shape of a program",
                "Every Java program has the same basic shape: a class, and inside it a main method. Curly braces { } mark where each part begins and ends.",
                lines("public class Welcome {", "    public static void main(String[] args) {", "        // your statements go here", "    }", "}")),
            new LessonPage("The class",
                "The class is a container for your code. Its name starts with a capital letter and matches the file name: Welcome lives in Welcome.java. "
                + "Java is case-sensitive: Welcome and welcome are two different names."),
            new LessonPage("The main method",
                "main is where Java starts running. Its first line must look exactly like this, word for word:\n"
                + "public - anyone may run it.\nstatic - it runs without creating an object.\nvoid - it gives nothing back.\nString[] args - extra input from the command line.",
                "public static void main(String[] args)"),
            new LessonPage("Braces and statements",
                "Statements inside main run from top to bottom, and each one ends with a semicolon ;. "
                + "Every opening brace { needs a closing brace }. If one is missing, the program will not compile.",
                lines("public class Spell {", "    public static void main(String[] args) {", "        System.out.println(\"Step 1\");", "        System.out.println(\"Step 2\");", "    }", "}")));

        Quiz checkpoint = new Quiz("Knowledge Checkpoint",
            ChoiceQuestion.multipleChoice("Which method does Java run first?", 0,
                "Java always starts a program at the main method.", "main", "start", "begin", "first"),
            ChoiceQuestion.trueFalse("Java is case-sensitive, so Main and main are different names.", true,
                "Capital letters matter in Java."),
            new FillBlankQuestion("Complete the main method line:\npublic ____ void main(String[] args)",
                "The word static is part of the main method line.", "static"),
            ChoiceQuestion.multipleChoice("What do the curly braces { } do?", 0,
                "Braces group code into a block, like the body of a class or method.",
                "They group code into a block", "They print text", "They end a statement", "They write a comment"));

        Quiz quiz = new Quiz("Quest Quiz",
            ChoiceQuestion.identifyError(lines("What is wrong with this program?", "public class Hi {", "    public static void main(String[] args) {",
                    "        System.out.println(\"Hi\");", "    }"), 0,
                "The class opened with { but was never closed. Every { needs a }.",
                "The last closing brace } is missing", "main should be written Main", "println needs two semicolons", "Nothing is wrong"),
            ChoiceQuestion.trueFalse("A Java program can start from a method named start instead of main.", false,
                "Java looks for main to start the program."),
            new FillBlankQuestion("A class named Welcome is saved in a file named Welcome.____",
                "Java source files end with .java", "java"),
            new ArrangeQuestion("Put the lines in the right order.",
                "The class opens first, main goes inside it, and the braces close in reverse order.",
                "public class Magic {", "    public static void main(String[] args) {", "        System.out.println(\"Abracadabra\");", "    }", "}"),
            ChoiceQuestion.multipleChoice("What does the word void mean in the main method?", 0,
                "void means the method does not give back any value.",
                "main returns no value", "main is very large", "main is hidden", "main is empty"));

        CodingChallenge challenge = new CodingChallenge(Language.JAVA, "Build the Structure",
            "Build a complete program from nothing.",
            "Write a class named Welcome with a main method that prints: The magic begins!",
            lines("// Build a class named Welcome.", "// Inside it, write the main method.", "// Print: The magic begins!"),
            lines("public class Spell {", "    public static void main(String[] args) {", "        System.out.println(\"Abracadabra\");", "    }", "}"),
            "The magic begins!", XpReward.CODING_EASY,
            CodingChallenge.hints("Start with: public class Welcome {",
                "Inside the class: public static void main(String[] args) {",
                "Inside main: System.out.println(\"The magic begins!\");  then close both braces."),
            Arrays.asList(
                Rule.code(Category.SYNTAX, "Class named Welcome", "class\\s+Welcome\\b\\s*\\{", "Name the class exactly Welcome."),
                Rule.code(Category.SYNTAX, "Has the main method", MAIN_RULE, MAIN_HINT),
                Rule.code(Category.CONCEPT, "Uses System.out.println", "System\\.out\\.println\\s*\\(", "Use System.out.println(...)."),
                Rule.outputExact("Prints: The magic begins!", "The magic begins!", "The text must be exactly: The magic begins!"),
                Rule.code(Category.COMPLETENESS, "main is inside the class", "class\\s+Welcome[^\\{]*\\{[\\s\\S]*main[\\s\\S]*\\}", "main must be written inside the class braces."),
                Rule.code(Category.COMPLETENESS, "Statement ends with ;", "println\\s*\\([^;]*\\)\\s*;", "End the statement with a semicolon ;")),
            lines("public class Welcome {", "    public static void main(String[] args) {", "        System.out.println(\"The magic begins!\");", "    }", "}"));
        return new QuestContent(lesson, checkpoint, quiz, challenge);
    }

    // ------------------------------------------------------------------ Quest 3

    private static QuestContent speakingSpell() {
        Lesson lesson = new Lesson("The Speaking Spell",
            new LessonPage("print and println",
                "System.out.println() prints text and then moves to the next line. System.out.print() prints text and stays on the same line.",
                lines("System.out.println(\"Hello\");", "System.out.println(\"World\");", "System.out.print(\"Hello \");", "System.out.print(\"World\");")),
            new LessonPage("What it shows",
                "The first two lines print Hello and World on two separate lines. The last two lines print Hello World on ONE line, "
                + "because print does not move to a new line."),
            new LessonPage("Text, numbers and joining",
                "Text goes inside double quotes. Numbers do not. Use + to join pieces together.",
                lines("System.out.println(\"Level: \" + 5);", "System.out.println(2 + 3);")),
            new LessonPage("What it shows",
                "The first line prints Level: 5 (text joined with a number). The second line adds two numbers and prints 5."),
            new LessonPage("Special characters",
                "Inside a text, \\n starts a new line and \\\" prints a double quote.",
                lines("System.out.println(\"Line 1\\nLine 2\");", "System.out.println(\"She said \\\"Hi\\\"\");")));

        Quiz checkpoint = new Quiz("Knowledge Checkpoint",
            ChoiceQuestion.multipleChoice("Which statement prints text and then moves to a new line?", 0,
                "println = print + new line.", "System.out.println()", "System.out.print()", "System.out.line()", "System.out.write()"),
            ChoiceQuestion.trueFalse("System.out.print() moves to a new line after printing.", false,
                "print stays on the same line. Only println moves to a new line."),
            new FillBlankQuestion("Fill in the join operator:\nSystem.out.println(\"Score: \" ___ 10);",
                "The + operator joins text and values together.", "+"),
            ChoiceQuestion.multipleChoice("What does \\n do inside a text?", 0,
                "\\n is an escape sequence for a new line.", "Starts a new line", "Prints the letter n", "Ends the program", "Makes the text bigger"));

        Quiz quiz = new Quiz("Quest Quiz",
            ChoiceQuestion.identifyError("What is wrong with this line?\nSystem.out.println(Hello World);", 0,
                "Text must be written inside double quotes.",
                "The text is missing double quotes", "println must be print", "A semicolon is not allowed", "Nothing is wrong"),
            ChoiceQuestion.trueFalse("System.out.println(2 + 3); prints 5.", true,
                "With two numbers, + adds them, so the output is 5."),
            ChoiceQuestion.multipleChoice(lines("What is printed by this code?", "System.out.print(\"A\");", "System.out.print(\"B\");"), 0,
                "print does not move to a new line, so the letters stay together: AB.",
                "AB", "A and B on separate lines", "A B", "Nothing"),
            new ArrangeQuestion("Put the countdown in the right order.",
                "A countdown prints 3, then 2, then 1, then Go!",
                "System.out.println(\"3\");", "System.out.println(\"2\");", "System.out.println(\"1\");", "System.out.println(\"Go!\");"),
            new FillBlankQuestion("Which two characters inside a text start a new line? (type them)", "Backslash followed by n.", "\\n"));

        CodingChallenge challenge = new CodingChallenge(Language.JAVA, "The Herald",
            "Make the game herald announce three lines.",
            "Print exactly three lines. The last line must use System.out.print for the word \"Level: \" and then println for the number 1.",
            lines("public class Main {", "    public static void main(String[] args) {", "        // Print the three lines here", "", "    }", "}"),
            lines("public class Main {", "    public static void main(String[] args) {", "        System.out.print(\"Hi \");", "        System.out.println(\"there\");", "    }", "}"),
            lines("Welcome, hero!", "Your quest begins now.", "Level: 1"), XpReward.CODING_EASY,
            CodingChallenge.hints("Use println for the first two lines.",
                "For the last line: System.out.print(\"Level: \"); then System.out.println(1);",
                "print keeps the cursor on the same line, so the number appears right after Level: ."),
            Arrays.asList(
                Rule.code(Category.SYNTAX, "Has a class", CLASS_RULE, CLASS_HINT),
                Rule.code(Category.SYNTAX, "Has the main method", MAIN_RULE, MAIN_HINT),
                Rule.code(Category.CONCEPT, "Uses println", "System\\.out\\.println\\s*\\(", "Use System.out.println(...) for full lines."),
                Rule.code(Category.CONCEPT, "Uses print (no new line)", "System\\.out\\.print\\s*\\(", "Use System.out.print(...) for \"Level: \"."),
                Rule.outputExact("Prints the 3 lines", "Welcome, hero!\nYour quest begins now.\nLevel: 1", "Check the text and the line breaks of all three lines."),
                Rule.code(Category.COMPLETENESS, "At least 3 print statements", "(System\\.out\\.print(ln)?\\s*\\([^;]*;[\\s\\S]*?){3}", "You need three or more print statements.")),
            lines("public class Main {", "    public static void main(String[] args) {", "        System.out.println(\"Welcome, hero!\");",
                  "        System.out.println(\"Your quest begins now.\");", "        System.out.print(\"Level: \");", "        System.out.println(1);", "    }", "}"));
        return new QuestContent(lesson, checkpoint, quiz, challenge);
    }

    // ------------------------------------------------------------------ Quest 4

    private static QuestContent commentScroll() {
        Lesson lesson = new Lesson("The Comment Scroll",
            new LessonPage("Why comments?",
                "A comment is a note written for humans. Java completely ignores comments, so they never change what a program does. "
                + "Good comments explain WHY the code exists."),
            new LessonPage("Single-line comments",
                "Start with // . Everything after it on that line is ignored.",
                lines("// Show the hero's name", "System.out.println(\"Aria\"); // prints Aria")),
            new LessonPage("Multi-line comments",
                "Start with /* and end with */ . Everything between them is ignored, even across many lines.",
                lines("/* This program", "   greets the player */", "System.out.println(\"Hi!\");")),
            new LessonPage("Switching code off",
                "Programmers also \"comment out\" a line to disable it without deleting it. The code below prints One and Three only.",
                lines("System.out.println(\"One\");", "// System.out.println(\"Two\");", "System.out.println(\"Three\");")));

        Quiz checkpoint = new Quiz("Knowledge Checkpoint",
            ChoiceQuestion.multipleChoice("Which symbol starts a single-line comment?", 0,
                "Two slashes // start a single-line comment in Java.", "//", "##", "<!--", "**"),
            ChoiceQuestion.trueFalse("Java runs the code that is inside a comment.", false,
                "Comments are ignored by Java."),
            new FillBlankQuestion("A multi-line comment starts with /* and ends with ____", "A multi-line comment ends with */", "*/"),
            ChoiceQuestion.multipleChoice(lines("What does this print?", "System.out.println(\"A\");", "// System.out.println(\"B\");", "System.out.println(\"C\");"), 0,
                "The middle line is a comment, so only A and C are printed.",
                "A and C on separate lines", "A, B and C", "Only C", "Nothing"));

        Quiz quiz = new Quiz("Quest Quiz",
            ChoiceQuestion.identifyError(lines("What is wrong?", "/* This is a comment", "System.out.println(\"Hi\");"), 0,
                "A multi-line comment must be closed with */ - otherwise it swallows the code below.",
                "The comment is never closed with */", "Comments must start with ##", "println cannot be used here", "Nothing is wrong"),
            ChoiceQuestion.trueFalse("Comments make the program run slower.", false,
                "The compiler ignores comments, so they do not affect the program."),
            ChoiceQuestion.multipleChoice("Why do programmers write comments?", 0,
                "Comments help people understand the code.",
                "To explain code to people", "To make the computer faster", "To print messages", "To create variables"),
            new ArrangeQuestion("Put the lines in the right order.",
                "The comment sits at the top, then the class, main and the statement with its own comment.",
                "/* Greeting program */", "public class Hi {", "    public static void main(String[] args) {",
                "        System.out.println(\"Hi!\"); // say hi", "    }", "}"),
            new FillBlankQuestion("Disable the line below by adding two characters at the start:\n____ System.out.println(\"Oops\");", "// disables the whole line.", "//"));

        CodingChallenge challenge = new CodingChallenge(Language.JAVA, "Comments Are Magic",
            "Use all kinds of comments and disable a line.",
            "Add one // comment and one /* */ comment. Then comment out the second println so it does not print.",
            lines("public class Main {", "    public static void main(String[] args) {", "        System.out.println(\"Comments are magic\");",
                  "        System.out.println(\"This line must NOT print\");", "    }", "}"),
            lines("// A tiny program", "public class Main {", "    public static void main(String[] args) {", "        System.out.println(\"Hi\");", "    }", "}"),
            "Comments are magic", XpReward.CODING_EASY,
            CodingChallenge.hints("A single-line comment starts with //",
                "A multi-line comment looks like: /* text */",
                "Put // in front of the second println to switch it off."),
            Arrays.asList(
                Rule.code(Category.SYNTAX, "Has a class", CLASS_RULE, CLASS_HINT),
                Rule.code(Category.SYNTAX, "Has the main method", MAIN_RULE, MAIN_HINT),
                Rule.raw(Category.CONCEPT, "Has a // comment", "//.*\\S", "Add a single-line comment that starts with //"),
                Rule.raw(Category.CONCEPT, "Has a /* */ comment", "/\\*[\\s\\S]*?\\*/", "Add a multi-line comment: /* ... */"),
                Rule.forbid(Category.CONCEPT, "Second println is switched off", "This line must NOT print", "Comment out the second println with //"),
                Rule.outputExact("Prints: Comments are magic", "Comments are magic", "The first line must still print."),
                Rule.outputRegex("Second line does not print", "^(?!.*must NOT print)", "The second line must not appear in the output."),
                Rule.code(Category.COMPLETENESS, "First println is kept", "println\\s*\\(\\s*\"Comments are magic\"\\s*\\)\\s*;", "Keep the first println statement active.")),
            lines("/* Comment practice */", "public class Main {", "    public static void main(String[] args) {",
                  "        System.out.println(\"Comments are magic\"); // keep this one", "        // System.out.println(\"This line must NOT print\");", "    }", "}"));
        return new QuestContent(lesson, checkpoint, quiz, challenge);
    }

    // ------------------------------------------------------------------ Quest 5

    private static QuestContent firstTrial() {
        Lesson lesson = new Lesson("The First Trial",
            new LessonPage("From code to program",
                "Your Java file (Hello.java) is plain text. To run it: 1) write the code, 2) compile it - the compiler checks your code and creates Hello.class, "
                + "3) run it with the java command.",
                lines("javac Hello.java", "java Hello")),
            new LessonPage("Kinds of mistakes (bugs)",
                "Syntax error: you broke a rule of the language (a missing ; or bracket). The compiler finds these.\n"
                + "Runtime error: the program crashes while it is running.\n"
                + "Logic error: the program runs, but gives the wrong result."),
            new LessonPage("Reading an error message",
                "The message tells you the file, the line number (3) and the problem. Look at that line - or the line just above it.",
                lines("Main.java:3: error: ';' expected", "        System.out.println(\"Hi\")", "                               ^")),
            new LessonPage("Debugging steps",
                "1) Read the error message.  2) Go to the line number.  3) Check spelling, capital letters, quotes, brackets and semicolons.  "
                + "4) Fix ONE problem, then compile again.\nFinding and fixing bugs is a normal part of programming - every programmer does it!"));

        Quiz checkpoint = new Quiz("Knowledge Checkpoint",
            ChoiceQuestion.multipleChoice("Which command compiles Hello.java?", 0,
                "javac is the Java compiler.", "javac Hello.java", "compile Hello", "run Hello.java", "start Hello.class"),
            ChoiceQuestion.trueFalse("A syntax error is found when the code is compiled.", true,
                "The compiler checks the syntax and reports errors before the program runs."),
            new FillBlankQuestion("The compiler creates a file that ends with .____", "Hello.java is compiled into Hello.class.", "class"),
            ChoiceQuestion.multipleChoice("A program runs but prints the wrong answer. What kind of mistake is it?", 0,
                "When the program runs but the result is wrong, it is a logic error.",
                "A logic error", "A syntax error", "A compile error", "A missing file"));

        Quiz quiz = new Quiz("Quest Quiz",
            ChoiceQuestion.identifyError("What is wrong with this line?\nsystem.out.println(\"Hi\");", 0,
                "Java is case-sensitive: it must be System with a capital S.",
                "System must start with a capital S", "println must be uppercase", "The quotes are wrong", "Nothing is wrong"),
            ChoiceQuestion.identifyError("What is wrong with this line?\nSystem.out.println(\"Hi);", 0,
                "The text was opened with a quote but never closed.",
                "The closing quote \" is missing", "A comma is missing", "println is spelled wrong", "Nothing is wrong"),
            ChoiceQuestion.multipleChoice("The compiler says: ';' expected. What should you do?", 0,
                "Add the missing semicolon at the end of the line shown (or the line above).",
                "Add a semicolon at the end of that line", "Delete the whole program", "Rename the class", "Restart the computer"),
            ChoiceQuestion.trueFalse("When the compiler shows errors, you should ignore them and run the program anyway.", false,
                "A program with compile errors cannot run. Read the messages and fix them."),
            new ArrangeQuestion("Put the debugging steps in order.",
                "Read first, find the line, check the details, then fix one problem and try again.",
                "Read the error message", "Go to the line number", "Check spelling, brackets and semicolons", "Fix one problem and compile again"));

        CodingChallenge challenge = new CodingChallenge(Language.JAVA, "The Bug Hunt",
            "This program has two bugs. Find and fix them.",
            "Fix the bugs so the program prints: Debugging complete!",
            lines("public class Main {", "    public static void main(String[] args) {", "        system.out.println(\"Debugging complete!\")", "    }", "}"),
            lines("public class Main {", "    public static void main(String[] args) {", "        System.out.println(\"Bug fixed!\");", "    }", "}"),
            "Debugging complete!", XpReward.CODING_EASY,
            CodingChallenge.hints("Read each line slowly. Java is case-sensitive.",
                "Bug 1: System must start with a capital S.",
                "Bug 2: the println statement is missing its semicolon ;"),
            Arrays.asList(
                Rule.forbid(Category.SYNTAX, "System has a capital S", "\\bsystem\\.out", "Write System with a capital S."),
                Rule.code(Category.SYNTAX, "Statement ends with ;", "println\\s*\\(\\s*\"Debugging complete!\"\\s*\\)\\s*;", "Add the missing semicolon ; at the end."),
                Rule.code(Category.CONCEPT, "Has the main method", MAIN_RULE, MAIN_HINT),
                Rule.code(Category.CONCEPT, "Uses System.out.println", "\\bSystem\\.out\\.println\\s*\\(", "Use System.out.println(...)."),
                Rule.outputExact("Prints: Debugging complete!", "Debugging complete!", "The program should print: Debugging complete!"),
                Rule.code(Category.COMPLETENESS, "Class is intact", CLASS_RULE, CLASS_HINT)),
            lines("public class Main {", "    public static void main(String[] args) {", "        System.out.println(\"Debugging complete!\");", "    }", "}"));
        return new QuestContent(lesson, checkpoint, quiz, challenge);
    }

    // ------------------------------------------------------------------ Boss

    private static BossBattle syntaxGuardian() {
        List<String> intro = Arrays.asList(
            "HALT, traveler! I am The Syntax Guardian. No sloppy code passes my gate!",
            "Show me you can build a complete Java program: display the hero's name, character level, class, and a welcome message.",
            "Remember your training: a class, the main method, println, semicolons... and a comment or two!");
        CodingChallenge challenge = new CodingChallenge(Language.JAVA, "Hero Card",
            "Write a complete Java program that displays the player's name, character level, class, and a welcome message.",
            "Create a class with a main method. Print four lines: Name, Level, Class and a Welcome message. Add at least one comment.",
            "// Display the hero's name, level, class and a welcome message.\n",
            lines("public class Main {", "    public static void main(String[] args) {", "        System.out.println(\"Name: Aria\");", "    }", "}"),
            lines("Name: Aria", "Level: 1", "Class: Mage", "Welcome to the Java Kingdom!"), XpReward.CODING_EASY,
            CodingChallenge.hints("Start with the class and the main method.",
                "Use four println statements - one for each line.",
                "You can join text and a number with +, like: \"Level: \" + 1",
                "Add a comment with // to describe what the program does."),
            Arrays.asList(
                Rule.code(Category.SYNTAX, "Has a class", CLASS_RULE, CLASS_HINT),
                Rule.code(Category.SYNTAX, "Has the main method", MAIN_RULE, MAIN_HINT),
                Rule.forbid(Category.SYNTAX, "Correct capital letters", "\\bsystem\\.out", "Write System with a capital S."),
                Rule.code(Category.CONCEPT, "Uses println", "System\\.out\\.println\\s*\\(", "Use System.out.println(...)."),
                Rule.code(Category.CONCEPT, "Four or more print statements", "(System\\.out\\.print(ln)?\\s*\\([^;]*;[\\s\\S]*?){4}", "Print at least four lines."),
                Rule.raw(Category.CONCEPT, "Uses a comment", "//|/\\*", "Add a comment with // or /* */"),
                Rule.outputContains("Shows the Name", "Name", "Print a line that starts with Name:"),
                Rule.outputContains("Shows the Level", "Level", "Print a line that starts with Level:"),
                Rule.outputContains("Shows the Class", "Class", "Print a line that starts with Class:"),
                Rule.outputContains("Shows a Welcome message", "Welcome", "Print a welcome message."),
                Rule.outputRegex("The name has a value", "Name\\s*:?\\s*\\S+", "Write a name after Name: (for example Name: Aria)."),
                Rule.outputRegex("The level is a number", "Level\\s*:?\\s*\\d", "Show the level as a number (for example Level: 1)."),
                Rule.outputRegex("At least 4 lines are printed", "([^\\n]*\\n){4}", "Each of the 4 items needs its own line (use println).")),
            lines("// Hero card", "public class Main {", "    public static void main(String[] args) {",
                  "        System.out.println(\"Name: Aria\");", "        System.out.println(\"Level: \" + 1);", "        System.out.println(\"Class: Mage\");",
                  "        System.out.println(\"Welcome to the Java Kingdom!\");", "    }", "}"));
        return new BossBattle(TrackType.JAVA, 1, BossType.SYNTAX_GUARDIAN, intro, challenge);
    }
}
