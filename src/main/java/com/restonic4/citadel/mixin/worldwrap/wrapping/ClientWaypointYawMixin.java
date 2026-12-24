package com.restonic4.citadel.mixin.worldwrap.wrapping;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.restonic4.citadel.core.worldwrap.wrapping.ClientWrap;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * The locator bar angle is measured from the camera, which stays in the continuous frame,
 * to the waypoint, which is in the server's frame. Uses the copy of the waypoint nearest the camera.
 */
@Mixin(targets = {
        "net.minecraft.world.waypoints.TrackedWaypoint$Vec3iWaypoint",
        "net.minecraft.world.waypoints.TrackedWaypoint$ChunkWaypoint"
})
public class ClientWaypointYawMixin {
    @WrapOperation(
            method = "yawAngleToCamera",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/phys/Vec3;subtract(Lnet/minecraft/world/phys/Vec3;)Lnet/minecraft/world/phys/Vec3;"),
            require = 1
    )
    private Vec3 citadel$directionToNearestCopy(Vec3 camera, Vec3 vec, Operation<Vec3> original) {
        return original.call(camera, ClientWrap.current().nearestAlias(vec, camera));
    }
}
