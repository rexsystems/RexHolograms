package me.rexsystems.rexHolograms.config;

import me.rexsystems.rexHolograms.RexHolograms;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public final class ConfigManager {

    private final RexHolograms plugin;
    private volatile Settings settings;

    public ConfigManager(RexHolograms plugin) {
        this.plugin = plugin;
    }

    public void load() {
        plugin.saveDefaultConfig();
        plugin.reloadConfig();
        new ConfigAutoUpdater(plugin).update();
        plugin.reloadConfig();
        this.settings = read(plugin.getConfig());
    }

    public void reload() {
        load();
    }

    public Settings settings() {
        return settings;
    }

    private Settings read(FileConfiguration config) {
        HologramDefaults fallback = HologramDefaults.fallback();
        HologramDefaults defaults = new HologramDefaults(
                clamp(config.getDouble("defaults.view-distance", fallback.viewDistance()), 4D, 512D),
                Math.max(1, config.getInt("defaults.update-interval", fallback.updateInterval())),
                upper(config.getString("defaults.billboard", fallback.billboard())),
                config.getString("defaults.background", fallback.background()),
                config.getBoolean("defaults.shadow", fallback.shadow()),
                config.getBoolean("defaults.see-through", fallback.seeThrough()),
                upper(config.getString("defaults.alignment", fallback.alignment())),
                clamp(config.getDouble("defaults.scale", fallback.scale()), 0.05D, 20D),
                clamp(config.getDouble("defaults.line-spacing", fallback.lineSpacing()), 0D, 5D),
                Math.max(1, config.getInt("defaults.line-width", fallback.lineWidth()))
        );

        Map<String, Animation> animations = new LinkedHashMap<>();
        ConfigurationSection animationSection = config.getConfigurationSection("animations");
        if (animationSection != null) {
            for (String id : animationSection.getKeys(false)) {
                ConfigurationSection section = animationSection.getConfigurationSection(id);
                if (section == null) {
                    continue;
                }
                List<String> frames = section.getStringList("frames");
                if (frames.isEmpty()) {
                    plugin.getLogger().warning("Animation '" + id + "' has no frames. Skipping it.");
                    continue;
                }
                animations.put(id.toLowerCase(Locale.ROOT), new Animation(section.getInt("interval", 10), frames));
            }
        }

        Map<String, String> messages = new HashMap<>();
        ConfigurationSection messageSection = config.getConfigurationSection("messages");
        if (messageSection != null) {
            for (String key : messageSection.getKeys(false)) {
                if (messageSection.isString(key)) {
                    messages.put(key, messageSection.getString(key, ""));
                }
            }
        }
        messages.putIfAbsent("prefix", "<gray>[<aqua>Holo</aqua>]</gray> ");

        return new Settings(
                Math.max(1, config.getInt("settings.animation-tick", 2)),
                Math.max(1, config.getInt("settings.viewer-check-ticks", 10)),
                config.getDouble("settings.create-height", 2D),
                config.getString("settings.default-line", "<white>Hologram <gray>{name}"),
                Math.max(2, config.getInt("settings.wave-cycle-ticks", 40)),
                Math.max(1, config.getInt("settings.max-lines", 64)),
                defaults,
                clamp(config.getDouble("lines.item-scale", 0.6D), 0.05D, 20D),
                clamp(config.getDouble("lines.block-scale", 0.45D), 0.05D, 20D),
                config.getDouble("lines.spin-speed", 4D),
                animations,
                messages,
                config.getStringList("messages.help")
        );
    }

    private static double clamp(double value, double min, double max) {
        if (Double.isNaN(value)) {
            return min;
        }
        return Math.max(min, Math.min(max, value));
    }

    private static String upper(String value) {
        return value == null ? "" : value.trim().toUpperCase(Locale.ROOT);
    }
}
