package eexp.ivanremoenunlago;

import eexp.ivanremoenunlago.listeners.BlockBreakEnchantListener;
import org.bukkit.plugin.java.JavaPlugin;

public class ExcellentEnchantsXP extends JavaPlugin {

    @Override
    public void onEnable() {
        getLogger().info("ExcellentEnchantsXP enabled.");
        getServer().getPluginManager().registerEvents(new BlockBreakEnchantListener(), this);
    }

    @Override
    public void onDisable() {
        getLogger().info("ExcellentEnchantsXP disabled.");
    }
}
