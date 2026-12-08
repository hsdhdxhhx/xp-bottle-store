package io.github.hsdhdxhhx.xpbottle;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public final class XPBottleCommand implements CommandExecutor, TabCompleter {

    private static final List<String> AMOUNT_SUGGESTIONS = List.of("all", "100", "500", "1000");

    private final XPBottleStorePlugin plugin;
    private final BottleManager bottleManager;

    public XPBottleCommand(XPBottleStorePlugin plugin, BottleManager bottleManager) {
        this.plugin = plugin;
        this.bottleManager = bottleManager;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length != 1) {
            sender.sendMessage(Component.text("Usage: /xpbottle <amount|all|reload>", NamedTextColor.YELLOW));
            return true;
        }

        String arg = args[0].toLowerCase(Locale.ROOT);

        if (arg.equals("reload")) {
            if (!sender.hasPermission("xpbottlestore.admin")) {
                sender.sendMessage(Component.text("You do not have permission to reload XPBottleStore.", NamedTextColor.RED));
                return true;
            }
            plugin.reloadConfig();
            sender.sendMessage(Component.text("XPBottleStore configuration reloaded.", NamedTextColor.GREEN));
            return true;
        }

        if (!(sender instanceof Player player)) {
            sender.sendMessage(Component.text("Only players can store experience into bottles.", NamedTextColor.RED));
            return true;
        }

        if (!player.hasPermission("xpbottlestore.use")) {
            player.sendMessage(Component.text("You do not have permission to use /xpbottle.", NamedTextColor.RED));
            return true;
        }

        int currentXp = XpUtil.getTotalExperience(player);
        int minXp = Math.max(1, plugin.getConfig().getInt("min-xp", 10));
        int maxXp = Math.max(minXp, plugin.getConfig().getInt("max-xp", 100000));
        double taxPercent = Math.max(0.0, Math.min(99.0, plugin.getConfig().getDouble("tax-percent", 0.0)));
        boolean requireEmptyBottle = plugin.getConfig().getBoolean("require-empty-bottle", false);

        int requestedXp;
        if (arg.equals("all")) {
            requestedXp = Math.min(currentXp, maxXp);
        } else {
            try {
                requestedXp = Integer.parseInt(arg);
            } catch (NumberFormatException ex) {
                player.sendMessage(Component.text("Invalid amount. Use a positive number or 'all'.", NamedTextColor.RED));
                return true;
            }
        }

        if (requestedXp <= 0) {
            player.sendMessage(Component.text("You do not have enough XP to store.", NamedTextColor.RED));
            return true;
        }

        if (requestedXp < minXp) {
            player.sendMessage(Component.text("Minimum XP to store is " + minXp + ".", NamedTextColor.RED));
            return true;
        }

        if (requestedXp > maxXp) {
            player.sendMessage(Component.text("Maximum XP per bottle is " + maxXp + ".", NamedTextColor.RED));
            return true;
        }

        if (currentXp < requestedXp) {
            player.sendMessage(Component.text("Not enough XP. You currently have " + currentXp + " XP.", NamedTextColor.RED));
            return true;
        }

        int tax = (int) Math.floor(requestedXp * (taxPercent / 100.0));
        int storedXp = requestedXp - tax;
        if (storedXp <= 0) {
            player.sendMessage(Component.text("Stored XP after tax must be at least 1.", NamedTextColor.RED));
            return true;
        }

        PlayerInventory inventory = player.getInventory();
        if (requireEmptyBottle) {
            if (!inventory.contains(Material.GLASS_BOTTLE, 1)) {
                player.sendMessage(Component.text("You need an empty glass bottle in your inventory.", NamedTextColor.RED));
                return true;
            }
            removeOneGlassBottle(inventory);
        }

        XpUtil.setTotalExperience(player, currentXp - requestedXp);

        ItemStack bottle = bottleManager.createBottle(storedXp);
        Map<Integer, ItemStack> overflow = inventory.addItem(bottle);
        for (ItemStack leftover : overflow.values()) {
            player.getWorld().dropItemNaturally(player.getLocation(), leftover);
        }

        if (tax > 0) {
            player.sendMessage(Component.text(
                    "Stored " + storedXp + " XP in a bottle (" + tax + " XP tax).",
                    NamedTextColor.GREEN
            ));
        } else {
            player.sendMessage(Component.text(
                    "Stored " + storedXp + " XP in a bottle.",
                    NamedTextColor.GREEN
            ));
        }
        return true;
    }

    private void removeOneGlassBottle(PlayerInventory inventory) {
        ItemStack[] contents = inventory.getContents();
        for (int i = 0; i < contents.length; i++) {
            ItemStack item = contents[i];
            if (item != null && item.getType() == Material.GLASS_BOTTLE) {
                if (item.getAmount() > 1) {
                    item.setAmount(item.getAmount() - 1);
                } else {
                    inventory.setItem(i, null);
                }
                return;
            }
        }
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length != 1) {
            return List.of();
        }
        String prefix = args[0].toLowerCase(Locale.ROOT);
        List<String> suggestions = new ArrayList<>();
        if (sender.hasPermission("xpbottlestore.use")) {
            for (String option : AMOUNT_SUGGESTIONS) {
                if (option.startsWith(prefix)) {
                    suggestions.add(option);
                }
            }
        }
        if (sender.hasPermission("xpbottlestore.admin") && "reload".startsWith(prefix)) {
            suggestions.add("reload");
        }
        return suggestions;
    }
}
