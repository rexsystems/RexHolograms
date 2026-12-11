package me.rexsystems.rexHolograms.util;

import io.papermc.paper.threadedregions.scheduler.ScheduledTask;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;


public final class SchedulerUtils {

    private SchedulerUtils() {
    }

    public static ScheduledTask runSyncTimer(Plugin plugin, Runnable task, long delayTicks, long periodTicks) {
        return Bukkit.getGlobalRegionScheduler().runAtFixedRate(plugin, scheduledTask -> task.run(),
                Math.max(1L, delayTicks), Math.max(1L, periodTicks));
    }

    public static boolean runAtChunk(Plugin plugin, World world, int chunkX, int chunkZ, Runnable task) {
        if (plugin == null || world == null || task == null || !plugin.isEnabled()) {
            return false;
        }
        try {
            Bukkit.getRegionScheduler().run(plugin, world, chunkX, chunkZ, scheduledTask -> task.run());
            return true;
        } catch (Throwable failure) {
            return false;
        }
    }

    public static boolean runAtLocation(Plugin plugin, Location location, Runnable task) {
        if (location == null || location.getWorld() == null) {
            return false;
        }
        return runAtChunk(plugin, location.getWorld(), location.getBlockX() >> 4, location.getBlockZ() >> 4, task);
    }

    /**
     * Runs right away when the current thread owns the player, otherwise on the player's own scheduler.
     */
    public static void forPlayer(Plugin plugin, Player player, Runnable task) {
        if (plugin == null || player == null || task == null) {
            return;
        }
        if (Bukkit.isOwnedByCurrentRegion(player)) {
            task.run();
            return;
        }
        if (!plugin.isEnabled()) {
            return;
        }
        player.getScheduler().run(plugin, scheduledTask -> task.run(), null);
    }

    public static void forEntity(Plugin plugin, Entity entity, Runnable task) {
        if (plugin == null || entity == null || task == null || !plugin.isEnabled()) {
            return;
        }
        entity.getScheduler().run(plugin, scheduledTask -> task.run(), null);
    }

    public static void async(Plugin plugin, Runnable task) {
        if (plugin == null || task == null) {
            return;
        }
        if (!plugin.isEnabled()) {
            task.run();
            return;
        }
        Bukkit.getAsyncScheduler().runNow(plugin, scheduledTask -> task.run());
    }

    public static void cancel(ScheduledTask task) {
        if (task != null) {
            task.cancel();
        }
    }
}
