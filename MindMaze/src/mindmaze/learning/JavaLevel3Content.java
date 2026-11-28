package mindmaze.learning;

import static mindmaze.learning.ContentLibrary.ContentKit.*;
import java.util.Arrays;
import java.util.List;
import mindmaze.learning.BossBattle.BossType;
import mindmaze.learning.CodingChallenge.Category;
import mindmaze.learning.CodingChallenge.Language;
import mindmaze.learning.ContentLibrary.QuestContent;
import mindmaze.learning.Lesson.LessonPage;
import mindmaze.progress.ExperienceManager.XpReward;

/**
 * JAVA KINGDOM - Level 3: "The Forest of Decisions".
 * Quests 11-15 (if/else, else if and nesting, switch, for and while, do-while with break and continue) and the boss "The Logic Dragon".
 */
final class JavaLevel3Content {

    private JavaLevel3Content() { }

    static void register() {
        ContentLibrary.putQuest(TrackType.JAVA, 10, pathOfChoices());
        ContentLibrary.putQuest(TrackType.JAVA, 11, multipleGates());
        ContentLibrary.putQuest(TrackType.JAVA, 12, switchLabyrinth());
        ContentLibrary.putQuest(TrackType.JAVA, 13, endlessBridge());
        ContentLibrary.putQuest(TrackType.JAVA, 14, repeatingDungeon());
        ContentLibrary.putBoss(logicDragon());
    }

    // ------------------------------------------------------------------ Quest 11

    private static QuestContent pathOfChoices() {
        Lesson lesson = new Lesson("The Path of Choices",
            new LessonPage("Making decisions",
                "Until now every line of your program ran, one after another. An if statement lets the program CHOOSE: the code inside the curly braces runs only when the condition is true.",
                lines("int health = 80;", "if (health > 50) {", "    System.out.println(\"You feel strong!\");", "}")),
            new LessonPage("if and else",
                "Add else to say what happens when the condition is false. Exactly one of the two blocks runs - never both, never none.",
                lines("int health = 30;", "if (health > 50) {", "    System.out.println(\"Strong\");", "} else {", "    System.out.println(\"Weak\");", "}")),
            new LessonPage("The condition",
                "The condition goes inside round brackets and must be a boolean: a comparison like health > 50, a boolean variable, or a mix with && || !.",
                lines("boolean hasKey = true;", "int level = 4;", "if (hasKey && level >= 3) {", "    System.out.println(\"The door opens.\");", "}")),
            new LessonPage("Common mistakes",
                "1) Using = instead of ==. 2) Forgetting the round brackets around the condition. 3) Putting a semicolon right after the brackets: if (x > 3); means 'if x > 3 do nothing'. "
                + "4) Leaving out the curly braces - always use them, even for one line.",
                lines("if (x = 5) { }      // ERROR: use ==", "if x > 3 { }       // ERROR: brackets are missing", "if (x > 3); { }    // BUG: the block always runs")));

        Quiz checkpoint = checkpoint(
            mc("What does an if statement do?", "The code in its block runs only when the condition is true.",
                "Runs code only when a condition is true", "Repeats code forever", "Stores a value", "Prints text"),
            tf("The else block runs when the if condition is true.", false, "else runs when the condition is false."),
            fill("Complete the keyword:\n____ (health > 0) {", "A decision starts with if.", "if"),
            mc("Which condition is written correctly in Java?", "Conditions need round brackets and == for comparing.",
                "if (level == 5)", "if level == 5", "if (level = 5)", "if [level == 5]"));

        Quiz quiz = quiz(
            mc(lines("What does this code print?", "int hp = 0;", "if (hp > 0) {", "    System.out.println(\"Alive\");", "} else {", "    System.out.println(\"Defeated\");", "}"),
                "hp is 0, so hp > 0 is false and the else block runs.", "Defeated", "Alive", "Both lines", "Nothing"),
            err(lines("What is wrong with this code?", "if health > 50 {", "    System.out.println(\"Strong\");", "}"), "The condition must be inside round brackets.",
                "The condition needs round brackets ( )", "println is spelled wrong", "50 must be a String", "Nothing is wrong"),
            tf("In an if/else, exactly one of the two blocks runs.", true, "If the condition is true the if block runs, otherwise the else block runs."),
            fill("Complete the code:\nif (gold > 10) {\n    buy();\n} ____ {\n    wait();\n}", "else covers the false case.", "else"),
            arrange("Put the lines in the right order.", "Create the variable, then the if, its block, the else, its block.",
                "int health = 30;", "if (health > 50) {", "    System.out.println(\"Strong\");", "} else {", "    System.out.println(\"Weak\");", "}"));

        CodingChallenge challenge = new CodingChallenge(Language.JAVA, "Health Check",
            "Make the program choose between two messages.",
            "Create int health = 30. If health is greater than 50, print Strong, otherwise print Weak. After the if/else, print Done.",
            mainProgram("// Create the health variable", "", "// Choose with if / else", ""),
            mainProgram("int gold = 5;", "if (gold > 10) {", "    System.out.println(\"Rich\");", "} else {", "    System.out.println(\"Poor\");", "}"),
            lines("Weak", "Done"), XpReward.CODING_EASY,
            CodingChallenge.hints("Start with: int health = 30;",
                "Write: if (health > 50) { ... } else { ... }",
                "Print Strong inside the if block and Weak inside the else block. Print Done after the closing brace."),
            basics(
                concept("Creates the health variable", "int\\s+\\w+\\s*=\\s*30\\s*;", "Write: int health = 30;"),
                concept("Uses if with a condition", "if\\s*\\(\\s*\\w+\\s*>\\s*50\\s*\\)", "Write: if (health > 50) {"),
                concept("Uses else", "\\}\\s*else\\s*\\{", "Add: } else {"),
                outputLine("Weak"), outputLine("Done"),
                outputRegex("Strong is NOT printed", "^(?![\\s\\S]*Strong)[\\s\\S]*Weak", "Only one block may run: Strong must not appear."),
                complete("Prints in both blocks and at the end", "(System\\.out\\.println\\s*\\([^;]*;[\\s\\S]*?){3}", "You need three println statements: Strong, Weak and Done.")),
            mainProgram("int health = 30;", "if (health > 50) {", "    System.out.println(\"Strong\");", "} else {", "    System.out.println(\"Weak\");", "}",
                "System.out.println(\"Done\");"));
        return new QuestContent(lesson, checkpoint, quiz, challenge);
    }

