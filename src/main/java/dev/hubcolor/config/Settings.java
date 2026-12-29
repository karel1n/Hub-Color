package dev.hubcolor.config;

/** Preferences only. There is deliberately no field for the running ESP session. */
public final class Settings {
    public static final int VANILLA = -1;
    public static final int DEFAULT_BOX = 0x00FF00;
    public static final int DEFAULT_TRACER = 0x53DFFF;
    private int buttonColor = VANILLA;
    private int boxColor = DEFAULT_BOX;
    private int tracerColor = DEFAULT_TRACER;
    private int lineWidth = 2;
    private boolean tracers;

    public int buttonColor() { return buttonColor; }
    public int boxColor() { return boxColor; }
    public int tracerColor() { return tracerColor; }
    public int lineWidth() { return lineWidth; }
    public boolean tracers() { return tracers; }

    public void buttonColor(int rgb) { buttonColor = rgb == VANILLA ? VANILLA : rgb & 0xFFFFFF; }
    public void boxColor(int rgb) { boxColor = rgb & 0xFFFFFF; }
    public void tracerColor(int rgb) { tracerColor = rgb & 0xFFFFFF; }
    public void lineWidth(int pixels) { lineWidth = Math.clamp(pixels, 1, 8); }
    public void tracers(boolean enabled) { tracers = enabled; }

    public void resetEsp() {
        boxColor = DEFAULT_BOX;
        tracerColor = DEFAULT_TRACER;
        lineWidth = 2;
        tracers = false;
    }
}
