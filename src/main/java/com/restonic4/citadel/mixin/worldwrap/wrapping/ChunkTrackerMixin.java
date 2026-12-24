package com.restonic4.citadel.mixin.worldwrap.wrapping;

import com.restonic4.citadel.core.worldwrap.wrapping.WorldWrap;
import com.restonic4.citadel.core.worldwrap.wrapping.WrapAware;
import net.minecraft.server.level.ChunkTracker;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Chunk level propagation looks neighbors up by canonical chunk. */
@Mixin(ChunkTracker.class)
public class ChunkTrackerMixin implements WrapAware {
    /** Every concrete tracker is owned by a distance manager, its own mixin says which wrap (see the sibling mixins). */
    @Override
    public WorldWrap citadel$wrap() {
        return WorldWrap.OFF;
    }

    /** The neighbors of a seam chunk are aliases, packs the canonical neighbor so its level is found. */
    @WrapOperation(method = "checkNeighborsAfterUpdate", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/ChunkPos;pack(II)J"))
    private long citadel$wrapCheckNeighborsAfterUpdate(int x, int z, Operation<Long> original) {
        WorldWrap wrap = WorldWrap.of(this);
        return original.call(wrap.chunk(x), wrap.chunk(z));
    }

    /** Same as {@code citadel$wrapCheckNeighborsAfterUpdate}, for the level computation. */
    @WrapOperation(method = "getComputedLevel", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/ChunkPos;pack(II)J"))
    private long citadel$wrapGetComputedLevel(int x, int z, Operation<Long> original) {
        WorldWrap wrap = WorldWrap.of(this);
        return original.call(wrap.chunk(x), wrap.chunk(z));
    }
}
