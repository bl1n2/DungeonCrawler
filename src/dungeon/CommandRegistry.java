package dungeon;

import java.util.*;

public class CommandRegistry {
    private final Map<String, Command> commands = new HashMap<>();
    private final List<String> helpLines = new ArrayList<>();

    /** Registers a command under one or more names (the first is the canonical name). */
    public void register(String usage, Command command, String... names) {
        for (String name : names) {
            commands.put(name, command);
        }
        helpLines.add(usage);
    }

    public Optional<Command> find(String verb) {
        return Optional.ofNullable(commands.get(verb));
    }

    public List<String> helpLines() {
        return helpLines;
    }
}
