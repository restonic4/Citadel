package com.restonic4.citadel.mixin.worldwrap.wrapping;

import com.restonic4.citadel.core.worldwrap.wrapping.WorldWrap;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.chunk.BulkSectionAccess;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

/** Bulk section lookups resolve the canonical section. */
@Mixin(BulkSectionAccess.class)
public class BulkSectionAccessMixin {
    @Shadow @Final private LevelAccessor level;

    /**
     * {@code getSection} derives the section key from the raw position. Folding it makes an alias position use the one section that exists.
     */
    @WrapOperation(method = "getSection", at = @At(value = "INVOKE", target = "Lnet/minecraft/core/SectionPos;asLong(Lnet/minecraft/core/BlockPos;)J"))
    private long citadel$wrap(BlockPos pos, Operation<Long> original) {
        return original.call(WorldWrap.of(this.level).block(pos));
    }
}
