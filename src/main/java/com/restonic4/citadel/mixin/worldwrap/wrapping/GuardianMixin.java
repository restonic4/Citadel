package com.restonic4.citadel.mixin.worldwrap.wrapping;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.restonic4.citadel.core.worldwrap.wrapping.FrameShifts;
import com.restonic4.citadel.core.worldwrap.wrapping.WorldWrap;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.control.LookControl;
import net.minecraft.world.entity.monster.Guardian;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * The client animates the guardian's beam with a bubble every couple of blocks along the
 * raw distance to the target. A target a world away meant millions of particles per tick (my client
 * froze so bad, but like, funny amounts of lag) and a head turned the wrong way.
 * The target is taken at the copy nearest the guardian.
 */
@Mixin(Guardian.class)
public abstract class GuardianMixin {
    /** The head follows the target, wanted position is read while the target is in the guardian's frame. */
    @WrapOperation(
            method = "aiStep()V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/ai/control/LookControl;setLookAt(Lnet/minecraft/world/entity/Entity;FF)V"),
            require = 1
    )
    private void citadel$lookAtNearestCopy(LookControl control, Entity target, float yMax, float xMax, Operation<Void> original) {
        Object shifted = FrameShifts.enter((Entity) (Object) this, target);
        try {
            original.call(control, target, yMax, xMax);
        } finally {
            FrameShifts.exit(target, shifted);
        }
    }

    /** The direction and length of the bubble beam, x. */
    @WrapOperation(
            method = "aiStep()V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;getX()D", ordinal = 0),
            require = 1
    )
    private double citadel$beamTargetX(LivingEntity target, Operation<Double> original) {
        return WorldWrap.of(target).nearestAliasCoordinate(original.call(target), ((Entity) (Object) this).getX());
    }

    /** The direction and length of the bubble beam, z. */
    @WrapOperation(
            method = "aiStep()V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;getZ()D", ordinal = 0),
            require = 1
    )
    private double citadel$beamTargetZ(LivingEntity target, Operation<Double> original) {
        return WorldWrap.of(target).nearestAliasCoordinate(original.call(target), ((Entity) (Object) this).getZ());
    }
}
