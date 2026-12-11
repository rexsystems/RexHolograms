package me.rexsystems.rexHolograms.hologram;

import me.rexsystems.rexHolograms.util.Keys;
import net.kyori.adventure.text.Component;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.entity.BlockDisplay;
import org.bukkit.entity.Display;
import org.bukkit.entity.ItemDisplay;
import org.bukkit.entity.TextDisplay;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.util.Transformation;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.util.Locale;
import java.util.function.Consumer;

/**
 * Spawns and shapes the display entities behind each line.
 */
final class Displays {

    private Displays() {
    }

    static TextDisplay text(World world, Location at, HologramSpec spec, Component initial, boolean visible) {
        Consumer<TextDisplay> setup = display -> {
            common(display, spec, visible);
            display.setBillboard(billboard(spec.billboard(), Display.Billboard.CENTER));
            display.text(initial);
            display.setLineWidth(Math.max(1, spec.lineWidth()));
            display.setShadowed(spec.shadow());
            display.setSeeThrough(spec.seeThrough());
            display.setAlignment(alignment(spec.alignment()));
            applyBackground(display, spec.background());
            float scale = (float) spec.scale();
            display.setTransformation(new Transformation(new Vector3f(), new Quaternionf(),
                    new Vector3f(scale, scale, scale), new Quaternionf()));
        };
        return world.spawn(at, TextDisplay.class, setup);
    }

    static ItemDisplay item(World world, Location at, HologramSpec spec, LineSpec.Item line, double size,
                            boolean visible) {
        Consumer<ItemDisplay> setup = display -> {
            common(display, spec, visible);
            display.setBillboard(line.spin() ? Display.Billboard.FIXED
                    : billboard(spec.billboard(), Display.Billboard.CENTER));
            display.setItemStack(itemStack(line));
            display.setItemDisplayTransform(ItemDisplay.ItemDisplayTransform.NONE);
            display.setGlowing(line.glow());
            display.setTransformation(itemTransform((float) size, 0F));
        };
        return world.spawn(at, ItemDisplay.class, setup);
    }

    static BlockDisplay block(World world, Location at, HologramSpec spec, LineSpec.Block line, double size,
                              boolean visible) {
        Consumer<BlockDisplay> setup = display -> {
            common(display, spec, visible);
            display.setBillboard(Display.Billboard.FIXED);
            Material material = material(line.material());
            display.setBlock((material.isBlock() ? material : Material.BARRIER).createBlockData());
            display.setGlowing(line.glow());
            display.setTransformation(blockTransform((float) size, 0F));
        };
        return world.spawn(at, BlockDisplay.class, setup);
    }

    static Transformation itemTransform(float size, float angleRadians) {
        return new Transformation(new Vector3f(), new Quaternionf().rotateY(angleRadians),
                new Vector3f(size, size, size), new Quaternionf());
    }

    /**
     * A block display grows from its corner, so the translation is turned with the block to keep it centred.
     */
    static Transformation blockTransform(float size, float angleRadians) {
        Quaternionf rotation = new Quaternionf().rotateY(angleRadians);
        Vector3f offset = new Vector3f(-size / 2F, 0F, -size / 2F).rotate(rotation);
        return new Transformation(offset, rotation, new Vector3f(size, size, size), new Quaternionf());
    }

    private static void common(Display display, HologramSpec spec, boolean visible) {
        display.setPersistent(false);
        display.setVisibleByDefault(visible);
        display.setViewRange((float) Math.max(0.1D, spec.viewDistance() / 64D));
        display.getPersistentDataContainer().set(Keys.hologram(), PersistentDataType.STRING, spec.name());
    }

    private static ItemStack itemStack(LineSpec.Item line) {
        Material material = material(line.material());
        if (!material.isItem() || material.isAir()) {
            material = Material.BARRIER;
        }
        ItemStack stack = new ItemStack(material);
        if (line.customModelData() != null) {
            ItemMeta meta = stack.getItemMeta();
            if (meta != null) {
                meta.setCustomModelData(line.customModelData());
                stack.setItemMeta(meta);
            }
        }
        return stack;
    }

    static Material material(String name) {
        Material material = name == null || name.isBlank() ? null : Material.matchMaterial(name);
        return material == null ? Material.BARRIER : material;
    }

    static Display.Billboard billboard(String value, Display.Billboard fallback) {
        try {
            return Display.Billboard.valueOf(value.trim().toUpperCase(Locale.ROOT));
        } catch (RuntimeException ignored) {
            return fallback;
        }
    }

    static TextDisplay.TextAlignment alignment(String value) {
        try {
            return TextDisplay.TextAlignment.valueOf(value.trim().toUpperCase(Locale.ROOT));
        } catch (RuntimeException ignored) {
            return TextDisplay.TextAlignment.CENTER;
        }
    }

    private static void applyBackground(TextDisplay display, String value) {
        Integer argb = Backgrounds.parse(value);
        if (argb == null) {
            display.setDefaultBackground(true);
            return;
        }
        display.setDefaultBackground(false);
        display.setBackgroundColor(Color.fromARGB(argb));
    }
}
