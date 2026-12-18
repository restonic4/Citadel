package com.restonic4.citadel.mixin;

import net.minecraft.server.level.ChunkTracker;
import net.minecraft.world.level.ChunkPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(ChunkTracker.class)
public class ChunkTrackerMixin {
    @Redirect(method = "checkNeighborsAfterUpdate", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/ChunkPos;pack(II)J"))
    private long a(int x, int z) {
        return ChunkPos.pack(0, 0);
    }

    @Redirect(method = "getComputedLevel", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/ChunkPos;pack(II)J"))
    private long b(int x, int z) {
        return ChunkPos.pack(0, 0);
    }
}
