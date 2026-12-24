package com.restonic4.citadel.mixin.worldwrap.wrapping;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.restonic4.citadel.core.worldwrap.wrapping.ClientWrap;
import com.restonic4.citadel.core.worldwrap.wrapping.WorldWrap;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.debug.EntityHitboxDebugRenderer;
import net.minecraft.client.renderer.extract.LevelExtractor;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

/**
 * The hitbox renderer asks the level extractor whether an entity is visible at its own
 * position, which is in the server's frame, so it skipped every entity whose frame differs from the
 * camera's. Here an entity also counts as visible if its copy nearest the camera is close.
 */
@Mixin(EntityHitboxDebugRenderer.class)
public class EntityHitboxDebugRendererMixin {
    @Unique private static final double REACH = 256.0;

    @WrapOperation(
            method = "emitGizmos",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/extract/LevelExtractor;isEntityVisible(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/client/renderer/culling/Frustum;DDDFJ)Z"),
            require = 1
    )
    private boolean citadel$visibleAtNearestCopy(
            LevelExtractor extractor,
            Entity entity,
            Frustum frustum,
            double camX,
            double camY,
            double camZ,
            float partialTicks,
            long chunkFadeDuration,
            Operation<Boolean> original
    ) {
        if (original.call(extractor, entity, frustum, camX, camY, camZ, partialTicks, chunkFadeDuration)) return true;

        WorldWrap wrap = ClientWrap.current();
        if (!wrap.enabled()) return false;

        double dx = wrap.nearestAliasCoordinate(entity.getX(), camX) - camX;
        double dz = wrap.nearestAliasCoordinate(entity.getZ(), camZ) - camZ;
        double dy = entity.getY() - camY;
        return dx * dx + dy * dy + dz * dz <= REACH * REACH;
    }
}
