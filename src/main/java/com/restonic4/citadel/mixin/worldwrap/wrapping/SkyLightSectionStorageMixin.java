package com.restonic4.citadel.mixin.worldwrap.wrapping;

import com.restonic4.citadel.core.worldwrap.wrapping.WorldWrap;
import net.minecraft.world.level.lighting.SkyLightSectionStorage;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** Skylight storage uses canonical keys (see LayerLightSectionStorageMixin). */
@Mixin(SkyLightSectionStorage.class)
public abstract class SkyLightSectionStorageMixin {
    /** Folds the packed block position of the skylight value accessors. */
    @ModifyVariable(
            method = {
                    "getLightValue(J)I",
                    "getLightValue(JZ)I"
            },
            at = @At("HEAD"), argsOnly = true,
            require = 2,
            name = "blockNode"
    )
    private long citadel$foldBlockKey(long blockNode) {
        return WorldWrap.of(this).block(blockNode);
    }

    /** Folds the section or column key of the sky specific section accessors. */
    @ModifyVariable(
            method = {
                    "createDataLayer(J)Lnet/minecraft/world/level/chunk/DataLayer;",
                    "isAboveData(J)Z",
                    "getTopSectionY(J)I",
                    "onNodeAdded(J)V",
                    "onNodeRemoved(J)V"
            },
            at = @At("HEAD"), argsOnly = true, ordinal = 0,
            require = 5
    )
    private long citadel$foldSectionKey(long sectionKey) {
        return WorldWrap.of(this).section(sectionKey);
    }
}
