package com.example.cosmetics.mixin;

/** Marks a render state as belonging to the local player, so only you see the cosmetics. */
public interface LocalPlayerFlag {
    boolean cosmetics$isLocal();
    void cosmetics$setLocal(boolean local);
}
