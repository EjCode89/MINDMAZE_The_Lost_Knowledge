package mindmaze.learning;

import static mindmaze.learning.ContentLibrary.ContentKit.*;
import java.util.Arrays;
import java.util.List;
import mindmaze.learning.BossBattle.BossType;
import mindmaze.learning.CodingChallenge.Category;
import mindmaze.learning.CodingChallenge.Language;
import mindmaze.learning.CodingChallenge.Rule;
import mindmaze.learning.ContentLibrary.QuestContent;
import mindmaze.learning.Lesson.LessonPage;
import mindmaze.progress.ExperienceManager.XpReward;

/**
 * JAVA KINGDOM - Level 2: "The Variable Forest".
 * Quests 6-10 (variables, data types, arithmetic, comparison and logic, casting and Scanner) and the boss "The Data Golem".
 */
final class JavaLevel2Content {

    private JavaLevel2Content() { }

    static void register() {
        ContentLibrary.putQuest(TrackType.JAVA, 5, storageCrystal());
        ContentLibrary.putQuest(TrackType.JAVA, 6, elementalTypes());
        ContentLibrary.putQuest(TrackType.JAVA, 7, arithmeticCave());
        ContentLibrary.putQuest(TrackType.JAVA, 8, comparisonTemple());
        ContentLibrary.putQuest(TrackType.JAVA, 9, transformationShrine());
        ContentLibrary.putBoss(dataGolem());
    }

    // ------------------------------------------------------------------ Quest 6

    private static QuestContent storageCrystal() {
        Lesson lesson = new Lesson("The Storage Crystal",
            new LessonPage("What is a variable?",
                "A variable is a named box in the computer's memory. You put a value inside, give the box a name, and later you can read the value or change it. "
                + "Games use variables all the time: health, score, level, the hero's name.",
                lines("int level = 5;", "// 'level' is the name of the box,", "// 5 is the value stored inside it.")),
            new LessonPage("Declaring a variable",
                "To create a variable you write its type, its name, an equals sign and a value, then a semicolon. The type tells Java what kind of value the box can hold.",
                lines("String hero = \"Aria\";", "int health = 100;", "int level = 1;")),
            new LessonPage("Naming rules",
                "A name may contain letters, digits and _ but cannot start with a digit, cannot contain spaces and cannot be a Java keyword like class. "
                + "Names are case-sensitive: score and Score are different. By tradition Java uses camelCase: playerHealth, not player_health or x.",
                lines("int playerHealth = 80;   // good", "int 2score = 5;         // ERROR: starts with a digit", "int player health = 3; // ERROR: has a space")),
            new LessonPage("Changing and using a variable",
                "A variable can get a new value later - just write its name, =, and the new value (no type this time). To show a variable, use + to join it with text.",
                lines("int score = 0;", "score = 10;", "score = score + 5;", "System.out.println(\"Score: \" + score);   // Score: 15")),
            new LessonPage("Constants",
                "If a value must never change, add the word final. By tradition constant names use CAPITAL_LETTERS. Trying to change a final variable is a compile error.",
                lines("final int MAX_HEALTH = 100;", "MAX_HEALTH = 200;   // ERROR: cannot change a final variable")));

        Quiz checkpoint = checkpoint(
            mc("What is a variable?", "A variable is a named place in memory that stores a value.",
                "A named box that stores a value", "A kind of loop", "A comment in the code", "The name of the file"),
            tf("A variable name may start with a digit, like 2score.", false, "Names must start with a letter, _ or $, never with a digit."),
            fill("Complete the declaration of a whole number:\n____ level = 5;", "int is the type for whole numbers.", "int"),
            mc("Which is the best variable name for the hero's health?", "playerHealth is clear, has no spaces and follows camelCase.",
                "playerHealth", "player health", "1health", "class"));

        Quiz quiz = quiz(
            mc(lines("What does this code print?", "int x = 5;", "x = x + 2;", "System.out.println(x);"), "x starts at 5, then becomes 5 + 2 = 7.",
                "7", "5", "2", "x"),
            err(lines("What is wrong with this line?", "int 2score = 10;"), "A variable name cannot start with a digit.",
                "The name starts with a digit", "int must be written Int", "The value 10 is too big", "Nothing is wrong"),
            tf(lines("After this line, you may change MAX later:", "final int MAX = 10;"), false, "A final variable can never be changed after it is set."),
            fill("Complete the code so the value can never change:\n____ int MAX = 10;", "final makes a constant.", "final"),
            arrange("Put the lines in the right order.", "Create the variable, change it, then show it.",
                "int score = 0;", "score = score + 10;", "System.out.println(score);"));

        CodingChallenge challenge = new CodingChallenge(Language.JAVA, "Hero Stats",
            "Store the hero's information in variables and show it.",
            "Inside main, create String heroName = \"Aria\", int level = 3 and int health = 100. Then print three lines that use the VARIABLES: Hero: Aria, Level: 3 and Health: 100.",
            mainProgram("// Create your variables here", "", "// Print the three lines here", ""),
            mainProgram("String pet = \"Mimi\";", "int age = 2;", "System.out.println(\"Pet: \" + pet);", "System.out.println(\"Age: \" + age);"),
            lines("Hero: Aria", "Level: 3", "Health: 100"), XpReward.CODING_EASY,
            CodingChallenge.hints("Declare the String first: String heroName = \"Aria\";",
                "Declare two int variables: one for the level (3), one for the health (100).",
                "Join text and a variable with +, like: System.out.println(\"Level: \" + level);"),
            basics(
                concept("Creates the String variable", "String\\s+\\w+\\s*=\\s*\"Aria\"\\s*;", "Write: String heroName = \"Aria\";"),
                concept("Creates the level variable", "int\\s+\\w+\\s*=\\s*3\\s*;", "Write: int level = 3;"),
                concept("Creates the health variable", "int\\s+\\w+\\s*=\\s*100\\s*;", "Write: int health = 100;"),
                concept("Prints three lines using variables", "(println\\s*\\(\\s*\"[^\"]*\"\\s*\\+\\s*[a-zA-Z_]\\w*\\s*\\)[\\s\\S]*?){3}",
                    "Each line is text + a variable: println(\"Level: \" + level);"),
                outputLine("Hero: Aria"), outputLine("Level: 3"), outputLine("Health: 100"),
                complete("Ends every statement with a semicolon", "println\\s*\\([^;]*\\)\\s*;", "Do not forget the semicolon after println(...).")),
            mainProgram("String heroName = \"Aria\";", "int level = 3;", "int health = 100;", "System.out.println(\"Hero: \" + heroName);",
                "System.out.println(\"Level: \" + level);", "System.out.println(\"Health: \" + health);"));
        return new QuestContent(lesson, checkpoint, quiz, challenge);
    }

