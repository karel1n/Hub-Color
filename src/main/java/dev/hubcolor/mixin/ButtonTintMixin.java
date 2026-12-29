package dev.hubcolor.mixin;

import dev.hubcolor.HubColorClient;
import dev.hubcolor.gui.ButtonColorRenderer;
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
        return ButtonColorRenderer.tint(original, rgb, button.isActive(), button.isHoveredOrFocused(),
                button.isHovered() && Minecraft.getInstance().mouseHandler.isLeftPressed());
    }
}
