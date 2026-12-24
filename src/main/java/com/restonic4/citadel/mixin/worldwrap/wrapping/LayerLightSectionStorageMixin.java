package com.restonic4.citadel.mixin.worldwrap.wrapping;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.restonic4.citadel.core.worldwrap.wrapping.WorldWrap;
import com.restonic4.citadel.core.worldwrap.wrapping.WrapAware;
import it.unimi.dsi.fastutil.longs.Long2ByteMap;
import net.minecraft.world.level.chunk.LightChunkGetter;
import net.minecraft.world.level.lighting.LayerLightSectionStorage;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Light storage is canonical. layers, section states and sky top sections only exist under
 * canonical keys, and every entry that takes a key folds it so propagation across an edge reads and
 * writes the same data.
 */
@Mixin(LayerLightSectionStorage.class)
public abstract class LayerLightSectionStorageMixin implements WrapAware {
    @Shadow @Final protected LightChunkGetter chunkSource;

    @Unique private WorldWrap citadel$wrap = WorldWrap.OFF;

    @Override
    public WorldWrap citadel$wrap() {
        return this.citadel$wrap;
    }

    /** The chunk source is the server or client chunk cache, which already knows its level. */
    @Inject(method = "<init>", at = @At("TAIL"))
    private void citadel$resolveWrap(CallbackInfo ci) {
        this.citadel$wrap = WorldWrap.of(this.chunkSource.getLevel());
    }

    /** Folds the packed block position of the block level accessors. */
    @ModifyVariable(
            method = {
                    "getStoredLevel(J)I",
                    "setStoredLevel(JI)V"
            },
            at = @At("HEAD"), argsOnly = true,
            require = 2,
            name = "blockNode"
    )
    private long citadel$foldBlockKey(long blockNode) {
        return this.citadel$wrap.block(blockNode);
    }

    /** Folds the section or column key of the section level accessors. */
    @ModifyVariable(
            method = {
                    "storingLightForSection(J)Z",
                    "getDataLayer(JZ)Lnet/minecraft/world/level/chunk/DataLayer;",
                    "getDataLayer(Lnet/minecraft/world/level/lighting/DataLayerStorageMap;J)Lnet/minecraft/world/level/chunk/DataLayer;",
                    "getDataLayerToWrite(J)Lnet/minecraft/world/level/chunk/DataLayer;",
                    "getDataLayerData(J)Lnet/minecraft/world/level/chunk/DataLayer;",
                    "createDataLayer(J)Lnet/minecraft/world/level/chunk/DataLayer;",
                    "markSectionAndNeighborsAsAffected(J)V",
                    "setLightEnabled(JZ)V",
                    "lightOnInSection(J)Z",
                    "lightOnInColumn(J)Z",
                    "retainData(JZ)V",
                    "queueSectionData(JLnet/minecraft/world/level/chunk/DataLayer;)V",
                    "updateSectionStatus(JZ)V",
                    "putSectionState(JB)V"
            },
            at = @At("HEAD"), argsOnly = true, ordinal = 0,
            require = 14
    )
    private long citadel$foldSectionKey(long sectionKey) {
        return this.citadel$wrap.section(sectionKey);
    }

    /**
     * {@code updateSectionStatus} walks the 26 neighbors with raw keys and reads {@code
     * sectionStates} directly. The reads must fold too, or the neighbor count is computed from an
     * empty raw entry and written over the canonical one, which kills the light thread (Neighbor
     * count was not within range).
     */
    @WrapOperation(
            method = "updateSectionStatus(JZ)V",
            at = @At(value = "INVOKE", target = "Lit/unimi/dsi/fastutil/longs/Long2ByteMap;get(J)B"),
            require = 2
    )
    private byte citadel$foldStateRead(Long2ByteMap states, long sectionKey, Operation<Byte> original) {
        return original.call(states, this.citadel$wrap.section(sectionKey));
    }
}
