package com.restonic4.citadel.mixin.worldwrap.wrapping;

import com.restonic4.citadel.core.worldwrap.wrapping.ViewFrame;
import com.restonic4.citadel.core.worldwrap.wrapping.WorldWrap;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.restonic4.citadel.core.worldwrap.wrapping.WrapAware;
import net.minecraft.client.multiplayer.ClientChunkCache;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Client chunk lookups and forget packets resolve the canonical chunk. */
@Mixin(ClientChunkCache.class)
public class ClientChunkCacheMixin implements WrapAware, ViewFrame {
    /** A jump of the view center this close to a whole number of worlds is the server's fold, not a teleport. */
    @Unique private static final int CITADEL$FOLD_TOLERANCE_CHUNKS = 16;

    @Shadow @Final private ClientLevel level;

    @Unique private boolean citadel$hasCenter;
    @Unique private int citadel$lastCenterX;
    @Unique private int citadel$lastCenterZ;
    @Unique private volatile int citadel$offsetX;
    @Unique private volatile int citadel$offsetZ;

    @Override
    public int citadel$frameOffsetX() {
        return this.citadel$offsetX;
    }

    @Override
    public int citadel$frameOffsetZ() {
        return this.citadel$offsetZ;
    }

    /**
     * The server folds the player by teleport, so the view center jumps by whole worlds. The ring
     * slot of a chunk is derived from its copy nearest the center, which changes on such a jump and
     * strands every chunk already held. Accumulates the jumps so the slots can follow the
     * continuous center instead.
     */
    @Inject(method = "updateViewCenter(II)V", at = @At("HEAD"))
    private void citadel$followFold(int x, int z, CallbackInfo ci) {
        WorldWrap wrap = WorldWrap.of(this.level);
        if (!wrap.enabled()) return;

        if (this.citadel$hasCenter) {
            this.citadel$offsetX += citadel$wholeWorlds(wrap, x - this.citadel$lastCenterX);
            this.citadel$offsetZ += citadel$wholeWorlds(wrap, z - this.citadel$lastCenterZ);
        }
        this.citadel$lastCenterX = x;
        this.citadel$lastCenterZ = z;
        this.citadel$hasCenter = true;
    }

    /** The whole world part of a jump, in chunks, if the jump is within the tolerance of one, else 0. */
    @Unique
    private static int citadel$wholeWorlds(WorldWrap wrap, int jump) {
        int size = wrap.sizeChunks();
        int worlds = (int) Math.rint((double) jump / size);
        if (worlds != 0 && Math.abs(jump - worlds * size) <= CITADEL$FOLD_TOLERANCE_CHUNKS) {
            return worlds * size;
        }
        return 0;
    }

    @Override
    public WorldWrap citadel$wrap() {
        return WorldWrap.of(this.level);
    }

    /** Any alias coordinate returns the canonical chunk. */
    @WrapMethod(method = "getChunk(IILnet/minecraft/world/level/chunk/status/ChunkStatus;Z)Lnet/minecraft/world/level/chunk/LevelChunk;")
    private LevelChunk citadel$wrapGetChunk(int x, int z, ChunkStatus targetStatus, boolean loadOrGenerate, Operation<LevelChunk> original) {
        WorldWrap wrap = WorldWrap.of(this.level);
        return original.call(wrap.chunk(x), wrap.chunk(z), targetStatus, loadOrGenerate);
    }

    /** A forget packet drops the canonical chunk. */
    @WrapMethod(method = "drop(Lnet/minecraft/world/level/ChunkPos;)V")
    private void citadel$wrapDrop(ChunkPos pos, Operation<Void> original) {
        original.call(WorldWrap.of(this.level).chunk(pos));
    }
}
