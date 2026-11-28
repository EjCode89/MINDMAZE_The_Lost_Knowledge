package mindmaze.learning;

import java.awt.Color;
import java.util.List;

/** The assessment of one level boss: a story, taunts and a coding challenge scored with the 4 criteria (20/30/30/20). */
public class BossBattle {

    private final TrackType track;
    private final int level;
    private final BossType boss;
    private final List<String> introLines;
    private final CodingChallenge challenge;

    public BossBattle(TrackType track, int level, BossType boss, List<String> introLines, CodingChallenge challenge) {
        this.track = track;
        this.level = level;
        this.boss = boss;
        this.introLines = introLines;
        this.challenge = challenge;
    }

    public TrackType getTrack() { return track; }
    public int getLevel() { return level; }
    public BossType getBoss() { return boss; }
    public List<String> getIntroLines() { return introLines; }
    public CodingChallenge getChallenge() { return challenge; }

    // BOSS TYPES
    public enum BossType {

        // ---- Java Kingdom ----
        SYNTAX_GUARDIAN("The Syntax Guardian", TrackType.JAVA, Template.GOLEM, 0x8D8AA0, 0x5E5A74, 0xC9C6D8, 0xE8892B, "{ }"),
        DATA_GOLEM("The Data Golem", TrackType.JAVA, Template.GOLEM, 0x6B8FB0, 0x44607A, 0xA6C8E6, 0x58E0FF, "int"),
        LOGIC_DRAGON("The Logic Dragon", TrackType.JAVA, Template.DRAGON, 0xB5452F, 0x7E2E20, 0xE8704F, 0xFFD45E, "if"),
        ARRAY_BEHEMOTH("The Array Behemoth", TrackType.JAVA, Template.BEAST, 0x7A5A3A, 0x4F3A24, 0xA67C52, 0xFFD45E, "[ ]"),
        OVERLORD_OF_OBJECTS("The Overlord of Objects", TrackType.JAVA, Template.OVERLORD, 0x6B4FA8, 0x3E2C70, 0x9B80E0, 0xFFD45E, "OOP");

        /** The body shape used to draw the boss. */
        public enum Template { GOLEM, SLIME, DRAGON, HYDRA, KNIGHT, TREANT, BEAST, OVERLORD }

        private final String bossName;
        private final TrackType track;
        private final Template template;
        private final Color body, dark, light, accent;
        private final String glyph;

        BossType(String bossName, TrackType track, Template template, int body, int dark, int light, int accent, String glyph) {
            this.bossName = bossName;
            this.track = track;
            this.template = template;
            this.body = new Color(body);
            this.dark = new Color(dark);
            this.light = new Color(light);
            this.accent = new Color(accent);
            this.glyph = glyph;
        }

        public String getBossName() { return bossName; }
        public TrackType getTrack() { return track; }
        public Template getTemplate() { return template; }
        public Color getBody() { return body; }
        public Color getDark() { return dark; }
        public Color getLight() { return light; }
        public Color getAccent() { return accent; }
        public String getGlyph() { return glyph; }

        /** The last boss of a track (level 5). */
        public boolean isFinalBoss() { return template == Template.OVERLORD; }

        boolean isLevelFiveBoss() {
            throw new UnsupportedOperationException("Unimplemented method 'isLevelFiveBoss'");
        }
    }
}
