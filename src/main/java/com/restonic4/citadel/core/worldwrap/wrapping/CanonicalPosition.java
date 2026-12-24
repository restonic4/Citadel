package com.restonic4.citadel.core.worldwrap.wrapping;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;

public interface CanonicalPosition {
	void citadel$setWorldPosition(BlockPos pos);

	/** Gives a block entity built with an alias position the canonical one. */
	static void canonicalize(WorldWrap wrap, BlockEntity blockEntity) {
		if (!wrap.enabled()) return;

		BlockPos pos = blockEntity.getBlockPos();
		BlockPos canonical = wrap.block(pos);
		if (!canonical.equals(pos)) {
			((CanonicalPosition) blockEntity).citadel$setWorldPosition(canonical);
		}
	}
}
