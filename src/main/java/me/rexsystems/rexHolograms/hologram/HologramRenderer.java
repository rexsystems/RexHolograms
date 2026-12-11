package me.rexsystems.rexHolograms.hologram;

import me.rexsystems.rexHolograms.RexHolograms;
import me.rexsystems.rexHolograms.config.Settings;
import me.rexsystems.rexHolograms.text.Placeholders;
import me.rexsystems.rexHolograms.text.TextParser;
import me.rexsystems.rexHolograms.text.TextTemplates;
import me.rexsystems.rexHolograms.util.SchedulerUtils;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.BlockDisplay;
import org.bukkit.entity.Display;
import org.bukkit.entity.ItemDisplay;
import org.bukkit.entity.Player;
import org.bukkit.entity.TextDisplay;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * Owns the display entities of one hologram.
 * <p>
 * A hologram whose text is the same for everyone gets one set of entities that every nearby player sees.
 * A hologram with {player} or PlaceholderAPI placeholders gets one set per nearby player, each visible only
 * to that player, so everyone reads their own values.
 * <p>
 * {@link #update} runs on the region that owns the hologram's chunk. Edits from commands call
 * {@link #invalidate}, which hands the old entities back to that region for removal.
 */
final class HologramRenderer {

    private record Slot(LineSpec line, Display display) {
    }

    private final RexHolograms plugin;
    private List<Slot> shared = List.of();
    private final Map<UUID, List<Slot>> personal = new HashMap<>();
    private final Map<Display, String> resolved = new IdentityHashMap<>();
    private final Map<Display, Component> lastText = new IdentityHashMap<>();
    private final Set<UUID> shownTo = new HashSet<>();
    private Location anchor;
    private volatile boolean dirty = true;

    HologramRenderer(RexHolograms plugin) {
        this.plugin = plugin;
    }

    boolean dirty() {
        return dirty;
    }

    synchronized void update(Hologram.Compiled compiled, long tick, boolean refresh, boolean viewersDue) {
        HologramSpec spec = compiled.spec();
        World world = Bukkit.getWorld(spec.world());
        if (world == null) {
            return;
        }
        int chunkX = ((int) Math.floor(spec.x())) >> 4;
        int chunkZ = ((int) Math.floor(spec.z())) >> 4;
        if (!Bukkit.isOwnedByCurrentRegion(world, chunkX, chunkZ) || !world.isChunkLoaded(chunkX, chunkZ)) {
            return;
        }
        boolean forced = dirty;
        dirty = false;
        Location base = new Location(world, spec.x(), spec.y(), spec.z(), spec.yaw(), 0F);
        Settings settings = plugin.settings();
        if (compiled.personal()) {
            updatePersonal(compiled, base, settings, tick, refresh, viewersDue || forced);
        } else {
            updateShared(compiled, base, settings, tick, viewersDue || forced);
        }
    }

    private void updateShared(Hologram.Compiled compiled, Location base, Settings settings, long tick,
                              boolean viewersDue) {
        if (!personal.isEmpty()) {
            personal.values().forEach(this::remove);
            personal.clear();
        }
        String permission = compiled.spec().permission();
        boolean spawned = false;
        if (broken(shared, compiled)) {
            remove(shared);
            shownTo.clear();
            shared = spawn(compiled, base, settings, null, tick);
            spawned = true;
        }
        if (!permission.isEmpty() && (spawned || viewersDue)) {
            for (Player player : base.getNearbyPlayers(compiled.spec().viewDistance())) {
                boolean allowed = player.hasPermission(permission);
                if (allowed && shownTo.add(player.getUniqueId())) {
                    show(player, shared);
                } else if (!allowed && shownTo.remove(player.getUniqueId())) {
                    hide(player, shared);
                }
            }
        }
        if (!spawned && compiled.animated()) {
            texts(shared, null, settings, tick, false, true);
        }
        if (compiled.spinning()) {
            spin(shared, settings, tick);
        }
    }

    private void updatePersonal(Hologram.Compiled compiled, Location base, Settings settings, long tick,
                                boolean refresh, boolean viewersDue) {
        if (!shared.isEmpty()) {
            remove(shared);
            shared = List.of();
            shownTo.clear();
        }
        Set<UUID> fresh = new HashSet<>();
        if (viewersDue) {
            Set<UUID> viewers = new HashSet<>();
            String permission = compiled.spec().permission();
            for (Player player : base.getNearbyPlayers(compiled.spec().viewDistance())) {
                if (!permission.isEmpty() && !player.hasPermission(permission)) {
                    continue;
                }
                UUID id = player.getUniqueId();
                viewers.add(id);
                List<Slot> slots = personal.get(id);
                if (slots == null || broken(slots, compiled)) {
                    if (slots != null) {
                        remove(slots);
                    }
                    slots = spawn(compiled, base, settings, player, tick);
                    personal.put(id, slots);
                    show(player, slots);
                    fresh.add(id);
                }
            }
            Iterator<Map.Entry<UUID, List<Slot>>> iterator = personal.entrySet().iterator();
            while (iterator.hasNext()) {
                Map.Entry<UUID, List<Slot>> entry = iterator.next();
                if (!viewers.contains(entry.getKey())) {
                    remove(entry.getValue());
                    iterator.remove();
                }
            }
        }
        boolean animate = compiled.animated();
        for (Iterator<Map.Entry<UUID, List<Slot>>> iterator = personal.entrySet().iterator(); iterator.hasNext(); ) {
            Map.Entry<UUID, List<Slot>> entry = iterator.next();
            if (fresh.contains(entry.getKey())) {
                continue;
            }
            Player player = Bukkit.getPlayer(entry.getKey());
            if (player == null) {
                remove(entry.getValue());
                iterator.remove();
                continue;
            }
            if (refresh || animate) {
                texts(entry.getValue(), player, settings, tick, refresh, !refresh);
            }
            if (compiled.spinning()) {
                spin(entry.getValue(), settings, tick);
            }
        }
    }

    /**
     * @param resolve      run {player} and PlaceholderAPI again instead of reusing the last values
     * @param animatedOnly skip lines that do not change between refreshes
     */
    private void texts(List<Slot> slots, Player player, Settings settings, long tick, boolean resolve,
                       boolean animatedOnly) {
        for (Slot slot : slots) {
            if (!(slot.line() instanceof LineSpec.Text text) || !(slot.display() instanceof TextDisplay display)) {
                continue;
            }
            if (animatedOnly && !text.animated()) {
                continue;
            }
            if (!display.isValid()) {
                continue;
            }
            Component component = render(display, text, player, settings, tick, resolve);
            if (!component.equals(lastText.get(display))) {
                display.text(component);
                lastText.put(display, component);
            }
        }
    }

    private Component render(Display display, LineSpec.Text text, Player player, Settings settings, long tick,
                             boolean resolve) {
        String base = resolved.get(display);
        if (resolve || base == null) {
            base = resolve(text.raw(), player);
            resolved.put(display, base);
        }
        String value = TextTemplates.expand(base, settings.animations(), tick, settings.waveCycleTicks());
        if (player != null && text.animated() && value.indexOf('%') >= 0) {
            // Frames may carry their own placeholders.
            value = Placeholders.apply(player, value);
        }
        return TextParser.parse(value);
    }

    private static String resolve(String raw, Player player) {
        if (player == null) {
            return raw;
        }
        String value = raw.replace("{player}", TextParser.escapeValue(player.getName()));
        return Placeholders.apply(player, value);
    }

    private void spin(List<Slot> slots, Settings settings, long tick) {
        int duration = settings.animationTick();
        float angle = (float) Math.toRadians((tick * settings.spinSpeed()) % 360D);
        for (Slot slot : slots) {
            if (!slot.line().spins() || !slot.display().isValid()) {
                continue;
            }
            Display display = slot.display();
            display.setInterpolationDelay(0);
            display.setInterpolationDuration(duration);
            if (slot.line() instanceof LineSpec.Item item && display instanceof ItemDisplay) {
                float size = (float) Layout.itemSize(item, settings.itemScale());
                display.setTransformation(Displays.itemTransform(size, angle));
            } else if (slot.line() instanceof LineSpec.Block block && display instanceof BlockDisplay) {
                float size = (float) Layout.blockSize(block, settings.blockScale());
                display.setTransformation(Displays.blockTransform(size, angle));
            }
        }
    }

    private List<Slot> spawn(Hologram.Compiled compiled, Location base, Settings settings, Player viewer,
                             long tick) {
        HologramSpec spec = compiled.spec();
        World world = base.getWorld();
        boolean visible = viewer == null && spec.permission().isEmpty();
        List<Slot> slots = new ArrayList<>();
        double top = 0D;
        for (LineSpec line : compiled.lines()) {
            double height = Layout.height(line, spec.scale(), spec.lineSpacing(), settings.itemScale(),
                    settings.blockScale());
            Location at = base.clone();
            at.setY(base.getY() + Layout.entityOffset(line, top, height));
            top -= height;
            Display display = switch (line) {
                case LineSpec.Text text -> {
                    TextDisplay created = Displays.text(world, at, spec, Component.empty(), visible);
                    Component component = render(created, text, viewer, settings, tick, true);
                    created.text(component);
                    lastText.put(created, component);
                    yield created;
                }
                case LineSpec.Item item -> Displays.item(world, at, spec, item,
                        Layout.itemSize(item, settings.itemScale()), visible);
                case LineSpec.Block block -> Displays.block(world, at, spec, block,
                        Layout.blockSize(block, settings.blockScale()), visible);
                case LineSpec.Space ignored -> null;
            };
            if (display != null) {
                slots.add(new Slot(line, display));
            }
        }
        anchor = base.clone();
        return List.copyOf(slots);
    }

    private static boolean broken(List<Slot> slots, Hologram.Compiled compiled) {
        long expected = compiled.lines().stream().filter(LineSpec::spawnsEntity).count();
        if (slots.size() != expected) {
            return true;
        }
        for (Slot slot : slots) {
            if (!slot.display().isValid()) {
                return true;
            }
        }
        return false;
    }

    private void show(Player player, List<Slot> slots) {
        if (slots.isEmpty()) {
            return;
        }
        SchedulerUtils.forPlayer(plugin, player, () -> {
            for (Slot slot : slots) {
                if (slot.display().isValid()) {
                    player.showEntity(plugin, slot.display());
                }
            }
        });
    }

    private void hide(Player player, List<Slot> slots) {
        if (slots.isEmpty()) {
            return;
        }
        SchedulerUtils.forPlayer(plugin, player, () -> {
            for (Slot slot : slots) {
                if (slot.display().isValid()) {
                    player.hideEntity(plugin, slot.display());
                }
            }
        });
    }

    private void remove(List<Slot> slots) {
        for (Slot slot : slots) {
            Display display = slot.display();
            resolved.remove(display);
            lastText.remove(display);
            if (display.isValid()) {
                display.remove();
            }
        }
    }

    /**
     * Drops every entity so the next update builds the hologram again from its current spec.
     */
    synchronized void invalidate() {
        List<Display> all = takeAll();
        Location old = anchor;
        anchor = null;
        dirty = true;
        if (all.isEmpty()) {
            return;
        }
        Runnable removal = () -> {
            for (Display display : all) {
                if (display.isValid()) {
                    display.remove();
                }
            }
        };
        if (old == null || !SchedulerUtils.runAtLocation(plugin, old, removal)) {
            try {
                removal.run();
            } catch (Throwable ignored) {
                // Non-persistent entities go away with their chunk anyway.
            }
        }
    }

    /**
     * Used on shutdown, when no more tasks can be scheduled.
     */
    synchronized void destroyNow() {
        for (Display display : takeAll()) {
            try {
                if (display.isValid()) {
                    display.remove();
                }
            } catch (Throwable ignored) {
                // Non-persistent entities are not saved, so the server drops them on its own.
            }
        }
        anchor = null;
        dirty = true;
    }

    private List<Display> takeAll() {
        List<Display> all = new ArrayList<>();
        shared.forEach(slot -> all.add(slot.display()));
        personal.values().forEach(slots -> slots.forEach(slot -> all.add(slot.display())));
        shared = List.of();
        personal.clear();
        shownTo.clear();
        resolved.clear();
        lastText.clear();
        return all;
    }
}
