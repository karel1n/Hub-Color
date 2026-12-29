package dev.hubcolor.gui;

import dev.hubcolor.HubColorClient;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.function.IntSupplier;

public abstract class PanelScreen extends Screen {
    protected static final int TEXT = 0xFFF2F6FC, MUTED = 0xFFA8B5C9, ACCENT = 0xFF78E4C8;
    protected static final int LINE = 0xFF344254, FIELD = 0xFF243143;
    protected static final int INNER = 260;
    protected int x, y;
    private final boolean esp;

    protected PanelScreen(Component title, boolean esp) {
        super(title);
        this.esp = esp;
    }

    protected static Component label(String key) {
        return Component.translatable("hubcolor." + key);
    }

    public final boolean isEspMenu() { return esp; }
    @Override public boolean isPauseScreen() { return !esp; }
    @Override public void removed() { HubColorClient.CONFIG.save(); }

    @Override
    protected void init() {
        x = (width - INNER) / 2;
        y = (height - 216) / 2;
    }

    protected void footer(Component reset, Runnable resetAction, Runnable done) {
        addRenderableWidget(new Action(x, y + 180, 126, reset, false, resetAction, null));
        addRenderableWidget(new Action(x + 134, y + 180, 126,
                Component.translatable("gui.done"), true, done, null));
    }

    protected class Action extends Button {
        private final boolean primary;
        private final IntSupplier sample;

        protected Action(int left, int top, int width, Component text, boolean primary,
                         Runnable action, IntSupplier sample) {
            super(left, top, width, 22, text, b -> action.run(), DEFAULT_NARRATION);
            this.primary = primary;
            this.sample = sample;
        }

        @Override
        protected void renderContents(GuiGraphics g, int mouseX, int mouseY, float delta) {
            int left = getX(), top = getY();
            boolean hot = isHoveredOrFocused();
            int fill = primary ? (hot ? 0xFFA5F7E0 : ACCENT) : (hot ? 0xFF34465E : FIELD);
            int ink = primary ? 0xFF0D2526 : TEXT;
            g.fill(left, top, getRight(), getBottom(), fill);
            if (!primary || hot) g.renderOutline(left, top, width, height, hot ? TEXT : LINE);
            if (sample != null) {
                g.fill(left + 7, top + 5, left + 19, top + 17, 0xFF000000 | sample.getAsInt());
                g.renderOutline(left + 6, top + 4, 14, 14, 0xFF637189);
            }
            int center = left + width / 2 + (sample == null ? 0 : 7);
            g.drawString(font, getMessage(), center - font.width(getMessage()) / 2, top + 7, ink, false);
        }
    }

    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float delta) {
        if (!esp) super.renderBackground(g, mouseX, mouseY, delta);
        g.fill(0, 0, width, height, esp ? 0x61040911 : 0x83040911);
        int left = x - 16;
        g.fill(left + 2, y + 3, x + INNER + 18, y + 219, 0x55000000);
        g.fill(left, y, x + INNER + 16, y + 216, 0xFF111924);
        g.renderOutline(left, y, INNER + 32, 216, LINE);
        g.fill(x, y + 35, x + INNER, y + 36, LINE);
        g.fill(x, y + 167, x + INNER, y + 168, LINE);
        g.fill(x, y + 15, x + 3, y + 23, 0xFF80A7FF);
        g.fill(x + 5, y + 11, x + 8, y + 23, ACCENT);
        g.fill(x + 10, y + 13, x + 13, y + 23, 0xFFFFBC81);
        g.drawString(font, title, x + 21, y + 14, TEXT, false);
        String badge = esp ? "ESP  ON" : "Hub Color";
        g.drawString(font, badge, x + INNER - font.width(badge), y + 14, esp ? ACCENT : MUTED, false);
    }
}
