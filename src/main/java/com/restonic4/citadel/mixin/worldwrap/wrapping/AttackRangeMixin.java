package com.restonic4.citadel.mixin.worldwrap.wrapping;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.restonic4.citadel.core.worldwrap.wrapping.WorldWrap;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.component.AttackRange;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;

/**
 * Attack reach checks measure to the nearest copy of the target. Server side {@code handleAttack}
 * rejects an attack silently when this says out of range.
 */
@Mixin(AttackRange.class)
public class AttackRangeMixin {
    /**
     * {@code ServerPlayer.isWithinAttackRange} ends here, and the distance is taken through a
     * method reference to {@code AABB.distanceToSqr}, which no INVOKE hook can see. Moves the
     * target box to the copy nearest the attacker's eye first.
     */
    @WrapMethod(method = "isInRange(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/phys/AABB;D)Z")
    private boolean citadel$boxInRangeOfNearestCopy(LivingEntity attacker, AABB boundingBox, double extraBuffer, Operation<Boolean> original) {
        return original.call(attacker, WorldWrap.of(attacker).nearestCopy(boundingBox, attacker.getEyePosition()), extraBuffer);
    }

    /** Same as the box overload, for point targets. */
    @WrapMethod(method = "isInRange(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/phys/Vec3;)Z")
    private boolean citadel$pointInRangeOfNearestCopy(LivingEntity attacker, Vec3 location, Operation<Boolean> original) {
        return original.call(attacker, WorldWrap.of(attacker).nearestAlias(location, attacker.getEyePosition()));
    }
}
