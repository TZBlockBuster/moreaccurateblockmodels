package de.tzblockbuster.moreaccurateblockmodels.mixin;

import com.mojang.logging.LogUtils;
import com.mojang.math.OctahedralGroup;
import de.tzblockbuster.moreaccurateblockmodels.utility.ShapeUtility;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Tuple;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.block.state.properties.DoorHingeSide;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.joml.Vector3d;
import org.joml.Vector3i;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

@Mixin(TrapDoorBlock.class)
public class TrapDoorBlockMixin {

    @Final
    @Shadow()
    private BlockSetType type;

    @Unique
    private static final Map<BlockSetType, Map<Direction, VoxelShape>> OPEN_SHAPE_BY_TYPE = new HashMap<>();
    @Unique
    private static final Map<BlockSetType, Map<Direction, VoxelShape>> TOP_SHAPE_BY_TYPE = new HashMap<>();
    @Unique
    private static final Map<BlockSetType, Map<Direction, VoxelShape>> BOTTOM_SHAPE_BY_TYPE = new HashMap<>();


    @Inject(method = "getShape", at = @At("HEAD"), cancellable = true)
    public void moreaccurateblockmodels$getShape(BlockState blockState, BlockGetter blockGetter, BlockPos blockPos, CollisionContext collisionContext, CallbackInfoReturnable<VoxelShape> cir) {
        cir.cancel();
        if (!OPEN_SHAPE_BY_TYPE.containsKey(type)) {
            OPEN_SHAPE_BY_TYPE.put(type, moreaccurateblockmodels$getShapeByType(type, true, Half.TOP));
        }

        if (!TOP_SHAPE_BY_TYPE.containsKey(type)) {
            TOP_SHAPE_BY_TYPE.put(type, moreaccurateblockmodels$getShapeByType(type, false, Half.TOP));
            LogUtils.getLogger().info("Generated top shapes for trapdoor type {}: {}", type, TOP_SHAPE_BY_TYPE.get(type));
        }

        if (!BOTTOM_SHAPE_BY_TYPE.containsKey(type)) {
            BOTTOM_SHAPE_BY_TYPE.put(type, moreaccurateblockmodels$getShapeByType(type, false, Half.BOTTOM));
            LogUtils.getLogger().info("Generated bottom shapes for trapdoor type {}: {}", type, BOTTOM_SHAPE_BY_TYPE.get(type));
        }

        Direction direction = blockState.getValue(TrapDoorBlock.FACING);
        if (blockState.getValue(TrapDoorBlock.OPEN)) {
            cir.setReturnValue(OPEN_SHAPE_BY_TYPE.get(type).get(direction));
        } else if (blockState.getValue(TrapDoorBlock.HALF) == Half.TOP) {
            cir.setReturnValue(BOTTOM_SHAPE_BY_TYPE.get(type).get(direction));
        } else {
            cir.setReturnValue(TOP_SHAPE_BY_TYPE.get(type).get(direction));
        }
    }


