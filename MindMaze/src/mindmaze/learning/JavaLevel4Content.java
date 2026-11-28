package mindmaze.learning;

import static mindmaze.learning.ContentLibrary.ContentKit.*;
import java.util.Arrays;
import java.util.List;
import mindmaze.learning.BossBattle.BossType;
import mindmaze.learning.CodingChallenge.Language;
import mindmaze.learning.ContentLibrary.QuestContent;
import mindmaze.learning.Lesson.LessonPage;
import mindmaze.progress.ExperienceManager.XpReward;

/**
 * JAVA KINGDOM - Level 4: "The Method Mountains".
 * Quests 16-20 (methods, parameters and return values, overloading, arrays, traversal / searching / sorting) and the boss "The Array Behemoth".
 */
final class JavaLevel4Content {

    private JavaLevel4Content() { }

    static void register() {
        ContentLibrary.putQuest(TrackType.JAVA, 15, powerOfMethods());
        ContentLibrary.putQuest(TrackType.JAVA, 16, returnCrystal());
        ContentLibrary.putQuest(TrackType.JAVA, 17, overloadTower());
        ContentLibrary.putQuest(TrackType.JAVA, 18, arrayDungeon());
        ContentLibrary.putQuest(TrackType.JAVA, 19, sortingArena());
        ContentLibrary.putBoss(arrayBehemoth());
    }

    // ------------------------------------------------------------------ Quest 16

    private static QuestContent powerOfMethods() {
        Lesson lesson = new Lesson("The Power of Methods",
            new LessonPage("What is a method?",
                "A method is a named block of code that you can run whenever you want. You already know one: main. Methods let you write something once and use it many times, and they break a big program into small, understandable pieces.",
                lines("static void greet() {", "    System.out.println(\"Hello, hero!\");", "}")),
            new LessonPage("Declaring a method",
                "A method declaration has: static (for now), a return type (void means 'gives nothing back'), a name with round brackets (), and a body in curly braces. Method names start with a lowercase letter and are usually verbs: greet, attack, showStats.",
                lines("static void showTitle() {", "    System.out.println(\"=== MIND MAZE ===\");", "}")),
            new LessonPage("Calling a method",
                "Declaring a method does not run it. To run it, CALL it by writing its name with round brackets and a semicolon. You can call it as many times as you like.",
                lines("public class Main {", "    static void greet() {", "        System.out.println(\"Hello, hero!\");", "    }", "",
                      "    public static void main(String[] args) {", "        greet();", "        greet();", "    }", "}")),
            new LessonPage("Where do methods go?",
                "Methods are written inside the class but OUTSIDE other methods - side by side with main. The order does not matter: main can call a method that is written below it.",
                lines("public class Main {", "    public static void main(String[] args) {", "        sayBye();   // works even though sayBye is below", "    }", "",
                      "    static void sayBye() {", "        System.out.println(\"Bye!\");", "    }", "}")));

        Quiz checkpoint = checkpoint(
            mc("Why do programmers use methods?", "A method is written once and can be reused, which also keeps the program organised.", "To reuse code and keep programs organised", "To make the program slower", "To avoid using variables", "To change the file name"),
            tf("A method runs as soon as it is declared.", false, "A method only runs when it is called."),
            fill("Complete the declaration of a method that returns nothing:\nstatic ____ greet() {", "void means 'returns nothing'.", "void"),
            mc("Where do you write a method?", "Inside the class, but outside main and other methods.", "Inside the class, outside main", "Inside main", "Before the class", "In a comment"));

        Quiz quiz = quiz(
            mc(lines("What does main print?", "static void hi() { System.out.println(\"Hi\"); }", "public static void main(String[] args) {", "    hi();", "    hi();", "}"),
                "hi() is called twice, so Hi is printed twice.", "Hi on two lines", "Hi once", "Nothing", "An error"),
            err(lines("The method never runs. What is wrong?", "static void greet() {", "    System.out.println(\"Hello\");", "}", "public static void main(String[] args) {", "    greet;", "}"),
                "A call needs round brackets: greet();", "The call is missing the round brackets ()", "greet must be capital", "void is not allowed", "main cannot call methods"),
            tf("A method can be called many times.", true, "That is the whole point: write once, use many times."),
            fill("Complete the call of the method sayHi:\nsayHi____;", "A call is the name followed by round brackets.", "()"),
            arrange("Put the lines in the right order.", "First the method with its body, then the call.",
                "static void greet() {", "    System.out.println(\"Hello!\");", "}", "greet();"));

        CodingChallenge challenge = new CodingChallenge(Language.JAVA, "Hero Greeter",
            "Create two methods and call them.",
            "Write static void banner() that prints =====  and static void greet() that prints Hello, hero!  In main call: banner(), greet(), greet(), banner().",
            program("public class Main {", "    // Write your methods here", "", "    public static void main(String[] args) {", "        // Call them here", "    }", "}"),
            program("public class Main {", "    static void cheer() {", "        System.out.println(\"Hooray!\");", "    }", "", "    public static void main(String[] args) {", "        cheer();", "    }", "}"),
            lines("=====", "Hello, hero!", "Hello, hero!", "====="), XpReward.CODING_EASY,
            CodingChallenge.hints("Declare: static void banner() { System.out.println(\"=====\"); }",
                "Declare a second method the same way for greet().",
                "Inside main, call a method by its name and brackets: banner();"),
            basics(
                concept("Declares banner()", "static\\s+void\\s+banner\\s*\\(\\s*\\)\\s*\\{", "Write: static void banner() {"),
                concept("Declares greet()", "static\\s+void\\s+greet\\s*\\(\\s*\\)\\s*\\{", "Write: static void greet() {"),
                concept("Calls greet() twice", "(greet\\s*\\(\\s*\\)\\s*;[\\s\\S]*?){2}", "Call greet(); two times in main."),
                concept("Calls banner() twice", "(banner\\s*\\(\\s*\\)\\s*;[\\s\\S]*?){2}", "Call banner(); at the start and at the end."),
                outputRegex("The output order is right", "^=====\\nHello, hero!\\nHello, hero!\\n=====", "Expected: =====, Hello, hero!, Hello, hero!, ====="),
                outputLine("Hello, hero!"),
                complete("Methods print with println", "(System\\.out\\.println\\s*\\([^;]*;[\\s\\S]*?){2}", "Each method needs its own println.")),
            program("public class Main {", "    static void banner() {", "        System.out.println(\"=====\");", "    }", "", "    static void greet() {", "        System.out.println(\"Hello, hero!\");", "    }", "",
                    "    public static void main(String[] args) {", "        banner();", "        greet();", "        greet();", "        banner();", "    }", "}"));
        return new QuestContent(lesson, checkpoint, quiz, challenge);
    }

