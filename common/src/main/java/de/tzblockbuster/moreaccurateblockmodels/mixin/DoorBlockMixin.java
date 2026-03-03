package de.tzblockbuster.moreaccurateblockmodels.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Tuple;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.block.state.properties.DoorHingeSide;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.HashMap;
import java.util.Map;

@Mixin(DoorBlock.class)
public class DoorBlockMixin {

    @Unique
    private static final Map<BlockSetType, Tuple<Map<Direction, VoxelShape>, Map<Direction, VoxelShape>>> SHAPE_BY_TYPE = new HashMap<>();


    @Inject(method = "getShape", at = @At("HEAD"), cancellable = true)
    public void moreaccurateblockmodels$getShape(BlockState blockState, BlockGetter blockGetter, BlockPos blockPos, CollisionContext collisionContext, CallbackInfoReturnable<VoxelShape> cir) {
        cir.cancel();
        BlockSetType type = ((DoorBlock)(Object)this).type();
        if (!SHAPE_BY_TYPE.containsKey(type)) {
            SHAPE_BY_TYPE.put(type, moreaccurateblockmodels$getShapeByType(type));
        }

        Direction direction = blockState.getValue(DoorBlock.FACING);
        Direction direction2 = blockState.getValue(DoorBlock.OPEN) ? (blockState.getValue(DoorBlock.HINGE) == DoorHingeSide.RIGHT ? direction.getCounterClockWise() : direction.getClockWise()) : direction;
        DoubleBlockHalf doubleBlockHalf = blockState.getValue(DoorBlock.HALF);

        if (doubleBlockHalf == DoubleBlockHalf.LOWER) {
            cir.setReturnValue(SHAPE_BY_TYPE.get(type).getA().get(direction2));
        } else {
            cir.setReturnValue(SHAPE_BY_TYPE.get(type).getB().get(direction2));
        }
    }


