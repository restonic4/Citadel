package com.restonic4.citadel.client.debug;

import com.restonic4.citadel.Citadel;
import com.restonic4.citadel.core.worldwrap.wrapping.ClientWrap;
import com.restonic4.citadel.core.worldwrap.wrapping.WorldWrap;
import com.restonic4.citadel.core.worldwrap.worldgen.WorldgenRules;

import net.minecraft.client.Minecraft;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.gui.components.debug.DebugEntryNoop;
import net.minecraft.client.gui.components.debug.DebugScreenEntry;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.debug.DebugRenderer;
import net.minecraft.core.Registry;
import net.minecraft.gizmos.Gizmos;
import net.minecraft.gizmos.TextGizmo;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.debug.DebugValueAccess;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.NonNull;

import java.util.List;

/**
 * Debug renderer of the F3 debug options screen. Walls at the seam of a wrapped dimension and at the
 * distances from it where the terrain blend starts and ends. Positions are emitted in the folded frame.
 */
public final class SeamBorderRenderer implements DebugRenderer.SimpleDebugRenderer {
	public static final ResourceKey<DebugScreenEntry> ENTRY = ResourceKey.create(ClientRegistries.DEBUG_SCREEN_ENTRY, Citadel.id("seam_borders"));

	/** Walls farther than this from the camera are not drawn. */
	private static final double DRAW_DISTANCE = 160.0;
	private static final int GRID_RADIUS_CELLS = 3;
	private static final int ROWS_BELOW = 2;
	private static final int ROWS_ABOVE = 3;
	private static final int CELL = 16;

	private static final int BAND_BLOCKS = WorldgenRules.BLEND_BAND_CHUNKS * 16;

	private static final List<Mark> MARKS = List.of(
		new Mark("seam", 0, 0xFFFF3030, 4.0f, false),
		new Mark("blend always", BAND_BLOCKS - WorldgenRules.BLEND_WIGGLE_BLOCKS, 0xFFFF9020, 2.0f, true),
		new Mark("blend band", BAND_BLOCKS, 0xFFFFE030, 2.0f, true),
		new Mark("blend start", WorldgenRules.BLEND_EXTENT_BLOCKS, 0xFF40E060, 2.0f, true)
	);

	private final Minecraft minecraft;

	public SeamBorderRenderer(Minecraft minecraft) {
		this.minecraft = minecraft;
	}

	public static void register() {
		Registry.register(BuiltInClientRegistries.DEBUG_SCREEN_ENTRY, ENTRY, new DebugEntryNoop());
	}

	@Override
	public void emitGizmos(double cameraX, double cameraY, double cameraZ, @NonNull DebugValueAccess values, @NonNull Frustum frustum, float partialTick) {
		WorldWrap wrap = ClientWrap.current();
		ClientLevel level = this.minecraft.level;
		if (!wrap.enabled() || level == null) return;

		boolean blends = WorldgenRules.blends(wrap);
		double x = wrap.blockCoordinate(cameraX);
		double z = wrap.blockCoordinate(cameraZ);

		for (Mark mark : MARKS) {
			if (mark.blendOnly() && !blends) continue;

			for (int side : mark.distance() == 0 ? new int[]{0} : new int[]{-1, 1}) {
				double plane = wrap.blockCoordinate(side * mark.distance());

				if (Math.abs(wrap.nearestAliasDelta(plane - x)) <= DRAW_DISTANCE) wall(level, mark, true, plane, z, cameraY);
				if (Math.abs(wrap.nearestAliasDelta(plane - z)) <= DRAW_DISTANCE) wall(level, mark, false, plane, x, cameraY);
			}
		}
	}

	/** A grid on the plane {@code plane} of one axis, centred on the camera's coordinate {@code along} on the other. */
	private static void wall(ClientLevel level, Mark mark, boolean planeOnX, double plane, double along, double cameraY) {
		double firstAlong = Math.floor(along / CELL) * CELL - GRID_RADIUS_CELLS * CELL;
		double lastAlong = firstAlong + (2 * GRID_RADIUS_CELLS + 1) * CELL;

		for (double a = firstAlong; a <= lastAlong; a += CELL) {
			Gizmos.line(at(planeOnX, plane, a, level.getMinY()), at(planeOnX, plane, a, level.getMaxY()), mark.color(), mark.width());
		}

		double firstRow = Math.floor(cameraY / CELL) * CELL - ROWS_BELOW * CELL;
		double lastRow = Math.floor(cameraY / CELL) * CELL + ROWS_ABOVE * CELL;

		for (double y = Math.max(firstRow, level.getMinY()); y <= Math.min(lastRow, level.getMaxY()); y += CELL) {
			Gizmos.line(at(planeOnX, plane, firstAlong, y), at(planeOnX, plane, lastAlong, y), mark.color(), mark.width());
		}

		Gizmos.billboardText(mark.text(), at(planeOnX, plane, along, cameraY + 1.0), TextGizmo.Style.forColorAndCentered(mark.color()));
	}

	private static Vec3 at(boolean planeOnX, double plane, double along, double y) {
		return planeOnX ? new Vec3(plane, y, along) : new Vec3(along, y, plane);
	}

	private record Mark(String label, int distance, int color, float width, boolean blendOnly) {
		String text() {
			return this.distance == 0 ? this.label : this.label + " " + this.distance;
		}
	}
}
