package dungeon;

import java.util.*;
import java.util.stream.Collectors;

public class Room {
    private final String name;
    private final String description;
    private final Map<Direction, Room> exits = new EnumMap<>(Direction.class);
    private final List<Item> items = new ArrayList<>();
    private final List<Monster> monsters = new ArrayList<>();
    private boolean randomEncounterPending;

    public Room(String name, String description) {
        this.name = name;
        this.description = description;
    }

    public String getName() { return name; }

    /** Connects two rooms in both directions. */
    public void connect(Direction dir, Room other) {
        exits.put(dir, other);
        other.exits.put(dir.opposite(), this);
    }

    public Optional<Room> getExit(Direction dir) {
        return Optional.ofNullable(exits.get(dir));
    }

    public void addItem(Item item) {
        items.add(item);
    }

    /** Exact name match wins; otherwise the first item whose name contains the text. */
    public Optional<Item> removeItem(String query) {
        String q = query.toLowerCase();
        Item match = null;
        for (Item item : items) {
            String n = item.name().toLowerCase();
            if (n.equals(q)) {
                match = item;
                break;
            }
            if (match == null && n.contains(q)) {
                match = item;
            }
        }
        if (match != null) items.remove(match);
        return Optional.ofNullable(match);
    }

    public void addMonster(Monster monster) {
        monsters.add(monster);
    }

    public void removeMonster(Monster monster) {
        monsters.remove(monster);
    }

    /** Marks this room as holding a random monster, rolled the first time someone enters. */
    public void markRandomEncounter() {
        randomEncounterPending = true;
    }

    /** Rolls the room's random monster (once). Later calls do nothing. */
    public void rollPendingEncounter() {
        if (!randomEncounterPending) return;
        randomEncounterPending = false;
        monsters.add(Monsters.randomEncounter());
    }

    public Optional<Monster> firstLivingMonster() {
        return monsters.stream().filter(m -> !m.isDead()).findFirst();
    }

    public String describe() {
        StringBuilder sb = new StringBuilder();
        sb.append("== ").append(name).append(" ==\n").append(description);

        List<String> living = monsters.stream()
            .filter(m -> !m.isDead())
            .map(Monster::name)
            .collect(Collectors.toList());
        if (!living.isEmpty()) {
            sb.append("\nDanger: ").append(String.join(", ", living));
        }
        if (!items.isEmpty()) {
            sb.append("\nYou see: ")
              .append(items.stream().map(Item::name).collect(Collectors.joining(", ")));
        }
        sb.append("\nExits: ")
          .append(exits.isEmpty() ? "none"
              : exits.keySet().stream().map(Direction::label).collect(Collectors.joining(", ")));
        return sb.toString();
    }
}
