package com.restonic4.citadel.core.worldwrap.worldgen;

import com.restonic4.citadel.core.worldwrap.wrapping.WorldWrap;

/** Settings of the generation across the seam of a wrapped world. The same in every world. */
public final class WorldgenRules {
	/** The weights of the two sides of the seam are not shifted within half of this distance, in chunks. */
	public static final int BLEND_BAND_CHUNKS = 9;

	/** How far noise shifts those weights, in blocks, so that borders between the two sides are not straight lines. */
	public static final int BLEND_WIGGLE_BLOCKS = 72;

	/** The farthest from the seam the blend reaches, in blocks. */
	public static final int BLEND_EXTENT_BLOCKS = BLEND_BAND_CHUNKS * 16 + BLEND_WIGGLE_BLOCKS;

	/** The blend zones of the two seams of an axis must not overlap. */
	public static final int MIN_BLEND_SIZE_CHUNKS = 2 * ((BLEND_EXTENT_BLOCKS + 15) / 16);

	/** A structure is only generated if it stays this far from the seam. Covers the reach of the terrain adaptation around it. */
	public static final int STRUCTURE_MARGIN_BLOCKS = 16;

	/** Whether the terrain of this wrap is blended across the seam. */
	public static boolean blends(WorldWrap wrap) {
		return wrap.enabled() && wrap.sizeChunks() >= MIN_BLEND_SIZE_CHUNKS;
	}
}
