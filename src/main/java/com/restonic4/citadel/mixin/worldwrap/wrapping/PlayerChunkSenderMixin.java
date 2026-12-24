package com.restonic4.citadel.mixin.worldwrap.wrapping;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.restonic4.citadel.core.worldwrap.wrapping.WorldWrap;
import net.minecraft.server.network.PlayerChunkSender;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.LevelChunk;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Chunk send order near the player. */
@Mixin(PlayerChunkSender.class)
public class PlayerChunkSenderMixin {
    /**
     * Pending chunks are canonical but the player's chunk is real, so sort by the shortest distance
     * through the world edge. Otherwise, far from the origin chunks arrived in the wrong order.
     */
    @WrapOperation(
            method = "lambda$collectChunksToSend$0",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/ChunkPos;distanceSquared(Lnet/minecraft/world/level/ChunkPos;)I"),
            require = 1
    )
    private static int citadel$wrappedChunkDistanceSquared(ChunkPos playerChunk, ChunkPos pos, Operation<Integer> original, @Local(argsOnly = true, name = "chunk") LevelChunk sentChunk) {
        WorldWrap wrap = WorldWrap.of(sentChunk.getLevel());
        return wrap.enabled() ? wrap.chunkDistanceSquared(playerChunk, pos) : original.call(playerChunk, pos);
    }
}
