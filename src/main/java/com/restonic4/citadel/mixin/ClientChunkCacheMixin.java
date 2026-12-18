package com.restonic4.citadel.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.client.multiplayer.ClientChunkCache;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(ClientChunkCache.class)
public class ClientChunkCacheMixin {
    @WrapMethod(method = "getChunk(IILnet/minecraft/world/level/chunk/status/ChunkStatus;Z)Lnet/minecraft/world/level/chunk/LevelChunk;")
    private LevelChunk a(int x, int z, ChunkStatus targetStatus, boolean loadOrGenerate, Operation<LevelChunk> original) {
        return original.call(0, 0, targetStatus, loadOrGenerate);
    }

    @WrapMethod(method = "updateViewCenter")
    private void b(int x, int z, Operation<Void> original) {
        original.call(0, 0);
    }
}
