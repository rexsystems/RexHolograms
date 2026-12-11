package me.rexsystems.rexHolograms.hologram;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LineParserTest {

    @Test
    void plainTextIsOneRowAndStatic() {
        LineSpec.Text text = assertInstanceOf(LineSpec.Text.class, LineParser.parse("<gold>Welcome"));
        assertEquals(1, text.rows());
        assertFalse(text.animated());
        assertFalse(text.player());
        assertFalse(text.papi());
    }

    @Test
    void countsLineBreaks() {
        LineSpec.Text text = LineParser.text("one<newline>two<BR>three\nfour");
        assertEquals(4, text.rows());
    }

    @Test
    void spotsDynamicParts() {
        LineSpec.Text text = LineParser.text("<gradient:#fff:#000:{wave}>Hi {player}</gradient> %player_level%");
        assertTrue(text.animated());
        assertTrue(text.player());
        assertTrue(text.papi());
    }

    @Test
    void percentSignAloneIsNotAPlaceholder() {
        assertFalse(LineParser.text("50% off, 20% more").papi());
    }

    @Test
    void parsesItemOptions() {
        LineSpec.Item item = assertInstanceOf(LineSpec.Item.class,
                LineParser.parse("#item: diamond_sword spin glow cmd=1001 scale=0.8"));
        assertEquals("DIAMOND_SWORD", item.material());
        assertTrue(item.spin());
        assertTrue(item.glow());
        assertEquals(1001, item.customModelData());
        assertEquals(0.8D, item.scale());
    }

    @Test
    void itemWithoutOptionsUsesDefaults() {
        LineSpec.Item item = assertInstanceOf(LineSpec.Item.class, LineParser.parse("#ITEM:APPLE"));
        assertEquals("APPLE", item.material());
        assertFalse(item.spin());
        assertNull(item.customModelData());
        assertNull(item.scale());
    }

    @Test
    void parsesBlockAndSpace() {
        LineSpec.Block block = assertInstanceOf(LineSpec.Block.class, LineParser.parse("#BLOCK: grass_block spin"));
        assertEquals("GRASS_BLOCK", block.material());
        assertTrue(block.spins());

        LineSpec.Space space = assertInstanceOf(LineSpec.Space.class, LineParser.parse("#SPACE: 0.5"));
        assertEquals(0.5D, space.height());
        assertEquals(0.3D, assertInstanceOf(LineSpec.Space.class, LineParser.parse("#space")).height());
        assertFalse(space.spawnsEntity());
    }

    @Test
    void badNumbersAreIgnored() {
        LineSpec.Item item = assertInstanceOf(LineSpec.Item.class, LineParser.parse("#ITEM: STONE scale=big cmd=x"));
        assertNull(item.scale());
        assertNull(item.customModelData());
    }
}
