package com.myvisuals;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

/** Fioletowe menu ustawien rysowane recznie: przelaczniki i suwak. */
public class MyVisualsScreen extends Screen {
    private static final int PW = 240;
    private static final int HEADER = 30;
    private static final int ROW = 26;
    private static final int N = 6;
    private static final String[] LABELS = {"Hitmarker", "Wignieta", "Blysk po obrazeniach", "Dzwiek trafienia", "HUD: FPS i pozycja", "Klawisze WASD"};

    private final Screen parent;
    private int px, py, ph;
    private boolean dragging;

    public MyVisualsScreen(Screen parent) {
        super(Text.literal("MyVisuals"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        ph = HEADER + ROW * (N + 1) + 10;
        px = (this.width - PW) / 2;
        py = (this.height - ph) / 2;
    }

    private boolean get(int i) {
        Config c = Config.get();
        switch (i) {
            case 0: return c.hitMarker;
            case 1: return c.vignette;
            case 2: return c.hurtFlash;
            case 3: return c.hitSound;
            case 4: return c.infoHud;
            default: return c.keystrokes;
        }
    }

    private void set(int i, boolean v) {
        Config c = Config.get();
        switch (i) {
            case 0: c.hitMarker = v; break;
            case 1: c.vignette = v; break;
            case 2: c.hurtFlash = v; break;
            case 3: c.hitSound = v; break;
            case 4: c.infoHud = v; break;
            default: c.keystrokes = v; break;
        }
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        super.render(ctx, mouseX, mouseY, delta);
        Config cfg = Config.get();

        // panel
        ctx.fill(px, py, px + PW, py + ph, 0xF0150B26);
        ctx.drawBorder(px, py, PW, ph, Effects.argb(Effects.PURPLE_DEEP, 1f));
        ctx.fill(px, py, px + PW, py + 2, Effects.argb(Effects.PURPLE, 1f));
        ctx.drawTextWithShadow(this.textRenderer, "MyVisuals", px + 12, py + 11,
                Effects.argb(Effects.PURPLE_LIGHT, 1f));

        // przelaczniki
        for (int i = 0; i < N; i++) {
            int y = py + HEADER + i * ROW;
            boolean hover = mouseX >= px && mouseX < px + PW && mouseY >= y && mouseY < y + ROW;
            if (hover) ctx.fill(px + 2, y, px + PW - 2, y + ROW, 0x30A855F7);
            ctx.drawTextWithShadow(this.textRenderer, LABELS[i], px + 12, y + 9, 0xFFEDE4FB);

            boolean on = get(i);
            int tx = px + PW - 12 - 30;
            int ty = y + 7;
            ctx.fill(tx, ty, tx + 30, ty + 12, on ? Effects.argb(Effects.PURPLE, 1f) : 0xFF3A2A52);
            int kx = on ? tx + 30 - 11 : tx + 1;
            ctx.fill(kx, ty + 1, kx + 10, ty + 11, 0xFFFFFFFF);
        }

        // suwak sily
        int y = py + HEADER + N * ROW;
        ctx.drawTextWithShadow(this.textRenderer, "Sila", px + 12, y + 3, 0xFFEDE4FB);
        String pct = Math.round(cfg.intensity * 100) + "%";
        ctx.drawTextWithShadow(this.textRenderer, pct,
                px + PW - 12 - this.textRenderer.getWidth(pct), y + 3, Effects.argb(Effects.PURPLE_LIGHT, 1f));
        int sx = px + 12, sw = PW - 24, sy = y + 17;
        ctx.fill(sx, sy, sx + sw, sy + 4, 0xFF3A2A52);
        int filled = Math.round(sw * (cfg.intensity - 0.1f) / 0.9f);
        ctx.fill(sx, sy, sx + filled, sy + 4, Effects.argb(Effects.PURPLE, 1f));
        ctx.fill(sx + filled - 2, sy - 3, sx + filled + 3, sy + 7, 0xFFFFFFFF);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0) {
            for (int i = 0; i < N; i++) {
                int y = py + HEADER + i * ROW;
                if (mouseX >= px && mouseX < px + PW && mouseY >= y && mouseY < y + ROW) {
                    set(i, !get(i));
                    return true;
                }
            }
            int y = py + HEADER + N * ROW;
            if (mouseX >= px + 8 && mouseX < px + PW - 8 && mouseY >= y + 10 && mouseY < y + ROW) {
                dragging = true;
                updateSlider(mouseX);
                return true;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dx, double dy) {
        if (dragging) {
            updateSlider(mouseX);
            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, dx, dy);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        dragging = false;
        return super.mouseReleased(mouseX, mouseY, button);
    }

    private void updateSlider(double mouseX) {
        double v = (mouseX - (px + 12)) / (PW - 24);
        v = Math.max(0.0, Math.min(1.0, v));
        float val = 0.1f + (float) v * 0.9f;
        Config.get().intensity = Math.round(val * 20f) / 20f; // krok 5%
    }

    @Override
    public void close() {
        Config.save();
        if (this.client != null) this.client.setScreen(parent);
    }
}
