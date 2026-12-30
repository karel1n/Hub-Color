package dev.hubcolor.gui;

import dev.hubcolor.config.Colors;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.network.chat.Component;

import static dev.hubcolor.HubColorClient.SETTINGS;
import static dev.hubcolor.gui.ColorSettingsScreen.Target;

public final class EspSettingsScreen extends PanelScreen {
    public EspSettingsScreen() {
        super(Component.literal("Hub Color"), true);
    }

    @Override
    protected void init() {
        super.init();
        addRenderableWidget(new WidthSlider(x + 134, y + 41));
        colorButton(Target.BOX, y + 65);
        colorButton(Target.PLAYER, y + 90);
        Action swap = addRenderableWidget(new Action(x + 106, y + 78, 22,
                Component.literal("↕"), false, () -> {
                    SETTINGS.swapBoxColors();
                    rebuildWidgets();
                }, null));
        swap.setTooltip(Tooltip.create(label("swap_colors")));
        Action toggle = addRenderableWidget(new Action(x + 134, y + 115, 126,
                toggleText(), false, () -> {
                    SETTINGS.tracers(!SETTINGS.tracers());
                    rebuildWidgets();
                }, () -> SETTINGS.tracers() ? ACCENT : 0x586579));
        toggle.setTooltip(Tooltip.create(label("tracer_tip")));
        colorButton(Target.TRACER, y + 140);
        footer(label("reset"), () -> {
            SETTINGS.resetEsp();
            rebuildWidgets();
        }, this::onClose);
    }

    private Component toggleText() {
        return Component.translatable(SETTINGS.tracers() ? "options.on" : "options.off");
    }

    private void colorButton(Target target, int top) {
        addRenderableWidget(new Action(x + 134, top, 126, Component.literal(Colors.hex(target.color())),
                false, () -> minecraft.setScreen(new ColorSettingsScreen(this, target)), target::color));
    }

    @Override
    protected void repositionElements() {
        rebuildWidgets();
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float tick) {
        g.drawString(font, label("width"), x, y + 47, TEXT, false);
        g.drawString(font, label("box"), x, y + 72, TEXT, false);
        g.drawString(font, label("player"), x, y + 97, TEXT, false);
        g.drawString(font, label("tracers"), x, y + 122, TEXT, false);
        g.drawString(font, label("tracer"), x, y + 147, TEXT, false);
        super.render(g, mouseX, mouseY, tick);
    }

    private class WidthSlider extends AbstractSliderButton {
        WidthSlider(int left, int top) {
            super(left, top, 126, 20, Component.empty(), (SETTINGS.lineWidth() - 1) / 7.0);
            updateMessage();
        }

        @Override protected void applyValue() { SETTINGS.lineWidth(1 + (int) Math.round(value * 7)); }
        @Override protected void updateMessage() { setMessage(Component.literal(SETTINGS.lineWidth() + " px")); }

        @Override
        protected void setValue(double next) {
            super.setValue(Math.round(next * 7) / 7.0);
        }

        @Override
        public boolean keyPressed(net.minecraft.client.input.KeyEvent key) {
            if (canChangeValue && (key.isLeft() || key.isRight())) {
                setValue(value + (key.isLeft() ? -1 : 1) / 7.0);
                return true;
            }
            return super.keyPressed(key);
        }

        @Override
        public void renderWidget(GuiGraphics g, int mouseX, int mouseY, float delta) {
            int left = getX(), top = getY();
            int end = left + 4 + (int) Math.round(value * (width - 8));
            g.fill(left, top, getRight(), getBottom(), FIELD);
            g.fill(left, top + 17, end, top + 20, ACCENT);
            g.fill(end - 4, top + 15, end + 4, top + 20, TEXT);
            if (isHoveredOrFocused()) g.renderOutline(left, top, width, height, ACCENT);
            g.drawCenteredString(font, getMessage(), left + width / 2, top + 4, TEXT);
        }
    }
}
