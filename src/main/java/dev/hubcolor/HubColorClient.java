package dev.hubcolor;

import dev.hubcolor.config.ConfigManager;
import dev.hubcolor.config.Settings;
import dev.hubcolor.esp.EspManager;
import dev.hubcolor.esp.EspRenderer;
import dev.hubcolor.gui.ColorSettingsScreen;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientWorldEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import net.minecraft.network.chat.Component;

public final class HubColorClient implements ClientModInitializer {
    public static final ConfigManager CONFIG = new ConfigManager(
            FabricLoader.getInstance().getConfigDir().resolve("hubcolor.json"));
    public static final Settings SETTINGS = CONFIG.settings();
    public static final EspManager ESP = new EspManager();

    @Override
    public void onInitializeClient() {
        ScreenEvents.AFTER_INIT.register((client, screen, width, height) -> {
            if (!(screen instanceof OptionsScreen)) return;
            var buttons = Screens.getButtons(screen);
            if (buttons.stream().noneMatch(OpenColorButton.class::isInstance)) {
                buttons.add(new OpenColorButton((OptionsScreen) screen));
            }
        });
        ClientWorldEvents.AFTER_CLIENT_WORLD_CHANGE.register((client, world) -> ESP.stop(client));
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> ESP.stop(client));
        new EspRenderer(SETTINGS, ESP::enabled);
    }

    private static final class OpenColorButton extends Button {
        private final OptionsScreen parent;

        OpenColorButton(OptionsScreen parent) {
            super(0, 4, 76, 20, Component.literal("Hub Color"),
                    b -> Screens.getClient(parent).setScreen(
                            new ColorSettingsScreen(parent, ColorSettingsScreen.Target.BUTTONS)),
                    DEFAULT_NARRATION);
            this.parent = parent;
        }

        @Override public int getX() { return parent.width - getWidth() - 6; }

        @Override
        protected void renderContents(net.minecraft.client.gui.GuiGraphics graphics, int x, int y, float tick) {
            renderDefaultSprite(graphics);
            renderDefaultLabel(graphics.textRendererForWidget(this,
                    net.minecraft.client.gui.GuiGraphics.HoveredTextEffects.NONE));
        }
    }
}
