package dev.hubcolor;

import dev.hubcolor.config.Colors;
import dev.hubcolor.config.ConfigManager;
import dev.hubcolor.config.Settings;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class ConfigTest {
    @TempDir Path dir;

    @Test void roundTripAndIndependentReset() {
        var path = dir.resolve("config/hubcolor.json");
        var store = new ConfigManager(path);
        var s = store.settings();
        assertFalse(s.tracers());
        assertEquals(Settings.VANILLA, s.buttonColor());
        s.buttonColor(0x102030);
        s.boxColor(0xFF00AA);
        s.tracerColor(0);
        s.lineWidth(8);
        s.tracers(true);
        store.save();
        var copy = new ConfigManager(path).settings();
        assertEquals(0x102030, copy.buttonColor());
        assertEquals(0xFF00AA, copy.boxColor());
        assertEquals(0, copy.tracerColor());
        assertEquals(8, copy.lineWidth());
        assertTrue(copy.tracers());
        copy.resetEsp();
        assertFalse(copy.tracers());
        assertEquals(Settings.DEFAULT_BOX, copy.boxColor());
        assertEquals(Settings.DEFAULT_TRACER, copy.tracerColor());
        assertEquals(2, copy.lineWidth());
        assertEquals(0x102030, copy.buttonColor());
    }

    @Test void sanitizesFieldsAndDropsUnknownActivation() throws IOException {
        var path = dir.resolve("hubcolor.json");
        Files.writeString(path, """
                {"espEnabled":true, "lineWidth":99, "espColor":"#AAfF01",
                 "buttonColor":"123", "tracerColor":{}, "tracers":"true"}
                """);
        var store = new ConfigManager(path);
        var s = store.settings();
        assertEquals(8, s.lineWidth());
        s.lineWidth(-1);
        assertEquals(1, s.lineWidth());
        assertEquals(0xAAFF01, s.boxColor());
        assertEquals(Settings.VANILLA, s.buttonColor());
        assertEquals(Settings.DEFAULT_TRACER, s.tracerColor());
        assertFalse(s.tracers());
        store.save();
        assertFalse(Files.readString(path).contains("espEnabled"));
    }

    @Test void preservesBrokenJson() throws IOException {
        var path = dir.resolve("hubcolor.json");
        Files.writeString(path, "{broken");
        var store = new ConfigManager(path);
        assertEquals(Settings.DEFAULT_BOX, store.settings().boxColor());
        store.save();
        try (var files = Files.list(dir)) {
            var backup = files.filter(p -> p.toString().endsWith(".bak")).findFirst().orElseThrow();
            assertEquals("{broken", Files.readString(backup));
        }
    }

    @Test void parsesOnlyFullRgb() {
        assertEquals(0, Colors.parse("000000", -1));
        assertEquals(0xFFFFFF, Colors.parse("#ffffff", -1));
        assertEquals(-1, Colors.parse("#12xyz3", -1));
        assertEquals(-1, Colors.parse("00000000", -1));
        assertEquals("#0010AF", Colors.hex(0x10AF));
    }
}