    // ------------------------------------------------------------------ Quest 7

    private static QuestContent elementalTypes() {
        Lesson lesson = new Lesson("The Elemental Types",
            new LessonPage("Five everyday types",
                "Every variable has a type. Five types cover most of what beginners need:\n"
                + "int - whole numbers (7, -3, 1000)\ndouble - decimal numbers (12.5, 3.14)\nchar - ONE character ('A', '?')\n"
                + "boolean - true or false\nString - text (\"Hello\")"),
            new LessonPage("One of each",
                "Here is a variable of each type. Notice the quotes: char uses single quotes, String uses double quotes.",
                lines("int level = 7;", "double gold = 12.5;", "char grade = 'A';", "boolean alive = true;", "String title = \"Knight\";")),
            new LessonPage("Quotes matter",
                "'A' is a char (one character). \"A\" is a String (text). They are not the same! "
                + "String starts with a capital S because it is a class, not a basic (primitive) type. true and false are written in lowercase, without quotes.",
                lines("char c = 'A';       // OK", "char d = \"A\";       // ERROR: double quotes make a String", "boolean b = \"true\"; // ERROR: that is text")),
            new LessonPage("Big and small numbers",
                "int holds numbers up to about 2 billion. For bigger whole numbers use long (write an L after the number). "
                + "For small numbers there are byte and short, and float is a smaller version of double. Beginners mostly use int and double.",
                lines("long stars = 9000000000L;", "float speed = 2.5f;")),
            new LessonPage("The value must match the type",
                "A variable only accepts values of its own type. Putting a decimal into an int, or text into a number, is a compile error.",
                lines("int coins = 3.5;      // ERROR: 3.5 is a double", "double price = 3;     // OK: 3 becomes 3.0", "String name = Aria;  // ERROR: text needs quotes")));

        Quiz checkpoint = checkpoint(
            mc("Which type should store the number 12.5?", "Numbers with decimals use double.", "double", "int", "char", "boolean"),
            tf("A char value is written with double quotes, like \"A\".", false, "char uses single quotes: 'A'. Double quotes make a String."),
            mc("Which values can a boolean hold?", "A boolean is either true or false.", "true and false", "Any number", "Any text", "Only 0 and 1"),
            fill("Complete the declaration of a piece of text:\n____ name = \"Aria\";", "Text uses the String type, with a capital S.", "String"));

        Quiz quiz = quiz(
            err(lines("What is wrong with this line?", "char grade = \"A\";"), "A char needs single quotes: 'A'.",
                "A char needs single quotes, not double", "char must be written Char", "The letter A is not allowed", "Nothing is wrong"),
            mc("Which type is best for the number of coins: 250?", "Whole numbers use int.", "int", "double", "String", "boolean"),
            mc("Which line is written correctly?", "A boolean is written true or false, without quotes.",
                "boolean done = true;", "boolean done = \"true\";", "Boolean done = yes;", "bool done = true;"),
            fill("Complete the code:\n____ price = 9.99;", "Decimal numbers use double.", "double"),
            arrange("Put the lines in the right order.", "Declare the variables first, then print them.",
                "String name = \"Bran\";", "int age = 12;", "System.out.println(name + \" is \" + age);"));

        CodingChallenge challenge = new CodingChallenge(Language.JAVA, "Type Collector",
            "Create one variable of each basic type and display them.",
            "Declare: int level = 7, double gold = 12.5, char grade = 'A', boolean alive = true and String title = \"Knight\". "
            + "Print five lines: Level: 7, Gold: 12.5, Grade: A, Alive: true and Title: Knight.",
            mainProgram("// Declare the five variables", "", "// Print the five lines", ""),
            mainProgram("int coins = 5;", "char rank = 'B';", "System.out.println(\"Coins: \" + coins);", "System.out.println(\"Rank: \" + rank);"),
            lines("Level: 7", "Gold: 12.5", "Grade: A", "Alive: true", "Title: Knight"), XpReward.CODING_EASY,
            CodingChallenge.hints("Use five different types: int, double, char, boolean and String.",
                "char uses single quotes ('A'), String uses double quotes (\"Knight\").",
                "Print each one like: System.out.println(\"Gold: \" + gold);"),
            basics(
                concept("Declares the int", "int\\s+\\w+\\s*=\\s*7\\s*;", "Write: int level = 7;"),
                concept("Declares the double", "double\\s+\\w+\\s*=\\s*12\\.5\\s*;", "Write: double gold = 12.5;"),
                concept("Declares the char", "char\\s+\\w+\\s*=\\s*'A'\\s*;", "Write: char grade = 'A'; (single quotes)"),
                concept("Declares the boolean", "boolean\\s+\\w+\\s*=\\s*true\\s*;", "Write: boolean alive = true;"),
                concept("Declares the String", "String\\s+\\w+\\s*=\\s*\"Knight\"\\s*;", "Write: String title = \"Knight\";"),
                outputLine("Level: 7"), outputLine("Gold: 12.5"), outputLine("Grade: A"), outputLine("Alive: true"), outputLine("Title: Knight"),
                complete("Five print statements", "(System\\.out\\.println\\s*\\([^;]*;[\\s\\S]*?){5}", "Print five lines with System.out.println.")),
            mainProgram("int level = 7;", "double gold = 12.5;", "char grade = 'A';", "boolean alive = true;", "String title = \"Knight\";",
                "System.out.println(\"Level: \" + level);", "System.out.println(\"Gold: \" + gold);", "System.out.println(\"Grade: \" + grade);",
                "System.out.println(\"Alive: \" + alive);", "System.out.println(\"Title: \" + title);"));
        return new QuestContent(lesson, checkpoint, quiz, challenge);
    }

