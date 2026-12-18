package com.restonic4.citadel.mixin;

import net.minecraft.client.renderer.SectionOcclusionGraph;
import net.minecraft.world.level.ChunkPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(SectionOcclusionGraph.class)
public class SectionOcclusionGraphMixin {
    @Redirect(method = "runUpdates", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/ChunkPos;fromSectionNode(J)J"))
    private long a(long sectionNode) {
        return new ChunkPos(0, 0).pack();
    }
}
