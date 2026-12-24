package com.restonic4.citadel.core.worldwrap.wrapping;

/** An entity whose own tick reads its position several times against values taken at the start of it, so it must not be folded in the middle of the tick. */
public interface FoldDeferral {
	boolean citadel$foldDeferred();
}
