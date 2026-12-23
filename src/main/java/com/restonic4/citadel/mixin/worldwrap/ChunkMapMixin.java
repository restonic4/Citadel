package com.restonic4.citadel.mixin.worldwrap;

import com.restonic4.citadel.core.worldwrap.WorldWrap;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.restonic4.citadel.core.worldwrap.WrapAware;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import net.minecraft.core.HolderGetter;
import net.minecraft.server.level.ChunkHolder;
import net.minecraft.server.level.ChunkMap;
import net.minecraft.server.level.ChunkTrackingView;
import net.minecraft.server.level.GenerationChunkHolder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.synth.NormalNoise;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Holder lookups, chunk scheduling and per-player tracking all resolve canonical chunks.
 */
@Mixin(ChunkMap.class)
public class ChunkMapMixin implements WrapAware {
    @Shadow @Final private ServerLevel level;

    @Override
    public WorldWrap citadel$wrap() {
        return WorldWrap.of(this.level);
    }

    /** The distance manager and what it owns (tickets, trackers) belong to this level's wrap. */
    @Inject(
            method = "<init>",
            at = @At(
                    value = "FIELD",
                    target = "Lnet/minecraft/server/level/ChunkMap;distanceManager:Lnet/minecraft/server/level/ChunkMap$DistanceManager;",
                    opcode = Opcodes.PUTFIELD,
                    shift = At.Shift.AFTER
            ),
            require = 1
    )
    private void citadel$bindDistanceManager(CallbackInfo ci) {
        ((WrapAware) ((ChunkMap) (Object) this).getDistanceManager()).citadel$bindWrap(WorldWrap.of(this.level));
    }

    /** The random state is what blends the terrain across the seam, so it needs this level's wrap. */
    @WrapOperation(
            method = "<init>",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/levelgen/RandomState;createForGenerator(Lnet/minecraft/core/HolderGetter;JLnet/minecraft/world/level/chunk/ChunkGenerator;Lnet/minecraft/world/level/LevelHeightAccessor;)Lnet/minecraft/world/level/levelgen/RandomState;"),
            require = 1
    )
    private RandomState citadel$bindRandomState(HolderGetter<NormalNoise> noises, long seed, ChunkGenerator generator, LevelHeightAccessor heightAccessor, Operation<RandomState> original) {
        RandomState state = original.call(noises, seed, generator, heightAccessor);
        ((WrapAware) (Object) state).citadel$bindWrap(WorldWrap.of(this.level));
        return state;
    }

    /** Schedules the load of the canonical chunk for an alias position. */
    @WrapMethod(method = "scheduleChunkLoad(Lnet/minecraft/world/level/ChunkPos;)Ljava/util/concurrent/CompletableFuture;")
    private CompletableFuture<ChunkAccess> citadel$wrapScheduleChunkLoad(ChunkPos pos, Operation<CompletableFuture<ChunkAccess>> original) {
        return original.call(WorldWrap.of(this.level).chunk(pos));
    }

    /** Generation holders are keyed by canonical chunk. */
    @WrapMethod(method = "acquireGeneration(J)Lnet/minecraft/server/level/GenerationChunkHolder;")
    private GenerationChunkHolder citadel$wrapAcquireGeneration(long chunkNode, Operation<GenerationChunkHolder> original) {
        return original.call(WorldWrap.of(this.level).chunk(chunkNode));
    }

    /** Visible holder lookup by packed chunk position folds to canonical. */
    @WrapMethod(method = "getVisibleChunkIfPresent(J)Lnet/minecraft/server/level/ChunkHolder;")
    private ChunkHolder citadel$wrapGetVisibleChunkIfPresent(long key, Operation<ChunkHolder> original) {
        return original.call(WorldWrap.of(this.level).chunk(key));
    }

    /** Updating holder lookup by packed chunk position folds to canonical. */
    @WrapMethod(method = "getUpdatingChunkIfPresent(J)Lnet/minecraft/server/level/ChunkHolder;")
    private ChunkHolder citadel$wrapGetUpdatingChunkIfPresent(long key, Operation<ChunkHolder> original) {
        return original.call(WorldWrap.of(this.level).chunk(key));
        }

