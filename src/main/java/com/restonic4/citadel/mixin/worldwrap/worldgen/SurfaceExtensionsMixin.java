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
import net.minecraft.world.level.levelgen.SurfaceExtensions;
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

/** Icebergs and badlands pillars read their noises by block position. Blended across the seam, or they are cut by it. */
@Mixin(SurfaceExtensions.class)
public class SurfaceExtensionsMixin {
    @Shadow @Final private PositionalRandomFactory noiseRandom;
    @Shadow @Final private Noise badlandsPillarNoise;
    @Shadow @Final private Noise badlandsPillarRoofNoise;
    @Shadow @Final private Noise badlandsSurfaceNoise;
    @Shadow @Final private Noise icebergPillarNoise;
    @Shadow @Final private Noise icebergPillarRoofNoise;
    @Shadow @Final private Noise icebergSurfaceNoise;

    @Unique private RandomState citadel$state;
    @Unique private final Map<String, SeamWeights> citadel$weights = new ConcurrentHashMap<>();

    @Inject(method = "<init>", at = @At("RETURN"), require = 1)
    private void citadel$rememberState(RandomState randomState, int seaLevel, PositionalRandomFactory noiseRandom, CallbackInfo ci) {
        this.citadel$state = randomState;
    }

    @WrapOperation(
            method = {"extendErodedBadlands", "extendFrozenOcean"},
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/levelgen/synth/Noise;get(DDD)F"),
            require = 1
    )
    private float citadel$blendNoise(
            Noise noise,
            double a,
            double b,
            double c,
            Operation<Float> original,
            @Local(argsOnly = true, name = "blockX") int blockX,
            @Local(argsOnly = true, name = "blockZ") int blockZ
    ) {
        WorldWrap wrap = WorldWrap.of(this.citadel$state);
        if (!WorldgenRules.blends(wrap)) return original.call(noise, a, b, c);

        SeamWeights weights = this.citadel$weights.computeIfAbsent(this.citadel$key(noise), key -> new SeamWeights(wrap, this.noiseRandom.fromHashOf("citadel_seam_" + key)));
        return SurfaceNoiseBlend.readNoise(weights, blockX, blockZ, a, b, c, (x, y, z) -> original.call(noise, x, y, z));
    }

    /** The random of a block is the one of its canonical block. */
    @WrapOperation(
            method = "extendFrozenOcean",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/levelgen/PositionalRandomFactory;at(III)Lnet/minecraft/util/RandomSource;"),
            require = 0
    )
    private RandomSource citadel$foldRandom(PositionalRandomFactory factory, int x, int y, int z, Operation<RandomSource> original) {
        WorldWrap wrap = WorldWrap.of(this.citadel$state);
        return wrap.enabled() ? original.call(new FoldedRandomFactory(factory, wrap), x, y, z) : original.call(factory, x, y, z);
    }

    /** Todo: Improve this, this might break other mods. */
    @Unique
    private String citadel$key(Noise noise) {
        if (noise == this.badlandsPillarNoise) return "badlands_pillar";
        if (noise == this.badlandsPillarRoofNoise) return "badlands_pillar_roof";
        if (noise == this.badlandsSurfaceNoise) return "badlands_surface";
        if (noise == this.icebergPillarNoise) return "iceberg_pillar";
        if (noise == this.icebergPillarRoofNoise) return "iceberg_pillar_roof";
        if (noise == this.icebergSurfaceNoise) return "iceberg_surface";
        return "other";
    }
}
