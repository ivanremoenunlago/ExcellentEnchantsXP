package eexp.ivanremoenunlago.listeners;

import eexp.ivanremoenunlago.utils.EnchantCostUtils;
import eexp.ivanremoenunlago.utils.MessageUtils;
import eexp.ivanremoenunlago.utils.XPUtils;
import org.bukkit.entity.Player;
import org.bukkit.entity.LivingEntity;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.enchantments.Enchantment;

import su.nightexpress.excellentenchants.api.EnchantRegistry;
import su.nightexpress.excellentenchants.api.enchantment.CustomEnchantment;

import java.util.Arrays;
import java.util.List;

public class WeaponEnchantListener implements Listener {

    private static final List<String> WEAPON_ENCHANTS = Arrays.asList(
            "BANE_OF_NETHERSPAWN",
            "BLINDNESS",
            "CONFUSION",
            "CURE",
            "CURSE_OF_DEATH",
            "CUTTER",
            "DECAPITATOR",
            "DOUBLE_STRIKE",
            "EXHAUST",
            "ICE_ASPECT",
            "INFERNUS",
            "NIMBLE",
            "PARALYZE",
            "RAGE",
            "ROCKET",
            "SWIPER",
            "TEMPER",
            "THRIFTY",
            "THUNDER",
            "VAMPIRE",
            "VENOM",
            "VILLAGE_DEFENDER",
            "WISDOM",
            "WITHER"
    );

    @EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
    public void onWeaponHit(EntityDamageByEntityEvent event) {

        if (!(event.getDamager() instanceof Player attacker)) return;
        if (!(event.getEntity() instanceof LivingEntity)) return;

        ItemStack weapon = attacker.getInventory().getItemInMainHand();

        for (String enchantId : WEAPON_ENCHANTS) {

            CustomEnchantment enchant = EnchantRegistry.getById(enchantId);
            if (enchant == null) continue;

            Enchantment bukkitEnchant = enchant.getBukkitEnchantment();
            if (bukkitEnchant == null) continue;

            if (!weapon.containsEnchantment(bukkitEnchant)) continue;

            int level = weapon.getEnchantmentLevel(bukkitEnchant);

            int cost = EnchantCostUtils.getCost(enchantId, level);

            if (cost <= 0) continue;

            int totalXp = XPUtils.getPlayerTotalXP(attacker);

            if (totalXp < cost) {
                // Cancelar SOLO el efecto del encantamiento
                event.setCancelled(true);

                attacker.spigot().sendMessage(
                        net.md_5.bungee.api.ChatMessageType.ACTION_BAR,
                        new net.md_5.bungee.api.chat.TextComponent(
                                MessageUtils.get("messages.not_enough_xp")
                                        .replace("%enchant%", enchant.getDisplayName())
                        )
                );

                return;
            }

            // Cobrar XP
            XPUtils.removeXp(attacker, cost);
        }
    }
}
