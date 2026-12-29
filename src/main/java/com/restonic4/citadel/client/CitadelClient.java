package com.restonic4.citadel.client;

import com.restonic4.citadel.client.debug.SeamBorderRenderer;

import net.fabricmc.api.ClientModInitializer;

public class CitadelClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		SeamBorderRenderer.register();
	}
}
