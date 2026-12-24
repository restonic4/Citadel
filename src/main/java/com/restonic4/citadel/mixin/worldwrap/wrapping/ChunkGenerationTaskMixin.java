package com.restonic4.citadel.mixin.worldwrap.wrapping;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.restonic4.citadel.core.worldwrap.wrapping.WorldWrap;
import com.restonic4.citadel.core.worldwrap.wrapping.WrapAware;
import net.minecraft.server.level.ChunkGenerationTask;
import net.minecraft.server.level.GeneratingChunkMap;
import net.minecraft.server.level.GenerationChunkHolder;
import net.minecraft.util.StaticCache2D;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** The generation neighborhood cache is built here, and has to know the wrap of the level being generated. */
@Mixin(ChunkGenerationTask.class)
public class ChunkGenerationTaskMixin {
    /** The chunk map is the only thing in reach that knows its level. */
    @WrapOperation(
            method = "create",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/util/StaticCache2D;create(IIILnet/minecraft/util/StaticCache2D$Initializer;)Lnet/minecraft/util/StaticCache2D;"),
            require = 1
    )
    private static StaticCache2D<GenerationChunkHolder> citadel$bindCache(
            int centerX,
            int centerZ,
            int range,
            StaticCache2D.Initializer<GenerationChunkHolder> initializer,
            Operation<StaticCache2D<GenerationChunkHolder>> original,
            @Local(argsOnly = true, name = "chunkMap") GeneratingChunkMap chunkMap
    ) {
        StaticCache2D<GenerationChunkHolder> cache = original.call(centerX, centerZ, range, initializer);
        ((WrapAware) cache).citadel$bindWrap(chunkMap instanceof WrapAware aware ? aware.citadel$wrap() : WorldWrap.OFF);
        return cache;
    }
}
