package com.restonic4.citadel.mixin.worldwrap.wrapping;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.restonic4.citadel.core.worldwrap.wrapping.AliasGrid;
import com.restonic4.citadel.core.worldwrap.wrapping.ClientWrap;
import com.restonic4.citadel.core.worldwrap.wrapping.WorldWrap;
import net.minecraft.client.Camera;
import net.minecraft.client.SectionUpdateTracker;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.state.MinecartRenderState;
import net.minecraft.client.renderer.state.level.LevelRenderState;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.chunk.SectionRenderDispatcher;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.extract.LevelExtractor;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/**
 * Client rendering.
 * Every alias section is meshed separately, so dirty marking, block entities and entities are handled per alias.
 */
@Mixin(LevelExtractor.class)
public class LevelExtractorMixin {
    @Shadow private SectionUpdateTracker sectionUpdateTracker;
    @Unique private final List<double[]> citadel$visibleCopies = new ArrayList<>();
    @Unique private double citadel$copyOffsetX;
    @Unique private double citadel$copyOffsetZ;

    /**
     * A block change dirties the render section of every alias in view, because each alias section
     * has its own mesh.
     */
    @WrapMethod(method = "blockChanged(Lnet/minecraft/core/BlockPos;I)V")
    private void citadel$blockChangedAtAllAliases(BlockPos pos, int updateFlags, Operation<Void> original) {
        this.citadel$forEachAliasInView(pos, alias -> original.call(alias, updateFlags));
    }

    /** Same as {@code citadel$blockChangedAtAllAliases}, for the {@code setBlockDirty} path. */
    @WrapMethod(method = "setBlockDirty(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/block/state/BlockState;)V")
    private void citadel$setBlockDirtyAtAllAliases(BlockPos pos, BlockState oldState, BlockState newState, Operation<Void> original) {
        this.citadel$forEachAliasInView(pos, alias -> original.call(alias, oldState, newState));
    }

    /** Calls the action for every alias of the block position inside the render grid. */
    @Unique
    private void citadel$forEachAliasInView(BlockPos pos, Consumer<BlockPos> action) {
        WorldWrap wrap = ClientWrap.current();
        if (!wrap.enabled() || !(this.sectionUpdateTracker instanceof AliasGrid grid)) {
            action.accept(pos);
            return;
        }

        SectionPos center = grid.citadel$gridCenter();
        int reach = grid.citadel$gridRadius() + 1;
        int period = wrap.sizeChunks() * 16;

        int minX = SectionPos.sectionToBlockCoord(center.x() - reach);
        int maxX = SectionPos.sectionToBlockCoord(center.x() + reach) + 15;
        int minZ = SectionPos.sectionToBlockCoord(center.z() - reach);
        int maxZ = SectionPos.sectionToBlockCoord(center.z() + reach) + 15;

        for (int x = citadel$firstAliasFrom(pos.getX(), minX, period); x <= maxX; x += period) {
            for (int z = citadel$firstAliasFrom(pos.getZ(), minZ, period); z <= maxZ; z += period) {
                action.accept(new BlockPos(x, pos.getY(), z));
            }
        }
    }

    /** First alias of a coordinate at or after the start of a range. */
    @Unique
    private static int citadel$firstAliasFrom(int coordinate, int rangeStart, int period) {
        return rangeStart + Math.floorMod(coordinate - rangeStart, period);
    }

