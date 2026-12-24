package com.restonic4.citadel.mixin.worldwrap.wrapping;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.restonic4.citadel.core.worldwrap.wrapping.WorldWrap;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.FishingHook;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Reeling in throws the catch, or pulls the hooked entity, toward the owner by a tenth of the
 * difference of their coordinates. Across an edge that difference was a whole world.
 */
@Mixin(FishingHook.class)
public class FishingHookMixin {
    /** The caught item's throw toward the owner, x. */
    @WrapOperation(
            method = "retrieve(Lnet/minecraft/world/item/ItemStack;)I",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Player;getX()D", ordinal = 0),
            require = 1
    )
    private double citadel$catchTowardOwnerX(Player owner, Operation<Double> original) {
        return WorldWrap.of(owner).nearestAliasCoordinate(original.call(owner), ((Entity) (Object) this).getX());
    }

    /** The caught item's throw toward the owner, z. */
    @WrapOperation(
            method = "retrieve(Lnet/minecraft/world/item/ItemStack;)I",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Player;getZ()D", ordinal = 0),
            require = 1
    )
    private double citadel$catchTowardOwnerZ(Player owner, Operation<Double> original) {
        return WorldWrap.of(owner).nearestAliasCoordinate(original.call(owner), ((Entity) (Object) this).getZ());
    }

    /** The pull on a hooked entity, x. */
    @WrapOperation(
            method = "pullEntity(Lnet/minecraft/world/entity/Entity;)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;getX()D", ordinal = 0),
            require = 1
    )
    private double citadel$pullTowardOwnerX(Entity owner, Operation<Double> original) {
        return WorldWrap.of(owner).nearestAliasCoordinate(original.call(owner), ((Entity) (Object) this).getX());
    }

    /** The pull on a hooked entity, z. */
    @WrapOperation(
            method = "pullEntity(Lnet/minecraft/world/entity/Entity;)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;getZ()D", ordinal = 0),
            require = 1
    )
    private double citadel$pullTowardOwnerZ(Entity owner, Operation<Double> original) {
        return WorldWrap.of(owner).nearestAliasCoordinate(original.call(owner), ((Entity) (Object) this).getZ());
    }
}
