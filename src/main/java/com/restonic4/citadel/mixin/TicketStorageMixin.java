package com.restonic4.citadel.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.server.level.Ticket;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.TicketStorage;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(TicketStorage.class)
public class TicketStorageMixin {
    @WrapMethod(method = "addTicket(JLnet/minecraft/server/level/Ticket;)Z")
    private boolean a(long key, Ticket ticket, Operation<Boolean> original) {
        return original.call(ChunkPos.pack(0, 0), ticket);
    }

    @WrapMethod(method = "removeTicket(JLnet/minecraft/server/level/Ticket;)Z")
    private boolean b(long key, Ticket ticket, Operation<Boolean> original) {
        return original.call(ChunkPos.pack(0, 0), ticket);
    }

    @WrapMethod(method = "getTicketLevelAt(JZ)I")
    private int c(long key, boolean simulation, Operation<Integer> original) {
        return original.call(ChunkPos.pack(0, 0), simulation);
    }
}
