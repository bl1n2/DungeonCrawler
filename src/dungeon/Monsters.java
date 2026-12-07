package dungeon;

import java.util.Map;

/** Monster stat table. The id is also the sprite file name: assets/monsters/<id>.txt */
public final class Monsters {
    private Monsters() {}

    private record Type(String name, int maxHp, int attack, boolean boss) {}

    private static final Map<String, Type> TYPES = Map.of(
        "slime",    new Type("Slime",     8, 2, false),
        "bat",      new Type("Giant Bat", 6, 3, false),
        "goblin",   new Type("Goblin",   12, 3, false),
        "skeleton", new Type("Skeleton", 16, 4, false),
        "ogre",     new Type("Ogre",     26, 6, false),
        "lich",     new Type("Lich",     34, 6, true)
    );

    public static Monster create(String id) {
        String key = id.toLowerCase();
        Type t = TYPES.get(key);
        if (t == null) {
            throw new IllegalArgumentException(
                "Unknown monster type '" + id + "' (add it to Monsters.java)");
        }
        return new Monster(t.name(), key, t.maxHp(), t.attack(), t.boss());
    }
}
