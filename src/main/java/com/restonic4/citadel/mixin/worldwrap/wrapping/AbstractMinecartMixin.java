package com.restonic4.citadel.mixin.worldwrap.wrapping;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.restonic4.citadel.core.worldwrap.wrapping.FoldDeferral;
import com.restonic4.citadel.core.worldwrap.wrapping.WorldWrap;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.vehicle.minecart.AbstractMinecart;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

/**
 * A minecart on rails compares its position after moving with the rail block it started the tick
 * on, and turns the difference into its speed. Folded in the middle of the tick, the difference is
 * a whole world and the cart is launched at twelve million blocks per tick. So its position is only
 * folded once the tick is over.
 */
@Mixin(AbstractMinecart.class)
public abstract class AbstractMinecartMixin implements FoldDeferral {
    @Unique private boolean citadel$foldDeferred;

    @Override
    public boolean citadel$foldDeferred() {
        return this.citadel$foldDeferred;
    }

    @WrapMethod(method = "tick()V")
    private void citadel$foldAfterTheTick(Operation<Void> original) {
        Entity self = (Entity) (Object) this;
        if (!WorldWrap.of(self).enabled() || self.level().isClientSide()) {
            original.call();
            return;
        }

        this.citadel$foldDeferred = true;
        try {
            original.call();
        } finally {
            this.citadel$foldDeferred = false;
        }

        self.setPos(self.getX(), self.getY(), self.getZ());
    }
}
