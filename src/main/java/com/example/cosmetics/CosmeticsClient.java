package com.example.cosmetics;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.gui.DrawContext;
import org.lwjgl.glfw.GLFW;

public class CosmeticsClient implements ClientModInitializer {
    public static KeyBinding openKey;
    static long pulseStart = -1;
    static boolean wasAttack;

    @Override public void onInitializeClient() {
        openKey = KeyBindingHelper.registerKeyBinding(
            new KeyBinding("key.cosmetics.menu", GLFW.GLFW_KEY_RIGHT_SHIFT, KeyBinding.Category.MISC));

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (openKey.wasPressed()) if (mc.currentScreen == null) mc.setScreen(new MenuScreen());
            boolean atk = mc.options.attackKey.isPressed() && mc.currentScreen == null;
            if (atk && !wasAttack && Modules.PULSE.enabled) pulseStart = System.currentTimeMillis();
            wasAttack = atk;
            for (Module m : Modules.ALL) if (m.enabled) m.tick(mc);
        });

        HudRenderCallback.EVENT.register(CosmeticsClient::renderHud);
    }

    static void renderHud(DrawContext ctx, net.minecraft.client.render.RenderTickCounter tick) {
        if (pulseStart < 0 || !Modules.PULSE.enabled) return;
        float t = (System.currentTimeMillis() - pulseStart) / 350f;
        if (t >= 1f) { pulseStart = -1; return; }
        MinecraftClient mc = MinecraftClient.getInstance();
        int cx = mc.getWindow().getScaledWidth() / 2, cy = mc.getWindow().getScaledHeight() / 2;
        float r = 3 + t * 22;
        int alpha = (int) ((1f - t) * 220);
        int color = (alpha << 24) | 0x7C5CFF;
        for (int i = 0; i < 72; i++) {
            double a = i * Math.PI * 2 / 72;
            int x = cx + (int) Math.round(Math.cos(a) * r), y = cy + (int) Math.round(Math.sin(a) * r);
            ctx.fill(x, y, x + 1, y + 1, color);
        }
    }
}
