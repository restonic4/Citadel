package com.restonic4.citadel.core.worldwrap;

import com.restonic4.citadel.Citadel;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;

import java.util.Map;

/** Which dimension wraps, and at what size. A size of 0 means the dimension does not wrap. */
public final class WrapRules {
	/** Aliases of a canonical section must still fit the 22-bit packed section coordinates (2^21 chunks). */
	public static final int MAX_SIZE_CHUNKS = 1 << 20;

	public static final int DEFAULT_SIZE_CHUNKS = 797267;

	/** The weights of the two sides of the seam are not shifted within half of this distance, in chunks. The same in every world. */
	public static final int BLEND_BAND_CHUNKS = 9;

	/** How far noise shifts those weights, in blocks, so that borders between the two sides are not straight lines. */
	public static final int BLEND_WIGGLE_BLOCKS = 72;

	/** The farthest from the seam the blend reaches, in blocks. */
	public static final int BLEND_EXTENT_BLOCKS = BLEND_BAND_CHUNKS * 16 + BLEND_WIGGLE_BLOCKS;

	/** The blend zones of the two seams of an axis must not overlap. */
	public static final int MIN_SIZE_CHUNKS = 2 * ((BLEND_EXTENT_BLOCKS + 15) / 16);

	/** A structure is only generated if it stays this far from the seam. Covers the reach of the terrain adaptation around it. */
	public static final int STRUCTURE_MARGIN_BLOCKS = 16;

	public static final ResourceKey<Level> OVERWORLD_N28 = ResourceKey.create(Registries.DIMENSION, Citadel.id("overworld_n28"));
	public static final ResourceKey<Level> OVERWORLD_N32 = ResourceKey.create(Registries.DIMENSION, Citadel.id("overworld_n32"));

	private static final Map<ResourceKey<Level>, Integer> SIZES = Map.of(
		Level.NETHER, 0,
		Level.END, 0,
		OVERWORLD_N28, 28,
		OVERWORLD_N32, 32
	);

	public static int sizeChunks(ResourceKey<Level> dimension) {
		return SIZES.getOrDefault(dimension, DEFAULT_SIZE_CHUNKS);
	}
}
