package com.restonic4.citadel.mixin.worldwrap.wrapping;

import com.restonic4.citadel.core.worldwrap.wrapping.WorldWrap;
import net.minecraft.world.level.lighting.BlockLightSectionStorage;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** Block light reads use canonical keys (light data only exists for canonical sections). */
@Mixin(BlockLightSectionStorage.class)
public abstract class BlockLightSectionStorageMixin {
    /**
     * Folds the packed block position before the lookup, so an alias position reads the canonical section's light.
     */
    @ModifyVariable(method = "getLightValue(J)I", at = @At("HEAD"), argsOnly = true, name = "blockNode")
    private long citadel$foldBlockKey(long blockNode) {
        return WorldWrap.of(this).block(blockNode);
    }
}
