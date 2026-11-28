package mindmaze.progress;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import mindmaze.progress.Item.ItemType;

// CHARACTER / PLAYERS INVENTORY
public class Inventory implements Saveable {

    public static final int MAX_STACK = 99;

    /** One row of the inventory screen. */
    public record Entry(Item item, int count) { }

    private final Map<String, Integer> counts = new LinkedHashMap<>();

    public void add(Item item) { add(item, 1); }

    public void add(Item item, int amount) {
        if (amount <= 0) {
            return;
        }
        counts.merge(item.getId(), Math.min(MAX_STACK, amount), (a, b) -> Math.min(MAX_STACK, a + b));
    }

    public int count(String id) { return counts.getOrDefault(id, 0); }

    public boolean has(String id) { return count(id) > 0; }

    // REMOVES ONE ITEM
    public boolean removeOne(String id) {
        int current = count(id);
        if (current <= 0) {
            return false;
        }
        if (current == 1) {
            counts.remove(id);
        } else {
            counts.put(id, current - 1);
        }
        return true;
    }

    public int getTotalCount() {
        int total = 0;
        for (int c : counts.values()) {
            total += c;
        }
        return total;
    }

    public void clear() { counts.clear(); }

    // ALL ENTRIES OF ONE TYPE
    public List<Entry> getEntries(ItemType filter) {
        List<Entry> list = new ArrayList<>();
        for (Map.Entry<String, Integer> e : counts.entrySet()) {
            Item item = ItemCatalog.byId(e.getKey());
            if (item != null && (filter == null || item.getType() == filter)) {
                list.add(new Entry(item, e.getValue()));
            }
        }
        list.sort(Comparator.comparing((Entry e) -> e.item().getType()).thenComparing(e -> e.item().getName()));
        return list;
    }

    @Override
    public void writeTo(Properties data) {
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<String, Integer> e : counts.entrySet()) {
            sb.append(sb.length() == 0 ? "" : ",").append(e.getKey()).append('=').append(e.getValue());
        }
        data.setProperty("inventory.items", sb.toString());
    }

    @Override
    public void readFrom(Properties data) {
        Map<String, Integer> loaded = new LinkedHashMap<>();
        String text = data.getProperty("inventory.items", "");
        if (!text.isBlank()) {
            for (String part : text.split(",")) {
                int eq = part.lastIndexOf('=');
                if (eq < 1) {
                    throw new IllegalArgumentException("Bad inventory entry");
                }
                String id = part.substring(0, eq).trim();
                int amount;
                try {
                    amount = Integer.parseInt(part.substring(eq + 1).trim());
                } catch (NumberFormatException e) {
                    throw new IllegalArgumentException("Bad inventory amount");
                }
                if (ItemCatalog.byId(id) == null || amount < 1 || amount > MAX_STACK) {
                    throw new IllegalArgumentException("Unknown inventory item");
                }
                loaded.put(id, amount);
            }
        }
        counts.clear();
        counts.putAll(loaded);
    }
}