    // ------------------------------------------------------------------ Quest 12

    private static QuestContent multipleGates() {
        Lesson lesson = new Lesson("The Multiple Gates",
            new LessonPage("else if",
                "When there are more than two choices, chain them with else if. Java tests the conditions from top to bottom and runs the FIRST block whose condition is true. The final else is the catch-all.",
                lines("int score = 80;", "if (score >= 90) {", "    System.out.println(\"Gold\");", "} else if (score >= 70) {", "    System.out.println(\"Silver\");",
                      "} else {", "    System.out.println(\"Bronze\");", "}")),
            new LessonPage("Order matters",
                "Because the first true condition wins, put the most specific (hardest) condition first. If you test score >= 50 before score >= 90, a score of 95 would stop at the first test.",
                lines("int score = 95;", "if (score >= 50) {", "    System.out.println(\"Pass\");        // runs!", "} else if (score >= 90) {",
                      "    System.out.println(\"Excellent\");   // never reached", "}")),
            new LessonPage("Nested conditions",
                "An if can sit inside another if. The inner question is asked only when the outer one is true. This is called nesting.",
                lines("int level = 5;", "boolean hasKey = true;", "if (level >= 3) {", "    if (hasKey) {", "        System.out.println(\"Door opens\");", "    }", "}")),
            new LessonPage("Nesting or &&?",
                "Often a nested if can be written with &&: if (level >= 3 && hasKey). Use nesting when you want to do something in between, or a different action for each failure.",
                lines("if (level >= 3 && hasKey) {", "    System.out.println(\"Door opens\");", "}")));

        Quiz checkpoint = checkpoint(
            mc("In an if / else if / else chain, how many blocks run?", "Only the first block whose condition is true runs.", "One", "All of them", "Two", "None"),
            tf("Java keeps checking the other else if conditions even after one was true.", false, "Once a true condition is found, the rest of the chain is skipped."),
            fill("Complete the chain:\nif (a > 5) {\n} else ____ (a > 2) {\n}", "else if adds another condition.", "if"),
            mc("Which condition should come FIRST in a grade chain?", "Start with the hardest condition so it is not hidden by an easier one.",
                "score >= 90", "score >= 50", "score >= 0", "It does not matter"));

        Quiz quiz = quiz(
            mc(lines("What does this code print?", "int s = 60;", "if (s >= 90) { System.out.println(\"A\"); }", "else if (s >= 50) { System.out.println(\"B\"); }",
                    "else { System.out.println(\"C\"); }"), "60 is not >= 90 but it is >= 50, so B is printed.", "B", "A", "C", "A and B"),
            mc(lines("What does this code print?", "int s = 95;", "if (s >= 50) {", "    System.out.println(\"B\");", "} else if (s >= 90) {", "    System.out.println(\"A\");", "}"),
                "The first test (s >= 50) is already true, so the chain stops there.", "B", "A", "A and B", "Nothing"),
            tf("An if statement written inside another if statement is called a nested if.", true, "Nesting means one decision inside another."),
            err(lines("What is wrong with this line?", "elseif (score > 10) {"), "Java needs two words: else if.",
                "It must be written as two words: else if", "score cannot be compared", "The number 10 is too small", "Nothing is wrong"),
            arrange("Put the lines in the right order.", "The outer if comes first, the inner if sits inside it.",
                "if (level >= 3) {", "    if (hasKey) {", "        System.out.println(\"Open\");", "    }", "}"));

        CodingChallenge challenge = new CodingChallenge(Language.JAVA, "Rank Gate",
            "Rank the hero with a chain of conditions, then check a nested condition.",
            "Create int score = 85 and int lives = 3. Print Rank: S if score >= 90, else Rank: A if score >= 75, else Rank: B if score >= 50, otherwise Rank: C. "
            + "Then, if score >= 75, add a NESTED if: when lives > 0, print Quest unlocked.",
            mainProgram("// Create score and lives", "", "// Rank chain with else if", "", "// Nested if for the quest", ""),
            mainProgram("int age = 15;", "if (age >= 18) {", "    System.out.println(\"Adult\");", "} else if (age >= 13) {", "    System.out.println(\"Teen\");", "} else {", "    System.out.println(\"Child\");", "}"),
            lines("Rank: A", "Quest unlocked"), XpReward.CODING_MEDIUM,
            CodingChallenge.hints("Start with int score = 85; and int lives = 3;",
                "Chain: if (score >= 90) {...} else if (score >= 75) {...} else if (score >= 50) {...} else {...}",
                "Put the hardest condition first, so an 85 is not caught by an easier test.",
                "For the quest: if (score >= 75) { if (lives > 0) { ... } }"),
            basics(
                concept("Creates score and lives", "int\\s+\\w+\\s*=\\s*85\\s*;[\\s\\S]*int\\s+\\w+\\s*=\\s*3\\s*;", "Write: int score = 85; int lives = 3;"),
                concept("Uses two or more else if", "(else\\s+if[\\s\\S]*?){2}", "Chain at least two else if blocks."),
                concept("Has a final else", "\\}\\s*else\\s*\\{", "End the chain with: } else {"),
                concept("Has a nested if", "if\\s*\\([^)]*\\)\\s*\\{[^{}]*if\\s*\\(", "Put an if inside the block of another if."),
                outputLine("Rank: A"), outputLine("Quest unlocked"),
                outputRegex("Only one rank is printed", "^(?![\\s\\S]*Rank: [SBC])[\\s\\S]*Rank: A", "Only Rank: A may appear - the chain must stop at the first true condition."),
                complete("Compares with >= and >", ">=[\\s\\S]*>\\s*0", "Use >= for the scores and > 0 for the lives.")),
            mainProgram("int score = 85;", "int lives = 3;", "if (score >= 90) {", "    System.out.println(\"Rank: S\");", "} else if (score >= 75) {", "    System.out.println(\"Rank: A\");",
                "} else if (score >= 50) {", "    System.out.println(\"Rank: B\");", "} else {", "    System.out.println(\"Rank: C\");", "}",
                "if (score >= 75) {", "    if (lives > 0) {", "        System.out.println(\"Quest unlocked\");", "    }", "}"));
        return new QuestContent(lesson, checkpoint, quiz, challenge);
    }

