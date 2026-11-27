package com.myvisuals;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.sound.SoundEvents;

/** Rysowanie efektow na HUD. Wszystkie kolory to ARGB. Motyw: fiolet. */
public final class Effects {
    // Paleta MyVisuals (RGB bez alfy)
    public static final int PURPLE = 0xA855F7;
    public static final int PURPLE_LIGHT = 0xD8B4FE;
    public static final int PURPLE_DEEP = 0x5B21B6;
    public static final int MAGENTA = 0xD946EF;

    private static final long HIT_MS = 300;
    private static long lastHit = 0;

    private Effects() {}

    public static void onHit() {
        lastHit = System.currentTimeMillis();
        if (Config.get().hitSound) {
            MinecraftClient mc = MinecraftClient.getInstance();
            mc.getSoundManager().play(PositionedSoundInstance.master(
                    SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP, 0.7f, 0.8f));
        }
    }

    public static void render(DrawContext ctx, MinecraftClient mc) {
        Config cfg = Config.get();
        int w = ctx.getScaledWindowWidth();
        int h = ctx.getScaledWindowHeight();

        if (cfg.vignette) {
            drawVignette(ctx, w, h, PURPLE_DEEP, 0.55f * cfg.intensity);
        }
        if (cfg.hurtFlash && mc.player.hurtTime > 0) {
            float t = mc.player.hurtTime / (float) Math.max(1, mc.player.maxHurtTime);
            drawVignette(ctx, w, h, MAGENTA, Math.min(1f, 0.9f * t * cfg.intensity + 0.1f * t));
        }
        if (cfg.infoHud) {
            drawInfoHud(ctx, mc);
        }
        if (cfg.keystrokes) {
            drawKeystrokes(ctx, mc, h);
        }
        if (cfg.hitMarker) {
            long age = System.currentTimeMillis() - lastHit;
            if (age >= 0 && age < HIT_MS) {
                float t = 1f - age / (float) HIT_MS;
                drawHitMarker(ctx, w / 2, h / 2, t);
            }
        }
    }

    /** Zaokraglona pastylka na srodku gory: FPS | ping | pozycja. */
    private static void drawInfoHud(DrawContext ctx, MinecraftClient mc) {
        String fps = mc.getCurrentFps() + " FPS";
        String ping = "-- ms";
        if (mc.getNetworkHandler() != null) {
            var entry = mc.getNetworkHandler().getPlayerListEntry(mc.player.getUuid());
            if (entry != null && entry.getLatency() > 0) ping = entry.getLatency() + " ms";
        }
        String pos = mc.player.getBlockX() + " " + mc.player.getBlockY() + " " + mc.player.getBlockZ();

        String sep = "  |  ";
        int fw = mc.textRenderer.getWidth(fps);
        int pw = mc.textRenderer.getWidth(ping);
        int xw = mc.textRenderer.getWidth(pos);
        int sw = mc.textRenderer.getWidth(sep);
        int padX = 10, h = 18, r = 7;
        int w = fw + pw + xw + sw * 2 + padX * 2;
        int x = (ctx.getScaledWindowWidth() - w) / 2;
        int y = 6;

        roundedFill(ctx, x - 1, y - 1, w + 2, h + 2, r + 1, argb(PURPLE, 0.55f));
        roundedFill(ctx, x, y, w, h, r, argb(0x150B26, 0.85f));

        int ty = y + (h - 8) / 2;
        int cx = x + padX;
        ctx.drawTextWithShadow(mc.textRenderer, fps, cx, ty, argb(PURPLE_LIGHT, 1f));
        cx += fw;
        ctx.drawTextWithShadow(mc.textRenderer, sep, cx, ty, argb(PURPLE_DEEP, 1f));
        cx += sw;
        ctx.drawTextWithShadow(mc.textRenderer, ping, cx, ty, 0xFFEDE4FB);
        cx += pw;
        ctx.drawTextWithShadow(mc.textRenderer, sep, cx, ty, argb(PURPLE_DEEP, 1f));
        cx += sw;
        ctx.drawTextWithShadow(mc.textRenderer, pos, cx, ty, 0xFFEDE4FB);
    }

