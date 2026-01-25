package eexp.ivanremoenunlago.listeners;

import eexp.ivanremoenunlago.utils.EnchantCostUtils;
import eexp.ivanremoenunlago.utils.MessageUtils;
import eexp.ivanremoenunlago.utils.XPUtils;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.block.Block;

import su.nightexpress.excellentenchants.api.EnchantRegistry;
import su.nightexpress.excellentenchants.api.enchantment.CustomEnchantment;

import java.util.Arrays;
import java.util.List;

public class BlockBreakEnchantListener implements Listener {

    private static final List<String> MINING_ENCHANTS = Arrays.asList(
            "TUNNEL",
            "VEINMINER",
            "BLAST_MINING",
            "TREEFELLER",
            "SMELTER",
            "TELEKINESIS",
            "LUCKY_MINER",
            "SILK_SPAWNER",
            "GLASS_BREAKER"
    );

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onBlockBreak(BlockBreakEvent event) {

        Player player = event.getPlayer();
        ItemStack item = player.getInventory().getItemInMainHand();
        Block block = event.getBlock();

        for (String enchantId : MINING_ENCHANTS) {

            CustomEnchantment enchant = EnchantRegistry.getById(enchantId);
            if (enchant == null) continue;

            Enchantment bukkitEnchant = enchant.getBukkitEnchantment();
            if (bukkitEnchant == null) continue;

            if (!item.containsEnchantment(bukkitEnchant)) continue;

            int level = item.getEnchantmentLevel(bukkitEnchant);

            int cost = EnchantCostUtils.getCost(enchantId, level);

            // cost <= 0 → desactivado o no configurado
            if (cost <= 0) continue;

            int totalXp = XPUtils.getPlayerTotalXP(player);

            // Si no tiene XP suficiente → NO permitir el encantamiento
            if (totalXp < cost) {

                // Cancelamos el evento original
                event.setCancelled(true);

                // Rompemos el bloque manualmente SIN encantamiento
                block.breakNaturally(item);

                // Mensaje ActionBar
                player.spigot().sendMessage(
                        net.md_5.bungee.api.ChatMessageType.ACTION_BAR,
                        new net.md_5.bungee.api.chat.TextComponent(
                                MessageUtils.get("messages.not_enough_xp")
                                        .replace("%enchant%", enchant.getDisplayName())
                        )
                );

                // Mensaje chat
                player.sendMessage(
                        MessageUtils.get("messages.not_enough_xp")
                                .replace("%enchant%", enchant.getDisplayName())
                );

                return; // No seguimos procesando más encantamientos
            }

            // Cobrar XP (sin mensaje)
            XPUtils.removeXp(player, cost);
        }
    }
}
