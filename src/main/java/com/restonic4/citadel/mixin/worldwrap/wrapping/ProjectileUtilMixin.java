package com.restonic4.citadel.mixin.worldwrap.wrapping;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.restonic4.citadel.core.worldwrap.wrapping.WorldWrap;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.Optional;

/** Entity picking and projectile hits test the copy of the box nearest the ray. */
@Mixin(ProjectileUtil.class)
public class ProjectileUtilMixin {
    /**
     * Moves the entity box to the copy nearest the ray start before clipping, so an entity across
     * an edge can be hit. The hit point stays in the ray's frame.
     */
    @WrapOperation(
            method = {"getEntityHitResult", "getManyEntityHitResult"},
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/phys/AABB;clip(Lnet/minecraft/world/phys/Vec3;Lnet/minecraft/world/phys/Vec3;)Ljava/util/Optional;"),
            require = 1
    )
    private static Optional<Vec3> citadel$clipNearestCopy(AABB box, Vec3 from, Vec3 _to, Operation<Optional<Vec3>> original, @Local(name = "entity") Entity entity) {
        return original.call(WorldWrap.of(entity).nearestCopy(box, from), from, _to);
    }

    /** Same as {@code citadel$clipNearestCopy}, for the 'ray starts inside the box' test. */
    @WrapOperation(
            method = {"getEntityHitResult", "getManyEntityHitResult"},
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/phys/AABB;contains(Lnet/minecraft/world/phys/Vec3;)Z"),
            require = 1
    )
    private static boolean citadel$containsNearestCopy(AABB box, Vec3 vec, Operation<Boolean> original, @Local(name = "entity") Entity entity) {
        return original.call(WorldWrap.of(entity).nearestCopy(box, vec), vec);
    }
}
