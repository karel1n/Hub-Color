package dev.hubcolor.mixin;

import dev.hubcolor.HubColorClient;
import net.minecraft.client.KeyboardHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.client.input.KeyEvent;
import org.lwjgl.glfw.GLFW;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(KeyboardHandler.class)
abstract class KeyboardMixin {
    // The keyboard callback also runs on screens, where gameplay key mappings are suspended.
    @Inject(method = "keyPress", at = @At("HEAD"), cancellable = true)
    private void hubcolor$onKey(long window, int action, KeyEvent key, CallbackInfo ci) {
        if (action != GLFW.GLFW_PRESS || (key.key() != GLFW.GLFW_KEY_F12 && key.key() != GLFW.GLFW_KEY_F8)) return;
        Minecraft client = Minecraft.getInstance();
        if (window == client.getWindow().handle() && HubColorClient.ESP.press(client, key.key())) {
            ci.cancel();
        }
    }
}
