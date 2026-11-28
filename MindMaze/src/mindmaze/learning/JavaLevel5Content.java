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
 * JAVA KINGDOM - Level 5: "The Object-Oriented Citadel".
 * Quests 21-25 (classes and objects, constructors, encapsulation, inheritance and polymorphism, abstraction and interfaces)
 * and the final boss "The Overlord of Objects".
 */
final class JavaLevel5Content {

    private JavaLevel5Content() { }

    static void register() {
        ContentLibrary.putQuest(TrackType.JAVA, 20, blueprintForge());
        ContentLibrary.putQuest(TrackType.JAVA, 21, constructorHall());
        ContentLibrary.putQuest(TrackType.JAVA, 22, encapsulationVault());
        ContentLibrary.putQuest(TrackType.JAVA, 23, inheritanceKingdom());
        ContentLibrary.putQuest(TrackType.JAVA, 24, finalSpell());
        ContentLibrary.putBoss(overlordOfObjects());
    }

    // ------------------------------------------------------------------ Quest 21

    private static QuestContent blueprintForge() {
        Lesson lesson = new Lesson("The Blueprint Forge",
            new LessonPage("Classes and objects",
                "Object-oriented programming models the world with OBJECTS. A class is the blueprint (the plan of a hero: every hero has a name and a level). "
                + "An object is one real thing built from that blueprint (the hero Aria, the hero Bran). One class can build as many objects as you like."),
            new LessonPage("Writing a class",
                "A class groups data and behaviour. The variables inside a class are called fields - they hold the data of each object. A class name starts with a capital letter.",
                lines("class Hero {", "    String name;", "    int level;", "}")),
            new LessonPage("Creating objects",
                "Use new to build an object from a class, and store it in a variable of that class type. Reach a field with a dot.",
                lines("Hero a = new Hero();", "a.name = \"Aria\";", "a.level = 5;", "", "Hero b = new Hero();", "b.name = \"Bran\";", "System.out.println(a.name + \" and \" + b.name);")),
            new LessonPage("Methods inside a class",
                "A class can also contain methods - the actions of an object. They are written WITHOUT static, and they can use the object's own fields. Call them with a dot on an object.",
                lines("class Hero {", "    String name;", "    int level;", "", "    void describe() {", "        System.out.println(name + \" is level \" + level);", "    }", "}", "",
                      "// in main:", "a.describe();   // Aria is level 5")),
            new LessonPage("Every object has its own data",
                "Changing a field of one object does not change the other objects. a.level = 6 leaves b.level untouched, because a and b are two separate objects built from the same blueprint.",
                lines("a.level = 6;", "System.out.println(b.level);   // still Bran's own level")));

        Quiz checkpoint = checkpoint(
            mc("What is the difference between a class and an object?", "A class is the blueprint; an object is one thing built from it.", "A class is a blueprint for objects", "They are the same thing", "An object is a blueprint for classes", "A class is a kind of loop"),
            tf("The keyword new creates an object.", true, "new builds an object from a class."),
            fill("Complete the code:\nHero h = ____ Hero();", "new creates the object.", "new"),
            mc("How do you read the field name of the object h?", "A dot reaches a field of an object.", "h.name", "h(name)", "name.h", "h->name"));

        Quiz quiz = quiz(
            mc(lines("What does this code print?", "Hero a = new Hero();", "a.name = \"Aria\";", "Hero b = new Hero();", "b.name = \"Bran\";", "System.out.println(a.name);"),
                "a and b are separate objects; a.name is Aria.", "Aria", "Bran", "AriaBran", "null"),
            err(lines("What is wrong with this line?", "Hero h = Hero();"), "The keyword new is missing: Hero h = new Hero();",
                "The keyword new is missing", "Hero must be lowercase", "h must be capital", "Nothing is wrong"),
            tf("Each object has its own copy of the fields.", true, "Changing one object does not change another."),
            fill("A variable that belongs to an object, declared inside a class, is called a ____ .", "Fields hold the data of an object.", "field", "Field", "attribute"),
            arrange("Put the lines in the right order.", "Build the object, set a field, then print it.",
                "Hero h = new Hero();", "h.name = \"Aria\";", "System.out.println(h.name);"));

        CodingChallenge challenge = new CodingChallenge(Language.JAVA, "Hero Blueprint",
            "Create your first class and two objects.",
            "Write a class Hero (above Main) with the fields String name and int level and a method void describe() that prints name + \" is level \" + level. "
            + "In main create two heroes: Aria (level 5) and Bran (level 3), by setting their fields, and call describe() on each.",
            program("// Write the Hero class here", "", "public class Main {", "    public static void main(String[] args) {", "        // Create two heroes and describe them", "    }", "}"),
            program("class Pet {", "    String name;", "", "    void speak() {", "        System.out.println(name + \" says hi\");", "    }", "}", "", "public class Main {",
                    "    public static void main(String[] args) {", "        Pet p = new Pet();", "        p.name = \"Mimi\";", "        p.speak();", "    }", "}"),
            lines("Aria is level 5", "Bran is level 3"), XpReward.CODING_MEDIUM,
            CodingChallenge.hints("Start with: class Hero { String name; int level; ... }",
                "Inside the class write: void describe() { System.out.println(name + \" is level \" + level); }",
                "In main: Hero a = new Hero(); a.name = \"Aria\"; a.level = 5;  and the same for Bran.",
                "Call the method with a dot: a.describe();"),
            basics(
                concept("Has a Hero class", "class\\s+Hero\\s*\\{", "Write: class Hero {"),
                concept("Has the fields name and level", "String\\s+name\\s*;[\\s\\S]*int\\s+level\\s*;|int\\s+level\\s*;[\\s\\S]*String\\s+name\\s*;", "Add the fields: String name; int level;"),
                concept("Has a describe() method", "void\\s+describe\\s*\\(\\s*\\)\\s*\\{", "Write: void describe() {"),
                concept("Creates two objects with new", "(new\\s+Hero\\s*\\(\\s*\\)[\\s\\S]*?){2}", "Create two heroes: new Hero();"),
                concept("Sets a field with a dot", "\\w+\\.name\\s*=\\s*\"Aria\"", "Write: a.name = \"Aria\";"),
                outputLine("Aria is level 5"), outputLine("Bran is level 3"),
                complete("Calls describe() twice", "(\\.describe\\s*\\(\\s*\\)\\s*;[\\s\\S]*?){2}", "Call describe() on both heroes.")),
            program("class Hero {", "    String name;", "    int level;", "", "    void describe() {", "        System.out.println(name + \" is level \" + level);", "    }", "}", "",
                    "public class Main {", "    public static void main(String[] args) {", "        Hero a = new Hero();", "        a.name = \"Aria\";", "        a.level = 5;",
                    "        Hero b = new Hero();", "        b.name = \"Bran\";", "        b.level = 3;", "        a.describe();", "        b.describe();", "    }", "}"));
        return new QuestContent(lesson, checkpoint, quiz, challenge);
    }

