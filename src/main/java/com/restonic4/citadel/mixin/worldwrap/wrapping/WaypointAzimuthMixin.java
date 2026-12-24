package com.restonic4.citadel.mixin.worldwrap.wrapping;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.restonic4.citadel.core.worldwrap.wrapping.WorldWrap;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

/** The bearing of a far waypoint source is taken to its nearest copy, not the long way round the world. */
@Mixin(targets = "net.minecraft.world.waypoints.WaypointTransmitter$EntityAzimuthConnection")
public class WaypointAzimuthMixin {
    @Shadow @Final private ServerPlayer receiver;

    /** Both the first bearing (constructor) and every update subtract the source from the receiver. */
    @WrapOperation(
            method = {"<init>", "update()V"},
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/phys/Vec3;subtract(Lnet/minecraft/world/phys/Vec3;)Lnet/minecraft/world/phys/Vec3;"),
            require = 2
    )
    private Vec3 citadel$bearingToNearestCopy(Vec3 receiverPosition, Vec3 vec, Operation<Vec3> original) {
        return original.call(receiverPosition, WorldWrap.of(this.receiver).nearestAlias(vec, receiverPosition));
    }
}
