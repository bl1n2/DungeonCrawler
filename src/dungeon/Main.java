package dungeon;

import java.io.IOException;

public class Main {
    public static void main(String[] args) {
        try {
            new Game().run();
        } catch (IOException e) {
            System.err.println("Could not read game files from '" + Assets.root().toAbsolutePath() + "': " + e);
            System.err.println("Run the game from the folder that contains 'assets', or pass -Ddungeon.assets=<path>.");
        } catch (IllegalArgumentException e) {
            System.err.println("Problem in the game data: " + e.getMessage());
        }
    }
}
