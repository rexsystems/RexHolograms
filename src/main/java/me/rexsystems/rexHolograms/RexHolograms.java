package me.rexsystems.rexHolograms;

import me.rexsystems.rexHolograms.command.HologramCommand;
import me.rexsystems.rexHolograms.config.ConfigManager;
import me.rexsystems.rexHolograms.config.Settings;
import me.rexsystems.rexHolograms.hologram.HologramManager;
import me.rexsystems.rexHolograms.listener.CleanupListener;
import me.rexsystems.rexHolograms.util.Keys;
import org.bukkit.command.PluginCommand;
import org.bstats.bukkit.Metrics;
import org.bukkit.plugin.java.JavaPlugin;

public final class RexHolograms extends JavaPlugin {

    private static final int BSTATS_PLUGIN_ID = 36003;

    private ConfigManager configManager;
    private HologramManager holograms;

    @Override
    public void onEnable() {
        Keys.init(this);
        this.configManager = new ConfigManager(this);
        this.configManager.load();
        this.holograms = new HologramManager(this);
        int count = holograms.load();

        getServer().getPluginManager().registerEvents(new CleanupListener(), this);

        HologramCommand command = new HologramCommand(this);
        PluginCommand pluginCommand = getCommand("rexholograms");
        if (pluginCommand != null) {
            pluginCommand.setExecutor(command);
            pluginCommand.setTabCompleter(command);
        }

        holograms.start();
        new Metrics(this, BSTATS_PLUGIN_ID);
        getLogger().info("RexHolograms enabled with " + count + " hologram(s).");
    }

    @Override
    public void onDisable() {
        if (holograms != null) {
            holograms.shutdown();
        }
        getLogger().info("RexHolograms disabled.");
    }

    public int reloadPlugin() {
        configManager.reload();
        return holograms.reload();
    }

    public Settings settings() {
        return configManager.settings();
    }

    public HologramManager holograms() {
        return holograms;
    }
}
