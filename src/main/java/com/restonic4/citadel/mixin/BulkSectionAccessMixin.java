package com.restonic4.citadel.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.world.level.chunk.BulkSectionAccess;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(BulkSectionAccess.class)
public class BulkSectionAccessMixin {
    @Redirect(method = "getSection", at = @At(value = "INVOKE", target = "Lnet/minecraft/core/SectionPos;asLong(Lnet/minecraft/core/BlockPos;)J"))
    private long a(BlockPos pos) {
        BlockPos newPos = new BlockPos(0, pos.getY(), 0);
        return SectionPos.asLong(newPos);
    }
}