    // ------------------------------------------------------------------ Quest 22

    private static QuestContent constructorHall() {
        Lesson lesson = new Lesson("The Constructor Hall",
            new LessonPage("Setting up an object",
                "Setting every field by hand after new is tedious and easy to forget. A constructor is a special method that runs automatically when an object is created, so the object starts with the right values.",
                lines("Hero a = new Hero(\"Aria\", 5);   // name and level set right away")),
            new LessonPage("Writing a constructor",
                "A constructor has the SAME NAME as the class and NO return type (not even void). Its parameters receive the starting values.",
                lines("class Hero {", "    String name;", "    int level;", "", "    Hero(String name, int level) {", "        this.name = name;", "        this.level = level;", "    }", "}")),
            new LessonPage("The this keyword",
                "Inside the constructor the parameter name and the field name are the same word. this.name means 'the field of THIS object', plain name means the parameter. Without this, name = name would just assign the parameter to itself.",
                lines("this.name = name;   // field = parameter")),
            new LessonPage("Default and several constructors",
                "If you write no constructor, Java gives you an invisible one with no parameters. As soon as you write your own, that invisible one is gone. You may write several constructors with different parameters (overloading).",
                lines("Hero(String name) {", "    this.name = name;", "    this.level = 1;   // new heroes start at level 1", "}")));

        Quiz checkpoint = checkpoint(
            mc("When does a constructor run?", "A constructor runs when an object is created with new.", "When an object is created with new", "When the program ends", "When a method returns", "Only when you call it by name"),
            tf("A constructor has a return type of void.", false, "A constructor has no return type at all."),
            fill("Complete the constructor:\nHero(String name) {\n    ____.name = name;\n}", "this refers to the current object.", "this"),
            mc("What name does a constructor have?", "It is named exactly like its class.", "The same as its class", "constructor", "init", "Any name you like"));

        Quiz quiz = quiz(
            mc(lines("What does this code print?", "class Hero {", "    String name;", "    Hero(String name) { this.name = name; }", "}", "Hero h = new Hero(\"Aria\");", "System.out.println(h.name);"),
                "The constructor stores Aria in the field name.", "Aria", "null", "name", "An error"),
            err(lines("Why is this NOT a real constructor?", "class Hero {", "    void Hero(String name) { }", "}"), "A constructor has no return type; void makes it an ordinary method.",
                "void makes it an ordinary method", "Hero must be lowercase", "Constructors cannot have parameters", "Nothing is wrong"),
            tf("Once you write a constructor with parameters, Java no longer gives you the invisible no-parameter constructor.", true, "If you still want one, write it yourself."),
            fill("To tell the field apart from the parameter, write ____.name = name;", "this.name is the field.", "this"),
            arrange("Put the lines in the right order.", "The constructor header, its two assignments, then the closing brace.",
                "Hero(String name, int level) {", "    this.name = name;", "    this.level = level;", "}"));

        CodingChallenge challenge = new CodingChallenge(Language.JAVA, "Hero Constructor",
            "Give the Hero class a constructor.",
            "Write class Hero with fields String name and int level, a constructor Hero(String name, int level) that uses this, and a method describe() that prints  Hero NAME, level LEVEL . "
            + "In main create new Hero(\"Aria\", 5) and new Hero(\"Bran\", 3) and call describe() on each.",
            program("// Write the Hero class with a constructor here", "", "public class Main {", "    public static void main(String[] args) {", "        // Create the heroes with the constructor", "    }", "}"),
            program("class Pet {", "    String name;", "", "    Pet(String name) {", "        this.name = name;", "    }", "}", "", "public class Main {", "    public static void main(String[] args) {",
                    "        Pet p = new Pet(\"Mimi\");", "        System.out.println(p.name);", "    }", "}"),
            lines("Hero Aria, level 5", "Hero Bran, level 3"), XpReward.CODING_MEDIUM,
            CodingChallenge.hints("The constructor has no return type: Hero(String name, int level) { ... }",
                "Inside it: this.name = name; this.level = level;",
                "describe(): System.out.println(\"Hero \" + name + \", level \" + level);",
                "In main: Hero a = new Hero(\"Aria\", 5); then a.describe();"),
            basics(
                concept("Has a Hero class", "class\\s+Hero\\s*\\{", "Write: class Hero {"),
                concept("Has the constructor", "\\bHero\\s*\\(\\s*String\\s+\\w+\\s*,\\s*int\\s+\\w+\\s*\\)\\s*\\{", "Write: Hero(String name, int level) {"),
                concept("Uses this in the constructor", "(this\\.\\w+\\s*=\\s*\\w+\\s*;[\\s\\S]*?){2}", "Write: this.name = name; this.level = level;"),
                concept("Creates Aria with the constructor", "new\\s+Hero\\s*\\(\\s*\"Aria\"\\s*,\\s*5\\s*\\)", "Write: new Hero(\"Aria\", 5)"),
                concept("Creates Bran with the constructor", "new\\s+Hero\\s*\\(\\s*\"Bran\"\\s*,\\s*3\\s*\\)", "Write: new Hero(\"Bran\", 3)"),
                forbid(CodingChallenge.Category.CONCEPT, "Does not set fields by hand", "\\b(?!this\\b)\\w+\\.(name|level)\\s*=[^=]", "Let the constructor set the fields - do not write a.name = ... in main."),
                outputLine("Hero Aria, level 5"), outputLine("Hero Bran, level 3"),
                complete("Calls describe() twice", "(\\.describe\\s*\\(\\s*\\)\\s*;[\\s\\S]*?){2}", "Call describe() on both heroes.")),
            program("class Hero {", "    String name;", "    int level;", "", "    Hero(String name, int level) {", "        this.name = name;", "        this.level = level;", "    }", "",
                    "    void describe() {", "        System.out.println(\"Hero \" + name + \", level \" + level);", "    }", "}", "",
                    "public class Main {", "    public static void main(String[] args) {", "        Hero a = new Hero(\"Aria\", 5);", "        Hero b = new Hero(\"Bran\", 3);", "        a.describe();", "        b.describe();", "    }", "}"));
        return new QuestContent(lesson, checkpoint, quiz, challenge);
    }

