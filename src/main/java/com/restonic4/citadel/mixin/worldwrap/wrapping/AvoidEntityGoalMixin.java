package com.restonic4.citadel.mixin.worldwrap.wrapping;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.restonic4.citadel.core.worldwrap.wrapping.WorldWrap;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.AvoidEntityGoal;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

/** Flee goals run away from the nearest copy of the threat. */
@Mixin(AvoidEntityGoal.class)
public abstract class AvoidEntityGoalMixin {
    @Final @Shadow protected PathfinderMob mob;

    /**
     * {@code canUse} derives the escape direction from the threat's raw position, so across an edge
     * the mob would run toward it. Returns the position of the copy nearest this mob.
     */
    @WrapOperation(
            method = "canUse()Z",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;position()Lnet/minecraft/world/phys/Vec3;"),
            require = 1
    )
    private Vec3 citadel$fleeFromNearestCopy(LivingEntity avoided, Operation<Vec3> original) {
        return WorldWrap.of(this.mob).nearestAlias(original.call(avoided), this.mob.position());
    }
}
