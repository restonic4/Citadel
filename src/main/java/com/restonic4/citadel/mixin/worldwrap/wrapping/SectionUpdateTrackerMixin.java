package com.restonic4.citadel.mixin.worldwrap.wrapping;

import com.restonic4.citadel.core.worldwrap.wrapping.AliasGrid;
import net.minecraft.client.RotatingSectionStorage;
import net.minecraft.client.SectionUpdateTracker;
import net.minecraft.core.SectionPos;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

/** Exposes the render section grid to other mixins (see AliasGrid). */
@Mixin(SectionUpdateTracker.class)
public abstract class SectionUpdateTrackerMixin implements AliasGrid {
    @Shadow @Final private RotatingSectionStorage<?> storage;

    /** Center section of the render grid. */
    @Override
    public SectionPos citadel$gridCenter() {
        return this.storage.centerSectionPos();
    }

    /** Radius of the render grid, in sections. */
    @Override
    public int citadel$gridRadius() {
        return this.storage.radius();
    }
}
