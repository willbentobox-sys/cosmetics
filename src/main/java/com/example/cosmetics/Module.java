package com.example.cosmetics;

import net.minecraft.client.MinecraftClient;

public abstract class Module {
    public final String name, description;
    public boolean enabled;
    public float anim; // 0..1 for toggle animation

    protected Module(String name, String description) { this.name = name; this.description = description; }
    public void tick(MinecraftClient mc) {}
}
