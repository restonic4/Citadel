package com.restonic4.citadel.mixin.worldwrap.wrapping;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.restonic4.citadel.core.worldwrap.wrapping.WorldWrap;
import com.restonic4.citadel.core.worldwrap.wrapping.WrapAware;
import net.minecraft.server.level.GenerationChunkHolder;
import net.minecraft.util.StaticCache2D;
import net.minecraft.world.level.chunk.status.ChunkStatusTasks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** The biome resolver cache covers the same cells as the generation cache it is made from. */
@Mixin(ChunkStatusTasks.class)
public class ChunkStatusTasksMixin {
    @WrapOperation(
            method = "makeNoiseBiomeResolver",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/util/StaticCache2D;create(IIILnet/minecraft/util/StaticCache2D$Initializer;)Lnet/minecraft/util/StaticCache2D;"),
            require = 1
    )
    private static <T> StaticCache2D<T> citadel$bindResolverCache(
            int centerX,
            int centerZ,
            int range,
            StaticCache2D.Initializer<T> initializer,
            Operation<StaticCache2D<T>> original,
            @Local(argsOnly = true, name = "chunks") StaticCache2D<GenerationChunkHolder> chunks
    ) {
        StaticCache2D<T> cache = original.call(centerX, centerZ, range, initializer);
        ((WrapAware) cache).citadel$bindWrap(WorldWrap.of(chunks));
        return cache;
    }
}
