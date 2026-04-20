package com.tommustbe12.cartSpeed;

import org.bukkit.plugin.java.JavaPlugin;

public final class CartSpeed extends JavaPlugin {

    private MinecartSpeedManager minecartSpeedManager;

    @Override
    public void onEnable() {
        saveDefaultConfig();

        minecartSpeedManager = new MinecartSpeedManager(this);
        minecartSpeedManager.loadFromConfig();

        var command = new CartSpeedCommand(this, minecartSpeedManager);
        var pluginCommand = getCommand("cartspeed");
        if (pluginCommand != null) {
            pluginCommand.setExecutor(command);
            pluginCommand.setTabCompleter(command);
        } else {
            getLogger().severe("Command 'cartspeed' not found in plugin.yml");
        }

        getServer().getPluginManager().registerEvents(new MinecartSpeedListener(minecartSpeedManager), this);

        // Apply to currently-loaded minecarts (on /reload or first enable with loaded worlds)
        minecartSpeedManager.applyToLoadedMinecarts();

    }

    @Override
    public void onDisable() {
        if (minecartSpeedManager != null) {
            minecartSpeedManager.saveToConfig();
        }
    }
}