    // ------------------------------------------------------------------ Quest 8

    private static QuestContent arithmeticCave() {
        Lesson lesson = new Lesson("The Arithmetic Cave",
            new LessonPage("The math operators",
                "Java can calculate with five operators: + add, - subtract, * multiply, / divide and % remainder (modulus).",
                lines("int a = 17;", "int b = 5;", "System.out.println(a + b);   // 22", "System.out.println(a - b);   // 12", "System.out.println(a * b);   // 85",
                      "System.out.println(a / b);   // 3", "System.out.println(a % b);   // 2")),
            new LessonPage("Integer division",
                "When BOTH numbers are int, the answer is an int and the decimal part is cut off: 17 / 5 is 3, not 3.4. "
                + "If one of the numbers is a double, the answer is a double. The % operator gives what is left over: 17 % 5 is 2. A number is even when n % 2 is 0.",
                lines("System.out.println(17 / 5);     // 3", "System.out.println(17 / 5.0);   // 3.4", "System.out.println(10 % 2);     // 0 (even)")),
            new LessonPage("Order of operations",
                "Java follows the same order as maths: brackets first, then * / %, then + -. Use brackets to make your meaning clear.",
                lines("System.out.println(2 + 3 * 4);     // 14", "System.out.println((2 + 3) * 4);   // 20")),
            new LessonPage("Shortcuts",
                "Changing a variable is so common that Java has shortcuts: += -= *= /= and ++ (add 1) and -- (subtract 1).",
                lines("int health = 100;", "health -= 20;   // same as health = health - 20;", "health++;        // health is now 81", "System.out.println(health);")));

        Quiz checkpoint = checkpoint(
            mc("What is 7 / 2 when both numbers are int?", "Integer division drops the decimals: 7 / 2 is 3.", "3", "3.5", "4", "2"),
            mc("What is 10 % 3?", "10 divided by 3 is 3 with 1 left over.", "1", "3", "0", "3.33"),
            tf("2 + 3 * 4 equals 20.", false, "Multiplication comes first: 3 * 4 = 12, then 2 + 12 = 14."),
            fill("Complete the shortcut that adds 1 to score:\nscore____;", "++ adds 1 to a variable.", "++"));

        Quiz quiz = quiz(
            mc(lines("What does this code print?", "int hp = 100;", "hp -= 30;", "System.out.println(hp);"), "hp -= 30 means hp = hp - 30, so 70.", "70", "100", "30", "130"),
            mc("What value does this line store?\ndouble d = 9 / 2;", "9 / 2 is an integer division (4) and then it becomes 4.0.", "4.0", "4.5", "5.0", "4"),
            tf("The % operator gives the remainder of a division.", true, "7 % 3 is 1 because 7 = 2 * 3 + 1."),
            err(lines("What is wrong with this line?", "int doubled = 5 x 2;"), "The multiplication operator in Java is *, not x.",
                "x is not an operator - use *", "int cannot hold 10", "The number 5 is not allowed", "Nothing is wrong"),
            arrange("Put the lines in the right order.", "Create both values, calculate, then print.",
                "int attack = 20;", "int defense = 8;", "int damage = attack - defense;", "System.out.println(damage);"));

        CodingChallenge challenge = new CodingChallenge(Language.JAVA, "Damage Report",
            "Use the arithmetic operators to calculate a battle result.",
            "Create int attack = 20, defense = 8, hits = 3 and health = 100. Calculate damage = attack - defense, total = damage * hits, "
            + "healthLeft = health - total and leftover = health % hits. Print: Damage: 12, Total: 36, Health left: 64, Leftover: 1.",
            mainProgram("// Create the four starting variables", "", "// Calculate and print the report", ""),
            mainProgram("int a = 10;", "int b = 4;", "int sum = a + b;", "System.out.println(\"Sum: \" + sum);"),
            lines("Damage: 12", "Total: 36", "Health left: 64", "Leftover: 1"), XpReward.CODING_EASY,
            CodingChallenge.hints("First create attack, defense, hits and health as int variables.",
                "damage = attack - defense; then total = damage * hits;",
                "Use % for the leftover: health % hits. Print each result with text + variable."),
            basics(
                concept("Declares attack and defense", "int\\s+\\w+\\s*=\\s*20\\s*;[\\s\\S]*int\\s+\\w+\\s*=\\s*8\\s*;", "Write: int attack = 20; int defense = 8;"),
                concept("Subtracts", "\\w+\\s*-\\s*\\w+", "Use - to subtract defense from attack."),
                concept("Multiplies", "\\w+\\s*\\*\\s*\\w+", "Use * to multiply damage by hits."),
                concept("Uses the remainder operator", "\\w+\\s*%\\s*\\w+", "Use % to get the leftover."),
                outputLine("Damage: 12"), outputLine("Total: 36"), outputLine("Health left: 64"), outputLine("Leftover: 1"),
                complete("Four print statements", "(System\\.out\\.println\\s*\\([^;]*;[\\s\\S]*?){4}", "Print four lines with System.out.println.")),
            mainProgram("int attack = 20;", "int defense = 8;", "int hits = 3;", "int health = 100;", "int damage = attack - defense;", "int total = damage * hits;",
                "int healthLeft = health - total;", "int leftover = health % hits;", "System.out.println(\"Damage: \" + damage);",
                "System.out.println(\"Total: \" + total);", "System.out.println(\"Health left: \" + healthLeft);", "System.out.println(\"Leftover: \" + leftover);"));
        return new QuestContent(lesson, checkpoint, quiz, challenge);
    }

