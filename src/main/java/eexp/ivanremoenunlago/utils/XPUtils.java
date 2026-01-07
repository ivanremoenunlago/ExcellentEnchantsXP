package eexp.ivanremoenunlago.utils;

import org.bukkit.entity.Player;

public class XPUtils {

    // -----------------------------
    // Obtener XP total del jugador
    // -----------------------------
    public static int getPlayerTotalXP(Player player) {
        int level = player.getLevel();
        float progress = player.getExp();

        int xpForLevels = getXpForLevel(level);
        int xpForProgress = Math.round(progress * getXpToNextLevel(level));

        return xpForLevels + xpForProgress;
    }

    // -----------------------------
    // Quitar XP de forma precisa
    // -----------------------------
    public static void removeXp(Player player, int amount) {
        int before = getPlayerTotalXP(player);
        int total = before - amount;
        if (total < 0) total = 0;

        // Resetear XP
        player.setExp(0);
        player.setLevel(0);

        // Dar XP exacto
        player.giveExp(total);
    }

    // -----------------------------
    // Fórmulas oficiales de Minecraft
    // -----------------------------
    private static int getXpForLevel(int level) {
        if (level <= 16) return level * level + 6 * level;
        if (level <= 31) return (int) (2.5 * level * level - 40.5 * level + 360);
        return (int) (4.5 * level * level - 162.5 * level + 2220);
    }

    private static int getXpToNextLevel(int level) {
        if (level <= 15) return 2 * level + 7;
        if (level <= 30) return 5 * level - 38;
        return 9 * level - 158;
    }
}
