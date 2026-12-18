package com.restonic4.citadel.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.lighting.LevelLightEngine;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(LevelLightEngine.class)
public class LevelLightEngineMixin {
    @WrapMethod(method = "lightOnInColumn")
    private boolean a(long sectionZeroNode, Operation<Boolean> original) {
        return original.call(new ChunkPos(0, 0).pack());
    }
}
