package com.restonic4.citadel.mixin.worldwrap.wrapping;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.restonic4.citadel.core.worldwrap.wrapping.Waypoints;
import com.restonic4.citadel.core.worldwrap.wrapping.WorldWrap;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Combat and perception that compare positions use the nearest copy. */
@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {
    /**
     * {@code hasLineOfSight} builds its ray from raw coordinates and gives up beyond 128 blocks, so
     * a target across an edge was never seen. Uses the target x nearest to this entity.
     */
    @WrapOperation(
            method = "hasLineOfSight(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/level/ClipContext$Block;Lnet/minecraft/world/level/ClipContext$Fluid;D)Z",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;getX()D"),
            require = 1
    )
    private double citadel$lineOfSightX(Entity target, Operation<Double> original) {
        return WorldWrap.of((Entity) (Object) this).nearestAliasCoordinate(original.call(target), ((Entity) (Object) this).getX());
    }

    /** Same as {@code citadel$lineOfSightX}, for z. */
    @WrapOperation(
            method = "hasLineOfSight(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/level/ClipContext$Block;Lnet/minecraft/world/level/ClipContext$Fluid;D)Z",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;getZ()D"),
            require = 1
    )
    private double citadel$lineOfSightZ(Entity target, Operation<Double> original) {
        return WorldWrap.of((Entity) (Object) this).nearestAliasCoordinate(original.call(target), ((Entity) (Object) this).getZ());
    }

    /**
     * Whether a waypoint source is in the receiver's view compares its canonical chunk with the
     * view around the receiver, so a source just across an edge counted as far away.
     */
    @WrapOperation(
            method = "makeWaypointConnectionWith(Lnet/minecraft/server/level/ServerPlayer;)Ljava/util/Optional;",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/waypoints/WaypointTransmitter;isChunkVisible(Lnet/minecraft/world/level/ChunkPos;Lnet/minecraft/server/level/ServerPlayer;)Z"),
            require = 1
    )
    private boolean citadel$waypointChunkVisibleThroughTheEdge(ChunkPos chunkPos, ServerPlayer receiver, Operation<Boolean> original) {
        return original.call(Waypoints.nearestToView(receiver, chunkPos), receiver);
    }

    /**
     * Knockback direction comes from the attacker's position minus ours. Uses the copy of the
     * attacker nearest to us, so a hit across an edge pushes away from the attacker (also used for the shield angle).
     */
    @WrapOperation(
            method = {
                    "dealDefaultKnockback(Lnet/minecraft/world/damagesource/DamageSource;FZ)V",
                    "applyItemBlocking(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/damagesource/DamageSource;F)Ljava/util/Optional;"
            },
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/damagesource/DamageSource;getSourcePosition()Lnet/minecraft/world/phys/Vec3;"),
            require = 1
    )
    private Vec3 citadel$knockbackSourceOnTorus(DamageSource source, Operation<Vec3> original) {
        Vec3 position = original.call(source);
        return position == null ? null : WorldWrap.of((Entity) (Object) this).nearestAlias(position, ((Entity) (Object) this).position());
    }
}