    // ------------------------------------------------------------------ Quest 9

    private static QuestContent comparisonTemple() {
        Lesson lesson = new Lesson("The Comparison Temple",
            new LessonPage("Comparing values",
                "Comparison operators compare two values and give a boolean answer, true or false:\n== equal to\n!= not equal to\n> greater than\n< less than\n>= greater or equal\n<= less or equal",
                lines("int level = 7;", "System.out.println(level >= 5);   // true", "System.out.println(level == 3);   // false", "System.out.println(level != 7);   // false")),
            new LessonPage("= is not ==",
                "One equals sign = STORES a value in a variable. Two equals signs == ASK whether two values are equal. Mixing them up is one of the most common beginner bugs.",
                lines("int x = 5;          // store 5 in x", "boolean same = (x == 5);   // ask: is x equal to 5?")),
            new LessonPage("Logical operators",
                "Logical operators combine booleans:\n&& (AND) - true only if BOTH sides are true\n|| (OR) - true if AT LEAST ONE side is true\n! (NOT) - flips true to false and false to true",
                lines("boolean hasKey = true;", "boolean hasMap = false;", "System.out.println(hasKey && hasMap);   // false", "System.out.println(hasKey || hasMap);   // true",
                      "System.out.println(!hasKey);            // false")),
            new LessonPage("Combining conditions",
                "You can build bigger questions by mixing comparisons and logic. Use brackets to keep them readable.",
                lines("int level = 7;", "boolean hasKey = true;", "boolean canEnter = (level >= 5) && hasKey;", "System.out.println(canEnter);   // true")),
            new LessonPage("Comparing text",
                "Never compare Strings with ==. Use the equals() method, which compares the letters inside.",
                lines("String answer = \"yes\";", "System.out.println(answer.equals(\"yes\"));   // true")));

        Quiz checkpoint = checkpoint(
            mc("Which operator checks whether two values are equal?", "== compares; a single = stores a value.", "==", "=", "!=", "=>"),
            tf("The && operator is true only when both sides are true.", true, "AND needs both conditions to be true."),
            mc("What is the result of: 5 > 3 || 2 > 9", "The left side is true, and OR needs only one true side.", "true", "false", "5", "An error"),
            fill("Complete the operator that means NOT:\nboolean notReady = ____ready;", "! flips a boolean.", "!"));

        Quiz quiz = quiz(
            mc(lines("What does this code print?", "int x = 4;", "System.out.println(x != 4);"), "x is 4, so 'x is not 4' is false.", "false", "true", "4", "0"),
            err(lines("What is wrong with this line?", "boolean same = (level = 5);"), "= stores a value; == compares. Use level == 5.",
                "It uses = instead of ==", "boolean must be written Boolean", "The brackets are not allowed", "Nothing is wrong"),
            tf("Strings should be compared with the equals() method.", true, "== does not reliably compare the letters of two Strings."),
            mc("What is the result of: true && false", "AND is true only when both sides are true.", "false", "true", "null", "1"),
            arrange("Put the lines in the right order.", "Create the values, combine them, then print the answer.",
                "int level = 7;", "boolean hasKey = true;", "boolean canEnter = level >= 5 && hasKey;", "System.out.println(canEnter);"));

        CodingChallenge challenge = new CodingChallenge(Language.JAVA, "Gate Check",
            "Decide whether the hero may pass the temple gate.",
            "Create int level = 7 and boolean hasKey = true. Print four lines: Level ok: (level >= 5), Can enter: (level >= 5 AND hasKey), "
            + "Too weak: (level < 3) and No key: (NOT hasKey). Join each text and its boolean with +, using brackets around the comparison.",
            mainProgram("// Create level and hasKey", "", "// Print the four checks", ""),
            mainProgram("int age = 12;", "System.out.println(\"Adult: \" + (age >= 18));"),
            lines("Level ok: true", "Can enter: true", "Too weak: false", "No key: false"), XpReward.CODING_EASY,
            CodingChallenge.hints("Declare int level = 7; and boolean hasKey = true; first.",
                "Put brackets around the check: \"Level ok: \" + (level >= 5)",
                "Use && for AND, < for less than and ! for NOT."),
            basics(
                concept("Declares level and hasKey", "int\\s+\\w+\\s*=\\s*7\\s*;[\\s\\S]*boolean\\s+\\w+\\s*=\\s*true\\s*;", "Write: int level = 7; boolean hasKey = true;"),
                concept("Uses >=", ">=", "Use >= for 'greater than or equal'."),
                concept("Uses && (AND)", "&&", "Use && to combine two conditions."),
                concept("Uses < (less than)", "[^<]<[^<=]", "Use < to test if the level is below 3."),
                concept("Uses ! (NOT)", "![a-zA-Z_(]", "Use ! in front of hasKey."),
                outputLine("Level ok: true"), outputLine("Can enter: true"), outputLine("Too weak: false"), outputLine("No key: false"),
                complete("Four print statements", "(System\\.out\\.println\\s*\\([^;]*;[\\s\\S]*?){4}", "Print four lines with System.out.println.")),
            mainProgram("int level = 7;", "boolean hasKey = true;", "System.out.println(\"Level ok: \" + (level >= 5));",
                "System.out.println(\"Can enter: \" + (level >= 5 && hasKey));", "System.out.println(\"Too weak: \" + (level < 3));",
                "System.out.println(\"No key: \" + (!hasKey));"));
        return new QuestContent(lesson, checkpoint, quiz, challenge);
    }

