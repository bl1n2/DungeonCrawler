package dungeon;

/**
 * Anything you can pick up. Weapons, armor and potions are just items with non-zero stats.
 * Attack bonus: best weapon carried counts. Defense: all carried armor adds up.
 */
public record Item(String name, String description, int attackBonus, int defenseBonus, int healAmount) {

    public Item(String name, String description) {
        this(name, description, 0, 0, 0);
    }

    /** Short stat tag for listings, e.g. "+3 attack". */
    public String summary() {
        StringBuilder sb = new StringBuilder();
        if (attackBonus > 0) sb.append("+").append(attackBonus).append(" attack ");
        if (defenseBonus > 0) sb.append("+").append(defenseBonus).append(" defense ");
        if (healAmount > 0) sb.append("heals ").append(healAmount).append(" HP ");
        return sb.toString().trim();
    }
}
