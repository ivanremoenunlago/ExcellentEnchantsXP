package eexp.ivanremoenunlago.utils;

import org.bukkit.configuration.file.FileConfiguration;

public class ChargeConfig {

    private static FileConfiguration config;

    public static void init(FileConfiguration cfg) {
        config = cfg;
    }

    public static int getXpPerCharge() {
        if (config == null) return 10;
        return config.getInt("xp_per_charge", 10);
    }
}
