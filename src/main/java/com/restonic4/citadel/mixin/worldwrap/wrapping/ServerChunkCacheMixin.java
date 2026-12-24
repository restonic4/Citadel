package com.restonic4.citadel.mixin.worldwrap.wrapping;

import com.restonic4.citadel.core.worldwrap.wrapping.WorldWrap;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.server.level.ChunkResult;
import net.minecraft.server.level.ServerChunkCache;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;

import java.util.concurrent.CompletableFuture;
import org.spongepowered.asm.mixin.Shadow;

/** Chunk lookups on the server resolve the canonical chunk. */
@Mixin(ServerChunkCache.class)
public class ServerChunkCacheMixin {
    @Shadow @Final private ServerLevel level;

    /** Any alias coordinate returns the canonical chunk. */
    @WrapMethod(method = "getChunk(IILnet/minecraft/world/level/chunk/status/ChunkStatus;Z)Lnet/minecraft/world/level/chunk/ChunkAccess;")
    private ChunkAccess citadel$wrapGetChunk(int x, int z, ChunkStatus targetStatus, boolean loadOrGenerate, Operation<ChunkAccess> original) {
        WorldWrap wrap = WorldWrap.of(this.level);
        return original.call(wrap.chunk(x), wrap.chunk(z), targetStatus, loadOrGenerate);
    }

    /** Same as {@code citadel$wrapGetChunk}, for the non-blocking lookup. */
    @WrapMethod(method = "getChunkNow(II)Lnet/minecraft/world/level/chunk/LevelChunk;")
    private LevelChunk citadel$wrapGetChunkNow(int x, int z, Operation<LevelChunk> original) {
        WorldWrap wrap = WorldWrap.of(this.level);
        return original.call(wrap.chunk(x), wrap.chunk(z));
    }

    /** Same as {@code citadel$wrapGetChunk}, for the future returning lookup. */
    @WrapMethod(method = "getChunkFuture(IILnet/minecraft/world/level/chunk/status/ChunkStatus;Z)Ljava/util/concurrent/CompletableFuture;")
    private CompletableFuture<ChunkResult<ChunkAccess>> citadel$wrapGetChunkFuture(int x, int z, ChunkStatus targetStatus, boolean loadOrGenerate, Operation<CompletableFuture<ChunkResult<ChunkAccess>>> original) {
        WorldWrap wrap = WorldWrap.of(this.level);
        return original.call(wrap.chunk(x), wrap.chunk(z), targetStatus, loadOrGenerate);
    }

    /** Same as {@code citadel$wrapGetChunk}, for the existence check. */
    @WrapMethod(method = "hasChunk(II)Z")
    private boolean citadel$wrapHasChunk(int x, int z, Operation<Boolean> original) {
        WorldWrap wrap = WorldWrap.of(this.level);
        return original.call(wrap.chunk(x), wrap.chunk(z));
    }
}
