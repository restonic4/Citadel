package com.restonic4.citadel.mixin.worldwrap.wrapping;

import com.restonic4.citadel.core.worldwrap.wrapping.WorldWrap;
import com.restonic4.citadel.core.worldwrap.wrapping.WrapAware;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Every level (server and client) carries the wrap of its dimension, resolved once when it is built. */
@Mixin(Level.class)
public abstract class LevelMixin implements WrapAware {
    @Shadow public abstract ResourceKey<Level> dimension();
    @Shadow public abstract RegistryAccess registryAccess();

    @Unique private WorldWrap citadel$wrap = WorldWrap.OFF;

    /** The dimension key is assigned by the constructor, so this runs once it is known. */
    @Inject(method = "<init>", at = @At("TAIL"))
    private void citadel$resolveWrap(CallbackInfo ci) {
        this.citadel$wrap = WorldWrap.forDimension(this.dimension(), this.registryAccess());
    }

    @Override
    public WorldWrap citadel$wrap() {
        return this.citadel$wrap;
    }
}