    // ------------------------------------------------------------------ Quest 13

    private static QuestContent switchLabyrinth() {
        Lesson lesson = new Lesson("The Switch Labyrinth",
            new LessonPage("Many choices, one value",
                "When you compare ONE variable with many exact values, a switch is neater than a long else if chain. Java jumps to the case that matches the value.",
                lines("int door = 2;", "switch (door) {", "    case 1:", "        System.out.println(\"Fire door\");", "        break;", "    case 2:", "        System.out.println(\"Water door\");", "        break;", "}")),
            new LessonPage("break and fall-through",
                "break ends the switch. Without it, Java keeps running into the next case ('fall-through') - almost always a bug. Each case ends with a colon :.",
                lines("int d = 1;", "switch (d) {", "    case 1:", "        System.out.println(\"One\");   // no break!", "    case 2:", "        System.out.println(\"Two\");", "        break;", "}", "// prints One and Two")),
            new LessonPage("default",
                "default is the catch-all. It runs when no case matches, like the final else. It is usually written last.",
                lines("switch (door) {", "    case 1:", "        System.out.println(\"Fire\");", "        break;", "    default:", "        System.out.println(\"Unknown door\");", "}")),
            new LessonPage("What can you switch on?",
                "A switch works with int, char, String (and enum). It does not work with ranges like score > 50 - use if for that. Newer Java also has an arrow form that needs no break:",
                lines("String color = \"red\";", "switch (color) {", "    case \"red\":", "        System.out.println(\"Stop\");", "        break;", "    default:", "        System.out.println(\"Go\");", "}",
                      "", "// Arrow form (Java 14+):", "switch (door) {", "    case 1 -> System.out.println(\"Fire door\");", "    default -> System.out.println(\"Unknown door\");", "}")));

        Quiz checkpoint = checkpoint(
            mc("Which keyword stops Java from running into the next case?", "break leaves the switch.", "break", "stop", "exit", "end"),
            tf("The default case runs when no case matches.", true, "default is the catch-all of a switch."),
            fill("Complete the code:\n____ (door) {\n    case 1:\n        break;\n}", "A switch statement starts with switch.", "switch"),
            mc("Which of these can a switch use?", "switch works with int, char and String.", "A String", "A range like x > 5", "A decimal like 2.5", "Two variables at once"));

        Quiz quiz = quiz(
            mc(lines("What does this code print?", "int d = 2; switch (d) {", "    case 1: System.out.println(\"A\"); break;", "    case 2: System.out.println(\"B\");",
                    "    case 3: System.out.println(\"C\"); break;", "    default: System.out.println(\"D\");", "}"),
                "case 2 matches, and with no break it falls into case 3 before the break.", "B then C", "B only", "C only", "A, B and C"),
            err(lines("The player picks 1 but sees BOTH lines. What is missing?", "case 1:", "    System.out.println(\"One\");", "case 2:", "    System.out.println(\"Two\");"),
                "There is no break after case 1.", "A break after the first case", "A semicolon after case 1", "The word default", "Curly braces around println"),
            tf("A switch can compare a String with the cases.", true, "Strings are allowed in a switch."),
            fill("The case that runs when no other case matches is called ____ .", "It is the default case.", "default"),
            arrange("Put the lines in the right order.", "switch, then case, its statement, break, and the closing brace.",
                "int door = 2;", "switch (door) {", "    case 2:", "        System.out.println(\"Water door\");", "        break;", "}"));

        CodingChallenge challenge = new CodingChallenge(Language.JAVA, "Door Chooser",
            "Use a switch to open the right door.",
            "Create int door = 2. Use a switch: case 1 prints Fire door, case 2 prints Water door, case 3 prints Earth door, and default prints Unknown door. Use break so only one line is printed.",
            mainProgram("// Create the door number", "", "// Choose with a switch", ""),
            mainProgram("int day = 1;", "switch (day) {", "    case 1:", "        System.out.println(\"Monday\");", "        break;", "    default:", "        System.out.println(\"Other\");", "}"),
            "Water door", XpReward.CODING_EASY,
            CodingChallenge.hints("Start with: int door = 2;",
                "Write switch (door) { ... } with three case labels: case 1: case 2: case 3:",
                "End every case with break; and finish with default:"),
            basics(
                concept("Creates the door variable", "int\\s+\\w+\\s*=\\s*2\\s*;", "Write: int door = 2;"),
                concept("Uses a switch", "switch\\s*\\(\\s*\\w+\\s*\\)", "Write: switch (door) {"),
                concept("Has three cases", "(case\\s+[^:>]+?(:|->)[\\s\\S]*?){3}", "Add case 1:, case 2: and case 3:"),
                concept("Has a default", "default\\s*(:|->)", "Add: default:"),
                concept("Uses break (or the arrow form)", "break\\s*;|->", "End each case with break;"),
                outputLine("Water door"),
                outputRegex("Only one door is printed", "^(?![\\s\\S]*(Fire|Earth|Unknown) door)[\\s\\S]*Water door", "Only Water door may be printed - did you forget a break?"),
                complete("Prints in every case", "(System\\.out\\.println\\s*\\([^;]*;[\\s\\S]*?){4}", "Four println statements: one per case and one in default.")),
            mainProgram("int door = 2;", "switch (door) {", "    case 1:", "        System.out.println(\"Fire door\");", "        break;", "    case 2:", "        System.out.println(\"Water door\");",
                "        break;", "    case 3:", "        System.out.println(\"Earth door\");", "        break;", "    default:", "        System.out.println(\"Unknown door\");", "}"));
        return new QuestContent(lesson, checkpoint, quiz, challenge);
    }

