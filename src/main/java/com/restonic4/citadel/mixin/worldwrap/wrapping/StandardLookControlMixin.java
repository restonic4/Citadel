package com.restonic4.citadel.mixin.worldwrap.wrapping;

import com.restonic4.citadel.core.worldwrap.wrapping.WantedPositionAlias;
import com.restonic4.citadel.core.worldwrap.wrapping.WorldWrap;
import net.minecraft.world.entity.ai.control.StandardLookControl;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

/** Look control whose wanted position follows the mob's frame. */
@Mixin(StandardLookControl.class)
public abstract class StandardLookControlMixin implements WantedPositionAlias {
    @Shadow protected double wantedX;
    @Shadow protected double wantedZ;

    /**
     * Moves the stored wanted x/z to the copy nearest the reference, so a look target across an
     * edge does not turn the mob 180 degrees.
     */
    @Override
    public void citadel$alignWantedPosition(WorldWrap wrap, double referenceX, double referenceZ) {
        this.wantedX = wrap.nearestAliasCoordinate(this.wantedX, referenceX);
        this.wantedZ = wrap.nearestAliasCoordinate(this.wantedZ, referenceZ);
    }
}
