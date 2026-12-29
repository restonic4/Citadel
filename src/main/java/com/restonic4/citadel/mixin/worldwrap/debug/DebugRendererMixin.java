package com.restonic4.citadel.mixin.worldwrap.debug;

import com.restonic4.citadel.client.debug.SeamBorderRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.debug.DebugRenderer;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

/** The renderers are chosen by a hardcoded list of debug options, so the seam renderer is added to it when its option is on. */
@Mixin(DebugRenderer.class)
public class DebugRendererMixin {
    @Shadow @Final private List<DebugRenderer.SimpleDebugRenderer> renderers;

    @Inject(method = "refreshRendererList", at = @At("RETURN"))
    private void citadel$addSeamBorders(CallbackInfo ci) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.debugEntries.isCurrentlyEnabled(SeamBorderRenderer.ENTRY)) this.renderers.add(new SeamBorderRenderer(minecraft));
    }
}
