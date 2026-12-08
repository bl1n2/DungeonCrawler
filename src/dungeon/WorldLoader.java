package dungeon;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

/**
 * Builds the dungeon from a text file. Format (see assets/rooms.txt):
 *
 *   [room_id]
 *   name: Display Name
 *   desc: One or more lines of description.
 *   exit: north -> other_room_id        (the way back is created automatically)
 *   item: name | description | atk=3 def=1 heal=15     (stats optional)
 *   monster: goblin                    (or "monster: random" for a random non-boss monster,
 *                                       rolled the first time the player enters; one per room)
 *
 * The first room in the file is where the player starts.
 */
public final class WorldLoader {
    private WorldLoader() {}

    private record ExitSpec(Direction dir, String target, String where) {}

    private static final class RoomSpec {
        final String id;
        String name;
        String description = "";
        final List<ExitSpec> exits = new ArrayList<>();
        final List<Item> items = new ArrayList<>();
        final List<String> monsters = new ArrayList<>();

        RoomSpec(String id) { this.id = id; }
    }

    public static Room load(Path file) throws IOException {
        List<String> lines = Files.readAllLines(file);
        String fileName = file.getFileName().toString();
        Map<String, RoomSpec> specs = new LinkedHashMap<>();
        RoomSpec current = null;

        // Pass 1: parse text into specs.
        for (int i = 0; i < lines.size(); i++) {
            String line = lines.get(i).trim();
            if (line.isEmpty() || line.startsWith("#")) continue;
            String where = fileName + " line " + (i + 1);

            if (line.startsWith("[") && line.endsWith("]")) {
                String id = line.substring(1, line.length() - 1).trim().toLowerCase();
                if (id.isEmpty() || specs.containsKey(id)) {
                    throw new IllegalArgumentException(where + ": empty or duplicate room id '" + id + "'");
                }
                current = new RoomSpec(id);
                specs.put(id, current);
                continue;
            }
            if (current == null) {
                throw new IllegalArgumentException(where + ": expected a [room_id] header first");
            }

            int colon = line.indexOf(':');
            if (colon < 0) {
                throw new IllegalArgumentException(where + ": expected 'key: value'");
            }
            String key = line.substring(0, colon).trim().toLowerCase();
            String value = line.substring(colon + 1).trim();

            switch (key) {
                case "name" -> current.name = value;
                case "desc" -> current.description =
                    current.description.isEmpty() ? value : current.description + " " + value;
                case "exit" -> current.exits.add(parseExit(value, where));
                case "item" -> current.items.add(parseItem(value, where));
                case "monster" -> current.monsters.add(value.toLowerCase());
                default -> throw new IllegalArgumentException(where + ": unknown key '" + key + "'");
            }
        }
        if (specs.isEmpty()) {
            throw new IllegalArgumentException(fileName + ": no rooms defined");
        }

        // Pass 2: create rooms (so exits can point at rooms defined later in the file).
        Map<String, Room> rooms = new LinkedHashMap<>();
        for (RoomSpec s : specs.values()) {
            if (s.name == null || s.name.isEmpty()) {
                throw new IllegalArgumentException("Room [" + s.id + "] has no 'name:'");
            }
            Room room = new Room(s.name, s.description);
            for (Item item : s.items) room.addItem(item);
            if (s.monsters.size() > 1) {
                throw new IllegalArgumentException("Room [" + s.id + "]: at most one 'monster:' line per room");
            }
            for (String monsterId : s.monsters) {
                if (monsterId.equals("random")) {
                    room.markRandomEncounter();
                    continue;
                }
                try {
                    room.addMonster(Monsters.create(monsterId));
                } catch (IllegalArgumentException ex) {
                    throw new IllegalArgumentException("Room [" + s.id + "]: " + ex.getMessage());
                }
            }
            rooms.put(s.id, room);
        }

        // Pass 3: connect exits, refusing layouts that would silently overwrite each other.
        for (RoomSpec s : specs.values()) {
            Room from = rooms.get(s.id);
            for (ExitSpec e : s.exits) {
                Room to = rooms.get(e.target());
                if (to == null) {
                    throw new IllegalArgumentException(e.where() + ": unknown room '" + e.target() + "'");
                }
                if (from.getExit(e.dir()).filter(r -> r != to).isPresent()
                        || to.getExit(e.dir().opposite()).filter(r -> r != from).isPresent()) {
                    throw new IllegalArgumentException(e.where() + ": exit " + e.dir().label()
                        + " from '" + s.id + "' conflicts with another exit");
                }
                from.connect(e.dir(), to);
            }
        }

        return rooms.values().iterator().next();   // first room = start
    }

    private static ExitSpec parseExit(String value, String where) {
        String[] parts = value.split("->");
        if (parts.length != 2) {
            throw new IllegalArgumentException(where + ": exit must look like 'north -> room_id'");
        }
        String dirText = parts[0].trim();
        Direction dir = Direction.parse(dirText).orElseThrow(
            () -> new IllegalArgumentException(where + ": unknown direction '" + dirText + "'"));
        return new ExitSpec(dir, parts[1].trim().toLowerCase(), where);
    }

    private static Item parseItem(String value, String where) {
        String[] parts = value.split("\\|");
        String name = parts[0].trim();
        if (name.isEmpty()) {
            throw new IllegalArgumentException(where + ": item needs a name");
        }
        String description = parts.length > 1 ? parts[1].trim() : "";

        int atk = 0, def = 0, heal = 0;
        if (parts.length > 2) {
            for (String token : parts[2].trim().split("\\s+")) {
                if (token.isEmpty()) continue;
                String[] kv = token.split("=");
                if (kv.length != 2) {
                    throw new IllegalArgumentException(where + ": bad stat '" + token + "' (use atk=3)");
                }
                int n;
                try {
                    n = Integer.parseInt(kv[1]);
                } catch (NumberFormatException ex) {
                    throw new IllegalArgumentException(where + ": '" + kv[1] + "' is not a number");
                }
                switch (kv[0].toLowerCase()) {
                    case "atk" -> atk = n;
                    case "def" -> def = n;
                    case "heal" -> heal = n;
                    default -> throw new IllegalArgumentException(where + ": unknown stat '" + kv[0] + "'");
                }
            }
        }
        return new Item(name, description, atk, def, heal);
    }
}
