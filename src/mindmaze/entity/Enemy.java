package mindmaze.entity;

import java.awt.Graphics2D;
import mindmaze.core.BossArt;
import mindmaze.learning.BossBattle.BossType;

// ENEMY BASE CLASS
public abstract class Enemy extends GameEntity {

    private final int maxHealth;
    private int health;
    private final int attackPower;

    protected Enemy(String name, int maxHealth, int attackPower) {
        super(name, 0, 0, 12, 8);
        this.maxHealth = maxHealth;
        this.health = maxHealth;
        this.attackPower = attackPower;
    }

    public int getMaxHealth() { return maxHealth; }
    public int getHealth() { return health; }
    public int getAttackPower() { return attackPower; }
    public boolean isDefeated() { return health <= 0; }

    public void takeDamage(int amount) { health = Math.max(0, health - Math.max(0, amount)); }

    public void restoreHealth() { health = maxHealth; }

    // ABSTRACT METHODS
    public abstract String getAttackText();

    // CALCULATE DAMAGE BASED ON SCORE
    public int calculateDamage(int studentScore) {
        return Math.max(1, attackPower * (100 - Math.max(0, Math.min(100, studentScore))) / 100);
    }

    @Override
    public void update(double dt) { }

    // BOSS ENEMY SUBCLASS
    public static class BossEnemy extends Enemy {

        private final BossType type;
        private double time;

        public BossEnemy(BossType type, int level) {
            super(type.getBossName(), 100, 10 + level * 4);
            this.type = type;
        }

        public BossType getType() { return type; }

        @Override
        public String getAttackText() {
            switch (type.getTemplate()) {
                case GOLEM: return getName() + " smashes the ground!";
                case SLIME: return getName() + " splashes sticky goo!";
                case DRAGON:
                case HYDRA: return getName() + " breathes a wave of fire!";
                case KNIGHT: return getName() + " swings its heavy blade!";
                case TREANT: return getName() + " lashes out with its branches!";
                case BEAST: return getName() + " charges at you!";
                default: return getName() + " casts a dark spell!";
            }
        }

        @Override
        public void update(double dt) { time += dt; }

        @Override
        public void draw(Graphics2D g, int cameraX, int cameraY) {
            BossArt.draw(g, type, (int) getX() - cameraX, (int) getY() - cameraY, 3, time, false);
        }
    }
}
