package dungeon;

import java.util.Random;

/**
 * The game's single source of randomness (combat rolls, flee chances, random encounters).
 * Unseeded by default, so every game differs. For debugging or sharing a run, pass
 * -Ddungeon.seed=12345 to make a run reproducible.
 */
public final class Rng {
    private Rng() {}

    private static final Random RANDOM = create();

    private static Random create() {
        String seed = System.getProperty("dungeon.seed");
        if (seed == null) return new Random();
        try {
            return new Random(Long.parseLong(seed.trim()));
        } catch (NumberFormatException e) {
            System.err.println("Ignoring invalid -Ddungeon.seed '" + seed + "' (must be a whole number).");
            return new Random();
        }
    }

    /** Uniform int in [0, bound). */
    public static int nextInt(int bound) {
        return RANDOM.nextInt(bound);
    }
}
