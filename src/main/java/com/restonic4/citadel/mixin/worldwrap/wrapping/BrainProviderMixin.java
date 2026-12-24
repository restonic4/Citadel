package com.restonic4.citadel.mixin.worldwrap.wrapping;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.restonic4.citadel.core.worldwrap.wrapping.BrainOwner;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.Brain;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Every brain is built here, with the mob it belongs to, the one thing in reach that knows where the mob is. */
@Mixin(targets = "net.minecraft.world.entity.ai.Brain$Provider")
public class BrainProviderMixin {
    @ModifyReturnValue(method = "makeBrain", at = @At("RETURN"), require = 1)
    private Brain<?> citadel$bindOwner(Brain<?> brain, @Local(argsOnly = true, name = "body") LivingEntity body) {
        ((BrainOwner) brain).citadel$bindOwner(body);
        return brain;
    }
}
