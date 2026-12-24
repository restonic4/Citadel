package com.restonic4.citadel.mixin.worldwrap.wrapping;

import com.restonic4.citadel.core.worldwrap.wrapping.WorldWrap;
import com.restonic4.citadel.core.worldwrap.wrapping.WrapAware;
import net.minecraft.server.level.SimulationChunkTracker;
import net.minecraft.world.level.TicketStorage;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

/** The simulation tracker follows the wrap of the ticket storage it reads. */
@Mixin(SimulationChunkTracker.class)
public class SimulationChunkTrackerMixin implements WrapAware {
    @Shadow @Final private TicketStorage ticketStorage;

    @Override
    public WorldWrap citadel$wrap() {
        return WorldWrap.of(this.ticketStorage);
    }
}
