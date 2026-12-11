package me.rexsystems.rexHolograms.text;

import me.rexsystems.rexHolograms.config.Animation;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TextTemplatesTest {

    private static final Map<String, Animation> ANIMATIONS = Map.of(
            "dots", new Animation(10, List.of("", ".", "..")));

    @Test
    void picksTheFrameForTheTick() {
        assertEquals("Loading", TextTemplates.expand("Loading{anim:dots}", ANIMATIONS, 0, 40));
        assertEquals("Loading.", TextTemplates.expand("Loading{anim:dots}", ANIMATIONS, 10, 40));
        assertEquals("Loading..", TextTemplates.expand("Loading{anim:DOTS}", ANIMATIONS, 29, 40));
        assertEquals("Loading", TextTemplates.expand("Loading{anim:dots}", ANIMATIONS, 30, 40));
    }

    @Test
    void leavesUnknownAnimationsVisible() {
        assertEquals("{anim:nope}", TextTemplates.expand("{anim:nope}", ANIMATIONS, 5, 40));
    }

    @Test
    void waveRunsFromMinusOneToOne() {
        assertEquals("-1.00", TextTemplates.wave(0, 40));
        assertEquals("0.00", TextTemplates.wave(20, 40));
        assertEquals("-1.00", TextTemplates.wave(40, 40));
        assertEquals("<gradient:red:blue:-0.50>", TextTemplates.expand("<gradient:red:blue:{wave}>", ANIMATIONS, 10, 40));
    }

    @Test
    void frameReplacementKeepsDollarSigns() {
        Map<String, Animation> money = Map.of("cash", new Animation(1, List.of("$5")));
        assertEquals("Price $5", TextTemplates.expand("Price {anim:cash}", money, 0, 40));
    }
}
