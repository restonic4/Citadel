package com.restonic4.citadel.mixin.worldwrap.wrapping;

import com.restonic4.citadel.core.worldwrap.wrapping.WorldWrap;
import com.restonic4.citadel.core.worldwrap.wrapping.WrapAware;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.chunk.ChunkAccess;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

/** A chunk answers with the wrap of the level it belongs to. */
@Mixin(ChunkAccess.class)
public abstract class ChunkAccessMixin implements WrapAware {
    @Shadow @Final protected LevelHeightAccessor levelHeightAccessor;

    @Override
    public WorldWrap citadel$wrap() {
        return WorldWrap.of(this.levelHeightAccessor);
    }
}
