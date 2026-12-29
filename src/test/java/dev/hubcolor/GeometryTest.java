package dev.hubcolor;

import dev.hubcolor.esp.BoxGeometry;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.HashSet;

import static org.junit.jupiter.api.Assertions.*;

class GeometryTest {
    @Test void twelveDistinctEdgesAndThreeNeighborsPerCorner() {
        var segments = new HashSet<String>();
        var degree = new HashMap<String, Integer>();
        BoxGeometry.edges(new AABB(-1, 0, 3, 5, 2, 8), (x, y, z, a, b, c) -> {
            assertEquals(1, (x != a ? 1 : 0) + (y != b ? 1 : 0) + (z != c ? 1 : 0));
            String start = x + "," + y + "," + z;
            String end = a + "," + b + "," + c;
            assertTrue(segments.add(start + "->" + end));
            degree.merge(start, 1, Integer::sum);
            degree.merge(end, 1, Integer::sum);
        });
        assertEquals(12, segments.size());
        assertEquals(8, degree.size());
        assertTrue(degree.values().stream().allMatch(n -> n == 3));
    }

    @Test void interpolatesBeforeFloatConversionAndPreservesPose() {
        int base = 29_000_000;
        var bounds = new AABB(base + 0.125, 10, -5, base + 1.375, 11.5, -4);
        var current = new Vec3(base + 0.75, 10, -4.5);
        var camera = new Vec3(base, 8, 0);
        var box = BoxGeometry.relative(bounds, camera, current, base - 1.25, 12, -6.5, .25f);
        assertEquals(-1.375, box.minX);
        assertEquals(3.5, box.minY);
        assertEquals(-6.5, box.minZ);
        assertEquals(1.25, box.getXsize());
        assertEquals(1.5, box.getYsize());
        assertEquals(new Vec3(-0.75, 4.25, -6), box.getCenter());
    }
}
