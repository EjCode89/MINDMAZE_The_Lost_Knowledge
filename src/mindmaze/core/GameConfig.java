package mindmaze.core;

import java.awt.Color;
import java.awt.Font;

// CONFIGURATION CONSTANTS
public final class GameConfig {

    private GameConfig() { }

    // 480x270
    public static final int WIDTH = 480;
    public static final int HEIGHT = 270;
    public static final int TILE = 16;
    public static final int FRAME_DELAY_MS = 25;          // ~40 frames per second 
    public static final int MAX_NAME_LENGTH = 12;

    public static final String GAME_TITLE = "MIND MAZE";
    public static final String GAME_SUBTITLE = "THE LOST KNOWLEDGE";

    // ----- color palette -----
    public static final Color INK = new Color(0x14102A);
    public static final Color NIGHT = new Color(0x2B1F4E);
    public static final Color PURPLE = new Color(0x5B3FA0);
    public static final Color LAVENDER = new Color(0xB9A4FF);
    public static final Color GOLD = new Color(0xFFD45E);
    public static final Color ORANGE = new Color(0xFF9B3D);
    public static final Color CREAM = new Color(0xFFF4D6);
    public static final Color RED = new Color(0xE0485A);
    public static final Color GREEN = new Color(0x58C764);
    public static final Color DARK_GREEN = new Color(0x2F7D46);
    public static final Color GRAY = new Color(0x8D8AA0);

    // ----- fonts -----
    public static final Font FONT_SMALL = new Font(Font.MONOSPACED, Font.BOLD, 9);
    public static final Font FONT_BODY = new Font(Font.MONOSPACED, Font.BOLD, 11);
    public static final Font FONT_HEADING = new Font(Font.MONOSPACED, Font.BOLD, 15);
    public static final Font FONT_TITLE = new Font(Font.MONOSPACED, Font.BOLD, 38);
}
