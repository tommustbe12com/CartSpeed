package com.tommustbe12.cartSpeed;

import org.bukkit.entity.Minecart;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntitySpawnEvent;
import org.bukkit.event.world.ChunkLoadEvent;

public final class MinecartSpeedListener implements Listener {

    private final MinecartSpeedManager minecartSpeedManager;

    public MinecartSpeedListener(MinecartSpeedManager minecartSpeedManager) {
        this.minecartSpeedManager = minecartSpeedManager;
    }

    @EventHandler
    public void onEntityAddToWorld(EntitySpawnEvent event) {
        if (event.getEntity() instanceof Minecart minecart) {
            minecartSpeedManager.applyToMinecart(minecart);
        }
    }

    @EventHandler
    public void onChunkLoad(ChunkLoadEvent event) {
        // Ensure minecarts loaded with the chunk get the configured speed.
        for (var entity : event.getChunk().getEntities()) {
            if (entity instanceof Minecart minecart) {
                minecartSpeedManager.applyToMinecart(minecart);
            }
        }
    }
}

