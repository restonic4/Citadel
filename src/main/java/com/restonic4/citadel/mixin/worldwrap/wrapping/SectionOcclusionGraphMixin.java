package com.restonic4.citadel.mixin.worldwrap.wrapping;

import com.restonic4.citadel.core.worldwrap.wrapping.ClientWrap;
import net.minecraft.client.renderer.SectionOcclusionGraph;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Occlusion graph chunk lookups are canonical. */
@Mixin(SectionOcclusionGraph.class)
public class SectionOcclusionGraphMixin {
    /** Folds the chunk taken from a section node so the graph finds the chunk for an alias section. */
    @WrapOperation(method = "runUpdates", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/ChunkPos;fromSectionNode(J)J"))
    private long citadel$wrapRunUpdates(long sectionNode, Operation<Long> original) {
        return ClientWrap.current().chunk(original.call(sectionNode));
    }
}