    // ------------------------------------------------------------------ Quest 14

    private static QuestContent endlessBridge() {
        Lesson lesson = new Lesson("The Endless Bridge",
            new LessonPage("Why loops?",
                "A loop repeats code. Instead of writing the same line 100 times, you write it once and tell Java how many times to run it. Games are full of loops: every frame, every enemy, every item.",
                lines("// Without a loop:", "System.out.println(\"Step\");", "System.out.println(\"Step\");", "System.out.println(\"Step\");", "// ...there must be a better way!")),
            new LessonPage("The for loop",
                "A for loop has three parts in its brackets, separated by semicolons: where to start, when to keep going, and what to change after each round.",
                lines("for (int i = 1; i <= 5; i++) {", "    System.out.println(\"Step \" + i);", "}", "// start: i = 1   condition: i <= 5   change: i++")),
            new LessonPage("The while loop",
                "A while loop only has a condition. It checks it BEFORE every round and stops when it is false. You must change something inside the loop yourself.",
                lines("int n = 3;", "while (n > 0) {", "    System.out.println(n);", "    n--;", "}", "System.out.println(\"Liftoff!\");")),
            new LessonPage("Endless loops",
                "If the condition never becomes false, the loop never ends and the program freezes. Always make sure something inside the loop moves it toward the end.",
                lines("int n = 3;", "while (n > 0) {", "    System.out.println(n);   // n never changes: ENDLESS LOOP!", "}")),
            new LessonPage("for or while?",
                "Use for when you know how many rounds you need (count from 1 to 10). Use while when you repeat until something happens (until the hero's health is 0).",
                lines("for (int i = 0; i < 3; i++) { }   // exactly 3 rounds", "while (health > 0) { }           // until health runs out")));

        Quiz checkpoint = checkpoint(
            mc("How many times does this loop run?\nfor (int i = 0; i < 3; i++)", "i is 0, 1 and 2: three rounds.", "3 times", "4 times", "2 times", "Forever"),
            tf("A while loop checks its condition before each round.", true, "If the condition is false at the start, the body never runs."),
            fill("Complete the loop condition:\nfor (int i = 0; i ____ 5; i++)", "The loop continues while i < 5.", "<"),
            mc("What happens if a loop condition never becomes false?", "The loop never ends: an endless loop.", "An endless loop", "The loop runs once", "A syntax error", "The loop is skipped"));

        Quiz quiz = quiz(
            mc(lines("What does this code print?", "for (int i = 1; i <= 3; i++) {", "    System.out.println(i);", "}"), "i takes the values 1, 2 and 3, one per line.", "1, 2, 3 (one per line)", "0, 1, 2", "1, 2", "3"),
            err(lines("Why does this loop never end?", "int n = 3;", "while (n > 0) {", "    System.out.println(n);", "}"), "n never changes, so n > 0 is always true.",
                "n is never changed inside the loop", "println is spelled wrong", "while needs a semicolon", "n must be a double"),
            tf("i++ adds 1 to the variable i.", true, "i++ is a shortcut for i = i + 1."),
            fill("Complete the loop:\nint i = 0;\n____ (i < 3) {\n    i++;\n}", "A loop with only a condition is a while loop.", "while"),
            arrange("Put the lines in the right order.", "Create the counter, loop while it is positive, print it, then count down.",
                "int n = 3;", "while (n > 0) {", "    System.out.println(n);", "    n--;", "}"));

        CodingChallenge challenge = new CodingChallenge(Language.JAVA, "Countdown Bridge",
            "Use a for loop and a while loop.",
            "With a FOR loop, print Step 1, Step 2, Step 3, Step 4, Step 5 (one per line). Then, with a WHILE loop, count down 3, 2, 1 (one per line). Finally print Liftoff!",
            mainProgram("// for loop: Step 1 ... Step 5", "", "// while loop: 3, 2, 1", "", "// Liftoff!", ""),
            mainProgram("for (int i = 1; i <= 3; i++) {", "    System.out.println(\"Round \" + i);", "}"),
            lines("Step 1", "Step 2", "Step 3", "Step 4", "Step 5", "3", "2", "1", "Liftoff!"), XpReward.CODING_MEDIUM,
            CodingChallenge.hints("The for loop: for (int i = 1; i <= 5; i++) { ... }",
                "Print the text and the counter together: \"Step \" + i",
                "The while loop needs a variable: int n = 3; while (n > 0) { print n; n--; }",
                "After both loops, print Liftoff! once."),
            basics(
                concept("Uses a for loop", "for\\s*\\(\\s*int\\s+\\w+\\s*=\\s*1\\s*;", "Write: for (int i = 1; i <= 5; i++) {"),
                concept("Uses a while loop", "while\\s*\\(\\s*\\w+\\s*>\\s*0\\s*\\)", "Write: while (n > 0) {"),
                concept("Counts down inside the while loop", "\\w+\\s*--|\\w+\\s*-=\\s*1|\\w+\\s*=\\s*\\w+\\s*-\\s*1", "Use n--; inside the loop."),
                forbid(Category.CONCEPT, "Uses a loop instead of copy-paste", "(println\\s*\\(\\s*\"Step \\d\"\\s*\\)[\\s\\S]*?){2}", "Do not write the Step lines by hand - let the for loop do it."),
                outputLine("Step 5"), outputLine("Liftoff!"),
                outputRegex("The whole sequence is right", "Step 1\\nStep 2\\nStep 3\\nStep 4\\nStep 5\\n3\\n2\\n1\\nLiftoff!", "Expected: Step 1 to Step 5, then 3 2 1, then Liftoff!"),
                complete("Ends the counting variable correctly", "\\+\\+|\\+=\\s*1", "The for loop needs i++ to move forward.")),
            mainProgram("for (int i = 1; i <= 5; i++) {", "    System.out.println(\"Step \" + i);", "}", "int n = 3;", "while (n > 0) {", "    System.out.println(n);", "    n--;", "}",
                "System.out.println(\"Liftoff!\");"));
        return new QuestContent(lesson, checkpoint, quiz, challenge);
    }

