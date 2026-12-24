package com.restonic4.citadel.mixin.worldwrap.wrapping;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.restonic4.citadel.core.worldwrap.wrapping.WorldWrap;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.VibrationSignalParticle;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.PositionSource;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.Optional;

/** The particle that travels from a vibration to the sensor. */
@Mixin(VibrationSignalParticle.class)
public class VibrationSignalParticleMixin {
    /**
     * The particle flies toward the copy of the sensor nearest to it, not the canonical position
     * that may be a world away.
     */
    @WrapOperation(
            method = {"<init>", "tick"},
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/gameevent/PositionSource;getPosition(Lnet/minecraft/world/level/Level;)Ljava/util/Optional;"),
            require = 2
    )
    private Optional<Vec3> citadel$targetNearestToParticle(PositionSource target, Level level, Operation<Optional<Vec3>> original) {
        Particle self = (Particle) (Object) this;
        Vec3 particlePosition = self.getBoundingBox().getCenter();
        return original.call(target, level).map(targetPosition -> WorldWrap.of(level).nearestAlias(targetPosition, particlePosition));
    }
}
