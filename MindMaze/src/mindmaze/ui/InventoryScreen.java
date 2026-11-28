package mindmaze.ui;

import java.awt.Color;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.event.KeyEvent;
import java.util.List;
import mindmaze.core.AbstractScreen;
import mindmaze.core.GameConfig;
import mindmaze.core.GameRenderer;
import mindmaze.core.GameState;
import mindmaze.core.GameState.NotificationListener;
import mindmaze.core.ScreenManager;
import mindmaze.core.SoundManager;
import mindmaze.entity.Player;
import mindmaze.progress.Inventory;
import mindmaze.progress.Item;
import mindmaze.progress.Item.ItemType;
import mindmaze.progress.ItemCatalog;

/** The hero's bag: browse items by category, read their description and drink potions. */
public class InventoryScreen extends AbstractScreen {

    private static final int ROW_H = 22;
    private static final int VISIBLE_ROWS = 8;

    private final SkyBackground sky = SkyBackground.twilight();
    private final ItemType[] types = ItemType.values();
    private final Rectangle[] tabs = new Rectangle[types.length + 1];
    private final PixelButton useButton;
    private final PixelButton backButton;
    private List<Inventory.Entry> entries;
    private int tab;
    private int selected;
    private int scroll;
    private int mouseX = -1;
    private int mouseY = -1;

    public InventoryScreen(ScreenManager screens, GameState state) {
        super(screens, state);
        for (int i = 0; i < tabs.length; i++) {
            tabs[i] = new Rectangle(10 + i * 66, 40, 64, 16);
        }
        useButton = new PixelButton("USE POTION", 282, 202, 120, 22, this::useSelected).accent(GameConfig.GREEN);
        backButton = new PixelButton("BACK", 10, 246, 80, 18, screens::goBack).accent(GameConfig.RED);
    }

    @Override
    public void onEnter() { refresh(); }

    private void refresh() {
        entries = state.getInventory().getEntries(tab == 0 ? null : types[tab - 1]);
        selected = Math.max(0, Math.min(selected, entries.size() - 1));
        scroll = Math.max(0, Math.min(scroll, Math.max(0, entries.size() - VISIBLE_ROWS)));
    }

    private Item selectedItem() { return entries.isEmpty() ? null : entries.get(selected).item(); }

    private void useSelected() {
        Item item = selectedItem();
        Player player = state.getPlayer();
        if (item == null || item.getType() != ItemType.POTION) {
            return;
        }
        if (player.getHealth() >= player.getMaxHealth()) {
            screens.showMessage(NotificationListener.Kind.INFO, "Already at full health", "Save the potion for later!");
            return;
        }
        if (state.getInventory().removeOne(item.getId())) {
            player.heal(ItemCatalog.POTION_HEAL);
            SoundManager.getInstance().play(SoundManager.Sfx.CONFIRM);
            screens.showMessage(NotificationListener.Kind.SUCCESS, "+" + ItemCatalog.POTION_HEAL + " HP",
                    "Health: " + player.getHealth() + "/" + player.getMaxHealth());
            state.save();
            refresh();
        }
    }

    @Override
    public void update(double dt) {
        Item item = selectedItem();
        useButton.setEnabled(item != null && item.getType() == ItemType.POTION);
        for (PixelButton b : new PixelButton[] {useButton, backButton}) {
            b.setHovered(b.contains(mouseX, mouseY));
            b.update(dt);
        }
    }

    @Override
    public void keyPressed(int keyCode) {
        switch (keyCode) {
            case KeyEvent.VK_ESCAPE:
            case KeyEvent.VK_I:
                screens.goBack();
                break;
            case KeyEvent.VK_UP:
            case KeyEvent.VK_W:
                move(-1);
                break;
            case KeyEvent.VK_DOWN:
            case KeyEvent.VK_S:
                move(1);
                break;
            case KeyEvent.VK_LEFT:
            case KeyEvent.VK_A:
                changeTab(-1);
                break;
            case KeyEvent.VK_RIGHT:
            case KeyEvent.VK_D:
                changeTab(1);
                break;
            case KeyEvent.VK_ENTER:
            case KeyEvent.VK_E:
                useSelected();
                break;
            default:
                break;
        }
    }

