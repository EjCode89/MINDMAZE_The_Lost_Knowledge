package mindmaze.world;

import java.awt.Color;
import java.awt.Graphics2D;
import mindmaze.core.AssetManager;
import mindmaze.entity.GameEntity;
import mindmaze.entity.Interactable;

public class Portal implements Interactable {

    private static final double INTERACT_DISTANCE = 30;

    private final double x;
    private final double y;
    private final String label;
    private final Runnable onEnter;

    public Portal(double x, double y, String label, Runnable onEnter) {
        this.x = x;
        this.y = y;
        this.label = label;
        this.onEnter = onEnter;
    }

    @Override
    public String getPrompt() { return "Press E to enter the " + label; }

    @Override
    public boolean isNear(GameEntity actor) { return actor.distanceTo(x, y) < INTERACT_DISTANCE; }

    @Override
    public void interact(GameEntity actor) { onEnter.run(); }

    /** (x, y) is the pedestal; the glowing gate floats above it. */
    public void draw(Graphics2D g, int offsetX, int offsetY, double time) {
        AssetManager.getInstance().drawPortal(g, (int) x + offsetX, (int) y + offsetY - 22, time);
        for (int i = 0; i < 7; i++) {                                     // rising sparkles
            double phase = (time * 0.5 + i / 7.0) % 1.0;
            int px = (int) (x + offsetX + Math.sin(i * 2.4 + time) * 16);
            int py = (int) (y + offsetY + 6 - phase * 56);
            g.setColor(new Color(255, 255, 255, (int) (200 * (1 - phase))));
            g.fillRect(px, py, 2, 2);
        }
    }
}
