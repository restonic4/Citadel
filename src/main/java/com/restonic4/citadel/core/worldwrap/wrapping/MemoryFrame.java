package com.restonic4.citadel.core.worldwrap.wrapping;

import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.behavior.BlockPosTracker;
import net.minecraft.world.entity.ai.behavior.PositionTracker;
import net.minecraft.world.entity.ai.memory.WalkTarget;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/**
 * Brain memories keep positions as they were written, but a mob's own position is folded into the
 * world when it crosses an edge, so a remembered job site, bed or walk target ends up a whole world
 * from the mob that remembers it. Behaviors compare the two raw, so they are handed the copy of
 * every remembered position that is nearest the mob.
 */
public final class MemoryFrame {
	@SuppressWarnings("unchecked")
	public static <U> U toOwnerFrame(U value, LivingEntity owner) {
		if (value == null || owner == null) return value;

		WorldWrap wrap = WorldWrap.of(owner);
		if (!wrap.enabled()) return value;

		Vec3 at = owner.position();
		Object result = switch (value) {
			case GlobalPos global -> global.dimension() == owner.level().dimension() ? global(wrap, global, at) : global;
			case BlockPos pos -> block(wrap, pos, at);
			case WalkTarget target -> walkTarget(wrap, target, at);
			case PositionTracker tracker -> tracker(wrap, tracker, at);
			case List<?> list -> list(wrap, list, owner);
			default -> value;
		};
		return (U) result;
	}

	private static BlockPos block(WorldWrap wrap, BlockPos pos, Vec3 at) {
		BlockPos nearest = wrap.nearestAlias(pos, at);
		return nearest.equals(pos) ? pos : nearest;
	}

	private static GlobalPos global(WorldWrap wrap, GlobalPos global, Vec3 at) {
		BlockPos nearest = block(wrap, global.pos(), at);
		return nearest == global.pos() ? global : GlobalPos.of(global.dimension(), nearest);
	}

	private static PositionTracker tracker(WorldWrap wrap, PositionTracker tracker, Vec3 at) {
		if (!(tracker instanceof BlockPosTracker)) return tracker;

		Vec3 center = tracker.currentPosition();
		Vec3 nearest = wrap.nearestAlias(center, at);
		return nearest.equals(center) ? tracker : new BlockPosTracker(nearest);
	}

	private static WalkTarget walkTarget(WorldWrap wrap, WalkTarget target, Vec3 at) {
		PositionTracker tracker = tracker(wrap, target.getTarget(), at);
		return tracker == target.getTarget() ? target : new WalkTarget(tracker, target.getSpeedModifier(), target.getCloseEnoughDist());
	}

	private static List<?> list(WorldWrap wrap, List<?> list, LivingEntity owner) {
		if (list.isEmpty() || !(list.getFirst() instanceof GlobalPos || list.getFirst() instanceof BlockPos)) return list;
		return list.stream().map(element -> toOwnerFrame(element, owner)).toList();
	}
}