    // ------------------------------------------------------------------ Quest 17

    private static QuestContent returnCrystal() {
        Lesson lesson = new Lesson("The Return Crystal",
            new LessonPage("Parameters",
                "A parameter is an input variable of a method, written inside its round brackets with a type. When you call the method you pass a value (an argument) for each parameter, in the same order.",
                lines("static void heal(int amount) {", "    System.out.println(\"Healed \" + amount);", "}", "", "heal(20);   // Healed 20")),
            new LessonPage("Several parameters",
                "Separate parameters with commas. The first argument goes into the first parameter, the second into the second, and so on.",
                lines("static void attack(String name, int damage) {", "    System.out.println(name + \" hits for \" + damage);", "}", "", "attack(\"Aria\", 12);   // Aria hits for 12")),
            new LessonPage("Return values",
                "A method can give an answer back with return. Replace void with the type of the answer. The call then becomes a value you can store or print.",
                lines("static int add(int a, int b) {", "    return a + b;", "}", "", "int sum = add(2, 3);", "System.out.println(sum);          // 5", "System.out.println(add(10, 4));  // 14")),
            new LessonPage("void or a type?",
                "void methods DO something (print, change). Methods with a return type CALCULATE something and hand it back. The value after return must match the declared type, and return ends the method immediately.",
                lines("static boolean isAlive(int health) {", "    return health > 0;", "}", "", "System.out.println(isAlive(5));   // true")));

        Quiz checkpoint = checkpoint(
            mc("In  static int add(int a, int b)  what does the word int right after static mean?", "It is the return type: the method gives back an int.", "The method returns an int", "The method has no parameters", "The method prints an int", "The method is private"),
            tf("A method declared with void can return a number.", false, "void means nothing is returned."),
            fill("Complete the keyword that gives the answer back:\nstatic int five() {\n    ____ 5;\n}", "return sends a value back to the caller.", "return"),
            mc("What does add(2, 3) give when add returns a + b?", "2 + 3 = 5.", "5", "23", "6", "An error"));

        Quiz quiz = quiz(
            mc(lines("What does this code print?", "static int square(int n) {", "    return n * n;", "}", "System.out.println(square(4));"), "4 * 4 = 16.", "16", "8", "4", "square"),
            err(lines("What is wrong with this method?", "static int add(int a, int b) {", "    int sum = a + b;", "}"), "A method with the return type int must return an int.",
                "It never returns the int it promised", "int cannot be a parameter", "The name add is not allowed", "Nothing is wrong"),
            tf("The values you pass when calling a method are called arguments.", true, "Parameters are in the declaration; arguments are in the call."),
            fill("Complete the method:\nstatic int add(int a, int b) {\n    ____ a + b;\n}", "return hands the sum back.", "return"),
            arrange("Put the lines in the right order.", "Declare the method, then call it and print its answer.",
                "static int add(int a, int b) {", "    return a + b;", "}", "System.out.println(add(2, 3));"));

        CodingChallenge challenge = new CodingChallenge(Language.JAVA, "Damage Forge",
            "Write two methods that calculate a value and return it.",
            "Write static int totalDamage(int attack, int hits) that returns attack * hits, and static int healed(int health, int potion) that returns health + potion. "
            + "In main print Total: followed by totalDamage(12, 3), and Healed: followed by healed(50, 20).",
            program("public class Main {", "    // Write your two methods here", "", "    public static void main(String[] args) {", "        // Call them and print the results", "    }", "}"),
            program("public class Main {", "    static int twice(int n) {", "        return n * 2;", "    }", "", "    public static void main(String[] args) {", "        System.out.println(\"Twice: \" + twice(4));", "    }", "}"),
            lines("Total: 36", "Healed: 70"), XpReward.CODING_MEDIUM,
            CodingChallenge.hints("The first line: static int totalDamage(int attack, int hits) {",
                "Inside it write: return attack * hits;",
                "healed works the same way but adds: return health + potion;",
                "In main: System.out.println(\"Total: \" + totalDamage(12, 3));"),
            basics(
                concept("Declares totalDamage with two int parameters", "static\\s+int\\s+totalDamage\\s*\\(\\s*int\\s+\\w+\\s*,\\s*int\\s+\\w+\\s*\\)", "Write: static int totalDamage(int attack, int hits)"),
                concept("Declares healed with two int parameters", "static\\s+int\\s+healed\\s*\\(\\s*int\\s+\\w+\\s*,\\s*int\\s+\\w+\\s*\\)", "Write: static int healed(int health, int potion)"),
                concept("Uses return twice", "(return\\s+[^;]+;[\\s\\S]*?){2}", "Each method needs a return statement."),
                concept("Calls totalDamage(12, 3)", "totalDamage\\s*\\(\\s*12\\s*,\\s*3\\s*\\)", "Call it with the arguments 12 and 3."),
                concept("Calls healed(50, 20)", "healed\\s*\\(\\s*50\\s*,\\s*20\\s*\\)", "Call it with the arguments 50 and 20."),
                outputLine("Total: 36"), outputLine("Healed: 70"),
                complete("Prints both results", "(System\\.out\\.println\\s*\\([^;]*;[\\s\\S]*?){2}", "Print two lines in main.")),
            program("public class Main {", "    static int totalDamage(int attack, int hits) {", "        return attack * hits;", "    }", "", "    static int healed(int health, int potion) {",
                    "        return health + potion;", "    }", "", "    public static void main(String[] args) {", "        System.out.println(\"Total: \" + totalDamage(12, 3));",
                    "        System.out.println(\"Healed: \" + healed(50, 20));", "    }", "}"));
        return new QuestContent(lesson, checkpoint, quiz, challenge);
    }

