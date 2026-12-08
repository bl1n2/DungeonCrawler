package dungeon;

import java.util.*;

public class Player {
    private static final int BASE_ATTACK = 4;
    private static final int START_MAX_HP = 35;
    private static final int HP_PER_LEVEL = 5;     // max HP gained each level
    // Attack grows by +1 per level (see attackPower()), and leveling up fully restores HP.

    // Resting: heals a chunk of max HP, but wanderers may find you. Every rest you take makes the
    // next one riskier, so resting can't be used to grind forever.
    private static final int REST_HEAL_PERCENT = 25;    // of max HP (at least REST_HEAL_MIN)
    private static final int REST_HEAL_MIN = 5;
    private static final int AMBUSH_BASE_PERCENT = 15;  // chance on your first rest
    private static final int AMBUSH_STEP_PERCENT = 5;   // added per rest already taken
    private static final int AMBUSH_CAP_PERCENT = 60;

    private int level = 1;
    private int xp = 0;
    private int maxHp = START_MAX_HP;
    private int hp = START_MAX_HP;
    private int restsTaken = 0;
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
    public int getMaxHp() { return maxHp; }
    public boolean isDead() { return hp <= 0; }
    public List<Item> getInventory() { return inventory; }

    // ---- XP and leveling ----

    public int getLevel() { return level; }
    public int getXp() { return xp; }

    /** XP needed to go from the current level to the next: 20, 30, 40, ... */
    public int xpToNextLevel() { return 10 + 10 * level; }

    public void addXp(int amount) { xp += amount; }

    public boolean canLevelUp() { return xp >= xpToNextLevel(); }

    /** Spends the XP for one level. Call repeatedly while canLevelUp() is true. */
    public void levelUp() {
        xp -= xpToNextLevel();     // cost is for the level you're leaving
        level++;
        maxHp += HP_PER_LEVEL;
        hp = maxHp;                // a level-up is a full heal
    }

    // ---- Combat stats ----

    /** Base attack (+1 per level) plus the best weapon you're carrying. */
    public int attackPower() {
        int best = 0;
        for (Item i : inventory) best = Math.max(best, i.attackBonus());
        return BASE_ATTACK + (level - 1) + best;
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

    // ---- Resting ----

    /** Chance (0-100) that your NEXT rest is interrupted by a wandering monster. */
    public int ambushChancePercent() {
        return Math.min(AMBUSH_CAP_PERCENT, AMBUSH_BASE_PERCENT + AMBUSH_STEP_PERCENT * restsTaken);
    }

    /** Takes one rest and returns how much HP it restored. */
    public int rest() {
        restsTaken++;
        int before = hp;
        hp = Math.min(maxHp, hp + Math.max(REST_HEAL_MIN, maxHp * REST_HEAL_PERCENT / 100));
        return hp - before;
    }

    /** Uses up the first healing item in the inventory and applies it. */
    public Optional<Item> consumePotion() {
        for (Iterator<Item> it = inventory.iterator(); it.hasNext(); ) {
            Item item = it.next();
            if (item.healAmount() > 0) {
                it.remove();
                hp = Math.min(maxHp, hp + item.healAmount());
                return Optional.of(item);
            }
        }
        return Optional.empty();
    }
}
