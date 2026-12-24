package com.restonic4.citadel.mixin.worldwrap.wrapping;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.restonic4.citadel.core.worldwrap.wrapping.WorldWrap;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

/** Entity tracking range uses the shortest horizontal distance through the world edge. */
@Mixin(targets = "net.minecraft.server.level.ChunkMap$TrackedEntity")
public class ChunkMapTrackedEntityMixin {
    @Shadow @Final private Entity entity;

    /**
     * {@code updatePlayer} compares the player minus entity vector with the tracking range. Folds
     * that vector so an entity just across an edge is within range.
     */
    @WrapOperation(
            method = "updatePlayer(Lnet/minecraft/server/level/ServerPlayer;)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/phys/Vec3;subtract(Lnet/minecraft/world/phys/Vec3;)Lnet/minecraft/world/phys/Vec3;"),
            require = 1
    )
    private Vec3 citadel$trackingDeltaOnTorus(Vec3 playerPosition, Vec3 vec, Operation<Vec3> original) {
        Vec3 delta = original.call(playerPosition, vec);
        WorldWrap wrap = WorldWrap.of(this.entity);
        return new Vec3(wrap.nearestAliasDelta(delta.x), delta.y, wrap.nearestAliasDelta(delta.z));
    }
}
