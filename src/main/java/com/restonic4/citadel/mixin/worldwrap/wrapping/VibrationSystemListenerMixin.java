package com.restonic4.citadel.mixin.worldwrap.wrapping;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.restonic4.citadel.core.worldwrap.wrapping.WorldWrap;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.PositionSource;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.Optional;

/** Vibration listeners hear vibrations across an edge. */
@Mixin(targets = "net.minecraft.world.level.gameevent.vibrations.VibrationSystem$Listener")
public class VibrationSystemListenerMixin {
    /** Places the sensor at the copy nearest the vibration before the range check. */
    @WrapOperation(
            method = {"handleGameEvent", "forceScheduleVibration"},
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/gameevent/PositionSource;getPosition(Lnet/minecraft/world/level/Level;)Ljava/util/Optional;"),
            require = 2
    )
    private Optional<Vec3> citadel$listenerNearestToEvent(PositionSource source, Level level, Operation<Optional<Vec3>> original, @Local(argsOnly = true) Vec3 eventPos) {
        return original.call(source, level).map(listenerPos -> WorldWrap.of(level).nearestAlias(listenerPos, eventPos));
    }
}
