package com.example.cosmetics;

import net.minecraft.client.MinecraftClient;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleTypes;
import java.util.List;
import java.util.Random;

public class Modules {
    static final Random R = new Random();

    public static final Module AMBIENT = new Module("Ambient Particles", "Sparkles and comets around you") {
        @Override public void tick(MinecraftClient mc) {
            if (mc.player == null || mc.world == null) return;
            for (int i = 0; i < 2; i++) {
                double a = R.nextDouble() * Math.PI * 2, r = 0.8 + R.nextDouble() * 1.4;
                double x = mc.player.getX() + Math.cos(a) * r, z = mc.player.getZ() + Math.sin(a) * r;
                double y = mc.player.getY() + R.nextDouble() * 2.2;
                mc.world.addParticleClient(ParticleTypes.END_ROD, x, y, z, 0, 0.01, 0);
            }
            if (R.nextInt(12) == 0) { // comet
                double x = mc.player.getX() + R.nextGaussian() * 3, z = mc.player.getZ() + R.nextGaussian() * 3;
                mc.world.addParticleClient(ParticleTypes.FIREWORK, x, mc.player.getY() + 3, z, 0.15, -0.12, 0.1);
            }
        }
    };

    public static final Module WEATHER = new Module("Celestial Weather", "Stardust, luminous rain, glowing snow") {
        @Override public void tick(MinecraftClient mc) {
            if (mc.player == null || mc.world == null) return;
            for (int i = 0; i < 6; i++) {
                double x = mc.player.getX() + (R.nextDouble() - 0.5) * 24, z = mc.player.getZ() + (R.nextDouble() - 0.5) * 24;
                double y = mc.player.getY() + 6 + R.nextDouble() * 6;
                ParticleEffect p = switch (R.nextInt(3)) { case 0 -> ParticleTypes.END_ROD; case 1 -> ParticleTypes.SNOWFLAKE; default -> ParticleTypes.GLOW; };
                mc.world.addParticleClient(p, x, y, z, 0, -0.15, 0);
            }
        }
    };

    public static final Module PETS = new Module("Crypto Pets", "Glowing coins circling you") {
        int t;
        @Override public void tick(MinecraftClient mc) {
            if (mc.player == null || mc.world == null) return;
            t++;
            for (int k = 0; k < 3; k++) {
                double a = t * 0.12 + k * Math.PI * 2 / 3;
                mc.world.addParticleClient(ParticleTypes.WAX_ON,
                    mc.player.getX() + Math.cos(a) * 1.1, mc.player.getY() + 1.0 + Math.sin(t * 0.07 + k) * 0.3,
                    mc.player.getZ() + Math.sin(a) * 1.1, 0, 0, 0);
            }
        }
    };

    public static final Module PULSE = new Module("Click Pulse", "A ring pulses out of the crosshair when you click") {};

    public static final Module HEADLESS = new Module("Headless", "Removes your head (only you see it)") {};
    public static final Module KORBLOX = new Module("Korblox Leg", "Swaps your right leg for a bone spike") {};

    public static final List<Module> ALL = List.of(HEADLESS, KORBLOX, AMBIENT, WEATHER, PETS, PULSE);
}
