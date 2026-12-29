package com.restonic4.citadel.core.worldwrap.wrapping;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.restonic4.citadel.Citadel;

import net.fabricmc.fabric.api.event.registry.DynamicRegistries;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;

/**
 * Wrap settings of one dimension, loaded from {@code data/<ns>/citadel/world_wrap/<dimension path>.json}
 * where {@code <ns>:<dimension path>} is the dimension id. A dimension without a file does not wrap.
 * The registry is synced to clients, so both sides resolve the same size.
 */
public record WrapSettings(int sizeChunks) {
	/** Aliases of a canonical section must still fit the 22-bit packed section coordinates (2^21 chunks). */
	public static final int MAX_SIZE_CHUNKS = 1 << 20;

	public static final ResourceKey<Registry<WrapSettings>> REGISTRY = ResourceKey.createRegistryKey(Citadel.id("world_wrap"));

	public static final Codec<WrapSettings> CODEC = RecordCodecBuilder.create(instance -> instance.group(
		Codec.intRange(0, MAX_SIZE_CHUNKS).fieldOf("size_chunks").forGetter(WrapSettings::sizeChunks)
	).apply(instance, WrapSettings::new));

	public static void register() {
		DynamicRegistries.registerSynced(REGISTRY, CODEC);
	}

	/** The size in chunks of the dimension, 0 when it has no settings. */
	public static int sizeChunks(ResourceKey<Level> dimension, HolderGetter.Provider registries) {
		return registries.get(ResourceKey.create(REGISTRY, dimension.identifier()))
			.map(settings -> settings.value().sizeChunks())
			.orElse(0);
	}
}
