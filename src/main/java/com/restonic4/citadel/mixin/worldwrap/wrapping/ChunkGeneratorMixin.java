package com.restonic4.citadel.mixin.worldwrap.wrapping;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.mojang.datafixers.util.Pair;
import com.restonic4.citadel.core.worldwrap.wrapping.WorldWrap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.placement.RandomSpreadStructurePlacement;
import net.minecraft.world.level.levelgen.structure.placement.StructurePlacement;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * Locating a structure (the eye of ender, {@code /locate}) searches the plane around the origin,
 * but structures only exist inside the stored world, so one just across an edge was a world away
 * and one nearby was never in the searched area. Searches around the origin and around the copies
 * of it one world over, keeps the nearest, and returns it at the copy nearest the origin. To keep
 * that cheap:
 * Copies whose search area cannot reach the stored world are skipped, a search stops looking farther
 * than what was already found, and candidate chunks outside the stored world are never read.
 */
@Mixin(ChunkGenerator.class)
public class ChunkGeneratorMixin {
    @WrapMethod(method = "findNearestMapStructure(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/core/HolderSet;Lnet/minecraft/core/BlockPos;IZ)Lcom/mojang/datafixers/util/Pair;")
    private Pair<BlockPos, Holder<Structure>> citadel$locateThroughTheEdge(
            ServerLevel level,
            HolderSet<Structure> wantedStructures,
            BlockPos pos,
            int maxSearchRadius,
            boolean createReference,
            Operation<Pair<BlockPos, Holder<Structure>>> original
    ) {
        WorldWrap wrap = WorldWrap.of(level);
        if (!wrap.enabled()) {
            return original.call(level, wantedStructures, pos, maxSearchRadius, createReference);
        }

        int period = (int) wrap.blockSize();
        BlockPos canonical = wrap.block(pos);

        List<StructurePlacement> placements = new ArrayList<>();
        for (Holder<Structure> structure : wantedStructures) {
            placements.addAll(level.getChunkSource().getGeneratorState().getPlacementsForStructure(structure));
        }

        boolean spreadOnly = !placements.isEmpty() && placements.stream().allMatch(RandomSpreadStructurePlacement.class::isInstance);
        int minSpacing = Integer.MAX_VALUE;
        int maxSpacing = 1;
        if (spreadOnly) {
            for (StructurePlacement placement : placements) {
                int spacing = ((RandomSpreadStructurePlacement) placement).spacing();
                minSpacing = Math.min(minSpacing, spacing);
                maxSpacing = Math.max(maxSpacing, spacing);
            }
        }

        long reach = spreadOnly ? (long) maxSearchRadius * maxSpacing * 16 : Long.MAX_VALUE;
        List<Integer> xShifts = citadel$shifts(canonical.getX(), reach, period);
        List<Integer> zShifts = citadel$shifts(canonical.getZ(), reach, period);

        Pair<BlockPos, Holder<Structure>> nearest = null;
        double nearestDistance = Double.MAX_VALUE;
        int radius = maxSearchRadius;

        for (int shiftX : xShifts) {
            for (int shiftZ : zShifts) {
                BlockPos origin = new BlockPos(canonical.getX() + shiftX, pos.getY(), canonical.getZ() + shiftZ);
                Pair<BlockPos, Holder<Structure>> found = original.call(level, wantedStructures, origin, radius, createReference);
                if (found == null) continue;

                double distance = origin.distSqr(found.getFirst());
                if (distance < nearestDistance) {
                    nearestDistance = distance;
                    BlockPos nearOrigin = found.getFirst().offset(pos.getX() - origin.getX(), 0, pos.getZ() - origin.getZ());
                    nearest = Pair.of(nearOrigin, found.getSecond());
                    if (spreadOnly) {
                        radius = Math.min(maxSearchRadius, (int) (Math.sqrt(distance) / (minSpacing * 16.0)) + 1);
                    }
                }
            }
        }
        return nearest;
    }

    /** Structures only exist inside the stored world. A candidate chunk outside it would only cost a read from disk. */
    @WrapMethod(method = "getStructureGeneratingAt(Ljava/util/Set;Lnet/minecraft/world/level/LevelReader;Lnet/minecraft/world/level/StructureManager;ZLnet/minecraft/world/level/levelgen/structure/placement/StructurePlacement;Lnet/minecraft/world/level/ChunkPos;)Lcom/mojang/datafixers/util/Pair;")
    private static Pair<BlockPos, Holder<Structure>> citadel$onlyCandidatesInsideTheWorld(
            Set<Holder<Structure>> structures,
            LevelReader level,
            StructureManager structureManager,
            boolean createReference,
            StructurePlacement config,
            ChunkPos chunkTarget,
            Operation<Pair<BlockPos, Holder<Structure>>> original
    ) {
        WorldWrap wrap = WorldWrap.of(level);
        if (wrap.enabled() && !wrap.chunk(chunkTarget).equals(chunkTarget)) return null;
        return original.call(structures, level, structureManager, createReference, config, chunkTarget);
    }

    /** Shifts of the search origin, in blocks, none first, then a world up or down if the search area can reach past the edge. */
    @Unique
    private static List<Integer> citadel$shifts(int canonicalCoordinate, long reach, int period) {
        List<Integer> shifts = new ArrayList<>(3);
        shifts.add(0);
        if (canonicalCoordinate - reach < 0) {
            shifts.add(period);
        }
        if (canonicalCoordinate >= period - reach) {
            shifts.add(-period);
        }
        return shifts;
    }
}
