package com.restonic4.citadel.mixin.worldwrap.wrapping;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.restonic4.citadel.core.worldwrap.wrapping.WorldWrap;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * An orb pulls itself toward the nearest player with a force that grows as the distance shrinks.
 * With the player a whole world away in raw terms the 'distance' made the pull astronomically large
 * (which, I mean, we are making a space mod here, but damm, the force was so big it froze my client for 5 whole minutes)
 * and the orb's movement scanned its whole path for collisions.
 */
@Mixin(ExperienceOrb.class)
public class ExperienceOrbMixin {
    @WrapOperation(
            method = "followNearbyPlayer",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Player;getX()D"),
            require = 1
    )
    private double citadel$followPlayerX(Player player, Operation<Double> original) {
        return WorldWrap.of(player).nearestAliasCoordinate(original.call(player), ((Entity) (Object) this).getX());
    }

    @WrapOperation(
            method = "followNearbyPlayer",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Player;getZ()D"),
            require = 1
    )
    private double citadel$followPlayerZ(Player player, Operation<Double> original) {
        return WorldWrap.of(player).nearestAliasCoordinate(original.call(player), ((Entity) (Object) this).getZ());
    }
}
