package com.restonic4.citadel.mixin.worldwrap.wrapping;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.restonic4.citadel.core.worldwrap.wrapping.WorldWrap;
import net.minecraft.client.particle.ItemPickupParticle;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

/** Item pickup animation. */
@Mixin(ItemPickupParticle.class)
public abstract class ItemPickupParticleMixin {
    @Final @Shadow protected EntityRenderState itemRenderState;

    /** The animation target is the player's x nearest the item, so the item flies a short way. */
    @WrapOperation(
            method = "updatePosition()V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;getX()D"),
            require = 1
    )
    private double citadel$targetXNearItem(Entity target, Operation<Double> original) {
        return WorldWrap.of(target).nearestAliasCoordinate(original.call(target), this.itemRenderState.x);
    }

    /** Same as {@code citadel$targetXNearItem}, for z. */
    @WrapOperation(
            method = "updatePosition()V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;getZ()D"),
            require = 1
    )
    private double citadel$targetZNearItem(Entity target, Operation<Double> original) {
        return WorldWrap.of(target).nearestAliasCoordinate(original.call(target), this.itemRenderState.z);
    }
}
