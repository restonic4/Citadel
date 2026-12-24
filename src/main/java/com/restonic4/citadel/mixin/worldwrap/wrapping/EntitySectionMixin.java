package com.restonic4.citadel.mixin.worldwrap.wrapping;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.restonic4.citadel.core.worldwrap.wrapping.WorldWrap;
import com.restonic4.citadel.core.worldwrap.wrapping.WrapAware;
import net.minecraft.world.level.entity.EntitySection;
import net.minecraft.world.phys.AABB;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

/** Entity queries match boxes through the world edge. */
@Mixin(EntitySection.class)
public class EntitySectionMixin implements WrapAware {
    @Unique private WorldWrap citadel$wrap = WorldWrap.OFF;

    @Override
    public WorldWrap citadel$wrap() {
        return this.citadel$wrap;
    }

    @Override
    public void citadel$bindWrap(WorldWrap wrap) {
        this.citadel$wrap = wrap;
    }

    /**
     * In both {@code getEntities} overloads, a box also matches if it overlaps the query modulo the
     * world size, so an entity just across an edge is found.
     */
    @WrapOperation(
            method = {
                    "getEntities(Lnet/minecraft/world/phys/AABB;Lnet/minecraft/util/AbortableIterationConsumer;)Lnet/minecraft/util/Continuation;",
                    "getEntities(Lnet/minecraft/world/level/entity/EntityTypeTest;Lnet/minecraft/world/phys/AABB;Lnet/minecraft/util/AbortableIterationConsumer;)Lnet/minecraft/util/Continuation;"
            },
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/phys/AABB;intersects(Lnet/minecraft/world/phys/AABB;)Z"),
            require = 2
    )
    private boolean citadel$intersectsAcrossTheSeam(AABB entityBox, AABB aabb, Operation<Boolean> original) {
        return original.call(entityBox, aabb) || this.citadel$wrap.overlapsOnTorus(entityBox, aabb);
    }
}
