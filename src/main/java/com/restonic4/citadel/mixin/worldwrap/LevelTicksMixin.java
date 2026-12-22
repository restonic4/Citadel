package com.restonic4.citadel.mixin.worldwrap;

import com.restonic4.citadel.core.worldwrap.WorldWrap;
import com.restonic4.citadel.core.worldwrap.WrapAware;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.ticks.LevelTicks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** Scheduled ticks are stored per canonical chunk. */
@Mixin(LevelTicks.class)
public class LevelTicksMixin implements WrapAware {
    @Unique private WorldWrap citadel$wrap = WorldWrap.OFF;

    @Override
    public WorldWrap citadel$wrap() {
        return this.citadel$wrap;
    }

    @Override
    public void citadel$bindWrap(WorldWrap wrap) {
        this.citadel$wrap = wrap;
    }

    /**
     * The container key comes from the raw block position, so ticks scheduled at an alias were in
     * a not loaded position. Packs the canonical position instead.
     */
    @Redirect(
            method = {"schedule", "updateContainerScheduling", "hasScheduledTick"},
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/ChunkPos;pack(Lnet/minecraft/core/BlockPos;)J"),
            require = 3,
            expect = 3
    )
    private long citadel$canonicalContainerKey(BlockPos pos) {
        return ChunkPos.pack(this.citadel$wrap.block(pos));
    }
}
