package com.restonic4.citadel.mixin.worldwrap.wrapping;

import com.restonic4.citadel.core.worldwrap.wrapping.WorldWrap;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.restonic4.citadel.core.worldwrap.wrapping.WrapAware;
import net.minecraft.server.level.Ticket;
import net.minecraft.world.level.TicketStorage;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

/** Chunk tickets are stored per canonical chunk. */
@Mixin(TicketStorage.class)
public class TicketStorageMixin implements WrapAware {
    @Unique private WorldWrap citadel$wrap = WorldWrap.OFF;

    @Override
    public WorldWrap citadel$wrap() {
        return this.citadel$wrap;
    }

    @Override
    public void citadel$bindWrap(WorldWrap wrap) {
        this.citadel$wrap = wrap;
    }

    /** Adds the ticket to the canonical chunk. */
    @WrapMethod(method = "addTicket(JLnet/minecraft/server/level/Ticket;)Z")
    private boolean citadel$wrapAddTicket(long key, Ticket ticket, Operation<Boolean> original) {
        return original.call(this.citadel$wrap.chunk(key), ticket);
    }

    /** Removes the ticket from the canonical chunk. */
    @WrapMethod(method = "removeTicket(JLnet/minecraft/server/level/Ticket;)Z")
    private boolean citadel$wrapRemoveTicket(long key, Ticket ticket, Operation<Boolean> original) {
        return original.call(this.citadel$wrap.chunk(key), ticket);
    }

    /** Ticket level of an alias chunk is the canonical chunk's. */
    @WrapMethod(method = "getTicketLevelAt(JZ)I")
    private int citadel$wrapGetTicketLevelAt(long key, boolean simulation, Operation<Integer> original) {
        return original.call(this.citadel$wrap.chunk(key), simulation);
    }
}
