package dungeon;

public class Monster {
    private final String name;
    private final String spriteId;   // file name (without .txt) in assets/monsters/
    private final int maxHp;
    private final int attack;
    private final int xpReward;
    private final boolean boss;
    private int hp;

    public Monster(String name, String spriteId, int maxHp, int attack, int xpReward, boolean boss) {
        this.name = name;
        this.spriteId = spriteId;
        this.maxHp = maxHp;
        this.attack = attack;
        this.xpReward = xpReward;
        this.boss = boss;
        this.hp = maxHp;
    }

    public String name() { return name; }
    public String spriteId() { return spriteId; }
    public int getHp() { return hp; }
    public int getMaxHp() { return maxHp; }
    public int getAttack() { return attack; }
    public int xpReward() { return xpReward; }
    public boolean isBoss() { return boss; }
    public boolean isDead() { return hp <= 0; }

    public void takeDamage(int amount) {
        hp = Math.max(0, hp - amount);
    }
}
