package com.example.cosmetics.mixin;

import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(PlayerEntityRenderState.class)
public class PlayerEntityRenderStateMixin implements LocalPlayerFlag {
    @Unique private boolean cosmetics$local;
    @Override public boolean cosmetics$isLocal() { return cosmetics$local; }
    @Override public void cosmetics$setLocal(boolean local) { this.cosmetics$local = local; }
}
