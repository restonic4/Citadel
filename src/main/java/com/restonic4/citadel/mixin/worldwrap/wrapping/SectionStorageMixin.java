package com.restonic4.citadel.mixin.worldwrap.wrapping;

import com.restonic4.citadel.core.worldwrap.wrapping.WorldWrap;
import com.restonic4.citadel.core.worldwrap.wrapping.WrapAware;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.chunk.storage.SectionStorage;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/**
 * One section and one region file entry per world position, whichever alias asked.
 * Without it a POI placed on one side of an edge was filed under a different section than the one the other side looks in.
 */
@Mixin(SectionStorage.class)
public abstract class SectionStorageMixin implements WrapAware {
    @Shadow @Final protected LevelHeightAccessor levelHeightAccessor;

    @Override
    public WorldWrap citadel$wrap() {
        return WorldWrap.of(this.levelHeightAccessor);
    }

    /** Folds the section key of the accessors that find or create a section. */
    @ModifyVariable(
            method = {"get(J)Ljava/util/Optional;", "getOrLoad(J)Ljava/util/Optional;", "getOrCreate(J)Ljava/lang/Object;"},
            at = @At("HEAD"),
            argsOnly = true,
            require = 3,
            name = "sectionPos"
    )
    private long citadel$foldSectionKey(long sectionPos) {
        return this.citadel$wrap().section(sectionPos);
    }

    /** Prefetching an alias chunk would load (and keep) an empty entry under the alias. */
    @ModifyVariable(method = "prefetch(II)Ljava/util/concurrent/CompletableFuture;", at = @At("HEAD"), argsOnly = true, name = "x")
    private int citadel$foldPrefetchX(int x) {
        return this.citadel$wrap().chunk(x);
    }

    @ModifyVariable(method = "prefetch(II)Ljava/util/concurrent/CompletableFuture;", at = @At("HEAD"), argsOnly = true, name = "z")
    private int citadel$foldPrefetchZ(int z) {
        return this.citadel$wrap().chunk(z);
    }
}
