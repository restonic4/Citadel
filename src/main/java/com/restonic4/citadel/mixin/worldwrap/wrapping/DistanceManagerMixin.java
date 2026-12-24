package com.restonic4.citadel.mixin.worldwrap.wrapping;

import com.restonic4.citadel.core.worldwrap.wrapping.WorldWrap;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.restonic4.citadel.core.worldwrap.wrapping.WrapAware;
import net.minecraft.core.SectionPos;
import net.minecraft.server.level.DistanceManager;
import net.minecraft.util.TriState;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.TicketStorage;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

/** Chunk tickets and ticking ranges use the canonical chunk. */
@Mixin(DistanceManager.class)
public abstract class DistanceManagerMixin implements WrapAware {
    @Shadow @Final private TicketStorage ticketStorage;

    @Unique private WorldWrap citadel$wrap = WorldWrap.OFF;

    @Override
    public WorldWrap citadel$wrap() {
        return this.citadel$wrap;
    }

    /** Bound by the chunk map that owns this manager, the ticket storage it uses follows. */
    @Override
    public void citadel$bindWrap(WorldWrap wrap) {
        this.citadel$wrap = wrap;
        ((WrapAware) this.ticketStorage).citadel$bindWrap(wrap);
    }

    /** A player's ticket source is the canonical chunk of their section. */
    @WrapOperation(method = "addPlayer", at = @At(value = "INVOKE", target = "Lnet/minecraft/core/SectionPos;chunk()Lnet/minecraft/world/level/ChunkPos;"))
    private ChunkPos citadel$wrapAddPlayer(SectionPos instance, Operation<ChunkPos> original) {
        return this.citadel$wrap.chunk(original.call(instance));
    }

    /** Counterpart of {@code citadel$wrapAddPlayer}. */
    @WrapOperation(method = "removePlayer", at = @At(value = "INVOKE", target = "Lnet/minecraft/core/SectionPos;chunk()Lnet/minecraft/world/level/ChunkPos;"))
    private ChunkPos citadel$wrapRemovePlayer(SectionPos instance, Operation<ChunkPos> original) {
        return this.citadel$wrap.chunk(original.call(instance));
    }

    /** Entity ticking range lookup folds the chunk key. */
    @WrapMethod(method = "inEntityTickingRange(J)Z")
    private boolean citadel$wrapInEntityTickingRange(long key, Operation<Boolean> original) {
        return original.call(this.citadel$wrap.chunk(key));
    }

    /** Block ticking range lookup folds the chunk key. */
    @WrapMethod(method = "inBlockTickingRange(J)Z")
    private boolean citadel$wrapInBlockTickingRange(long key, Operation<Boolean> original) {
        return original.call(this.citadel$wrap.chunk(key));
    }

    /** Chunk level lookup folds the chunk key. */
    @WrapMethod(method = "getChunkLevel(JZ)I")
    private int citadel$wrapGetChunkLevel(long key, boolean simulation, Operation<Integer> original) {
        return original.call(this.citadel$wrap.chunk(key), simulation);
    }

    /** Nearby player lookup folds the chunk key. */
    @WrapMethod(method = "hasPlayersNearby(J)Lnet/minecraft/util/TriState;")
    private TriState citadel$wrapHasPlayersNearby(long pos, Operation<TriState> original) {
        return original.call(this.citadel$wrap.chunk(pos));
    }
}
