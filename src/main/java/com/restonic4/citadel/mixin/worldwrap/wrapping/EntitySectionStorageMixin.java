package com.restonic4.citadel.mixin.worldwrap.wrapping;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.restonic4.citadel.core.worldwrap.wrapping.WorldWrap;
import com.restonic4.citadel.core.worldwrap.wrapping.WrapAware;
import net.minecraft.util.AbortableIterationConsumer;
import net.minecraft.util.Continuation;
import net.minecraft.world.level.entity.EntityAccess;
import net.minecraft.world.level.entity.EntitySection;
import net.minecraft.world.level.entity.EntitySectionStorage;
import net.minecraft.world.phys.AABB;
import org.spongepowered.asm.mixin.Mixin;

import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Set;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Entity section storage is canonical, entities live in canonical sections and queries that cross an edge are folded.
 */
@Mixin(EntitySectionStorage.class)
public class EntitySectionStorageMixin<T extends EntityAccess> implements WrapAware {
    @Unique private WorldWrap citadel$wrap = WorldWrap.OFF;

    @Override
    public WorldWrap citadel$wrap() {
        return this.citadel$wrap;
    }

    @Override
    public void citadel$bindWrap(WorldWrap wrap) {
        this.citadel$wrap = wrap;
    }

    /** Sections are created here and nowhere else, each one is handed the wrap of this storage. */
    @ModifyReturnValue(method = "createSection(J)Lnet/minecraft/world/level/entity/EntitySection;", at = @At("RETURN"), require = 1)
    private EntitySection<T> citadel$bindSection(EntitySection<T> section) {
        ((WrapAware) section).citadel$bindWrap(this.citadel$wrap);
        return section;
    }

    /**
     * Splits a query box that leaves [0, N*16) into canonical pieces and visits each section once,
     * aborting early when the consumer asks. Entities live in canonical sections only, so an
     * unfolded box would find nothing on the far side.
     */
    @WrapMethod(method = "forEachAccessibleNonEmptySection(Lnet/minecraft/world/phys/AABB;Lnet/minecraft/util/AbortableIterationConsumer;)V")
    private void citadel$visitSectionsAcrossTheSeam(
            AABB bb,
            AbortableIterationConsumer<EntitySection<T>> output,
            Operation<Void> original
    ) {
        if (!this.citadel$wrap.enabled()) {
            original.call(bb, output);
            return;
        }

        double period = this.citadel$wrap.blockSize();
        double grace = EntitySectionStorage.CHONKY_ENTITY_SEARCH_GRACE;
        double minX = bb.minX - grace;
        double maxX = bb.maxX + grace;
        double minZ = bb.minZ - grace;
        double maxZ = bb.maxZ + grace;

        if (minX >= 0 && maxX <= period && minZ >= 0 && maxZ <= period) {
            original.call(bb, output);
            return;
        }

        double[][] xPieces = citadel$pieces(minX, maxX, period);
        double[][] zPieces = citadel$pieces(minZ, maxZ, period);

        Set<EntitySection<T>> visited = Collections.newSetFromMap(new IdentityHashMap<>());
        boolean[] aborted = {false};
        AbortableIterationConsumer<EntitySection<T>> visitOnce = section -> {
            if (aborted[0]) {
                return Continuation.ABORT;
            }
            if (!visited.add(section)) {
                return Continuation.CONTINUE;
            }
            Continuation result = output.accept(section);
            if (result.shouldAbort()) {
                aborted[0] = true;
            }
            return result;
        };

        for (double[] x : xPieces) {
            for (double[] z : zPieces) {
                if (aborted[0]) {
                    return;
                }
                original.call(new AABB(x[0], bb.minY, z[0], x[1], bb.maxY, z[1]), visitOnce);
            }
        }
    }

    /** Entity sections are keyed canonically. */
    @WrapMethod(method = "getOrCreateSection(J)Lnet/minecraft/world/level/entity/EntitySection;")
    private EntitySection<T> citadel$foldGetOrCreate(long key, Operation<EntitySection<T>> original) {
        return original.call(this.citadel$wrap.section(key));
    }

    /** Entity sections are keyed canonically. */
    @WrapMethod(method = "getSection(J)Lnet/minecraft/world/level/entity/EntitySection;")
    private EntitySection<T> citadel$foldGetSection(long key, Operation<EntitySection<T>> original) {
        return original.call(this.citadel$wrap.section(key));
    }

    /** Entity sections are keyed canonically. */
    @WrapMethod(method = "remove(J)V")
    private void citadel$foldRemove(long sectionKey, Operation<Void> original) {
        original.call(this.citadel$wrap.section(sectionKey));
    }

    /**
     * Folds the interval [min, max] into one or two canonical intervals (the whole world if it is wider than the world).
     */
    @Unique
    private static double[][] citadel$pieces(double min, double max, double period) {
        if (max - min >= period) {
            return new double[][]{{0, period}};
        }
        double start = min - period * Math.floor(min / period);
        double end = start + (max - min);
        if (end <= period) {
            return new double[][]{{start, end}};
        }
        return new double[][]{{start, period}, {0, end - period}};
    }
}