    // ------------------------------------------------------------------ Quest 23

    private static QuestContent encapsulationVault() {
        Lesson lesson = new Lesson("The Encapsulation Vault",
            new LessonPage("Protecting your data",
                "Encapsulation means hiding the inside of an object and allowing access only through safe doors. If anyone could write hero.health = -9999, the object could break. "
                + "Think of a bank vault: you do not reach into it, you ask the clerk."),
            new LessonPage("Access modifiers",
                "An access modifier decides who may use a field or method:\npublic - everyone\nprivate - only code inside the same class\nprotected - the class and its subclasses (and the same package)\n"
                + "Rule of thumb: make fields private and methods public.",
                lines("class Account {", "    private int gold;   // hidden from the outside", "}")),
            new LessonPage("Getters and setters",
                "Because a private field cannot be reached from outside, you add public methods: a getter returns the value (getGold) and a setter changes it (setGold). By convention they are named get... and set...",
                lines("class Account {", "    private int gold;", "", "    public int getGold() {", "        return gold;", "    }", "", "    public void setGold(int gold) {", "        this.gold = gold;", "    }", "}")),
            new LessonPage("Validation",
                "The real power of a setter is that it can check the new value before accepting it. That keeps the object always in a valid state.",
                lines("public void setGold(int gold) {", "    if (gold >= 0) {", "        this.gold = gold;", "    }", "}", "", "// acc.setGold(-10) is simply ignored")));

        Quiz checkpoint = checkpoint(
            mc("Who can use a private field?", "Only code inside the same class.", "Only code inside the same class", "Everyone", "Only the main method", "Nobody"),
            tf("A getter is a method that returns the value of a private field.", true, "For example getGold() returns gold."),
            fill("Complete the getter:\nprivate int gold;\npublic int ____() {\n    return gold;\n}", "By convention getters are called get + FieldName.", "getGold"),
            mc("Why is a setter useful?", "A setter can check the new value before accepting it.", "It can validate the new value", "It makes the field public", "It deletes the field", "It speeds up the program"));

        Quiz quiz = quiz(
            mc(lines("What does this code print?", "class Account {", "    private int gold = 10;", "    public void setGold(int g) { if (g >= 0) { gold = g; } }", "    public int getGold() { return gold; }", "}",
                    "Account a = new Account(); a.setGold(-5); System.out.println(a.getGold());"), "-5 is rejected by the check, so gold stays 10.", "10", "-5", "0", "An error"),
            err(lines("What is wrong with this code in main?", "Account a = new Account();", "a.gold = 5;   // gold is declared private"), "A private field cannot be used outside its class.",
                "gold is private to the Account class", "Account must be lowercase", "5 is not allowed", "Nothing is wrong"),
            tf("Making every field public is the best way to protect data.", false, "Private fields with getters and setters protect data."),
            fill("Complete the field declaration:\n____ int gold;   // hidden from other classes", "private hides the field.", "private"),
            arrange("Put the lines in the right order.", "Private field first, then the getter.",
                "private int gold;", "public int getGold() {", "    return gold;", "}"));

        CodingChallenge challenge = new CodingChallenge(Language.JAVA, "Gold Vault",
            "Protect a field with private, a getter and a validating setter.",
            "Write class Account with private int gold, a public int getGold() and a public void setGold(int gold) that only accepts values that are 0 or more. "
            + "In main create an Account, call setGold(50) and print Gold: with getGold(), then setGold(-10) and print again, then setGold(80) and print again.",
            program("// Write the Account class here", "", "public class Main {", "    public static void main(String[] args) {", "        // Use the setter and the getter", "    }", "}"),
            program("class Lamp {", "    private boolean on;", "", "    public boolean isOn() {", "        return on;", "    }", "", "    public void setOn(boolean on) {", "        this.on = on;", "    }", "}", "",
                    "public class Main {", "    public static void main(String[] args) {", "        Lamp l = new Lamp();", "        l.setOn(true);", "        System.out.println(l.isOn());", "    }", "}"),
            lines("Gold: 50", "Gold: 50", "Gold: 80"), XpReward.CODING_MEDIUM,
            CodingChallenge.hints("The field: private int gold;",
                "The getter: public int getGold() { return gold; }",
                "The setter checks first: public void setGold(int gold) { if (gold >= 0) { this.gold = gold; } }",
                "In main use only the methods: acc.setGold(50); System.out.println(\"Gold: \" + acc.getGold());"),
            basics(
                concept("Has a private gold field", "private\\s+int\\s+gold\\s*;", "Write: private int gold;"),
                concept("Has the getter", "public\\s+int\\s+getGold\\s*\\(\\s*\\)", "Write: public int getGold() {"),
                concept("Has the setter", "public\\s+void\\s+setGold\\s*\\(\\s*int\\s+\\w+\\s*\\)", "Write: public void setGold(int gold) {"),
                concept("The setter checks the value", "setGold\\s*\\(\\s*int\\s+\\w+\\s*\\)\\s*\\{[^}]*if\\s*\\(", "Put an if inside setGold to reject negative values."),
                forbid(CodingChallenge.Category.CONCEPT, "Never touches gold from outside", "\\b(?!this\\b)\\w+\\.gold\\b", "Outside the class use getGold() and setGold(), not account.gold."),
                outputLine("Gold: 80"),
                outputRegex("Gold stays 50 after the bad value", "Gold: 50\\nGold: 50\\nGold: 80", "Expected: Gold: 50, Gold: 50 (the -10 is rejected), Gold: 80"),
                complete("Calls the setter three times", "(\\.setGold\\s*\\([^)]*\\)\\s*;[\\s\\S]*?){3}", "Call setGold(50), setGold(-10) and setGold(80).")),
            program("class Account {", "    private int gold;", "", "    public int getGold() {", "        return gold;", "    }", "", "    public void setGold(int gold) {", "        if (gold >= 0) {",
                    "            this.gold = gold;", "        }", "    }", "}", "", "public class Main {", "    public static void main(String[] args) {", "        Account acc = new Account();",
                    "        acc.setGold(50);", "        System.out.println(\"Gold: \" + acc.getGold());", "        acc.setGold(-10);", "        System.out.println(\"Gold: \" + acc.getGold());",
                    "        acc.setGold(80);", "        System.out.println(\"Gold: \" + acc.getGold());", "    }", "}"));
        return new QuestContent(lesson, checkpoint, quiz, challenge);
    }

