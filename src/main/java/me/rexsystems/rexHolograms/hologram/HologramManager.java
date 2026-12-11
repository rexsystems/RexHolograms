package me.rexsystems.rexHolograms.hologram;

import io.papermc.paper.threadedregions.scheduler.ScheduledTask;
import me.rexsystems.rexHolograms.RexHolograms;
import me.rexsystems.rexHolograms.config.HologramDefaults;
import me.rexsystems.rexHolograms.config.Settings;
import me.rexsystems.rexHolograms.util.SchedulerUtils;
import org.bukkit.Location;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.UnaryOperator;
import java.util.regex.Pattern;

public final class HologramManager {

    private static final Pattern NAME = Pattern.compile("[A-Za-z0-9_-]{1,32}");

    private final RexHolograms plugin;
    private final HologramStore store;
    private final Map<String, Hologram> holograms = new ConcurrentHashMap<>();
    private ScheduledTask ticker;
    private long tick;

    public HologramManager(RexHolograms plugin) {
        this.plugin = plugin;
        this.store = new HologramStore(plugin);
    }

    public static boolean validName(String name) {
        return name != null && NAME.matcher(name).matches();
    }

    public int load() {
        HologramDefaults defaults = plugin.settings().defaults();
        for (HologramSpec spec : store.load(defaults)) {
            if (!validName(spec.name())) {
                plugin.getLogger().warning("Hologram name '" + spec.name() + "' is not valid. Skipping it.");
                continue;
            }
            holograms.put(key(spec.name()), new Hologram(plugin, spec));
        }
        return holograms.size();
    }

    public void start() {
        stopTicker();
        Settings settings = plugin.settings();
        ticker = SchedulerUtils.runSyncTimer(plugin, this::tick, 1L, settings.animationTick());
    }

    public int reload() {
        stopTicker();
        holograms.values().forEach(Hologram::destroy);
        holograms.clear();
        int count = load();
        start();
        return count;
    }

    public void shutdown() {
        stopTicker();
        holograms.values().forEach(Hologram::destroyNow);
        holograms.clear();
    }

    private void stopTicker() {
        SchedulerUtils.cancel(ticker);
        ticker = null;
    }

    private void tick() {
        Settings settings = plugin.settings();
        long step = settings.animationTick();
        tick += step;
        boolean viewersDue = Math.floorMod(tick, settings.viewerCheckTicks()) < step;
        for (Hologram hologram : holograms.values()) {
            hologram.pulse(tick, settings, viewersDue);
        }
    }

    public Hologram get(String name) {
        return name == null ? null : holograms.get(key(name));
    }

    public Collection<Hologram> all() {
        return holograms.values();
    }

    public List<Hologram> sorted() {
        List<Hologram> list = new ArrayList<>(holograms.values());
        list.sort(Comparator.comparing(hologram -> hologram.name().toLowerCase(Locale.ROOT)));
        return list;
    }

    public List<String> names() {
        return sorted().stream().map(Hologram::name).toList();
    }

    public synchronized Hologram create(String name, Location location, List<String> lines) {
        Settings settings = plugin.settings();
        HologramDefaults defaults = settings.defaults();
        HologramSpec spec = new HologramSpec(
                name,
                location.getWorld().getName(),
                location.getX(),
                location.getY(),
                location.getZ(),
                location.getYaw(),
                lines,
                defaults.viewDistance(),
                defaults.updateInterval(),
                defaults.billboard(),
                defaults.background(),
                defaults.shadow(),
                defaults.seeThrough(),
                defaults.alignment(),
                defaults.scale(),
                defaults.lineSpacing(),
                defaults.lineWidth(),
                ""
        );
        return add(spec);
    }

    public synchronized Hologram add(HologramSpec spec) {
        Hologram hologram = new Hologram(plugin, spec);
        Hologram previous = holograms.put(key(spec.name()), hologram);
        if (previous != null) {
            previous.destroy();
        }
        save();
        return hologram;
    }

    public synchronized boolean delete(String name) {
        Hologram removed = holograms.remove(key(name));
        if (removed == null) {
            return false;
        }
        removed.destroy();
        save();
        return true;
    }

    public synchronized boolean edit(String name, UnaryOperator<HologramSpec> change) {
        Hologram hologram = get(name);
        if (hologram == null) {
            return false;
        }
        hologram.spec(change.apply(hologram.spec()));
        save();
        return true;
    }

    public synchronized boolean rename(String name, String target) {
        Hologram hologram = holograms.remove(key(name));
        if (hologram == null) {
            return false;
        }
        hologram.destroy();
        holograms.put(key(target), new Hologram(plugin, hologram.spec().withName(target)));
        save();
        return true;
    }

    private void save() {
        store.save(specs());
    }

    public void saveNow() {
        store.saveNow(specs());
    }

    private List<HologramSpec> specs() {
        return sorted().stream().map(Hologram::spec).toList();
    }

    private static String key(String name) {
        return name.toLowerCase(Locale.ROOT);
    }
}
