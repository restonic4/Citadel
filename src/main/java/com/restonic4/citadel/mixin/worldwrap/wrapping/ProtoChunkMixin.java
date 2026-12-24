package com.restonic4.citadel.mixin.worldwrap.wrapping;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.restonic4.citadel.core.worldwrap.wrapping.CanonicalPosition;
import com.restonic4.citadel.core.worldwrap.wrapping.WorldWrap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.chunk.ProtoChunk;
import org.spongepowered.asm.mixin.Mixin;

/**
 * Chunks still being generated keep their block entities by position, and world generation reaches
 * across the edge with alias positions. Every accessor keyed by position folds it first, or a block
 * entity placed at an alias is stored (and saved) at a position outside its chunk and never found again.
 */
@Mixin(ProtoChunk.class)
public class ProtoChunkMixin {
    /** The block entity joins the chunk with its canonical position. */
    @WrapMethod(method = "setBlockEntity(Lnet/minecraft/world/level/block/entity/BlockEntity;)V")
    private void citadel$setBlockEntityAtCanonicalPos(BlockEntity blockEntity, Operation<Void> original) {
        CanonicalPosition.canonicalize(WorldWrap.of(this), blockEntity);
        original.call(blockEntity);
    }

    /** Lookup by canonical position. */
    @WrapMethod(method = "getBlockEntity(Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/block/entity/BlockEntity;")
    private BlockEntity citadel$getBlockEntityAtCanonicalPos(BlockPos pos, Operation<BlockEntity> original) {
        return original.call(WorldWrap.of(this).block(pos));
    }

    /** Removal by canonical position. */
    @WrapMethod(method = "removeBlockEntity(Lnet/minecraft/core/BlockPos;)V")
    private void citadel$removeBlockEntityAtCanonicalPos(BlockPos pos, Operation<Void> original) {
        original.call(WorldWrap.of(this).block(pos));
    }

    /** Saving looks the block entity up by position. */
    @WrapMethod(method = "getBlockEntityNbtForSaving(Lnet/minecraft/core/BlockPos;Lnet/minecraft/core/HolderLookup$Provider;)Lnet/minecraft/nbt/CompoundTag;")
    private CompoundTag citadel$saveBlockEntityAtCanonicalPos(BlockPos blockPos, HolderLookup.Provider registryAccess, Operation<CompoundTag> original) {
        return original.call(WorldWrap.of(this).block(blockPos), registryAccess);
    }
}
