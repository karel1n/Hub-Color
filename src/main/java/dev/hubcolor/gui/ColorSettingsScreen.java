package dev.hubcolor.gui;

import dev.hubcolor.config.Colors;
import dev.hubcolor.config.Settings;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

import java.util.function.IntConsumer;
import java.util.function.IntSupplier;

import static dev.hubcolor.HubColorClient.SETTINGS;

public final class ColorSettingsScreen extends PanelScreen {
    public enum Target {
        BUTTONS("buttons", Settings.VANILLA, SETTINGS::buttonColor, SETTINGS::buttonColor),
        BOX("box", Settings.DEFAULT_BOX, SETTINGS::boxColor, SETTINGS::boxColor),
        PLAYER("player", Settings.DEFAULT_PLAYER, SETTINGS::playerColor, SETTINGS::playerColor),
        TRACER("tracer", Settings.DEFAULT_TRACER, SETTINGS::tracerColor, SETTINGS::tracerColor);

        final String key;
        final int initial;
        final IntSupplier read;
        final IntConsumer write;

        Target(String key, int initial, IntSupplier read, IntConsumer write) {
            this.key = key;
            this.initial = initial;
            this.read = read;
            this.write = write;
        }

        int color() { return read.getAsInt(); }
    }

    private static final Identifier BUTTON = Identifier.withDefaultNamespace("widget/button");
    private static final Identifier HOVER = Identifier.withDefaultNamespace("widget/button_highlighted");
    private static final int[] PALETTE = {
            0xFF515C, 0xFF913C, 0xFFDA45, 0xA6EC46, 0x00FF00, 0x35E4AD,
            0x53DFFF, 0x5395FF, 0x9667FF, 0xF278DF, 0xFFFFFF, 0xA0AEC0,
            0xA32349, 0xBD5220, 0xB59018, 0x5C9333, 0x19874D, 0x107F7C,
            0x137BB3, 0x344EBE, 0x6B39BD, 0xAC358F, 0x465269, 0x000000
    };

    private final Screen parent;
    private final Target target;
    private final EditBox[] rgb = new EditBox[3];
    private EditBox hex;
    private boolean syncing;

    public ColorSettingsScreen(Screen parent, Target target) {
        super(label(target.key), target != Target.BUTTONS);
        this.parent = parent;
        this.target = target;
    }

    @Override
    protected void init() {
        super.init();
        for (int i = 0; i < PALETTE.length; i++) {
            addRenderableWidget(new Swatch(x + i % 12 * 22, y + 45 + i / 12 * 21, PALETTE[i]));
        }
        hex = addRenderableWidget(new EditBox(font, x + 1, y + 106, 92, 18, Component.literal("HEX")));
        hex.setMaxLength(7);
        hex.setFilter(s -> s.matches("#?[0-9a-fA-F]{0,6}"));
        hex.setResponder(s -> {
            if (syncing) return;
            int value = Colors.parse(s, -1);
            hex.setTextColor(value < 0 ? 0xFFFF8390 : TEXT);
            if (value >= 0) select(value, hex);
        });
        for (int i = 0; i < rgb.length; i++) {
            int index = i;
            EditBox field = addRenderableWidget(new EditBox(font, x + 107 + 53 * i, y + 106,
                    46, 18, Component.literal("RGB".substring(i, i + 1))));
            rgb[i] = field;
            field.setMaxLength(3);
            field.setFilter(s -> s.isEmpty() || (s.matches("[0-9]{1,3}") && Integer.parseInt(s) <= 255));
            field.setResponder(s -> {
                if (syncing || s.isEmpty()) return;
                int shift = 16 - 8 * index;
                int base = target.color() == Settings.VANILLA ? 0xFFFFFF : target.color();
                select((base & ~(255 << shift)) | (Integer.parseInt(s) << shift), field);
            });
        }
        select(target.color(), null);
        footer(label(target == Target.BUTTONS ? "vanilla" : "reset_color"),
                () -> select(target.initial, null), () -> minecraft.setScreen(parent));
    }

    private void select(int value, EditBox source) {
        syncing = true;
        try {
            target.write.accept(value);
            boolean vanilla = value == Settings.VANILLA;
            if (source != hex) hex.setValue(vanilla ? "" : Colors.hex(value));
            hex.setTextColor(TEXT);
            for (int i = 0; i < rgb.length; i++) {
                if (source != rgb[i]) {
                    rgb[i].setValue(vanilla ? "" : Integer.toString(value >> (16 - 8 * i) & 255));
                }
            }
        } finally {
            syncing = false;
        }
    }

    @Override public void onClose() { minecraft.setScreen(isEspMenu() ? null : parent); }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        g.drawString(font, "HEX", x, y + 93, MUTED, false);
        g.drawString(font, "R", x + 106, y + 93, 0xFFFF8B94, false);
        g.drawString(font, "G", x + 159, y + 93, 0xFF74ED9D, false);
        g.drawString(font, "B", x + 212, y + 93, 0xFF87B8FF, false);
        int color = target.color();
        boolean vanilla = color == Settings.VANILLA;
        if (target == Target.BUTTONS) {
            boolean hot = mouseX >= x && mouseX < x + 142 && mouseY >= y + 136 && mouseY < y + 156;
            int tint = ButtonColorRenderer.tint(-1, color, true, hot, hot && minecraft.mouseHandler.isLeftPressed());
            g.blitSprite(RenderPipelines.GUI_TEXTURED, hot ? HOVER : BUTTON, x, y + 136, 142, 20, tint);
            g.drawCenteredString(font, label("preview"), x + 71, y + 142, TEXT);
        } else {
            g.drawString(font, label("preview"), x, y + 143, TEXT, false);
            int center = y + 146;
            int top = center - SETTINGS.lineWidth() / 2;
            g.fill(x + 92, top, x + 142, top + SETTINGS.lineWidth(), 0xFF000000 | color);
        }
        g.fill(x + 150, y + 136, x + INNER, y + 156, FIELD);
        g.fill(x + 154, y + 140, x + 178, y + 152, vanilla ? 0xFF888888 : 0xFF000000 | color);
        String code = vanilla ? label("default").getString() : Colors.hex(color);
        g.drawString(font, code, x + INNER - 8 - font.width(code), y + 143, MUTED, false);
        super.render(g, mouseX, mouseY, delta);
    }

    private class Swatch extends Button {
        private final int value;

        Swatch(int left, int top, int color) {
            super(left, top, 18, 17, Component.literal(Colors.hex(color)),
                    button -> select(color, null), DEFAULT_NARRATION);
            this.value = color;
            setTooltip(Tooltip.create(getMessage()));
        }

        @Override
        protected void renderContents(GuiGraphics g, int mouseX, int mouseY, float tick) {
            int left = getX(), top = getY();
            g.fill(left, top, getRight(), getBottom(), 0xFF000000 | value);
            if (value == target.color() || isHoveredOrFocused()) {
                g.renderOutline(left - 1, top - 1, width + 2, height + 2, TEXT);
                g.renderOutline(left, top, width, height, 0xFF0F1722);
            }
            if (value == target.color()) {
                g.fill(left + 6, top + 5, left + 12, top + 11, 0xFF101722);
                g.fill(left + 7, top + 6, left + 11, top + 10, TEXT);
            }
        }
    }
}
