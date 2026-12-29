package dev.hubcolor;

import dev.hubcolor.config.Settings;
import dev.hubcolor.gui.ButtonColorRenderer;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ButtonColorTest {
    @Test void preservesVanillaAndFading() {
        int base = 0x76FFFFFF;
        assertEquals(base, ButtonColorRenderer.tint(base, Settings.VANILLA, true, true, false));
        int normal = ButtonColorRenderer.tint(base, 0x8971FF, true, false, false);
        assertEquals(0x76, normal >>> 24);
        int hover = ButtonColorRenderer.tint(base, 0x8971FF, true, true, false);
        int pressed = ButtonColorRenderer.tint(base, 0x8971FF, true, true, true);
        int disabled = ButtonColorRenderer.tint(base, 0x8971FF, false, false, false);
        assertNotEquals(normal, hover);
        assertNotEquals(normal, pressed);
        assertNotEquals(normal, disabled);
        assertEquals(disabled, ButtonColorRenderer.tint(base, 0x8971FF, false, true, true));
    }
}
