package com.restonic4.citadel.mixin.worldwrap.wrapping;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.restonic4.citadel.core.worldwrap.wrapping.ClientWrap;
import com.restonic4.citadel.core.worldwrap.wrapping.WorldWrap;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.resources.sounds.TickableSoundInstance;
import net.minecraft.client.sounds.SoundEngine;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Client audio keeps one continuous frame, the listener never jumps when the player folds, and sounds are placed at the copy nearest the listener.
 */
@Mixin(SoundEngine.class)
public class SoundEngineMixin {
    @Unique private Level citadel$lastLevel;
    @Unique private Vec3 citadel$lastListener;
    @Unique private double citadel$offsetX;
    @Unique private double citadel$offsetZ;

    /**
     * Tracks fold sized jumps of the camera and returns the listener position minus the accumulated
     * offset, so sounds already playing keep their place.
     */
    @WrapOperation(
            method = "updateSource(Lnet/minecraft/client/Camera;)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Camera;position()Lnet/minecraft/world/phys/Vec3;"),
            require = 1
    )
    private Vec3 citadel$continuousListener(Camera camera, Operation<Vec3> original) {
        Vec3 position = original.call(camera);

        Level level = Minecraft.getInstance().level;
        if (level != this.citadel$lastLevel) {
            this.citadel$lastLevel = level;
            this.citadel$lastListener = null;
            this.citadel$offsetX = 0;
            this.citadel$offsetZ = 0;
        }

        WorldWrap wrap = WorldWrap.of(level);
        if (!wrap.enabled()) return position;

        if (this.citadel$lastListener != null) {
            double period = wrap.blockSize();
            this.citadel$offsetX += period * Math.rint((position.x - this.citadel$lastListener.x) / period);
            this.citadel$offsetZ += period * Math.rint((position.z - this.citadel$lastListener.z) / period);
        }
        this.citadel$lastListener = position;
        return new Vec3(position.x - this.citadel$offsetX, position.y, position.z - this.citadel$offsetZ);
    }

    /** Initial x of a sound, nearest the listener and in the continuous frame. */
    @WrapOperation(
            method = "play(Lnet/minecraft/client/resources/sounds/SoundInstance;)Lnet/minecraft/client/sounds/SoundEngine$PlayResult;",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/resources/sounds/SoundInstance;getX()D"),
            require = 1
    )
    private double citadel$playX(SoundInstance sound, Operation<Double> original) {
        return this.citadel$audioX(sound.isRelative(), original.call(sound));
    }

    /** Initial z of a sound, nearest the listener and in the continuous frame. */
    @WrapOperation(
            method = "play(Lnet/minecraft/client/resources/sounds/SoundInstance;)Lnet/minecraft/client/sounds/SoundEngine$PlayResult;",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/resources/sounds/SoundInstance;getZ()D"),
            require = 1
    )
    private double citadel$playZ(SoundInstance sound, Operation<Double> original) {
        return this.citadel$audioZ(sound.isRelative(), original.call(sound));
    }

    /** Updated x of a moving sound, nearest the listener and in the continuous frame. */
    @WrapOperation(
            method = "tickInGameSound()V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/resources/sounds/TickableSoundInstance;getX()D"),
            require = 1
    )
    private double citadel$tickX(TickableSoundInstance sound, Operation<Double> original) {
        return this.citadel$audioX(sound.isRelative(), original.call(sound));
    }

    /** Updated z of a moving sound, nearest the listener and in the continuous frame. */
    @WrapOperation(
            method = "tickInGameSound()V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/resources/sounds/TickableSoundInstance;getZ()D"),
            require = 1
    )
    private double citadel$tickZ(TickableSoundInstance sound, Operation<Double> original) {
        return this.citadel$audioZ(sound.isRelative(), original.call(sound));
    }

    /** Maps a sound x into the audio frame, listener relative sounds are left alone. */
    @Unique
    private double citadel$audioX(boolean relative, double x) {
        if (relative || this.citadel$lastListener == null) return x;
        return ClientWrap.current().nearestAliasCoordinate(x, this.citadel$lastListener.x) - this.citadel$offsetX;
    }

    /** Maps a sound z into the audio frame, listener relative sounds are left alone. */
    @Unique
    private double citadel$audioZ(boolean relative, double z) {
        if (relative || this.citadel$lastListener == null) return z;
        return ClientWrap.current().nearestAliasCoordinate(z, this.citadel$lastListener.z) - this.citadel$offsetZ;
    }
}
