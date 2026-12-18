package com.restonic4.citadel.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.server.level.ChunkHolder;
import net.minecraft.server.level.ChunkMap;
import net.minecraft.server.level.GenerationChunkHolder;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.ChunkAccess;
import org.spongepowered.asm.mixin.Mixin;

import java.util.concurrent.CompletableFuture;

@Mixin(ChunkMap.class)
public class ChunkMapMixin {
    @WrapMethod(method = "scheduleChunkLoad(Lnet/minecraft/world/level/ChunkPos;)Ljava/util/concurrent/CompletableFuture;")
    private CompletableFuture<ChunkAccess> citadel$ola(ChunkPos pos, Operation<CompletableFuture<ChunkAccess>> original) {
        return original.call(new ChunkPos(0, 0));
    }

    @WrapMethod(method = "acquireGeneration(J)Lnet/minecraft/server/level/GenerationChunkHolder;")
    private GenerationChunkHolder citadel$ola2(long chunkNode, Operation<GenerationChunkHolder> original) {
        return original.call(new ChunkPos(0, 0).pack());
    }

    @WrapMethod(method = "getVisibleChunkIfPresent(J)Lnet/minecraft/server/level/ChunkHolder;")
    private ChunkHolder citadel$ola3(long key, Operation<ChunkHolder> original) {
        return original.call(new ChunkPos(0, 0).pack());
    }

    @WrapMethod(method = "getUpdatingChunkIfPresent(J)Lnet/minecraft/server/level/ChunkHolder;")
    private ChunkHolder a(long key, Operation<ChunkHolder> original) {
        return original.call(new ChunkPos(0, 0).pack());
    }
}
