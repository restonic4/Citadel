package com.restonic4.citadel.mixin.worldwrap.wrapping;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.restonic4.citadel.core.worldwrap.wrapping.WorldWrap;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.arrow.ThrownTrident;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** A trident with loyalty flies back to the copy of its owner nearest to it, not the long way round the world. */
@Mixin(ThrownTrident.class)
public class ThrownTridentMixin {
    /** The pull of the return flight points from the trident to the owner's eyes. */
    @WrapOperation(
            method = "tick()V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/phys/Vec3;subtract(Lnet/minecraft/world/phys/Vec3;)Lnet/minecraft/world/phys/Vec3;"),
            require = 1
    )
    private Vec3 citadel$directionToNearestOwner(Vec3 ownerEyes, Vec3 vec, Operation<Vec3> original) {
        return original.call(WorldWrap.of((Entity) (Object) this).nearestAlias(ownerEyes, vec), vec);
    }

    /** A non-player owner picks the trident up when it is close enough. */
    @WrapOperation(
            method = "tick()V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/phys/Vec3;distanceTo(Lnet/minecraft/world/phys/Vec3;)D"),
            require = 1
    )
    private double citadel$distanceToNearestOwner(Vec3 tridentPosition, Vec3 vec, Operation<Double> original) {
        return original.call(tridentPosition, WorldWrap.of((Entity) (Object) this).nearestAlias(vec, tridentPosition));
    }
}
