package com.restonic4.citadel.mixin.worldwrap.wrapping;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.restonic4.citadel.core.worldwrap.wrapping.ClientWrap;
import net.minecraft.client.multiplayer.prediction.BlockStatePredictionHandler;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;

/** Client block prediction is keyed by canonical position. */
@Mixin(BlockStatePredictionHandler.class)
public class BlockStatePredictionHandlerMixin {
    /**
     * The client remembers a predicted change by the real position, but the server confirms it at
     * the canonical one. Folding both ends lets the confirmation clear the prediction (otherwise a
     * broken block reappears as a ghost).
     */
    @WrapMethod(method = "retainKnownServerState(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/client/player/LocalPlayer;)V")
    private void citadel$retainAtCanonicalPos(BlockPos pos, BlockState state, LocalPlayer player, Operation<Void> original) {
        original.call(ClientWrap.current().block(pos), state, player);
    }

    /** Counterpart of {@code citadel$retainAtCanonicalPos} for the server's confirmation. */
    @WrapMethod(method = "updateKnownServerState(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;)Z")
    private boolean citadel$updateAtCanonicalPos(BlockPos pos, BlockState blockState, Operation<Boolean> original) {
        return original.call(ClientWrap.current().block(pos), blockState);
    }
}
