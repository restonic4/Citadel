package com.restonic4.citadel.mixin.worldwrap.worldgen;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.restonic4.citadel.core.worldwrap.worldgen.SpawnSearchCenter;
import com.restonic4.citadel.core.worldwrap.wrapping.WorldWrap;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.RandomState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** The world spawn of a wrapped dimension is searched for from the center of the world instead of its seam, with vanilla's own search. */
@Mixin(MinecraftServer.class)
public class MinecraftServerMixin {
    /**
     * {@code setInitialSpawn} starts from the generator's origin, (0, 0) unless the generator searches for a
     * spawn climate, and then looks around it for a place to stand. The origin is searched for around the world
     * center and the result is placed there.
     */
    @WrapOperation(
            method = "setInitialSpawn",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/chunk/ChunkGenerator;getOrigin(Lnet/minecraft/world/level/levelgen/RandomState;)Lnet/minecraft/world/level/ChunkPos;"),
            require = 1
    )
    private static ChunkPos citadel$originAtWorldCenter(ChunkGenerator generator, RandomState randomState, Operation<ChunkPos> original, @Local(argsOnly = true, name = "level") ServerLevel level) {
        WorldWrap wrap = WorldWrap.of(level);
        if (!wrap.enabled()) return original.call(generator, randomState);

        ChunkPos fromCenter = SpawnSearchCenter.around(wrap, () -> original.call(generator, randomState));
        return wrap.chunk(new ChunkPos(wrap.centerChunk() + fromCenter.x(), wrap.centerChunk() + fromCenter.z()));
    }
}
