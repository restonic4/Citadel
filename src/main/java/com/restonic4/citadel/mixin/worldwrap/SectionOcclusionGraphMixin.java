package com.restonic4.citadel.mixin.worldwrap;

import com.restonic4.citadel.core.worldwrap.ClientWrap;
import net.minecraft.client.renderer.SectionOcclusionGraph;
import net.minecraft.world.level.ChunkPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** Occlusion graph chunk lookups are canonical. */
@Mixin(SectionOcclusionGraph.class)
public class SectionOcclusionGraphMixin {
    /** Folds the chunk taken from a section node so the graph finds the chunk for an alias section. */
    @Redirect(method = "runUpdates", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/ChunkPos;fromSectionNode(J)J"))
    private long citadel$wrapRunUpdates(long sectionNode) {
        return ClientWrap.current().chunk(ChunkPos.fromSectionNode(sectionNode));
    }
}
