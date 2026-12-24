package com.restonic4.citadel.core.worldwrap.worldgen;

import com.restonic4.citadel.core.worldwrap.wrapping.WorldWrap;
import net.minecraft.resources.Identifier;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.levelgen.PositionalRandomFactory;
import org.jspecify.annotations.NonNull;

/**
 * A positional random that gives the same numbers to every alias of a block. Without it the aquifer cells and
 * the ore veins across the seam are rolled from coordinates that are a whole world away from the stored ones, so the two
 * sides of the seam disagree.
 */
public final class FoldedRandomFactory implements PositionalRandomFactory {
	private final PositionalRandomFactory inner;
	private final int period;

	public FoldedRandomFactory(PositionalRandomFactory inner, WorldWrap wrap) {
		this.inner = inner;
		this.period = (int) wrap.blockSize();
	}

	@Override
	public @NonNull RandomSource at(int x, int y, int z) {
		return this.inner.at(Math.floorMod(x, this.period), y, Math.floorMod(z, this.period));
	}

	@Override
	public @NonNull RandomSource fromHashOf(@NonNull String name) {
		return this.inner.fromHashOf(name);
	}

	@Override
	public @NonNull RandomSource fromHashOf(@NonNull Identifier name) {
		return this.inner.fromHashOf(name);
	}

	@Override
	public @NonNull RandomSource fromSeed(long seed) {
		return this.inner.fromSeed(seed);
	}

	@Override
	public void parityConfigString(@NonNull StringBuilder builder) {
		this.inner.parityConfigString(builder);
	}
}
