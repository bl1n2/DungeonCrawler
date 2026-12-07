package dungeon;

public class Monster {
    private final String name;
    private final String spriteId;   // file name (without .txt) in assets/monsters/
    private final int maxHp;
    private final int attack;
    private final boolean boss;
    private int hp;

    public Monster(String name, String spriteId, int maxHp, int attack, boolean boss) {
        this.name = name;
        this.spriteId = spriteId;
        this.maxHp = maxHp;
        this.attack = attack;
        this.boss = boss;
        this.hp = maxHp;
    }

    public Monster(String name, String spriteId, int maxHp, int attack) {
        this(name, spriteId, maxHp, attack, false);
    }

    public String name() { return name; }
    public String spriteId() { return spriteId; }
    public int getHp() { return hp; }
    public int getMaxHp() { return maxHp; }
    public int getAttack() { return attack; }
    public boolean isBoss() { return boss; }
    public boolean isDead() { return hp <= 0; }

    public void takeDamage(int amount) {
        hp = Math.max(0, hp - amount);
    }
}
