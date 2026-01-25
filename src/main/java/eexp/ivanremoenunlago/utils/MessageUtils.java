package eexp.ivanremoenunlago.utils;

import org.bukkit.ChatColor;
import org.bukkit.configuration.file.FileConfiguration;

public class MessageUtils {

    private static FileConfiguration lang;

    public static void init(FileConfiguration langConfig) {
        lang = langConfig;
    }

    public static String get(String path) {
        if (lang == null) return path;
        return ChatColor.translateAlternateColorCodes('&',
                lang.getString(path, path)
        );
    }

    public static String get(String path, String placeholder, String value) {
        return get(path).replace(placeholder, value);
    }
}
