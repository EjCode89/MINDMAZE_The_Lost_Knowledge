# MIND MAZE: THE LOST KNOWLEDGE
**A Java-Based 2D Educational Adventure RPG**

## 1. Project Title

**Mind Maze: An Interactive Programming and Learning Game**

## 2. Project Description

Mind Maze: The Lost Knowledge is a Java-based 2D pixel-art educational adventure Role-Play Game (RPG) designed to help beginner programming students learn and practice Java programming fundamentals through gameplay and learning activities.

The game transforms programming lessons into an interactive pixel-art adventure. Players complete educational quests that include lessons, quizzes, coding challenges, and boss battles, earning rewards such as XP, items, and achievements while learning. The game encourages continuous practice through hints, retries, and feedback without heavy penalties for mistakes.

The application is developed in Java, a language commonly used in introductory programming and object-oriented programming (OOP) courses. Using Java's Swing and Java2D libraries, the game demonstrates the same OOP concepts it teaches, making it a suitable project for an OOP 101 course.

Currently, the Java Kingdom is the fully developed learning track, with five levels, twenty-five quests, and five boss assessments. The Python Isles, C++ Wildlands, and Frontend Realm are included as selectable track options for future expansion.

## 3. Problem Being Addressed

Learning programming can be difficult for beginners because they must understand abstract concepts, follow strict syntax rules, and handle confusing error messages that may reduce motivation. Traditional teaching methods are often passive and may not provide enough opportunities for hands-on practice and immediate feedback.

Mind Maze: The Lost Knowledge addresses these challenges by transforming programming lessons into an interactive pixel-art adventure game. Players complete educational quests that include lessons, quizzes, coding challenges, and boss battles, earning rewards such as XP, items, and achievements while learning. The game encourages continuous practice through hints, retries, and feedback without heavy penalties for mistakes.

## 4. Project Objectives

### General Objective

To develop a Java-based 2D pixel art educational adventure Role Play Game (RPG) that helps beginner programming students learn and practice Java programming fundamentals through gameplay and learning activities.

### Specific Objectives

The project aims to:
1. To develop an interactive Java-based RPG learning application that teaches Java programming concepts through quests, lessons, coding challenges, and an explorable pixel-art world.

2. To assess and enhance students' understanding of programming fundamentals and object-oriented programming through quizzes, knowledge checkpoints, boss battles, immediate feedback, and unlimited retries.

3. Apply Object-Oriented Programming (OOP) principles developing the game while integrating problem-solving activities that promote critical thinking, logical reasoning, and decision-making skills through a challenging, educational, and entertaining experience.

## 5. Target Users

- **IT/CS Students** - Students can use Mind Maze to practice their problem-solving and logical thinking skills. They can explore the maze, answer questions, solve puzzles, and make decisions to reach the exit.

- **Casual Gamers** - Casual gamers can play Mind Maze for fun and entertainment. They can explore different maze paths, solve simple challenges, collect points, and finish different levels.

- **Beginner Programmers** - Start from the basics of Java, progress level by level at their own pace, and use hints and retries to learn from mistakes without pressure.

## 6. Main Features

- **Main Menu and Character Selection** – Provides the main menu where players can start a new game, continue saved progress, access the settings, and exit. Players can enter their name and select their own character.
- **Interactive 2D Adventure World** – Allows players to explore the game's pixelated environment, move around using keyboard controls, and interact with NPCs and different levels.
- **Java Learning Quests** – Provides five learning levels containing lessons, knowledge checkpoints, quizzes, and coding challenges covering Java programming fundamentals and OOP concepts.
- **Boss Battles and Level Progression** – Features boss assessments at the end of each level. Players must complete the required quests and defeat the boss to progress the roadmap and unlock the next level.
- **Rewards and Achievements** – Rewards players with experience points as they level up, receive inventory rewards, and earn achievements for completing learning activities and challenges.
- **Save and Load System** – Saves and loads the player's game progress, including character information, completed quests, inventory, achievements, and settings, allowing players to continue their previous game.

## 7. Technologies Used

1. **Java** - Main programming language used to develop the application.
2. **Java Swing** - Used to create the graphical user interface of the game.
3. **Java2D** - Used to render the pixel-art environment, characters, and other visual game elements.
4. **Java Collections Framework** - Uses collections such as ArrayList and Map to manage game data, learning levels, and inventory items.
5. **Java File I/O** - Used to save and load player information and game progress.
6. **Java Exception Handling** - Used to handle file-related errors and other possible runtime issues.
7. **GitHub** - Used for source code management, version control, and project collaboration.

