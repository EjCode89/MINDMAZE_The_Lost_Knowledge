package mindmaze.entity;

// INTERFACE FOR INTERACTABLE OBJECTS (NPCS, PORTALS, ITEMS)
public interface Interactable {

    String getPrompt();
    boolean isNear(GameEntity actor);
    void interact(GameEntity actor);
}
