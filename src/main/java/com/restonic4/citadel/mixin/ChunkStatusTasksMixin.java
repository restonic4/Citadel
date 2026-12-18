package com.restonic4.citadel.mixin;

import com.restonic4.citadel.Citadel;
import net.minecraft.server.level.GenerationChunkHolder;
import net.minecraft.util.StaticCache2D;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.status.ChunkStatusTasks;
import net.minecraft.world.level.chunk.status.ChunkStep;
import net.minecraft.world.level.chunk.status.WorldGenContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.concurrent.CompletableFuture;

@Mixin(ChunkStatusTasks.class)
public class ChunkStatusTasksMixin {
    /*@Inject(method = "buildTerrain", at = @At("HEAD"), cancellable = true)
    private static void citadel$cancelTerrain(WorldGenContext context, ChunkStep step, StaticCache2D<GenerationChunkHolder> chunks, ChunkAccess chunk, CallbackInfoReturnable<CompletableFuture<ChunkAccess>> cir) {
        ChunkPos pos = chunk.getPos();
        if (Citadel.isValidGenArea(pos)) return;

        cir.setReturnValue(CompletableFuture.completedFuture(chunk));
        cir.cancel();
    }

    @Inject(method = "generateFeatures", at = @At("HEAD"), cancellable = true)
    private static void citadel$cancelFeatures(WorldGenContext context, ChunkStep step, StaticCache2D<GenerationChunkHolder> chunks, ChunkAccess chunk, CallbackInfoReturnable<CompletableFuture<ChunkAccess>> cir) {
        ChunkPos pos = chunk.getPos();
        if (Citadel.isValidGenArea(pos)) return;

        cir.setReturnValue(CompletableFuture.completedFuture(chunk));
        cir.cancel();
    }*/
}
