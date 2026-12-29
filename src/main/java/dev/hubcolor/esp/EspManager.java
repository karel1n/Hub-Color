package dev.hubcolor.esp;

import dev.hubcolor.gui.EspSettingsScreen;
import dev.hubcolor.gui.PanelScreen;
import net.minecraft.client.Minecraft;
import org.lwjgl.glfw.GLFW;

public final class EspManager {
    private boolean enabled;

    public boolean enabled() { return enabled; }

    private boolean inMenu(Minecraft client) {
        return client.screen instanceof PanelScreen panel && panel.isEspMenu();
    }

    public void stop(Minecraft client) {
        enabled = false;
        if (inMenu(client)) client.setScreen(null);
    }

    public boolean press(Minecraft client, int key) {
        if (key == GLFW.GLFW_KEY_F12 && enabled) {
            stop(client);
            return true;
        }
        if (client.level == null || client.player == null || !client.player.isAlive()
                || client.getOverlay() != null || (client.screen != null && !inMenu(client))) return false;
        if (key == GLFW.GLFW_KEY_F12) {
            enabled = true;
            client.setScreen(new EspSettingsScreen());
            return true;
        }
        if (key == GLFW.GLFW_KEY_F8 && enabled) {
            client.setScreen(inMenu(client) ? null : new EspSettingsScreen());
            return true;
        }
        return false;
    }
}