## 8. Team Members and Roles

Team Name: ITLOGS – Innovative Thinkers for Logic-Oriented Game Solutions
Section: IT-2102
| Team Member | Assigned Role |
|---|---|
| Binay, Liyah Nicole | Documentation |
| De Mesa, Lanze Joshua Deniel | System/Design Lead |
| Magadia, Erick Jhon G. | Lead Programmer |
| Verano, Jheazell P. | Project Leader |

## 9. OOP Concepts Demonstrated

The application applies the four fundamental principles of Object-Oriented Programming through its classes, interfaces, and relationships.

### Encapsulation

Protects important game data by using private attributes and controlled access through methods. An example part is the Player class, which manages its level, XP, and health through methods such as addXp(), heal(), and takeDamage().

### Inheritance

Allows classes to reuse attributes and behaviors from parent classes. For example, Player, NPC, and Enemy inherit common properties from GameEntity, while BossEnemy inherits from Enemy.

### Polymorphism

Allows different subclasses to implement the same method in different ways. For example, different quiz question classes implement their own check() method, while different enemy types can have their own damage calculations and attack descriptions.

### Abstraction

Uses abstract classes and interfaces to hide complex structure details and processes. For example, GameEntity provides a common structure for game characters, while Saveable defines the methods required for saving and loading game data.

## 10. Instructions for Running the Program

### Prerequisites

Before running the application, make sure the following are available:

- Java Development Kit (JDK) 17 or later
- A Java-compatible development environment or terminal
- The Mind Maze project source code

### Running the Application

1. Download or clone the Mind Maze repository from GitHub.
2. Extract the project files if downloaded as a ZIP archive.
3. Open the project folder in Visual Studio Code or another Java-compatible IDE.
4. Make sure the Java Development Kit is properly installed and configured.
5. Locate the main application class: mindmaze.core.Main.
6. Open the main class and run the application using the IDE's Run command.
7. Once the application opens, the player can start a new game or continue an existing game through the main menu.

## 11. Sample Screenshots

The following screenshots show selected screens and features of Mind Maze.

### Main Menu and Character Selection

![Main Menu](screenshots/02_main_menu.png)

![Character Selection](screenshots/03_character_selection.png)

### Game World and Exploration

![Java World](screenshots/08_java_world.png)

![Quest Panel](screenshots/09_quest_panel.png)

### Learning Activities

![Lesson Screen](screenshots/13_lesson.png)

![Knowledge Checkpoint](screenshots/14_knowledge_checkpoint.png)

![Quiz Screen](screenshots/17_quiz.png)

![Coding Challenge](screenshots/20_coding_challenge.png)

### Boss Battles and Rewards

![Boss Battle](screenshots/26_boss_fight.png)

![Inventory](screenshots/29_inventory.png)

![Achievements](screenshots/30_achievements.png)

### Game Settings

![Settings](screenshots/31_settings.png)

## 12. Known Limitations

- Only the Java Kingdom is fully developed and playable in the current version.
- The Python Isles, C++ Wildlands, and Frontend Realm are included as selectable track options for future expansion but are not yet playable.
- The available learning activities focus on Java programming fundamentals and introductory Object-Oriented Programming concepts.
- The application is designed as a desktop game and requires a compatible Java environment to run.
- The game is intended as a supplementary learning tool and does not replace formal programming instruction or a complete programming course.

## 13. Future Improvements

The following improvements may be considered in future versions of Mind Maze:

- Develop the Python Isles, C++ Wildlands, and Frontend Realm with their own learning materials, quests, coding challenges, and boss assessments.
- Add more Java programming lessons and advanced programming topics.
- Introduce additional maps, characters, NPCs, enemies, and interactive environments.
- Expand the variety of quizzes, coding challenges, and problem-solving activities.
- Improve the game's visual effects, animations, and sound effects.
- Add more achievements, inventory items, and rewards to encourage continued gameplay.
- Improve the learning progress system by providing more detailed performance summaries and feedback.

## 14. Project Contributors

**Team Members:**

- Binay, Liyah Nicole 
- De Mesa, Lanze Joshua Deniel D.
- Magadia, Erick Jhon G.
- Verano, Jheazell P.




