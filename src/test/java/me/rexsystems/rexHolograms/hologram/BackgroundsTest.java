package me.rexsystems.rexHolograms.hologram;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BackgroundsTest {

    @Test
    void parsesKnownForms() {
        assertNull(Backgrounds.parse("default"));
        assertEquals(0, Backgrounds.parse("none"));
        assertEquals(0xFFFF0000, Backgrounds.parse("#ff0000"));
        assertEquals(0x40000000, Backgrounds.parse("#40000000"));
    }

    @Test
    void rejectsJunk() {
        assertFalse(Backgrounds.valid("blue"));
        assertFalse(Backgrounds.valid("#12345"));
        assertTrue(Backgrounds.valid("Default"));
        assertTrue(Backgrounds.valid("none"));
    }
}