    // ------------------------------------------------------------------ Quest 10

    private static QuestContent transformationShrine() {
        Lesson lesson = new Lesson("The Transformation Shrine",
            new LessonPage("Type casting",
                "Sometimes you must change a value from one type to another. Going from a small type to a bigger one is automatic (int to double). "
                + "Going the other way loses information, so you must ask for it with a cast: write the new type in brackets before the value.",
                lines("double a = 5;          // automatic: a is 5.0", "int b = (int) 9.7;    // cast: b is 9 (decimals are cut off, not rounded)")),
            new LessonPage("Casting in a division",
                "Remember that int / int cuts off the decimals. To get an exact answer, cast ONE of the numbers to double first.",
                lines("int total = 7;", "int count = 2;", "System.out.println(total / count);           // 3", "System.out.println((double) total / count);  // 3.5")),
            new LessonPage("Reading input with Scanner",
                "A Scanner lets the program read what the player types. First import it (it lives in java.util), then create it with new Scanner(System.in). "
                + "Then call: nextLine() for a line of text, nextInt() for a whole number, nextDouble() for a decimal number.",
                lines("import java.util.Scanner;", "", "public class Main {", "    public static void main(String[] args) {", "        Scanner in = new Scanner(System.in);",
                      "        System.out.println(\"Your name?\");", "        String name = in.nextLine();", "        System.out.println(\"Hello, \" + name + \"!\");", "    }", "}")),
            new LessonPage("Numbers and text together",
                "You can read several values one after another. Choose the method that matches the type of the variable. "
                + "(In this game, the checker pretends the player typed: Hero for text, 10 for whole numbers and 1.5 for decimals.)",
                lines("Scanner in = new Scanner(System.in);", "String name = in.nextLine();", "int age = in.nextInt();", "System.out.println(name + \" will be \" + (age + 1));")));

        Quiz checkpoint = checkpoint(
            mc("What does (int) 7.9 give?", "A cast to int cuts off the decimals without rounding.", "7", "8", "7.9", "An error"),
            tf("Java changes an int into a double automatically when it is needed.", true, "Widening (small type to bigger type) is automatic."),
            fill("Complete the line:\nScanner in = new Scanner(System.____);", "System.in is the keyboard.", "in"),
            mc("Which Scanner method reads a whole number?", "nextInt() reads an int.", "nextInt()", "nextLine()", "nextText()", "readNumber()"));

        Quiz quiz = quiz(
            mc(lines("What does this code print?", "double avg = (double) 7 / 2;", "System.out.println(avg);"), "The 7 becomes 7.0, so 7.0 / 2 is 3.5.", "3.5", "3", "4", "3.0"),
            err(lines("What is missing?", "public class Main {", "    public static void main(String[] args) {", "        Scanner in = new Scanner(System.in);", "    }", "}"),
                "The line import java.util.Scanner; is missing.", "The import of java.util.Scanner", "The word static", "A semicolon after the class", "Nothing is missing"),
            tf("(int) 3.99 rounds up to 4.", false, "A cast cuts the decimals off: the result is 3."),
            fill("Complete the import:\nimport java.util.____;", "The Scanner class is in java.util.", "Scanner"),
            arrange("Put the lines in the right order.", "Create the Scanner, read the number, then use it.",
                "Scanner in = new Scanner(System.in);", "int age = in.nextInt();", "System.out.println(age + 1);"));

        CodingChallenge challenge = new CodingChallenge(Language.JAVA, "Shrine Greeting",
            "Read the hero's name and age, then do some calculations with them.",
            "Import Scanner and create one. Read a name with nextLine() and an age with nextInt(). Print: Hello, NAME!  then  Next year: AGE+1  then  "
            + "Half: and the age divided by 2 as a decimal (cast to double). The game's pretend keyboard types Hero and 10.",
            lines("// Remember: import java.util.Scanner;", "", "public class Main {", "    public static void main(String[] args) {", "        // Create the Scanner and read the name and the age", "", "    }", "}"),
            lines("import java.util.Scanner;", "", "public class Main {", "    public static void main(String[] args) {", "        Scanner in = new Scanner(System.in);",
                  "        int gold = in.nextInt();", "        System.out.println(\"Gold: \" + gold);", "    }", "}"),
            lines("Hello, Hero!", "Next year: 11", "Half: 5.0"), XpReward.CODING_MEDIUM,
            CodingChallenge.hints("Start the file with: import java.util.Scanner;",
                "Create it with: Scanner in = new Scanner(System.in);  then String name = in.nextLine(); and int age = in.nextInt();",
                "For the half, cast first: (double) age / 2",
                "Print with text + value, like: System.out.println(\"Next year: \" + (age + 1));"),
            basics(
                syntax("Imports the Scanner", "import\\s+java\\.util\\.Scanner\\s*;", "Add this line at the very top: import java.util.Scanner;"),
                concept("Creates a Scanner", "new\\s+Scanner\\s*\\(\\s*System\\.in\\s*\\)", "Write: Scanner in = new Scanner(System.in);"),
                concept("Reads a number with nextInt()", "\\.nextInt\\s*\\(\\s*\\)", "Use in.nextInt() to read the age."),
                concept("Reads the name with nextLine() or next()", "\\.(nextLine|next)\\s*\\(\\s*\\)", "Use in.nextLine() to read the name."),
                concept("Casts to double", "\\(\\s*double\\s*\\)", "Write (double) before the age in the division."),
                outputLine("Hello, Hero!"), outputLine("Next year: 11"), outputLine("Half: 5.0"),
                complete("Three print statements", "(System\\.out\\.println\\s*\\([^;]*;[\\s\\S]*?){3}", "Print three lines with System.out.println.")),
            lines("import java.util.Scanner;", "", "public class Main {", "    public static void main(String[] args) {", "        Scanner in = new Scanner(System.in);",
                  "        String name = in.nextLine();", "        int age = in.nextInt();", "        System.out.println(\"Hello, \" + name + \"!\");",
                  "        System.out.println(\"Next year: \" + (age + 1));", "        System.out.println(\"Half: \" + (double) age / 2);", "    }", "}"));
        return new QuestContent(lesson, checkpoint, quiz, challenge);
    }

