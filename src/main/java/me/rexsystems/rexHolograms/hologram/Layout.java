package me.rexsystems.rexHolograms.hologram;

/**
 * Vertical sizes of lines. The top line sits at the hologram's location and the rest stack below it.
 */
public final class Layout {

    private static final double GAP = 0.1D;

    private Layout() {
    }

    public static double height(LineSpec line, double scale, double lineSpacing, double itemScale, double blockScale) {
        return switch (line) {
            case LineSpec.Text text -> text.rows() * lineSpacing * scale;
            case LineSpec.Item item -> itemSize(item, itemScale) + GAP;
            case LineSpec.Block block -> blockSize(block, blockScale) + GAP;
            case LineSpec.Space space -> space.height();
        };
    }

    public static double itemSize(LineSpec.Item item, double fallback) {
        return item.scale() == null ? fallback : item.scale();
    }

    public static double blockSize(LineSpec.Block block, double fallback) {
        return block.scale() == null ? fallback : block.scale();
    }

    /**
     * Y offset, relative to the hologram's location, where the entity for this line goes.
     * Text displays render upwards from their position, items render around it, and blocks
     * render upwards from it.
     *
     * @param top offset of the top edge of this line, 0 for the first line and negative below it
     */
    public static double entityOffset(LineSpec line, double top, double height) {
        return switch (line) {
            case LineSpec.Item ignored -> top - height / 2D;
            case LineSpec.Block ignored -> top - height + GAP / 2D;
            default -> top - height;
        };
    }
}
