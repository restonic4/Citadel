package com.restonic4.citadel.core.worldwrap.worldgen;

import com.restonic4.citadel.core.worldwrap.wrapping.WorldWrap;

import java.util.function.Supplier;

/**
 * Moves the origin of the climate search for the world spawn to the center of a wrapped world.
 * The search itself is vanilla's, it runs as if the center were (0, 0), and only the coordinates it samples are shifted.
 */
public final class SpawnSearchCenter {
	private static final ThreadLocal<WorldWrap> ACTIVE = new ThreadLocal<>();

	/** Runs the search with its samples centred in the world. */
	public static <T> T around(WorldWrap wrap, Supplier<T> search) {
		WorldWrap previous = ACTIVE.get();
		ACTIVE.set(wrap);

		try {
			return search.get();
		} finally {
			if (previous == null) ACTIVE.remove();
			else ACTIVE.set(previous);
		}
	}

	/** The coordinate to sample for a coordinate of the search, folded into the world. */
	public static int sampled(int searchCoordinate) {
		WorldWrap wrap = ACTIVE.get();
		if (wrap == null || !wrap.enabled()) return searchCoordinate;

		return Math.floorMod(wrap.centerChunk() * 16 + searchCoordinate, (int) wrap.blockSize());
	}
}
