package com.restonic4.citadel.mixin.worldwrap.worldgen;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.restonic4.citadel.core.worldwrap.worldgen.FoldedRandomFactory;
import com.restonic4.citadel.core.worldwrap.wrapping.WorldWrap;
import com.restonic4.citadel.core.worldwrap.wrapping.WrapAware;
import net.minecraft.world.level.levelgen.PositionalRandomFactory;
import net.minecraft.world.level.levelgen.RandomState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Holds the wrap of the level it generates for (bound by its chunk map). The noise leaves read it when they are
 * compiled, and the positional randoms handed out here give the same numbers to every alias of a block.
 */
@Mixin(RandomState.class)
public class RandomStateMixin implements WrapAware {
    @Unique private WorldWrap citadel$wrap = WorldWrap.OFF;

    @Override
    public WorldWrap citadel$wrap() {
        return this.citadel$wrap;
    }

    @Override
    public void citadel$bindWrap(WorldWrap wrap) {
        this.citadel$wrap = wrap;
    }

    @ModifyReturnValue(method = "getOrCreateRandomFactory", at = @At("RETURN"), require = 1)
    private PositionalRandomFactory citadel$foldPositionalRandom(PositionalRandomFactory factory) {
        return this.citadel$wrap.enabled() ? new FoldedRandomFactory(factory, this.citadel$wrap) : factory;
    }
}
