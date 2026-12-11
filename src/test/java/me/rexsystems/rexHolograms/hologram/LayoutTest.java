package me.rexsystems.rexHolograms.hologram;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class LayoutTest {

    private static final double DELTA = 1.0E-9;

    @Test
    void textHeightFollowsRowsAndScale() {
        assertEquals(0.6D, Layout.height(LineParser.text("a<newline>b"), 1D, 0.3D, 0.6D, 0.45D), DELTA);
        assertEquals(0.6D, Layout.height(LineParser.text("a"), 2D, 0.3D, 0.6D, 0.45D), DELTA);
    }

    @Test
    void itemAndBlockUseTheirOwnScale() {
        assertEquals(0.7D, Layout.height(LineParser.parse("#ITEM: STONE"), 1D, 0.3D, 0.6D, 0.45D), DELTA);
        assertEquals(1.1D, Layout.height(LineParser.parse("#ITEM: STONE scale=1"), 1D, 0.3D, 0.6D, 0.45D), DELTA);
        assertEquals(0.55D, Layout.height(LineParser.parse("#BLOCK: STONE"), 1D, 0.3D, 0.6D, 0.45D), DELTA);
    }

    @Test
    void entitiesSitInsideTheirSlot() {
        LineSpec text = LineParser.text("a");
        LineSpec item = LineParser.parse("#ITEM: STONE");
        assertEquals(-0.3D, Layout.entityOffset(text, 0D, 0.3D), DELTA);
        assertEquals(-0.65D, Layout.entityOffset(item, -0.3D, 0.7D), DELTA);
    }
}
