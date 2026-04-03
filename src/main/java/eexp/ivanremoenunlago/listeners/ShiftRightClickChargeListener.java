package eexp.ivanremoenunlago.listeners;

import eexp.ivanremoenunlago.utils.ChargeConfig;
import eexp.ivanremoenunlago.utils.MessageUtils;
import eexp.ivanremoenunlago.utils.XPUtils;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import su.nightexpress.excellentenchants.api.enchantment.CustomEnchantment;
import su.nightexpress.excellentenchants.enchantment.EnchantRegistry;

import java.util.*;

public class ShiftRightClickChargeListener implements Listener {

    @EventHandler
    public void onShiftRightClick(PlayerInteractEvent event) {

        if (!event.getAction().isRightClick()) return;

        Player player = event.getPlayer();
        if (!player.isSneaking()) return;

        ItemStack item = player.getInventory().getItemInMainHand();
        if (item == null || item.getType().isAir()) return;

        // Si el ítem no tiene ningún encantamiento vanilla → no hacer nada
        if (item.getEnchantments().isEmpty()) return;

        // Lista de encantamientos que se pueden recargar
        List<CustomEnchantment> chargeable = new ArrayList<>();

        for (CustomEnchantment enchant : EnchantRegistry.getRegistered()) {

            Enchantment bukkit = enchant.getBukkitEnchantment();
            if (bukkit == null) continue;

            if (!item.containsEnchantment(bukkit)) continue;
            if (!enchant.isChargeable()) continue;

            int level = item.getEnchantmentLevel(bukkit);
            int current = enchant.getCharges(item);
            int max = enchant.getMaxCharges(level);

            if (current < max) {
                chargeable.add(enchant);
            }
        }

        // Si no hay encantamientos recargables → no hacer nada
        if (chargeable.isEmpty()) return;

        int playerXp = XPUtils.getPlayerTotalXP(player);
        int xpPerCharge = ChargeConfig.getXpPerCharge();

        int totalBuyable = playerXp / xpPerCharge;
        if (totalBuyable <= 0) {
            player.sendMessage(MessageUtils.get("messages.not_enough_xp_charge_any"));
            return;
        }

        Map<CustomEnchantment, Integer> missing = new HashMap<>();
        int totalMissing = 0;

        for (CustomEnchantment enchant : chargeable) {
            int level = item.getEnchantmentLevel(enchant.getBukkitEnchantment());
            int current = enchant.getCharges(item);
            int max = enchant.getMaxCharges(level);

            int need = max - current;
            missing.put(enchant, need);
            totalMissing += need;
        }

        // Si el jugador puede llenar todo
        if (totalBuyable >= totalMissing) {
            for (CustomEnchantment enchant : chargeable) {
                int level = item.getEnchantmentLevel(enchant.getBukkitEnchantment());
                int max = enchant.getMaxCharges(level);
                enchant.setCharges(item, level, max);
            }

            XPUtils.removeXp(player, totalMissing * xpPerCharge);
            player.sendMessage(MessageUtils.get("messages.all_charges_filled"));
            return;
        }

        // Distribución proporcional
        Map<CustomEnchantment, Integer> toAdd = new HashMap<>();
        int remaining = totalBuyable;

        for (CustomEnchantment enchant : chargeable) {
            int need = missing.get(enchant);

            int give = (int) Math.floor((need / (double) totalMissing) * totalBuyable);

            if (give == 0 && need > 0 && remaining > 0) give = 1;

            give = Math.min(give, need);

            toAdd.put(enchant, give);
            remaining -= give;
        }

        // Redistribuir sobrante si queda
        if (remaining > 0) {
            for (CustomEnchantment enchant : chargeable) {
                if (remaining <= 0) break;

                int need = missing.get(enchant);
                int already = toAdd.get(enchant);

                int canGive = need - already;
                if (canGive <= 0) continue;

                int give = Math.min(canGive, remaining);

                toAdd.put(enchant, already + give);
                remaining -= give;
            }
        }

        int totalAdded = 0;

        for (CustomEnchantment enchant : chargeable) {
            int add = toAdd.getOrDefault(enchant, 0);
            if (add <= 0) continue;

            int level = item.getEnchantmentLevel(enchant.getBukkitEnchantment());
            int current = enchant.getCharges(item);

            enchant.setCharges(item, level, current + add);
            totalAdded += add;
        }

        XPUtils.removeXp(player, totalAdded * xpPerCharge);

        player.sendMessage(
                MessageUtils.get("messages.charges_distributed")
                        .replace("%amount%", String.valueOf(totalAdded))
        );
    }
}
