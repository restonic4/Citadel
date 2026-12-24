package com.restonic4.citadel.mixin.worldwrap.wrapping;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.restonic4.citadel.core.worldwrap.wrapping.ClientWrap;
import com.restonic4.citadel.core.worldwrap.wrapping.WorldWrap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.gizmos.DrawableGizmoPrimitives;
import net.minecraft.gizmos.TextGizmo;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

import java.util.ArrayList;
import java.util.List;

/**
 * Every debug renderer draws through these primitives with absolute positions, which are in
 * the server's frame while the camera is in the continuous one. Each primitive is drawn at every
 * copy of its position near the camera (or at the nearest copy if none is near), which fixes hitboxes,
 * chunk borders, paths and the rest at once.
 */
@Mixin(DrawableGizmoPrimitives.class)
public class DrawableGizmoPrimitivesMixin {
    /** Copies farther than this from the camera are only drawn if no nearer copy exists. */
    @Unique private static final double CITADEL$REACH = 256.0;

    @WrapMethod(method = "addPoint(Lnet/minecraft/world/phys/Vec3;IF)V")
    private void citadel$point(Vec3 pos, int color, float size, Operation<Void> original) {
        for (double[] shift : citadel$shifts(pos)) {
            original.call(citadel$moved(pos, shift), color, size);
        }
    }

    @WrapMethod(method = "addLine(Lnet/minecraft/world/phys/Vec3;Lnet/minecraft/world/phys/Vec3;IF)V")
    private void citadel$line(Vec3 start, Vec3 end, int color, float width, Operation<Void> original) {
        for (double[] shift : citadel$shifts(start)) {
            original.call(citadel$moved(start, shift), citadel$moved(end, shift), color, width);
        }
    }

    @WrapMethod(method = "addTriangleFan([Lnet/minecraft/world/phys/Vec3;I)V")
    private void citadel$triangleFan(Vec3[] points, int color, Operation<Void> original) {
        for (double[] shift : citadel$shifts(points[0])) {
            Vec3[] moved = new Vec3[points.length];
            for (int i = 0; i < points.length; i++) {
                moved[i] = citadel$moved(points[i], shift);
            }
            original.call(moved, color);
        }
    }

    @WrapMethod(method = "addQuad(Lnet/minecraft/world/phys/Vec3;Lnet/minecraft/world/phys/Vec3;Lnet/minecraft/world/phys/Vec3;Lnet/minecraft/world/phys/Vec3;I)V")
    private void citadel$quad(Vec3 a, Vec3 b, Vec3 c, Vec3 d, int color, Operation<Void> original) {
        for (double[] shift : citadel$shifts(a)) {
            original.call(citadel$moved(a, shift), citadel$moved(b, shift), citadel$moved(c, shift), citadel$moved(d, shift), color);
        }
    }

    @WrapMethod(method = "addText(Lnet/minecraft/world/phys/Vec3;Ljava/lang/String;Lnet/minecraft/gizmos/TextGizmo$Style;)V")
    private void citadel$text(Vec3 pos, String text, TextGizmo.Style style, Operation<Void> original) {
        for (double[] shift : citadel$shifts(pos)) {
            original.call(citadel$moved(pos, shift), text, style);
        }
    }

    @Unique
    private static Vec3 citadel$moved(Vec3 position, double[] shift) {
        return shift[0] == 0 && shift[1] == 0 ? position : position.add(shift[0], 0, shift[1]);
    }

    /** Whole world offsets, in blocks, that put a copy of the anchor near the camera (just the nearest copy if none is near). */
    @Unique
    private static List<double[]> citadel$shifts(Vec3 anchor) {
        WorldWrap wrap = ClientWrap.current();
        if (!wrap.enabled()) return List.of(new double[]{0, 0});

        Vec3 camera = Minecraft.getInstance().gameRenderer.mainCamera().position();
        double period = wrap.blockSize();
        int minX = (int) Math.ceil((camera.x - CITADEL$REACH - anchor.x) / period);
        int maxX = (int) Math.floor((camera.x + CITADEL$REACH - anchor.x) / period);
        int minZ = (int) Math.ceil((camera.z - CITADEL$REACH - anchor.z) / period);
        int maxZ = (int) Math.floor((camera.z + CITADEL$REACH - anchor.z) / period);

        List<double[]> shifts = new ArrayList<>();
        for (int kx = minX; kx <= maxX; kx++) {
            for (int kz = minZ; kz <= maxZ; kz++) {
                shifts.add(new double[]{kx * period, kz * period});
            }
        }

        if (shifts.isEmpty()) {
            shifts.add(new double[]{wrap.nearestAliasShift(anchor.x, camera.x), wrap.nearestAliasShift(anchor.z, camera.z)});
        }
        return shifts;
    }
}
