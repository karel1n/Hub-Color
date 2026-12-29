package dev.hubcolor.config;

import java.util.Locale;
import java.util.regex.Pattern;

public final class Colors {
    private static final Pattern HEX = Pattern.compile("#?[0-9a-fA-F]{6}");

    private Colors() {}

    public static String hex(int rgb) {
        return String.format(Locale.ROOT, "#%06X", rgb & 0xFFFFFF);
    }

    /** -1 is outside the 24-bit RGB range and denotes the vanilla button style. */
    public static int parse(String value, int fallback) {
        if (value == null || !HEX.matcher(value).matches()) return fallback;
        return Integer.parseInt(value, value.startsWith("#") ? 1 : 0, value.length(), 16);
    }

    public static int mix(int a, int b, int percent) {
        int result = 0;
        for (int shift = 0; shift <= 16; shift += 8) {
            int from = a >> shift & 255;
            int to = b >> shift & 255;
            result |= ((from * (100 - percent) + to * percent) / 100) << shift;
        }
        return result;
    }
}
