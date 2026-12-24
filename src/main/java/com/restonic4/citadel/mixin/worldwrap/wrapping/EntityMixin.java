package com.restonic4.citadel.mixin.worldwrap.wrapping;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.restonic4.citadel.core.worldwrap.wrapping.FoldDeferral;
import com.restonic4.citadel.core.worldwrap.wrapping.FrameShiftable;
import com.restonic4.citadel.core.worldwrap.wrapping.FrameShifts;
import com.restonic4.citadel.core.worldwrap.wrapping.PathFrame;
import com.restonic4.citadel.core.worldwrap.wrapping.WorldWrap;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Leashable;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.PositionPath;
import net.minecraft.world.entity.player.Player;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Core entity hooks.
 * position folding, torus distances, frame shifting and the leash.
 **/
@Mixin(Entity.class)
public abstract class EntityMixin implements FrameShiftable {
    @Shadow private Level level;
    @Shadow private Vec3 position;
    @Shadow private BlockPos blockPosition;
    @Shadow private ChunkPos chunkPosition;
    @Shadow private AABB bb;
    @Shadow public double xo;
    @Shadow public double zo;
    @Shadow public double xOld;
    @Shadow public double zOld;

    @Shadow protected abstract void setRot(float yRot, float xRot);

    /**
     * Keeps server entities (not players) inside [0, N*16).
     * <p>
     * Folds x and z in {@code setPosRaw} and shifts the previous-tick position by the same amount
     * so interpolation does not jump.
     * <p>
     * Players are folded by teleport (ServerGamePacketListenerImplMixin).
     * Client entities are relabeled instead ({@code citadel$relabelIntoTargetFrame}).
     * <p>
     * A vehicle a player is steering, and whatever rides with it, is left unfolded. The client moves it and reports where it is,
     * and a server copy folded a whole world away from that report was snapped back.
     */
    @WrapMethod(method = "setPosRaw(DDD)V")
    private void citadel$foldPositionIntoWorld(double x, double y, double z, Operation<Void> original) {
        WorldWrap wrap = WorldWrap.of(this.level);
        if (
            !wrap.enabled()
            || this.level.isClientSide()
            || (Object) this instanceof ServerPlayer
            || this.citadel$isSteeredByPlayer()
            || (Object) this instanceof FoldDeferral deferral && deferral.citadel$foldDeferred()
        ) {
            original.call(x, y, z);
            return;
        }

        double foldedX = wrap.blockCoordinate(x);
        double foldedZ = wrap.blockCoordinate(z);
        double shiftX = foldedX - x;
        double shiftZ = foldedZ - z;

        original.call(foldedX, y, foldedZ);

        if (shiftX != 0 || shiftZ != 0) {
            this.xo += shiftX;
            this.xOld += shiftX;
            this.zo += shiftZ;
            this.zOld += shiftZ;

            if (!this.level.isClientSide() && (Object) this instanceof Mob mob && mob.getNavigation() instanceof PathFrame frame) {
                frame.citadel$shiftPath((int) shiftX, (int) shiftZ);
            }
        }
    }

    /** True if this entity is, or rides with, a vehicle that a player is steering. */
    @Unique
    private boolean citadel$isSteeredByPlayer() {
        Entity self = (Entity) (Object) this;
        if (!self.isVehicle() && !self.isPassenger()) return false;
        return self.getRootVehicle().getControllingPassenger() instanceof ServerPlayer;
    }

    /** Squared distance to a point uses the copy of the point nearest this entity. */
    @WrapMethod(method = "distanceToSqr(DDD)D")
    private double citadel$distanceToSqrOnTorus(double x2, double y2, double z2, Operation<Double> original) {
        Entity self = (Entity) (Object) this;
        WorldWrap wrap = WorldWrap.of(this.level);
        return original.call(wrap.nearestAliasCoordinate(x2, self.getX()), y2, wrap.nearestAliasCoordinate(z2, self.getZ()));
    }

    /** Squared distance to a position uses the copy of it nearest this entity. */
    @WrapMethod(method = "distanceToSqr(Lnet/minecraft/world/phys/Vec3;)D")
    private double citadel$distanceToSqrOnTorus(Vec3 pos, Operation<Double> original) {
        Entity self = (Entity) (Object) this;
        return original.call(WorldWrap.of(this.level).nearestAlias(pos, self.position()));
    }

    /** Distance to another entity through the world edge. */
    @WrapMethod(method = "distanceTo(Lnet/minecraft/world/entity/Entity;)F")
    private float citadel$distanceToOnTorus(Entity entity, Operation<Float> original) {
        Entity self = (Entity) (Object) this;
        return Mth.sqrt((float) self.distanceToSqr(entity));
    }

    /** {@code closerThan} through the world edge. */
    @WrapMethod(method = "closerThan(Lnet/minecraft/world/entity/Entity;D)Z")
    private boolean citadel$closerThanOnTorus(Entity other, double distance, Operation<Boolean> original) {
        Entity self = (Entity) (Object) this;
        return self.distanceToSqr(other) < distance * distance;
    }

