package com.restonic4.citadel.mixin.worldwrap.wrapping;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.restonic4.citadel.core.worldwrap.wrapping.WorldWrap;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Keeps the client camera continuous when the server folds the player. The render grid is keyed by
 * real section coordinates, so a camera jump of a whole world would mesh everything again.
 */
@Mixin(Camera.class)
public abstract class CameraMixin {
    @Unique private static final double CITADEL$FOLD_TOLERANCE = 4.0;

    @Shadow private Vec3 position;

    @Shadow protected abstract void setPosition(double x, double y, double z);

    @Unique private Level citadel$lastLevel;
    @Unique private Vec3 citadel$lastRawPosition;
    @Unique private double citadel$offsetX;
    @Unique private double citadel$offsetZ;

    /**
     * After the camera is placed on its entity, detects a frame-to-frame jump of almost exactly a
     * whole number of worlds (the server's fold teleport) and accumulates the opposite offset.
     * Everything after this point in {@code Camera.update} sees the continuous position.
     */
    @WrapOperation(
            method = "update(Lnet/minecraft/client/DeltaTracker;)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Camera;alignWithEntity(F)V"),
            require = 1
    )
    private void citadel$continuousCamera(Camera camera, float partialTicks, Operation<Void> original) {
        original.call(camera, partialTicks);

        Level level = Minecraft.getInstance().level;
        if (level != this.citadel$lastLevel) {
            this.citadel$lastLevel = level;
            this.citadel$lastRawPosition = null;
            this.citadel$offsetX = 0;
            this.citadel$offsetZ = 0;
        }

        WorldWrap wrap = WorldWrap.of(level);
        if (!wrap.enabled()) return;

        Vec3 raw = this.position;
        if (this.citadel$lastRawPosition != null) {
            double period = wrap.blockSize();
            this.citadel$offsetX -= citadel$foldJump(raw.x - this.citadel$lastRawPosition.x, period);
            this.citadel$offsetZ -= citadel$foldJump(raw.z - this.citadel$lastRawPosition.z, period);
        }
        this.citadel$lastRawPosition = raw;

        if (this.citadel$offsetX != 0 || this.citadel$offsetZ != 0) {
            this.setPosition(raw.x + this.citadel$offsetX, raw.y, raw.z + this.citadel$offsetZ);
        }
    }

    /**
     * Returns the whole world multiple, in blocks, if {@code jump} is within the tolerance of one, else 0, so real teleports are not absorbed.
     */
    @Unique
    private static double citadel$foldJump(double jump, double period) {
        double worlds = Math.rint(jump / period);
        if (worlds != 0 && Math.abs(jump - worlds * period) < CITADEL$FOLD_TOLERANCE) return worlds * period;
        return 0;
    }
}
