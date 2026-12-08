package dungeon;

import java.util.Arrays;

/**
 * Renders the combat screen as a String: boxed ASCII sprite, name, and health bars.
 * Pure function of its inputs (no System.out), so it's easy to test or reuse.
 */
public final class CombatView {
    private CombatView() {}

    private static final int BAR_WIDTH = 20;

    public static String render(Monster monster, Player player) {
        String[] sprite = Sprites.get(monster.spriteId());
        int spriteWidth = Arrays.stream(sprite).mapToInt(String::length).max().orElse(0);

        String title = monster.name().toUpperCase();
        String enemyBar  = "Enemy  " + bar(monster.getHp(), monster.getMaxHp())
                         + " " + monster.getHp() + "/" + monster.getMaxHp();
        String playerBar = padRight("You L" + player.getLevel(), 6) + " "
                         + bar(player.getHp(), player.getMaxHp())
                         + " " + player.getHp() + "/" + player.getMaxHp();

        int inner = Math.max(
            Math.max(spriteWidth, title.length()),
            Math.max(enemyBar.length(), playerBar.length()));

        String border = "+" + "-".repeat(inner + 2) + "+\n";
        StringBuilder sb = new StringBuilder(border);

        sb.append(row(center(title, inner)));
        sb.append(row(" ".repeat(inner)));

        // Center the sprite as one block so its shape isn't distorted line by line.
        int offset = (inner - spriteWidth) / 2;
        for (String line : sprite) {
            sb.append(row(" ".repeat(offset) + padRight(line, inner - offset)));
        }

        sb.append(row(" ".repeat(inner)));
        sb.append(row(center(enemyBar, inner)));
        sb.append(border);
        sb.append(row(padRight(playerBar, inner)));
        sb.append(border);
        return sb.toString();
    }

    private static String bar(int hp, int max) {
        int filled = max <= 0 ? 0 : (int) Math.round((double) hp * BAR_WIDTH / max);
        if (hp > 0 && filled == 0) filled = 1;        // never show an empty bar while alive
        filled = Math.max(0, Math.min(BAR_WIDTH, filled));
        return "[" + "#".repeat(filled) + "-".repeat(BAR_WIDTH - filled) + "]";
    }

    private static String row(String content) {
        return "| " + content + " |\n";
    }

    private static String center(String s, int width) {
        int left = Math.max(0, (width - s.length()) / 2);
        return padRight(" ".repeat(left) + s, width);
    }

    private static String padRight(String s, int width) {
        return s + " ".repeat(Math.max(0, width - s.length()));
    }
}
