package com.restonic4.citadel.core.worldwrap.wrapping;

import net.minecraft.client.Minecraft;

/**
 * Client only.
 * The wrap of the level the client is in. Never load this class on a dedicated server.
 */
public final class ClientWrap {
	private ClientWrap() {}

	public static WorldWrap current() {
		return WorldWrap.of(Minecraft.getInstance().level);
	}
}
