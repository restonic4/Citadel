package com.restonic4.citadel.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.server.level.ChunkResult;
import net.minecraft.server.level.ServerChunkCache;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import org.spongepowered.asm.mixin.Mixin;

import java.util.concurrent.CompletableFuture;

@Mixin(ServerChunkCache.class)
public class ServerChunkCacheMixin {
    @WrapMethod(method = "getChunk(IILnet/minecraft/world/level/chunk/status/ChunkStatus;Z)Lnet/minecraft/world/level/chunk/ChunkAccess;")
    private ChunkAccess citadel$ola(int x, int z, ChunkStatus targetStatus, boolean loadOrGenerate, Operation<ChunkAccess> original) {
        return original.call(0, 0, targetStatus, loadOrGenerate);
    }

    @WrapMethod(method = "getChunkNow(II)Lnet/minecraft/world/level/chunk/LevelChunk;")
    private LevelChunk citadel$ola2(int x, int z, Operation<LevelChunk> original) {
        return original.call(0, 0);
    }

    @WrapMethod(method = "getChunkFuture(IILnet/minecraft/world/level/chunk/status/ChunkStatus;Z)Ljava/util/concurrent/CompletableFuture;")
    private CompletableFuture<ChunkResult<ChunkAccess>> citadel$ola3(int x, int z, ChunkStatus targetStatus, boolean loadOrGenerate, Operation<CompletableFuture<ChunkResult<ChunkAccess>>> original) {
        return original.call(0, 0, targetStatus, loadOrGenerate);
    }

    @WrapMethod(method = "hasChunk(II)Z")
    private boolean citadel$ola4(int x, int z, Operation<Boolean> original) {
        return original.call(0, 0);
    }
}