    @Unique
    private static Map<Direction, VoxelShape> moreaccurateblockmodels$getShapeByType(BlockSetType type, boolean open, Half half) {
        VoxelShape shape = Block.boxZ(16.0F, 13.0F, 16.0F);

        if (type == BlockSetType.IRON || type == BlockSetType.OAK) {
            shape = Shapes.join(shape, Shapes.or(
                    Shapes.box(3 / 16F, 3 / 16F, 13 / 16F, 6 / 16F, 6 / 16F, 16 / 16F),
                    Shapes.box(10 / 16F, 3 / 16F, 13 / 16F, 13 / 16F, 6 / 16F, 16 / 16F),
                    Shapes.box(3 / 16F, 10 / 16F, 13 / 16F, 6 / 16F, 13 / 16F, 16 / 16F),
                    Shapes.box(10 / 16F, 10 / 16F, 13 / 16F, 13 / 16F, 13 / 16F, 16 / 16F)
            ), BooleanOp.ONLY_FIRST);
        } else if (type == BlockSetType.JUNGLE) {
            shape = Shapes.join(shape, Shapes.or(
                    Shapes.box(4 / 16F, 9 / 16F, 13 / 16F, 5 / 16F, 11 / 16F, 16 / 16F),
                    Shapes.box(5 / 16F, 9 / 16F, 13 / 16F, 6 / 16F, 12 / 16F, 16 / 16F),

                    Shapes.box(7 / 16F, 9 / 16F, 13 / 16F, 9 / 16F, 12 / 16F, 16 / 16F),

                    Shapes.box(10 / 16F, 9 / 16F, 13 / 16F, 11 / 16F, 12 / 16F, 16 / 16F),
                    Shapes.box(11 / 16F, 9 / 16F, 13 / 16F, 12 / 16F, 11 / 16F, 16 / 16F),

                    Shapes.box(3 / 16F, 5 / 16F, 13 / 16F, 4 / 16F, 7 / 16F, 16 / 16F),
                    Shapes.box(4 / 16F, 4 / 16F, 13 / 16F, 5 / 16F, 7 / 16F, 16 / 16F),
                    Shapes.box(5 / 16F, 3 / 16F, 13 / 16F, 6 / 16F, 7 / 16F, 16 / 16F),

                    Shapes.box(7 / 16F, 3 / 16F, 13 / 16F, 9 / 16F, 7 / 16F, 16 / 16F),

                    Shapes.box(10 / 16F, 3 / 16F, 13 / 16F, 11 / 16F, 7 / 16F, 16 / 16F),
                    Shapes.box(11 / 16F, 4 / 16F, 13 / 16F, 12 / 16F, 7 / 16F, 16 / 16F),
                    Shapes.box(12 / 16F, 5 / 16F, 13 / 16F, 13 / 16F, 7 / 16F, 16 / 16F)
            ), BooleanOp.ONLY_FIRST);
        } else if (type == BlockSetType.ACACIA) {
            shape = Shapes.join(shape, Shapes.or(
                    Shapes.box(2 / 16F, 3 / 16F, 13 / 16F, 4 / 16F, 13 / 16F, 16 / 16F),
                    Shapes.box(7 / 16F, 3 / 16F, 13 / 16F, 9 / 16F, 13 / 16F, 16 / 16F),
                    Shapes.box(12 / 16F, 3 / 16F, 13 / 16F, 14 / 16F, 13 / 16F, 16 / 16F)
            ), BooleanOp.ONLY_FIRST);
        } else if (type == BlockSetType.COPPER) {
            shape = Shapes.join(shape, Shapes.or(
                    Shapes.box(5 / 16F, 3 / 16F, 13 / 16F, 11 / 16F, 4 / 16F, 16 / 16F),
                    Shapes.box(6 / 16F, 4 / 16F, 13 / 16F, 10 / 16F, 5 / 16F, 16 / 16F),
                    Shapes.box(7 / 16F, 5 / 16F, 13 / 16F, 9 / 16F, 6 / 16F, 16 / 16F),

                    Shapes.box(7 / 16F, 10 / 16F, 13 / 16F, 9 / 16F, 11 / 16F, 16 / 16F),
                    Shapes.box(6 / 16F, 11 / 16F, 13 / 16F, 10 / 16F, 12 / 16F, 16 / 16F),
                    Shapes.box(5 / 16F, 12 / 16F, 13 / 16F, 11 / 16F, 13 / 16F, 16 / 16F),

                    Shapes.box(7 / 16F, 7 / 16F, 13 / 16F, 9 / 16F, 9 / 16F, 16 / 16F),

                    Shapes.box(3 / 16F, 5 / 16F, 13 / 16F, 4 / 16F, 11 / 16F, 16 / 16F),
                    Shapes.box(4 / 16F, 6 / 16F, 13 / 16F, 5 / 16F, 10 / 16F, 16 / 16F),
                    Shapes.box(5 / 16F, 7 / 16F, 13 / 16F, 6 / 16F, 9 / 16F, 16 / 16F),

                    Shapes.box(10 / 16F, 7 / 16F, 13 / 16F, 11 / 16F, 9 / 16F, 16 / 16F),
                    Shapes.box(11 / 16F, 6 / 16F, 13 / 16F, 12 / 16F, 10 / 16F, 16 / 16F),
                    Shapes.box(12 / 16F, 5 / 16F, 13 / 16F, 13 / 16F, 11 / 16F, 16 / 16F)
            ), BooleanOp.ONLY_FIRST);
        } else if (type == BlockSetType.BAMBOO) {
            shape = Shapes.join(shape, Shapes.or(
                    Shapes.box(3 / 16F, 3 / 16F, 13 / 16F, 4 / 16F, 4 / 16F, 16 / 16F),
                    Shapes.box(5 / 16F, 3 / 16F, 13 / 16F, 6 / 16F, 4 / 16F, 16 / 16F),
                    Shapes.box(3 / 16F, 5 / 16F, 13 / 16F, 4 / 16F, 6 / 16F, 16 / 16F),
                    Shapes.box(5 / 16F, 5 / 16F, 13 / 16F, 6 / 16F, 6 / 16F, 16 / 16F),

                    Shapes.box(10 / 16F, 3 / 16F, 13 / 16F, 11 / 16F, 4 / 16F, 16 / 16F),
                    Shapes.box(12 / 16F, 3 / 16F, 13 / 16F, 13 / 16F, 4 / 16F, 16 / 16F),
                    Shapes.box(10 / 16F, 5 / 16F, 13 / 16F, 11 / 16F, 6 / 16F, 16 / 16F),
                    Shapes.box(12 / 16F, 5 / 16F, 13 / 16F, 13 / 16F, 6 / 16F, 16 / 16F),

                    Shapes.box(3 / 16F, 10 / 16F, 13 / 16F, 4 / 16F, 11 / 16F, 16 / 16F),
                    Shapes.box(5 / 16F, 10 / 16F, 13 / 16F, 6 / 16F, 11 / 16F, 16 / 16F),
                    Shapes.box(3 / 16F, 12 / 16F, 13 / 16F, 4 / 16F, 13 / 16F, 16 / 16F),
                    Shapes.box(5 / 16F, 12 / 16F, 13 / 16F, 6 / 16F, 13 / 16F, 16 / 16F),

                    Shapes.box(10 / 16F, 10 / 16F, 13 / 16F, 11 / 16F, 11 / 16F, 16 / 16F),
                    Shapes.box(12 / 16F, 10 / 16F, 13 / 16F, 13 / 16F, 11 / 16F, 16 / 16F),
                    Shapes.box(10 / 16F, 12 / 16F, 13 / 16F, 11 / 16F, 13 / 16F, 16 / 16F),
                    Shapes.box(12 / 16F, 12 / 16F, 13 / 16F, 13 / 16F, 13 / 16F, 16 / 16F),

                    Shapes.box(7 / 16F, 3 / 16F, 13 / 16F, 9 / 16F, 4 / 16F, 16 / 16F),
                    Shapes.box(7 / 16F, 12 / 16F, 13 / 16F, 9 / 16F, 13 / 16F, 16 / 16F),

                    Shapes.box(3 / 16F, 7 / 16F, 13 / 16F, 4 / 16F, 9 / 16F, 16 / 16F),
                    Shapes.box(12 / 16F, 7 / 16F, 13 / 16F, 13 / 16F, 9 / 16F, 16 / 16F),

                    Shapes.box(7 / 16F, 5 / 16F, 13 / 16F, 9 / 16F, 11 / 16F, 16 / 16F),
                    Shapes.box(5 / 16F, 7 / 16F, 13 / 16F, 11 / 16F, 9 / 16F, 16 / 16F)
            ), BooleanOp.ONLY_FIRST);
        } else if (type == BlockSetType.MANGROVE) {
            shape = Shapes.join(shape, Shapes.or(
                    Shapes.box(5 / 16f, 6 / 16f, 13 / 16f, 11 / 16f, 10 / 16f, 16 / 16f),
                    Shapes.box(6 / 16f, 5 / 16f, 13 / 16f, 10 / 16f, 11 / 16f, 16 / 16f)
            ), BooleanOp.ONLY_FIRST);
        } else if (type == BlockSetType.CHERRY) {
            shape = Shapes.join(shape, Shapes.or(
                    Shapes.box(4 / 16f, 4 / 16f, 13 / 16f, 6 / 16f, 6 / 16f, 16 / 16f),
                    Shapes.box(4 / 16f, 7 / 16f, 13 / 16f, 6 / 16f, 9 / 16f, 16 / 16f),
                    Shapes.box(4 / 16f, 10 / 16f, 13 / 16f, 6 / 16f, 12 / 16f, 16 / 16f),

                    Shapes.box(7 / 16f, 4 / 16f, 13 / 16f, 9 / 16f, 6 / 16f, 16 / 16f),
                    Shapes.box(7 / 16f, 7 / 16f, 13 / 16f, 9 / 16f, 9 / 16f, 16 / 16f),
                    Shapes.box(7 / 16f, 10 / 16f, 13 / 16f, 9 / 16f, 12 / 16f, 16 / 16f),

                    Shapes.box(10 / 16f, 4 / 16f, 13 / 16f, 12 / 16f, 6 / 16f, 16 / 16f),
                    Shapes.box(10 / 16f, 7 / 16f, 13 / 16f, 12 / 16f, 9 / 16f, 16 / 16f),
                    Shapes.box(10 / 16f, 10 / 16f, 13 / 16f, 12 / 16f, 12 / 16f, 16 / 16f)
            ), BooleanOp.ONLY_FIRST);
        } else if (type == BlockSetType.CRIMSON) {
            shape = Shapes.join(shape, Shapes.or(
                    Shapes.box(3 / 16f, 3 / 16f, 13 / 16f, 13 / 16f, 4 / 16f, 16 / 16f),
                    Shapes.box(3 / 16f, 7 / 16f, 13 / 16f, 13 / 16f, 9 / 16f, 16 / 16f),
                    Shapes.box(3 / 16f, 12 / 16f, 13 / 16f, 13 / 16f, 13 / 16f, 16 / 16f)
            ), BooleanOp.ONLY_FIRST);
        }

        if (!open) {
            if (half == Half.TOP) {
                shape = ShapeUtility.rotate(shape, new Vector3i(90, 180, 0), new Vector3d(.5f, .5, .5f));
            } else {
                shape = ShapeUtility.rotate(shape, new Vector3i(-90, 0, 0), new Vector3d(.5f, .5, .5f));
            }
        }
        return Shapes.rotateHorizontal(shape);
    }

}
