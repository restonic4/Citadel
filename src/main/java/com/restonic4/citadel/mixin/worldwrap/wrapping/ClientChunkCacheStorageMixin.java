package com.restonic4.citadel.mixin.worldwrap.wrapping;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.restonic4.citadel.core.worldwrap.wrapping.ViewFrame;
import com.restonic4.citadel.core.worldwrap.wrapping.WorldWrap;
import net.minecraft.client.multiplayer.ClientChunkCache;
import net.minecraft.world.level.chunk.LevelChunk;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

/** Client chunk ring buffer. A chunk is held once and is in range through any of its aliases. */
@Mixin(targets = "net.minecraft.client.multiplayer.ClientChunkCache$Storage")
public class ClientChunkCacheStorageMixin {
    @Shadow @Final ClientChunkCache this$0;
    @Shadow @Final private int viewRange;
    @Shadow private volatile int viewCenterX;
    @Shadow private volatile int viewCenterZ;

    /** A chunk is in range if its copy nearest the view center is. */
    @WrapMethod(method = "inRange(II)Z")
    private boolean citadel$wrapInRange(int chunkX, int chunkZ, Operation<Boolean> original) {
        WorldWrap wrap = WorldWrap.of(this.this$0);
        return original.call(wrap.nearestAlias(chunkX, this.viewCenterX), wrap.nearestAlias(chunkZ, this.viewCenterZ));
    }

    /**
     * Ring slot of a chunk, canonical when the world fits the view range (one slot per chunk),
     * otherwise the copy nearest the view center. That center jumps by whole worlds when the
     * server folds the player, which would move every chunk to another slot, so the copy is
     * taken nearest the continuous center (the jumps removed).
     */
    @WrapMethod(method = "getIndex(II)I")
    private int citadel$wrapGetIndex(int chunkX, int chunkZ, Operation<Integer> original) {
        WorldWrap wrap = WorldWrap.of(this.this$0);
        if (wrap.enabled() && wrap.sizeChunks() <= this.viewRange) {
            return original.call(wrap.chunk(chunkX), wrap.chunk(chunkZ));
        }

        ViewFrame frame = (ViewFrame) this.this$0;
        int centerX = this.viewCenterX - frame.citadel$frameOffsetX();
        int centerZ = this.viewCenterZ - frame.citadel$frameOffsetZ();
        return original.call(wrap.nearestAlias(chunkX, centerX), wrap.nearestAlias(chunkZ, centerZ));
    }

    /**
     * Skipped when the world fits the view range, every canonical chunk stays in view through some
     * alias, so its slot is never dropped.
     */
    @WrapMethod(method = "drop(ILnet/minecraft/world/level/chunk/LevelChunk;)V")
    private void citadel$wrapDrop(int index, LevelChunk oldChunk, Operation<Void> original) {
        WorldWrap wrap = WorldWrap.of(this.this$0);
        if (wrap.enabled() && wrap.sizeChunks() <= this.viewRange) return;
        original.call(index, oldChunk);
    }
}
