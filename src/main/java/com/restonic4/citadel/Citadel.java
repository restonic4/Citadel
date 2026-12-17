package com.restonic4.citadel;

import net.fabricmc.api.ModInitializer;

import net.minecraft.resources.Identifier;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Citadel implements ModInitializer {
	public static final String MOD_ID = "citadel";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		LOGGER.info("Hello Fabric world!");
	}

	public static Identifier id(String path) { return Identifier.fromNamespaceAndPath(MOD_ID, path); }

	public static void info(String message) { LOGGER.info(message); }
	public static void warn(String message) { LOGGER.warn(message); }
	public static void error(String message) { LOGGER.error(message); }
}
