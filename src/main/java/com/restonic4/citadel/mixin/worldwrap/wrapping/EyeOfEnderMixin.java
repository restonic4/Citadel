package com.restonic4.citadel.mixin.worldwrap.wrapping;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.restonic4.citadel.core.worldwrap.wrapping.WorldWrap;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.EyeOfEnder;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * The eye flies toward a fixed target. The eye's own position is folded into the world as it
 * moves, so the target is kept at the copy nearest to the eye, both when it is set and each tick.
 */
@Mixin(EyeOfEnder.class)
public abstract class EyeOfEnderMixin {
    @Shadow private Vec3 target;

    @WrapMethod(method = "signalTo(Lnet/minecraft/world/phys/Vec3;)V")
    private void citadel$signalNearestCopy(Vec3 target, Operation<Void> original) {
        Entity self = (Entity) (Object) this;
        original.call(WorldWrap.of(self).nearestAlias(target, self.position()));
    }

    @Inject(method = "tick()V", at = @At("HEAD"))
    private void citadel$keepTargetNearby(CallbackInfo ci) {
        if (this.target != null) {
            Entity self = (Entity) (Object) this;
            this.target = WorldWrap.of(self).nearestAlias(this.target, self.position());
        }
    }
}
