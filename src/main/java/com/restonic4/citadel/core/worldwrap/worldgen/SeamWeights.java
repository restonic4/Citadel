package com.restonic4.citadel.core.worldwrap.worldgen;

import com.restonic4.citadel.core.worldwrap.wrapping.WorldWrap;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.levelgen.synth.PerlinNoise;

/**
 * How two copies of a noise are mixed near the seam of the world. The weight is not a function of the distance to the
 * seam alone, or every border between the two copies (the biome borders above all) would be a straight line along the
 * seam. The distance is shifted by a smooth noise first. That noise is itself continuous across the seam,
 * so both sides of the seam give the same weights to the same two copies, and meet.
 */
public final class SeamWeights {
	/** Where the weights of the two copies are not yet shifted, half of it on each side of the seam. */
	private static final int BAND = WorldgenRules.BLEND_BAND_CHUNKS * 16;
	/** The farthest the shifted weights can reach from the seam. */
	private static final int EXTENT = WorldgenRules.BLEND_EXTENT_BLOCKS;
	private static final float WIGGLE_RATIO = (float) WorldgenRules.BLEND_WIGGLE_BLOCKS / BAND;

	/** The shift noise is mixed across the seam with straight weights over this distance. */
	private static final int FIELD_BAND = 64;
	private static final double WAVELENGTH = 160.0;
	private static final double FINE_WAVELENGTH = 55.0;
	private static final double FINE_WEIGHT = 0.4;
	private static final double FIELD_SCALE = 1.0 / (2.0 * PerlinNoise.STANDARD_DEVIATION);

	private final int period;
	private final PerlinNoise coarseX;
	private final PerlinNoise fineX;
	private final PerlinNoise coarseZ;
	private final PerlinNoise fineZ;

	public SeamWeights(WorldWrap wrap, RandomSource random) {
		this.period = (int) wrap.blockSize();
		this.coarseX = new PerlinNoise(random);
		this.fineX = new PerlinNoise(random);
		this.coarseZ = new PerlinNoise(random);
		this.fineZ = new PerlinNoise(random);
	}

	public int period() {
		return this.period;
	}

	/** +1 within reach of the low seam, -1 within reach of the high seam, 0 outside: a folded coordinate. */
	public int side(int folded) {
		return side(folded, EXTENT);
	}

	/** Weight of the own copy (before normalizing) on the x axis, for a folded position and its side from {@link #side}. */
	public float ownX(int cx, int cz, int side) {
		return ownWeight(cx, side, field(this.coarseX, this.fineX, cx, cz));
	}

	/** The same on the z axis. */
	public float ownZ(int cx, int cz, int side) {
		return ownWeight(cz, side, field(this.coarseZ, this.fineZ, cx, cz));
	}

	/** +1 within {@code extent} of the low seam, -1 within it of the high seam, 0 outside: a folded coordinate. */
	private int side(int folded, int extent) {
		if (folded < extent) return 1;
		if (folded >= this.period - extent) return -1;
		return 0;
	}

	/**
	 * Weight of the block's own copy before normalizing. The distance to the seam, in bands, is shifted by the
	 * perturbation first. One half at the seam, one once the shifted distance reaches a band. Both sides of the seam
	 * give the copy of the other side the weight this side gives to its own.
	 */
	private float ownWeight(int folded, int side, float perturbation) {
		double distance = side > 0 ? folded + 0.5 : folded + 0.5 - this.period;
		double shifted = Math.clamp(distance / BAND + WIGGLE_RATIO * perturbation, -1.0, 1.0);
		double magnitude = Math.abs(shifted);
		double smooth = Math.signum(shifted) * magnitude * magnitude * (3 - 2 * magnitude);
		double endCopy = 0.5 - 0.5 * smooth;
		return (float) (side > 0 ? 1.0 - endCopy : endCopy);
	}

	/** Keeps the strength of independent noises that are mixed with the weights {@code own} and {@code 1 - own}. */
	public static float norm(float own) {
		float other = 1f - own;
		return (float) (1.0 / Math.sqrt(own * own + other * other));
	}

	private static float rawField(PerlinNoise coarse, PerlinNoise fine, int x, int z) {
		double value = coarse.get(x / WAVELENGTH, z / WAVELENGTH) + FINE_WEIGHT * fine.get(x / FINE_WAVELENGTH, z / FINE_WAVELENGTH);
		return (float) Math.clamp(value * FIELD_SCALE, -1.0, 1.0);
	}

	/** The shift noise at a folded position, mixed with its copy across the seam by straight weights so that it is continuous there. */
	private float field(PerlinNoise coarse, PerlinNoise fine, int cx, int cz) {
		int sideX = side(cx, FIELD_BAND);
		int sideZ = side(cz, FIELD_BAND);
		if (sideX == 0 && sideZ == 0) return rawField(coarse, fine, cx, cz);

		float ownX = 1f;
		float otherX = 0f;
		if (sideX != 0) {
			float own = straightWeight(cx);
			float norm = norm(own);
			ownX = own * norm;
			otherX = (1f - own) * norm;
		}
		float ownZ = 1f;
		float otherZ = 0f;
		if (sideZ != 0) {
			float own = straightWeight(cz);
			float norm = norm(own);
			ownZ = own * norm;
			otherZ = (1f - own) * norm;
		}

		float value = ownX * ownZ * rawField(coarse, fine, cx, cz);
		if (sideX != 0) value += otherX * ownZ * rawField(coarse, fine, cx + sideX * this.period, cz);
		if (sideZ != 0) value += ownX * otherZ * rawField(coarse, fine, cx, cz + sideZ * this.period);
		if (sideX != 0 && sideZ != 0) value += otherX * otherZ * rawField(coarse, fine, cx + sideX * this.period, cz + sideZ * this.period);
		return Math.clamp(value, -1f, 1f);
	}

	private float straightWeight(int folded) {
		double distance = Math.min(folded + 0.5, this.period - folded - 0.5);
		if (distance >= FIELD_BAND) return 1f;
		double t = distance / FIELD_BAND;
		return (float) (0.5 + 0.5 * t * t * (3 - 2 * t));
	}
}
