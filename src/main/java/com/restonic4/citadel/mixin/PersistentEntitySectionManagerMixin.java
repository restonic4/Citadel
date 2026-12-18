package com.restonic4.citadel.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.entity.PersistentEntitySectionManager;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(PersistentEntitySectionManager.class)
public class PersistentEntitySectionManagerMixin {
    @WrapMethod(method = "isTicking")
    private boolean a(ChunkPos pos, Operation<Boolean> original) {
        return original.call(new ChunkPos(0, 0));
    }

    @WrapMethod(method = "canPositionTick(Lnet/minecraft/core/BlockPos;)Z")
    private boolean b(BlockPos pos, Operation<Boolean> original) {
        return original.call(new BlockPos(0, pos.getY(), 0));
    }

    @WrapMethod(method = "canPositionTick(Lnet/minecraft/world/level/ChunkPos;)Z")
    private boolean c(ChunkPos pos, Operation<Boolean> original) {
        return original.call(new ChunkPos(0, 0));
    }
}