    // ------------------------------------------------------------------ Quest 24

    private static QuestContent inheritanceKingdom() {
        Lesson lesson = new Lesson("The Inheritance Kingdom",
            new LessonPage("Reusing a class",
                "Inheritance lets a new class take over everything from an existing class and add its own things. The existing class is the superclass (parent), the new one is the subclass (child). "
                + "A Dragon IS A Monster, so it can reuse what every Monster has.",
                lines("class Monster {", "    void attack() {", "        System.out.println(\"The monster attacks!\");", "    }", "}", "", "class Dragon extends Monster {", "    // a Dragon already has attack()", "}")),
            new LessonPage("Overriding",
                "A subclass may replace an inherited method with its own version. This is called overriding. Write the same method signature; the annotation @Override asks the compiler to check that you really override something.",
                lines("class Dragon extends Monster {", "    @Override", "    void attack() {", "        System.out.println(\"The dragon breathes fire!\");", "    }", "}")),
            new LessonPage("super",
                "super means 'the parent'. Use super(...) in a constructor to run the parent's constructor, or super.method() to call the parent's version of an overridden method.",
                lines("class Dragon extends Monster {", "    @Override", "    void attack() {", "        super.attack();   // the monster attack first", "        System.out.println(\"...and fire!\");", "    }", "}")),
            new LessonPage("Polymorphism",
                "Polymorphism ('many forms') means a variable of the parent type can hold any child object, and Java runs the version of the method that belongs to the REAL object. This lets you handle different monsters with the same code.",
                lines("Monster m = new Dragon();", "m.attack();   // The dragon breathes fire!", "", "Monster[] all = {new Monster(), new Dragon()};", "for (Monster x : all) {", "    x.attack();   // each one attacks in its own way", "}")));

        Quiz checkpoint = checkpoint(
            mc("Which keyword makes a class inherit from another class?", "extends creates a subclass.", "extends", "implements", "inherits", "super"),
            tf("A subclass can override a method that it inherited.", true, "Overriding replaces the parent's version."),
            fill("Complete the class header:\nclass Dragon ____ Monster {", "A subclass extends its superclass.", "extends"),
            mc("What is polymorphism?", "One parent-type variable can hold different child objects, and each behaves in its own way.", "One type, many forms of behaviour", "A method with no body", "A private field", "A loop inside a loop"));

        Quiz quiz = quiz(
            mc(lines("What does this code print?", "class Monster { void attack() { System.out.println(\"Monster\"); } }", "class Dragon extends Monster {", "    void attack() { System.out.println(\"Dragon\"); }", "}",
                    "Monster m = new Dragon();", "m.attack();"), "Java runs the version of the real object, a Dragon.", "Dragon", "Monster", "Both", "An error"),
            err(lines("What is wrong with this line?", "class Dragon extend Monster {"), "The keyword is extends, with an s.",
                "The keyword must be extends", "Dragon must be lowercase", "Monster is not a class name", "Nothing is wrong"),
            tf("Every Dragon (a subclass of Monster) is also a Monster.", true, "A subclass object can be used wherever the parent type is expected."),
            fill("To call the parent's version of a method you write ____.attack();", "super refers to the parent class.", "super"),
            arrange("Put the lines in the right order.", "The parent class first, then the child.",
                "class Monster {", "    void attack() { System.out.println(\"Monster attacks\"); }", "}", "class Dragon extends Monster { }"));

        CodingChallenge challenge = new CodingChallenge(Language.JAVA, "Monster Family",
            "Use inheritance and polymorphism.",
            "Write class Monster with void attack() that prints  The monster attacks!  Then write class Dragon extends Monster and class Slime extends Monster, each overriding attack(): "
            + "The dragon breathes fire!  and  The slime splashes!  In main create a Monster[] holding a Monster, a Dragon and a Slime, and call attack() on each one in a loop.",
            program("// Write Monster, Dragon and Slime here", "", "public class Main {", "    public static void main(String[] args) {", "        // Put the three monsters in an array and attack with each", "    }", "}"),
            program("class Animal {", "    void speak() {", "        System.out.println(\"...\");", "    }", "}", "", "class Dog extends Animal {", "    @Override", "    void speak() {", "        System.out.println(\"Woof!\");", "    }", "}", "",
                    "public class Main {", "    public static void main(String[] args) {", "        Animal a = new Dog();", "        a.speak();", "    }", "}"),
            lines("The monster attacks!", "The dragon breathes fire!", "The slime splashes!"), XpReward.CODING_HARD,
            CodingChallenge.hints("Start with class Monster { void attack() { ... } }",
                "A child class: class Dragon extends Monster { @Override void attack() { ... } }  - do the same for Slime.",
                "In main: Monster[] monsters = { new Monster(), new Dragon(), new Slime() };",
                "Loop over the array: for (Monster m : monsters) { m.attack(); }"),
            basics(
                concept("Has the Monster class", "class\\s+Monster\\s*\\{", "Write: class Monster {"),
                concept("Dragon extends Monster", "class\\s+Dragon\\s+extends\\s+Monster", "Write: class Dragon extends Monster {"),
                concept("Slime extends Monster", "class\\s+Slime\\s+extends\\s+Monster", "Write: class Slime extends Monster {"),
                concept("Every class has its own attack()", "(void\\s+attack\\s*\\(\\s*\\)[\\s\\S]*?){3}", "Monster, Dragon and Slime each need their own void attack()."),
                concept("Uses a Monster variable for different objects", "Monster\\s*(\\[\\s*\\])?\\s+\\w+\\s*(=|:)", "Store the objects in a Monster array: Monster[] monsters = {...};"),
                outputRegex("All three attacks in order", "The monster attacks!\\nThe dragon breathes fire!\\nThe slime splashes!", "Expected: The monster attacks! / The dragon breathes fire! / The slime splashes!"),
                outputLine("The dragon breathes fire!"),
                complete("Creates three objects and loops", "(new\\s+(Monster|Dragon|Slime)\\s*\\(\\s*\\)[\\s\\S]*?){3}[\\s\\S]*(for|while)\\s*\\(", "Create the three monsters with new and attack in a loop.")),
            program("class Monster {", "    void attack() {", "        System.out.println(\"The monster attacks!\");", "    }", "}", "", "class Dragon extends Monster {", "    @Override", "    void attack() {",
                    "        System.out.println(\"The dragon breathes fire!\");", "    }", "}", "", "class Slime extends Monster {", "    @Override", "    void attack() {",
                    "        System.out.println(\"The slime splashes!\");", "    }", "}", "", "public class Main {", "    public static void main(String[] args) {",
                    "        Monster[] monsters = {new Monster(), new Dragon(), new Slime()};", "        for (Monster m : monsters) {", "            m.attack();", "        }", "    }", "}"));
        return new QuestContent(lesson, checkpoint, quiz, challenge);
    }

