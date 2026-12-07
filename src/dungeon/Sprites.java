package dungeon;

import java.io.IOException;
import java.nio.file.Files;
import java.util.*;

/** Loads monster ASCII art from assets/monsters/<id>.txt (cached after the first read). */
public final class Sprites {
    private Sprites() {}

    private static final Map<String, String[]> CACHE = new HashMap<>();

    private static final String[] FALLBACK = {
        "  .-.  ",
        " (???) ",
        "  `-'  "
    };

    public static String[] get(String id) {
        return CACHE.computeIfAbsent(id, Sprites::load);
    }

    private static String[] load(String id) {
        try {
            List<String> lines = new ArrayList<>(Files.readAllLines(Assets.path("monsters/" + id + ".txt")));
            while (!lines.isEmpty() && lines.get(0).isBlank()) lines.remove(0);
            while (!lines.isEmpty() && lines.get(lines.size() - 1).isBlank()) lines.remove(lines.size() - 1);
            if (lines.isEmpty()) return FALLBACK;
            return lines.stream()
                .map(s -> s.replace("\t", "    ").stripTrailing())
                .toArray(String[]::new);
        } catch (IOException e) {
            return FALLBACK;   // missing/unreadable file: show a placeholder instead of crashing
        }
    }
}
