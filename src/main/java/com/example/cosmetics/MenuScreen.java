package com.example.cosmetics;

import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.input.KeyInput;
import net.minecraft.text.Text;

public class MenuScreen extends Screen {
    static final int BG = 0xE60E0F14, PANEL = 0xFF16181F, CARD = 0xFF1D2029, CARD_HOVER = 0xFF252937,
        ACCENT = 0xFF7C5CFF, TEXT = 0xFFF2F3F7, MUTED = 0xFF8A8FA3, OFF = 0xFF3A3E4F;
    static final int W = 360, CARD_H = 46, GAP = 8;
    int px, py, ph;
    long last = System.nanoTime();

    public MenuScreen() { super(Text.literal("Cosmetics")); }

    @Override protected void init() {
        ph = 58 + Modules.ALL.size() * (CARD_H + GAP) + 6;
        px = (width - W) / 2; py = (height - ph) / 2;
    }

    int cardY(int i) { return py + 52 + i * (CARD_H + GAP); }

    @Override public void render(DrawContext ctx, int mx, int my, float delta) {
        long now = System.nanoTime(); float dt = (now - last) / 1e9f; last = now;
        ctx.fill(0, 0, width, height, BG);
        rounded(ctx, px, py, W, ph, PANEL);
        ctx.fill(px + 16, py + 18, px + 20, py + 34, ACCENT);
        ctx.drawText(textRenderer, "COSMETICS", px + 28, py + 18, TEXT, true);
        ctx.drawText(textRenderer, Modules.ALL.stream().filter(m -> m.enabled).count() + "/" + Modules.ALL.size() + " active", px + 28, py + 29, MUTED, false);

        for (int i = 0; i < Modules.ALL.size(); i++) {
            Module m = Modules.ALL.get(i);
            int y = cardY(i), x = px + 10, w = W - 20;
            boolean hover = mx >= x && mx < x + w && my >= y && my < y + CARD_H;
            rounded(ctx, x, y, w, CARD_H, hover ? CARD_HOVER : CARD);
            ctx.drawText(textRenderer, m.name, x + 14, y + 11, TEXT, true);
            ctx.drawText(textRenderer, m.description, x + 14, y + 26, MUTED, false);
            m.anim += ((m.enabled ? 1f : 0f) - m.anim) * Math.min(1f, dt * 14f);
            toggle(ctx, x + w - 46, y + 14, m.anim);
        }
    }

    void toggle(DrawContext ctx, int x, int y, float a) {
        int c = lerp(OFF, ACCENT, a);
        rounded(ctx, x, y, 32, 16, c);
        int kx = x + 2 + Math.round(a * 16);
        rounded(ctx, kx, y + 2, 12, 12, 0xFFFFFFFF);
    }

    static int lerp(int a, int b, float t) {
        int r = 0xFF000000;
        for (int s = 0; s <= 16; s += 8) {
            int ca = (a >> s) & 0xFF, cb = (b >> s) & 0xFF;
            r |= (ca + Math.round((cb - ca) * t)) << s;
        }
        return r;
    }

    static void rounded(DrawContext ctx, int x, int y, int w, int h, int c) {
        ctx.fill(x + 2, y, x + w - 2, y + h, c);
        ctx.fill(x, y + 2, x + w, y + h - 2, c);
        ctx.fill(x + 1, y + 1, x + w - 1, y + h - 1, c);
    }

    @Override public boolean mouseClicked(Click click, boolean doubled) {
        if (click.button() == 0) {
            for (int i = 0; i < Modules.ALL.size(); i++) {
                int y = cardY(i), x = px + 10;
                if (click.x() >= x && click.x() < x + W - 20 && click.y() >= y && click.y() < y + CARD_H) {
                    Modules.ALL.get(i).enabled ^= true;
                    return true;
                }
            }
        }
        return super.mouseClicked(click, doubled);
    }

    @Override public boolean keyPressed(KeyInput input) {
        if (CosmeticsClient.openKey.matchesKey(input)) { close(); return true; }
        return super.keyPressed(input);
    }

    @Override public boolean shouldPause() { return false; }
}
