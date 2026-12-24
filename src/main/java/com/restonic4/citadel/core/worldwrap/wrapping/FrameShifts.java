package com.restonic4.citadel.core.worldwrap.wrapping;

import net.minecraft.world.entity.Entity;

public final class FrameShifts {
	/** Moves other into the frame of reference. Returns the state for exit, or null when nothing was shifted. */
	public static Object enter(Entity reference, Entity other) {
		if (other == null || other == reference || !(other instanceof FrameShiftable shiftable)) return null;

		WorldWrap wrap = WorldWrap.of(reference);
		if (!wrap.enabled()) return null;

		double shiftX = wrap.nearestAliasShift(other.getX(), reference.getX());
		double shiftZ = wrap.nearestAliasShift(other.getZ(), reference.getZ());
		if (shiftX == 0 && shiftZ == 0) return null;

		return shiftable.citadel$shiftFrame(shiftX, shiftZ);
	}

	public static void exit(Entity other, Object saved) {
		if (saved != null) {
			((FrameShiftable) other).citadel$restoreFrame(saved);
		}
	}
}
