package com.restonic4.citadel.mixin.worldwrap.wrapping;

import com.restonic4.citadel.core.worldwrap.wrapping.WantedPositionAlias;
import com.restonic4.citadel.core.worldwrap.wrapping.WorldWrap;
import net.minecraft.world.entity.ai.control.MoveControl;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

/** Move control whose wanted position follows the mob's frame. */
@Mixin(MoveControl.class)
public abstract class MoveControlMixin implements WantedPositionAlias {
    @Shadow protected double wantedX;
    @Shadow protected double wantedZ;

    /**
     * Moves the stored wanted x/z to the copy nearest the reference, so a target set across an edge
     * does not send the mob the long way.
     */
    @Override
    public void citadel$alignWantedPosition(WorldWrap wrap, double referenceX, double referenceZ) {
        this.wantedX = wrap.nearestAliasCoordinate(this.wantedX, referenceX);
        this.wantedZ = wrap.nearestAliasCoordinate(this.wantedZ, referenceZ);
    }
}
