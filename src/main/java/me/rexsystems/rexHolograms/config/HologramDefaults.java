package me.rexsystems.rexHolograms.config;

/**
 * Values a new hologram is created with, and the fallback for anything missing from holograms.yml.
 */
public record HologramDefaults(
        double viewDistance,
        int updateInterval,
        String billboard,
        String background,
        boolean shadow,
        boolean seeThrough,
        String alignment,
        double scale,
        double lineSpacing,
        int lineWidth
) {

    public static HologramDefaults fallback() {
        return new HologramDefaults(48D, 20, "CENTER", "default", false, false, "CENTER", 1D, 0.3D, 200);
    }
}