    /** Prostokat z zaokraglonymi rogami (rzad po rzedzie). */
    private static void roundedFill(DrawContext ctx, int x, int y, int w, int h, int r, int color) {
        r = Math.min(r, Math.min(w, h) / 2);
        for (int row = 0; row < h; row++) {
            int inset = 0;
            if (row < r) {
                double dy = r - row - 0.5;
                inset = (int) Math.ceil(r - Math.sqrt(Math.max(0, r * r - dy * dy)));
            } else if (row >= h - r) {
                double dy = row - (h - r) + 0.5;
                inset = (int) Math.ceil(r - Math.sqrt(Math.max(0, r * r - dy * dy)));
            }
            ctx.fill(x + inset, y + row, x + w - inset, y + row + 1, color);
        }
    }

    /** Klawisze W A S D w lewym dolnym rogu; wcisniety swieci na fioletowo. */
    private static void drawKeystrokes(DrawContext ctx, MinecraftClient mc, int h) {
        int s = 18, g = 2;
        int x0 = 6, y0 = h - 6 - (s * 2 + g);
        drawKey(ctx, mc, mc.options.forwardKey, "W", x0 + s + g, y0, s);
        drawKey(ctx, mc, mc.options.leftKey, "A", x0, y0 + s + g, s);
        drawKey(ctx, mc, mc.options.backKey, "S", x0 + s + g, y0 + s + g, s);
        drawKey(ctx, mc, mc.options.rightKey, "D", x0 + (s + g) * 2, y0 + s + g, s);
    }

    private static void drawKey(DrawContext ctx, MinecraftClient mc, KeyBinding key, String label,
                                int x, int y, int s) {
        boolean down = key.isPressed();
        ctx.fill(x, y, x + s, y + s, down ? argb(PURPLE, 0.85f) : argb(0x150B26, 0.7f));
        ctx.drawBorder(x, y, s, s, argb(down ? PURPLE_LIGHT : PURPLE_DEEP, 1f));
        int tx = x + (s - mc.textRenderer.getWidth(label)) / 2;
        ctx.drawTextWithShadow(mc.textRenderer, label, tx, y + (s - 8) / 2, 0xFFFFFFFF);
    }

    /** Gradienty od krawedzi ekranu do srodka. */
    private static void drawVignette(DrawContext ctx, int w, int h, int rgb, float alpha) {
        int edge = argb(rgb, alpha);
        int clear = argb(rgb, 0f);
        int bw = Math.max(24, w / 6);
        int bh = Math.max(24, h / 6);
        ctx.fillGradient(0, 0, w, bh, edge, clear);
        ctx.fillGradient(0, h - bh, w, h, clear, edge);
        int steps = 10;
        for (int i = 0; i < steps; i++) {
            float k = 1f - i / (float) steps;
            int c = argb(rgb, alpha * k * k);
            int x0 = i * bw / steps;
            int x1 = (i + 1) * bw / steps;
            ctx.fill(x0, bh, x1, h - bh, c);
            ctx.fill(w - x1, bh, w - x0, h - bh, c);
        }
    }

    /** Fioletowy krzyzyk; ramiona sie rozsuwaja, gdy efekt gasnie. */
    private static void drawHitMarker(DrawContext ctx, int cx, int cy, float t) {
        int color = argb(PURPLE_LIGHT, Math.max(0.15f, t));
        int glow = argb(PURPLE, Math.max(0.1f, t * 0.6f));
        int gap = 3 + Math.round((1f - t) * 4f);
        int len = 5;
        for (int i = 0; i < len; i++) {
            int o = gap + i;
            // cien (grubszy, fioletowy)
            ctx.fill(cx - o - 2, cy - o - 2, cx - o + 1, cy - o + 1, glow);
            ctx.fill(cx + o - 1, cy - o - 2, cx + o + 2, cy - o + 1, glow);
            ctx.fill(cx - o - 2, cy + o - 1, cx - o + 1, cy + o + 2, glow);
            ctx.fill(cx + o - 1, cy + o - 1, cx + o + 2, cy + o + 2, glow);
            // rdzen (jasny)
            ctx.fill(cx - o - 1, cy - o - 1, cx - o, cy - o, color);
            ctx.fill(cx + o, cy - o - 1, cx + o + 1, cy - o, color);
            ctx.fill(cx - o - 1, cy + o, cx - o, cy + o + 1, color);
            ctx.fill(cx + o, cy + o, cx + o + 1, cy + o + 1, color);
        }
    }

    public static int argb(int rgb, float alpha) {
        int a = Math.max(0, Math.min(255, Math.round(alpha * 255f)));
        return (a << 24) | (rgb & 0xFFFFFF);
    }
}
