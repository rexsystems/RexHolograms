package me.rexsystems.rexHolograms.listener;

import me.rexsystems.rexHolograms.util.Keys;
import org.bukkit.entity.Display;
import org.bukkit.entity.Entity;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.world.EntitiesLoadEvent;

/**
 * Hologram entities are never saved, so any that load from a chunk were left by an older build or a crash.
 */
public final class CleanupListener implements Listener {

    @EventHandler(priority = EventPriority.MONITOR)
    public void onEntitiesLoad(EntitiesLoadEvent event) {
        for (Entity entity : event.getEntities()) {
            if (entity instanceof Display && entity.getPersistentDataContainer().has(Keys.hologram())) {
                entity.remove();
            }
        }
    }
}