    /** Uses the alias of the block entity that lies in the section being rendered. */
    @WrapOperation(
            method = "extractVisibleBlockEntities",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/level/block/entity/BlockEntity;getBlockPos()Lnet/minecraft/core/BlockPos;",
                    ordinal = 0
            ),
            require = 1
    )
    private BlockPos citadel$blockEntityPosInSection(
            BlockEntity blockEntity,
            Operation<BlockPos> original,
            @Local(name = "section") SectionRenderDispatcher.RenderSection section
    ) {
        return citadel$aliasInSection(ClientWrap.current(), original.call(blockEntity), section.getRenderOrigin());
    }

    /**
     * Extracts the block entity's render state for the alias in this section: shifts the camera so
     * the distance test uses the alias, and sets {@code state.blockPos} to it (the renderer
     * translates by that field).
     */
    @WrapOperation(
            method = "extractVisibleBlockEntities",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/renderer/blockentity/BlockEntityRenderDispatcher;tryExtractRenderState(Lnet/minecraft/world/level/block/entity/BlockEntity;FLnet/minecraft/client/renderer/feature/ModelFeatureRenderer$CrumblingOverlay;Z)Lnet/minecraft/client/renderer/blockentity/state/BlockEntityRenderState;",
                    ordinal = 0
            ),
            require = 1
    )
    private BlockEntityRenderState citadel$extractFromSectionAlias(
            BlockEntityRenderDispatcher dispatcher,
            BlockEntity blockEntity,
            float partialTicks,
            ModelFeatureRenderer.CrumblingOverlay breakProgress,
            boolean isGloballyRendered,
            Operation<BlockEntityRenderState> original,
            @Local(name = "section") SectionRenderDispatcher.RenderSection section,
            @Local(name = "cameraPos") Vec3 cameraPos
    ) {
        BlockPos canonical = blockEntity.getBlockPos();
        BlockPos alias = citadel$aliasInSection(ClientWrap.current(), canonical, section.getRenderOrigin());
        if (alias.equals(canonical)) {
            return original.call(dispatcher, blockEntity, partialTicks, breakProgress, isGloballyRendered);
        }

        dispatcher.prepare(cameraPos.subtract(alias.getX() - canonical.getX(), 0, alias.getZ() - canonical.getZ()));
        try {
            BlockEntityRenderState state = original.call(dispatcher, blockEntity, partialTicks, breakProgress, isGloballyRendered);
            if (state != null) {
                state.blockPos = alias;
            }
            return state;
        } finally {
            dispatcher.prepare(cameraPos);
        }
    }

    /** The alias of a canonical position inside a section's render origin. */
    @Unique
    private static BlockPos citadel$aliasInSection(WorldWrap wrap, BlockPos canonical, BlockPos sectionOrigin) {
        if (!wrap.enabled()) return canonical;

        int period = wrap.sizeChunks() * 16;
        int x = sectionOrigin.getX() + Math.floorMod(canonical.getX() - sectionOrigin.getX(), period);
        int z = sectionOrigin.getZ() + Math.floorMod(canonical.getZ() - sectionOrigin.getZ(), period);
        return new BlockPos(x, canonical.getY(), z);
    }

    /**
     * Tests each copy of the entity within render range, shifting the frustum and camera to that
     * copy, and records the visible ones. An entity is drawn once per visible copy.
     */
    @WrapOperation(
            method = "extractVisibleEntities",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/renderer/extract/LevelExtractor;isEntityVisible(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/client/renderer/culling/Frustum;DDDFJ)Z"
            ),
            require = 1
    )
    private boolean citadel$entityVisibleAtAnyCopy(
            LevelExtractor extractor,
            Entity entity,
            Frustum frustum,
            double camX,
            double camY,
            double camZ,
            float partialTicks,
            long chunkFadeDuration,
            Operation<Boolean> original
    ) {
        this.citadel$visibleCopies.clear();

        WorldWrap wrap = ClientWrap.current();
        if (!wrap.enabled()) {
            return original.call(extractor, entity, frustum, camX, camY, camZ, partialTicks, chunkFadeDuration);
        }

        double period = wrap.blockSize();
        double size = entity.getBoundingBox().getSize();
        if (Double.isNaN(size)) {
            size = 1.0;
        }
        double reach = size * 64.0 * Entity.getViewScale();
        int minX = (int) Math.ceil((camX - reach - entity.getX()) / period);
        int maxX = (int) Math.floor((camX + reach - entity.getX()) / period);
        int minZ = (int) Math.ceil((camZ - reach - entity.getZ()) / period);
        int maxZ = (int) Math.floor((camZ + reach - entity.getZ()) / period);

        double restoreX = frustum.getCamX();
        double restoreY = frustum.getCamY();
        double restoreZ = frustum.getCamZ();
        try {
            for (int kx = minX; kx <= maxX; kx++) {
                for (int kz = minZ; kz <= maxZ; kz++) {
                    double offsetX = kx * period;
                    double offsetZ = kz * period;
                    double dx = entity.getX() + offsetX - camX;
                    double dz = entity.getZ() + offsetZ - camZ;
                    if (dx * dx + dz * dz > reach * reach) {
                        continue;
                    }

                    this.citadel$copyOffsetX = offsetX;
                    this.citadel$copyOffsetZ = offsetZ;
                    frustum.prepare(camX - offsetX, camY, camZ - offsetZ);
                    if (original.call(extractor, entity, frustum, camX - offsetX, camY, camZ - offsetZ, partialTicks, chunkFadeDuration)) {
                        this.citadel$visibleCopies.add(new double[]{offsetX, offsetZ});
                    }
                }
            }
        } finally {
            this.citadel$copyOffsetX = 0;
            this.citadel$copyOffsetZ = 0;
            frustum.prepare(restoreX, restoreY, restoreZ);
        }
        return !this.citadel$visibleCopies.isEmpty();
    }

    /**
     * The "section compiled and visible" check must look at the copy's section, so adds the current
     * copy offset to the entity's block position.
     */
    @WrapOperation(
            method = "isEntityVisible",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;blockPosition()Lnet/minecraft/core/BlockPos;"),
            require = 1
    )
    private BlockPos citadel$copyBlockPosition(Entity entity, Operation<BlockPos> original) {
        BlockPos pos = original.call(entity);
        if (this.citadel$copyOffsetX == 0 && this.citadel$copyOffsetZ == 0) return pos;
        return pos.offset((int) this.citadel$copyOffsetX, 0, (int) this.citadel$copyOffsetZ);
    }

    /**
     * Produces one render state per visible copy, shifted to that copy.
     * Vanilla adds the first, the rest are added here.
     */
    @WrapOperation(
            method = "extractVisibleEntities",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/renderer/extract/LevelExtractor;extractEntity(Lnet/minecraft/world/entity/Entity;F)Lnet/minecraft/client/renderer/entity/state/EntityRenderState;"
            ),
            require = 1
    )
    private EntityRenderState citadel$extractAtVisibleCopies(
            LevelExtractor extractor,
            Entity entity,
            float partialTickTime,
            Operation<EntityRenderState> original,
            @Local(name = "output", argsOnly = true) LevelRenderState output,
            @Local(name = "cameraPos") Vec3 cameraPos
    ) {
        if (this.citadel$visibleCopies.isEmpty()) {
            return original.call(extractor, entity, partialTickTime);
        }

        EntityRenderState first = null;
        for (double[] copy : this.citadel$visibleCopies) {
            EntityRenderState state = original.call(extractor, entity, partialTickTime);
            if (copy[0] != 0 || copy[1] != 0) {
                state.x += copy[0];
                state.z += copy[1];
                if (state instanceof MinecartRenderState minecart) {
                    citadel$shiftMinecart(minecart, copy[0], copy[1]);
                }
                double dx = state.x - cameraPos.x;
                double dy = state.y - cameraPos.y;
                double dz = state.z - cameraPos.z;
                state.distanceToCameraSq = dx * dx + dy * dy + dz * dz;
            }
            if (first == null) {
                first = state;
            } else {
                output.entityRenderStates.add(state);
            }
        }
        return first;
    }

    /**
     * A minecart on a rail also carries absolute positions that the renderer subtracts from its own position.
     * They have to move with the copy or the cart is drawn a whole world away.
     */
    @Unique
    private static void citadel$shiftMinecart(MinecartRenderState minecart, double offsetX, double offsetZ) {
        minecart.renderPos = citadel$shifted(minecart.renderPos, offsetX, offsetZ);
        minecart.posOnRail = citadel$shifted(minecart.posOnRail, offsetX, offsetZ);
        minecart.frontPos = citadel$shifted(minecart.frontPos, offsetX, offsetZ);
        minecart.backPos = citadel$shifted(minecart.backPos, offsetX, offsetZ);
    }

    @Unique
    private static Vec3 citadel$shifted(Vec3 position, double offsetX, double offsetZ) {
        return position == null ? null : position.add(offsetX, 0, offsetZ);
    }

    /** The block outline is drawn at the copy of the targeted block nearest the camera. */
    @WrapOperation(
            method = "extractBlockOutline",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/phys/BlockHitResult;getBlockPos()Lnet/minecraft/core/BlockPos;"),
            require = 1
    )
    private BlockPos citadel$outlineAtCameraCopy(BlockHitResult hit, Operation<BlockPos> original, @Local(argsOnly = true, name = "camera") Camera camera) {
        return ClientWrap.current().nearestAlias(original.call(hit), camera.position());
    }

    /** Break overlays are drawn at the copy nearest the camera. */
    @WrapOperation(
            method = "extractBlockDestroyAnimation",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/core/BlockPos;of(J)Lnet/minecraft/core/BlockPos;"),
            require = 1
    )
    private BlockPos citadel$crackAtCameraCopy(long blockNode, Operation<BlockPos> original, @Local(argsOnly = true, name = "camera") Camera camera) {
        return ClientWrap.current().nearestAlias(original.call(blockNode), camera.position());
    }
}
