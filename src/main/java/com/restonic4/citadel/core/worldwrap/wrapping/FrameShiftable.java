package com.restonic4.citadel.core.worldwrap.wrapping;

public interface FrameShiftable {
	/** Moves the position fields by whole worlds without any callback. Returns the state to give back to restoreFrame. */
	Object citadel$shiftFrame(double shiftX, double shiftZ);

	void citadel$restoreFrame(Object saved);
}
