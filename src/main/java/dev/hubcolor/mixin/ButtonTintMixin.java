package dev.hubcolor.mixin;

import dev.hubcolor.HubColorClient;
import dev.hubcolor.config.Colors;
import dev.hubcolor.config.Settings;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractButton;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(AbstractButton.class)
abstract class ButtonTintMixin {
    // Change the tint only. Retain the resource pack's nine-slice sprite, fade and label.
    @ModifyArg(method = "renderDefaultSprite", index = 6, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/gui/GuiGraphics;blitSprite(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIIII)V"))
    private int hubcolor$tint(int original) {
        int rgb = HubColorClient.SETTINGS.buttonColor();
        if (rgb == Settings.VANILLA) return original;
        AbstractButton button = (AbstractButton) (Object) this;
        if (!button.isActive()) {
            rgb = Colors.mix(rgb, 0x888C96, 65);
        } else if (button.isHovered() && Minecraft.getInstance().mouseHandler.isLeftPressed()) {
            rgb = Colors.mix(rgb, 0x12141A, 35);
        } else if (button.isHoveredOrFocused()) {
            rgb = Colors.mix(rgb, 0xFFFFFF, 24);
        }
        // Keep a minimum visible bevel even for black.
        return (original & 0xFF000000) | Colors.mix(rgb, 0xFFFFFF, 9);
    }
}
