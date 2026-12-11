package me.rexsystems.rexHolograms.config;

import java.util.List;
import java.util.Map;

public record Settings(
        int animationTick,
        int viewerCheckTicks,
        double createHeight,
        String defaultLine,
        int waveCycleTicks,
        int maxLines,
        HologramDefaults defaults,
        double itemScale,
        double blockScale,
        double spinSpeed,
        Map<String, Animation> animations,
        Map<String, String> messages,
        List<String> help
) {

    public Settings {
        animations = Map.copyOf(animations);
        messages = Map.copyOf(messages);
        help = List.copyOf(help);
    }

    public String message(String key) {
        return messages.getOrDefault(key, "");
    }

    public String prefixed(String key) {
        return message(key).replace("<prefix>", message("prefix"));
    }
}
