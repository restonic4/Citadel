package com.restonic4.citadel.core.worldwrap.worldgen;

import com.restonic4.citadel.core.worldwrap.wrapping.WorldWrap;
import com.restonic4.citadel.Citadel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.levelgen.densityfunction.DensityBuffer;
import net.minecraft.world.level.levelgen.densityfunction.DensityFunction;
import net.minecraft.world.level.levelgen.densityfunction.DensitySampler;
import net.minecraft.world.level.levelgen.densityfunction.DensityVolume;
import net.minecraft.world.level.levelgen.densityfunction.SamplerContext;
import net.minecraft.world.level.levelgen.densityfunction.ScopedDensityBuffer;
import org.jspecify.annotations.NonNull;

/**
 * Wraps a source of noise (a leaf of the density function graph, not a finished density).
 * <p>
 * The stored world glues its last block to its first, which are unrelated places of the infinite noise
 * plane. Near the seam this takes the noise at the block and at its alias on the other side of the seam
 * and mixes them. The two noises are independent.
 * <p>
 * The weights are {@link SeamWeights}, shifted by a noise that is different for every leaf.
 * <p>
 * It has to be the noise that is mixed. The values downstream (splines, clamps, the squeeze at the end of the
 * terrain) are not linear, so mixing finished terrain densities gives nothing like a terrain.
 */
public final class SeamBlendSampler implements DensitySampler {
	private final DensitySampler inner;
	private final SeamWeights weights;
	private final int period;

	public SeamBlendSampler(DensitySampler inner, WorldWrap wrap, RandomSource random) {
		this.inner = inner;
		this.weights = new SeamWeights(wrap, random);
		this.period = this.weights.period();
	}

	/**
	 * The sampler of a noise leaf, blended across the seam of the context's level. Unchanged where nothing wraps.
	 * The key tells the leaves apart and must be the same in every run (it seeds the shift of the weights).
	 */
	public static DensitySampler ofLeaf(DensitySampler sampler, DensityFunction.CompileContext context, String key) {
		WorldWrap wrap = WorldWrap.of(context);
		if (!WorldgenRules.blends(wrap)) return sampler;
		return new SeamBlendSampler(sampler, wrap, context.createRandom(Citadel.id("seam/" + Integer.toHexString(key.hashCode()))));
	}

	@Override
	public float sampleValue(@NonNull SamplerContext context, int x, int y, int z) {
		int cx = Math.floorMod(x, this.period);
		int cz = Math.floorMod(z, this.period);
		int sideX = this.weights.side(cx);
		int sideZ = this.weights.side(cz);
		if (sideX == 0 && sideZ == 0) return this.inner.sampleValue(context, cx, y, cz);

		float ownX = 1f;
		float otherX = 0f;
		if (sideX != 0) {
			float own = this.weights.ownX(cx, cz, sideX);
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
			float own = this.weights.ownZ(cx, cz, sideZ);
			if (own < 1f) {
				float norm = SeamWeights.norm(own);
				ownZ = own * norm;
				otherZ = (1f - own) * norm;
			} else {
				sideZ = 0;
			}
		}

		float value = 0f;
		if (ownX * ownZ > 0f) value += ownX * ownZ * this.inner.sampleValue(context, cx, y, cz);
		if (sideX != 0) value += otherX * ownZ * this.inner.sampleValue(context, cx + sideX * this.period, y, cz);
		if (sideZ != 0) value += ownX * otherZ * this.inner.sampleValue(context, cx, y, cz + sideZ * this.period);
		if (sideX != 0 && sideZ != 0) value += otherX * otherZ * this.inner.sampleValue(context, cx + sideX * this.period, y, cz + sideZ * this.period);
		return value;
	}