    // ------------------------------------------------------------------ Boss

    private static BossBattle dataGolem() {
        List<String> intro = Arrays.asList(
            "GRRRR... I am The Data Golem. I am built from every variable you ever forgot to declare!",
            "Build me a character status program: accept the name, age, health and level, then display the details.",
            "Use the right types, read the values with a Scanner and print every detail. (The pretend keyboard types: Hero, 10, 10, 10.)");
        CodingChallenge challenge = new CodingChallenge(Language.JAVA, "Status Report",
            "Create a character status program that accepts the name, age, health, and level and displays the details.",
            "Read a name (String) and three whole numbers (age, health, level) with a Scanner. Store them in variables of the right types, "
            + "then print four lines: Name, Age, Health and Level, each with its value. Add at least one comment.",
            lines("// Character status program", "", "public class Main {", "    public static void main(String[] args) {", "", "    }", "}"),
            lines("import java.util.Scanner;", "", "public class Main {", "    public static void main(String[] args) {", "        Scanner in = new Scanner(System.in);",
                  "        int gold = in.nextInt();", "        System.out.println(\"Gold: \" + gold);", "    }", "}"),
            lines("Name: Hero", "Age: 10", "Health: 10", "Level: 10"), XpReward.CODING_MEDIUM,
            CodingChallenge.hints("Import java.util.Scanner and create a Scanner.",
                "Read the name with nextLine() into a String, then read three whole numbers with nextInt() into int variables.",
                "Print each detail on its own line: System.out.println(\"Name: \" + name);",
                "Add a comment with // to describe what the program does."),
            basics(
                syntax("Imports the Scanner", "import\\s+java\\.util\\.Scanner\\s*;", "Add: import java.util.Scanner;"),
                concept("Creates a Scanner", "new\\s+Scanner\\s*\\(\\s*System\\.in\\s*\\)", "Write: new Scanner(System.in)"),
                concept("Reads the name as a String", "String\\s+\\w+\\s*=\\s*\\w+\\.(nextLine|next)\\s*\\(\\s*\\)", "Write: String name = in.nextLine();"),
                concept("Reads three whole numbers", "(int\\s+\\w+\\s*=\\s*\\w+\\.nextInt\\s*\\(\\s*\\)\\s*;[\\s\\S]*?){3}", "Write three lines like: int age = in.nextInt();"),
                Rule.raw(Category.CONCEPT, "Uses a comment", "//|/\\*", "Add a comment with // or /* */"),
                Rule.outputRegex("Shows the name", "Name[ \\t]*:?[ \\t]*Hero", "Print the name after the label Name:"),
                Rule.outputRegex("Shows the age", "Age[ \\t]*:?[ \\t]*\\d+", "Print the age as a number after Age:"),
                Rule.outputRegex("Shows the health", "Health[ \\t]*:?[ \\t]*\\d+", "Print the health as a number after Health:"),
                Rule.outputRegex("Shows the level", "Level[ \\t]*:?[ \\t]*\\d+", "Print the level as a number after Level:"),
                Rule.outputRegex("At least 4 lines are printed", "([^\\n]*\\n){4}", "Each detail needs its own line (use println)."),
                complete("Four print statements that end with ;", "(System\\.out\\.println\\s*\\([^;]*\\)\\s*;[\\s\\S]*?){4}", "Print four details with System.out.println(...);")),
            lines("import java.util.Scanner;", "", "// Character status program", "public class Main {", "    public static void main(String[] args) {",
                  "        Scanner in = new Scanner(System.in);", "        String name = in.nextLine();", "        int age = in.nextInt();", "        int health = in.nextInt();",
                  "        int level = in.nextInt();", "        System.out.println(\"Name: \" + name);", "        System.out.println(\"Age: \" + age);",
                  "        System.out.println(\"Health: \" + health);", "        System.out.println(\"Level: \" + level);", "    }", "}"));
        return new BossBattle(TrackType.JAVA, 2, BossType.DATA_GOLEM, intro, challenge);
    }
}
