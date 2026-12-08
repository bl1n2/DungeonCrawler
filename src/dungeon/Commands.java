package dungeon;

import java.util.List;
import java.util.Optional;

/** All built-in commands. To add a verb: write a method here and register it in install(). */
public final class Commands {
    private Commands() {}

    public static void install(CommandRegistry r) {
        r.register("go <direction>  (or just n/s/e/w)", Commands::go, "go", "move", "walk");
        r.register("look", Commands::look, "look", "l");
        r.register("take <item>", Commands::take, "take", "get", "pickup");
        r.register("inventory", Commands::inventory, "inventory", "inv", "i");
        r.register("status  (level, XP, HP, attack, defense)", Commands::status, "status", "stats");
        r.register("drink  (use a healing potion)", Commands::drink, "drink", "use");
        r.register("rest  (recover HP, but wandering monsters may find you)", Commands::rest, "rest", "sleep", "camp");
        r.register("fight  (attack a monster in the room)", Commands::fight, "fight", "attack");
        r.register("help", Commands::help, "help", "?");
        r.register("quit", (g, a) -> g.quit(), "quit", "exit", "q");

        // Bare directions as shortcuts: "n" behaves like "go n"
        for (String d : new String[] {"n", "s", "e", "w", "north", "south", "east", "west"}) {
            r.register("", (g, a) -> go(g, List.of(d)), d);
        }
    }

    static void go(Game game, List<String> args) {
        if (args.isEmpty()) {
            game.say("Go where?");
            return;
        }
        Optional<Direction> dir = Direction.parse(args.get(0));
        if (dir.isEmpty()) {
            game.say("'" + args.get(0) + "' isn't a direction.");
            return;
        }
        Optional<Room> next = game.player().getLocation().getExit(dir.get());
        if (next.isEmpty()) {
            game.say("You can't go that way.");
            return;
        }
        game.player().setLocation(next.get());
        game.say(next.get().describe());
        game.checkEncounter();
    }

    static void look(Game game, List<String> args) {
        game.say(game.player().getLocation().describe());
    }

    static void take(Game game, List<String> args) {
        if (args.isEmpty()) {
            game.say("Take what?");
            return;
        }
        String itemName = String.join(" ", args);
        Optional<Item> item = game.player().getLocation().removeItem(itemName);
        if (item.isPresent()) {
            game.player().getInventory().add(item.get());
            String stats = item.get().summary();
            game.say("You pick up the " + item.get().name()
                + (stats.isEmpty() ? "." : " (" + stats + ")."));
        } else {
            game.say("There's no '" + itemName + "' here.");
        }
    }

    static void inventory(Game game, List<String> args) {
        List<Item> inv = game.player().getInventory();
        if (inv.isEmpty()) {
            game.say("You're carrying nothing.");
            return;
        }
        game.say("You are carrying:");
        for (Item i : inv) {
            String stats = i.summary();
            game.say("  " + i.name() + " - " + i.description() + (stats.isEmpty() ? "" : " [" + stats + "]"));
        }
    }

    static void status(Game game, List<String> args) {
        Player p = game.player();
        game.say("Level " + p.getLevel() + " (" + p.getXp() + "/" + p.xpToNextLevel() + " XP)"
            + " | HP " + p.getHp() + "/" + p.getMaxHp()
            + " | Attack " + p.attackPower() + " | Defense " + p.defense());
    }

    /** Shared by the 'drink' command and the in-combat 'potion' action. True if a potion was used. */
    static boolean drinkPotion(Game game) {
        Player p = game.player();
        if (p.getHp() >= p.getMaxHp()) {
            game.say("You're already at full health.");
            return false;
        }
        int before = p.getHp();
        Optional<Item> potion = p.consumePotion();
        if (potion.isEmpty()) {
            game.say("You don't have any potions.");
            return false;
        }
        game.say("You drink the " + potion.get().name() + " and recover " + (p.getHp() - before)
            + " HP. (" + p.getHp() + "/" + p.getMaxHp() + ")");
        return true;
    }

    static void drink(Game game, List<String> args) {
        drinkPotion(game);
    }

    /** Heals some HP; each rest is riskier than the last. An ambush starts a fight right away. */
    static void rest(Game game, List<String> args) {
        Player p = game.player();
        if (p.getHp() >= p.getMaxHp()) {
            game.say("You're already at full health.");
            return;
        }
        boolean ambushed = Rng.nextInt(100) < p.ambushChancePercent();   // roll before the count goes up
        int healed = p.rest();
        game.say("You rest for a while and recover " + healed + " HP. (" + p.getHp() + "/" + p.getMaxHp() + ")");
        if (ambushed) {
            game.ambush();
        } else {
            game.say("(Risk of an ambush if you rest again: " + p.ambushChancePercent() + "%)");
        }
    }

    static void fight(Game game, List<String> args) {
        if (game.player().getLocation().firstLivingMonster().isEmpty()) {
            game.say("There's nothing here to fight.");
            return;
        }
        game.checkEncounter();
    }

    static void help(Game game, List<String> args) {
        game.say("Commands:");
        game.registry().helpLines().stream()
            .filter(line -> !line.isEmpty())
            .forEach(line -> game.say("  " + line));
        game.say("Weapons and armor work automatically while you carry them.");
    }
}
