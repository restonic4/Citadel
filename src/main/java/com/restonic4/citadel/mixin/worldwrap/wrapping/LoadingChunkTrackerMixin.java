package com.restonic4.citadel.mixin.worldwrap.wrapping;

import com.restonic4.citadel.core.worldwrap.wrapping.WorldWrap;
import com.restonic4.citadel.core.worldwrap.wrapping.WrapAware;
import net.minecraft.server.level.DistanceManager;
import net.minecraft.server.level.LoadingChunkTracker;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

/** The loading tracker follows the wrap of the distance manager that owns it. */
@Mixin(LoadingChunkTracker.class)
public class LoadingChunkTrackerMixin implements WrapAware {
    @Shadow @Final private DistanceManager distanceManager;

    @Override
    public WorldWrap citadel$wrap() {
        return WorldWrap.of(this.distanceManager);
    }
}
