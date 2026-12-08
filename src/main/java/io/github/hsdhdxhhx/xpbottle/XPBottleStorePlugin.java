package io.github.hsdhdxhhx.xpbottle;

import org.bukkit.command.PluginCommand;
import org.bukkit.plugin.java.JavaPlugin;

public final class XPBottleStorePlugin extends JavaPlugin {

    @Override
    public void onEnable() {
        saveDefaultConfig();

        BottleManager bottleManager = new BottleManager(this);
        XPBottleCommand commandHandler = new XPBottleCommand(this, bottleManager);

        PluginCommand command = getCommand("xpbottle");
        if (command != null) {
            command.setExecutor(commandHandler);
            command.setTabCompleter(commandHandler);
        }

        getServer().getPluginManager().registerEvents(new XPBottleListener(bottleManager), this);
    }
}
