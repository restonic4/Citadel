package com.restonic4.citadel.mixin.worldwrap.wrapping;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.restonic4.citadel.core.worldwrap.wrapping.PathFrame;
import com.restonic4.citadel.core.worldwrap.wrapping.WorldWrap;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.level.pathfinder.Node;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

import java.util.HashSet;
import java.util.Set;

/** Path navigation works with the nearest copies of its targets and keeps its path when the mob folds. */
@Mixin(PathNavigation.class)
public abstract class PathNavigationMixin implements PathFrame {
    @Final @Shadow protected Mob mob;
    @Shadow protected Path path;
    @Shadow private BlockPos targetPos;

    /**
     * Every {@code createPath} variant funnels here. Maps the target positions to the copies
     * nearest the mob, so the pathfinder heads toward a target across an edge instead of away.
     */
    @WrapMethod(method = "createPath(Ljava/util/Set;IZIF)Lnet/minecraft/world/level/pathfinder/Path;")
    private Path citadel$createPathToNearestCopies(
            Set<BlockPos> targets,
            int radiusOffset,
            boolean above,
            int reachRange,
            float maxPathLength,
            Operation<Path> original
    ) {
        WorldWrap wrap = WorldWrap.of(this.mob);
        if (!wrap.enabled()) {
            return original.call(targets, radiusOffset, above, reachRange, maxPathLength);
        }

        Vec3 from = this.mob.position();
        Set<BlockPos> nearest = new HashSet<>();
        boolean changed = false;
        for (BlockPos target : targets) {
            BlockPos alias = wrap.nearestAlias(target, from);
            changed |= !alias.equals(target);
            nearest.add(alias);
        }
        return original.call(changed ? nearest : targets, radiusOffset, above, reachRange, maxPathLength);
    }

    /**
     * Shifts the live path and its target by whole worlds when the mob folds, so it keeps walking
     * instead of stopping and re-planning.
     */
    @Override
    public void citadel$shiftPath(int shiftX, int shiftZ) {
        if (this.path != null) {
            for (int i = 0; i < this.path.getNodeCount(); i++) {
                Node node = this.path.getNode(i);
                this.path.replaceNode(i, node.cloneAndMove(node.x + shiftX, node.y, node.z + shiftZ));
            }
        }
        if (this.targetPos != null) {
            this.targetPos = this.targetPos.offset(shiftX, 0, shiftZ);
        }
    }
}
