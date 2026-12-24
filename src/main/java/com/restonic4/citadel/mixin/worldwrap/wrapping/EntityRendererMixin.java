package com.restonic4.citadel.mixin.worldwrap.wrapping;

import com.restonic4.citadel.core.worldwrap.wrapping.WorldWrap;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Leash drawing. */
@Mixin(EntityRenderer.class)
public abstract class EntityRendererMixin {
    /**
     * The rope is drawn along {@code end - start} with absolute coordinates. Moves the holder end
     * to the copy nearest the start, so the lead does not point the long way round.
     */
    @Inject(
            method = "extractRenderState(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/client/renderer/entity/state/EntityRenderState;F)V",
            at = @At("TAIL")
    )
    private void citadel$leashEndNearStart(Entity entity, EntityRenderState state, float partialTicks, CallbackInfo ci) {
        if (state.leashStates == null) return;

        WorldWrap wrap = WorldWrap.of(entity);
        if (!wrap.enabled()) return;

        for (EntityRenderState.LeashState leash : state.leashStates) {
            if (leash.start != null && leash.end != null) {
                leash.end = wrap.nearestAlias(leash.end, leash.start);
            }
        }
    }
}
