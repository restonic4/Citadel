package com.restonic4.citadel.mixin.worldwrap.wrapping;

import com.restonic4.citadel.core.worldwrap.wrapping.WorldWrap;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.restonic4.citadel.core.worldwrap.wrapping.WrapAware;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Position;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.entity.PersistentEntitySectionManager;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.ticks.LevelTicks;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Server level checks that take a chunk or a particle position. */
@Mixin(ServerLevel.class)
public class ServerLevelMixin {
    @Shadow @Final private LevelTicks<Block> blockTicks;
    @Shadow @Final private LevelTicks<Fluid> fluidTicks;
    @Shadow @Final private PersistentEntitySectionManager<Entity> entityManager;

    /** The tick schedulers and the entity storage have no level in reach, so they are handed this one's wrap. */
    @Inject(
            method = "<init>",
            at = @At(
                    value = "FIELD",
                    target = "Lnet/minecraft/server/level/ServerLevel;entityManager:Lnet/minecraft/world/level/entity/PersistentEntitySectionManager;",
                    opcode = Opcodes.PUTFIELD,
                    shift = At.Shift.AFTER
            ),
            require = 1
    )
    private void citadel$bindWrap(CallbackInfo ci) {
        WorldWrap wrap = WorldWrap.of(this);
        ((WrapAware) this.blockTicks).citadel$bindWrap(wrap);
        ((WrapAware) this.fluidTicks).citadel$bindWrap(wrap);
        ((WrapAware) this.entityManager).citadel$bindWrap(wrap);
    }

    /** Entity loaded check folds the chunk key. */
    @WrapMethod(method = "areEntitiesLoaded")
    private boolean citadel$wrapAreEntitiesLoaded(long chunkKey, Operation<Boolean> original) {
        return original.call(WorldWrap.of(this).chunk(chunkKey));
    }

    /**
     * Server particles are sent to players within range, tests the copy of the particle nearest the player.
     */
    @WrapOperation(
            method = "sendParticles(Lnet/minecraft/server/level/ServerPlayer;ZDDDLnet/minecraft/network/protocol/Packet;)Z",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/core/BlockPos;closerToCenterThan(Lnet/minecraft/core/Position;D)Z"),
            require = 1
    )
    private boolean citadel$particlesInRangeOfNearestAlias(BlockPos playerPos, Position particlePos, double distance, Operation<Boolean> original) {
        WorldWrap wrap = WorldWrap.of(this);
        if (!wrap.enabled()) {
            return original.call(playerPos, particlePos, distance);
        }

        Vec3 particle = new Vec3(particlePos.x(), particlePos.y(), particlePos.z());
        return original.call(playerPos, wrap.nearestAlias(particle, Vec3.atCenterOf(playerPos)), distance);
    }
}
