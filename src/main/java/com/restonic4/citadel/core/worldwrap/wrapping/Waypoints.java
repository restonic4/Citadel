package com.restonic4.citadel.core.worldwrap.wrapping;

import net.minecraft.server.level.ChunkTrackingView;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.ChunkPos;

public final class Waypoints {
	/** The copy of a chunk nearest the center of the receiver's view, which is the one the view can contain. */
	public static ChunkPos nearestToView(ServerPlayer receiver, ChunkPos chunk) {
		WorldWrap wrap = WorldWrap.of(receiver);
		if (!wrap.enabled() || !(receiver.getChunkTrackingView() instanceof ChunkTrackingView.Positioned view)) return chunk;
		return new ChunkPos(wrap.nearestAlias(chunk.x(), view.center().x()), wrap.nearestAlias(chunk.z(), view.center().z()));
	}
}
