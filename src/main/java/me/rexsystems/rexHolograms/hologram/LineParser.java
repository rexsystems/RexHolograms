package me.rexsystems.rexHolograms.hologram;

import java.util.Locale;
import java.util.regex.Pattern;

/**
 * Turns the text stored for a line into a {@link LineSpec}.
 * <ul>
 *     <li>{@code #ITEM: DIAMOND_SWORD spin glow cmd=1001 scale=0.8}</li>
 *     <li>{@code #BLOCK: GRASS_BLOCK spin scale=0.5}</li>
 *     <li>{@code #SPACE: 0.4}</li>
 *     <li>anything else is a MiniMessage text line</li>
 * </ul>
 */
public final class LineParser {

    public static final String ITEM = "#ITEM:";
    public static final String BLOCK = "#BLOCK:";
    public static final String SPACE = "#SPACE";

    private static final Pattern PAPI = Pattern.compile("%[^%\\s]+%");
    private static final Pattern BREAK = Pattern.compile("(?i)<(newline|br)>|\n");

    private LineParser() {
    }

    public static LineSpec parse(String raw) {
        String line = raw == null ? "" : raw;
        String trimmed = line.trim();
        String upper = trimmed.toUpperCase(Locale.ROOT);
        if (upper.startsWith(ITEM)) {
            return item(trimmed.substring(ITEM.length()));
        }
        if (upper.startsWith(BLOCK)) {
            return block(trimmed.substring(BLOCK.length()));
        }
        if (upper.equals(SPACE) || upper.startsWith(SPACE + ":")) {
            String value = upper.length() > SPACE.length() ? trimmed.substring(SPACE.length() + 1).trim() : "";
            Double height = number(value);
            return new LineSpec.Space(height == null ? 0.3D : Math.max(0D, Math.min(10D, height)));
        }
        return text(line);
    }

    public static LineSpec.Text text(String raw) {
        int rows = 1;
        var matcher = BREAK.matcher(raw);
        while (matcher.find()) {
            rows++;
        }
        boolean animated = raw.contains("{anim:") || raw.contains("{wave}");
        boolean player = raw.contains("{player}");
        boolean papi = PAPI.matcher(raw).find();
        return new LineSpec.Text(raw, rows, animated, player, papi);
    }

    private static LineSpec.Item item(String body) {
        Options options = options(body);
        return new LineSpec.Item(options.material, options.spin, options.glow, options.customModelData, options.scale);
    }

    private static LineSpec.Block block(String body) {
        Options options = options(body);
        return new LineSpec.Block(options.material, options.spin, options.glow, options.scale);
    }

    private static Options options(String body) {
        String[] tokens = body.trim().split("\\s+");
        Options options = new Options();
        options.material = tokens.length == 0 ? "" : tokens[0].toUpperCase(Locale.ROOT);
        for (int i = 1; i < tokens.length; i++) {
            String token = tokens[i].toLowerCase(Locale.ROOT);
            int eq = token.indexOf('=');
            String key = eq < 0 ? token : token.substring(0, eq);
            String value = eq < 0 ? "" : token.substring(eq + 1);
            switch (key) {
                case "spin" -> options.spin = true;
                case "glow" -> options.glow = true;
                case "cmd", "model" -> {
                    Double number = number(value);
                    options.customModelData = number == null ? null : number.intValue();
                }
                case "scale", "size" -> {
                    Double number = number(value);
                    options.scale = number == null ? null : Math.max(0.05D, Math.min(20D, number));
                }
                default -> {
                    // Unknown options are kept in the stored line and ignored here.
                }
            }
        }
        return options;
    }

    static Double number(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        try {
            double parsed = Double.parseDouble(value.trim());
            return Double.isFinite(parsed) ? parsed : null;
        } catch (NumberFormatException ignored) {
            return null;
        }
    }

    private static final class Options {
        private String material = "";
        private boolean spin;
        private boolean glow;
        private Integer customModelData;
        private Double scale;
    }
}
