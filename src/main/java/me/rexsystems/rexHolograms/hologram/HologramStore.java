package me.rexsystems.rexHolograms.hologram;

import me.rexsystems.rexHolograms.RexHolograms;
import me.rexsystems.rexHolograms.config.HologramDefaults;
import me.rexsystems.rexHolograms.util.SchedulerUtils;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Reads and writes plugins/RexHolograms/holograms.yml.
 */
public final class HologramStore {

    private static final String HEADER = """
            RexHolograms keeps every hologram here.
            Edit holograms in game with /holo, or change this file and run /holo reload.
            Line formats: MiniMessage text, "#ITEM: <material> [spin] [glow] [cmd=<n>] [scale=<n>]",
            "#BLOCK: <material> [spin] [glow] [scale=<n>]" and "#SPACE: <height>".""";

    private final RexHolograms plugin;
    private final File file;
    private final AtomicLong version = new AtomicLong();
    private final Object writeLock = new Object();

    public HologramStore(RexHolograms plugin) {
        this.plugin = plugin;
        this.file = new File(plugin.getDataFolder(), "holograms.yml");
    }

    public List<HologramSpec> load(HologramDefaults defaults) {
        List<HologramSpec> specs = new ArrayList<>();
        if (!file.exists()) {
            return specs;
        }
        YamlConfiguration yaml = YamlConfiguration.loadConfiguration(file);
        ConfigurationSection root = yaml.getConfigurationSection("holograms");
        if (root == null) {
            return specs;
        }
        for (String name : root.getKeys(false)) {
            ConfigurationSection section = root.getConfigurationSection(name);
            if (section == null) {
                continue;
            }
            String world = section.getString("location.world", "");
            if (world == null || world.isBlank()) {
                plugin.getLogger().warning("Hologram '" + name + "' has no world. Skipping it.");
                continue;
            }
            List<String> lines = section.getStringList("lines");
            specs.add(new HologramSpec(
                    name,
                    world,
                    section.getDouble("location.x"),
                    section.getDouble("location.y"),
                    section.getDouble("location.z"),
                    (float) section.getDouble("location.yaw", 0D),
                    lines,
                    Math.max(4D, section.getDouble("view-distance", defaults.viewDistance())),
                    Math.max(1, section.getInt("update-interval", defaults.updateInterval())),
                    section.getString("billboard", defaults.billboard()),
                    section.getString("background", defaults.background()),
                    section.getBoolean("shadow", defaults.shadow()),
                    section.getBoolean("see-through", defaults.seeThrough()),
                    section.getString("alignment", defaults.alignment()),
                    Math.max(0.05D, section.getDouble("scale", defaults.scale())),
                    Math.max(0D, section.getDouble("line-spacing", defaults.lineSpacing())),
                    Math.max(1, section.getInt("line-width", defaults.lineWidth())),
                    section.getString("permission", "")
            ));
        }
        return specs;
    }

    /**
     * Writes off the server thread. Only the newest snapshot is written if saves pile up.
     */
    public void save(Collection<HologramSpec> specs) {
        String content = serialize(specs);
        long mine = version.incrementAndGet();
        SchedulerUtils.async(plugin, () -> {
            synchronized (writeLock) {
                if (version.get() != mine) {
                    return;
                }
                write(content);
            }
        });
    }

    public void saveNow(Collection<HologramSpec> specs) {
        String content = serialize(specs);
        version.incrementAndGet();
        synchronized (writeLock) {
            write(content);
        }
    }

    private String serialize(Collection<HologramSpec> specs) {
        YamlConfiguration yaml = new YamlConfiguration();
        yaml.options().setHeader(List.of(HEADER.split("\n")));
        yaml.createSection("holograms");
        for (HologramSpec spec : specs) {
            String path = "holograms." + spec.name() + ".";
            yaml.set(path + "location.world", spec.world());
            yaml.set(path + "location.x", round(spec.x()));
            yaml.set(path + "location.y", round(spec.y()));
            yaml.set(path + "location.z", round(spec.z()));
            yaml.set(path + "location.yaw", round(spec.yaw()));
            yaml.set(path + "lines", spec.lines());
            yaml.set(path + "view-distance", spec.viewDistance());
            yaml.set(path + "update-interval", spec.updateInterval());
            yaml.set(path + "billboard", spec.billboard());
            yaml.set(path + "background", spec.background());
            yaml.set(path + "shadow", spec.shadow());
            yaml.set(path + "see-through", spec.seeThrough());
            yaml.set(path + "alignment", spec.alignment());
            yaml.set(path + "scale", spec.scale());
            yaml.set(path + "line-spacing", spec.lineSpacing());
            yaml.set(path + "line-width", spec.lineWidth());
            yaml.set(path + "permission", spec.permission());
        }
        return yaml.saveToString();
    }

    private void write(String content) {
        try {
            Path target = file.toPath();
            Files.createDirectories(target.getParent());
            Path temp = target.resolveSibling("holograms.yml.tmp");
            Files.writeString(temp, content, StandardCharsets.UTF_8);
            try {
                Files.move(temp, target, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (IOException atomicFailed) {
                Files.move(temp, target, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException failure) {
            plugin.getLogger().severe("Could not save holograms.yml: " + failure.getMessage());
        }
    }

    private static double round(double value) {
        return Math.round(value * 1000D) / 1000D;
    }
}
