package com.restonic4.citadel.mixin.worldwrap.worldgen;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.restonic4.citadel.core.worldwrap.wrapping.WorldWrap;
import com.restonic4.citadel.core.worldwrap.worldgen.WorldgenRules;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.biome.Climate;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;
import org.spongepowered.asm.mixin.Mixin;

import java.util.function.Predicate;

/**
 * A structure is built from coordinates in the stored world, so one that crosses the seam would have half of
 * its pieces outside every chunk, and its terrain adaptation would stop at the seam. A structure that
 * would reach the seam, or come within {@link WorldgenRules#STRUCTURE_MARGIN_BLOCKS} of it, is not generated.
 */
@Mixin(Structure.class)
public class StructureMixin {
    @WrapMethod(
            method = "generate(Lnet/minecraft/core/Holder;Lnet/minecraft/resources/ResourceKey;Lnet/minecraft/core/HolderGetter$Provider;Lnet/minecraft/world/level/chunk/ChunkGenerator;Lnet/minecraft/world/level/biome/BiomeSource;Lnet/minecraft/world/level/biome/Climate$Sampler;Lnet/minecraft/world/level/levelgen/RandomState;Lnet/minecraft/world/level/levelgen/structure/templatesystem/StructureTemplateManager;JLnet/minecraft/world/level/ChunkPos;Lnet/minecraft/world/level/LevelHeightAccessor;Ljava/util/function/Predicate;)Lnet/minecraft/world/level/levelgen/structure/StructureStart;",
            require = 1
    )
    private StructureStart citadel$keepAwayFromSeam(
            Holder<Structure> selected,
            ResourceKey<Level> dimension,
            HolderGetter.Provider registryAccess,
            ChunkGenerator chunkGenerator,
            BiomeSource biomeSource,
            Climate.Sampler climateSampler,
            RandomState randomState,
            StructureTemplateManager structureTemplateManager,
            long seed,
            ChunkPos sourceChunkPos,
            LevelHeightAccessor heightAccessor,
            Predicate<Holder<Biome>> validBiome,
            Operation<StructureStart> original
    ) {
        StructureStart start = original.call(selected, dimension, registryAccess, chunkGenerator, biomeSource, climateSampler, randomState, structureTemplateManager, seed, sourceChunkPos, heightAccessor, validBiome);
        WorldWrap wrap = WorldWrap.forDimension(dimension, registryAccess);
        if (start == null || !wrap.enabled()) return start;

        BoundingBox box = start.getBoundingBox().inflatedBy(WorldgenRules.STRUCTURE_MARGIN_BLOCKS);
        int size = (int) wrap.blockSize();
        boolean insideWorld = box.minX() >= 0 && box.minZ() >= 0 && box.maxX() < size && box.maxZ() < size;
        return insideWorld ? start : null;
    }
}
