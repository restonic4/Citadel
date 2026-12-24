package com.restonic4.citadel.mixin.worldwrap.wrapping;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.restonic4.citadel.core.worldwrap.wrapping.ClientWrap;
import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.waypoints.TrackedWaypoint;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** The up/down arrow of a locator bar waypoint projects the copy of the point nearest the camera. */
@Mixin(targets = "net.minecraft.world.waypoints.TrackedWaypoint$Vec3iWaypoint")
public class ClientWaypointPitchMixin {
    @WrapOperation(
            method = "pitchDirectionToCamera",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/waypoints/TrackedWaypoint$Projector;projectPointToScreen(Lnet/minecraft/world/phys/Vec3;)Lnet/minecraft/world/phys/Vec3;"),
            require = 1
    )
    private Vec3 citadel$projectNearestCopy(TrackedWaypoint.Projector projector, Vec3 point, Operation<Vec3> original) {
        Vec3 camera = Minecraft.getInstance().gameRenderer.mainCamera().position();
        return original.call(projector, ClientWrap.current().nearestAlias(point, camera));
    }
}
