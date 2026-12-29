package com.restonic4.citadel.mixin.worldwrap.wrapping;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.restonic4.citadel.core.worldwrap.wrapping.WorldWrap;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.players.PlayerList;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

/** Server effect broadcasts reach players near an effect across an edge. */
@Mixin(PlayerList.class)
public abstract class PlayerListMixin {
    @Shadow public abstract MinecraftServer getServer();

    /**
     * {@code broadcast} tests the player's raw position against the effect position, and the packet
     * carries the effect position. Uses the player x nearest the effect.
     */
    @WrapOperation(
            method = "broadcast(Lnet/minecraft/world/entity/player/Player;DDDDLnet/minecraft/resources/ResourceKey;Lnet/minecraft/network/protocol/Packet;)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerPlayer;getX()D"),
            require = 1
    )
    private double citadel$playerXNearestToEffect(ServerPlayer player, Operation<Double> original, @Local(argsOnly = true, name = "x") double effectX, @Local(argsOnly = true, name = "dimension") ResourceKey<Level> dimension) {
        return WorldWrap.forDimension(dimension, this.getServer().registryAccess()).nearestAliasCoordinate(original.call(player), effectX);
    }

    /** Same as {@code citadel$playerXNearestToEffect}, for z. */
    @WrapOperation(
            method = "broadcast(Lnet/minecraft/world/entity/player/Player;DDDDLnet/minecraft/resources/ResourceKey;Lnet/minecraft/network/protocol/Packet;)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerPlayer;getZ()D"),
            require = 1
    )
    private double citadel$playerZNearestToEffect(ServerPlayer player, Operation<Double> original, @Local(argsOnly = true, name = "z") double effectZ, @Local(argsOnly = true, name = "dimension") ResourceKey<Level> dimension) {
        return WorldWrap.forDimension(dimension, this.getServer().registryAccess()).nearestAliasCoordinate(original.call(player), effectZ);
    }
}
