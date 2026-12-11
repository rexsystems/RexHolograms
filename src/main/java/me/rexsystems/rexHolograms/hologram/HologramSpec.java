package me.rexsystems.rexHolograms.hologram;

import java.util.ArrayList;
import java.util.List;

/**
 * Everything saved for one hologram. Immutable: every edit makes a new one.
 */
public record HologramSpec(
        String name,
        String world,
        double x,
        double y,
        double z,
        float yaw,
        List<String> lines,
        double viewDistance,
        int updateInterval,
        String billboard,
        String background,
        boolean shadow,
        boolean seeThrough,
        String alignment,
        double scale,
        double lineSpacing,
        int lineWidth,
        String permission
) {

    public HologramSpec {
        lines = List.copyOf(lines);
        permission = permission == null ? "" : permission.trim();
    }

    public HologramSpec withName(String newName) {
        return new HologramSpec(newName, world, x, y, z, yaw, lines, viewDistance, updateInterval, billboard,
                background, shadow, seeThrough, alignment, scale, lineSpacing, lineWidth, permission);
    }

    public HologramSpec withPosition(String newWorld, double newX, double newY, double newZ, float newYaw) {
        return new HologramSpec(name, newWorld, newX, newY, newZ, newYaw, lines, viewDistance, updateInterval,
                billboard, background, shadow, seeThrough, alignment, scale, lineSpacing, lineWidth, permission);
    }

    public HologramSpec withLines(List<String> newLines) {
        return new HologramSpec(name, world, x, y, z, yaw, newLines, viewDistance, updateInterval, billboard,
                background, shadow, seeThrough, alignment, scale, lineSpacing, lineWidth, permission);
    }

    public HologramSpec withLine(int index, String line) {
        List<String> copy = new ArrayList<>(lines);
        copy.set(index, line);
        return withLines(copy);
    }

    public HologramSpec insertLine(int index, String line) {
        List<String> copy = new ArrayList<>(lines);
        copy.add(index, line);
        return withLines(copy);
    }

    public HologramSpec removeLine(int index) {
        List<String> copy = new ArrayList<>(lines);
        copy.remove(index);
        return withLines(copy);
    }

    public HologramSpec withViewDistance(double value) {
        return new HologramSpec(name, world, x, y, z, yaw, lines, value, updateInterval, billboard, background,
                shadow, seeThrough, alignment, scale, lineSpacing, lineWidth, permission);
    }

    public HologramSpec withUpdateInterval(int value) {
        return new HologramSpec(name, world, x, y, z, yaw, lines, viewDistance, value, billboard, background,
                shadow, seeThrough, alignment, scale, lineSpacing, lineWidth, permission);
    }

    public HologramSpec withBillboard(String value) {
        return new HologramSpec(name, world, x, y, z, yaw, lines, viewDistance, updateInterval, value, background,
                shadow, seeThrough, alignment, scale, lineSpacing, lineWidth, permission);
    }

    public HologramSpec withBackground(String value) {
        return new HologramSpec(name, world, x, y, z, yaw, lines, viewDistance, updateInterval, billboard, value,
                shadow, seeThrough, alignment, scale, lineSpacing, lineWidth, permission);
    }

    public HologramSpec withShadow(boolean value) {
        return new HologramSpec(name, world, x, y, z, yaw, lines, viewDistance, updateInterval, billboard,
                background, value, seeThrough, alignment, scale, lineSpacing, lineWidth, permission);
    }

    public HologramSpec withSeeThrough(boolean value) {
        return new HologramSpec(name, world, x, y, z, yaw, lines, viewDistance, updateInterval, billboard,
                background, shadow, value, alignment, scale, lineSpacing, lineWidth, permission);
    }

    public HologramSpec withAlignment(String value) {
        return new HologramSpec(name, world, x, y, z, yaw, lines, viewDistance, updateInterval, billboard,
                background, shadow, seeThrough, value, scale, lineSpacing, lineWidth, permission);
    }

    public HologramSpec withScale(double value) {
        return new HologramSpec(name, world, x, y, z, yaw, lines, viewDistance, updateInterval, billboard,
                background, shadow, seeThrough, alignment, value, lineSpacing, lineWidth, permission);
    }

    public HologramSpec withLineSpacing(double value) {
        return new HologramSpec(name, world, x, y, z, yaw, lines, viewDistance, updateInterval, billboard,
                background, shadow, seeThrough, alignment, scale, value, lineWidth, permission);
    }

    public HologramSpec withLineWidth(int value) {
        return new HologramSpec(name, world, x, y, z, yaw, lines, viewDistance, updateInterval, billboard,
                background, shadow, seeThrough, alignment, scale, lineSpacing, value, permission);
    }

    public HologramSpec withPermission(String value) {
        return new HologramSpec(name, world, x, y, z, yaw, lines, viewDistance, updateInterval, billboard,
                background, shadow, seeThrough, alignment, scale, lineSpacing, lineWidth, value);
    }
}
