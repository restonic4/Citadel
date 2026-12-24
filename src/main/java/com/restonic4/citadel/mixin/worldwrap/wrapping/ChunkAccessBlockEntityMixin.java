package com.restonic4.citadel.mixin.worldwrap.wrapping;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.restonic4.citadel.core.worldwrap.wrapping.WorldWrap;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.chunk.ChunkAccess;
import org.spongepowered.asm.mixin.Mixin;

/** Block entity data waiting for its block entity is keyed by canonical position. */
@Mixin(ChunkAccess.class)
public class ChunkAccessBlockEntityMixin {
    /**
     * World generation records a placeholder for a block entity at the position it placed the
     * block, which can be an alias. Vanilla then "repairs" a tag outside the chunk with a warning.
     * This stores the canonical position in the tag in the first place.
     */
    @WrapMethod(method = "setBlockEntityNbt(Lnet/minecraft/nbt/CompoundTag;)V")
    private void citadel$storeNbtAtCanonicalPos(CompoundTag entityTag, Operation<Void> original) {
        WorldWrap wrap = WorldWrap.of(this);
        if (wrap.enabled()) {
            BlockPos canonical = wrap.block(new BlockPos(entityTag.getIntOr("x", 0), entityTag.getIntOr("y", 0), entityTag.getIntOr("z", 0)));
            entityTag.putInt("x", canonical.getX());
            entityTag.putInt("z", canonical.getZ());
        }
        original.call(entityTag);
    }

    /** Lookup of that data by canonical position. */
    @WrapMethod(method = "getBlockEntityNbt(Lnet/minecraft/core/BlockPos;)Lnet/minecraft/nbt/CompoundTag;")
    private CompoundTag citadel$getNbtAtCanonicalPos(BlockPos blockPos, Operation<CompoundTag> original) {
        return original.call(WorldWrap.of(this).block(blockPos));
    }
}
