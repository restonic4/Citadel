package com.restonic4.citadel.mixin.worldwrap.wrapping;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.restonic4.citadel.core.worldwrap.wrapping.ClientWrap;
import net.minecraft.client.renderer.entity.FishingHookRenderer;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * The fishing line is drawn along the offset from the hook to the owner's hand, taken from
 * their raw positions. With the hook on one side of an edge and the owner on the other that offset
 * was a whole world long. Uses the copy of the hand nearest the hook.
 */
@Mixin(FishingHookRenderer.class)
public class FishingHookRendererMixin {
    @WrapOperation(
            method = "extractRenderState",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/phys/Vec3;subtract(Lnet/minecraft/world/phys/Vec3;)Lnet/minecraft/world/phys/Vec3;"),
            require = 1
    )
    private Vec3 citadel$lineToNearestHand(Vec3 hand, Vec3 vec, Operation<Vec3> original) {
        return original.call(ClientWrap.current().nearestAlias(hand, vec), vec);
    }
}
