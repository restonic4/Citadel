package com.restonic4.citadel.mixin.worldwrap.wrapping;

import com.restonic4.citadel.core.worldwrap.wrapping.WorldWrap;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.restonic4.citadel.core.worldwrap.wrapping.WrapAware;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.entity.EntitySectionStorage;
import net.minecraft.world.level.entity.PersistentEntitySectionManager;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

/** Server entity loading state is canonical. */
@Mixin(PersistentEntitySectionManager.class)
public class PersistentEntitySectionManagerMixin implements WrapAware {
    @Shadow @Final private EntitySectionStorage<?> sectionStorage;

    @Unique private WorldWrap citadel$wrap = WorldWrap.OFF;

    @Override
    public WorldWrap citadel$wrap() {
        return this.citadel$wrap;
    }

    /** Bound by the server level, the section storage it owns follows. */
    @Override
    public void citadel$bindWrap(WorldWrap wrap) {
        this.citadel$wrap = wrap;
        ((WrapAware) this.sectionStorage).citadel$bindWrap(wrap);
    }

    /** Chunk ticking state of an alias chunk is the canonical chunk's. */
    @WrapMethod(method = "isTicking")
    private boolean citadel$wrapIsTicking(ChunkPos pos, Operation<Boolean> original) {
        return original.call(this.citadel$wrap.chunk(pos));
    }

    /** Block position tick check uses the canonical position. */
    @WrapMethod(method = "canPositionTick(Lnet/minecraft/core/BlockPos;)Z")
    private boolean citadel$wrapCanPositionTick(BlockPos pos, Operation<Boolean> original) {
        return original.call(this.citadel$wrap.block(pos));
    }

    /** Chunk position tick check uses the canonical chunk. */
    @WrapMethod(method = "canPositionTick(Lnet/minecraft/world/level/ChunkPos;)Z")
    private boolean citadel$wrapCanPositionTick(ChunkPos pos, Operation<Boolean> original) {
        return original.call(this.citadel$wrap.chunk(pos));
    }
}
