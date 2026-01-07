package eexp.ivanremoenunlago.utils;

import org.bukkit.configuration.file.FileConfiguration;

public class EnchantCostUtils {

    private static FileConfiguration config;

    public static void init(FileConfiguration cfg) {
        config = cfg;
    }

    public static int getCost(String enchantId, int level) {
        String path = "enchants." + enchantId;

        if (!config.contains(path)) return -1;

        boolean perLevel = config.getBoolean(path + ".per_level", true);
        int baseCost = config.getInt(path + ".cost", 10);

        // Si cost = 0 → no se cobra XP
        if (baseCost == 0) return 0;

        if (perLevel) {
            return baseCost * level;
        }

        return baseCost;
    }
}
