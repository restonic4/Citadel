package com.restonic4.citadel.mixin.worldwrap.worldgen;

import com.restonic4.citadel.core.worldwrap.wrapping.WorldWrap;
import com.restonic4.citadel.core.worldwrap.wrapping.WrapAware;
import net.minecraft.world.level.levelgen.RandomState;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

/** The compile context handed to every density function belongs to one random state, so it knows the wrap. */
@Mixin(targets = "net.minecraft.world.level.levelgen.RandomState$1")
public class RandomStateCompileContextMixin implements WrapAware {
    @Shadow @Final RandomState this$0;

    @Override
    public WorldWrap citadel$wrap() {
        return WorldWrap.of(this.this$0);
    }
}
