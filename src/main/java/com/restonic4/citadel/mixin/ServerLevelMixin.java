package com.restonic4.citadel.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(ServerLevel.class)
public class ServerLevelMixin {
    @WrapMethod(method = "areEntitiesLoaded")
    private boolean a(long chunkKey, Operation<Boolean> original) {
        return original.call(new ChunkPos(0, 0).pack());
    }
}
