package dungeon;

import java.util.Optional;

public enum Direction {
    NORTH, SOUTH, EAST, WEST;

    public Direction opposite() {
        return switch (this) {
            case NORTH -> SOUTH;
            case SOUTH -> NORTH;
            case EAST -> WEST;
            case WEST -> EAST;
        };
    }

    /** Accepts "north" or "n", etc. */
    public static Optional<Direction> parse(String s) {
        return switch (s.toLowerCase()) {
            case "n", "north" -> Optional.of(NORTH);
            case "s", "south" -> Optional.of(SOUTH);
            case "e", "east" -> Optional.of(EAST);
            case "w", "west" -> Optional.of(WEST);
            default -> Optional.empty();
        };
    }

    public String label() {
        return name().toLowerCase();
    }
}
