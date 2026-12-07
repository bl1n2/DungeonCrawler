package dungeon;

import java.util.*;

public class Player {
    private static final int BASE_ATTACK = 3;
    private static final int MAX_HP = 30;

    private int hp = MAX_HP;
    private Room location;
    private Room previousLocation;   // where you came from; used by "flee"
    private final List<Item> inventory = new ArrayList<>();

    public Player(Room start) {
        this.location = start;
    }

    public Room getLocation() { return location; }
    public Room getPreviousLocation() { return previousLocation; }

    public void setLocation(Room room) {
        this.previousLocation = this.location;
        this.location = room;
    }

    public int getHp() { return hp; }
    public int getMaxHp() { return MAX_HP; }
    public boolean isDead() { return hp <= 0; }
    public List<Item> getInventory() { return inventory; }

    /** Base attack plus the best weapon you're carrying. */
    public int attackPower() {
        int best = 0;
        for (Item i : inventory) best = Math.max(best, i.attackBonus());
        return BASE_ATTACK + best;
    }

    /** Total defense from everything you're carrying. */
    public int defense() {
        int total = 0;
        for (Item i : inventory) total += i.defenseBonus();
        return total;
    }

    public void takeDamage(int amount) {
        hp = Math.max(0, hp - amount);
    }

    /** Uses up the first healing item in the inventory and applies it. */
    public Optional<Item> consumePotion() {
        for (Iterator<Item> it = inventory.iterator(); it.hasNext(); ) {
            Item item = it.next();
            if (item.healAmount() > 0) {
                it.remove();
                hp = Math.min(MAX_HP, hp + item.healAmount());
                return Optional.of(item);
            }
        }
        return Optional.empty();
    }
}
