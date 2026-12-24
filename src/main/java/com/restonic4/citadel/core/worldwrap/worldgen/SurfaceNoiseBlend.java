package com.restonic4.citadel.core.worldwrap.worldgen;

/**
 * Noises that are read directly by block position (icebergs, badlands pillars, the surface layers) instead of through the
 * density function graph, blended across the seam with the same weights as the graph's noises.
 */
public final class SurfaceNoiseBlend {
	/** The value of a noise at a block position. */
	@FunctionalInterface
	public interface BlockSource {
		float at(int x, int z);
	}

	/** A read of a noise with the arguments the caller computed for a block position. */
	@FunctionalInterface
	public interface NoiseCall {
		float get(double a, double b, double c);
	}

	/**
	 * A noise read at {@code (a, b, c)}, which the caller computed from the block position {@code (x, z)} (a from x, c from z,
	 * scaled or not), blended across the seam. The scale of each axis is recovered from the arguments, at a block where it
	 * cannot be (both coordinates zero) the read is left as it is.
	 */
	public static float readNoise(SeamWeights weights, int x, int z, double a, double b, double c, NoiseCall call) {
		double scaleX = x != 0 ? a / x : (z != 0 ? c / z : Double.NaN);
		double scaleZ = z != 0 ? c / z : (x != 0 ? a / x : Double.NaN);
		if (Double.isNaN(scaleX) || Double.isNaN(scaleZ)) return call.get(a, b, c);
		return blend(weights, x, z, (blockX, blockZ) -> call.get(scaleX * blockX, b, scaleZ * blockZ));
	}

	/** The source at a block, mixed with the same source at its alias on the other side of the seam. */
	public static float blend(SeamWeights weights, int x, int z, BlockSource source) {
		int period = weights.period();
		int cx = Math.floorMod(x, period);
		int cz = Math.floorMod(z, period);
		int sideX = weights.side(cx);
		int sideZ = weights.side(cz);
		if (sideX == 0 && sideZ == 0) return source.at(cx, cz);

		float ownX = 1f;
		float otherX = 0f;
		if (sideX != 0) {
			float own = weights.ownX(cx, cz, sideX);
			if (own < 1f) {
				float norm = SeamWeights.norm(own);
				ownX = own * norm;
				otherX = (1f - own) * norm;
			} else {
				sideX = 0;
			}
		}
		float ownZ = 1f;
		float otherZ = 0f;
		if (sideZ != 0) {
			float own = weights.ownZ(cx, cz, sideZ);
			if (own < 1f) {
				float norm = SeamWeights.norm(own);
				ownZ = own * norm;
				otherZ = (1f - own) * norm;
			} else {
				sideZ = 0;
			}
		}

		float value = 0f;
		if (ownX * ownZ > 0f) value += ownX * ownZ * source.at(cx, cz);
		if (sideX != 0) value += otherX * ownZ * source.at(cx + sideX * period, cz);
		if (sideZ != 0) value += ownX * otherZ * source.at(cx, cz + sideZ * period);
		if (sideX != 0 && sideZ != 0) value += otherX * otherZ * source.at(cx + sideX * period, cz + sideZ * period);
		return value;
	}
}
