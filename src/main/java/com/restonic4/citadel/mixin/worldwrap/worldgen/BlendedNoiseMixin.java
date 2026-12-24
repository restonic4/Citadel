package com.restonic4.citadel.mixin.worldwrap.worldgen;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.restonic4.citadel.core.worldwrap.worldgen.SeamBlendSampler;
import net.minecraft.world.level.levelgen.densityfunction.DensityFunction;
import net.minecraft.world.level.levelgen.densityfunction.DensitySampler;
import net.minecraft.world.level.levelgen.synth.BlendedNoise;
import org.spongepowered.asm.mixin.Mixin;

/** The main terrain noise is blended across the world seam. */
@Mixin(BlendedNoise.class)
public class BlendedNoiseMixin {
    @WrapMethod(method = "compileSampler(Lnet/minecraft/world/level/levelgen/densityfunction/DensityFunction$CompileContext;)Lnet/minecraft/world/level/levelgen/densityfunction/DensitySampler;", require = 1)
    private DensitySampler citadel$blendAcrossSeam(DensityFunction.CompileContext context, Operation<DensitySampler> original) {
        return SeamBlendSampler.ofLeaf(original.call(context), context, "blended_noise");
    }
}