    /** Horizontal/vertical {@code closerThan} through the world edge. */
    @WrapMethod(method = "closerThan(Lnet/minecraft/world/entity/Entity;DD)Z")
    private boolean citadel$closerThanOnTorus(Entity other, double distanceXZ, double distanceY, Operation<Boolean> original) {
        Entity self = (Entity) (Object) this;
        WorldWrap wrap = WorldWrap.of(this.level);
        double dx = wrap.nearestAliasDelta(other.getX() - self.getX());
        double dy = other.getY() - self.getY();
        double dz = wrap.nearestAliasDelta(other.getZ() - self.getZ());
        return Mth.lengthSquared(dx, dz) < Mth.square(distanceXZ) && Mth.square(dy) < Mth.square(distanceY);
    }

    /**
     * Client side:
     * Before interpolating toward a server position, moves the entity by whole worlds into that position's frame.
     * A fold then interpolates a few blocks, with stepped paths and rotation intact, instead of sweeping across the world.
     * Its riders move with it, previous positions included a rider which is placed from its vehicle each tick, so without this the local player on
     * a vehicle that folds is carried a whole world away and the client reloads its chunks.
     */
    @WrapMethod(method = "moveOrInterpolateTo(Lnet/minecraft/world/entity/PositionPath;FFZ)V")
    private void citadel$relabelIntoTargetFrame(PositionPath position, float yRot, float xRot, boolean hasRotation, Operation<Void> original) {
        Entity self = (Entity) (Object) this;
        WorldWrap wrap = WorldWrap.of(this.level);
        if (
            position != null
            && wrap.enabled()
            && this.level.isClientSide()
            && !((Object) this instanceof Player player && player.isLocalPlayer())
        ) {
            Vec3 end = position.endPosition();
            double shiftX = wrap.nearestAliasShift(self.getX(), end.x);
            double shiftZ = wrap.nearestAliasShift(self.getZ(), end.z);
            if (shiftX != 0 || shiftZ != 0) {
                self.getInterpolation().cancel();
                self.setPos(self.getX() + shiftX, self.getY(), self.getZ() + shiftZ);
                this.xo += shiftX;
                this.xOld += shiftX;
                this.zo += shiftZ;
                this.zOld += shiftZ;

                for (Entity passenger : self.getIndirectPassengers()) {
                    passenger.setPos(passenger.getX() + shiftX, passenger.getY(), passenger.getZ() + shiftZ);
                    passenger.xo += shiftX;
                    passenger.xOld += shiftX;
                    passenger.zo += shiftZ;
                    passenger.zOld += shiftZ;
                }
            }
        }
        original.call(position, yRot, xRot, hasRotation);
    }

    /**
     * Push direction uses the copy of the other entity nearest this one, otherwise an entity just across an edge is pushed toward you.
     */
    @WrapOperation(
            method = "push(Lnet/minecraft/world/entity/Entity;)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;getX()D", ordinal = 0),
            require = 1
    )
    private double citadel$pushX(Entity other, Operation<Double> original) {
        return WorldWrap.of(this.level).nearestAliasCoordinate(original.call(other), ((Entity) (Object) this).getX());
    }

    /** Same as {@code citadel$pushX}, for z. */
    @WrapOperation(
            method = "push(Lnet/minecraft/world/entity/Entity;)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;getZ()D", ordinal = 0),
            require = 1
    )
    private double citadel$pushZ(Entity other, Operation<Double> original) {
        return WorldWrap.of(this.level).nearestAliasCoordinate(original.call(other), ((Entity) (Object) this).getZ());
    }

    /**
     * Moves this entity by whole worlds by writing the position fields directly.
     * Returns the saved state for {@code citadel$restoreFrame}. Used to run another entity's AI or leash code in this entity's frame.
     */
    @Override
    public Object citadel$shiftFrame(double shiftX, double shiftZ) {
        Object[] saved = {this.position, this.blockPosition, this.chunkPosition, this.bb};
        this.position = new Vec3(this.position.x + shiftX, this.position.y, this.position.z + shiftZ);
        this.blockPosition = this.blockPosition.offset((int) shiftX, 0, (int) shiftZ);
        this.chunkPosition = new ChunkPos(this.chunkPosition.x() + (int) (shiftX / 16), this.chunkPosition.z() + (int) (shiftZ / 16));
        this.bb = this.bb.move(shiftX, 0, shiftZ);
        return saved;
    }

    /** Puts back the exact saved objects, without arithmetic, so there is no floating point drift. */
    @Override
    public void citadel$restoreFrame(Object saved) {
        Object[] state = (Object[]) saved;
        this.position = (Vec3) state[0];
        this.blockPosition = (BlockPos) state[1];
        this.chunkPosition = (ChunkPos) state[2];
        this.bb = (AABB) state[3];
    }

    /**
     * Ticks the leash with the holder shifted into the leashed entity's frame, otherwise the lead
     * sees a huge distance and snaps when the holder folds across an edge.
     */
    @WrapOperation(
            method = "baseTick()V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Leashable;tickLeash(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/entity/Entity;)V"),
            require = 1
    )
    private void citadel$tickLeashInHolderFrame(ServerLevel level, Entity entity, Operation<Void> original) {
        Entity holder = entity instanceof Leashable leashable ? leashable.getLeashHolder() : null;
        Object state = FrameShifts.enter(entity, holder);
        try {
            original.call(level, entity);
        } finally {
            FrameShifts.exit(holder, state);
        }
    }
}
