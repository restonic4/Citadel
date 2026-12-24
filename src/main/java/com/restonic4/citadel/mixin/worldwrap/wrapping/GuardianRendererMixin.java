package com.restonic4.citadel.mixin.worldwrap.wrapping;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.restonic4.citadel.core.worldwrap.wrapping.ClientWrap;
import net.minecraft.client.renderer.entity.GuardianRenderer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Guardian;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * The beam is drawn along the difference between two absolute positions and the pupil follows another one. With the target a world away the beam was a
 * world long and pointed the wrong way. All of them are taken at the copy nearest the guardian.
 */
@Mixin(GuardianRenderer.class)
public class GuardianRendererMixin {
    /** The end of the beam. */
    @WrapOperation(
            method = "extractRenderState(Lnet/minecraft/world/entity/monster/Guardian;Lnet/minecraft/client/renderer/entity/state/GuardianRenderState;F)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/entity/GuardianRenderer;getPosition(Lnet/minecraft/world/entity/LivingEntity;DF)Lnet/minecraft/world/phys/Vec3;"),
            require = 1
    )
    private Vec3 citadel$beamEndNearestCopy(
            GuardianRenderer renderer,
            LivingEntity entity,
            double yOffset,
            float partialTicks,
            Operation<Vec3> original,
            @Local(argsOnly = true, name = "entity") Guardian guardian
    ) {
        return ClientWrap.current().nearestAlias(original.call(renderer, entity, yOffset, partialTicks), guardian.getEyePosition(partialTicks));
    }

    /** The point the pupil follows. */
    @WrapOperation(
            method = "extractRenderState(Lnet/minecraft/world/entity/monster/Guardian;Lnet/minecraft/client/renderer/entity/state/GuardianRenderState;F)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;getEyePosition(F)Lnet/minecraft/world/phys/Vec3;"),
            require = 1
    )
    private Vec3 citadel$pupilTargetNearestCopy(Entity lookAt, float partialTickTime, Operation<Vec3> original, @Local(argsOnly = true, name = "entity") Guardian guardian) {
        return ClientWrap.current().nearestAlias(original.call(lookAt, partialTickTime), guardian.getEyePosition(partialTickTime));
    }

    /** Whether the beam is on screen. The box between the guardian and the end of the beam. */
    @WrapOperation(
            method = "shouldRender(Lnet/minecraft/world/entity/monster/Guardian;Lnet/minecraft/client/renderer/culling/Frustum;DDDF)Z",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/entity/GuardianRenderer;getPosition(Lnet/minecraft/world/entity/LivingEntity;DF)Lnet/minecraft/world/phys/Vec3;", ordinal = 0),
            require = 1
    )
    private Vec3 citadel$cullingEndNearestCopy(
            GuardianRenderer renderer,
            LivingEntity entity,
            double yOffset,
            float partialTicks,
            Operation<Vec3> original,
            @Local(argsOnly = true, name = "entity") Guardian guardian
    ) {
        return ClientWrap.current().nearestAlias(original.call(renderer, entity, yOffset, partialTicks), guardian.position());
    }
}
