package eexp.ivanremoenunlago.utils;

import org.bukkit.configuration.file.FileConfiguration;

public class EnchantCostUtils {

    private static FileConfiguration config;

    // Inicializar desde el plugin principal
    public static void init(FileConfiguration cfg) {
        config = cfg;
    }

    public static int getCost(String enchantId, int level) {
        if (config == null) return -1; // seguridad extra

        String path = "enchants." + enchantId;

        if (!config.contains(path)) return -1;

        boolean perLevel = config.getBoolean(path + ".per_level", true);
        int baseCost = config.getInt(path + ".cost", 10);

        // Si cost = 0 → desactivado
        if (baseCost == 0) return 0;

        return perLevel ? baseCost * level : baseCost;
    }
}
