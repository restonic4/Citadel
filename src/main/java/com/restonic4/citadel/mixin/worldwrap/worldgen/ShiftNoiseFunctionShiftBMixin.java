package com.restonic4.citadel.mixin.worldwrap.worldgen;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.restonic4.citadel.core.worldwrap.worldgen.SeamBlendSampler;
import net.minecraft.core.Holder;
import net.minecraft.world.level.levelgen.densityfunction.DensityFunction;
import net.minecraft.world.level.levelgen.densityfunction.DensitySampler;
import net.minecraft.world.level.levelgen.densityfunction.generator.ShiftNoiseFunction;
import net.minecraft.world.level.levelgen.synth.NormalNoise;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

/** The domain warp noise "ShiftB" is blended across the world seam like the noises it shifts. */
@Mixin(ShiftNoiseFunction.ShiftB.class)
public class ShiftNoiseFunctionShiftBMixin {
    @Shadow @Final private Holder<NormalNoise> offsetNoise;

    @WrapMethod(method = "compileSampler(Lnet/minecraft/world/level/levelgen/densityfunction/DensityFunction$CompileContext;)Lnet/minecraft/world/level/levelgen/densityfunction/DensitySampler;", require = 1)
    private DensitySampler citadel$blendAcrossSeam(DensityFunction.CompileContext context, Operation<DensitySampler> original) {
        String key = "ShiftB:" + this.offsetNoise.unwrapKey().map(Object::toString).orElse("direct");
        return SeamBlendSampler.ofLeaf(original.call(context), context, key);
    }
}
