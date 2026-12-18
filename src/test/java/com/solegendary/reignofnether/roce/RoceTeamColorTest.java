package com.solegendary.reignofnether.roce;

import org.junit.jupiter.api.Test;

import static com.solegendary.reignofnether.roce.RoceTeamColor.Set.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RoceTeamColorTest {
    @Test
    void displayColoursPickTheMatchingArmourSet() {
        assertEquals(RED, RoceTeamColor.classify(0xA12722));      // player red
        assertEquals(RED, RoceTeamColor.classify(0xFF3333));      // alliance: hostile
        assertEquals(BLUE, RoceTeamColor.classify(0x35399D));     // player blue
        assertEquals(BLUE, RoceTeamColor.classify(0x3333FF));     // alliance: friendly
        assertEquals(BLUE, RoceTeamColor.classify(0x158991));     // cyan
        assertEquals(BLUE, RoceTeamColor.classify(0x3AAFD9));     // light blue
        assertEquals(GREEN, RoceTeamColor.classify(0x33FF33));    // alliance: owned
        assertEquals(GREEN, RoceTeamColor.classify(0x546D1B));    // player green
        assertEquals(GREEN, RoceTeamColor.classify(0x70B919));    // lime
        assertEquals(PURPLE, RoceTeamColor.classify(0x792AAC));   // player purple
        assertEquals(PURPLE, RoceTeamColor.classify(0xBD44B3));   // magenta
    }

    @Test
    void greyAndWhiteHaveNoTeamColour() {
        assertFalse(RoceTeamColor.hasTeamColor(0xE9ECEC));
        assertFalse(RoceTeamColor.hasTeamColor(0x141519));
        assertEquals(BLUE, RoceTeamColor.classify(0xE9ECEC));
        assertTrue(RoceTeamColor.hasTeamColor(0xA12722));
    }
}