    private void move(int step) {
        if (entries.isEmpty()) {
            return;
        }
        selected = Math.floorMod(selected + step, entries.size());
        if (selected < scroll) {
            scroll = selected;
        } else if (selected >= scroll + VISIBLE_ROWS) {
            scroll = selected - VISIBLE_ROWS + 1;
        }
    }

    private void changeTab(int step) {
        tab = Math.floorMod(tab + step, tabs.length);
        selected = 0;
        scroll = 0;
        refresh();
    }

    @Override
    public void mouseMoved(int x, int y) {
        mouseX = x;
        mouseY = y;
    }

    @Override
    public void mousePressed(int x, int y) {
        for (int i = 0; i < tabs.length; i++) {
            if (tabs[i].contains(x, y)) {
                tab = i;
                selected = 0;
                scroll = 0;
                refresh();
                SoundManager.getInstance().play(SoundManager.Sfx.CLICK);
                return;
            }
        }
        for (int row = 0; row < Math.min(VISIBLE_ROWS, entries.size() - scroll); row++) {
            if (new Rectangle(10, 62 + row * ROW_H, 240, ROW_H - 2).contains(x, y)) {
                selected = scroll + row;
                SoundManager.getInstance().play(SoundManager.Sfx.CLICK);
                return;
            }
        }
        if (backButton.contains(x, y)) {
            backButton.activate();
        } else if (useButton.contains(x, y) && useButton.isEnabled()) {
            useButton.activate();
        }
    }

    @Override
    public void mouseWheel(int rotation) {
        scroll = Math.max(0, Math.min(Math.max(0, entries.size() - VISIBLE_ROWS), scroll + rotation));
    }

    @Override
    public void render(Graphics2D g) {
        sky.draw(g);
        Player player = state.getPlayer();
        GameRenderer.drawOutlinedTextCentered(g, "INVENTORY", 240, 24, GameConfig.FONT_HEADING, GameConfig.GOLD, GameConfig.INK);

        // gear bonus: the best weapon and the best armor are counted automatically
        int weapon = 0;
        int armor = 0;
        for (Inventory.Entry e : state.getInventory().getEntries(null)) {
            if (e.item().getType() == ItemType.WEAPON) {
                weapon = Math.max(weapon, e.item().getPower());
            } else if (e.item().getType() == ItemType.ARMOR) {
                armor = Math.max(armor, e.item().getPower());
            }
        }
        if (player != null) {
            GameRenderer.drawText(g, "Lv " + player.getLevel() + "   HP " + player.getHealth() + "/" + player.getMaxHealth() + "   ATK " + player.getAttack()
                    + (weapon > 0 ? " (+" + weapon + ")" : "") + "   DEF " + player.getDefense() + (armor > 0 ? " (+" + armor + ")" : ""),
                    10, 35, GameConfig.FONT_SMALL, GameConfig.CREAM);
        }
        String[] labels = new String[tabs.length];
        labels[0] = "ALL";
        for (int i = 0; i < types.length; i++) {
            labels[i + 1] = types[i].getLabel().toUpperCase();
        }
        for (int i = 0; i < tabs.length; i++) {
            boolean on = i == tab;
            GameRenderer.drawPanel(g, tabs[i].x, tabs[i].y + 4, tabs[i].width, tabs[i].height, on ? new Color(0x5B3FA0) : GameConfig.NIGHT,
                    on ? GameConfig.GOLD : GameConfig.PURPLE);
            GameRenderer.drawTextCentered(g, labels[i], tabs[i].x + tabs[i].width / 2, tabs[i].y + 16, GameConfig.FONT_SMALL,
                    on ? GameConfig.GOLD : GameConfig.CREAM);
        }

        GameRenderer.drawPanel(g, 6, 58, 248, 186, GameConfig.NIGHT, GameConfig.LAVENDER);
        GameRenderer.drawPanel(g, 258, 58, 216, 186, GameConfig.NIGHT, GameConfig.LAVENDER);
        if (entries.isEmpty()) {
            FontMetrics fm = g.getFontMetrics(GameConfig.FONT_SMALL);
            int y = 100;
            for (String line : GameRenderer.wrapText(fm, "Nothing here yet. Complete quests and defeat bosses to earn items!", 220)) {
                GameRenderer.drawTextCentered(g, line, 130, y, GameConfig.FONT_SMALL, GameConfig.LAVENDER);
                y += 12;
            }
        }
        FontMetrics small = g.getFontMetrics(GameConfig.FONT_SMALL);
        for (int row = 0; row < Math.min(VISIBLE_ROWS, entries.size() - scroll); row++) {
            Inventory.Entry e = entries.get(scroll + row);
            int y = 62 + row * ROW_H;
            boolean on = scroll + row == selected;
            if (on) {
                g.setColor(new Color(0x5B3FA0));
                g.fillRect(10, y, 240, ROW_H - 2);
                g.setColor(GameConfig.GOLD);
                g.drawRect(10, y, 239, ROW_H - 3);
            }
            drawIcon(g, e.item().getType(), 16, y + 4);
            GameRenderer.drawText(g, GameRenderer.fit(small, e.item().getName(), 180), 36, y + 14, GameConfig.FONT_SMALL,
                    on ? GameConfig.GOLD : GameConfig.CREAM);
            if (e.count() > 1) {
                GameRenderer.drawTextRight(g, "x" + e.count(), 244, y + 14, GameConfig.FONT_SMALL, GameConfig.LAVENDER);
            }
        }
        Item item = selectedItem();
        if (item != null) {
            drawIcon(g, item.getType(), 268, 68);
            int y = 76;
            for (String line : GameRenderer.wrapText(g.getFontMetrics(GameConfig.FONT_BODY), item.getName(), 170)) {
                GameRenderer.drawText(g, line, 288, y, GameConfig.FONT_BODY, GameConfig.GOLD);
                y += 13;
            }
            GameRenderer.drawText(g, item.getType().getLabel(), 288, y, GameConfig.FONT_SMALL, item.getType().getColor());
            y += 18;
            for (String line : GameRenderer.wrapText(small, item.getDescription(), 196)) {
                GameRenderer.drawText(g, line, 268, y, GameConfig.FONT_SMALL, GameConfig.CREAM);
                y += 11;
            }
            if (item.getType() == ItemType.POTION) {
                useButton.draw(g);
            }
        }
        if (entries.size() > VISIBLE_ROWS) {
            GameRenderer.drawTextRight(g, "scroll for more", 246, 240, GameConfig.FONT_SMALL, GameConfig.GRAY);
        }
        backButton.draw(g);
        GameRenderer.drawText(g, "ARROWS: browse   ENTER: use   ESC: back", 100, 258, GameConfig.FONT_SMALL, GameConfig.LAVENDER);
    }