    @Unique
    private static Tuple<Map<Direction, VoxelShape>, Map<Direction, VoxelShape>> moreaccurateblockmodels$getShapeByType(BlockSetType type) {
        VoxelShape baseShape = Block.boxZ(16.0F, 13.0F, 16.0F);
        Map<Direction, VoxelShape> baseShapes = Shapes.rotateHorizontal(baseShape);

        if (type == BlockSetType.IRON || type == BlockSetType.OAK) {
            VoxelShape shape = Shapes.join(baseShape, Shapes.or(
                    Shapes.box(3 / 16F, 5 / 16F, 13 / 16F, 7 / 16F, 8 / 16F, 16 / 16F),
                    Shapes.box(9 / 16F, 5 / 16F, 13 / 16F, 13 / 16F, 8 / 16F, 16 / 16F),
                    Shapes.box(3 / 16F, 10 / 16F, 13 / 16F, 7 / 16F, 13 / 16F, 16 / 16F),
                    Shapes.box(9 / 16F, 10 / 16F, 13 / 16F, 13 / 16F, 13 / 16F, 16 / 16F)
            ), BooleanOp.ONLY_FIRST);
            return new Tuple<>(baseShapes, Shapes.rotateHorizontal(shape));
        } else if (type == BlockSetType.JUNGLE) {
            VoxelShape shape = Shapes.join(baseShape, Shapes.or(
                    Shapes.box(7 / 16F, 4 / 16F, 13 / 16F, 9 / 16F, 5 / 16F, 16 / 16F),
                    Shapes.box(6 / 16F, 5 / 16F, 13 / 16F, 10 / 16F, 6 / 16F, 16 / 16F),

                    Shapes.box(4 / 16F, 8 / 16F, 13 / 16F, 5 / 16F, 11 / 16F, 16 / 16F),
                    Shapes.box(5 / 16F, 8 / 16F, 13 / 16F, 6 / 16F, 12 / 16F, 16 / 16F),

                    Shapes.box(7 / 16F, 8 / 16F, 13 / 16F, 9 / 16F, 13 / 16F, 16 / 16F),

                    Shapes.box(10 / 16F, 8 / 16F, 13 / 16F, 11 / 16F, 12 / 16F, 16 / 16F),
                    Shapes.box(11 / 16F, 8 / 16F, 13 / 16F, 12 / 16F, 11 / 16F, 16 / 16F)
            ), BooleanOp.ONLY_FIRST);
            return new Tuple<>(baseShapes, Shapes.rotateHorizontal(shape));
        } else if (type == BlockSetType.ACACIA) {
            VoxelShape top = Shapes.join(baseShape, Shapes.or(
                    Shapes.box(3 / 16F, 1 / 16F, 13 / 16F, 5 / 16F, 13 / 16F, 16 / 16F),
                    Shapes.box(7 / 16F, 1 / 16F, 13 / 16F, 9 / 16F, 13 / 16F, 16 / 16F),
                    Shapes.box(11 / 16F, 1 / 16F, 13 / 16F, 13 / 16F, 13 / 16F, 16 / 16F)
            ), BooleanOp.ONLY_FIRST);
            VoxelShape bottom = Shapes.join(baseShape, Shapes.or(
                    Shapes.box(3 / 16F, 3 / 16F, 13 / 16F, 5 / 16F, 15 / 16F, 16 / 16F),
                    Shapes.box(7 / 16F, 3 / 16F, 13 / 16F, 9 / 16F, 15 / 16F, 16 / 16F),
                    Shapes.box(11 / 16F, 3 / 16F, 13 / 16F, 13 / 16F, 15 / 16F, 16 / 16F)
            ), BooleanOp.ONLY_FIRST);
            return new Tuple<>(Shapes.rotateHorizontal(bottom), Shapes.rotateHorizontal(top));
        } else if (type == BlockSetType.COPPER) {
            VoxelShape shape = Shapes.join(baseShape, Shapes.or(
                    Shapes.box(5 / 16F, 3 / 16F, 13 / 16F, 11 / 16F, 4 / 16F, 16 / 16F),
                    Shapes.box(6 / 16F, 4 / 16F, 13 / 16F, 10 / 16F, 5 / 16F, 16 / 16F),
                    Shapes.box(7 / 16F, 5 / 16F, 13 / 16F, 9 / 16F, 6 / 16F, 16 / 16F),

                    Shapes.box(7 / 16F, 10 / 16F, 13 / 16F, 9 / 16F, 11 / 16F, 16 / 16F),
                    Shapes.box(6 / 16F, 11 / 16F, 13 / 16F, 10 / 16F, 12 / 16F, 16 / 16F),
                    Shapes.box(5 / 16F, 12 / 16F, 13 / 16F, 11 / 16F, 13 / 16F, 16 / 16F),

                    Shapes.box(3 / 16F, 5 / 16F, 13 / 16F, 4 / 16F, 11 / 16F, 16 / 16F),
                    Shapes.box(4 / 16F, 6 / 16F, 13 / 16F, 5 / 16F, 10 / 16F, 16 / 16F),
                    Shapes.box(5 / 16F, 7 / 16F, 13 / 16F, 6 / 16F, 9 / 16F, 16 / 16F),

                    Shapes.box(10 / 16F, 7 / 16F, 13 / 16F, 11 / 16F, 9 / 16F, 16 / 16F),
                    Shapes.box(11 / 16F, 6 / 16F, 13 / 16F, 12 / 16F, 10 / 16F, 16 / 16F),
                    Shapes.box(12 / 16F, 5 / 16F, 13 / 16F, 13 / 16F, 11 / 16F, 16 / 16F)
            ), BooleanOp.ONLY_FIRST);
            return new Tuple<>(baseShapes, Shapes.rotateHorizontal(shape));
        } else if (type == BlockSetType.BAMBOO) {
            VoxelShape shape = Shapes.join(baseShape, Shapes.or(
                    Shapes.box(6 / 16F, 3 / 16F, 13 / 16F, 10 / 16F, 10 / 16F, 16 / 16F),

                    Shapes.box(6 / 16F, 1 / 16F, 13 / 16F, 10 / 16F, 2 / 16F, 16 / 16F),
                    Shapes.box(6 / 16F, 11 / 16F, 13 / 16F, 10 / 16F, 12 / 16F, 16 / 16F),

                    Shapes.box(4 / 16F, 1 / 16F, 13 / 16F, 5 / 16F, 2 / 16F, 16 / 16F),
                    Shapes.box(4 / 16F, 3 / 16F, 13 / 16F, 5 / 16F, 4 / 16F, 16 / 16F),
                    Shapes.box(4 / 16F, 5 / 16F, 13 / 16F, 5 / 16F, 6 / 16F, 16 / 16F),
                    Shapes.box(4 / 16F, 7 / 16F, 13 / 16F, 5 / 16F, 8 / 16F, 16 / 16F),
                    Shapes.box(4 / 16F, 9 / 16F, 13 / 16F, 5 / 16F, 10 / 16F, 16 / 16F),
                    Shapes.box(4 / 16F, 11 / 16F, 13 / 16F, 5 / 16F, 12 / 16F, 16 / 16F),

                    Shapes.box(11 / 16F, 1 / 16F, 13 / 16F, 12 / 16F, 2 / 16F, 16 / 16F),
                    Shapes.box(11 / 16F, 3 / 16F, 13 / 16F, 12 / 16F, 4 / 16F, 16 / 16F),
                    Shapes.box(11 / 16F, 5 / 16F, 13 / 16F, 12 / 16F, 6 / 16F, 16 / 16F),
                    Shapes.box(11 / 16F, 7 / 16F, 13 / 16F, 12 / 16F, 8 / 16F, 16 / 16F),
                    Shapes.box(11 / 16F, 9 / 16F, 13 / 16F, 12 / 16F, 10 / 16F, 16 / 16F),
                    Shapes.box(11 / 16F, 11 / 16F, 13 / 16F, 12 / 16F, 12 / 16F, 16 / 16F)
            ), BooleanOp.ONLY_FIRST);
            return new Tuple<>(baseShapes, Shapes.rotateHorizontal(shape));
        }

        return new Tuple<>(baseShapes, baseShapes);
    }

}
