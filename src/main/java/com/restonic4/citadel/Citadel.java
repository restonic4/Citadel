package com.restonic4.citadel;

import net.fabricmc.api.ModInitializer;

import net.minecraft.resources.Identifier;
import net.minecraft.world.level.ChunkPos;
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

	public static boolean isValidGenArea(ChunkPos chunkPos) {
		if (chunkPos.x() == 0 && chunkPos.z() == 0) return true;
		return false;
        /*if (chunkPos.x() >= 0 && chunkPos.x() < 3 && chunkPos.z() >= 0 && chunkPos.z() < 3) return true;
		return false;*/
    }
}
