package com.restonic4.citadel.mixin.worldwrap.wrapping;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.restonic4.citadel.core.worldwrap.wrapping.ClientWrap;
import com.restonic4.citadel.core.worldwrap.wrapping.WorldWrap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Client packet handlers that compare or place positions use the shortest distance through the world edge.
 */
@Mixin(ClientPacketListener.class)
public class ClientPacketListenerMixin {
    @Shadow private ClientLevel level;

    /**
     * {@code handleEntityPositionSync} teleports (snaps position and rotation) an entity that moved
     * over 64 blocks. A server fold moves it a whole world in raw terms, so use the torus distance
     * and let it interpolate.
     */
    @WrapOperation(
            method = "handleEntityPositionSync",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/phys/Vec3;distanceToSqr(Lnet/minecraft/world/phys/Vec3;)D"),
            require = 1
    )
    private double citadel$syncDistanceOnTorus(Vec3 packetPosition, Vec3 vec, Operation<Double> original) {
        return original.call(packetPosition, WorldWrap.of(this.level).nearestAlias(vec, packetPosition));
    }

    /**
     * Same as {@code citadel$syncDistanceOnTorus}, for the teleport packet path in {@code setValuesFromPositionPacket}.
     */
    @WrapOperation(
            method = "setValuesFromPositionPacket",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/phys/Vec3;distanceToSqr(Lnet/minecraft/world/phys/Vec3;)D"),
            require = 1
    )
    private static double citadel$teleportDistanceOnTorus(Vec3 oldPosition, Vec3 vec, Operation<Double> original) {
        return original.call(oldPosition, ClientWrap.current().nearestAlias(vec, oldPosition));
    }

    /**
     * Moves the picked up item's render state to the copy nearest the camera, so the pickup
     * animation flies to the player instead of across the world.
     */
    @WrapOperation(
            method = "handleTakeItemEntity",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/entity/EntityRenderDispatcher;extractEntity(Lnet/minecraft/world/entity/Entity;F)Lnet/minecraft/client/renderer/entity/state/EntityRenderState;"),
            require = 1
    )
    private EntityRenderState citadel$pickupInCameraFrame(EntityRenderDispatcher dispatcher, Entity entity, float partialTicks, Operation<EntityRenderState> original) {
        EntityRenderState state = original.call(dispatcher, entity, partialTicks);
        Vec3 camera = Minecraft.getInstance().gameRenderer.mainCamera().position();
        WorldWrap wrap = WorldWrap.of(this.level);
        state.x = wrap.nearestAliasCoordinate(state.x, camera.x);
        state.z = wrap.nearestAliasCoordinate(state.z, camera.z);
        return state;
    }
}
