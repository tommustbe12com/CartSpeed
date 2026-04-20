package com.tommustbe12.cartSpeed;

import org.bukkit.Bukkit;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Minecart;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class MinecartSpeedManager {

    // Bukkit/Paper minecart default max speed is 0.4 blocks/tick (8 blocks/sec).
    private static final double DEFAULT_MINECART_MAX_SPEED = 0.4D;

    private final JavaPlugin plugin;
    private double globalMultiplier = 1.0D;
    private final Map<UUID, Double> perMinecartMultiplier = new HashMap<>();

    public MinecartSpeedManager(JavaPlugin plugin) {
        this.plugin = plugin;
    }

    public double getGlobalMultiplier() {
        return globalMultiplier;
    }

    public void setGlobalMultiplier(double multiplier) {
        globalMultiplier = multiplier;
    }

    public Map<UUID, Double> getPerMinecartMultiplierView() {
        return Collections.unmodifiableMap(perMinecartMultiplier);
    }

    public void setMinecartMultiplier(UUID uuid, double multiplier) {
        perMinecartMultiplier.put(uuid, multiplier);
    }

    public void clearMinecartMultiplier(UUID uuid) {
        perMinecartMultiplier.remove(uuid);
    }

    public double getEffectiveMultiplier(UUID uuid) {
        return perMinecartMultiplier.getOrDefault(uuid, globalMultiplier);
    }

    public void applyToMinecart(Minecart minecart) {
        double multiplier = getEffectiveMultiplier(minecart.getUniqueId());
        minecart.setMaxSpeed(DEFAULT_MINECART_MAX_SPEED * multiplier);
    }

    public void applyToLoadedMinecarts() {
        for (var world : Bukkit.getWorlds()) {
            for (var entity : world.getEntitiesByClass(Minecart.class)) {
                applyToMinecart(entity);
            }
        }
    }

    public void loadFromConfig() {
        plugin.reloadConfig();

        globalMultiplier = plugin.getConfig().getDouble("global-multiplier", 1.0D);

        perMinecartMultiplier.clear();
        ConfigurationSection section = plugin.getConfig().getConfigurationSection("minecarts");
        if (section == null) {
            return;
        }

        for (String key : section.getKeys(false)) {
            try {
                UUID uuid = UUID.fromString(key);
                double mult = section.getDouble(key);
                perMinecartMultiplier.put(uuid, mult);
            } catch (IllegalArgumentException ignored) {
                plugin.getLogger().warning("Invalid minecart UUID in config: " + key);
            }
        }
    }

    public void saveToConfig() {
        plugin.getConfig().set("global-multiplier", globalMultiplier);

        plugin.getConfig().set("minecarts", null);
        ConfigurationSection section = plugin.getConfig().createSection("minecarts");
        for (var entry : perMinecartMultiplier.entrySet()) {
            section.set(entry.getKey().toString(), entry.getValue());
        }

        plugin.saveConfig();
    }
}

