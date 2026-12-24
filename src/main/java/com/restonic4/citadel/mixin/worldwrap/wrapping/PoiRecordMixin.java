package com.restonic4.citadel.mixin.worldwrap.wrapping;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.restonic4.citadel.core.worldwrap.wrapping.PoiRecordView;
import net.minecraft.world.entity.ai.village.poi.PoiRecord;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

/** A record seen from across an edge keeps no state of its own, tickets are taken from and given back to the stored one. */
@Mixin(PoiRecord.class)
public abstract class PoiRecordMixin implements PoiRecordView {
    @Unique private PoiRecord citadel$source;

    @Shadow protected abstract boolean acquireTicket();

    @Shadow protected abstract boolean releaseTicket();

    @Override
    public void citadel$bindSource(PoiRecord source) {
        this.citadel$source = source;
    }

    @Override
    public boolean citadel$acquireTicket() {
        return this.acquireTicket();
    }

    @Override
    public boolean citadel$releaseTicket() {
        return this.releaseTicket();
    }

    @WrapMethod(method = "acquireTicket()Z")
    private boolean citadel$acquireOnSource(Operation<Boolean> original) {
        return this.citadel$source != null ? ((PoiRecordView) this.citadel$source).citadel$acquireTicket() : original.call();
    }

    @WrapMethod(method = "releaseTicket()Z")
    private boolean citadel$releaseOnSource(Operation<Boolean> original) {
        return this.citadel$source != null ? ((PoiRecordView) this.citadel$source).citadel$releaseTicket() : original.call();
    }

    @WrapMethod(method = "hasSpace()Z")
    private boolean citadel$hasSpaceOnSource(Operation<Boolean> original) {
        return this.citadel$source != null ? this.citadel$source.hasSpace() : original.call();
    }

    @WrapMethod(method = "isOccupied()Z")
    private boolean citadel$isOccupiedOnSource(Operation<Boolean> original) {
        return this.citadel$source != null ? this.citadel$source.isOccupied() : original.call();
    }

    @SuppressWarnings("deprecation")
    @WrapMethod(method = "getFreeTickets()I")
    private int citadel$freeTicketsOnSource(Operation<Integer> original) {
        return this.citadel$source != null ? this.citadel$source.getFreeTickets() : original.call();
    }
}
