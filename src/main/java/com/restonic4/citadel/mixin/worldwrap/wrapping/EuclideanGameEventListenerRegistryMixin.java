package com.restonic4.citadel.mixin.worldwrap.wrapping;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.restonic4.citadel.core.worldwrap.wrapping.WorldWrap;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.EuclideanGameEventListenerRegistry;
import net.minecraft.world.level.gameevent.PositionSource;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.Optional;

/** Game event listeners hear events across an edge. */
@Mixin(EuclideanGameEventListenerRegistry.class)
public class EuclideanGameEventListenerRegistryMixin {
    /** Places the listener at the copy nearest the event before the range check. */
    @WrapOperation(
            method = "getPostableListenerPosition",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/gameevent/PositionSource;getPosition(Lnet/minecraft/world/level/Level;)Ljava/util/Optional;"),
            require = 1
    )
    private static Optional<Vec3> citadel$listenerNearestToEvent(PositionSource source, Level level, Operation<Optional<Vec3>> original, @Local(argsOnly = true, name = "sourcePosition") Vec3 eventPos) {
        return original.call(source, level).map(listenerPos -> WorldWrap.of(level).nearestAlias(listenerPos, eventPos));
    }
}