    // ------------------------------------------------------------------ Quest 18

    private static QuestContent overloadTower() {
        Lesson lesson = new Lesson("The Overload Tower",
            new LessonPage("Same name, different inputs",
                "Method overloading means writing several methods with the SAME name but different parameter lists. It lets one idea (like 'show' or 'area') work with different kinds of input.",
                lines("static void show(int n) {", "    System.out.println(\"Number: \" + n);", "}", "", "static void show(String s) {", "    System.out.println(\"Text: \" + s);", "}")),
            new LessonPage("How Java chooses",
                "When you call the method, Java looks at the arguments and picks the version whose parameters match: how many there are and what types they have.",
                lines("show(7);        // Number: 7", "show(\"Hi\");     // Text: Hi")),
            new LessonPage("What counts as different?",
                "The parameter list must differ in the number of parameters, their types, or their order. The return type alone is NOT enough, and neither are parameter names.",
                lines("static int area(int side) { return side * side; }", "static int area(int w, int h) { return w * h; }   // different count: OK", "static double area(double r) { return 3.14 * r * r; }   // different type: OK",
                      "// static double area(int side)  <- ERROR: same parameters as the first area")),
            new LessonPage("Overloading in the wild",
                "You already use overloading: System.out.println works with text, int, double and boolean. Math.max also has versions for int and double. Good overloads do similar things, just with different input.",
                lines("System.out.println(5);", "System.out.println(\"five\");", "System.out.println(5.5);")));

        Quiz checkpoint = checkpoint(
            mc("What is method overloading?", "Overloading means the same method name with different parameter lists.", "Same name, different parameters", "A method that calls itself", "A method that is too long", "Two classes with the same name"),
            tf("Two methods may share a name if their parameter lists are different.", true, "That is exactly what overloading allows."),
            mc("Which pair is a valid overload?", "The parameter lists differ in count.", "area(int a) and area(int a, int b)", "area(int a) and area(int b)", "int area(int a) and double area(int a)", "area(int a) and Area(int a)"),
            fill("Complete the second overload:\nstatic int add(int a, int b)\nstatic double add(____ a, double b)", "The types of the parameters must differ.", "double"));

        Quiz quiz = quiz(
            mc(lines("What does this code print?", "static void show(int n) { System.out.println(\"Number: \" + n); }", "static void show(String s) { System.out.println(\"Text: \" + s); }",
                    "show(7);"), "7 is an int, so the int version is chosen.", "Number: 7", "Text: 7", "7", "An error"),
            err(lines("Why does this not compile?", "static int get(int a) { return a; }", "static double get(int a) { return a * 1.5; }"), "Only the return type differs - the parameters are identical.",
                "Only the return type differs", "get is a reserved word", "double cannot be returned", "int cannot be returned"),
            tf("Java chooses the overloaded method by looking at the return type.", false, "It looks at the arguments you pass."),
            fill("Using the same method name with different parameters is called method ____ .", "Overloading.", "overloading", "Overloading"),
            arrange("Put the lines in the right order.", "Two overloads first, then the calls.",
                "static int twice(int n) { return n * 2; }", "static double twice(double n) { return n * 2; }", "System.out.println(twice(3));", "System.out.println(twice(1.5));"));

        CodingChallenge challenge = new CodingChallenge(Language.JAVA, "Area Spells",
            "Overload one method name three times.",
            "Write three methods named area: area(int side) returns side * side, area(int width, int height) returns width * height (both int), "
            + "and area(double radius) returns 3.14 * radius * radius (a double). Print Square: area(4), Rectangle: area(3, 4) and Circle: area(2.0).",
            program("public class Main {", "    // Write the three area methods here", "", "    public static void main(String[] args) {", "        // Print the three results", "    }", "}"),
            program("public class Main {", "    static int add(int a, int b) { return a + b; }", "    static double add(double a, double b) { return a + b; }", "",
                    "    public static void main(String[] args) {", "        System.out.println(add(1, 2));", "        System.out.println(add(1.5, 2.5));", "    }", "}"),
            lines("Square: 16", "Rectangle: 12", "Circle: 12.56"), XpReward.CODING_MEDIUM,
            CodingChallenge.hints("All three methods are called area - only their parameters differ.",
                "static int area(int side), static int area(int width, int height), static double area(double radius)",
                "The circle returns a double: return 3.14 * radius * radius;",
                "Call them with different arguments: area(4), area(3, 4), area(2.0)."),
            basics(
                concept("Declares area(int side)", "static\\s+int\\s+area\\s*\\(\\s*int\\s+\\w+\\s*\\)", "Write: static int area(int side)"),
                concept("Declares area(int, int)", "static\\s+int\\s+area\\s*\\(\\s*int\\s+\\w+\\s*,\\s*int\\s+\\w+\\s*\\)", "Write: static int area(int width, int height)"),
                concept("Declares area(double)", "static\\s+double\\s+area\\s*\\(\\s*double\\s+\\w+\\s*\\)", "Write: static double area(double radius)"),
                concept("Three methods share the name area", "(static\\s+\\w+\\s+area\\s*\\([^)]*\\)[\\s\\S]*?){3}", "Declare three methods named area."),
                outputLine("Square: 16"), outputLine("Rectangle: 12"), outputLine("Circle: 12.56"),
                complete("Returns a value in each method", "(return\\s+[^;]+;[\\s\\S]*?){3}", "Each area method needs a return.")),
            program("public class Main {", "    static int area(int side) {", "        return side * side;", "    }", "", "    static int area(int width, int height) {", "        return width * height;", "    }", "",
                    "    static double area(double radius) {", "        return 3.14 * radius * radius;", "    }", "", "    public static void main(String[] args) {",
                    "        System.out.println(\"Square: \" + area(4));", "        System.out.println(\"Rectangle: \" + area(3, 4));", "        System.out.println(\"Circle: \" + area(2.0));", "    }", "}"));
        return new QuestContent(lesson, checkpoint, quiz, challenge);
    }

