package com.restonic4.citadel.mixin.worldwrap.wrapping;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.restonic4.citadel.core.worldwrap.wrapping.WorldWrap;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.ChunkAccess;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

/** World generation region distances use the shortest distance through the world edge. */
@Mixin(WorldGenRegion.class)
public class WorldGenRegionMixin {
    @Shadow @Final private ServerLevel level;

    /**
     * The region maps chunk status by chessboard distance from the chunk being generated. Across an
     * edge that distance is a world long and cells were missing ('Requested chunk unavailable
     * during world generation'). Uses the torus distance.
     */
    @WrapOperation(
            method = {
                    "getChunk(IILnet/minecraft/world/level/chunk/status/ChunkStatus;Z)Lnet/minecraft/world/level/chunk/ChunkAccess;",
                    "hasChunk(II)Z"
            },
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/ChunkPos;getChessboardDistance(II)I"),
            require = 2
    )
    private int citadel$wrappedChessboardDistance(ChunkPos from, int x, int z, Operation<Integer> original) {
        WorldWrap wrap = WorldWrap.of(this.level);
        return wrap.enabled() ? wrap.chunkDistance(from, x, z) : original.call(from, x, z);
    }

    /**
     * The constructor's cell mapper has no level in reach, but the center
     * chunk it measures from belongs to the level being generated.
     */
    @WrapOperation(
            method = "lambda$new$2",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/ChunkPos;getChessboardDistance(II)I"),
            require = 1
    )
    private static int citadel$wrappedCellDistance(ChunkPos from, int x, int z, Operation<Integer> original, @Local(argsOnly = true, name = "center") ChunkAccess center) {
        WorldWrap wrap = WorldWrap.of(center);
        return wrap.enabled() ? wrap.chunkDistance(from, x, z) : original.call(from, x, z);
    }
}
