package com.restonic4.citadel.mixin.worldwrap.worldgen;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.restonic4.citadel.core.worldwrap.wrapping.WorldWrap;
import com.restonic4.citadel.core.worldwrap.wrapping.WrapAware;
import net.minecraft.core.HolderGetter;
import net.minecraft.server.level.ChunkMap;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.synth.NormalNoise;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

/** The chunk map creates the random state of the level's generator. */
@Mixin(ChunkMap.class)
public class ChunkMapMixin {
    @Shadow @Final private ServerLevel level;

    /** The random state is what blends the terrain across the seam, so it needs this level's wrap. */
    @WrapOperation(
            method = "<init>",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/levelgen/RandomState;createForGenerator(Lnet/minecraft/core/HolderGetter;JLnet/minecraft/world/level/chunk/ChunkGenerator;Lnet/minecraft/world/level/LevelHeightAccessor;)Lnet/minecraft/world/level/levelgen/RandomState;"),
            require = 1
    )
    private RandomState citadel$bindRandomState(HolderGetter<NormalNoise> noises, long seed, ChunkGenerator generator, LevelHeightAccessor heightAccessor, Operation<RandomState> original) {
        RandomState state = original.call(noises, seed, generator, heightAccessor);
        ((WrapAware) (Object) state).citadel$bindWrap(WorldWrap.of(this.level));
        return state;
    }
}