    // ------------------------------------------------------------------ Quest 19

    private static QuestContent arrayDungeon() {
        Lesson lesson = new Lesson("The Array Dungeon",
            new LessonPage("Many values, one name",
                "An array stores several values of the SAME type in one variable. Write the type followed by [], the name, and the values in curly braces. Think of a row of numbered lockers.",
                lines("int[] scores = {10, 20, 30, 40, 50};", "String[] items = {\"Sword\", \"Potion\", \"Shield\"};")),
            new LessonPage("Indexing starts at 0",
                "Each slot has an index, and counting starts at ZERO. The first item is [0], the second is [1]. Use the index to read or change a slot.",
                lines("int[] scores = {10, 20, 30};", "System.out.println(scores[0]);   // 10 (first)", "scores[2] = 99;                   // change the third", "System.out.println(scores[2]);   // 99")),
            new LessonPage("length",
                "scores.length tells you how many slots the array has (no brackets after length). The last index is always length - 1.",
                lines("int[] scores = {10, 20, 30};", "System.out.println(scores.length);                 // 3", "System.out.println(scores[scores.length - 1]);   // 30 (last)")),
            new LessonPage("Creating an empty array",
                "With new you create an array of a given size. All slots start with a default value: 0 for numbers, false for boolean and null for objects like String.",
                lines("int[] hp = new int[4];       // 0, 0, 0, 0", "String[] names = new String[2];   // null, null", "hp[1] = 25;")),
            new LessonPage("Out of bounds",
                "Using an index that does not exist crashes the program with an ArrayIndexOutOfBoundsException. For an array of length 3 the valid indexes are 0, 1 and 2 - index 3 is an error.",
                lines("int[] a = new int[3];", "a[3] = 5;   // ERROR at runtime: index 3 is out of bounds")));

        Quiz checkpoint = checkpoint(
            mc("What is the index of the first item of an array?", "Arrays are counted from 0.", "0", "1", "-1", "length"),
            tf("An array with 5 items has the last valid index 5.", false, "The valid indexes are 0 to 4: the last index is length - 1."),
            fill("Complete the code:\nint[] a = {1, 2, 3};\nSystem.out.println(a.____);   // prints 3", "length gives the number of slots.", "length"),
            mc("What values does  new int[4]  contain at the start?", "Number arrays start filled with zeros.", "Four zeros", "Four ones", "Four nulls", "Nothing - it is an error"));

        Quiz quiz = quiz(
            mc(lines("What does this code print?", "int[] a = {4, 8, 12};", "System.out.println(a[1]);"), "Index 1 is the second item: 8.", "8", "4", "12", "1"),
            err(lines("What goes wrong when this runs?", "int[] a = new int[3];", "a[3] = 5;"), "The valid indexes are 0, 1 and 2, so a[3] is out of bounds.",
                "Index 3 does not exist (out of bounds)", "int[] cannot be created with new", "a[3] must be a String", "Nothing goes wrong"),
            tf("An array can hold an int in one slot and a String in the next.", false, "All items of an array have the same type."),
            fill("Complete the code to create an array of 3 Strings:\nString[] names = ____ String[3];", "new creates the array.", "new"),
            arrange("Put the lines in the right order.", "Create the array, change a slot, then print it.",
                "int[] hp = {10, 20, 30};", "hp[1] = 25;", "System.out.println(hp[1]);"));

        CodingChallenge challenge = new CodingChallenge(Language.JAVA, "Score Board",
            "Create an array and use its indexes.",
            "Create int[] scores = {10, 20, 30, 40, 50}. Print First: (the first item), Last: (the last item, found with scores.length - 1) and Length: (the length). "
            + "Then change the item at index 2 to 99 and print Changed: followed by that item.",
            mainProgram("// Create the array", "", "// Print first, last and length", "", "// Change index 2 and print it", ""),
            mainProgram("int[] ages = {7, 8, 9};", "System.out.println(\"Second: \" + ages[1]);"),
            lines("First: 10", "Last: 50", "Length: 5", "Changed: 99"), XpReward.CODING_EASY,
            CodingChallenge.hints("Create it with: int[] scores = {10, 20, 30, 40, 50};",
                "The first item is scores[0]. The last item is scores[scores.length - 1].",
                "Change an item with: scores[2] = 99;  then print scores[2]."),
            basics(
                concept("Creates the array", "int\\s*\\[\\s*\\]\\s*\\w+\\s*=\\s*\\{\\s*10\\s*,\\s*20\\s*,\\s*30\\s*,\\s*40\\s*,\\s*50\\s*\\}\\s*;", "Write: int[] scores = {10, 20, 30, 40, 50};"),
                concept("Reads the first item", "\\w+\\[\\s*0\\s*\\]", "The first item has index 0: scores[0]"),
                concept("Uses length", "\\w+\\.length", "Use scores.length to get the size."),
                concept("Changes index 2", "\\w+\\[\\s*2\\s*\\]\\s*=\\s*99\\s*;", "Write: scores[2] = 99;"),
                outputLine("First: 10"), outputLine("Last: 50"), outputLine("Length: 5"), outputLine("Changed: 99"),
                complete("Four print statements", "(System\\.out\\.println\\s*\\([^;]*;[\\s\\S]*?){4}", "Print four lines.")),
            mainProgram("int[] scores = {10, 20, 30, 40, 50};", "System.out.println(\"First: \" + scores[0]);", "System.out.println(\"Last: \" + scores[scores.length - 1]);",
                "System.out.println(\"Length: \" + scores.length);", "scores[2] = 99;", "System.out.println(\"Changed: \" + scores[2]);"));
        return new QuestContent(lesson, checkpoint, quiz, challenge);
    }