    // ------------------------------------------------------------------ Quest 15

    private static QuestContent repeatingDungeon() {
        Lesson lesson = new Lesson("The Repeating Dungeon",
            new LessonPage("do-while",
                "A do-while loop checks its condition at the END of each round, so the body always runs at least once. Note the semicolon after the closing while (...).",
                lines("int tries = 0;", "do {", "    tries++;", "    System.out.println(\"Try \" + tries);", "} while (tries < 3);")),
            new LessonPage("break",
                "break leaves the loop immediately, even if the condition is still true. Use it when you found what you were looking for.",
                lines("for (int i = 1; i <= 10; i++) {", "    if (i == 4) {", "        break;", "    }", "    System.out.println(i);", "}", "// prints 1 2 3")),
            new LessonPage("continue",
                "continue skips the rest of the CURRENT round and jumps to the next one. The loop itself keeps going.",
                lines("for (int i = 1; i <= 5; i++) {", "    if (i == 3) {", "        continue;", "    }", "    System.out.println(i);", "}", "// prints 1 2 4 5")),
            new LessonPage("Choosing the right tool",
                "while: repeat while something is true. do-while: do it once first, then decide (a menu that always shows once). break: stop early. continue: skip one round. "
                + "Use the remainder operator to find multiples: i % 3 == 0 means i is a multiple of 3.",
                lines("if (i % 3 == 0) {", "    continue;   // skip multiples of 3", "}")));

        Quiz checkpoint = checkpoint(
            mc("What is special about a do-while loop?", "The condition is checked at the end, so the body runs at least once.", "Its body always runs at least once", "It never stops", "It cannot use break", "It has no condition"),
            tf("continue skips the rest of the current round and goes on with the next one.", true, "The loop does not stop; only that round is cut short."),
            mc("What does break do inside a loop?", "break ends the whole loop immediately.", "It leaves the loop", "It skips one round", "It restarts the loop", "It prints a line"),
            fill("Complete the loop:\ndo {\n    x++;\n} ____ (x < 5);", "A do-while ends with while (condition);", "while"));

        Quiz quiz = quiz(
            mc(lines("What does this code print?", "for (int i = 1; i <= 5; i++) {", "    if (i == 3) {", "        continue;", "    }", "    System.out.println(i);", "}"),
                "When i is 3 the round is skipped, so 3 is never printed.", "1, 2, 4, 5", "1, 2", "1, 2, 3, 4, 5", "3"),
            mc(lines("What does this code print?", "for (int i = 1; i <= 5; i++) {", "    if (i == 3) {", "        break;", "    }", "    System.out.println(i);", "}"),
                "At i = 3 the loop stops completely.", "1, 2", "1, 2, 4, 5", "3", "1, 2, 3"),
            tf("A do-while loop checks its condition at the end of each round.", true, "That is why it always runs at least once."),
            err(lines("What is wrong with this loop?", "do {", "    x++;", "} while (x < 3)"), "A do-while must end with a semicolon after the condition.",
                "A semicolon is missing after while (x < 3)", "do must be written Do", "x++ is not allowed", "Nothing is wrong"),
            arrange("Put the lines in the right order.", "The body is written first, the condition after it.",
                "int tries = 0;", "do {", "    tries++;", "} while (tries < 3);", "System.out.println(tries);"));

        CodingChallenge challenge = new CodingChallenge(Language.JAVA, "Dungeon Run",
            "Control a loop with continue and break, then try a do-while.",
            "Use a for loop from 1 to 10. Skip the multiples of 3 with continue, stop the loop completely when the number is 8 with break, and print every other number on its own line. "
            + "Then use a do-while loop that runs once and prints Dungeon cleared.",
            mainProgram("// for loop 1..10 with continue and break", "", "// do-while that prints Dungeon cleared once", ""),
            mainProgram("for (int i = 1; i <= 6; i++) {", "    if (i == 2) {", "        continue;", "    }", "    System.out.println(i);", "}"),
            lines("1", "2", "4", "5", "7", "Dungeon cleared"), XpReward.CODING_MEDIUM,
            CodingChallenge.hints("The loop: for (int i = 1; i <= 10; i++) { ... }",
                "Skip multiples of 3: if (i % 3 == 0) { continue; }",
                "Stop at 8: if (i == 8) { break; } - check the break BEFORE you print.",
                "The do-while: do { System.out.println(\"Dungeon cleared\"); } while (false);"),
            basics(
                concept("Uses a for loop to 10", "for\\s*\\(\\s*int\\s+\\w+\\s*=\\s*1\\s*;\\s*\\w+\\s*<=?\\s*\\d+", "Write: for (int i = 1; i <= 10; i++) {"),
                concept("Uses continue", "continue\\s*;", "Add: continue; inside an if for the multiples of 3."),
                concept("Uses break", "break\\s*;", "Add: break; inside an if for the number 8."),
                concept("Uses the remainder operator", "%\\s*3", "Use i % 3 == 0 to find multiples of 3."),
                concept("Uses do-while", "do\\s*\\{[\\s\\S]*\\}\\s*while\\s*\\([^)]*\\)\\s*;", "Write: do { ... } while (condition);"),
                outputRegex("The loop prints 1 2 4 5 7", "^1\\n2\\n4\\n5\\n7\\n", "Expected 1, 2, 4, 5, 7 - one per line, then the loop stops."),
                outputLine("Dungeon cleared"),
                complete("Prints inside the loop and the do-while", "(System\\.out\\.println\\s*\\([^;]*;[\\s\\S]*?){2}", "Two println statements: one in the for loop, one in the do-while.")),
            mainProgram("for (int i = 1; i <= 10; i++) {", "    if (i % 3 == 0) {", "        continue;", "    }", "    if (i == 8) {", "        break;", "    }", "    System.out.println(i);", "}",
                "do {", "    System.out.println(\"Dungeon cleared\");", "} while (false);"));
        return new QuestContent(lesson, checkpoint, quiz, challenge);
    }

