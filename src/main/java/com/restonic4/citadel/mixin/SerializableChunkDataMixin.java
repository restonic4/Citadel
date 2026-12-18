package com.restonic4.citadel.mixin;

import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.storage.SerializableChunkData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(SerializableChunkData.class)
public class SerializableChunkDataMixin {
    /*@ModifyVariable(method = "read", at = @At("HEAD"), argsOnly = true, name = "pos")
    private ChunkPos caca(ChunkPos pos) {
        return new ChunkPos(0, 0);
    }*/
}
