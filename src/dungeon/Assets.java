package dungeon;

import java.nio.file.Path;
import java.nio.file.Paths;

/** Where game data lives. Defaults to ./assets; override with -Ddungeon.assets=/some/path */
public final class Assets {
    private Assets() {}

    private static final Path ROOT = Paths.get(System.getProperty("dungeon.assets", "assets"));

    public static Path root() { return ROOT; }
    public static Path path(String relative) { return ROOT.resolve(relative); }
}
