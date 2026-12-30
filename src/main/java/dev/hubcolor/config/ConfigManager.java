package dev.hubcolor.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

public final class ConfigManager {
    private static final Logger LOG = LoggerFactory.getLogger("hubcolor");
    private static final Gson JSON = new GsonBuilder().setPrettyPrinting().create();
    private final Path file;
    private final Settings settings = new Settings();
    private boolean damaged;

    public ConfigManager(Path file) {
        this.file = file;
        if (!Files.exists(file)) return;
        try (var reader = Files.newBufferedReader(file)) {
            var data = JsonParser.parseReader(reader).getAsJsonObject();
            settings.buttonColor(color(data, "buttonColor", Settings.VANILLA));
            settings.boxColor(color(data, "espColor", Settings.DEFAULT_BOX));
            settings.playerColor(color(data, "playerColor", Settings.DEFAULT_PLAYER));
            settings.tracerColor(color(data, "tracerColor", Settings.DEFAULT_TRACER));
            JsonElement enabled = data.get("tracers");
            settings.tracers(enabled != null && enabled.isJsonPrimitive()
                    && enabled.getAsJsonPrimitive().isBoolean() && enabled.getAsBoolean());
            JsonElement width = data.get("lineWidth");
            if (width != null && width.isJsonPrimitive() && width.getAsJsonPrimitive().isNumber()) {
                double n = width.getAsDouble();
                if (Double.isFinite(n)) settings.lineWidth((int) Math.round(Math.clamp(n, 1, 8)));
            }
        } catch (IOException | JsonParseException | IllegalStateException | NumberFormatException e) {
            damaged = true;
            LOG.warn("Cannot read {}. A backup will be kept on save.", file, e);
        }
    }

    private static int color(JsonObject data, String name, int fallback) {
        var value = data.get(name);
        return value != null && value.isJsonPrimitive() && value.getAsJsonPrimitive().isString()
                ? Colors.parse(value.getAsString(), fallback) : fallback;
    }

    public Settings settings() { return settings; }

    public void save() {
        var data = new JsonObject();
        data.addProperty("buttonColor", settings.buttonColor() == Settings.VANILLA
                ? "vanilla" : Colors.hex(settings.buttonColor()));
        data.addProperty("espColor", Colors.hex(settings.boxColor()));
        data.addProperty("playerColor", Colors.hex(settings.playerColor()));
        data.addProperty("lineWidth", settings.lineWidth());
        data.addProperty("tracerColor", Colors.hex(settings.tracerColor()));
        data.addProperty("tracers", settings.tracers());
        Path dir = file.toAbsolutePath().getParent();
        try {
            Files.createDirectories(dir);
            if (damaged && Files.exists(file)) {
                Files.copy(file, Files.createTempFile(dir, "hubcolor-", ".bak"), StandardCopyOption.REPLACE_EXISTING);
                damaged = false;
            }
            Path temp = Files.createTempFile(dir, "hubcolor-", ".tmp");
            try {
                Files.writeString(temp, JSON.toJson(data) + "\n");
                try {
                    Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
                } catch (AtomicMoveNotSupportedException e) {
                    Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING);
                }
            } finally {
                Files.deleteIfExists(temp);
            }
        } catch (IOException e) {
            LOG.error("Cannot save {}", file, e);
        }
    }
}