    /** A little pixel icon for each item category. */
    private void drawIcon(Graphics2D g, ItemType type, int x, int y) {
        Color c = type.getColor();
        g.setColor(GameConfig.INK);
        g.fillRect(x - 1, y - 1, 14, 14);
        g.setColor(c);
        switch (type) {
            case WEAPON:
                g.fillRect(x + 6, y, 2, 9);
                g.fillRect(x + 3, y + 8, 8, 2);
                g.fillRect(x + 6, y + 10, 2, 3);
                break;
            case ARMOR:
                g.fillRect(x + 1, y + 1, 10, 6);
                g.fillRect(x + 2, y + 7, 8, 4);
                g.fillRect(x + 4, y + 11, 4, 1);
                break;
            case POTION:
                g.fillRect(x + 4, y, 4, 3);
                g.fillRect(x + 2, y + 3, 8, 8);
                g.setColor(Color.WHITE);
                g.fillRect(x + 3, y + 5, 2, 2);
                break;
            case SCROLL:
                g.fillRect(x + 2, y + 1, 8, 10);
                g.setColor(new Color(0x7A5A34));
                g.fillRect(x + 4, y + 4, 4, 1);
                g.fillRect(x + 4, y + 7, 4, 1);
                break;
            case COLLECTIBLE:
                g.fillRect(x + 4, y, 4, 4);
                g.fillRect(x + 2, y + 4, 8, 4);
                g.fillRect(x + 4, y + 8, 4, 4);
                break;
            default:                                           // TITLE: a crown
                g.fillRect(x + 1, y + 4, 10, 6);
                g.fillRect(x + 1, y + 1, 2, 3);
                g.fillRect(x + 5, y, 2, 4);
                g.fillRect(x + 9, y + 1, 2, 3);
                break;
        }
    }
}
