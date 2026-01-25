package eexp.ivanremoenunlago;

import eexp.ivanremoenunlago.listeners.ShiftRightClickChargeListener;
import eexp.ivanremoenunlago.utils.ChargeConfig;
import eexp.ivanremoenunlago.utils.MessageUtils;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;

public class ExcellentEnchantsXP extends JavaPlugin {

    @Override
    public void onEnable() {
        // Cargar config.yml
        saveDefaultConfig();

        // Cargar messages.yml
        File messagesFile = new File(getDataFolder(), "messages.yml");
        if (!messagesFile.exists()) {
            saveResource("messages.yml", false);
        }
        FileConfiguration messagesConfig = YamlConfiguration.loadConfiguration(messagesFile);

        // Inicializar utilidades
        ChargeConfig.init(getConfig());
        MessageUtils.init(messagesConfig);

        // Registrar listener de recarga
        getServer().getPluginManager().registerEvents(new ShiftRightClickChargeListener(), this);

        getLogger().info("ExcellentEnchantsXP enabled.");
    }

    @Override
    public void onDisable() {
        getLogger().info("ExcellentEnchantsXP disabled.");
    }
}
