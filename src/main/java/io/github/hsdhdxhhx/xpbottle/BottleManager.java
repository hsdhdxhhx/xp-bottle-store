package io.github.hsdhdxhhx.xpbottle;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;

import java.util.List;

public final class BottleManager {

    private final NamespacedKey storedXpKey;

    public BottleManager(XPBottleStorePlugin plugin) {
        this.storedXpKey = new NamespacedKey(plugin, "stored_xp");
    }

    public ItemStack createBottle(int xpAmount) {
        ItemStack bottle = new ItemStack(Material.EXPERIENCE_BOTTLE, 1);
        ItemMeta meta = bottle.getItemMeta();
        if (meta != null) {
            meta.displayName(Component.text("Stored XP Bottle (" + xpAmount + " XP)", NamedTextColor.GREEN)
                    .decoration(TextDecoration.ITALIC, false));
            meta.lore(List.of(
                    Component.text("Right-click to redeem " + xpAmount + " XP", NamedTextColor.GRAY)
                            .decoration(TextDecoration.ITALIC, false)
            ));
            meta.getPersistentDataContainer().set(storedXpKey, PersistentDataType.INTEGER, xpAmount);
            bottle.setItemMeta(meta);
        }
        return bottle;
    }

    public int getStoredXp(ItemStack item) {
        if (item == null || item.getType() != Material.EXPERIENCE_BOTTLE || !item.hasItemMeta()) {
            return 0;
        }
        ItemMeta meta = item.getItemMeta();
        if (meta == null) {
            return 0;
        }
        PersistentDataContainer pdc = meta.getPersistentDataContainer();
        Integer stored = pdc.get(storedXpKey, PersistentDataType.INTEGER);
        return stored != null && stored > 0 ? stored : 0;
    }
}
