package dev.hubcolor.gui;

import dev.hubcolor.config.Colors;
import dev.hubcolor.config.Settings;

public final class ButtonColorRenderer {
    private ButtonColorRenderer() {}

    public static int tint(int original, int rgb, boolean enabled, boolean highlighted, boolean pressed) {
        if (rgb == Settings.VANILLA) return original;
        if (!enabled) {
            rgb = Colors.mix(rgb, 0x888C96, 65);
        } else if (pressed) {
            rgb = Colors.mix(rgb, 0x12141A, 35);
        } else if (highlighted) {
            rgb = Colors.mix(rgb, 0xFFFFFF, 24);
        }
        // Keep a minimum visible bevel even for black.
        return (original & 0xFF000000) | Colors.mix(rgb, 0xFFFFFF, 9);
    }
}