    // ------------------------------------------------------------------ Quest 20

    private static QuestContent sortingArena() {
        Lesson lesson = new Lesson("The Sorting Arena",
            new LessonPage("Traversal: visiting every item",
                "To work with every item of an array use a loop. The classic for loop uses the index; the for-each loop gives you each item directly (but no index).",
                lines("int[] n = {5, 2, 9, 1};", "for (int i = 0; i < n.length; i++) {", "    System.out.println(n[i]);", "}", "", "for (int value : n) {", "    System.out.println(value);", "}")),
            new LessonPage("Totals and the biggest value",
                "Combine a loop with a variable that remembers a result: a sum that grows, or a 'best so far'. Start max with the FIRST item, then replace it whenever you meet a bigger one.",
                lines("int sum = 0;", "int max = n[0];", "for (int i = 0; i < n.length; i++) {", "    sum += n[i];", "    if (n[i] > max) {", "        max = n[i];", "    }", "}")),
            new LessonPage("Searching",
                "A linear search checks the items one by one until it finds the target. Remember the index where you found it, or -1 if it was not there.",
                lines("int target = 9;", "int found = -1;", "for (int i = 0; i < n.length; i++) {", "    if (n[i] == target) {", "        found = i;", "    }", "}")),
            new LessonPage("Bubble sort",
                "Bubble sort compares neighbours and swaps them when they are in the wrong order. After each pass the biggest value 'bubbles' to the end. A swap needs a temporary variable, otherwise one value would be overwritten.",
                lines("for (int i = 0; i < n.length - 1; i++) {", "    for (int j = 0; j < n.length - 1 - i; j++) {", "        if (n[j] > n[j + 1]) {", "            int temp = n[j];", "            n[j] = n[j + 1];",
                      "            n[j + 1] = temp;", "        }", "    }", "}")));

        Quiz checkpoint = checkpoint(
            mc("Which loop condition visits every item of the array  a ?", "The indexes are 0 to length - 1, so i < a.length.", "i < a.length", "i <= a.length", "i < 1", "i > a.length"),
            tf("A linear search checks the items one by one.", true, "That is why it is called linear."),
            fill("Complete the swap:\nint ____ = a;\na = b;\nb = temp;", "A temporary variable keeps one value safe during the swap.", "temp", "tmp"),
            mc("What does bubble sort do?", "It compares neighbours and swaps them if they are in the wrong order.", "Swaps neighbours in the wrong order", "Deletes the smallest item", "Reverses the array once", "Randomises the array"));

        Quiz quiz = quiz(
            mc(lines("What does this code print?", "int[] n = {3, 4, 5};", "int sum = 0;", "for (int v : n) {", "    sum += v;", "}", "System.out.println(sum);"), "3 + 4 + 5 = 12.", "12", "5", "3", "345"),
            err(lines("What goes wrong when this runs?", "int[] n = {1, 2, 3};", "for (int i = 0; i <= n.length; i++) {", "    System.out.println(n[i]);", "}"), "i <= n.length reaches index 3, which does not exist.",
                "The loop runs one step too far", "println cannot print arrays", "i must start at 1", "Nothing goes wrong"),
            tf("To find the maximum, start with the first item and replace it whenever a bigger item is found.", true, "That keeps the 'best so far' correct."),
            mc("Why does a swap need a temporary variable?", "Without it, the first assignment would overwrite a value that is still needed.", "One value would be overwritten", "It makes the array longer", "It sorts the array", "Java requires it for ints"),
            arrange("Put the lines in the right order.", "Save one value in temp, copy the other over it, then put temp back.",
                "int temp = a[0];", "a[0] = a[1];", "a[1] = temp;"));

        CodingChallenge challenge = new CodingChallenge(Language.JAVA, "Sorting Arena",
            "Traverse, search and sort an array.",
            "Create int[] nums = {5, 2, 9, 1}. With loops, find the sum, the maximum and the index of the maximum. Then sort the array in ascending order with bubble sort (nested loops and a swap with temp). "
            + "Print Sum: , Max: , Max index: (before sorting!) and finally Sorted: followed by the numbers separated by spaces.",
            mainProgram("// Create the array", "", "// Sum, maximum and its index (traverse the array)", "", "// Bubble sort", "", "// Print the results", ""),
            mainProgram("int[] n = {3, 1, 2};", "int sum = 0;", "for (int v : n) {", "    sum += v;", "}", "System.out.println(\"Sum: \" + sum);"),
            lines("Sum: 17", "Max: 9", "Max index: 2", "Sorted: 1 2 5 9"), XpReward.CODING_HARD,
            CodingChallenge.hints("Start: int[] nums = {5, 2, 9, 1}; then a loop with sum += nums[i]; and a 'best so far' variable max = nums[0].",
                "Remember the index when you find a bigger value: if (nums[i] > max) { max = nums[i]; maxIndex = i; }",
                "Bubble sort: two nested for loops; if (nums[j] > nums[j + 1]) swap them using int temp = nums[j];",
                "Print the sorted array with a loop: System.out.print(\" \" + nums[i]); after printing \"Sorted:\" with print."),
            basics(
                concept("Creates the array", "int\\s*\\[\\s*\\]\\s*\\w+\\s*=\\s*\\{\\s*5\\s*,\\s*2\\s*,\\s*9\\s*,\\s*1\\s*\\}\\s*;", "Write: int[] nums = {5, 2, 9, 1};"),
                concept("Loops over the array", "for\\s*\\([^)]*(\\.length|:)", "Use a for loop with nums.length (or a for-each)."),
                concept("Uses nested loops for the sort", "for\\s*\\([\\s\\S]*?for\\s*\\(", "Bubble sort needs a loop inside a loop."),
                concept("Swaps with a temporary variable", "\\w+\\s*=\\s*\\w+\\[[^\\]]+\\]\\s*;[\\s\\S]*?\\w+\\[[^\\]]+\\]\\s*=\\s*\\w+\\[[^\\]]+\\]\\s*;[\\s\\S]*?\\w+\\[[^\\]]+\\]\\s*=\\s*\\w+\\s*;",
                    "Swap: int temp = nums[j]; nums[j] = nums[j + 1]; nums[j + 1] = temp;"),
                outputLine("Sum: 17"), outputLine("Max: 9"), outputLine("Max index: 2"),
                outputRegex("The array is sorted", "Sorted:[ \\t]*1[ \\t]+2[ \\t]+5[ \\t]+9", "Print: Sorted: 1 2 5 9"),
                complete("Compares neighbours", "\\w+\\[\\s*\\w+\\s*\\]\\s*[<>]\\s*\\w+\\[\\s*\\w+\\s*[+-]\\s*1\\s*\\]", "Compare nums[j] with nums[j + 1].")),
            mainProgram("int[] nums = {5, 2, 9, 1};", "int sum = 0;", "int max = nums[0];", "int maxIndex = 0;", "for (int i = 0; i < nums.length; i++) {", "    sum += nums[i];",
                "    if (nums[i] > max) {", "        max = nums[i];", "        maxIndex = i;", "    }", "}",
                "for (int i = 0; i < nums.length - 1; i++) {", "    for (int j = 0; j < nums.length - 1 - i; j++) {", "        if (nums[j] > nums[j + 1]) {", "            int temp = nums[j];",
                "            nums[j] = nums[j + 1];", "            nums[j + 1] = temp;", "        }", "    }", "}",
                "System.out.println(\"Sum: \" + sum);", "System.out.println(\"Max: \" + max);", "System.out.println(\"Max index: \" + maxIndex);", "System.out.print(\"Sorted:\");",
                "for (int n : nums) {", "    System.out.print(\" \" + n);", "}", "System.out.println();"));
        return new QuestContent(lesson, checkpoint, quiz, challenge);
    }

