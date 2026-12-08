package dungeon;

import java.util.List;
import java.util.Map;

/** Monster stat table. The id is also the sprite file name: assets/monsters/<id>.txt */
public final class Monsters {
    private Monsters() {}

    private record Type(String name, int maxHp, int attack, int xp, boolean boss) {}

    private static final Map<String, Type> TYPES = Map.of(
        "slime",           new Type("Slime",            8, 2,   5, false),
        "bat",             new Type("Giant Bat",        6, 3,   6, false),
        "zombie",          new Type("Zombie",          18, 3,  10, false),
        "goblin",          new Type("Goblin",          12, 3,  10, false),
        "skeleton",        new Type("Skeleton",        16, 4,  14, false),
        "draugr",          new Type("Draugr",          20, 5,  18, false),
        "possessed_armor", new Type("Possessed Armor", 24, 4,  18, false),
        "ogre",            new Type("Ogre",            24, 5,  25, false),
        "lich",            new Type("Lich",            70, 11, 100, true)
    );

    /** Every non-boss monster. Random encounters draw uniformly from this list. */
    private static final List<String> ENCOUNTER_POOL = TYPES.entrySet().stream()
        .filter(e -> !e.getValue().boss())
        .map(Map.Entry::getKey)
        .sorted()
        .toList();

    public static List<String> encounterPool() {
        return ENCOUNTER_POOL;
    }

    /** A uniformly random non-boss monster (the Lich never appears here). */
    public static Monster randomEncounter() {
        return create(ENCOUNTER_POOL.get(Rng.nextInt(ENCOUNTER_POOL.size())));
    }

    public static Monster create(String id) {
        String key = id.toLowerCase();
        Type t = TYPES.get(key);
        if (t == null) {
            throw new IllegalArgumentException(
                "Unknown monster type '" + id + "' (add it to Monsters.java)");
        }
        return new Monster(t.name(), key, t.maxHp(), t.attack(), t.xp(), t.boss());
    }
}
