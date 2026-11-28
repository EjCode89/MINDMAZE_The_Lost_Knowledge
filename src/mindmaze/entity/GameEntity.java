package mindmaze.entity;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.geom.Rectangle2D;

// ABSTRACT BASE CLASS FOR ALL GAME ENTITIES (HEROES, NPCS, ENEMIES)
public abstract class GameEntity {

    private String name;
    private double x;
    private double y;
    private final int footWidth;
    private final int footHeight;
    private Direction facing = Direction.DOWN;

    protected GameEntity(String name, double x, double y, int footWidth, int footHeight) {
        this.name = name;
        this.x = x;
        this.y = y;
        this.footWidth = footWidth;
        this.footHeight = footHeight;
    }

    public String getName() { return name; }
    protected void setName(String name) { this.name = name; }

    public double getX() { return x; }
    public double getY() { return y; }

    public void setPosition(double x, double y) {
        this.x = x;
        this.y = y;
    }

    public Direction getFacing() { return facing; }
    public void setFacing(Direction facing) { this.facing = facing; }
    public Rectangle2D.Double getFootprint() { return footprintAt(x, y); }

    public Rectangle2D.Double footprintAt(double px, double py) {
        return new Rectangle2D.Double(px - footWidth / 2.0, py - footHeight, footWidth, footHeight);
    }

    public double distanceTo(double otherX, double otherY) {
        return Math.hypot(otherX - x, otherY - y);
    }

    public abstract void update(double dt);
    public abstract void draw(Graphics2D g, int cameraX, int cameraY);

    // ENUMS AND INTERFACES
    public enum Direction { DOWN, UP, LEFT, RIGHT }

    // INTERFACE FOR SPRITE LOOKS (HEROES AND NPCS)
    public interface SpriteLook {
        String getSpriteId();
        Color getHair();
        Color getSkin();
        Color getTop();
        Color getBottom();
        Color getShoe();
        Color getAccent();
        int getHairStyle();
        boolean isGirl();
        Color getHat();
    }
}
