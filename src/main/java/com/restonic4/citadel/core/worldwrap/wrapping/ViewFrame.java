package com.restonic4.citadel.core.worldwrap.wrapping;

/**
 * The client's chunk view center jumps by whole worlds when the server folds the player. This is
 * the sum of those jumps, in chunks, so the center minus it is continuous.
 */
public interface ViewFrame {
	int citadel$frameOffsetX();

	int citadel$frameOffsetZ();
}
