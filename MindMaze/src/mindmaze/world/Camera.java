package mindmaze.world;

import mindmaze.core.GameConfig;

// FOLLOW PLAYER'S VIEW
public class Camera {

    private double x;
    private double y;
    private final int mapWidth;
    private final int mapHeight;

    public Camera(int mapWidth, int mapHeight) {
        this.mapWidth = mapWidth;
        this.mapHeight = mapHeight;
    }

    private double clampX(double value) { return Math.max(0, Math.min(mapWidth - GameConfig.WIDTH, value)); }
    private double clampY(double value) { return Math.max(0, Math.min(mapHeight - GameConfig.HEIGHT, value)); }

    public void snapTo(double targetX, double targetY) {
        x = clampX(targetX - GameConfig.WIDTH / 2.0);
        y = clampY(targetY - GameConfig.HEIGHT / 2.0);
    }
    
    public void follow(double targetX, double targetY, double dt) {
        double smooth = Math.min(1, dt * 8);
        x += (clampX(targetX - GameConfig.WIDTH / 2.0) - x) * smooth;
        y += (clampY(targetY - GameConfig.HEIGHT / 2.0) - y) * smooth;
    }

    public int getX() { return (int) Math.round(x); }
    public int getY() { return (int) Math.round(y); }
}