    /**
     * A chunk counts as tracked if any alias of it is in the player's view, so the check uses the copy nearest the view center.
     */
    @WrapMethod(method = "isChunkTracked(Lnet/minecraft/server/level/ServerPlayer;II)Z")
    private boolean citadel$wrapIsChunkTracked(ServerPlayer player, int chunkX, int chunkZ, Operation<Boolean> original) {
        if (!(player.getChunkTrackingView() instanceof ChunkTrackingView.Positioned view)) {
            return original.call(player, chunkX, chunkZ);
        }

        WorldWrap wrap = WorldWrap.of(this.level);
        int nearestX = wrap.nearestAlias(chunkX, view.center().x());
        int nearestZ = wrap.nearestAlias(chunkZ, view.center().z());
        return original.call(player, nearestX, nearestZ);
    }

    /**
     * Sends or forgets a canonical chunk only when no alias of it remains in the other view.
     * Without it, a chunk leaving one edge of the view was forgotten while another copy was still
     * on screen, and chunks the client already had were sent again.
     */
    @WrapOperation(
            method = "applyChunkTrackingView(Lnet/minecraft/server/level/ServerPlayer;Lnet/minecraft/server/level/ChunkTrackingView;)V",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/server/level/ChunkTrackingView;difference(Lnet/minecraft/server/level/ChunkTrackingView;Lnet/minecraft/server/level/ChunkTrackingView;Ljava/util/function/Consumer;Ljava/util/function/Consumer;)V"
            ),
            require = 1
    )
    private void citadel$differenceByCanonicalChunk(
            ChunkTrackingView from,
            ChunkTrackingView _to,
            Consumer<ChunkPos> onEnter,
            Consumer<ChunkPos> onLeave,
            Operation<Void> original
    ) {
        WorldWrap wrap = WorldWrap.of(this.level);
        LongSet announced = new LongOpenHashSet();
        LongSet dropped = new LongOpenHashSet();
        original.call(from, _to,
                (Consumer<ChunkPos>) pos -> {
                    ChunkPos canonical = wrap.chunk(pos);
                    if (!citadel$viewHasCopy(wrap, from, canonical) && announced.add(canonical.pack())) {
                        onEnter.accept(canonical);
                    }
                },
                (Consumer<ChunkPos>) pos -> {
                    ChunkPos canonical = wrap.chunk(pos);
                    if (!citadel$viewHasCopy(wrap, _to, canonical) && dropped.add(canonical.pack())) {
                        onLeave.accept(canonical);
                    }
                });
    }

    /**
     * When a chunk finishes generating, tests the player's view against any alias of it. The
     * vanilla test used the canonical position against the real view square, so late chunks outside
     * that square were never sent.
     */
    @WrapOperation(
            method = "onChunkReadyToSend(Lnet/minecraft/server/level/ChunkHolder;Lnet/minecraft/world/level/chunk/LevelChunk;)V",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/server/level/ChunkTrackingView;contains(Lnet/minecraft/world/level/ChunkPos;)Z"
            ),
            require = 1
    )
    private boolean citadel$chunkReadyInViewByCopy(ChunkTrackingView view, ChunkPos pos, Operation<Boolean> original) {
        return citadel$viewHasCopy(WorldWrap.of(this.level), view, pos);
    }

    /** True if the view contains some alias of the canonical chunk. */
    @Unique
    private static boolean citadel$viewHasCopy(WorldWrap wrap, ChunkTrackingView view, ChunkPos canonical) {
        if (view instanceof ChunkTrackingView.Positioned positioned) {
            return view.contains(
                    wrap.nearestAlias(canonical.x(), positioned.center().x()),
                    wrap.nearestAlias(canonical.z(), positioned.center().z())
            );
        }
        return view.contains(canonical.x(), canonical.z());
    }
}