    // ------------------------------------------------------------------ Quest 25

    private static QuestContent finalSpell() {
        Lesson lesson = new Lesson("The Final Spell",
            new LessonPage("Abstraction",
                "Abstraction means showing WHAT something does and hiding HOW. You drive a car without knowing the engine. In Java, abstract classes and interfaces describe what a thing can do and leave the details to the classes that use them."),
            new LessonPage("Abstract classes",
                "An abstract class is an unfinished parent. It can have normal methods and abstract methods - methods with a header but no body. You cannot create an object of an abstract class; a subclass must fill in the missing methods.",
                lines("abstract class Spell {", "    abstract void cast();   // no body", "", "    void info() {", "        System.out.println(\"A spell\");", "    }", "}", "",
                      "class Fireball extends Spell {", "    void cast() {", "        System.out.println(\"Fireball!\");", "    }", "}")),
            new LessonPage("Interfaces",
                "An interface is a pure contract: a list of methods (without bodies) that a class promises to provide. A class signs the contract with implements. A class can extend only ONE parent class, but it can implement MANY interfaces.",
                lines("interface Castable {", "    void cast();", "}", "", "class Fireball implements Castable {", "    public void cast() {", "        System.out.println(\"Fireball burns!\");", "    }", "}")),
            new LessonPage("Why interfaces?",
                "Code that only knows the interface works with any class that implements it. That makes programs flexible: you can add a new spell later without changing the code that casts spells.",
                lines("Castable c = new Fireball();", "c.cast();", "", "// later: Castable c = new Icebolt(); - the same code works")),
            new LessonPage("The four pillars",
                "You have now met all four pillars of OOP: encapsulation (hide data), inheritance (reuse), polymorphism (many forms) and abstraction (show only what matters). Together they let you build big programs from small, well-behaved objects."));

        Quiz checkpoint = checkpoint(
            mc("What is an abstract method?", "It has a header but no body; subclasses must provide the body.", "A method header without a body", "A method that is private", "A method that never runs", "A method with two return types"),
            tf("You can create an object of an abstract class with new.", false, "An abstract class is unfinished, so it cannot be instantiated."),
            fill("Complete the class header:\nclass Fireball ____ Castable {", "A class signs an interface contract with implements.", "implements"),
            mc("What does an interface contain (in its basic form)?", "Method headers that implementing classes must provide.", "Method headers without bodies", "Only private fields", "Constructors", "The main method"));

        Quiz quiz = quiz(
            mc(lines("What does this code print?", "interface Castable { void cast(); }", "class Fireball implements Castable {", "    public void cast() { System.out.println(\"Burn\"); }", "}",
                    "Castable c = new Fireball();", "c.cast();"), "The Fireball object provides the cast method.", "Burn", "Castable", "Nothing", "An error"),
            err(lines("What is wrong with this code?", "abstract class Spell { }", "Spell s = new Spell();"), "An abstract class cannot be instantiated.",
                "An abstract class cannot be instantiated", "Spell must be lowercase", "abstract must come after the name", "Nothing is wrong"),
            tf("A class can implement more than one interface.", true, "Separate the interfaces with commas."),
            fill("A class that cannot be instantiated and may contain unfinished methods is called ____ .", "That is an abstract class.", "abstract"),
            arrange("Put the lines in the right order.", "The interface first, then the class that implements it.",
                "interface Castable {", "    void cast();", "}", "class Fireball implements Castable { }"));

        CodingChallenge challenge = new CodingChallenge(Language.JAVA, "Spellbook",
            "Write an interface and two classes that implement it.",
            "Write interface Castable with the method void cast(). Write class Fireball and class Icebolt, both implementing Castable: Fireball prints  Fireball burns the enemy!  and Icebolt prints  Icebolt freezes the enemy!  "
            + "(remember: public void cast()). In main store both objects in Castable variables (an array is fine) and call cast() on each.",
            program("// Write the interface and the two classes here", "", "public class Main {", "    public static void main(String[] args) {", "        // Cast both spells", "    }", "}"),
            program("interface Greeter {", "    void greet();", "}", "", "class Friendly implements Greeter {", "    public void greet() {", "        System.out.println(\"Hi!\");", "    }", "}", "",
                    "public class Main {", "    public static void main(String[] args) {", "        Greeter g = new Friendly();", "        g.greet();", "    }", "}"),
            lines("Fireball burns the enemy!", "Icebolt freezes the enemy!"), XpReward.CODING_HARD,
            CodingChallenge.hints("The contract: interface Castable { void cast(); }",
                "Each class signs it: class Fireball implements Castable { public void cast() { ... } }",
                "Methods that implement an interface method must be public.",
                "In main: Castable[] spells = {new Fireball(), new Icebolt()}; then loop and call spell.cast();"),
            basics(
                concept("Declares the interface", "interface\\s+Castable\\s*\\{", "Write: interface Castable {"),
                concept("The interface has cast()", "void\\s+cast\\s*\\(\\s*\\)\\s*;", "Inside the interface write: void cast();"),
                concept("Fireball implements Castable", "class\\s+Fireball\\s+implements\\s+Castable", "Write: class Fireball implements Castable {"),
                concept("Icebolt implements Castable", "class\\s+Icebolt\\s+implements\\s+Castable", "Write: class Icebolt implements Castable {"),
                concept("Uses the interface as a type", "Castable\\s*(\\[\\s*\\])?\\s+\\w+\\s*(=|:)", "Store the spells in a Castable variable or array."),
                outputRegex("Both spells are cast", "Fireball burns the enemy!\\nIcebolt freezes the enemy!", "Expected: Fireball burns the enemy! then Icebolt freezes the enemy!"),
                complete("Both classes define public void cast()", "(public\\s+void\\s+cast\\s*\\(\\s*\\)\\s*\\{[\\s\\S]*?){2}", "Write public void cast() { ... } in both classes.")),
            program("interface Castable {", "    void cast();", "}", "", "class Fireball implements Castable {", "    public void cast() {", "        System.out.println(\"Fireball burns the enemy!\");", "    }", "}", "",
                    "class Icebolt implements Castable {", "    public void cast() {", "        System.out.println(\"Icebolt freezes the enemy!\");", "    }", "}", "",
                    "public class Main {", "    public static void main(String[] args) {", "        Castable[] spells = {new Fireball(), new Icebolt()};", "        for (Castable spell : spells) {", "            spell.cast();", "        }", "    }", "}"));
        return new QuestContent(lesson, checkpoint, quiz, challenge);
    }

