package com.restonic4.citadel.mixin.worldwrap.wrapping;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.restonic4.citadel.core.worldwrap.wrapping.FrameShifts;
import com.restonic4.citadel.core.worldwrap.wrapping.WantedPositionAlias;
import com.restonic4.citadel.core.worldwrap.wrapping.WorldWrap;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.control.LookControl;
import net.minecraft.world.entity.ai.control.MoveControl;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Mob AI works in the frame of its target, a mob's goals, controls and attacks read other entities
 * through raw coordinates, so the relevant entities are moved next to the mob while its AI step runs.
 */
@Mixin(Mob.class)
public abstract class MobMixin {
    /** Re-aligns the stored move target to the mob's frame before the move control ticks. */
    @WrapOperation(
            method = "serverAiStep()V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/ai/control/MoveControl;tick()V"),
            require = 1
    )
    private void citadel$alignMoveTarget(MoveControl control, Operation<Void> original) {
        Mob self = (Mob) (Object) this;
        if (control instanceof WantedPositionAlias alias) {
            alias.citadel$alignWantedPosition(WorldWrap.of(self), self.getX(), self.getZ());
        }
        original.call(control);
    }

    /** Re-aligns the stored look target to the mob's frame before the look control ticks. */
    @WrapOperation(
            method = "serverAiStep()V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/ai/control/LookControl;tick()V"),
            require = 1
    )
    private void citadel$alignLookTarget(LookControl control, Operation<Void> original) {
        Mob self = (Mob) (Object) this;
        if (control instanceof WantedPositionAlias alias) {
            alias.citadel$alignWantedPosition(WorldWrap.of(self), self.getX(), self.getZ());
        }
        original.call(control);
    }

    /**
     * Runs {@code serverAiStep} with the target, revenge target, owner and leash holder shifted
     * next to the mob, and restores them in a {@code finally}. One hook covers look, aim, strafe, melee range and line of sight for every goal.
     */
    @WrapMethod(method = "serverAiStep()V")
    private void citadel$runAiInTargetFrame(Operation<Void> original) {
        Mob self = (Mob) (Object) this;
        if (!WorldWrap.of(self).enabled()) {
            original.call();
            return;
        }

        Entity target = self.getTarget();
        Entity revenge = self.getLastHurtByMob();
        Entity owner = self instanceof OwnableEntity ownable ? ownable.getOwner() : null;
        Entity leashHolder = self.getLeashHolder();

        Object targetState = FrameShifts.enter(self, target);
        Object revengeState = FrameShifts.enter(self, revenge);
        Object ownerState = FrameShifts.enter(self, owner);
        Object leashState = FrameShifts.enter(self, leashHolder);
        try {
            original.call();
        } finally {
            FrameShifts.exit(leashHolder, leashState);
            FrameShifts.exit(owner, ownerState);
            FrameShifts.exit(revenge, revengeState);
            FrameShifts.exit(target, targetState);
        }
    }
}
