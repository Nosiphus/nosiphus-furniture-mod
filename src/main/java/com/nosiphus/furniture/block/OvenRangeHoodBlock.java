package com.nosiphus.furniture.block;

import com.google.common.collect.ImmutableMap;
import com.mrcrayfish.furniture.util.VoxelShapeHelper;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class OvenRangeHoodBlock extends FurnitureHorizontalWaterloggedBlock {

    public static final BooleanProperty DOWN = BooleanProperty.create("down");
    public static final BooleanProperty LIT = BlockStateProperties.LIT;

    public final ImmutableMap<BlockState, VoxelShape> SHAPES;

    public OvenRangeHoodBlock(Properties properties)
    {
        super(properties);
        this.registerDefaultState(this.defaultBlockState().setValue(DIRECTION, Direction.NORTH).setValue(DOWN, false).setValue(LIT, true));
        SHAPES = this.generateShapes(this.getStateDefinition().getPossibleStates());
    }

    private ImmutableMap<BlockState, VoxelShape> generateShapes(List<BlockState> states)
    {
        final VoxelShape[] MAIN_HOOD = VoxelShapeHelper.getRotatedShapes(VoxelShapeHelper.rotate(Block.box(0.0, 0.4, 0.0, 16.0, 3.2, 16.0), Direction.EAST));
        final VoxelShape[] CEILING_SUPPORT = VoxelShapeHelper.getRotatedShapes(VoxelShapeHelper.rotate(Block.box(8.0, 4.0, 3.2, 16.0, 16.0, 12.8), Direction.EAST));
        final VoxelShape[] CEILING_VENT = VoxelShapeHelper.getRotatedShapes(VoxelShapeHelper.rotate(Block.box(8.0, 0.0, 3.2, 16.0, 16.0, 12.8), Direction.EAST));
        final VoxelShape[] MAIN_HOOD_OVERLAY = VoxelShapeHelper.getRotatedShapes(VoxelShapeHelper.rotate(Block.box(0.0, 3.2, 0.0, 16.0, 4.0, 16.0), Direction.EAST));
        final VoxelShape[] FAR_LEFT_LIGHT = VoxelShapeHelper.getRotatedShapes(VoxelShapeHelper.rotate(Block.box(1.6, 0.0, 2.0, 7.0, 0.8, 3.0), Direction.EAST));
        final VoxelShape[] LEFT_LIGHT = VoxelShapeHelper.getRotatedShapes(VoxelShapeHelper.rotate(Block.box(1.6, 0.0, 4.0, 7.0, 0.8, 5.0), Direction.EAST));
        final VoxelShape[] CENTER_LEFT_LIGHT = VoxelShapeHelper.getRotatedShapes(VoxelShapeHelper.rotate(Block.box(1.6, 0.0, 6.0, 7.0, 0.8, 7.0), Direction.EAST));
        final VoxelShape[] CENTER_RIGHT_LIGHT = VoxelShapeHelper.getRotatedShapes(VoxelShapeHelper.rotate(Block.box(1.6, 0.0, 9.0, 7.0, 0.8, 10.0), Direction.EAST));
        final VoxelShape[] RIGHT_LIGHT = VoxelShapeHelper.getRotatedShapes(VoxelShapeHelper.rotate(Block.box(1.6, 0.0, 11.0, 7.0, 0.8, 13.0), Direction.EAST));
        final VoxelShape[] FAR_RIGHT_LIGHT = VoxelShapeHelper.getRotatedShapes(VoxelShapeHelper.rotate(Block.box(1.6, 0.0, 13.0, 7.0, 0.8, 14.0), Direction.EAST));
        final VoxelShape[] BACK_LIGHT = VoxelShapeHelper.getRotatedShapes(VoxelShapeHelper.rotate(Block.box(9.0, 0.0, 1.6, 14.4, 0.8, 14.4), Direction.EAST));

        ImmutableMap.Builder<BlockState, VoxelShape> builder = new ImmutableMap.Builder<>();
        for (BlockState state : states) {
            Direction direction = state.getValue(DIRECTION);
            boolean down = state.getValue(DOWN);
            List<VoxelShape> shapes = new ArrayList<>();

            if(!down) {

                shapes.add(MAIN_HOOD[direction.get2DDataValue()]);
                shapes.add(CEILING_SUPPORT[direction.get2DDataValue()]);
                shapes.add(MAIN_HOOD_OVERLAY[direction.get2DDataValue()]);
                shapes.add(FAR_LEFT_LIGHT[direction.get2DDataValue()]);
                shapes.add(LEFT_LIGHT[direction.get2DDataValue()]);
                shapes.add(CENTER_LEFT_LIGHT[direction.get2DDataValue()]);
                shapes.add(CENTER_RIGHT_LIGHT[direction.get2DDataValue()]);
                shapes.add(RIGHT_LIGHT[direction.get2DDataValue()]);
                shapes.add(FAR_RIGHT_LIGHT[direction.get2DDataValue()]);
                shapes.add(BACK_LIGHT[direction.get2DDataValue()]);

            } else if (down) {

                shapes.add(CEILING_VENT[direction.get2DDataValue()]);

            }

            builder.put(state, VoxelShapeHelper.combineAll(shapes));
        }
        return builder.build();
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter reader, BlockPos pos, CollisionContext context)
    {
        return SHAPES.get(state);
    }

    @Override
    protected VoxelShape getOcclusionShape(BlockState state) {
        return SHAPES.get(state);
    }

    @Override
    protected VoxelShape getCollisionShape(BlockState state, BlockGetter reader, BlockPos pos, CollisionContext context)
    {
        return SHAPES.get(state);
    }

    @Override
    protected BlockState updateShape(BlockState state, LevelReader world, ScheduledTickAccess ticks, BlockPos pos, Direction direction, BlockPos newPos, BlockState newState, RandomSource random)
    {
        boolean down = world.getBlockState(pos.below()).getBlock() == this;
        return state.setValue(DOWN, down);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder)
    {
        super.createBlockStateDefinition(builder);
        builder.add(DOWN);
        builder.add(LIT);
    }

    protected InteractionResult useWithoutItem(BlockState state, Level world, BlockPos pos, Player player, BlockHitResult hit) {
        if(state.getValue(LIT)) {
            world.setBlock(pos, state.setValue(LIT, false), 2);
        } else {
            world.setBlock(pos, state.setValue(LIT, true), 2);
        }
        return InteractionResult.SUCCESS;
    }

}