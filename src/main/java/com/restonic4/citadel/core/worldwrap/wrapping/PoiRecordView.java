package com.restonic4.citadel.core.worldwrap.wrapping;

import net.minecraft.world.entity.ai.village.poi.PoiRecord;

/**
 * A point of interest as seen from the other side of an edge. Same state as the stored record, but at the copy of its position nearest the one asking.
 */
public interface PoiRecordView {
	void citadel$bindSource(PoiRecord source);

	boolean citadel$acquireTicket();

	boolean citadel$releaseTicket();
}
