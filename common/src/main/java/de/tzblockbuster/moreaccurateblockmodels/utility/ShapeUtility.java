package de.tzblockbuster.moreaccurateblockmodels.utility;

import com.mojang.logging.LogUtils;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.joml.*;

import java.lang.Math;

public class ShapeUtility {


    public static VoxelShape rotate(VoxelShape shape, Vector3i rotation, Vector3d offset) {
        VoxelShape rotatedShape = Shapes.empty();
        if (rotation.x % 90 != 0 || rotation.y % 90 != 0 || rotation.z % 90 != 0) {
            throw new IllegalArgumentException("Rotation must be a multiple of 90 degrees");
        }

        for (AABB aabb : shape.toAabbs()) {

            Vector3d min = new Vector3d(aabb.minX, aabb.minY, aabb.minZ);
            Vector3d max = new Vector3d(aabb.maxX, aabb.maxY, aabb.maxZ);

            min = min.sub(offset);
            max = max.sub(offset);

            min = min.rotateX(Math.toRadians(rotation.x)).rotateY(Math.toRadians(rotation.y)).rotateZ(Math.toRadians(rotation.z));
            max = max.rotateX(Math.toRadians(rotation.x)).rotateY(Math.toRadians(rotation.y)).rotateZ(Math.toRadians(rotation.z));

            min = min.add(offset);
            max = max.add(offset);

            rotatedShape = Shapes.or(rotatedShape, Shapes.box(
                    Math.min(min.x, max.x), Math.min(min.y, max.y), Math.min(min.z, max.z),
                    Math.max(min.x, max.x), Math.max(min.y, max.y), Math.max(min.z, max.z)
            ));

        }

        return rotatedShape;
    }

    public static VoxelShape rotate(VoxelShape shape, Vector3i rotation) {
        Vec3 center = shape.bounds().getCenter();
        return rotate(shape, rotation, new Vector3d(center.x, center.y, center.z));
    }

}
