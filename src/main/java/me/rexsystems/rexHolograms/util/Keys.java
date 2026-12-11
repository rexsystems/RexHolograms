package me.rexsystems.rexHolograms.util;

import org.bukkit.NamespacedKey;
import org.bukkit.plugin.Plugin;

public final class Keys {

    private static NamespacedKey hologram;

    private Keys() {
    }

    public static void init(Plugin plugin) {
        hologram = new NamespacedKey(plugin, "hologram");
    }

    /** Marks every display entity that RexHolograms spawns. */
    public static NamespacedKey hologram() {
        return hologram;
    }
}