    // ------------------------------------------------------------------ Boss

    private static BossBattle logicDragon() {
        List<String> intro = Arrays.asList(
            "ROOOAR! I am The Logic Dragon. My fire follows only one law: if you cannot decide, you burn!",
            "Show me a turn-based battle. The player chooses an attack, and the enemy loses health round after round until one side wins.",
            "You will need variables, a loop that keeps the fight going, and if / else or switch to pick the attack. Prove your logic!");
        CodingChallenge challenge = new CodingChallenge(Language.JAVA, "Turn-Based Battle",
            "Create a turn-based battle where the player chooses an attack and the enemy loses health until one side wins.",
            "Create playerHealth = 50 and enemyHealth = 40, and an int choice for the attack (1 = sword 15 damage, 2 = fire 25 damage, anything else = 5 damage; pretend the player chose 1). "
            + "Use a loop: each round the enemy loses health, print the round and the enemy's health, and if the enemy is still alive it hits back for 10. "
            + "When the loop ends, print who won.",
            lines("// Turn-based battle", "", "public class Main {", "    public static void main(String[] args) {", "", "    }", "}"),
            mainProgram("int enemyHealth = 20;", "while (enemyHealth > 0) {", "    enemyHealth -= 10;", "    System.out.println(\"Enemy health: \" + enemyHealth);", "}"),
            lines("Round 1: You hit for 15. Enemy health: 25", "The enemy hits back. Your health: 40", "Round 2: You hit for 15. Enemy health: 10", "The enemy hits back. Your health: 30",
                  "Round 3: You hit for 15. Enemy health: -5", "You win!"), XpReward.CODING_HARD,
            CodingChallenge.hints("Create int playerHealth = 50; int enemyHealth = 40; int choice = 1; and a round counter.",
                "Loop while both sides are alive: while (playerHealth > 0 && enemyHealth > 0) { ... }",
                "Pick the damage with a switch (choice) or with if / else if / else, then: enemyHealth -= damage;",
                "If (enemyHealth > 0) the enemy hits back: playerHealth -= 10; After the loop, print You win! or You lose... with an if / else."),
            basics(
                concept("Has health variables", "int\\s+\\w*[Pp]layer\\w*\\s*=\\s*\\d+\\s*;[\\s\\S]*int\\s+\\w*[Ee]nemy\\w*\\s*=\\s*\\d+\\s*;|int\\s+\\w*[Ee]nemy\\w*\\s*=\\s*\\d+\\s*;[\\s\\S]*int\\s+\\w*[Pp]layer\\w*\\s*=\\s*\\d+\\s*;",
                    "Create int playerHealth and int enemyHealth."),
                concept("Uses a loop for the rounds", "(while|for)\\s*\\(", "Use a while loop to keep the battle going."),
                concept("Chooses the attack with switch or else if", "switch\\s*\\(|else\\s+if", "Use a switch (or else if) to pick the damage of the attack."),
                concept("Uses if for the winner", "if\\s*\\(", "Use an if to decide who won."),
                concept("Reduces health", "\\w+\\s*-=\\s*\\w+|\\w+\\s*=\\s*\\w+\\s*-\\s*\\w+", "Use enemyHealth -= damage; to lower the health."),
                outputRegex("Shows the enemy's health", "[Ee]nemy[^\\n]*\\d", "Print the enemy's health every round."),
                outputRegex("Shows the player's health", "[Yy]our health[^\\n]*\\d|[Pp]layer[^\\n]*\\d", "Print the player's health when the enemy hits back."),
                outputRegex("Announces a winner", "(?i)(you win|victory|defeated|you lose|game over)", "Print who won at the end."),
                outputRegex("At least 4 lines are printed", "([^\\n]*\\n){4}", "A battle needs several rounds, each printing a line."),
                complete("Every statement ends with a semicolon", "System\\.out\\.println\\s*\\([^;]*\\)\\s*;", "End the println statements with ;")),
            mainProgram("int playerHealth = 50;", "int enemyHealth = 40;", "int choice = 1;", "int round = 1;", "while (playerHealth > 0 && enemyHealth > 0) {", "    int damage;",
                "    switch (choice) {", "        case 1:", "            damage = 15;", "            break;", "        case 2:", "            damage = 25;", "            break;",
                "        default:", "            damage = 5;", "    }", "    enemyHealth -= damage;",
                "    System.out.println(\"Round \" + round + \": You hit for \" + damage + \". Enemy health: \" + enemyHealth);", "    if (enemyHealth > 0) {",
                "        playerHealth -= 10;", "        System.out.println(\"The enemy hits back. Your health: \" + playerHealth);", "    }", "    round++;", "}",
                "if (playerHealth > 0) {", "    System.out.println(\"You win!\");", "} else {", "    System.out.println(\"You lose...\");", "}"));
        return new BossBattle(TrackType.JAVA, 3, BossType.LOGIC_DRAGON, intro, challenge);
    }
}