    // ------------------------------------------------------------------ Boss

    private static BossBattle overlordOfObjects() {
        List<String> intro = Arrays.asList(
            "MWAHAHAHA! I am The Overlord of Objects, master of every class in this citadel!",
            "Build me a mini RPG: a Character base class and three subclasses - Warrior, Mage and Archer - with constructors, private fields with getters, and a different attack for each.",
            "Then simulate a battle against a boss. Use inheritance, encapsulation and polymorphism. Only a true OOP master can defeat me!");
        CodingChallenge challenge = new CodingChallenge(Language.JAVA, "Mini RPG",
            "Create a mini RPG system with a Character base class, Warrior, Mage, and Archer subclasses, constructors, encapsulation, different attacks, and battle simulation.",
            "Write class Character with private fields name and health, a constructor Character(String name, int health), getters getName() and getHealth(), takeDamage(int amount), isAlive() and a basic attack(Character target). "
            + "Write Warrior, Mage and Archer extending Character: each has a constructor that calls super(name, health) and OVERRIDES attack(target) with its own message and damage. "
            + "In main put a Warrior, a Mage and an Archer in a Character[] team, let each attack a boss Character with 70 health, print the boss's health after every attack and finish with a message about who won.",
            program("// Mini RPG: Character, Warrior, Mage, Archer", "", "public class Main {", "    public static void main(String[] args) {", "        // Build the team and simulate the battle", "    }", "}"),
            program("class Pet {", "    private String name;", "", "    public Pet(String name) {", "        this.name = name;", "    }", "", "    public String getName() {", "        return name;", "    }", "}", "",
                    "public class Main {", "    public static void main(String[] args) {", "        Pet p = new Pet(\"Mimi\");", "        System.out.println(p.getName());", "    }", "}"),
            lines("Thor slashes Overlord for 20!", "Overlord health: 50", "Merlin casts a fireball at Overlord for 30!", "Overlord health: 20", "Robin shoots Overlord for 25!",
                  "Overlord health: 0", "The team wins!"), XpReward.CODING_HARD,
            CodingChallenge.hints("Start with the base class: private String name; private int health; a constructor and the getters.",
                "Each subclass: class Warrior extends Character { Warrior(String name) { super(name, 100); } @Override void attack(Character target) { ... } }",
                "An attack prints a message with getName() and calls target.takeDamage(20) (30 for the Mage, 25 for the Archer).",
                "In main: Character[] team = {new Warrior(\"Thor\"), new Mage(\"Merlin\"), new Archer(\"Robin\")}; loop over it and let every hero attack the boss.",
                "Finish with if (!boss.isAlive()) { print The team wins! } else { print the boss survives }"),
            basics(
                concept("Has the base class Character", "class\\s+Character\\s*\\{", "Write: class Character {"),
                concept("Warrior extends Character", "class\\s+Warrior\\s+extends\\s+Character", "Write: class Warrior extends Character {"),
                concept("Mage extends Character", "class\\s+Mage\\s+extends\\s+Character", "Write: class Mage extends Character {"),
                concept("Archer extends Character", "class\\s+Archer\\s+extends\\s+Character", "Write: class Archer extends Character {"),
                concept("Fields are private (encapsulation)", "(private\\s+\\w+\\s+\\w+\\s*;[\\s\\S]*?){2}", "Make name and health private."),
                concept("Has getters", "public\\s+\\w+\\s+get\\w+\\s*\\(\\s*\\)", "Add public getters such as getName() and getHealth()."),
                concept("Subclasses call super(...)", "super\\s*\\(", "Use super(name, health) in the subclass constructors."),
                concept("Every class has its own attack", "(void\\s+attack\\s*\\([^)]*\\)[\\s\\S]*?){4}", "Character, Warrior, Mage and Archer each need an attack method."),
                concept("Uses polymorphism with a Character array or variable", "Character\\s*(\\[\\s*\\])?\\s+\\w+\\s*(=|:)", "Store the heroes in a Character[] and call attack on each."),
                concept("Uses a loop for the battle", "(for|while)\\s*\\(", "Loop over the team."),
                outputRegex("Shows the boss's health", "[Hh]ealth[^\\n]*\\d", "Print the health after each attack."),
                outputRegex("At least three attacks", "([^\\n]*\\n){6}", "Each of the three heroes attacks and the health is printed."),
                outputRegex("Announces the result", "(?i)(win|defeated|survives|victory|lose)", "Finish with a message about who won."),
                complete("Has the takeDamage and isAlive methods", "takeDamage\\s*\\([\\s\\S]*isAlive\\s*\\(|isAlive\\s*\\([\\s\\S]*takeDamage\\s*\\(", "Add takeDamage(int amount) and isAlive() to Character.")),
            program("class Character {", "    private String name;", "    private int health;", "", "    public Character(String name, int health) {", "        this.name = name;", "        this.health = health;", "    }", "",
                    "    public String getName() {", "        return name;", "    }", "", "    public int getHealth() {", "        return health;", "    }", "", "    public void takeDamage(int amount) {",
                    "        health -= amount;", "        if (health < 0) {", "            health = 0;", "        }", "    }", "", "    public boolean isAlive() {", "        return health > 0;", "    }", "",
                    "    public void attack(Character target) {", "        System.out.println(name + \" attacks \" + target.getName() + \" for 5!\");", "        target.takeDamage(5);", "    }", "}", "",
                    "class Warrior extends Character {", "    public Warrior(String name) {", "        super(name, 100);", "    }", "", "    @Override", "    public void attack(Character target) {",
                    "        System.out.println(getName() + \" slashes \" + target.getName() + \" for 20!\");", "        target.takeDamage(20);", "    }", "}", "",
                    "class Mage extends Character {", "    public Mage(String name) {", "        super(name, 70);", "    }", "", "    @Override", "    public void attack(Character target) {",
                    "        System.out.println(getName() + \" casts a fireball at \" + target.getName() + \" for 30!\");", "        target.takeDamage(30);", "    }", "}", "",
                    "class Archer extends Character {", "    public Archer(String name) {", "        super(name, 80);", "    }", "", "    @Override", "    public void attack(Character target) {",
                    "        System.out.println(getName() + \" shoots \" + target.getName() + \" for 25!\");", "        target.takeDamage(25);", "    }", "}", "",
                    "public class Main {", "    public static void main(String[] args) {", "        Character[] team = {new Warrior(\"Thor\"), new Mage(\"Merlin\"), new Archer(\"Robin\")};",
                    "        Character boss = new Character(\"Overlord\", 70);", "        for (Character hero : team) {", "            hero.attack(boss);",
                    "            System.out.println(boss.getName() + \" health: \" + boss.getHealth());", "        }", "        if (!boss.isAlive()) {", "            System.out.println(\"The team wins!\");",
                    "        } else {", "            System.out.println(\"The Overlord survives...\");", "        }", "    }", "}"));
        return new BossBattle(TrackType.JAVA, 5, BossType.OVERLORD_OF_OBJECTS, intro, challenge);
    }
}
