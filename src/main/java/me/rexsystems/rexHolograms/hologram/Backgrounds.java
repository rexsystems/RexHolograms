package me.rexsystems.rexHolograms.hologram;

import java.util.Locale;

/**
 * Background values: {@code default}, {@code none}, {@code #RRGGBB} or {@code #AARRGGBB}.
 */
public final class Backgrounds {

    private Backgrounds() {
    }

    /**
     * @return the ARGB colour, or null for the game's default background
     */
    public static Integer parse(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim().toLowerCase(Locale.ROOT);
        if (trimmed.isEmpty() || trimmed.equals("default")) {
            return null;
        }
        if (trimmed.equals("none") || trimmed.equals("transparent")) {
            return 0;
        }
        String hex = trimmed.startsWith("#") ? trimmed.substring(1) : trimmed;
        try {
            if (hex.length() == 6) {
                return 0xFF000000 | Integer.parseInt(hex, 16);
            }
            if (hex.length() == 8) {
                return (int) Long.parseLong(hex, 16);
            }
        } catch (NumberFormatException ignored) {
            return null;
        }
        return null;
    }

    public static boolean valid(String value) {
        if (value == null) {
            return false;
        }
        String trimmed = value.trim().toLowerCase(Locale.ROOT);
        return trimmed.equals("default") || parse(trimmed) != null;
    }
}
