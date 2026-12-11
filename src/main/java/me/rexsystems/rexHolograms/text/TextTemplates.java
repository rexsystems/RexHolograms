package me.rexsystems.rexHolograms.text;

import me.rexsystems.rexHolograms.config.Animation;

import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Fills the hologram tokens that change over time: {anim:id} and {wave}.
 */
public final class TextTemplates {

    private static final Pattern ANIMATION = Pattern.compile("\\{anim:([A-Za-z0-9_-]+)}");

    private TextTemplates() {
    }

    public static String expand(String input, Map<String, Animation> animations, long tick, int waveCycleTicks) {
        if (input == null || input.isEmpty()) {
            return "";
        }
        String value = input;
        if (value.contains("{anim:")) {
            Matcher matcher = ANIMATION.matcher(value);
            StringBuilder out = new StringBuilder();
            while (matcher.find()) {
                Animation animation = animations.get(matcher.group(1).toLowerCase(Locale.ROOT));
                String replacement = animation == null ? matcher.group() : animation.frame(tick);
                matcher.appendReplacement(out, Matcher.quoteReplacement(replacement));
            }
            matcher.appendTail(out);
            value = out.toString();
        }
        if (value.contains("{wave}")) {
            value = value.replace("{wave}", wave(tick, waveCycleTicks));
        }
        return value;
    }

    /**
     * A value that runs from -1 to 1 once per cycle, for use as a MiniMessage gradient phase.
     */
    public static String wave(long tick, int cycleTicks) {
        int cycle = Math.max(2, cycleTicks);
        double progress = (double) Math.floorMod(tick, cycle) / cycle;
        double phase = -1D + 2D * progress;
        return String.format(Locale.ROOT, "%.2f", phase);
    }
}
