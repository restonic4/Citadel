package com.restonic4.citadel.core.worldwrap.wrapping;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.SectionPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * The wrap of one dimension.
 * A torus of {@code sizeChunks} x {@code sizeChunks} chunks, or no wrap
 * at all ({@link #OFF}), in which case every method returns its input unchanged. Hooks fetch the
 * instance of the dimension they work in.
 */
public final class WorldWrap {
	public static final WorldWrap OFF = new WorldWrap(0);

	private static final int BLOCKS_PER_CHUNK = 16;
	private static final Map<Integer, WorldWrap> BY_SIZE = new ConcurrentHashMap<>();

	private final int sizeChunks;
	private final int sizeBlocks;

	private WorldWrap(int sizeChunks) {
		this.sizeChunks = sizeChunks;
		this.sizeBlocks = sizeChunks * BLOCKS_PER_CHUNK;
	}

	public static WorldWrap ofSize(int sizeChunks) {
		if (sizeChunks == 0) return OFF;
		if (sizeChunks < 0 || sizeChunks > WrapSettings.MAX_SIZE_CHUNKS) {
			throw new IllegalArgumentException("Wrap size out of range: " + sizeChunks);
		}
		return BY_SIZE.computeIfAbsent(sizeChunks, WorldWrap::new);
	}

	public static WorldWrap forDimension(ResourceKey<Level> dimension, HolderGetter.Provider registries) {
		return ofSize(WrapSettings.sizeChunks(dimension, registries));
	}

	/** The wrap of anything that is, or sits inside, a level. OFF for anything else. */
	public static WorldWrap of(Object levelLike) {
		return levelLike instanceof WrapAware aware ? aware.citadel$wrap() : OFF;
	}

	public static WorldWrap of(Entity entity) {
		return of(entity.level());
	}

	public boolean enabled() { return this.sizeChunks != 0; }
	public int sizeChunks() { return this.sizeChunks; }
	public double blockSize() { return this.sizeBlocks; }

	public int centerChunk() { return this.sizeChunks / 2; }

	public int chunk(int chunkCoordinate) {
		if (!enabled()) return chunkCoordinate;
		return Math.floorMod(chunkCoordinate, this.sizeChunks);
	}

	public ChunkPos chunk(ChunkPos pos) {
		if (!enabled()) return pos;
		return new ChunkPos(chunk(pos.x()), chunk(pos.z()));
	}

	public long chunk(long packedChunkPos) {
		if (!enabled()) return packedChunkPos;
		return ChunkPos.pack(chunk(ChunkPos.getX(packedChunkPos)), chunk(ChunkPos.getZ(packedChunkPos)));
	}

	public BlockPos block(BlockPos pos) {
		if (!enabled()) return pos;
		return new BlockPos(Math.floorMod(pos.getX(), this.sizeBlocks), pos.getY(), Math.floorMod(pos.getZ(), this.sizeBlocks));
	}

	public long block(long blockPos) {
		if (!enabled()) return blockPos;
		return BlockPos.asLong(Math.floorMod(BlockPos.getX(blockPos), this.sizeBlocks), BlockPos.getY(blockPos), Math.floorMod(BlockPos.getZ(blockPos), this.sizeBlocks));
	}

	public long section(long sectionNode) {
		if (!enabled()) return sectionNode;
		return SectionPos.asLong(chunk(SectionPos.x(sectionNode)), SectionPos.y(sectionNode), chunk(SectionPos.z(sectionNode)));
	}

	public int nearestAlias(int chunkCoordinate, int referenceChunkCoordinate) {
		if (!enabled()) return chunkCoordinate;
		int half = this.sizeChunks / 2;
		int delta = Math.floorMod(chunkCoordinate - referenceChunkCoordinate + half, this.sizeChunks) - half;
		return referenceChunkCoordinate + delta;
	}

	public double blockCoordinate(double coordinate) {
		if (!enabled()) return coordinate;
		double period = this.sizeBlocks;
		double folded = coordinate - period * Math.floor(coordinate / period);
		return folded >= period ? 0 : folded;
	}

	public double nearestAliasShift(double coordinate, double reference) {
		if (!enabled()) return 0;
		double period = this.sizeBlocks;
		return -period * Math.rint((coordinate - reference) / period);
	}

	public AABB nearestCopy(AABB box, Vec3 reference) {
		if (!enabled()) return box;
		double shiftX = nearestAliasShift((box.minX + box.maxX) * 0.5, reference.x);
		double shiftZ = nearestAliasShift((box.minZ + box.maxZ) * 0.5, reference.z);
		return shiftX == 0 && shiftZ == 0 ? box : box.move(shiftX, 0, shiftZ);
	}

	public double nearestAliasDelta(double delta) {
		if (!enabled()) return delta;
		double period = this.sizeBlocks;
		return delta - period * Math.rint(delta / period);
	}

	public boolean overlapsOnTorus(AABB a, AABB b) {
		if (!enabled()) return false;
		double period = this.sizeBlocks;
		if (
			a.minX >= 0 && a.maxX <= period && a.minZ >= 0 && a.maxZ <= period
			&& b.minX >= 0 && b.maxX <= period && b.minZ >= 0 && b.maxZ <= period
		) {
			return false;
		}
		return a.minY < b.maxY && a.maxY > b.minY
				&& axisOverlaps(a.minX, a.maxX, b.minX, b.maxX, period)
				&& axisOverlaps(a.minZ, a.maxZ, b.minZ, b.maxZ, period);
	}

	private static boolean axisOverlaps(double aMin, double aMax, double bMin, double bMax, double period) {
		return Math.floor((bMin - aMax) / period) + 1 < (bMax - aMin) / period;
	}

	public double nearestAliasCoordinate(double coordinate, double reference) {
		if (!enabled()) return coordinate;
		double period = this.sizeBlocks;
		return coordinate - period * Math.rint((coordinate - reference) / period);
	}

	public Vec3 nearestAlias(Vec3 pos, Vec3 reference) {
		if (!enabled()) return pos;
		return new Vec3(nearestAliasCoordinate(pos.x, reference.x), pos.y, nearestAliasCoordinate(pos.z, reference.z));
	}

	public BlockPos nearestAlias(BlockPos pos, Vec3 reference) {
		if (!enabled()) return pos;
		int shiftX = this.sizeBlocks * (int) Math.rint((pos.getX() + 0.5 - reference.x) / this.sizeBlocks);
		int shiftZ = this.sizeBlocks * (int) Math.rint((pos.getZ() + 0.5 - reference.z) / this.sizeBlocks);
		return pos.offset(-shiftX, 0, -shiftZ);
	}

	public int chunkDistance(ChunkPos from, int x, int z) {
		return Math.max(axisDistance(x, from.x()), axisDistance(z, from.z()));
	}

	public int chunkDistanceSquared(ChunkPos from, ChunkPos to) {
		int dx = axisDistance(to.x(), from.x());
		int dz = axisDistance(to.z(), from.z());
		return dx * dx + dz * dz;
	}

	private int axisDistance(int a, int b) {
		if (!enabled()) return Math.abs(a - b);
		int forward = Math.floorMod(a - b, this.sizeChunks);
		return Math.min(forward, this.sizeChunks - forward);
	}
}
