package com.restonic4.citadel.mixin.worldwrap;

import com.restonic4.citadel.core.worldwrap.WorldWrap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.chunk.BulkSectionAccess;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** Bulk section lookups resolve the canonical section. */
@Mixin(BulkSectionAccess.class)
public class BulkSectionAccessMixin {
    @Shadow @Final private LevelAccessor level;

    /**
     * {@code getSection} derives the section key from the raw position. Folding it makes an alias position use the one section that exists.
     */
    @Redirect(method = "getSection", at = @At(value = "INVOKE", target = "Lnet/minecraft/core/SectionPos;asLong(Lnet/minecraft/core/BlockPos;)J"))
    private long citadel$wrap(BlockPos pos) {
        return SectionPos.asLong(WorldWrap.of(this.level).block(pos));
    }
}
