package com.restonic4.citadel.mixin.worldwrap.wrapping;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.restonic4.citadel.core.worldwrap.wrapping.Waypoints;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.ChunkPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Whether a waypoint source is in the receiver's view compares its canonical chunk with a view
 * centered on the receiver's own chunk, so a source just across an edge counted as far away.
 */
@Mixin(targets = {
    "net.minecraft.world.waypoints.WaypointTransmitter$EntityChunkConnection",
    "net.minecraft.world.waypoints.WaypointTransmitter$EntityAzimuthConnection"
})
public class WaypointChunkVisibilityMixin {
    @WrapOperation(
            method = "isBroken()Z",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/waypoints/WaypointTransmitter;isChunkVisible(Lnet/minecraft/world/level/ChunkPos;Lnet/minecraft/server/level/ServerPlayer;)Z"),
            require = 1
    )
    private boolean citadel$chunkVisibleThroughTheEdge(ChunkPos chunkPos, ServerPlayer receiver, Operation<Boolean> original) {
        return original.call(Waypoints.nearestToView(receiver, chunkPos), receiver);
    }
}
