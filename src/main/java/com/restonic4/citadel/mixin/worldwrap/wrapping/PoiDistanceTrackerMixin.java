package com.restonic4.citadel.mixin.worldwrap.wrapping;

import com.restonic4.citadel.core.worldwrap.wrapping.WorldWrap;
import com.restonic4.citadel.core.worldwrap.wrapping.WrapAware;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

/** The village distance tracker follows the wrap of the POI manager that owns it. */
@Mixin(targets = "net.minecraft.world.entity.ai.village.poi.PoiManager$DistanceTracker")
public class PoiDistanceTrackerMixin implements WrapAware {
    @Shadow @Final PoiManager this$0;

    @Override
    public WorldWrap citadel$wrap() {
        return WorldWrap.of(this.this$0);
    }
}
