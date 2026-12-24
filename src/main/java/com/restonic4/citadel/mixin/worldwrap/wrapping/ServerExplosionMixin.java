package com.restonic4.citadel.mixin.worldwrap.wrapping;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.restonic4.citadel.core.worldwrap.wrapping.WorldWrap;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ServerExplosion;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

/** Explosions reach entities on the other side of an edge, and push them away from the blast. */
@Mixin(ServerExplosion.class)
public class ServerExplosionMixin {
    @Shadow @Final private ServerLevel level;

    /**
     * The exposure test casts rays from points of the entity's box to the blast center. With the box
     * a world away the rays crossed the whole world and found it fully shielded. Uses the copy of the box nearest the blast.
     */
    @WrapOperation(
            method = "getSeenPercent",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;getBoundingBox()Lnet/minecraft/world/phys/AABB;"),
            require = 1
    )
    private static AABB citadel$boxNearestToBlast(Entity entity, Operation<AABB> original, @Local(argsOnly = true, name = "center") Vec3 center) {
        return WorldWrap.of(entity).nearestCopy(original.call(entity), center);
    }

    /** The push direction points away from the nearest copy of the blast, not along the long way round. */
    @WrapOperation(
            method = "hurtEntities",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/phys/Vec3;subtract(Lnet/minecraft/world/phys/Vec3;)Lnet/minecraft/world/phys/Vec3;"),
            require = 1
    )
    private Vec3 citadel$pushAwayFromNearestBlast(Vec3 entityOrigin, Vec3 vec, Operation<Vec3> original) {
        return original.call(WorldWrap.of(this.level).nearestAlias(entityOrigin, vec), vec);
    }
}
