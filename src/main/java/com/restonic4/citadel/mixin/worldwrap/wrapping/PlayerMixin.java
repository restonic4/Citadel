package com.restonic4.citadel.mixin.worldwrap.wrapping;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.restonic4.citadel.core.worldwrap.wrapping.WorldWrap;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Interaction reach measured to the nearest copy. */
@Mixin(Player.class)
public class PlayerMixin {
    /** Block interaction range uses the alias of the block nearest the player's eye. */
    @WrapMethod(method = "isWithinBlockInteractionRange(Lnet/minecraft/core/BlockPos;D)Z")
    private boolean citadel$rangeToNearestAlias(BlockPos pos, double buffer, Operation<Boolean> original) {
        Player self = (Player) (Object) this;
        return original.call(WorldWrap.of(self).nearestAlias(pos, self.getEyePosition()), buffer);
    }

    /** Entity interaction range uses the copy of the target box nearest the player's eye. */
    @WrapOperation(
            method = "isWithinEntityInteractionRange(Lnet/minecraft/world/phys/AABB;D)Z",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/phys/AABB;distanceToSqr(Lnet/minecraft/world/phys/Vec3;)D"),
            require = 1
    )
    private double citadel$entityRangeToNearestCopy(AABB box, Vec3 point, Operation<Double> original) {
        return original.call(WorldWrap.of((Player) (Object) this).nearestCopy(box, point), point);
    }
}
