package com.restonic4.citadel.mixin.worldwrap.wrapping;

import com.restonic4.citadel.core.worldwrap.wrapping.CanonicalPosition;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;

/** Lets {@code LevelChunkMixin} replace a block entity's position by its canonical one. */
@Mixin(BlockEntity.class)
public class BlockEntityMixin implements CanonicalPosition {
    @Shadow @Final @Mutable protected BlockPos worldPosition;

    @Override
    public void citadel$setWorldPosition(BlockPos pos) {
        this.worldPosition = pos;
    }
}
