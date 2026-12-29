package dev.hubcolor.esp;

import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public final class BoxGeometry {
    private BoxGeometry() {}

    /** Translate the real bounds, retaining offsets and the current pose/size. */
    public static AABB relative(AABB bounds, Vec3 camera, Vec3 current,
                                double oldX, double oldY, double oldZ, float progress) {
        double remaining = 1.0 - progress;
        return bounds.move(
                (oldX - current.x) * remaining - camera.x,
                (oldY - current.y) * remaining - camera.y,
                (oldZ - current.z) * remaining - camera.z);
    }

    @FunctionalInterface
    public interface Segment {
        void line(float x, float y, float z, float x2, float y2, float z2);
    }

    public static void edges(AABB box, Segment out) {
        float x0 = (float) box.minX, x1 = (float) box.maxX;
        float y0 = (float) box.minY, y1 = (float) box.maxY;
        float z0 = (float) box.minZ, z1 = (float) box.maxZ;
        // Four edges parallel to each axis, all oriented in the positive direction.
        for (int i = 0; i < 4; i++) {
            float x = (i & 1) == 0 ? x0 : x1;
            float y = (i & 2) == 0 ? y0 : y1;
            float z = (i & 1) == 0 ? z0 : z1;
            out.line(x0, y, z, x1, y, z);
            float otherZ = (i & 2) == 0 ? z0 : z1;
            out.line(x, y0, otherZ, x, y1, otherZ);
            out.line(x, y, z0, x, y, z1);
        }
    }
}
