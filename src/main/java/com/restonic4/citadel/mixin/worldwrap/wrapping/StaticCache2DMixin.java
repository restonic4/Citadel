package com.restonic4.citadel.mixin.worldwrap.wrapping;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.restonic4.citadel.core.worldwrap.wrapping.WorldWrap;
import com.restonic4.citadel.core.worldwrap.wrapping.WrapAware;
import net.minecraft.util.StaticCache2D;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

/** World generation neighbor caches accept alias coordinates. */
@Mixin(StaticCache2D.class)
public class StaticCache2DMixin implements WrapAware {
    @Unique private WorldWrap citadel$wrap = WorldWrap.OFF;

    @Override
    public WorldWrap citadel$wrap() {
        return this.citadel$wrap;
    }

    @Override
    public void citadel$bindWrap(WorldWrap wrap) {
        this.citadel$wrap = wrap;
    }

    /** A mapped copy covers the same cells of the same level. */
    @ModifyReturnValue(method = "map", at = @At("RETURN"), require = 1)
    private StaticCache2D<?> citadel$bindMappedCopy(StaticCache2D<?> copy) {
        ((WrapAware) copy).citadel$bindWrap(this.citadel$wrap);
        return copy;
    }

    @Shadow @Final private int minX;
    @Shadow @Final private int minZ;
    @Shadow @Final private int sizeX;
    @Shadow @Final private int sizeZ;

    /**
     * The generation step asks the cache for cells in the chunk's real frame, but the cache is
     * built around the canonical one. Looks up the alias that falls inside the cache.
     */
    @WrapMethod(method = "get(II)Ljava/lang/Object;")
    private Object citadel$wrapGet(int x, int z, Operation<Object> original) {
        if (!this.citadel$wrap.enabled()) return original.call(x, z);
        return original.call(this.citadel$aliasInside(x, this.minX, this.sizeX), this.citadel$aliasInside(z, this.minZ, this.sizeZ));
    }

    /**
     * The coordinate itself if inside the range, else the alias that is inside, else the coordinate unchanged.
     */
    @Unique
    private int citadel$aliasInside(int coordinate, int rangeStart, int rangeSize) {
        if (coordinate >= rangeStart && coordinate < rangeStart + rangeSize) return coordinate;

        int alias = rangeStart + Math.floorMod(coordinate - rangeStart, this.citadel$wrap.sizeChunks());
        return alias < rangeStart + rangeSize ? alias : coordinate;
    }
}
