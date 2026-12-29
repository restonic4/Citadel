package com.restonic4.citadel.mixin.worldwrap.worldgen;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.restonic4.citadel.core.worldwrap.worldgen.SpawnSearchCenter;
import net.minecraft.world.level.levelgen.NoiseSpawnFinder;
import net.minecraft.world.level.levelgen.SpawnTargetPoint;
import net.minecraft.world.level.levelgen.densityfunction.DensitySamplerSet;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Vanilla searches for the spawn climate around (0, 0), which is the seam of a wrapped world. Samples are shifted to its center while {@code SpawnSearchCenter} is active. */
@Mixin(NoiseSpawnFinder.class)
public class NoiseSpawnFinderMixin {
    @WrapOperation(
            method = "getSpawnPositionAndFitness",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/levelgen/SpawnTargetPoint;sampleFitness(Lnet/minecraft/world/level/levelgen/densityfunction/DensitySamplerSet;III)J"),
            require = 1
    )
    private static long citadel$sampleAroundWorldCenter(SpawnTargetPoint target, DensitySamplerSet samplers, int blockX, int blockY, int blockZ, Operation<Long> original) {
        return original.call(target, samplers, SpawnSearchCenter.sampled(blockX), blockY, SpawnSearchCenter.sampled(blockZ));
    }
}
