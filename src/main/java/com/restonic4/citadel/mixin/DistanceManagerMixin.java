package com.restonic4.citadel.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.core.SectionPos;
import net.minecraft.server.level.DistanceManager;
import net.minecraft.util.TriState;
import net.minecraft.world.level.ChunkPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(DistanceManager.class)
public class DistanceManagerMixin {
    @Redirect(method = "addPlayer", at = @At(value = "INVOKE", target = "Lnet/minecraft/core/SectionPos;chunk()Lnet/minecraft/world/level/ChunkPos;"))
    private ChunkPos a(SectionPos instance) {
        return new ChunkPos(0, 0);
    }

    @Redirect(method = "removePlayer", at = @At(value = "INVOKE", target = "Lnet/minecraft/core/SectionPos;chunk()Lnet/minecraft/world/level/ChunkPos;"))
    private ChunkPos b(SectionPos instance) {
        return new ChunkPos(0, 0);
    }

    @WrapMethod(method = "inEntityTickingRange(J)Z")
    private boolean c(long key, Operation<Boolean> original) {
        return original.call(new ChunkPos(0, 0).pack());
    }

    @WrapMethod(method = "inBlockTickingRange(J)Z")
    private boolean d(long key, Operation<Boolean> original) {
        return original.call(new ChunkPos(0, 0).pack());
    }

    @WrapMethod(method = "getChunkLevel(JZ)I")
    private int e(long key, boolean simulation, Operation<Integer> original) {
        return original.call(new ChunkPos(0, 0).pack(), simulation);
    }

    @WrapMethod(method = "hasPlayersNearby(J)Lnet/minecraft/util/TriState;")
    private TriState f(long pos, Operation<TriState> original) {
        return original.call(new ChunkPos(0, 0).pack());
    }
}
