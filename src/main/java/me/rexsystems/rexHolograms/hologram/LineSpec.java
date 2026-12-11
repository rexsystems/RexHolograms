package me.rexsystems.rexHolograms.hologram;

/**
 * One parsed hologram line. The raw form is what holograms.yml stores.
 */
public sealed interface LineSpec permits LineSpec.Text, LineSpec.Item, LineSpec.Block, LineSpec.Space {

    /**
     * @param rows     text rows, counted from line breaks
     * @param animated uses {anim:...} or {wave}
     * @param player   uses {player}
     * @param papi     contains something shaped like a PlaceholderAPI placeholder
     */
    record Text(String raw, int rows, boolean animated, boolean player, boolean papi) implements LineSpec {
    }

    /**
     * @param scale null means the config default
     */
    record Item(String material, boolean spin, boolean glow, Integer customModelData, Double scale) implements LineSpec {
    }

    /**
     * @param scale null means the config default
     */
    record Block(String material, boolean spin, boolean glow, Double scale) implements LineSpec {
    }

    record Space(double height) implements LineSpec {
    }

    default boolean spawnsEntity() {
        return !(this instanceof Space);
    }

    default boolean spins() {
        return (this instanceof Item item && item.spin()) || (this instanceof Block block && block.spin());
    }
}
