package com.restonic4.citadel.mixin.worldwrap.wrapping;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.restonic4.citadel.core.worldwrap.wrapping.ClientWrap;
import net.minecraft.client.renderer.chunk.SectionCopy;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.spongepowered.asm.mixin.Mixin;

/** Section meshing finds block entities by canonical position. */
@Mixin(SectionCopy.class)
public class SectionCopyMixin {
    /**
     * The mesh snapshot copies the chunk's block entities keyed canonically but looks them up by
     * the real position, so alias sections never listed them.
     */
    @WrapMethod(method = "getBlockEntity(Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/block/entity/BlockEntity;")
    private BlockEntity citadel$getBlockEntityAtCanonicalPos(BlockPos pos, Operation<BlockEntity> original) {
        return original.call(ClientWrap.current().block(pos));
    }
}
