package dungeon;

import java.util.List;

@FunctionalInterface
public interface Command {
    /** args = everything after the verb, already lowercased and split on whitespace. */
    void execute(Game game, List<String> args);
}
