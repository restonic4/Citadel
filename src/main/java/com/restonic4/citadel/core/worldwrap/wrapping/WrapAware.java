package com.restonic4.citadel.core.worldwrap.wrapping;

/**
 * Something that knows which wrap applies to it. Levels derive it from their dimension. Classes
 * that have no level in reach are handed it when their owner is built, through {@link #citadel$bindWrap}.
 */
public interface WrapAware {
	WorldWrap citadel$wrap();

	/** Only used by classes that are bound from outside. Levels ignore it. */
	default void citadel$bindWrap(WorldWrap wrap) {
		throw new UnsupportedOperationException();
	}
}
