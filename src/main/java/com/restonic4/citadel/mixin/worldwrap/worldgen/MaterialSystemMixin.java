package com.restonic4.citadel.mixin.worldwrap.worldgen;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.restonic4.citadel.core.worldwrap.worldgen.FoldedRandomFactory;
import com.restonic4.citadel.core.worldwrap.worldgen.SeamWeights;
import com.restonic4.citadel.core.worldwrap.worldgen.SurfaceNoiseBlend;
import com.restonic4.citadel.core.worldwrap.worldgen.WorldgenRules;
import com.restonic4.citadel.core.worldwrap.wrapping.WorldWrap;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.levelgen.PositionalRandomFactory;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.material.MaterialSystem;
import net.minecraft.world.level.levelgen.synth.Noise;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/** The thickness of the surface layers and the badlands bands read their noises by block position. Blended across the seam. */
@Mixin(MaterialSystem.class)
public class MaterialSystemMixin {
    @Shadow @Final private PositionalRandomFactory noiseRandom;
    @Shadow @Final private Noise clayBandsOffsetNoise;
    @Shadow @Final private Noise surfaceNoise;
    @Shadow @Final private Noise surfaceSecondaryNoise;

    @Unique private RandomState citadel$state;
    @Unique private final Map<String, SeamWeights> citadel$weights = new ConcurrentHashMap<>();

    @Inject(method = "<init>", at = @At("RETURN"), require = 1)
    private void citadel$rememberState(RandomState randomState, int seaLevel, net.minecraft.world.level.levelgen.densityfunction.DensityFunction preliminarySurfaceFunction, PositionalRandomFactory noiseRandom, CallbackInfo ci) {
        this.citadel$state = randomState;
    }

    @WrapOperation(
            method = {"getSurfaceDepth", "getSurfaceSecondary"},
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/levelgen/synth/Noise;get(DDD)F"),
            require = 1
    )
    private float citadel$blendSurface(
            Noise noise,
            double a,
            double b,
            double c,
            Operation<Float> original,
            @Local(argsOnly = true, name = "blockX") int blockX,
            @Local(argsOnly = true, name = "blockZ") int blockZ
    ) {
        return this.citadel$blend(noise, a, b, c, original, blockX, blockZ);
    }

    @WrapOperation(
            method = "getBand",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/levelgen/synth/Noise;get(DDD)F"),
            require = 1
    )
    private float citadel$blendBand(
            Noise noise,
            double a,
            double b,
            double c,
            Operation<Float> original,
            @Local(argsOnly = true, name = "worldX") int worldX,
            @Local(argsOnly = true, name = "worldZ") int worldZ
    ) {
        return this.citadel$blend(noise, a, b, c, original, worldX, worldZ);
    }

    /** The random of a block is the one of its canonical block. */
    @WrapOperation(
            method = "getSurfaceDepth",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/levelgen/PositionalRandomFactory;at(III)Lnet/minecraft/util/RandomSource;"),
            require = 1
    )
    private RandomSource citadel$foldRandom(PositionalRandomFactory factory, int x, int y, int z, Operation<RandomSource> original) {
        WorldWrap wrap = WorldWrap.of(this.citadel$state);
        return wrap.enabled() ? original.call(new FoldedRandomFactory(factory, wrap), x, y, z) : original.call(factory, x, y, z);
    }

    @Unique
    private float citadel$blend(Noise noise, double a, double b, double c, Operation<Float> original, int blockX, int blockZ) {
        WorldWrap wrap = WorldWrap.of(this.citadel$state);
        if (!WorldgenRules.blends(wrap)) return original.call(noise, a, b, c);

        String name = noise == this.surfaceNoise ? "surface" : noise == this.surfaceSecondaryNoise ? "surface_secondary" : noise == this.clayBandsOffsetNoise ? "clay_bands" : "other";
        SeamWeights weights = this.citadel$weights.computeIfAbsent(name, key -> new SeamWeights(wrap, this.noiseRandom.fromHashOf("citadel_seam_" + key)));
        return SurfaceNoiseBlend.readNoise(weights, blockX, blockZ, a, b, c, (x, y, z) -> original.call(noise, x, y, z));
    }
}
