package com.restonic4.citadel.mixin.worldwrap.wrapping;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.restonic4.citadel.core.worldwrap.wrapping.WorldWrap;
import com.restonic4.citadel.core.worldwrap.wrapping.WrapAware;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.entity.TransientEntitySectionManager;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Client side effects are placed at the copy of their position nearest the camera.
 */
@Mixin(ClientLevel.class)
public class ClientLevelMixin {
    @Shadow @Final private TransientEntitySectionManager<Entity> entityStorage;

    /** The entity storage has no level in reach, so it is handed this one's wrap. */
    @Inject(method = "<init>", at = @At("TAIL"))
    private void citadel$bindWrap(CallbackInfo ci) {
        ((WrapAware) this.entityStorage).citadel$bindWrap(WorldWrap.of(this));
    }

    /** A sound played across an edge is heard from the near side. */
    @WrapMethod(method = "playSound(DDDLnet/minecraft/sounds/SoundEvent;Lnet/minecraft/sounds/SoundSource;FFZJ)V")
    private void citadel$soundAtNearestAlias(double x, double y, double z, SoundEvent sound, SoundSource source, float volume, float pitch, boolean distanceDelay, long seed, Operation<Void> original) {
        if (!WorldWrap.of(this).enabled()) {
            original.call(x, y, z, sound, source, volume, pitch, distanceDelay, seed);
            return;
        }

        Vec3 position = this.citadel$nearestToListener(x, y, z);
        original.call(position.x, position.y, position.z, sound, source, volume, pitch, distanceDelay, seed);
    }

    /** A particle spawned across an edge appears on the near side. */
    @WrapMethod(method = "doAddParticle(Lnet/minecraft/core/particles/ParticleOptions;ZZDDDDDD)V")
    private void citadel$particleAtNearestAlias(ParticleOptions particle, boolean overrideLimiter, boolean alwaysShowParticles, double x, double y, double z, double xd, double yd, double zd, Operation<Void> original) {
        if (!WorldWrap.of(this).enabled()) {
            original.call(particle, overrideLimiter, alwaysShowParticles, x, y, z, xd, yd, zd);
            return;
        }

        Vec3 position = this.citadel$nearestToListener(x, y, z);
        original.call(particle, overrideLimiter, alwaysShowParticles, position.x, position.y, position.z, xd, yd, zd);
    }

    /** Level events at the copy nearest the camera. */
    @WrapMethod(method = "levelEvent(Lnet/minecraft/world/entity/Entity;ILnet/minecraft/core/BlockPos;I)V")
    private void citadel$levelEventAtNearestAlias(Entity source, int type, BlockPos pos, int data, Operation<Void> original) {
        original.call(source, type, this.citadel$nearestToListener(pos), data);
    }

    /** Global level events at the copy nearest the camera. */
    @WrapMethod(method = "globalLevelEvent(ILnet/minecraft/core/BlockPos;I)V")
    private void citadel$globalLevelEventAtNearestAlias(int type, BlockPos pos, int data, Operation<Void> original) {
        original.call(type, this.citadel$nearestToListener(pos), data);
    }

    /** The camera position, the reference for "nearest". */
    @Unique
    private static Vec3 citadel$listenerPosition() {
        return Minecraft.getInstance().gameRenderer.mainCamera().position();
    }

    /** Nearest copy of a point to the camera. */
    @Unique
    private Vec3 citadel$nearestToListener(double x, double y, double z) {
        return WorldWrap.of(this).nearestAlias(new Vec3(x, y, z), citadel$listenerPosition());
    }

    /** Nearest copy of a block position to the camera. */
    @Unique
    private BlockPos citadel$nearestToListener(BlockPos pos) {
        return WorldWrap.of(this).nearestAlias(pos, citadel$listenerPosition());
    }
}
