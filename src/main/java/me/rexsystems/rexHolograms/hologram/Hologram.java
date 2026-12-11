package me.rexsystems.rexHolograms.hologram;

import me.rexsystems.rexHolograms.RexHolograms;
import me.rexsystems.rexHolograms.config.Settings;
import me.rexsystems.rexHolograms.util.SchedulerUtils;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

public final class Hologram {

    /**
     * The spec with its lines parsed, plus what the renderer needs to know about them.
     *
     * @param personal each viewer gets their own entities, because a line depends on who is looking
     * @param animated some text changes over time
     * @param spinning some item or block line turns
     */
    public record Compiled(HologramSpec spec, List<LineSpec> lines, boolean personal, boolean animated,
                           boolean spinning) {
    }

    private final RexHolograms plugin;
    private final HologramRenderer renderer;
    private final AtomicBoolean pending = new AtomicBoolean();
    private volatile Compiled compiled;

    Hologram(RexHolograms plugin, HologramSpec spec) {
        this.plugin = plugin;
        this.renderer = new HologramRenderer(plugin);
        this.compiled = compile(spec);
    }

    public HologramSpec spec() {
        return compiled.spec();
    }

    public String name() {
        return compiled.spec().name();
    }

    public Location location() {
        HologramSpec spec = compiled.spec();
        World world = Bukkit.getWorld(spec.world());
        return world == null ? null : new Location(world, spec.x(), spec.y(), spec.z(), spec.yaw(), 0F);
    }

    void spec(HologramSpec spec) {
        this.compiled = compile(spec);
        renderer.invalidate();
    }

    void destroy() {
        renderer.invalidate();
    }

    void destroyNow() {
        renderer.destroyNow();
    }

    void pulse(long tick, Settings settings, boolean viewersDue) {
        Compiled current = compiled;
        HologramSpec spec = current.spec();
        boolean dirty = renderer.dirty();
        boolean refresh = current.personal() && Math.floorMod(tick, spec.updateInterval()) < settings.animationTick();
        boolean animate = current.animated() || current.spinning();
        if (!dirty && !viewersDue && !refresh && !animate) {
            return;
        }
        World world = Bukkit.getWorld(spec.world());
        if (world == null) {
            return;
        }
        int chunkX = ((int) Math.floor(spec.x())) >> 4;
        int chunkZ = ((int) Math.floor(spec.z())) >> 4;
        if (!chunkLoaded(world, chunkX, chunkZ)) {
            return;
        }
        if (!pending.compareAndSet(false, true)) {
            return;
        }
        boolean scheduled = SchedulerUtils.runAtChunk(plugin, world, chunkX, chunkZ, () -> {
            try {
                renderer.update(compiled, tick, refresh, viewersDue || dirty);
            } catch (Throwable failure) {
                plugin.getLogger().warning("Could not update hologram '" + name() + "': " + failure.getMessage());
            } finally {
                pending.set(false);
            }
        });
        if (!scheduled) {
            pending.set(false);
        }
    }

    private static boolean chunkLoaded(World world, int chunkX, int chunkZ) {
        try {
            return world.isChunkLoaded(chunkX, chunkZ);
        } catch (Throwable ignored) {
            // If this thread may not ask, let the region task decide.
            return true;
        }
    }

    private static Compiled compile(HologramSpec spec) {
        boolean papiInstalled = Bukkit.getPluginManager().getPlugin("PlaceholderAPI") != null;
        List<LineSpec> lines = new ArrayList<>(spec.lines().size());
        boolean personal = false;
        boolean animated = false;
        boolean spinning = false;
        for (String raw : spec.lines()) {
            LineSpec line = LineParser.parse(raw);
            lines.add(line);
            if (line instanceof LineSpec.Text text) {
                personal |= text.player() || (text.papi() && papiInstalled);
                animated |= text.animated();
            }
            spinning |= line.spins();
        }
        return new Compiled(spec, List.copyOf(lines), personal, animated, spinning);
    }
}