    // ------------------------------------------------------------------ Boss

    private static BossBattle arrayBehemoth() {
        List<String> intro = Arrays.asList(
            "GRAAAH! I am The Array Behemoth, keeper of the endless backpack!",
            "Build me an inventory system with arrays and methods: it must display the items, search for an item and calculate the total value.",
            "Three methods, two arrays, a few loops. Show me you can organise a pile of loot!");
        CodingChallenge challenge = new CodingChallenge(Language.JAVA, "Inventory System",
            "Build an inventory system using arrays and methods, allowing display, searching, and item-value calculations.",
            "In main create String[] items = {\"Sword\", \"Potion\", \"Shield\", \"Map\"} and int[] values = {50, 10, 30, 5}. Write three static methods: "
            + "void showInventory(String[] items) prints Slot i: item for every slot; int findItem(String[] items, String name) returns the index of the item, or -1 if it is missing (compare Strings with equals); "
            + "int totalValue(int[] values) returns the sum. In main show the inventory, print Potion found at slot (the result of findItem), and Total value: (the result of totalValue).",
            program("// Inventory system", "public class Main {", "    // Write showInventory, findItem and totalValue here", "", "    public static void main(String[] args) {", "        // Create the arrays and use your methods", "    }", "}"),
            program("public class Main {", "    static int sum(int[] a) {", "        int total = 0;", "        for (int v : a) {", "            total += v;", "        }", "        return total;", "    }", "",
                    "    public static void main(String[] args) {", "        int[] n = {1, 2, 3};", "        System.out.println(sum(n));", "    }", "}"),
            lines("Slot 0: Sword", "Slot 1: Potion", "Slot 2: Shield", "Slot 3: Map", "Potion found at slot 1", "Total value: 95"), XpReward.CODING_HARD,
            CodingChallenge.hints("Create both arrays in main, then write the three methods next to main.",
                "showInventory: for (int i = 0; i < items.length; i++) { System.out.println(\"Slot \" + i + \": \" + items[i]); }",
                "findItem: loop over the items; if (items[i].equals(name)) { return i; }  and after the loop: return -1;",
                "totalValue: int sum = 0; add every value inside a loop; return sum;"),
            basics(
                concept("Creates the String array", "String\\s*\\[\\s*\\]\\s*\\w+\\s*=\\s*\\{[^}]*\"Potion\"[^}]*\\}", "Write: String[] items = {\"Sword\", \"Potion\", \"Shield\", \"Map\"};"),
                concept("Creates the int array", "int\\s*\\[\\s*\\]\\s*\\w+\\s*=\\s*\\{[^}]*50[^}]*\\}", "Write: int[] values = {50, 10, 30, 5};"),
                concept("Declares showInventory", "static\\s+void\\s+showInventory\\s*\\(\\s*String\\s*\\[\\s*\\]\\s*\\w+\\s*\\)", "Write: static void showInventory(String[] items)"),
                concept("Declares findItem", "static\\s+int\\s+findItem\\s*\\(\\s*String\\s*\\[\\s*\\]\\s*\\w+\\s*,\\s*String\\s+\\w+\\s*\\)", "Write: static int findItem(String[] items, String name)"),
                concept("Declares totalValue", "static\\s+int\\s+totalValue\\s*\\(\\s*int\\s*\\[\\s*\\]\\s*\\w+\\s*\\)", "Write: static int totalValue(int[] values)"),
                concept("Compares Strings with equals()", "\\.equals\\s*\\(", "Search with items[i].equals(name)."),
                concept("Loops over the arrays", "(for\\s*\\([^)]*(\\.length|:)[\\s\\S]*?){2}", "Use loops with .length in the methods."),
                outputRegex("Shows every slot", "Slot 0: Sword\\nSlot 1: Potion\\nSlot 2: Shield\\nSlot 3: Map", "Print Slot 0: Sword ... Slot 3: Map, one per line."),
                outputRegex("Finds the Potion", "Potion found at slot 1", "Print: Potion found at slot 1"),
                outputRegex("Calculates the total value", "Total value: 95", "Print: Total value: 95"),
                complete("Methods return their results", "return\\s+-1\\s*;[\\s\\S]*return\\s+\\w+\\s*;|return\\s+\\w+\\s*;[\\s\\S]*return\\s+-1\\s*;", "findItem returns -1 when nothing is found and totalValue returns the sum.")),
            program("// Inventory system", "public class Main {", "    static void showInventory(String[] items) {", "        for (int i = 0; i < items.length; i++) {",
                    "            System.out.println(\"Slot \" + i + \": \" + items[i]);", "        }", "    }", "", "    static int findItem(String[] items, String name) {",
                    "        for (int i = 0; i < items.length; i++) {", "            if (items[i].equals(name)) {", "                return i;", "            }", "        }", "        return -1;", "    }", "",
                    "    static int totalValue(int[] values) {", "        int sum = 0;", "        for (int v : values) {", "            sum += v;", "        }", "        return sum;", "    }", "",
                    "    public static void main(String[] args) {", "        String[] items = {\"Sword\", \"Potion\", \"Shield\", \"Map\"};", "        int[] values = {50, 10, 30, 5};",
                    "        showInventory(items);", "        int slot = findItem(items, \"Potion\");", "        System.out.println(\"Potion found at slot \" + slot);",
                    "        System.out.println(\"Total value: \" + totalValue(values));", "    }", "}"));
        return new BossBattle(TrackType.JAVA, 4, BossType.ARRAY_BEHEMOTH, intro, challenge);
    }
}
