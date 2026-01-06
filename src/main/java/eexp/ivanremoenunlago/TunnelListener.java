package eexp.ivanremoenunlago;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.enchantments.Enchantment;

import su.nightexpress.excellentenchants.api.EnchantId;
import su.nightexpress.excellentenchants.api.EnchantRegistry;
import su.nightexpress.excellentenchants.api.enchantment.CustomEnchantment;

public class TunnelListener implements Listener {

    private static final int XP_COST = 10;

    @EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
    public void onBlockBreak(BlockBreakEvent event) {

        Player player = event.getPlayer();
        ItemStack item = player.getInventory().getItemInMainHand();

        Bukkit.getLogger().info("[EE-XP] BlockBreakEvent triggered by " + player.getName());
        Bukkit.getLogger().info("[EE-XP] Block: " + event.getBlock().getType());
        Bukkit.getLogger().info("[EE-XP] Item in hand: " + item.getType());

        // Obtener el encantamiento TUNNEL
        CustomEnchantment tunnel = EnchantRegistry.getById(EnchantId.TUNNEL);
        if (tunnel == null) {
            Bukkit.getLogger().warning("[EE-XP] ERROR: EnchantId.TUNNEL returned null!");
            return;
        }

        Enchantment bukkitEnchant = tunnel.getBukkitEnchantment();
        if (bukkitEnchant == null) {
            Bukkit.getLogger().warning("[EE-XP] ERROR: getBukkitEnchantment() returned null!");
            return;
        }

        Bukkit.getLogger().info("[EE-XP] Checking if item has TUNNEL enchant...");

        // Comprobar si el ítem tiene el encantamiento
        if (!item.containsEnchantment(bukkitEnchant)) {
            Bukkit.getLogger().info("[EE-XP] Item does NOT have TUNNEL. Ignoring.");
            return;
        }

        Bukkit.getLogger().info("[EE-XP] Item HAS TUNNEL enchant!");

        // Comprobar XP suficiente
        int totalXp = getPlayerTotalXP(player);
        Bukkit.getLogger().info("[EE-XP] Player XP total: " + totalXp);
        Bukkit.getLogger().info("[EE-XP] XP required: " + XP_COST);

        if (totalXp < XP_COST) {
            Bukkit.getLogger().info("[EE-XP] NOT ENOUGH XP. Cancelling event.");
            event.setCancelled(true);
            player.sendMessage("§cNo tienes suficiente XP para activar TUNNEL.");
            return;
        }

        Bukkit.getLogger().info("[EE-XP] Enough XP. Removing XP now...");
        removeXp(player, XP_COST);

        int newTotal = getPlayerTotalXP(player);
        Bukkit.getLogger().info("[EE-XP] XP after removal: " + newTotal);
    }

    // -----------------------------
    // Métodos de XP precisos
    // -----------------------------

    private int getPlayerTotalXP(Player player) {
        int level = player.getLevel();
        float progress = player.getExp();

        Bukkit.getLogger().info("[EE-XP] Calculating XP for " + player.getName());
        Bukkit.getLogger().info("[EE-XP] Level: " + level + ", Progress: " + progress);

        int xpForLevels = getXpForLevel(level);
        int xpForProgress = Math.round(progress * getXpToNextLevel(level));

        Bukkit.getLogger().info("[EE-XP] XP from levels: " + xpForLevels);
        Bukkit.getLogger().info("[EE-XP] XP from progress: " + xpForProgress);

        return xpForLevels + xpForProgress;
    }

    private void removeXp(Player player, int amount) {
        int before = getPlayerTotalXP(player);
        int total = before - amount;
        if (total < 0) total = 0;

        Bukkit.getLogger().info("[EE-XP] Removing " + amount + " XP from " + player.getName());
        Bukkit.getLogger().info("[EE-XP] XP before: " + before + ", XP after: " + total);

        player.setExp(0);
        player.setLevel(0);

        player.giveExp(total);
    }

    private int getXpForLevel(int level) {
        if (level <= 16) return level * level + 6 * level;
        if (level <= 31) return (int) (2.5 * level * level - 40.5 * level + 360);
        return (int) (4.5 * level * level - 162.5 * level + 2220);
    }

    private int getXpToNextLevel(int level) {
        if (level <= 15) return 2 * level + 7;
        if (level <= 30) return 5 * level - 38;
        return 9 * level - 158;
    }
}