	@Override
	public void sampleVolume(@NonNull SamplerContext context, @NonNull DensityBuffer buffer, DensityVolume volume) {
		int lastX = volume.blockX(volume.sizeX() - 1);
		int lastZ = volume.blockZ(volume.sizeZ() - 1);
		int lapX = Math.floorDiv(volume.minBlockX(), this.period);
		int lapZ = Math.floorDiv(volume.minBlockZ(), this.period);
		if (lapX != Math.floorDiv(lastX, this.period) || lapZ != Math.floorDiv(lastZ, this.period)) {
			// Crosses a lap of the world, each block has its own lap, so go one by one.
			DensitySampler.sampleVolumeNaive(context, buffer, volume, this);
			return;
		}

		int baseX = -lapX * this.period;
		int baseZ = -lapZ * this.period;

		int sizeX = volume.sizeX();
		int sizeZ = volume.sizeZ();
		int columns = sizeX * sizeZ;
		// Per column of the volume, which side of the seam the other copy lies on (0: none) and the weights.
		int[] sideX = new int[columns];
		int[] sideZ = new int[columns];
		float[] ownX = new float[columns];
		float[] otherX = new float[columns];
		float[] ownZ = new float[columns];
		float[] otherZ = new float[columns];
		boolean[] needX = new boolean[3];
		boolean[] needZ = new boolean[3];
		for (int ix = 0; ix < sizeX; ix++) {
			int cx = volume.blockX(ix) + baseX;
			int edgeX = this.weights.side(cx);
			for (int iz = 0; iz < sizeZ; iz++) {
				int cz = volume.blockZ(iz) + baseZ;
				int column = ix * sizeZ + iz;
				ownX[column] = 1f;
				ownZ[column] = 1f;
				if (edgeX != 0) {
					float own = this.weights.ownX(cx, cz, edgeX);
					if (own < 1f) {
						float norm = SeamWeights.norm(own);
						sideX[column] = edgeX;
						ownX[column] = own * norm;
						otherX[column] = (1f - own) * norm;
						needX[edgeX + 1] = true;
					}
				}
				int edgeZ = this.weights.side(cz);
				if (edgeZ != 0) {
					float own = this.weights.ownZ(cx, cz, edgeZ);
					if (own < 1f) {
						float norm = SeamWeights.norm(own);
						sideZ[column] = edgeZ;
						ownZ[column] = own * norm;
						otherZ[column] = (1f - own) * norm;
						needZ[edgeZ + 1] = true;
					}
				}
			}
		}

		// The block's own copy, scaled by its weight.
		this.inner.sampleVolume(context, buffer, shifted(volume, baseX, baseZ));
		if (!needX[0] && !needX[2] && !needZ[0] && !needZ[2]) return;

		int sizeY = volume.sizeY();
		for (int ix = 0; ix < sizeX; ix++) {
			for (int iz = 0; iz < sizeZ; iz++) {
				int column = ix * sizeZ + iz;
				float weight = ownX[column] * ownZ[column];
				if (weight == 1f) continue;
				for (int iy = 0; iy < sizeY; iy++) {
					int index = volume.indexUnchecked(ix, iy, iz);
					buffer.set(index, buffer.get(index) * weight);
				}
			}
		}

		// The copies on the other side of the seam, each one only where it has weight.
		try (ScopedDensityBuffer other = context.acquireBuffer(volume)) {
			for (int dx = -1; dx <= 1; dx++) {
				if (dx != 0 && !needX[dx + 1]) continue;
				for (int dz = -1; dz <= 1; dz++) {
					if (dx == 0 && dz == 0) continue;
					if (dz != 0 && !needZ[dz + 1]) continue;

					this.inner.sampleVolume(context, other, shifted(volume, baseX + dx * this.period, baseZ + dz * this.period));
					for (int ix = 0; ix < sizeX; ix++) {
						for (int iz = 0; iz < sizeZ; iz++) {
							int column = ix * sizeZ + iz;
							float weightX = dx == 0 ? ownX[column] : sideX[column] == dx ? otherX[column] : 0f;
							if (weightX == 0f) continue;
							float weight = weightX * (dz == 0 ? ownZ[column] : sideZ[column] == dz ? otherZ[column] : 0f);
							if (weight == 0f) continue;
							for (int iy = 0; iy < sizeY; iy++) {
								int index = volume.indexUnchecked(ix, iy, iz);
								buffer.addTo(index, other.get(index) * weight);
							}
						}
					}
				}
			}
		}
	}

	private static DensityVolume shifted(DensityVolume volume, int shiftX, int shiftZ) {
		if (shiftX == 0 && shiftZ == 0) return volume;
		return new DensityVolume(
			volume.sizeX(), volume.sizeY(), volume.sizeZ(),
			volume.minBlockX() + shiftX, volume.minBlockY(), volume.minBlockZ() + shiftZ,
			volume.stepBlockX(), volume.stepBlockY(), volume.stepBlockZ()
		);
	}
}
