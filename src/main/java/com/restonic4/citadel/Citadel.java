package com.restonic4.citadel;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.restonic4.citadel.core.worldwrap.wrapping.WrapSettings;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.Reader;
import java.nio.file.Files;
import java.util.concurrent.atomic.AtomicInteger;

public class Citadel implements ModInitializer {
	public static final String MOD_ID = "citadel";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		WrapSettings.register();

		intro();
	}

	public static Identifier id(String path) { return Identifier.fromNamespaceAndPath(MOD_ID, path); }

	public static void info(String message) { LOGGER.info(message); }
	public static void warn(String message) { LOGGER.warn(message); }
	public static void error(String message) { LOGGER.error(message); }

	private static void intro() {
		int mixins = getMixinCountBecauseWhyNotLol();
		String mixinText = (mixins == 0) ? "0 mixins? Wait, wat? What do you mean with 0, oh boy, the mod is all broken now I suppose, that's not looking good..." : mixins + " mixins? No? Okie, thanks :3";
		LOGGER.warn("Hello Fabric world! Do you mind if I brutally inject {}", mixinText);
	}

	private static int getMixinCountBecauseWhyNotLol() {
		AtomicInteger total = new AtomicInteger();

		FabricLoader.getInstance().getModContainer(MOD_ID).ifPresent(mod -> {
			for (String cfg : new String[]{MOD_ID + ".mixins.json"}) {
				mod.findPath(cfg).ifPresent(path -> {
					try (Reader r = Files.newBufferedReader(path)) {
						JsonObject o = JsonParser.parseReader(r).getAsJsonObject();
						for (String key : new String[]{"mixins", "client", "server"}) {
							if (o.has(key)) total.addAndGet(o.getAsJsonArray(key).size());
						}
					} catch (Exception ignored) {}
				});
			}
		});

		return total.get();
	}
}
