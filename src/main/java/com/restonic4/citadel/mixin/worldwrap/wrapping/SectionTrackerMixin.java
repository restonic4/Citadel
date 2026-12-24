package com.restonic4.citadel.mixin.worldwrap.wrapping;

import com.restonic4.citadel.core.worldwrap.wrapping.WorldWrap;
import com.restonic4.citadel.core.worldwrap.wrapping.WrapAware;
import net.minecraft.server.level.SectionTracker;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Section level propagation looks neighbors up by canonical section. */
@Mixin(SectionTracker.class)
public abstract class SectionTrackerMixin implements WrapAware {
    /** The only tracker is the one of the POI manager, whose own mixin says which wrap. */
    @Override
    public WorldWrap citadel$wrap() {
        return WorldWrap.OFF;
    }

    /** The neighbors of a seam section are aliases, keeps the canonical neighbor so its level is found. */
    @WrapOperation(
            method = {"checkNeighborsAfterUpdate", "getComputedLevel"},
            at = @At(value = "INVOKE", target = "Lnet/minecraft/core/SectionPos;offset(JIII)J"),
            require = 2
    )
    private long citadel$canonicalNeighbour(long sectionNode, int stepX, int stepY, int stepZ, Operation<Long> original) {
        return WorldWrap.of(this).section(original.call(sectionNode, stepX, stepY, stepZ));
    }
}
