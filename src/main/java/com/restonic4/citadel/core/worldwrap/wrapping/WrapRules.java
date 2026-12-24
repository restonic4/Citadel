package com.restonic4.citadel.core.worldwrap.wrapping;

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
