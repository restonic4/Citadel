package com.restonic4.citadel.mixin.worldwrap;

import com.restonic4.citadel.core.worldwrap.WorldWrap;
import com.restonic4.citadel.core.worldwrap.WrapAware;
import net.minecraft.core.SectionPos;
import net.minecraft.server.level.SectionTracker;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** Section level propagation looks neighbors up by canonical section. */
@Mixin(SectionTracker.class)
public abstract class SectionTrackerMixin implements WrapAware {
    /** The only tracker is the one of the POI manager, whose own mixin says which wrap. */
    @Override
    public WorldWrap citadel$wrap() {
        return WorldWrap.OFF;
    }

    /** The neighbors of a seam section are aliases, keeps the canonical neighbor so its level is found. */
    @Redirect(
            method = {"checkNeighborsAfterUpdate", "getComputedLevel"},
            at = @At(value = "INVOKE", target = "Lnet/minecraft/core/SectionPos;offset(JIII)J"),
            require = 2
    )
    private long citadel$canonicalNeighbour(long sectionNode, int stepX, int stepY, int stepZ) {
        return WorldWrap.of(this).section(SectionPos.offset(sectionNode, stepX, stepY, stepZ));
    }
}
