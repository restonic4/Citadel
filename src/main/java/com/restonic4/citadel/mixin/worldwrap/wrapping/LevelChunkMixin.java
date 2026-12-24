package com.restonic4.citadel.mixin.worldwrap.wrapping;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.restonic4.citadel.core.worldwrap.wrapping.CanonicalPosition;
import com.restonic4.citadel.core.worldwrap.wrapping.WorldWrap;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.chunk.LevelChunk;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

/** Block entities are looked up by canonical position. */
@Mixin(LevelChunk.class)
public class LevelChunkMixin {
    @Shadow @Final private Level level;

    /**
     * There is one block entity per block, stored canonically; looks it up (or creates it) by canonical position.
     */
    @WrapMethod(method = "getBlockEntity(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/chunk/LevelChunk$EntityCreationType;)Lnet/minecraft/world/level/block/entity/BlockEntity;")
    private BlockEntity citadel$getBlockEntityAtCanonicalPos(BlockPos pos, LevelChunk.EntityCreationType creationType, Operation<BlockEntity> original) {
        return original.call(WorldWrap.of(this.level).block(pos), creationType);
    }

    /**
     * A block entity can be built with an alias position (moving pistons are), and it has no level
     * until a chunk takes it. This is where it joins the world, so its stored position becomes the
     * canonical one before anything is keyed by it.
     */
    @WrapMethod(method = "setBlockEntity(Lnet/minecraft/world/level/block/entity/BlockEntity;)V")
    private void citadel$setBlockEntityAtCanonicalPos(BlockEntity blockEntity, Operation<Void> original) {
        CanonicalPosition.canonicalize(WorldWrap.of(this.level), blockEntity);
        original.call(blockEntity);
    }

    /** Counterpart for removal. */
    @WrapMethod(method = "removeBlockEntity(Lnet/minecraft/core/BlockPos;)V")
    private void citadel$removeBlockEntityAtCanonicalPos(BlockPos pos, Operation<Void> original) {
        original.call(WorldWrap.of(this.level).block(pos));
    }
}
