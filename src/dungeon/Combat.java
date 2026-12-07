package dungeon;

import java.util.Random;

/** One fight, start to finish. Player and monster alternate turns until someone drops or you flee. */
public class Combat {
    public enum Result { WON, FLED, PLAYER_DIED, QUIT }

    private static final int FLEE_CHANCE_PERCENT = 60;

    private final Game game;
    private final Player player;
    private final Monster monster;
    private final Random rng = new Random();

    public Combat(Game game, Monster monster) {
        this.game = game;
        this.player = game.player();
        this.monster = monster;
    }

    public Result run() {
        game.say("\n*** " + monster.name() + " attacks! ***");

        while (true) {
            game.say(CombatView.render(monster, player.getHp(), player.getMaxHp()));
            String input = game.readLine("[attack / defend / potion / flee] > ");
            if (input == null) {               // input stream closed
                game.quit();
                return Result.QUIT;
            }

            boolean defending = false;
            boolean turnUsed = true;           // invalid input or help doesn't cost a turn

            switch (input.trim().toLowerCase()) {
                case "a", "attack" -> attack();
                case "d", "defend" -> {
                    defending = true;
                    game.say("You raise your guard.");
                }
                case "p", "potion", "drink" -> turnUsed = Commands.drinkPotion(game);
                case "f", "flee", "run" -> {
                    if (flee()) return Result.FLED;
                }
                case "q", "quit" -> {
                    game.quit();
                    return Result.QUIT;
                }
                case "h", "help", "?" -> {
                    game.say("attack (a)  - strike the monster\n"
                           + "defend (d)  - halve the damage you take this round\n"
                           + "potion (p)  - drink a healing potion\n"
                           + "flee (f)    - try to escape to the room you came from\n"
                           + "quit (q)    - quit the game");
                    turnUsed = false;
                }
                default -> {
                    game.say("Unknown action. Type 'help' for options.");
                    turnUsed = false;
                }
            }

            if (monster.isDead()) {
                game.say("\nYou defeated " + monster.name() + "!");
                return Result.WON;
            }
            if (turnUsed) {
                monsterTurn(defending);
                if (player.isDead()) return Result.PLAYER_DIED;
            }
        }
    }

    private void attack() {
        int dmg = roll(player.attackPower());
        monster.takeDamage(dmg);
        game.say("You hit " + monster.name() + " for " + dmg + " damage.");
    }

    private void monsterTurn(boolean defending) {
        int dmg = Math.max(1, roll(monster.getAttack()) - player.defense());
        if (defending) dmg = Math.max(1, dmg / 2);
        player.takeDamage(dmg);
        game.say(monster.name() + " hits you for " + dmg + " damage"
               + (defending ? " (guarded)." : "."));
    }

    private boolean flee() {
        Room back = player.getPreviousLocation();
        if (back != null && rng.nextInt(100) < FLEE_CHANCE_PERCENT) {
            player.setLocation(back);
            game.say("You scramble away from " + monster.name() + "!");
            return true;
        }
        game.say(back == null ? "There's nowhere to run!" : "You fail to get away!");
        return false;
    }

    /** base-1, base, or base+1 (never below 1). */
    private int roll(int base) {
        return Math.max(1, base + rng.nextInt(3) - 1);
    }
}
