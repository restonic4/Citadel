package com.restonic4.citadel.mixin.worldwrap.wrapping;

import com.restonic4.citadel.core.worldwrap.wrapping.WorldWrap;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.world.entity.PositionMoveRotation;
import net.minecraft.world.entity.Relative;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Set;

/** Folds players into [0, N*16) with a vanilla relative teleport. */
@Mixin(ServerGamePacketListenerImpl.class)
public abstract class ServerGamePacketListenerImplMixin {
    @Shadow public ServerPlayer player;
    @Shadow private Vec3 awaitingPositionFromClient;

    @Shadow public abstract boolean hasClientLoaded();

    @Shadow public abstract void teleport(PositionMoveRotation destination, Set<Relative> relatives);

    /**
     * Each tick, if the player is outside the world, teleports them by the whole world offset with
     * all flags relative. The client applies the offset to its own position and the server's move
     * validation stays valid. Skipped while a teleport is pending, before the client loaded, and while riding.
     */
    @Inject(method = "tick()V", at = @At("HEAD"))
    private void citadel$foldPlayerIntoWorld(CallbackInfo ci) {
        WorldWrap wrap = WorldWrap.of(this.player);
        if (!wrap.enabled() || this.awaitingPositionFromClient != null || !this.hasClientLoaded() || this.player.isPassenger()) return;

        double shiftX = wrap.blockCoordinate(this.player.getX()) - this.player.getX();
        double shiftZ = wrap.blockCoordinate(this.player.getZ()) - this.player.getZ();
        if (shiftX == 0 && shiftZ == 0) return;

        this.teleport(new PositionMoveRotation(new Vec3(shiftX, 0, shiftZ), Vec3.ZERO, 0.0F, 0.0F), Relative.ALL);
    }
}
