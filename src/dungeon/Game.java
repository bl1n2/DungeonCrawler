package dungeon;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;

public class Game {
    private final Scanner in = new Scanner(System.in);
    private final CommandRegistry registry = new CommandRegistry();
    private final Player player;
    private boolean running = true;

    public Game() throws IOException {
        Commands.install(registry);
        Room start = WorldLoader.load(Assets.path("rooms.txt"));
        this.player = new Player(start);
    }

    public void run() {
        say("=== DUNGEON CRAWLER ===");
        say("Find your way to the Lich in the depths. Type 'help' for commands.\n");
        say(player.getLocation().describe());
        checkEncounter();   // in case the start room has a monster

        while (running) {
            String line = readLine("\n> ");
            if (line == null) break;           // input closed (Ctrl+D / piped input ended)
            handle(line);
        }
        say("\nGoodbye.");
    }

    private void handle(String line) {
        List<String> tokens = Arrays.stream(line.trim().toLowerCase().split("\\s+"))
            .filter(t -> !t.isEmpty())
            .toList();
        if (tokens.isEmpty()) return;

        String verb = tokens.get(0);
        List<String> args = tokens.subList(1, tokens.size());

        Optional<Command> cmd = registry.find(verb);
        if (cmd.isPresent()) {
            cmd.get().execute(this, args);
        } else {
            say("I don't understand '" + verb + "'. Try 'help'.");
        }
    }

    /** Starts a fight if there's a living monster in the player's current room. */
    public void checkEncounter() {
        Room room = player.getLocation();
        room.rollPendingEncounter();   // random rooms pick their monster the first time you walk in
        Optional<Monster> found = room.firstLivingMonster();
        if (found.isEmpty()) return;

        fight(found.get(), true);
    }

    /** A wandering monster finds the player mid-rest. It isn't tied to any room. */
    public void ambush() {
        say("\nYour rest is interrupted!");
        fight(Monsters.randomEncounter(), false);
    }

    /** Runs one combat and applies the outcome. */
    private void fight(Monster monster, boolean roomMonster) {
        Room room = player.getLocation();   // captured now: fleeing changes the player's location
        Combat.Result result = new Combat(this, monster).run();

        switch (result) {
            case WON -> {
                room.removeMonster(monster);   // harmless for ambushers, who aren't in the room
                if (monster.isBoss()) {
                    say("\n*** The " + monster.name() + " crumbles to dust. You have conquered the dungeon! ***");
                    say("You finished at level " + player.getLevel() + ".");
                    quit();
                } else {
                    awardXp(monster);
                    if (roomMonster) say(room.describe());
                }
            }
            case FLED -> say(player.getLocation().describe());
            case PLAYER_DIED -> {
                say("\nYou collapse to the cold stone floor... GAME OVER.");
                quit();
            }
            case QUIT -> { }   // Combat already called quit()
        }
    }

    private void awardXp(Monster monster) {
        player.addXp(monster.xpReward());
        say("You gain " + monster.xpReward() + " XP.");
        while (player.canLevelUp()) {
            player.levelUp();
            say("*** LEVEL UP! You are now level " + player.getLevel()
                + " (max HP " + player.getMaxHp() + ", attack " + player.attackPower() + ") ***");
        }
    }

    /** Prompt and read one line; null means the input stream is closed. */
    public String readLine(String prompt) {
        System.out.print(prompt);
        System.out.flush();
        return in.hasNextLine() ? in.nextLine() : null;
    }

    // All output goes through here, so you can swap the console for a GUI later.
    public void say(String message) { System.out.println(message); }

    public Player player() { return player; }
    public CommandRegistry registry() { return registry; }
    public void quit() { running = false; }
}
