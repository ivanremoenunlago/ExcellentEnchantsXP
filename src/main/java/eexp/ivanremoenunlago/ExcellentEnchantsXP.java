package eexp.ivanremoenunlago;

import org.bukkit.plugin.java.JavaPlugin;

public class ExcellentEnchantsXP extends JavaPlugin {

    @Override
    public void onEnable() {
        getLogger().info("ExcellentEnchantsXP enabled.");
        getServer().getPluginManager().registerEvents(new TunnelListener(), this);
    }

    @Override
    public void onDisable() {
        getLogger().info("ExcellentEnchantsXP disabled.");
    }
}
