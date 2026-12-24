package com.restonic4.citadel.mixin.worldwrap.wrapping;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.restonic4.citadel.core.worldwrap.wrapping.PoiRecordView;
import com.restonic4.citadel.core.worldwrap.wrapping.WorldWrap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.SectionPos;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.minecraft.world.entity.ai.village.poi.PoiRecord;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;
import java.util.stream.Stream;

/**
 * Points of interest are stored under canonical positions, and every search goes through {@code getInSquare},
 * so it is made to search every copy of the area and to hand the records back at the copy nearest the one asking.
 */
@Mixin(PoiManager.class)
public abstract class PoiManagerMixin {
    /** A point of interest is registered at its canonical position. */
    @ModifyVariable(
            method = "add(Lnet/minecraft/core/BlockPos;Lnet/minecraft/core/Holder;)Lnet/minecraft/world/entity/ai/village/poi/PoiRecord;",
            at = @At("HEAD"),
            argsOnly = true,
            name = "pos"
    )
    private BlockPos citadel$registerAtCanonicalPos(BlockPos pos) {
        return WorldWrap.of(this).block(pos);
    }

    /**
     * Runs the search around each copy of the center that overlaps the stored world.
     * A record found around a shifted center is returned as a view at the position nearest the real center,
     * so every caller's raw distances, sorting and pathing see it where it is, not a world away.
     */
    @WrapMethod(method = "getInSquare(Ljava/util/function/Predicate;Lnet/minecraft/core/BlockPos;ILnet/minecraft/world/entity/ai/village/poi/PoiManager$Occupancy;)Ljava/util/stream/Stream;")
    private Stream<PoiRecord> citadel$searchThroughTheEdge(
            Predicate<Holder<PoiType>> predicate,
            BlockPos center,
            int radius,
            PoiManager.Occupancy occupancy,
            Operation<Stream<PoiRecord>> original
    ) {
        WorldWrap wrap = WorldWrap.of(this);
        if (!wrap.enabled()) {
            return original.call(predicate, center, radius, occupancy);
        }

        int period = (int) wrap.blockSize();
        BlockPos canonical = wrap.block(center);
        List<Integer> xShifts = citadel$shifts(canonical.getX(), radius, period);
        List<Integer> zShifts = citadel$shifts(canonical.getZ(), radius, period);

        Stream<PoiRecord> result = Stream.empty();
        for (int shiftX : xShifts) {
            for (int shiftZ : zShifts) {
                BlockPos shifted = new BlockPos(canonical.getX() + shiftX, center.getY(), canonical.getZ() + shiftZ);
                int offsetX = shifted.getX() - center.getX();
                int offsetZ = shifted.getZ() - center.getZ();
                Stream<PoiRecord> part = original.call(predicate, shifted, radius, occupancy);
                result = Stream.concat(result, offsetX == 0 && offsetZ == 0 ? part : part.map(record -> citadel$viewOf(record, offsetX, offsetZ)));
            }
        }
        return result;
    }

    /** Distance to a village is stored per canonical section. */
    @WrapMethod(method = "sectionsToVillage(Lnet/minecraft/core/SectionPos;)I")
    private int citadel$villageDistanceOfCanonicalSection(SectionPos sectionPos, Operation<Integer> original) {
        return original.call(SectionPos.of(WorldWrap.of(this).section(sectionPos.asLong())));
    }

    /** Shifts of the center, in blocks, none, plus a world up or down when the square pokes out of the stored world. */
    @Unique
    private static List<Integer> citadel$shifts(int canonicalCoordinate, int radius, int period) {
        List<Integer> shifts = new ArrayList<>(3);
        shifts.add(0);
        if (canonicalCoordinate - radius < 0) {
            shifts.add(period);
        }
        if (canonicalCoordinate + radius >= period) {
            shifts.add(-period);
        }
        return shifts;
    }

    @Unique
    private static PoiRecord citadel$viewOf(PoiRecord source, int offsetX, int offsetZ) {
        PoiRecord view = new PoiRecord(source.getPos().offset(-offsetX, 0, -offsetZ), source.getPoiType(), () -> {});
        ((PoiRecordView) view).citadel$bindSource(source);
        return view;
    }
}
