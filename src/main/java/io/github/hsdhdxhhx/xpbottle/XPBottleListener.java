package io.github.hsdhdxhhx.xpbottle;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;

public final class XPBottleListener implements Listener {

    private final BottleManager bottleManager;

    public XPBottleListener(BottleManager bottleManager) {
        this.bottleManager = bottleManager;
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onPlayerInteract(PlayerInteractEvent event) {
        Action action = event.getAction();
        if (action != Action.RIGHT_CLICK_AIR && action != Action.RIGHT_CLICK_BLOCK) {
            return;
        }

        ItemStack item = event.getItem();
        int storedXp = bottleManager.getStoredXp(item);
        if (storedXp <= 0) {
            return;
        }

        event.setCancelled(true);
        event.setUseItemInHand(Event.Result.DENY);

        Player player = event.getPlayer();
        EquipmentSlot hand = event.getHand();
        if (hand == null || item == null) {
            return;
        }

        PlayerInventory inventory = player.getInventory();
        int newAmount = item.getAmount() - 1;
        if (newAmount <= 0) {
            if (hand == EquipmentSlot.HAND) {
                inventory.setItemInMainHand(null);
            } else if (hand == EquipmentSlot.OFF_HAND) {
                inventory.setItemInOffHand(null);
            }
        } else {
            item.setAmount(newAmount);
            if (hand == EquipmentSlot.HAND) {
                inventory.setItemInMainHand(item);
            } else if (hand == EquipmentSlot.OFF_HAND) {
                inventory.setItemInOffHand(item);
            }
        }

        XpUtil.addTotalExperience(player, storedXp);
        player.playSound(player.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 1.0f, 1.0f);
        player.sendMessage(Component.text("Redeemed " + storedXp + " XP.", NamedTextColor.GREEN));
    }
}
