package mindmaze.learning;

import java.awt.Color;

// FOUR PROGRAMMING TRACKS
public enum TrackType {

    JAVA("JAVA KINGDOM", "Java", "The Kingdom of Object-Oriented Magic",
            "Castles & dungeons. Learn Java and OOP.",
            new Color(0xE8892B), new Color(0xFFD45E), new Color(0x5A2E12)),
    PYTHON("PYTHON ISLES", "Python", "The Enchanted Forest of Automation",
            "Floating forests. Learn Python basics.",
            new Color(0x4ECB71), new Color(0xF5D94A), new Color(0x14472A)),
    CPP("C++ WILDLANDS", "C++", "The Iron Fortress of Logic",
            "Iron mines & forts. Learn C++, pointers.",
            new Color(0x7A8BA8), new Color(0xFF7A2F), new Color(0x2A3140)),
    FRONTEND("FRONTEND REALM", "HTML/CSS", "The Digital Kingdom",
            "Neon cyber city. Build HTML & CSS pages.",
            new Color(0x25F2FF), new Color(0xFF3DF0), new Color(0x0E1030));

    private final String displayName;
    private final String languageName;
    private final String subtitle;
    private final String description;
    private final Color primary;
    private final Color secondary;
    private final Color dark;

    TrackType(String displayName, String languageName, String subtitle, String description,
              Color primary, Color secondary, Color dark) {
        this.displayName = displayName;
        this.languageName = languageName;
        this.subtitle = subtitle;
        this.description = description;
        this.primary = primary;
        this.secondary = secondary;
        this.dark = dark;
    }

    public String getDisplayName() { return displayName; }
    public String getLanguageName() { return languageName; }
    public String getSubtitle() { return subtitle; }
    public String getDescription() { return description; }
    public Color getPrimary() { return primary; }
    public Color getSecondary() { return secondary; }
    public Color getDark() { return dark; }

    public boolean isPlayable() { return ContentLibrary.isCurriculumComplete(this); }

    public static TrackType fromSaveName(String text) {
        for (TrackType t : values()) {
            if (t.name().equals(text)) {
                return t;
            }
        }
        return null;
    }
}
