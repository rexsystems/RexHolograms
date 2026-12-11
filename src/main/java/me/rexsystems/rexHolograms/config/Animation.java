package me.rexsystems.rexHolograms.config;

import java.util.List;

/**
 * A named list of frames. Each frame stays for {@code interval} ticks.
 */
public record Animation(int interval, List<String> frames) {

    public Animation {
        interval = Math.max(1, interval);
        frames = frames == null || frames.isEmpty() ? List.of("") : List.copyOf(frames);
    }

    public String frame(long tick) {
        long step = Math.floorDiv(Math.max(0L, tick), interval);
        return frames.get((int) (step % frames.size()));
    }
}
